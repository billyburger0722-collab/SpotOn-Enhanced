import { BluetoothDiagnostics, safeError } from "./bluetooth.mjs";

const byId = id => document.getElementById(id);
const secure = window.isSecureContext;
const diagnostics = new BluetoothDiagnostics({
  bluetooth: secure ? navigator.bluetooth : undefined,
  onChange: render
});
function render() {
  const report = diagnostics.report();
  byId("connection").textContent = report.connection;
  byId("battery-value").textContent = report.battery === null
    ? report.batteryStatus : report.battery + "% (standard GATT)";
  byId("battery-time").textContent = report.batteryReadAt ?? "—";
  byId("error").textContent = report.error ?? "";
  byId("report").textContent = JSON.stringify(report, null, 2);
  byId("select").disabled = !diagnostics.supported || report.busy;
  byId("connect").disabled = report.busy || !byId("off-dog").checked ||
    !report.connection.startsWith("selected");
  byId("battery").disabled = report.busy || report.connection !== "connected";
  byId("disconnect").disabled = ["idle", "disconnected"].includes(report.connection) && !report.busy;
}
function invoke(action) {
  // Do not log raw exception messages: browser errors can include device details.
  Promise.resolve().then(action).catch(error => {
    byId("error").textContent = safeError(error);
  });
}
byId("support").textContent = diagnostics.supported
  ? "Browser Bluetooth API detected. Hardware and collar compatibility still need testing."
  : "Bluetooth unavailable. Use a supported browser in HTTPS or localhost; check browser and OS permissions.";
byId("select").addEventListener("click", () => {
  // Invoke directly in the gesture handler for the device chooser.
  diagnostics.select({ showAll: byId("show-all").checked }).catch(error => {
    byId("error").textContent = safeError(error);
  });
});
byId("connect").addEventListener("click", () =>
  invoke(() => diagnostics.connect({ offDogConfirmed: byId("off-dog").checked })));
byId("battery").addEventListener("click", () => invoke(() => diagnostics.readBattery()));
byId("disconnect").addEventListener("click", () => diagnostics.disconnect());
byId("off-dog").addEventListener("change", () => {
  if (!byId("off-dog").checked) diagnostics.disconnect();
  render();
});
byId("export").addEventListener("click", () => {
  const blob = new Blob([JSON.stringify(diagnostics.report(), null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = "spoton-sanitized-diagnostic.json";
  link.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
});
window.addEventListener("pagehide", () => diagnostics.disconnect());
render();

