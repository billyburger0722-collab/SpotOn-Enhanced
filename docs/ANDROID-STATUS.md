# Companion 0.6.0 · Offline Bluetooth comparison

SpotOn support confirmed that its app shows battery percentage and fence activation while Bluetooth is connected. Subscription requirements, transport details, third-party authentication and safe coexistence were not confirmed. This build uses no internet permission, login, plan check or cloud calls. It cannot verify whether the collar has a subscription. A test with a subscribed collar does not establish subscription-free access.

## One off-dog test

1. Keep the collar off the dog, well inside the fence. Never depend on the collar for containment during a test. Leave all fence settings and safety features alone. Skip testing if another connection could interfere with required monitoring.
2. Note the current percentage and fence indication in the official app, if visible. Return to Companion. Never unpair, reset, stop containment or force a connection. If SpotOn holds the connection and the scan fails, stop.
3. Confirm the off-dog box and tap **Find my collar**. Confirm the name and address on the phone. If necessary use **Remember my collar** once. Owner selection does not authenticate the device.
4. Within one minute tap **Compare battery & fence**. Enter the observed percentage and select the observed fence state or Unknown. Tap **Read once**. Stay in the foreground. Cancel any unexpected pairing prompt. Stop if behavior changes or access fails.
5. After disconnect, **Copy collar report** before scanning again. Check the preview starts with Bluetooth snapshot. This short report excludes device identifiers, nearby devices and raw multi-byte values. Full diagnostics and legacy six-read reports can contain sensitive information. Verify normal operation using SpotOn.
6. If there were no problems, compare again later at a naturally different charge. Never drain the battery or change fence state for evidence. Record whether a subscription was active separately. Do not share account details or coordinates.

## What the results mean

**Check standard BLE battery** is a separate one-read option for a fresh scan. It requires exactly one primary 180F service and one 2A19 level characteristic with READ or READ + NOTIFY. It accepts one byte from 0 through 100 per the [Bluetooth Battery Service](https://www.bluetooth.com/wp-content/uploads/Files/Specification/HTML/BAS_v1.1/out/en/index-en.html). The previously reported Omni inventory lacked this service. Missing or rejected reads give no percentage and never start custom reads.

**Compare battery & fence** uses only the two custom services whose entire observed characteristic lists were readable with notification capability and no writable fields. The owner requested a direct comparison after support confirmed both indicators in the official app. This selection limits scope. There is no vendor confirmation of these fields' purpose or safety. See [full service UUIDs](OMNI-PROTOCOL-EVIDENCE.md).

| Service prefix | Exact characteristic prefixes with same UUID tail | Required properties |
|---|---|---|
| 04fa0000 | 04fa0004, 04fa0008, 04fa000c | 0x12 |
| c4f80000 | c4f80004 | 0x12 |

Reads run sequentially once. No notification subscriptions, descriptor writes, commands, explicit pairing or retries. A missing, ambiguous or changed target, error, bonding prompt detected by Android, timeout (5 seconds per read, 50 total), or backgrounding ends the attempt. Android may cache metadata. A partial report does not establish success for unread fields.

A % match@2 means byte index 2 equaled the entered percentage. Only the first 32 bytes are compared. A single-byte 0 or 1 is listed as binary only when a fence reference was supplied. It may represent an unrelated flag. Other encodings may be missed. No matches does not prove the data is inaccessible. One snapshot or an unchanged fence cannot validate a mapping. No result here establishes containment safety.
