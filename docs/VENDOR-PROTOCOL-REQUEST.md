# Draft request to SpotOn — NOT SENT

Suggested channel: https://spotonfence.com/pages/contact-us

Subject: Supported read-only Bluetooth access for an owner-operated Omni collar

I own an Omni collar running software 1.5.3.0 and use the SpotOn Android app 2.1.4. I am developing a Home Assistant companion that preserves the existing containment system and authorized cloud features.

With the collar off the dog, I have successfully performed Bluetooth service discovery and read device-information characteristics. I have not written commands, subscribed to notifications, modified firmware or bypassed authentication. I would like supported documentation before testing additional functionality.

Could your technical team clarify:

1. Is an authorized local Bluetooth SDK or GATT protocol available for Omni? Which firmware versions are supported?
2. Are battery level, GPS fix/coordinates and active fence status available as supported read-only Bluetooth fields? If so, what are the service/characteristic UUIDs, data formats, units, timestamps and validity rules?
3. What normal pairing/authentication flow is required, and which local features require a cellular subscription?
4. Can an owner-authorized Bluetooth connection and these reads coexist with an active fence without reducing or interrupting containment?
5. Are dedicated audible alert/recall functions supported over Bluetooth independently of vibration/static correction, and under what safety/subscription constraints? I will not test unknown command payloads.

I can provide a service UUID inventory privately if useful. Please do not recommend disabling containment or modifying firmware for this integration; unsupported capabilities can remain disabled.

Thank you.

---
This draft contains no owner/device serial, Bluetooth address, account credentials, location or SIM identifiers. It has not been emailed or submitted.
