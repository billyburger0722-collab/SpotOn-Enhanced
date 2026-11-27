import test from "node:test";
import assert from "node:assert/strict";
import { BluetoothDiagnostics, decodeBattery, safeError } from "../companion/bluetooth.mjs";

const value = n => new DataView(Uint8Array.of(n).buffer);
function fixture(overrides = {}) {
  const calls = [];
  const listeners = new Set();
  const characteristic = {
    properties: { read: true },
    async readValue() { calls.push("read"); return value(73); }
  };
  const service = {
    async getCharacteristic(uuid) { calls.push(uuid); return characteristic; }
  };
  const gatt = {
    connected: false,
    async connect() { calls.push("connect"); this.connected = true; return this; },
    disconnect() { calls.push("disconnect"); this.connected = false; },
    async getPrimaryService(uuid) { calls.push(uuid); return service; }
  };
  const device = {
    name: "PRIVATE DOG NAME", id: "PRIVATE-DEVICE-ID", gatt,
    addEventListener(_, fn) { listeners.add(fn); },
    removeEventListener(_, fn) { listeners.delete(fn); }
  };
  const bluetooth = {
    async requestDevice(options) { calls.push(options); return device; }
  };
  const diagnostics = new BluetoothDiagnostics({ bluetooth, timeoutMs: 30, ...overrides });
  return { diagnostics, bluetooth, device, gatt, service, characteristic, calls, listeners };
}
async function connected(f) {
  await f.diagnostics.select();
  await f.diagnostics.connect({ offDogConfirmed: true });
}

