package com.spotonenhanced.identifier;

import android.Manifest;
import android.app.*;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

// Bluetooth access is gated by permitted() and catches permission revocation.
@android.annotation.SuppressLint("MissingPermission")
public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, Evidence> observations = new LinkedHashMap<>();
    private BluetoothLeScanner scanner;
    private ScanCallback callback;
    private int phase = 0;
    private int generation = 0;
    private boolean scanning = false;
    private TextView status, results;
    private Button scan, clear, share, copyReport, shareReport, saveReport;
    private String pendingSave;
    private static final int SAVE_REPORT = 20;
    private CheckBox acknowledgement;
    private static final String[] PERMISSIONS = {
        Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION
    };
    private static final String[] STEPS = {
        "1. Keep the phone still. Put only the off-dog collar about 30 cm from it, well inside its existing fence.",
        "2. Keep the phone still. Move only the collar about 3 metres away, still well inside its fence.",
        "3. Return only the collar to the original near position. Keep everything else still."
    };
    private TextView text(LinearLayout layout, String value, int size) {
        TextView view = new TextView(this);
        view.setText(value); view.setTextSize(size);
        view.setPadding(0, 12, 0, 12); layout.addView(view); return view;
    }
    private Button button(LinearLayout layout, String label, View.OnClickListener listener) {
        Button view = new Button(this); view.setText(label); layout.addView(view);
        view.setOnClickListener(listener); return view;
    }
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);

        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this); layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int)(20 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding); scroll.addView(layout); setContentView(scroll);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            layout.setPadding(padding + bars.left, padding + bars.top, padding + bars.right, padding + bars.bottom);
            return insets;
        });
        text(layout, "SpotOn Devices • 0.2.2", 24);
        text(layout, "Scan only: no pairing, connection, tones or fence commands. No verified Omni signature is installed. Signal changes narrow candidates; they do not prove identity.", 17);
        text(layout, "Keep the collar off the dog and fence settings unchanged. Do not move it near a fence boundary, turn it off or reset it. Stop if containment behaves unexpectedly.", 17);
        acknowledgement = new CheckBox(this);
        acknowledgement.setText("The collar is off the dog and all test positions are safely inside the existing fence.");
        layout.addView(acknowledgement);
        status = text(layout, STEPS[0], 18);
        scan = button(layout, "Scan near position · 15 seconds", v -> begin());
        clear = button(layout, "Stop and clear", v -> reset());
        copyReport = button(layout, "Copy Bluetooth report", v -> previewReport(ReportText.session(observations.values(), phase), "copy"));
        shareReport = button(layout, "Share Bluetooth report", v -> previewReport(ReportText.session(observations.values(), phase), "share"));
        saveReport = button(layout, "Save report as text", v -> previewReport(ReportText.session(observations.values(), phase), "save"));
        text(layout, "To send here: tap Copy Bluetooth report, confirm Copy, return to your chat and paste. You do not need a screenshot.", 16);
        share = button(layout, "Individual candidate reports", v -> review());
        text(layout, "Android requests Nearby devices and Location for BLE scanning/proximity evidence. The app has no Internet permission, GPS access, background scan or saved scan history. Device names and Bluetooth addresses appear below and in reports, along with raw advertising data. Names are supplied by devices, not verified identities. Addresses may rotate. No automatic upload.", 15);
        results = text(layout, "No observations yet.", 15);
        results.setTextIsSelectable(true);
    }
    private boolean permitted() {
        for (String permission : PERMISSIONS)
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) return false;
        return true;
    }
    private void begin() {
        if (scanning || phase > 2) return;
        if (!acknowledgement.isChecked()) { status.setText("Confirm the off-dog setup before scanning."); return; }
        if (!permitted()) { requestPermissions(PERMISSIONS, 1); return; }
        BluetoothManager manager = getSystemService(BluetoothManager.class);
        BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
        try {
            if (adapter == null || !adapter.isEnabled()) {
                status.setText("Bluetooth is unavailable or off. Enable it in Android settings, then try again."); return;
            }
            scanner = adapter.getBluetoothLeScanner();
            if (scanner == null) { status.setText("BLE scanner unavailable."); return; }
            final int token = ++generation;
            final int currentPhase = phase;
            scanning = true; scan.setEnabled(false); share.setEnabled(false);
            setExportEnabled(false);
            callback = new ScanCallback() {
                @Override public void onScanResult(int type, ScanResult result) {
                    handler.post(() -> {
                        if (!scanning || token != generation) return;
                        collect(result, currentPhase);
                    });
                }
                @Override public void onScanFailed(int code) {
                    handler.post(() -> {
                        if (token != generation) return;
                        stop();
                        status.setText("Android scan failed (code " + code + "). Wait 30 seconds and retry this position. No connection was attempted.");
                        observations.values().forEach(e -> e.samples.get(currentPhase).clear());
                    });
                }
            };
            // Discard partial samples for a retried phase.
            observations.values().forEach(e -> e.samples.get(currentPhase).clear());
            scanner.startScan(null, new ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), callback);
            status.setText("Scanning for 15 seconds. Keep the phone and collar still.");
            handler.postDelayed(() -> {
                if (!scanning || token != generation) return;
                stop(); phase++;
                render();
                if (phase < 3) {
                    status.setText(STEPS[phase]);
                    scan.setText(phase == 1 ? "Scan away position · 15 seconds" : "Scan return position · 15 seconds");
                } else {
                    scan.setEnabled(false);
                    long count = observations.values().stream().filter(Evidence::followsMovement).count();
                    status.setText(count == 1 ? "One movement candidate. Still not a verified Omni. Review its report."
                        : count > 1 ? "Several movement candidates: ambiguous. Do not connect to any based on this test."
                        : "No clear match. Do not guess. Review the report or stop and clear to repeat.");
                }
            }, 15000);
        } catch (SecurityException | IllegalStateException error) {
            stop(); status.setText("Android denied scanning or Bluetooth became unavailable. Check permissions and Bluetooth.");
        }
    }
    private void collect(ScanResult result, int currentPhase) {
        try {
            // Address correlates advertisements for this session; it may be randomized by the device.
            String key = result.getDevice().getAddress();
            if (!observations.containsKey(key) && observations.size() >= 100) return;
            Evidence evidence = observations.computeIfAbsent(key, k -> new Evidence(observations.size() + 1));
            evidence.address = key;
            evidence.add(currentPhase, result.getRssi());
            ScanRecord record = result.getScanRecord();
            if (record != null) {
                evidence.recordName(record.getDeviceName());
                if (record.getServiceUuids() != null)
                    record.getServiceUuids().forEach(uuid -> evidence.services.add(uuid.toString()));
                if (record.getServiceData() != null)
                    record.getServiceData().forEach((uuid, bytes) -> evidence.serviceData.put(uuid.toString(), Evidence.hex(bytes)));
                android.util.SparseArray<byte[]> data = record.getManufacturerSpecificData();
                for (int i = 0; i < data.size(); i++) {
                    evidence.manufacturerData.put(data.keyAt(i), Evidence.hex(data.valueAt(i)));
                    evidence.manufacturerLengths.computeIfAbsent(data.keyAt(i), k -> new TreeSet<>()).add(data.valueAt(i).length);
                }
            }
            status.setText("Scanning position " + (currentPhase + 1) + "/3: " + observations.size() + " nearby devices. No connections.");
        } catch (SecurityException ignored) {
            stop(); status.setText("Bluetooth permission was revoked. Scan stopped.");
        }
    }
    private void stop() {
        scanning = false; generation++;
        handler.removeCallbacksAndMessages(null);
        if (scanner != null && callback != null) {
            try { scanner.stopScan(callback); } catch (SecurityException | IllegalStateException ignored) { }
        }
        callback = null;
        if (scan != null) scan.setEnabled(phase < 3);
        if (share != null) share.setEnabled(!observations.isEmpty());
        setExportEnabled(true);
    }
    private List<Evidence> ordered() {
        List<Evidence> list = new ArrayList<>(observations.values());
        list.sort(Comparator.comparingInt(Evidence::contrast).reversed());
        return list;
    }
    private void render() {
        StringBuilder output = new StringBuilder();
        for (Evidence evidence : ordered()) output.append(evidence.summary()).append("\n\n");
        results.setText(output.length() == 0 ? "No advertisements received. Nothing identified." : output);
    }
    private void review() {
        if (scanning || observations.isEmpty()) return;
        List<Evidence> list = ordered();
        String[] labels = list.stream().map(e -> e.title() + (e.followsMovement()
            ? " — follows movement; unverified" : " — unverified")).toArray(String[]::new);
        new AlertDialog.Builder(this).setTitle("Choose a report to review")
            .setItems(labels, (dialog, index) -> {
                previewReport(ReportText.candidate(list.get(index)), "copy");
            }).setNegativeButton("Cancel", null).show();
    }
    private void setExportEnabled(boolean enabled) {
        if (copyReport != null) copyReport.setEnabled(enabled);
        if (shareReport != null) shareReport.setEnabled(enabled);
        if (saveReport != null) saveReport.setEnabled(enabled);
    }
    private void previewReport(String report, String action) {
        if (scanning) return;
        ScrollView container = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(16 * getResources().getDisplayMetrics().density);
        content.setPadding(pad,pad,pad,pad);
        container.addView(content);
        text(content, "Report includes device names, Bluetooth addresses and advertising payloads. Nothing is uploaded automatically.", 16);
        TextView body = text(content, report, 15);
        body.setTextIsSelectable(true);
        String title = action.equals("copy") ? "Copy report" : action.equals("save") ? "Save report" : "Share report";
        new AlertDialog.Builder(this).setTitle(title).setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton(title, (d, w) -> {
                if (action.equals("copy")) copyText(report);
                else if (action.equals("save")) saveText(report);
                else shareText(report);
            }).show();
    }
    private void copyText(String report) {
        try {
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            if (clipboard == null) throw new IllegalStateException();
            ClipData clip = ClipData.newPlainText("SpotOn Bluetooth report", report);
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            clip.getDescription().setExtras(extras);
            clipboard.setPrimaryClip(clip);
            status.setText("Report copied. Return to your chat, press and hold the message box, then Paste and Send.");
        } catch (RuntimeException error) {
            status.setText("Clipboard unavailable. Use Save report as text, or select and copy the preview text.");
        }
    }
    private void shareText(String report) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "SpotOn Bluetooth report");
            intent.putExtra(Intent.EXTRA_TEXT, report);
            startActivity(Intent.createChooser(intent, "Share Bluetooth report"));
        } catch (ActivityNotFoundException | SecurityException error) {
            status.setText("No sharing app is available. Use Copy Bluetooth report instead.");
        }
    }
    private void saveText(String report) {
        pendingSave = report;
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TITLE, "spoton-bluetooth-report.txt");
            startActivityForResult(intent, SAVE_REPORT);
        } catch (ActivityNotFoundException | SecurityException error) {
            pendingSave = null;
            status.setText("File picker unavailable. Use Copy Bluetooth report instead.");
        }
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != SAVE_REPORT) return;
        String report = pendingSave;
        pendingSave = null;
        if (result != RESULT_OK || data == null || data.getData() == null) {
            status.setText("Save cancelled. Your current scan remains available.");
            return;
        }
        if (report == null) {
            status.setText("The app restarted during export. Scan again and retry; the selected file may be empty.");
            return;
        }
        try (java.io.OutputStream output = getContentResolver().openOutputStream(data.getData(), "wt")) {
            if (output == null) throw new java.io.IOException();
            output.write(report.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            output.flush();
            status.setText("Report saved as text. You can attach that file or open it and copy its text.");
        } catch (java.io.IOException | SecurityException error) {
            status.setText("Could not save the report. The chosen file may be incomplete. Use Copy Bluetooth report instead.");
        }
    }
    private void reset() {
        stop(); observations.clear(); phase = 0; pendingSave = null;
        scan.setEnabled(true); scan.setText("Scan near position · 15 seconds");
        acknowledgement.setChecked(false); share.setEnabled(false);
        status.setText(STEPS[0]); results.setText("No observations yet.");
    }
    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        status.setText(permitted() ? "Permissions ready. Tap Scan to begin." :
            "Permissions denied. No scan started. Nearby devices and precise Location permissions are required for this proximity test.");
    }
    @Override protected void onPause() {
        if (scanning) {
            stop();
            observations.values().forEach(e -> e.samples.get(phase).clear());
            status.setText("Scan interrupted. Return to the current test position and tap Scan to retry.");
        }
        super.onPause();
    }
    @Override protected void onDestroy() { stop(); observations.clear(); super.onDestroy(); }
}
