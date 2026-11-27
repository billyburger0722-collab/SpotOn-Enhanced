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
const reportText = () => JSON.stringify(diagnostics.report(), null, 2);
function manualCopy(text) {
  byId("manual-copy-label").hidden = false;
  const field = byId("manual-copy");
  field.hidden = false;
  field.value = text;
  field.focus();
  field.select();
  byId("report-status").textContent = "Automatic copying is unavailable. Press and hold the selected report text, tap Copy, then paste it into your chat.";
}
byId("copy-report").addEventListener("click", async () => {
  const text = reportText();
  try {
    await navigator.clipboard.writeText(text);
    byId("report-status").textContent = "Report copied. Return to your chat and paste it into the message box.";
  } catch { manualCopy(text); }
});
byId("share-report").addEventListener("click", async () => {
  const text = reportText();
  if (typeof navigator.share !== "function") { manualCopy(text); return; }
  try {
    await navigator.share({ title: "SpotOn Bluetooth report", text });
    byId("report-status").textContent = "Report handed to the share menu. Delivery is not verified.";
  } catch (error) {
    if (error?.name === "AbortError") byId("report-status").textContent = "Sharing cancelled. You can use Copy report instead.";
    else manualCopy(text);
  }
});
function downloadReport(filename, type) {
  const blob = new Blob([reportText()], { type });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  link.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
  byId("report-status").textContent = "Download requested. If your browser blocks it, use Copy report.";
}
byId("export").addEventListener("click", () => downloadReport("spoton-sanitized-diagnostic.json", "application/json"));
byId("export-text").addEventListener("click", () => downloadReport("spoton-bluetooth-report.txt", "text/plain"));
window.addEventListener("pagehide", () => diagnostics.disconnect());
render();
