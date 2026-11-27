# Changelog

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
