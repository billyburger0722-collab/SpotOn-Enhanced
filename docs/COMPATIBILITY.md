# Compatibility and protocol evidence

Reviewed 2026-11-27. **Owner-run tests on one Omni have succeeded for discovery, connection, service enumeration and six device-information reads.**
See [protocol evidence](OMNI-PROTOCOL-EVIDENCE.md). Other models, telemetry and containment continuity are unverified. Historical release sections below describe their original validation boundary.

| Capability | Implementation / evidence | Status |
|---|---|---|
| Authorized cloud location / refresh | Original HA REST and WebSocket integration retained | Existing; not live-tested in this work |
| Cloud battery and last update | Original HA sensors retained | Existing; not live-tested |
| Cloud location history | New example uses HA recorder and map history | Configuration example; requires local setup |
| BLE discovery | Browser chooser; name prefixes are hints, optional all-device chooser | Implemented; identity unverified |
| BLE connection | Explicit off-dog acknowledgement, timeout, disconnect | Owner report confirms one Omni connection; containment continuity unverified |
| BLE battery | Standard 0x180F / 0x2A19 only for decoded percentage | Implemented conditionally; SpotOn support unknown |
| BLE RSSI / raw advertising / full service inventory | Android collector and GATT inventory | Owner-run reports received; 11 services enumerated |
| Local GPS coordinates | No supported vendor read contract established | Unavailable |
| Local fence state | No supported read protocol established | Unknown; never infer from BLE connection |
| Dedicated alert / warning tones | No verified command UUID/payload/authentication | Disabled |
| Vibration / correction | No verified safe command protocol | Disabled |
| Recall / manual feedback with fence active, no subscription | Current vendor material places these in cellular features | Unsupported by evidence; disabled |
| Standalone Android research app | [Companion 0.6.0](ANDROID-STATUS.md) adds four experimental comparison reads to earlier diagnostics | Earlier six device-info reads succeeded on one Omni. New comparison untested on hardware |
| LoRa tracking | Separate GNSS tracker + receiver concept | Not implemented; independent of SpotOn |

## Model and platform matrix

| Model / platform | Evidence | Required validation |
|---|---|---|
| Legacy SpotOn (2020 vendor video) | Vendor says Bluetooth disconnects when map activates | Do not follow deactivation steps; active-fence coexistence unverified |
| Omni | Current vendor connectivity explanation, no public GATT contract found in reviewed sources | Model/firmware, transport, pairing, read-only battery, coexistence |
| Nova | Current vendor connectivity explanation, no public GATT contract found in reviewed sources | Same checks; no assumption of Omni protocol compatibility |
| Desktop Chrome on Windows | UI and mobile viewport smoke-tested; API detected | Real adapter/device read |
| Android Chrome | Web Bluetooth is documented by Chrome | Physical Android permission, connection and lifecycle tests |
| iOS / browsers without Web Bluetooth | Runtime unsupported message | Use existing HA dashboard; no BLE claim |
| Bluetooth Classic-only devices | Web Bluetooth is BLE GATT | Unsupported; do not invent a BLE bridge |

## Primary sources and implications

- [SpotOn connectivity](https://spotonfence.com/blogs/training-tips/connecting-with-cellular):
  containment does not require cellular. Current documentation places location,
  recall and manual feedback behind a cellular plan. This does not establish a
  subscription-free Bluetooth telemetry API.
- [SpotOn subscriptions](https://spotonfence.com/pages/subscription):
  distinguishes fencing/training without a plan from tracking features.
- [Legacy vendor Bluetooth video](https://www.youtube.com/watch?v=BcmMyUcLfcg):
  describes map activation disconnecting Bluetooth. Historical, model-specific;
  not proof of current-model behavior.
- [Chrome Web Bluetooth](https://developer.chrome.com/docs/capabilities/bluetooth):
  secure context, user gesture and device chooser; permission applies to named
  services. It is not unrestricted GATT enumeration.
- [Android permissions](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions):
  modern Android uses runtime scan/connect permissions; older versions differ.

## Protocol investigation next steps

Ask SpotOn for an authorized SDK or protocol: supported models/firmware, BLE vs
Classic, advertising identity, service/characteristic UUIDs, pairing/authentication,
read semantics, subscription constraints and containment coexistence guarantees.
A GATT link or a name match is not proof of owner authorization. Use the normal
OS/vendor pairing process only; never extract keys or tokens from the official app.

Keep private model/firmware notes in ignored private/. Do not publish captures,
serials, names, addresses or location. Inspect only documented read services.
Android releases now enumerate service metadata and allow six explicit device-information reads. Other custom reads and all commands remain outside the allowlist.
No active-fence command experiment is justified by the evidence so far.

## Android 0.2.2 device details

Scan advertisements expose names only when advertised; unnamed devices cannot be identified by this app. Addresses can rotate. Manufacturer/service data are evidence, not authenticated product identity. No verified Omni protocol or signature has been added.

## 0.3.0 metadata discovery

Android 12+ connection and service enumeration implemented, not verified on Omni hardware. No automatic Omni authentication, characteristic values, GPS or manual feedback support. Saved labels are owner confirmation only.

## 0.4.0 read experiment

The six read-only characteristics of observed service 10ad0000-57a7-4e61-9b8c-811bc53f72fd are explicit experimental targets, not known telemetry. No verified battery/GPS/fence/control mapping. Exact properties must remain 0x02. Android may initiate authentication internally; the app stops on reported bonding or any read error and never requests a bond itself.

## Current evidence after owner tests

Serial and address correlate on one device; software-version parsing is tentative. App version is distinct from collar software. No further service read has a verified semantic contract. See OMNI-PROTOCOL-EVIDENCE.md and the unsent VENDOR-PROTOCOL-REQUEST.md.

## 0.5.0 Companion

Android 12+; new stable package for future updates. One-time installation and collar confirmation required from previous debug apps. One scan replaces the default three-phase flow; hardware functionality and six-read allowlist unchanged. See ANDROID-UPDATES.md.
