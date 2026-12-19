# Changelog

## Companion 0.6.0 research

Separate standard battery read and experimental offline comparison with manually entered battery and fence references. Added snapshot-only sharing. No fence decoder or controls.

## 0.1.0-dev — 2026-11-27

- Audited upstream d42ec53 and created a separate development branch.
- Preserved original Home Assistant integration, overlay and MIT license.
- Added responsive local Web Bluetooth discovery/connection diagnostics.
- Added guarded standard battery read, disconnect cleanup, timeouts and
  identifier-free reports. No proprietary services or command writes.
- Added loopback-only static server, 17 Node tests, 3 fence decoder regressions
  and CI test workflow alongside existing HACS/Hassfest validation.
- Added HA recorder/map dashboard example, roadmap, compatibility evidence,
  Android/LoRa evaluation, security guidance and off-dog testing procedure.
- Desktop Chrome layout smoke-tested; collar, Android hardware and full HA
  runtime unverified. GPS and all audible/correction controls remain unavailable.

## Phone preview — 2026-11-27

- Published only static companion files to an isolated GitHub Pages branch with
  HTTPS enforced; main and the HA integration remain unchanged.
- Added the Omni phone bench-test guide. Verified deployed assets match local
  source and the hosted UI initializes. Physical collar compatibility is pending.

## 0.2.0-research — Android identification collector

- Added Android 12+ foreground BLE scan utility with three timed near/away/near
  measurements, manufacturer ID/length and service UUID evidence.
- No GATT connections, pairing, network permission, GPS API or collar commands.
- Explicit report review/share; addresses stay in session memory, raw names and
  manufacturer bytes are not exported. Stop/clear removes the session.
- Movement candidates remain unverified. No authoritative Omni-specific signature
  was established from public sources; owner-attributed bench evidence is required.
- Added seven JVM heuristic tests, Android CI build/lint and a local safety-policy
  check. Physical Android and collar tests are still pending.

## 0.2.1-research — explicit report sharing

- Added prominent Android Copy, Share and Save-as-text buttons with report preview.
- Added useful empty/partial session reports and bounded candidate summaries.
- Added browser Copy/Share/text download, with selectable-text fallback.
- Android package is now SpotOn Reports, installed alongside the earlier debug
  utility so installation does not require deleting its current scan.
- Four report-formatting JVM tests and four browser-sharing behavior tests added.

## 0.2.2 Android device details

- Display and export advertised names, Bluetooth addresses, latest manufacturer and service payloads. Include all observed devices, not only ten.
- Named candidate picker; explicitly unknown unnamed devices; retain unverified Omni status. Escape control characters in names.
- Separate SpotOn Devices installation because previous CI debug keys were ephemeral. No connections, writes or containment changes.

## 0.3.0 Android owner collar discovery

- App-private owner-confirmed name/address, explicit selection and Forget. No personal collar data embedded.
- Optional foreground metadata-only GATT discovery after fresh matching scan and off-dog confirmation; 20-second limit, close on errors/background/cancel, no retry or value operations.
- Export discovered metadata with selected scan evidence. Separate SpotOn Explorer installation.

## 0.4.0 controlled read experiment

Separate SpotOn Reader app adds an explicit six-characteristic read allowlist under the observed 10ad service. Exact READ-only properties required; one pending read, 5-second per-read timeout, 50-second total limit; stop on errors, bonding, background or cancellation. No writes or subscriptions. Unknown results reviewed before export. Preserve the pre-test scan summary to avoid misleading zero-device headers.

## Unreleased — protocol evidence review

- Record owner-run Omni successes and bounded device-information interpretations; correct stale compatibility claims.
- Add offline decoder and synthetic tests, without expanding collar reads.
- Document remaining service investigation and an unsent vendor protocol request. No new APK or verified GPS/battery/control feature.

## 0.5.0 Companion usability and stable signing

- Single Find my collar scan by default; optional movement test; prioritize remembered collar.
- Short collar-only reports, UTC timestamps, explicit connection outcome and tentative device-info labels. Full diagnostics retained.
- Stable Companion application ID and dedicated signed release builds; separate debug ID, no signing secrets on PRs, pinned certificate verification. One new installation is required from old debug apps.
