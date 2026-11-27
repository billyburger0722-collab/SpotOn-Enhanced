# Omni phone bench test

Preview URL: https://billyburger0722-collab.github.io/SpotOn-Enhanced/

Use Chrome on Android, opened directly rather than inside a chat app's browser.
This is a browser workbench, not an APK. There is nothing to install on the collar.
A home-screen shortcut, if offered by Chrome, does not add native app capabilities.
No offline or background tracking is implemented.

1. Keep the powered-on Omni off the dog and close to the phone. Enable Bluetooth.
2. Note the firmware version and current fence state in the official app. Do not
   change containment settings or deactivate a fence to make this test work.
3. Open the HTTPS preview and tap Choose device. If the name filter finds nothing,
   enable Show all nearby BLE devices. Choose only your identified owned collar.
4. Check the off-dog acknowledgement and tap Connect. Follow normal permission
   prompts; stop if pairing requires changing fence settings.
5. If connected, tap Read standard battery once. Missing service or an unavailable
   result means the standard service is unsupported/inaccessible, not an empty battery.
6. Disconnect and verify the official app and fence settings remain as before.
7. Report whether it appeared, connected and returned a battery value, plus any
   displayed error. Firmware version and Android version help; omit serials and GPS.

All tone, warning, vibration, recall and correction controls remain disabled.
Local GPS and live fence status are unavailable. No Omni has been bench-verified.
Do not repeatedly force pairing, reset the collar or change an active fence if
it does not appear. That is a useful negative test result to investigate.

## Hosting boundary

GitHub Pages publishes only the companion directory, using the separate
`deployment/companion-pages` branch. No HA files, account credentials, private
records or server code are included. The site is public; it contains no private
data and does not send Bluetooth reports to GitHub. GitHub handles ordinary
website requests; diagnostic data stays in browser memory unless downloaded.

The deployed files must match a tested development commit. Updates are explicit,
not automatically published by every development push. Keep main unchanged.
Sources: Chrome's documented secure-context and chooser requirements:
https://developer.chrome.com/docs/capabilities/bluetooth
