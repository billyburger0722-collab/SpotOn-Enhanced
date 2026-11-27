# Security and privacy

The companion has no account login or server-side API. OS/browser device
permission and explicit off-dog consent gate connection. BLE device names and GATT
connections do not authenticate ownership or vendor identity; no proprietary
authenticated commands are implemented. Never bypass pairing or safety interlocks.

The development server binds only to 127.0.0.1, serves an explicit file allowlist,
rejects foreign Host/Origin values, disables framing/CORS and uses no-store.
It is a local development server, not an authenticated multi-user deployment.
If hosted remotely, use trusted HTTPS and appropriate access controls. Serve only
companion/; never the repo root, HA configuration or private diagnostics.

No external scripts, analytics, geolocation requests, raw device identifiers,
automatic uploads or persistent browser storage. Reports contain only allowlisted
status, standard battery level and its read time. Disconnect clears session data;
downloaded reports remain on disk until deleted. Browser Bluetooth permissions
can persist separately: revoke them in browser site settings when finished.

Existing Home Assistant authentication and cloud credentials remain untouched.
Protect HA accounts with strong authentication, restrict dashboard access, secure
backups and set appropriate recorder retention. Do not put credentials, API
responses, tokens, exact coordinates, fence geometry or identifying BLE captures
in issues or commits. Ignored private/ and diagnostics/ directories are a
convenience, not encryption. Review staged diffs before every commit.

No arbitrary GATT writes, notification subscriptions, firmware updates or fence
changes exist in the companion. Tones, warning, vibration, recall and correction
are disabled. Even read-only connections require off-dog testing because
model-specific side effects have not been excluded.

Report vulnerabilities privately to the repository owner through an available
private channel; do not include credentials or precise location in public issues.

## Android collector privacy

The separate Android 12+ utility has no INTERNET permission and no GATT connection
or pairing code. Android Nearby devices and Location permissions support scan and
proximity evidence; no GPS API is called. Reports omit addresses, raw names and
raw manufacturer bytes, but advertised UUIDs may still identify a device. Review
and share privately. No automatic upload, persistence or backup is enabled.

Version 0.2.1 adds explicit clipboard and user-selected text-file exports after
review. Clipboard contents and exported files are outside app memory; clearing a
scan does not delete those copies. Reports remain manual exports, not uploads.
