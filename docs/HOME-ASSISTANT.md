# Existing cloud monitoring and mobile dashboard

The original integration is retained byte-for-byte. Install it using the original
instructions below the enhanced README section. Its cloud location refresh still
requires the existing authorized account and whatever service entitlements SpotOn
requires. The companion does not unlock subscription tracking.

The new [dashboard example](../examples/home-assistant-dashboard.yaml) adds a
mobile-friendly view of existing cloud battery, last location timestamp, reported
cellular availability, fence flag, location trace and battery history.
Replace placeholder entity IDs using your HA entity registry and add it as a
separate dashboard. It has not been installed on a live HA instance here.

History uses HA recorder; there is no second location database. Verify those
entities are included in your existing recorder filters. Choose a retention
period in the existing recorder configuration (purge_keep_days), considering
other entities that share that setting. Do not replace global filters blindly.
Use documented recorder purge actions for deletion; account for copies in backups.

A 24-hour map trace only shows recorded observations within retention. It cannot
recover missing data or turn five-minute polling into real-time tracking.
Map tile requests may reveal the viewed region to the tile provider; use a
trusted provider if this matters to your privacy requirements.

Treat unavailable/missing fields as unknown. The upstream fence sensor defaults
a missing active field to inactive; the example instead displays the tracker
attribute so it is clear this is reported metadata. The BLE companion independently
reports its actual session connection and never infers fence safety.

Sources: [HA map history](https://www.home-assistant.io/dashboards/map/),
[HA recorder](https://www.home-assistant.io/integrations/recorder/).

