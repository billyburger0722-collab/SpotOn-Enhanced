# Architecture audit

Audited 2026-11-27 at upstream-derived commit `d42ec53`. MIT license retained.

The config flow stores account credentials in HA config entries. The aiohttp API
authenticates and reads user, collar and fence endpoints. A coordinator polls
every five minutes. Device trackers expose cloud coordinates and metadata.
Sensors expose battery, last update and fence state. Buttons request get_stat
over an authenticated WebSocket. fence_model.py decodes binary geometry to
GeoJSON; www/spoton-fence-overlay.js supplies an optional map overlay.

No existing Bluetooth transport, Android project, protocol specification or unit
tests were found. CI runs HACS and Hassfest. Cloud refresh is an existing outbound
request. Entity availability means cloud update success, not live BLE connection.
A saved fence flag is not proof of current containment.

## Foundation design

A separate dependency-free browser companion provides user-selected BLE discovery
and explicit GATT connection, restricted to the standard Battery Service.
No proprietary UUIDs, writes, notifications, auto-pairing or auto-reconnect.
Selecting a device does not authenticate it as a SpotOn collar.
No collar hardware is verified. GATT connection is not application authentication.

Existing HA integration files are preserved. The companion has no cloud endpoint,
account login, HA token input or telemetry upload. HA remains the authenticated
cloud dashboard and recorder. This avoids changing containment behavior.

## Inherited issues queued for later hardening

- REST timeout is declared but not passed to requests; WebSocket receive timeout
  is per message rather than an overall deadline.
- Response shape validation and diagnostic redaction need hardening.
- Fence sensor maps missing active state to inactive. Do not treat this as live
  containment state. The companion reports unknown.
- Existing button attributes include raw status and GPS. HA backups and recorder
  contain private data and need appropriate access controls.
- Full HA setup/unload/authentication regression tests remain needed. Initial
  isolated tests do not constitute a running HA or cloud hardware validation.

