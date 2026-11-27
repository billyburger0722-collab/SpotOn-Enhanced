# Android and independent tracking evaluation

## Android

For the hosted Omni bench test, use [the phone test guide](PHONE-TEST.md).


The first deliverable is a responsive browser companion, not a standalone APK or
installable offline PWA. No service worker is installed. Android Chrome is the
initial target because its documented Web Bluetooth support allows a chooser and
GATT reads over a secure origin. Phone hardware testing remains pending.

Run the loopback server on the development PC. For Android testing, use an
owner-approved USB debugging connection and `adb reverse tcp:8787 tcp:8787`,
then open http://localhost:8787 on the phone. This is a setup option, not an
action performed during development. Remove the reverse mapping afterward.
Alternatively deploy only companion/ to a trusted HTTPS origin under your control.
The loopback server intentionally does not bind to the LAN; plain HTTP on a LAN
IP does not meet the secure-context requirement. Never bypass TLS warnings.

A separate Java scan-only Android 12+ research app is now implemented in android/; see [identification evidence](OMNI-IDENTIFICATION.md). It collects advertisements without connecting. A future native Kotlin application becomes useful for foreground GATT lifecycle control,
CompanionDeviceManager association and richer diagnostics, but cannot create a
missing vendor protocol. Use Android scan/connect permissions appropriate to the
OS, explicit association, no silent pairing, no background tracking by default.
Do not claim neverForLocation without reviewing actual location use. Store any
future account tokens in platform-protected storage; prefer authenticated HA
access over duplicating SpotOn credentials. No browser localStorage tokens.

Source: [Android Bluetooth permissions](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions).
Native background support, screen-lock behavior and a signed build are future
deliverables requiring device testing.

## Separate GNSS + LoRa tracker

Feasible investigation path: an independent battery-powered GNSS/LoRa tag sends
timestamped coordinates to an owner-controlled receiver, which can later publish
to HA through an authenticated local adapter. It must not connect to SpotOn
firmware, correction contacts, charging pins or containment logic.

This is a second tracker with its own weight, enclosure, battery and GNSS fix.
No equipment was purchased or selected and no range is guaranteed. Validate
antenna placement, body shielding, terrain, packet loss, update interval, battery
life and appropriate regional radio settings before selecting hardware. Use an
off-dog test first. Do not label missing packets as proof of an escape.

Meshtastic is one candidate software stack, not an implemented integration.
Default channel keys are public. Use private keys, restrict position sharing,
disable unwanted MQTT uplinks and protect exported channel QR codes. Verify
current firmware encryption and authentication options before deployment.

Sources: [Meshtastic privacy configuration](https://meshtastic.org/docs/configuration/tips/),
[encryption](https://meshtastic.org/docs/overview/encryption/).
