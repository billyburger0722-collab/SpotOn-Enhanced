# Roadmap

## 0.6.0 comparison milestone

Next check independent off-dog observations at different ordinary charge levels. Keep fence unknown pending reliable mapping and safety evidence. See [protocol](ANDROID-STATUS.md).

Branch: development/safe-bluetooth-foundation. Main and upstream license preserved.

## M1: foundation
- [x] Architecture audit and separate companion test harness.
- [x] User-selected BLE discovery, explicit connection and bounded diagnostics.
- [x] Optional standard battery read and sanitized reports.
- [x] Technical evidence, compatibility matrix, security and bench procedure.
- [ ] Android browser and off-dog hardware validation.

## M2: protocol evidence (hardware/vendor dependent)
- Privately record exact model, firmware and OS; distinguish BLE from Classic.
- Obtain supported UUIDs, authentication and telemetry contract from vendor.
- Verify connection does not interfere with active containment. Never deactivate
  a fence to enable discovery; stop if official pairing requires that.
- Establish semantics for GPS, battery and live fence status.
- Only implement audible tones after a documented authorized protocol and
  off-dog bench validation. Warning, vibration, recall and correction stay disabled.
- Evaluate manual feedback with fence active per model; no subscription bypass.

## M3: HA telemetry reliability
- Setup/unload/auth retry/WebSocket regression tests.
- Overall deadlines, diagnostic redaction and response shape validation.
- Source/timestamp/staleness-aware connection and fence status entities.
- Opt-in recorder history, retention and deletion documentation.
- Local GPS only if a vendor-supported authorized read protocol is established.

## M4: Android and independent tracking
- Android Chrome permission denial, app switching, radio loss and screen lock tests.
- Scan-only Android Java collector implemented; verify on hardware, then evaluate CompanionDeviceManager for future authorized connections.
- Separate GNSS plus LoRa tracker/receiver feasibility; no collar modification.

Release gate: automated checks pass, private fixture audit, cloud regressions,
dated hardware evidence for each claimed capability. Merge/release is later work.

### Device detail export (0.2.2)

Implemented names, addresses and advertising payload display/export with all observed devices included. Next hardware milestone: inspect the movement-matched device name and repeatable advertising evidence; do not equate these with authentication.

### 0.3.0 owner confirmation and GATT inventory

Implemented local owner confirmation and explicit metadata-only service discovery. Next milestone is an off-dog hardware report; do not add value reads or proprietary commands based solely on characteristic properties. See OWNER-COLLAR-DISCOVERY.md.

### 0.4.0 bounded unknown-value reads

Implemented explicit off-dog six-read test, preserving unknown semantics. Next milestone: inspect private hardware output and identify meanings from reliable evidence; do not enable corrections or infer telemetry from byte shape alone.

### Post-0.4.0 evidence review

- Completed: owner-run discovery, 11-service inventory, six successful reads; observed serial/address correlations and candidate software format recorded without personal data.
- Added: offline decoder with synthetic tests; current compatibility matrix and unsent vendor protocol request.
- Next: obtain a justified read-only telemetry mapping before expanding hardware tests. No new read target selected solely from property flags. User need not run another scan now.

### 0.5.0 Companion usability

Implemented single-scan discovery, remembered-collar priority, short reports, interpreted device-info labels and dedicated release signing. Future updates keep app identity and signing key. Next checks: physical UI and in-place update behavior; telemetry still awaits protocol evidence.
