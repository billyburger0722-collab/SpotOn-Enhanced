// Deliberately no write/notify API or proprietary protocol implementation.
export const BATTERY_SERVICE = "battery_service";
export const BATTERY_LEVEL = "battery_level";

const messages = {
  NotFoundError: "Selection cancelled, device not found, or standard battery service unavailable.",
  NotAllowedError: "Bluetooth permission denied. Review browser permissions.",
  SecurityError: "Bluetooth requires a secure context and permission.",
  NetworkError: "Bluetooth connection failed or was lost.",
  NotSupportedError: "This device or browser does not support the requested operation.",
  TimeoutError: "Operation timed out. Disconnect and check the device.",
  InvalidStateError: "Another operation is pending, or the device is not connected.",
  SafetyError: "Confirm ownership and an off-dog bench test before connecting.",
  DataError: "The standard battery response was invalid."
};
export function safeError(error) {
  return messages[error?.name] ?? "Bluetooth operation failed. No raw device details were recorded.";
}
function fail(name) {
  const error = new Error(messages[name]);
  error.name = name;
  return error;
}
export function decodeBattery(value) {
  if (!(value instanceof DataView) || value.byteLength !== 1 || value.getUint8(0) > 100) {
    throw fail("DataError");
  }
  return value.getUint8(0);
}
async function bounded(promise, milliseconds) {
  let timer;
  try {
    return await Promise.race([
      promise,
      new Promise((_, reject) => {
        timer = setTimeout(() => reject(fail("TimeoutError")), milliseconds);
      })
    ]);
  } finally {
    clearTimeout(timer);
  }
}

export class BluetoothDiagnostics {
  #bluetooth; #device; #epoch = 0; #busy = false; #pendingConnect = false;
  #listener; #timeout; #change;
  state = { connection: "idle", battery: null, batteryReadAt: null,
    batteryStatus: "not read", error: null };

  constructor({ bluetooth, onChange = () => {}, timeoutMs = 10000 } = {}) {
    this.#bluetooth = bluetooth;
    this.#timeout = timeoutMs;
    this.#change = onChange;
  }
  get busy() { return this.#busy || this.#pendingConnect; }
  get supported() { return typeof this.#bluetooth?.requestDevice === "function"; }
  #emit(patch) {
    this.state = { ...this.state, ...patch };
    this.#change(this.report());
  }
  #assertIdle() {
    if (this.busy) throw fail("InvalidStateError");
  }
  #detach() {
    if (this.#device && this.#listener) {
      this.#device.removeEventListener("gattserverdisconnected", this.#listener);
    }
    try { this.#device?.gatt?.disconnect(); } catch { /* already disconnected */ }
    this.#device = null;
    this.#listener = null;
  }
  // Called directly from a click so the browser retains user activation.
  async select({ showAll = false } = {}) {
    this.#assertIdle();
    if (!this.supported) throw fail("NotSupportedError");
    this.#detach();
    const epoch = ++this.#epoch;
    this.#busy = true;
    this.#emit({ connection: "selecting", battery: null, batteryReadAt: null,
      batteryStatus: "not read", error: null });
    try {
      const options = showAll
        ? { acceptAllDevices: true, optionalServices: [BATTERY_SERVICE] }
        : { filters: [{ namePrefix: "SpotOn" }, { namePrefix: "SO-" }],
            optionalServices: [BATTERY_SERVICE] };
      // The chooser is user-controlled, not automatically timed out.
      const device = await this.#bluetooth.requestDevice(options);
      if (epoch !== this.#epoch) return;
      this.#device = device;
      this.#listener = () => {
        if (this.#device === device) this.disconnect();
      };
      device.addEventListener("gattserverdisconnected", this.#listener);
      this.#emit({ connection: "selected (identity unverified)" });
    } catch (error) {
      if (epoch === this.#epoch) this.#emit({ connection: "idle", error: safeError(error) });
    } finally {
      if (epoch === this.#epoch) { this.#busy = false; this.#emit({}); }
    }
  }
  async connect({ offDogConfirmed = false } = {}) {
    this.#assertIdle();
    if (!offDogConfirmed) throw fail("SafetyError");
    if (!this.#device?.gatt) throw fail("InvalidStateError");
    const device = this.#device;
    const epoch = ++this.#epoch;
    this.#busy = true;
    this.#pendingConnect = true;
    this.#emit({ connection: "connecting", error: null });
    let abandoned = false;
    try {
      const pending = Promise.resolve().then(() => {
        if (epoch !== this.#epoch) throw fail("InvalidStateError");
        return device.gatt.connect();
      }).then(server => {
        if (abandoned || epoch !== this.#epoch) {
          try { server.disconnect(); } catch { /* best effort */ }
          return null;
        }
        return server;
      }).finally(() => {
        this.#pendingConnect = false;
        this.#emit({});
      });
      const server = await bounded(pending, this.#timeout);
      if (epoch !== this.#epoch) return;
      if (!server?.connected) throw fail("NetworkError");
      this.#emit({ connection: "connected", batteryStatus: "not read" });
    } catch (error) {
      abandoned = true;
      if (epoch === this.#epoch) {
        this.#detach();
        this.#emit({ connection: "disconnected", error: safeError(error) });
      }
    } finally {
      if (epoch === this.#epoch) { this.#busy = false; this.#emit({}); }
    }
  }
  async readBattery() {
    this.#assertIdle();
    if (!this.#device?.gatt?.connected) throw fail("InvalidStateError");
    const epoch = this.#epoch;
    const server = this.#device.gatt;
    this.#busy = true;
    this.#emit({ battery: null, batteryReadAt: null, batteryStatus: "reading", error: null });
    const ensureCurrent = () => {
      if (epoch !== this.#epoch || !server.connected) throw fail("NetworkError");
    };
    try {
      const service = await bounded(server.getPrimaryService(BATTERY_SERVICE), this.#timeout);
      ensureCurrent();
      const characteristic = await bounded(service.getCharacteristic(BATTERY_LEVEL), this.#timeout);
      ensureCurrent();
      if (!characteristic.properties.read) throw fail("NotSupportedError");
      const value = await bounded(characteristic.readValue(), this.#timeout);
      ensureCurrent();
      const battery = decodeBattery(value);
      this.#emit({ battery, batteryReadAt: new Date().toISOString(),
        batteryStatus: "standard GATT read; SpotOn compatibility unverified" });
    } catch (error) {
      if (epoch === this.#epoch) {
        // Release the link after failed/timed-out reads; no background retry.
        this.#detach();
        this.#emit({ connection: "disconnected", battery: null, batteryReadAt: null,
          batteryStatus: "unavailable", error: safeError(error) });
      }
    } finally {
      if (epoch === this.#epoch) { this.#busy = false; this.#emit({}); }
    }
  }
  disconnect() {
    ++this.#epoch;
    this.#busy = false;
    this.#detach();
    this.#emit({ connection: "disconnected", battery: null, batteryReadAt: null,
      batteryStatus: "not read", error: null });
  }
  report() {
    // Explicit allowlist: never export device name/id/address, values or errors raw.
    return {
      schema: 1,
      connection: this.state.connection,
      busy: this.busy,
      battery: this.state.battery,
      batteryReadAt: this.state.batteryReadAt,
      batteryStatus: this.state.batteryStatus,
      error: this.state.error,
      identity: "unverified",
      fence: "unknown — no supported local protocol",
      location: "unavailable — no supported local protocol",
      controls: "disabled — no verified safe command protocol"
    };
  }
}
