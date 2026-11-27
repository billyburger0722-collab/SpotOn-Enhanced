# Sharing Bluetooth reports

## Android: SpotOn Devices 0.2.2

Download the new research APK from the preview page. It installs alongside the
older SpotOn Identifier and SpotOn Reports, under a separate application ID, because the earlier
debug build's signing key was ephemeral. Do not uninstall the older app to install
this one. Existing in-memory scans are not transferred between apps; a fresh scan
in SpotOn Devices is needed for a new report.

After scanning, tap **Copy Bluetooth report**, review the text, then confirm
**Copy report**. Return to this chat and paste it into the message box. A status
message tells you when copying succeeded. No screenshots are required.

**Share Bluetooth report** opens Android's share sheet after review. Selecting
a share target does not prove delivery. **Save report as text** uses Android's
file picker to save a UTF-8 .txt file at a location you choose; no broad storage
permission is requested. Cancelling does not discard the current scan. If Android
recreates the app during export, it may lose the in-memory snapshot and asks for
a retry instead of claiming success.

Whole-session reports include position count, observed-device count and movement
candidate count, even for empty/partial scans. All observed devices (up to the scan limit of 100) are included, ordered by movement
contrast. Individual candidate reports remain available for shorter messages.

Advertised names, Bluetooth addresses, service UUIDs, latest manufacturer payloads
and latest service data are displayed and exported. Names are self-advertised and
addresses may rotate; neither authenticates Omni. Devices without names are marked
unknown. Up to eight distinct names per device are retained. Control characters
in names are escaped to prevent forged report lines. No GPS or account login is
collected. Copy puts the reviewed report on
the system clipboard (marked sensitive for supported Android versions); saved or
shared copies remain outside the app until you delete them. No automatic upload.

## Browser companion

The existing HTTPS page now has **Copy report**, **Share report**, **Save report
as text**, and **Download JSON**. If browser clipboard/share support is absent or
denied, a selectable text box appears for manual copying. Browser reports describe
that browser session only; they cannot read the native app's scan results.

## Validation boundary

Report formatting is unit-tested for empty, partial, all-device and candidate reports, including name control-character escaping and full advertising fields.
Browser clipboard and share failure handling are exercised with mocked APIs.
Native Android clipboard, share targets and document providers still need testing
on the user's device. No real Bluetooth observations are used in automated tests.

## Android 0.3.0

SpotOn Explorer adds owner-confirmed collar labels and service metadata to the same copy/share/save flow. See [collar discovery instructions](OWNER-COLLAR-DISCOVERY.md). Earlier scan-only APKs remain available.

## 0.4.0 read results

SpotOn Reader includes unknown hex values in the reviewable copy/share/save report. Raw values may contain identifiers or other private information; review before exporting. No automatic upload or repository storage. The completed scan summary is retained after the test.
