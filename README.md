# SpotOn Enhanced (development)

[Android Companion 0.6.0 testing guide](docs/ANDROID-STATUS.md) · Bluetooth comparison only. Fence status remains unverified.

An enhanced fork of [bjudson1/ha-spoton](https://github.com/bjudson1/ha-spoton).
The original Home Assistant integration and MIT license are preserved.

**Initial foundation only:** read-only Bluetooth diagnostics and a mobile-friendly
browser companion. No SpotOn collar has been hardware-tested. Local GPS, tones,
warning, vibration, recall and correction are not implemented.

## Try the companion

Requires Node 22+. No dependency install or cloud credentials needed.

```sh
node tools/serve.mjs
```

Open http://127.0.0.1:8787 in a supported desktop browser. Select an owned BLE
device, then separately acknowledge an off-dog test and connect. Only the standard
Battery Service can be read, if the device exposes it. Never deactivate a fence
to connect. Device names are not proof of identity.

For Android, see [setup and native-app evaluation](docs/ANDROID-AND-LORA.md).
A separate Android 12+ scan-only research collector is documented in [Omni identification](docs/OMNI-IDENTIFICATION.md). It narrows candidates without claiming verified Omni identity. The browser server binds to loopback, not the LAN.

## Development and evidence

- [Architecture audit](docs/ARCHITECTURE.md) and [roadmap](docs/ROADMAP.md)
- [Compatibility and protocol evidence](docs/COMPATIBILITY.md)
- [Tests and off-dog procedure](docs/TESTING.md)
- [Cloud dashboard and location history](docs/HOME-ASSISTANT.md)
- [Security/privacy](SECURITY.md) and [changelog](CHANGELOG.md)

```sh
node --test tests/bluetooth.test.mjs tests/server.test.mjs
python -m unittest discover -s tests -p 'test_*.py'
```

Existing cloud tracking remains separate and authorized. A working GPS fence
without a cellular plan does not establish access to local GPS telemetry or
subscription-free manual feedback. See the model-specific evidence matrix.

---

## Original integration documentation
# Home Assistant SpotOn Integration

<p align="center">
  <img src="https://spotonfence.com/cdn/shop/files/spoton-logo-3.png?v=1756224096&width=600" alt="SpotOn logo" width="240">
</p>

Home Assistant custom integration for SpotOn GPS dog collars.

<p align="center">
  <img src="docs/images/ha-spoton-example.png" alt="SpotOn integration shown in Home Assistant with map, fences, last seen timestamps, refresh buttons, and battery sensors" width="420">
</p>

## Current scope

- Collar location as `device_tracker` entities
- Per-collar battery percentage sensors
- Last-seen timestamp exposure
- Fence retrieval and map-ready fence modeling
- Per-collar `Refresh Location` buttons using the same WebSocket refresh path as the mobile app
- Optional `ha-map-card` fence overlay plugin

## Installation

### HACS

This repo includes `hacs.json` and can be installed through HACS as a custom repository.

1. Open `HACS`.
2. Open the `...` menu and choose `Custom repositories`.
3. Add `https://github.com/bjudson1/ha-spoton` as an `Integration` repository.
4. Search for `SpotOn` in HACS and install it.
5. Restart Home Assistant.

### Manual

1. Copy `custom_components/spoton` into your Home Assistant config directory under `custom_components/spoton`.
2. Restart Home Assistant.
3. Go to `Settings -> Devices & Services -> Add Integration`.
4. Search for `SpotOn`.
5. Enter your SpotOn account credentials.

Manual installation is still available as a fallback if needed.

## Optional map fence overlay

The repo includes `www/spoton-fence-overlay.js`, which can be copied to your HA `www` directory and used with `ha-map-card` to render SpotOn fence polygons on the map.

High-level flow:

1. Copy `www/spoton-fence-overlay.js` to `/config/www/spoton-fence-overlay.js`.
2. Install `ha-map-card`.
3. Add the plugin to your map card config and point it at a fence entity such as `sensor.green_lake_fence`.

## Notes

- The integration currently polls SpotOn summary state every 5 minutes.
- There is a refresh button per collar to refresh location immediately.
- Fence rendering in Home Assistant is optional and separate from the core integration.

### Android collar service exploration

[SpotOn Explorer instructions](docs/OWNER-COLLAR-DISCOVERY.md): remember an owner-confirmed collar locally, then explicitly inspect its service metadata off-dog. Connection behavior on Omni still requires hardware validation. No collar commands or characteristic value operations.

### Install and update the Android companion

[Companion installation and stable updates](docs/ANDROID-UPDATES.md). The default flow is Find my collar, remember it once, then explicit diagnostics. No GPS/fence/control support is implied.
