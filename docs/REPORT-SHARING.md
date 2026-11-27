# Sharing Bluetooth reports

## Android: SpotOn Reports 0.2.1

Download the new research APK from the preview page. It installs alongside the
older SpotOn Identifier, under a separate application ID, because the earlier
debug build's signing key was ephemeral. Do not uninstall the older app to install
this one. Existing in-memory scans are not transferred between apps; a fresh scan
in SpotOn Reports is needed for a new report.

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
candidate count, even for empty/partial scans. Up to ten candidates are included,
ordered by movement contrast; the report explicitly says when it is truncated.
Use **Individual candidate reports** for any candidate omitted from that summary.

Raw addresses, names, manufacturer bytes and GPS remain omitted. Service UUIDs
can be identifying; review and share privately. Copy puts the reviewed report on
the system clipboard (marked sensitive for supported Android versions); saved or
shared copies remain outside the app until you delete them. No automatic upload.

## Browser companion

The existing HTTPS page now has **Copy report**, **Share report**, **Save report
as text**, and **Download JSON**. If browser clipboard/share support is absent or
denied, a selectable text box appears for manual copying. Browser reports describe
that browser session only; they cannot read the native app's scan results.

## Validation boundary

Report formatting is unit-tested for empty, partial, bounded and candidate reports.
Browser clipboard and share failure handling are exercised with mocked APIs.
Native Android clipboard, share targets and document providers still need testing
on the user's device. No real Bluetooth observations are used in automated tests.
