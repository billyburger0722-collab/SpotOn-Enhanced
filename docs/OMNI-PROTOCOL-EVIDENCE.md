# Omni protocol evidence — 2026-11-27

**Follow-up** — [Companion 0.6.0](ANDROID-STATUS.md) adds two separate opt-in test plans after the support response. Earlier decisions below describe the 0.4.0 evidence. No vendor field mapping has been verified.

## Scope and hardware record

Owner-supplied Android reports show BLE discovery, an explicitly selected GATT connection, 11 services, and successful reads of the six allowlisted characteristics on one owner-confirmed Omni. The owner reports software 1.5.3.0 and official phone app 2.1.4. These are different version domains. Android model/OS, hardware revision, cellular-plan state, independent containment continuity and behavior on other collars remain unverified. No visible abnormal behavior was reported during discovery or reads; this is an observation, not a containment safety certification.

No raw owner report, serial, Bluetooth address, pet name, SIM/modem identifiers or GPS coordinates is committed here. Protocol UUIDs and generic interpretation rules are included; all automated fixtures are synthetic.

## Device-information service

Service: `10ad0000-57a7-4e61-9b8c-811bc53f72fd`. Suffixes below use that same UUID base. All six reported properties were exactly 0x02 (READ). Successful reads on this connection do not establish that authentication is never required.

| Characteristic | Observed size | Interpretation | Evidence limit |
|---|---:|---|---|
| 0004 | 4 bytes | Unsigned little-endian serial candidate | Decoded number matches owner-confirmed serial on one collar |
| 0006 | 37 bytes | Unknown structured identifier-like data | Prefix, text and terminator observed; do not assign ICCID/IMEI labels without validation |
| 0008 | 6 bytes | Reverse byte order matches observed Bluetooth address | One device correlation; not authentication |
| 000c | 7 bytes | Reverse first four bytes gives collar software version | Matches 1.5.3.0 once; last three bytes unexplained; not a universal decoder |
| 0010 | 2 bytes | Unknown | Not established as hardware revision, state, battery or flags |
| 0012 | 26 bytes | Printable module-version-like text | BG77 family string consistent with Quectel documentation; field role inferred |

The candidate software format is byte reversal, not BCD or an assumed integer split. Preserve exact length checks. A phone app version cannot validate a collar firmware field. This block appears to hold device information; no live telemetry semantics have been established.

## Remaining service inventory and decision

The report includes standard 1800/1801 services plus these custom services. Neither service presence nor READ/NOTIFY/WRITE property bits establishes purpose, harmlessness, authentication rules or active-fence compatibility.

| Full service UUID | Observed operations | Current decision |
|---|---|---|
| da2f0000-ca33-404e-84bd-337df455ebb0 | Write / write-without-response | No experiment; unknown commands |
| 23230000-e480-4bcb-a415-cf2a551ae9d4 | Read+write | No experiment; unknown semantics |
| 73ed0000-afef-4b52-a62f-e27395f1662d | Mixed read/write/notify | No expansion based solely on properties |
| 04fa0000-afaf-484f-bdc9-223364570ab5 | Three read+notify fields | Possible future telemetry investigation, not evidence of GPS/battery |
| d6580000-50f5-40da-8aeb-fad9653de1aa | Mixed read/write/notify | No command guesses or notification subscriptions |
| 40ec0000-963b-4979-99fa-1161cf16aa0b | Mixed write/read/notify | No experiment; unknown semantics |
| 1cd10000-501a-4a55-a9b0-7d451f090a65 | Mixed; 0014 is READ-only | READ-only flag alone does not justify selecting it |
| c4f80000-b431-42a8-86a3-e2b19908d254 | One read+notify field | No meaning established |

No standard Battery Service 180F appears in this particular inventory. That does not establish that battery data is unavailable through another service. No value in the six-read result has been identified as GPS, battery or fence state.

## Research record

On 2026-11-27, exact UUID searches for all nine custom service UUIDs did not locate a relevant public protocol description in returned results. Searches can miss unindexed/private material; this is not proof that documentation does not exist. An unrelated Flutter package called omni_ble is not evidence of a SpotOn SDK.

Primary sources reviewed:

- [SpotOn subscription guidance](https://spotonfence.com/pages/subscription): distinguishes containment without a plan from tracking/manual feedback features. Does not specify a local BLE telemetry contract or prove that local GPS access is impossible.
- [SpotOn collar software guidance](https://spotoncollar.freshdesk.com/support/solutions/articles/47001275745-how-do-i-update-my-collar-to-software-1-5-3-0): directs owners to Collar Settings / Current Version; identifies Omni 1.5.3 or higher in its June 2026 text. This investigation does not require an update.
- [Quectel BG77 certification test report](https://fcc.report/FCC-ID/XMR201912BG77/4796830.pdf): identifies BG77LAR02A04 as BG77 software. This supports a module-family inference, not a collar telemetry mapping.
- [Android characteristic properties](https://developer.android.com/reference/android/bluetooth/BluetoothGattCharacteristic): describes operation flags; not application meaning.
- [SpotOn contact page](https://spotonfence.com/pages/contact-us): official route for requesting protocol guidance.

## Next justified step

Keep the six-read allowlist unchanged. Ask for a supported read-only mapping for battery, GPS fix/coordinates and active fence status, including units, byte order, authentication and safe coexistence with containment. An unsent request is in VENDOR-PROTOCOL-REQUEST.md. Do not switch off a fence, initiate firmware updates, write unknown values, subscribe to unknown notifications or bypass access controls to discover semantics.

The next hardware test requires a defined target and reason: for example, a documented battery read compared with the official app at two ordinary charge levels. One matching small integer is not sufficient. Do not induce low battery, boundary crossings or corrections for validation. Until evidence supports a new target, no further user scan is needed.

## Offline decoder

`node tools/decode-device-info.mjs private/report.txt` summarizes already collected successful 0.4.0 read lines. It never connects to a collar, uploads, or saves output automatically. The console summary may contain your serial/address; keep it private. Unknown identity-like bytes remain in the original report and are not repeated in this summary. Malformed lengths/duplicate characteristic records are rejected. Interpretation labels retain their one-device/tentative scope.
