# Testing and bench records
## Companion 0.6.0 (version code 7)

[Android run 50520323660](https://github.com/billyburger0722-collab/SpotOn-Enhanced/actions/runs/50520323660) on dd7fc71 passed 38 unit tests, debug and release lint gates, packaging and pinned signing verification. 26 local Node tests passed. Release APK SHA256 is 690108521a1501a57d8e182a63075a50c061c6687bd6b4c403da08d08fedbcb7.

New synthetic tests cover flags and targets, standard percentage validation, comparison output, denial and invalid input. No phone upgrade, Omni comparison read, subscription-free access or containment continuity has been verified. See [test procedure](ANDROID-STATUS.md).

## Reproduce offline checks

Node 22+ (tested with 24.22.3), Python 3.14 for the isolated fence regression suite.
No npm packages or cloud credentials are needed.

```sh
node --test tests/bluetooth.test.mjs tests/server.test.mjs
node --check companion/app.mjs
node --check companion/bluetooth.mjs
node --check tools/serve.mjs
python -m unittest discover -s tests -p 'test_*.py'
python -m compileall -q custom_components
```

npm test and npm run check are aliases when npm is installed. On this development
machine npm/python PATH commands were unavailable; Node was run directly and
Python was invoked from the installed Python314 directory.

## Record: 2026-11-27

- 17 Node tests PASS: chooser permission scope, no auto-connect, acknowledgement,
  battery read allowlist, malformed values, unavailable service, permission/error
  redaction, unsupported browser, concurrency, timeout, late connection cleanup,
  disconnect during read, cancellation before connect starts, and loopback server access restrictions.
- 3 Python tests PASS: synthetic fence ring closure / coordinate ordering,
  malformed/truncated input and out-of-range coordinates.
- JS syntax and Python compile checks PASS.
- Desktop Chrome UI smoke PASS: app initializes, report preview opens, all command
  controls disabled. A 390 x 844 viewport rendered with no horizontal overflow
  (375px content/scroll width). This is viewport emulation, not Android hardware.
- No BLE scan, pairing, collar connection, cloud login or firmware action performed.
- Full HA runtime, HACS/Hassfest remote CI and actual Android/BLE hardware are not
  represented by the local test results.

## Off-dog bench procedure (not yet performed)

1. Use an owned collar off the dog. Record model, firmware, OS/browser and date in
   ignored private/. Record subscription state without credentials.
2. Observe current containment state in the official app. Do not change it.
   Stop if discovery or pairing requires deactivating a fence.
3. Open the companion on localhost or trusted HTTPS. Choose the known owned
   device; names are hints only. No link is made until Connect is selected.
4. Acknowledge off-dog testing, then connect using normal OS pairing if required.
   Stop on unexplained behavior, authentication failures or containment changes.
5. Try the standard battery read once. Missing service means unsupported/unknown;
   it is not permission to probe arbitrary characteristic values.
6. Disconnect. Verify the official app and original fence configuration still
   behave as before. Record observed results, not assumptions.
7. Test denial/cancellation, out-of-range loss and recovery as separate cases.
   Do not perform audible-tone tests until a supported protocol is established.
8. Review sanitized report before sharing; never upload raw Bluetooth/cloud logs.

## Hardware record template

| Field | Value |
|---|---|
| Date / tester | Pending |
| Model / firmware / OS | Pending; no serials |
| Subscription / fence state before | Pending |
| Browser discovery / pairing | Not tested |
| Standard battery service | Not tested |
| Fence state after / anomalies | Not tested |
| Vendor protocol reference | Not available |
| Sanitized evidence / result | Pending |

Release requires actual model-specific records and HA regression validation.

## Hosted phone preview — 2026-11-27

GitHub Pages deployment 46051711179 completed successfully from the isolated
companion-only branch. HTTPS index.html, app.mjs, bluetooth.mjs and style.css
returned HTTP 200 and matched the tested local files. Hosted desktop Chrome
initialized successfully with controls disabled. All 17 Node tests passed again.
This verifies hosting only; physical Omni and Android testing remain pending.

## Android signature collector build — 2026-11-27

GitHub Actions run 46054589445 passed testDebugUnitTest, lintDebug and assembleDebug
for source d6e236f2e96ff231db122174424a8f2c5d6b1cc7. Seven JVM tests passed. Lint had zero blocking
errors and 20 warnings (SDK target, data extraction configuration, icon and text
localization). No emulator/physical Android launch or Omni scan has been verified.
18 local Node tests passed, including the no-network/no-connection policy check.

APK SHA-256: 6021341980126cbe642b8b1da17262e1d5abfdf59b9c52b4fadde2cdbe6c5d0c
The downloaded artifact ZIP matched GitHub's recorded SHA-256 before extraction.
This is a debug-signed research build; physical scan results remain pending.

## Report sharing 0.2.1 — 2026-11-27

Android run 46070940234 passed testDebugUnitTest, lintDebug and assembleDebug at
source 4a26383398eea21c7374a59a3f7786eedd307a66. All 11 JVM tests passed; lint
reported no blocking errors and 28 warnings. No physical Android export test has
been performed. The debug build uses a separate package ID and installs alongside
0.2.0 without requiring its removal; in-memory scan data is not transferred.

22 local Node tests passed, including clipboard rejection, missing share support
and share cancellation. Browser Copy report was clicked in desktop Chrome and
reported successful copying. Browser text-download observation timed out, so a
completed file download was not verified in that UI check.

APK SHA-256: b20c455a854811e3861565fa0faff559e589a8bedb8165b8468c311eb725598e
Artifact ZIP digest matched GitHub's recorded digest before extraction.

## Android 0.2.2 device details

Added synthetic tests for full names/addresses/payload export, all-device inclusion, unnamed fallback, bounded names and control-character escaping. No user Bluetooth report is stored in the repository. Android CI run 46073223102 (commit 7761907) passed: 14 JVM tests, zero failures, APK assembly successful; lint has 28 non-blocking warnings. All 22 local Node tests passed. Foundation and HA validation also passed. Initial run 46073042216 failed an outdated full-report assertion with malformed Unicode; corrected before publication. Physical Android UI and Omni identity remain hardware-dependent.

Published APK: `spoton-devices-0.2.2.apk`; SHA256 `a485b115a87476ea1dd9ca807dfd96436022b04644ffeef9343e271c9ac3b209`. Previous APK links preserved. Home Assistant code, upstream license and main branch unchanged.

## Android 0.3.0

22 local Node tests pass, including an all-Java-source guard against characteristic/descriptor value operations, writes, notification setup, bonding and location requests. Eight new JVM tests cover discovery lifecycle, timeout/late callbacks, cancellation, errors and exact owner-record matching. Android run 46074866327 (commit 7d8f455) passed compilation, 22 JVM tests (zero failures), lint (37 non-blocking warnings) and APK assembly. Artifact ZIP digests verified. Real Omni connection behavior and Android UI remain unverified; metadata presence is not proof of working GPS or controls.

0.3.0 APK SHA256: `69af11d14f1b2b43384520c147e1daa07488347d538517d954954685148fbb70`. Deployment preserves all previous APK links. Main, HA components and upstream license unchanged.

## 0.4.0 read experiment

Owner reports 0.3.0 service discovery succeeded with no abnormal behavior observed; containment continuity was not independently verified. No personal report or device identifiers committed. Added seven read-session tests for allowlist, sequencing, duplicates, errors, cancellation, rejected reads, null/oversized values and metadata-only mode. 22 local Node tests passed. Android CI run 46077946943 (commit bcfa662) passed: 29 JVM tests, zero failures, APK build and lint completed (36 non-blocking warnings). Artifact ZIP digests verified. Real reads, UI and Android pairing behavior remain hardware-dependent.

0.4.0 APK SHA256: `5ed9a7270eef234cb1e2ece578c291b78b1cd38e9bc132f1bfbbeb36f49064f0`. Main, existing HA code and license unchanged; earlier APK links preserved.

## Device-information evidence review

Owner reported 6/6 successful reads with no abnormal behavior noticed. This does not verify containment continuity or operation without a cellular plan (plan state unknown). Serial/address match one collar; software candidate matches official 1.5.3.0. No personal values stored in fixtures. Offline decoder adds four synthetic tests covering interpretation labels, unknown fields/lengths, malformed/duplicate records and other-service exclusion. All 26 Node tests pass. Android code/read allowlist unchanged, so no new APK build is required.

## 0.5.0 Companion

26 local Node tests passed. Four new JVM cases exercise unsigned serial decoding, exact address length/order, tentative software version and unknown-field handling with synthetic bytes. Existing read allowlist and limits unchanged. CI run 46093437643 (commit 3ca4850) passed compilation, 33 JVM tests, debug/release lint (37 warnings each; no blocking errors), release signing and pinned certificate verification. Artifact ZIP digests verified. Physical UI and upgrade install remain unverified.

0.5.0 APK SHA256: `43f67f0884a41d777a0994e53096de4e7d7d9584eed3e2c8f460e96ad318f864`. Signing fingerprint matches ANDROID-UPDATES.md. No private signing material or device identifiers committed. HA code, main and license unchanged.
