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
    private final Handler probeHandler = new Handler(Looper.getMainLooper());
    private DiscoverySession probe;
    private boolean probing;
    private String serviceReport = "No service discovery attempted.";
    private TextView savedCollar;
    private Button remember, inspect, forget, readValues;
    private String snapshot;
    private String completedScan = "";
    private SharedPreferences identity;
    private CheckBox movement;
    private boolean movementMode;
    private String reportTime = "Not scanned";
    private String collarEvidence = "No collar observation recorded.";
    private String connectionState = "Disconnected — no connection attempted";
    private String timestamp() { return java.time.Instant.now().toString(); }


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
        text(layout, "SpotOn Companion • 0.6.0", 24);
        text(layout, "Check SpotOn first for battery and fence, then return here and scan. Bluetooth only. Experimental results cannot confirm containment. No tones, corrections, fence commands or writes. Owner confirmation is not Bluetooth authentication.", 17);
        text(layout, "Keep the collar off the dog and fence settings unchanged. Do not move it near a fence boundary, turn it off or reset it. Stop if containment behaves unexpectedly.", 17);
        acknowledgement = new CheckBox(this);
        acknowledgement.setText("The collar is off the dog and all test positions are safely inside the existing fence.");
        layout.addView(acknowledgement);
        identity = getSharedPreferences("owner_confirmed_collar", MODE_PRIVATE);
        savedCollar = text(layout, "", 18);
        refreshIdentity();
        scan = button(layout, "Find my collar · 15 seconds", v -> begin());
        movement = new CheckBox(this);
        movement.setText("Advanced: three-position movement test");
        layout.addView(movement);
        movement.setOnCheckedChangeListener((v, checked) -> {
            if (scanning || probing) return;
            observations.clear(); phase = 0;
            scan.setText(checked ? "Scan near position · 15 seconds" : "Find my collar · 15 seconds");
        });
        remember = button(layout, "Remember my collar", v -> rememberCollar());
        button(layout, "Compare battery & fence", v -> inspectCollar(false, true));
        button(layout, "Check standard BLE battery", v -> inspectCollar(false, false));
        text(layout, "Comparison uses the readings you enter from SpotOn. The standard test needs Battery Service 180F, absent in the earlier Omni scan.", 15);
        inspect = button(layout, "Inspect remembered collar services", v -> inspectCollar(false));
        readValues = button(layout, "Read six unknown values", v -> inspectCollar(true));
        forget = button(layout, "Forget remembered collar", v -> {
            if (probing || scanning) return;
            identity.edit().clear().apply(); reset(); refreshIdentity(); render();
        });
        status = text(layout, "Keep your collar nearby and tap Find my collar. No movement test is needed for a remembered collar.", 18);
        clear = button(layout, "Stop and clear", v -> reset());
        copyReport = button(layout, "Copy collar report", v -> previewReport(collarReport(), "copy"));
        shareReport = button(layout, "Share collar report", v -> previewReport(collarReport(), "share"));
        saveReport = button(layout, "Save collar report as text", v -> previewReport(collarReport(), "save"));
        text(layout, "To send here: tap Copy collar report, confirm Copy, return to your chat and paste. You do not need a screenshot.", 16);
        share = button(layout, "Other devices / individual reports", v -> review());
        button(layout, "Copy full diagnostic report", v -> previewReport(fullReport(), "copy"));
        text(layout, "Android requests Nearby devices and Location for BLE scanning/proximity evidence. The app has no Internet permission, GPS access, background scan or saved scan history. Only your confirmed collar name and address are saved privately on this phone; Forget removes them. Device names and Bluetooth addresses appear below and in reports, along with raw advertising data. Names are supplied by devices, not verified identities. Addresses may rotate. No automatic upload.", 15);
        results = text(layout, "No observations yet.", 15);
        results.setTextIsSelectable(true);
    }
    private void refreshIdentity() {
        String name = identity.getString("name", "");
        savedCollar.setText(name.isEmpty() ? "No collar remembered yet. Scan, then tap Remember my collar."
            : "Your collar: " + name + "\nOwner-confirmed; not authenticated.\n" + identity.getString("address", ""));
    }
    private boolean isRemembered(Evidence e) {
        return CollarIdentity.matches(e, identity.getString("address", ""), identity.getString("name", ""));
    }
    private void rememberCollar() {
        if (scanning || probing) return;
        List<Evidence> choices = ordered();
        if (choices.isEmpty()) { status.setText("Scan the near position first, then select your collar by name."); return; }
        String[] names = choices.stream().map(Evidence::title).toArray(String[]::new);
        new AlertDialog.Builder(this).setTitle("Select your collar")
            .setItems(names, (d, index) -> {
                Evidence chosen = choices.get(index);
                new AlertDialog.Builder(this).setTitle("Remember this as your collar?")
                    .setMessage(chosen.title() + "\nConfirm this is your collar using its name in the official app and your movement test. Saved only on this phone; no connection starts.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("This is my collar", (dialog, which) -> {
                        identity.edit().putString("address", chosen.address).putString("name", chosen.displayName()).apply();
                        refreshIdentity(); render();
                    }).show();
            }).setNegativeButton("Cancel", null).show();
    }
    private String collarReport() {
        if (snapshot != null) return snapshot;
        Evidence current = observations.values().stream().filter(this::isRemembered).findFirst().orElse(null);
        return "SpotOn Companion 0.6.0 — collar report\nCaptured: " + reportTime
            + "\nOwner-confirmed collar: " + identity.getString("name", "none")
            + "\nIdentity is not authenticated.\nConnection: " + connectionState
            + "\nBattery / GPS / fence status: unknown\n"
            + (current == null ? collarEvidence : current.summary()) + "\n\n" + serviceReport;
    }
    private String fullReport() {
        return (completedScan.isEmpty() ? ReportText.session(observations.values(), phase) : completedScan)
            + "\nOwner-confirmed collar: " + identity.getString("name", "none")
            + "\nNot authenticated.\n\n" + serviceReport;
    }
    private void inspectCollar(boolean reading) { inspectCollar(reading, null); }
    private void inspectCollar(boolean reading, Boolean compare) {
        if (scanning || probing) return;
        if (!acknowledgement.isChecked()) { status.setText("Confirm the collar is off the dog before connecting."); return; }
        if (!permitted()) { requestPermissions(PERMISSIONS, 1); return; }
        Evidence target = observations.values().stream().filter(e -> isRemembered(e) && SystemClock.elapsedRealtime() - e.lastSeenElapsed <= 60000).findFirst().orElse(null);
        if (target == null) {
            status.setText("Scan first (within the last minute). The remembered name and address must match a device in this session. If its address changed, confirm the collar again."); return;
        }
        if (compare != null) {
            confirmSnapshot(target, compare);
            return;
        }
        new AlertDialog.Builder(this).setTitle(reading ? "Run six read-only tests?" : "Inspect collar services?")
            .setMessage(reading ? target.title() + "\nRead only the six allowlisted unknown values, one at a time. Stop on any error. Keep collar off-dog and fence settings unchanged. Raw values may contain private identifiers; review before sharing. Cancel any Android pairing prompt. This has not been validated on your collar." : target.title() + "\nThis briefly connects and lists service metadata, then disconnects. No values, commands, pairing or subscriptions are requested. Keep the collar off the dog; fence settings stay unchanged. Cancel any unexpected pairing prompt. Stop if collar behavior changes.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton(reading ? "Run read test" : "Inspect services", (d, w) -> startProbe(target, reading, null)).show();
    }
    private void confirmSnapshot(Evidence target, boolean compare) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 16, 40, 16);
        text(form, target.title(), 16);
        EditText percent = new EditText(this);
        Spinner fence = new Spinner(this);
        if (compare) {
            text(form, "Enter what the official app just showed. Leave fence Unknown if unsure. Never change it for a test.", 16);
            percent.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            percent.setHint("Battery % (0–100)");
            form.addView(percent);
            text(form, "Fence in SpotOn", 16);
            fence.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Unknown", "Active", "Inactive"}));
            form.addView(fence);
            text(form, "Reads up to four undocumented fields. Matches can be coincidental. No raw field data in the snapshot.", 16);
        } else {
            text(form, "Only reads standard Battery Level if available. No custom reads.", 16);
        }
        text(form, "Off dog only. SpotOn has not confirmed that third-party reads are safe for containment. Cancel any pairing prompt and stop if behavior changes.", 16);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(compare ? "Compare with SpotOn" : "Standard battery")
            .setView(scroll).setNegativeButton("Cancel", null).setPositiveButton("Read once", null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            StatusCheck check;
            try {
                check = compare ? new StatusCheck(Integer.parseInt(percent.getText().toString()),
                    fence.getSelectedItem().toString()) : new StatusCheck();
            } catch (IllegalArgumentException exc) {
                percent.setError("Enter a whole percentage from 0 to 100.");
                return;
            }
            dialog.dismiss();
            startProbe(target, false, check);
        });
    }
    private void startProbe(Evidence target, boolean reading, StatusCheck check) {
        if (probing || scanning || !acknowledgement.isChecked() || !permitted() || !isRemembered(target)) return;
        if (SystemClock.elapsedRealtime() - target.lastSeenElapsed > 60000) {
            status.setText("Observation expired. Scan again before connecting."); return;
        }
        // Consume the scan after each attempt: retries require fresh observation.
        BluetoothManager manager = getSystemService(BluetoothManager.class);
        try {
            BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
            if (adapter == null || !adapter.isEnabled()) { status.setText("Bluetooth is unavailable."); return; }
            GattInventory transport = new GattInventory(this, adapter.getRemoteDevice(target.address), probeHandler);
            snapshot = null;
            completedScan = ReportText.session(observations.values(), phase);
            reportTime = timestamp(); collarEvidence = target.summary();
            connectionState = "Connecting for explicit test"; movement.setEnabled(false);
            probing = true; readValues.setEnabled(false); scan.setEnabled(false); remember.setEnabled(false); inspect.setEnabled(false); forget.setEnabled(false);
            share.setEnabled(false); setExportEnabled(false);
            final String targetTitle = target.title();
            serviceReport = "Service inspection in progress for " + targetTitle;
            probe = new DiscoverySession(transport, outcome -> {
                connectionState = "Disconnected — test finished at " + timestamp(); movement.setEnabled(true);
                probing = false; probeHandler.removeCallbacksAndMessages(null);
                serviceReport = "Service inspection target: " + targetTitle + "\n" + target.summary() + "\n" + outcome;
                if (check != null) snapshot = outcome + "\nCaptured: " + reportTime;
                observations.clear(); phase = 0;
                scan.setText(movement.isChecked() ? "Scan near position · 15 seconds" : "Find my collar · 15 seconds"); scan.setEnabled(true);
                readValues.setEnabled(true); remember.setEnabled(true); inspect.setEnabled(true); forget.setEnabled(true);
                setExportEnabled(true); share.setEnabled(false);
                status.setText(outcome + "\nCopy collar report to share the result. Scan again before another connection attempt.");
                results.setText(serviceReport);
            }, reading, check);
            status.setText(check != null ? "Reading once. Stop and clear cancels." : reading ? "Reading up to six unknown values. Maximum 50 seconds total; 5 seconds per read. Stop and clear cancels." : "Connecting for service metadata only. Maximum 20 seconds. Stop and clear cancels.");
            probeHandler.postDelayed(() -> cancelProbe("Connection/test reached its time limit."), reading || check != null ? 50000 : 20000);
            probe.start();
        } catch (RuntimeException error) {
            cancelProbe("Bluetooth permission or connection unavailable.");
            status.setText("Bluetooth permission or connection unavailable. No retry was made.");
        }
    }
    private void cancelProbe(String reason) {
        if (probe != null) probe.cancel(reason);
    }
    private boolean permitted() {
        for (String permission : PERMISSIONS)
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) return false;
        return true;
    }
    private void begin() {
        if (scanning || probing) return;
        movementMode = movement.isChecked();
        if (movementMode && phase > 2) return;
        if (!acknowledgement.isChecked()) { status.setText("Confirm the off-dog setup before scanning."); return; }
        if (!movementMode) { observations.clear(); phase = 0; }
        snapshot = null;
        connectionState = "Disconnected — no test this scan";
        completedScan = ""; serviceReport = "No service discovery attempted for this scan.";
        collarEvidence = "No remembered collar observed in this scan."; reportTime = timestamp();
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
            movement.setEnabled(false); scanning = true; scan.setEnabled(false); share.setEnabled(false);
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
                if (!movementMode) {
                    scan.setEnabled(true); scan.setText("Find my collar · 15 seconds");
                    boolean found = observations.values().stream().anyMatch(this::isRemembered);
                    status.setText(found ? "Your remembered collar was seen nearby. This is not a connection. Tap Compare battery & fence within one minute."
                        : "Scan complete. Tap Remember my collar to choose it by name. No connection was attempted.");
                } else if (phase < 3) {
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
            evidence.lastSeenElapsed = SystemClock.elapsedRealtime();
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
        if (movement != null) movement.setEnabled(true);
        if (scan != null) scan.setEnabled(!movementMode || phase < 3);
        if (share != null) share.setEnabled(!observations.isEmpty());
        setExportEnabled(true);
    }
    private List<Evidence> ordered() {
        List<Evidence> list = new ArrayList<>(observations.values());
        list.sort(Comparator.<Evidence>comparingInt(e -> isRemembered(e) ? 0 : 1)
            .thenComparing(Comparator.comparingInt(Evidence::contrast).reversed()).thenComparingInt(e -> e.label));
        return list;
    }
    private void render() {
        StringBuilder output = new StringBuilder();
        Evidence known = observations.values().stream().filter(this::isRemembered).findFirst().orElse(null);
        for (Evidence evidence : ordered()) {
            if (known != null && evidence != known) continue;
            if (isRemembered(evidence)) output.append("YOUR COLLAR — owner-confirmed, not authenticated\n");
            output.append(evidence.summary()).append("\n\n");
        }
        results.setText(output.length() == 0 ? "No advertisements received. Nothing identified." : output);
    }
    private void review() {
        if (scanning || probing || observations.isEmpty()) return;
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
        if (scanning || probing) return;
        ScrollView container = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(16 * getResources().getDisplayMetrics().density);
        content.setPadding(pad,pad,pad,pad);
        container.addView(content);
        text(content, report.equals(snapshot) ? "Snapshot only. Review the reference and test results before sharing." : "Report includes names, addresses, advertising data and any unknown raw read values. Review for private information before sharing. Nothing is uploaded automatically.", 16);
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
            status.setText("No sharing app is available. Use Copy collar report instead.");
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
            status.setText("File picker unavailable. Use Copy collar report instead.");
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
            status.setText("Could not save the report. The chosen file may be incomplete. Use Copy collar report instead.");
        }
    }
    private void reset() {
        cancelProbe("Stopped by owner."); stop(); observations.clear(); phase = 0; pendingSave = null;
        snapshot = null;
        serviceReport = "No service discovery attempted."; completedScan = "";
        scan.setEnabled(true); scan.setText(movement.isChecked() ? "Scan near position · 15 seconds" : "Find my collar · 15 seconds");
        acknowledgement.setChecked(false); share.setEnabled(false);
        connectionState = "Disconnected — no test since clear";
        collarEvidence = "No collar observation recorded."; reportTime = "Not scanned";
        status.setText("Tap Find my collar to scan again. Your remembered collar is retained."); results.setText("No observations yet.");
    }
    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        status.setText(permitted() ? "Permissions ready. Tap Scan to begin." :
            "Permissions denied. No scan started. Nearby devices and precise Location permissions are required for this proximity test.");
    }
    @Override protected void onPause() {
        cancelProbe("Discovery stopped because the app left the foreground.");
        if (scanning) {
            stop();
            observations.values().forEach(e -> e.samples.get(phase).clear());
            status.setText("Scan interrupted. Return to the current test position and tap Scan to retry.");
        }
        super.onPause();
    }
    @Override protected void onDestroy() { cancelProbe("Activity closed."); stop(); observations.clear(); super.onDestroy(); }
}