test("selection only requests battery permission and does not connect", async () => {
  const f = fixture();
  await f.diagnostics.select();
  assert.deepEqual(f.calls, [{
    filters: [{ namePrefix: "SpotOn" }, { namePrefix: "SO-" }],
    optionalServices: ["battery_service"]
  }]);
  assert.match(f.diagnostics.report().connection, /identity unverified/);
  assert.equal(f.gatt.connected, false);
});
test("show-all is explicit and identity remains unverified", async () => {
  const f = fixture();
  await f.diagnostics.select({ showAll: true });
  assert.deepEqual(f.calls[0], { acceptAllDevices: true, optionalServices: ["battery_service"] });
  assert.equal(f.diagnostics.report().identity, "unverified");
});
test("off-dog guard blocks all connection attempts until acknowledged", async () => {
  const f = fixture();
  await f.diagnostics.select();
  await assert.rejects(f.diagnostics.connect(), { name: "SafetyError" });
  assert.equal(f.calls.includes("connect"), false);
});
test("read battery uses only the allowlisted read path", async () => {
  const f = fixture();
  await connected(f);
  await f.diagnostics.readBattery();
  assert.deepEqual(f.calls.slice(1), ["connect", "battery_service", "battery_level", "read"]);
  assert.equal(f.diagnostics.report().battery, 73);
  assert.ok(f.diagnostics.report().batteryReadAt);
  const report = JSON.stringify(f.diagnostics.report());
  assert.equal(report.includes("PRIVATE"), false);
  assert.match(report, /disabled/);
  assert.match(report, /unknown/);
});
test("unexpected disconnect clears telemetry and removes listener", async () => {
  const f = fixture();
  await connected(f);
  await f.diagnostics.readBattery();
  [...f.listeners][0]();
  assert.equal(f.diagnostics.report().connection, "disconnected");
  assert.equal(f.diagnostics.report().battery, null);
  assert.equal(f.listeners.size, 0);
});
test("battery payload validates width, type and range", () => {
  assert.equal(decodeBattery(value(0)), 0);
  assert.equal(decodeBattery(value(100)), 100);
  for (const input of [value(101), new DataView(new ArrayBuffer(0)),
    new DataView(new ArrayBuffer(2)), null, new Uint8Array([10])]) {
    assert.throws(() => decodeBattery(input), { name: "DataError" });
  }
});
test("permission denial and unknown errors never leak raw text", async () => {
  const f = fixture();
  f.bluetooth.requestDevice = async () => {
    throw Object.assign(new Error("PRIVATE-DEVICE-ID token=SECRET"), { name: "NotAllowedError" });
  };
  await f.diagnostics.select();
  assert.match(f.diagnostics.report().error, /permission denied/);
  assert.equal(JSON.stringify(f.diagnostics.report()).includes("SECRET"), false);
  assert.equal(safeError(new Error("SECRET")).includes("SECRET"), false);
  assert.equal(f.diagnostics.busy, false);
});
test("unsupported browser returns a controlled failure", async () => {
  const d = new BluetoothDiagnostics();
  assert.equal(d.supported, false);
  await assert.rejects(d.select(), { name: "NotSupportedError" });
});
test("missing battery service disconnects and reports unavailable", async () => {
  const f = fixture();
  await connected(f);
  f.gatt.getPrimaryService = async () => { throw { name: "NotFoundError" }; };
  await f.diagnostics.readBattery();
  assert.equal(f.diagnostics.report().battery, null);
  assert.equal(f.diagnostics.report().batteryStatus, "unavailable");
  assert.equal(f.gatt.connected, false);
});
test("non-readable characteristic is not read", async () => {
  const f = fixture();
  await connected(f);
  f.characteristic.properties.read = false;
  await f.diagnostics.readBattery();
  assert.equal(f.calls.includes("read"), false);
  assert.equal(f.gatt.connected, false);
});
test("concurrent operations rejected while chooser pending", async () => {
  let resolve;
  const f = fixture();
  f.bluetooth.requestDevice = () => new Promise(r => { resolve = r; });
  const pending = f.diagnostics.select();
  await assert.rejects(f.diagnostics.select(), { name: "InvalidStateError" });
  f.diagnostics.disconnect();
  resolve(f.device);
  await pending;
  assert.equal(f.diagnostics.report().connection, "disconnected");
  assert.equal(f.listeners.size, 0);
});
test("late connection after timeout is disconnected and cannot overlap retry", async () => {
  let resolve;
  const f = fixture({ timeoutMs: 5 });
  f.gatt.connect = () => new Promise(r => { resolve = r; });
  await f.diagnostics.select();
  await f.diagnostics.connect({ offDogConfirmed: true });
  assert.match(f.diagnostics.report().error, /timed out/);
  await assert.rejects(f.diagnostics.select(), { name: "InvalidStateError" });
  f.gatt.connected = true;
  resolve(f.gatt);
  await new Promise(r => setImmediate(r));
  assert.equal(f.gatt.connected, false);
  assert.equal(f.diagnostics.busy, false);
  assert.equal(f.diagnostics.report().connection, "disconnected");
});
test("disconnect while connecting prevents late success", async () => {
  let resolve;
  const f = fixture();
  f.gatt.connect = () => new Promise(r => { resolve = r; });
  await f.diagnostics.select();
  const pending = f.diagnostics.connect({ offDogConfirmed: true });
  await new Promise(r => setImmediate(r));
  f.diagnostics.disconnect();
  f.gatt.connected = true;
  resolve(f.gatt);
  await pending;
  assert.equal(f.gatt.connected, false);
  assert.equal(f.diagnostics.report().connection, "disconnected");
});
test("disconnect while reading suppresses stale battery results", async () => {
  let resolve;
  const f = fixture();
  await connected(f);
  f.characteristic.readValue = () => new Promise(r => { resolve = r; });
  const pending = f.diagnostics.readBattery();
  await new Promise(r => setImmediate(r));
  f.diagnostics.disconnect();
  resolve(value(90));
  await pending;
  assert.equal(f.diagnostics.report().battery, null);
  assert.equal(f.diagnostics.report().connection, "disconnected");
});
test("battery timeout releases connection without retry", async () => {
  const f = fixture({ timeoutMs: 5 });
  await connected(f);
  f.characteristic.readValue = () => new Promise(() => {});
  await f.diagnostics.readBattery();
  assert.equal(f.gatt.connected, false);
  assert.match(f.diagnostics.report().error, /timed out/);
  assert.equal(f.diagnostics.busy, false);
});

test("immediate cancellation never starts the queued connection", async () => {
  const f = fixture();
  await f.diagnostics.select();
  const pending = f.diagnostics.connect({ offDogConfirmed: true });
  f.diagnostics.disconnect();
  await pending;
  assert.equal(f.calls.includes("connect"), false);
  assert.equal(f.diagnostics.report().connection, "disconnected");
  assert.equal(f.diagnostics.busy, false);
});
