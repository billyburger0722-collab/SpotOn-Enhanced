# Owner-confirmed collar and service discovery (Android 0.3.0)

Install SpotOn Explorer alongside earlier research apps. The separate application ID avoids conflicts with previous ephemeral CI debug signatures. No previous scan or identity transfers automatically.

1. Keep the collar off the dog and inside its existing fence. Leave fence settings unchanged.
2. Check the off-dog box and scan the near position with the collar nearby.
3. Tap **Remember my collar**, select the advertised name you recognize from the official SpotOn app, and confirm **This is my collar**. The prior movement test can support your choice. No connection starts here.
4. Within one minute of a scan, tap **Inspect remembered collar services**, review the selected name/address, and tap **Inspect services**.
5. The app connects once, requests GATT service discovery, lists service/characteristic/descriptor UUIDs and characteristic property flags, and disconnects. The whole attempt is limited to 20 seconds. It closes on cancellation, error, timeout or backgrounding. No automatic retries.
6. Tap **Copy Bluetooth report** and paste the result into your private chat. Discovery reports retain the selected device's scan evidence. A fresh scan is required before another attempt.

Only the confirmed name/address are stored in app-private preferences; backups are disabled. **Forget remembered collar** removes that record. Scan and discovery reports remain in memory until cleared/app destruction. Exported copies remain wherever you choose to save/share them. No Internet permission or automatic upload. Real owner/device identifiers are not hardcoded in the repository.

The saved record is an owner label, not Bluetooth authentication. Both name and address must match a recent observation; an address change requires explicit re-confirmation. Nearby devices can copy names/addresses. This is not a universal Omni detector.

Discovery reads metadata, not characteristic values. No writes, descriptor reads/writes, notification subscriptions, bonding requests, GPS, tones, recall or correction operations are implemented. Android may return cached service metadata. A listed property does not establish a supported collar command or a subscription-free feature. Any authentication failure stops the attempt; no bypass or retry. Cancel any unexpected system pairing prompt.

Containment behavior during an Omni connection has not been verified. Do not disable containment to make discovery work. If connection is unavailable, report the error; do not reset/unpair the collar. Physical testing is off-dog only and stops on unexpected behavior.

Implementation references: [Android GATT connection](https://developer.android.com/develop/connectivity/bluetooth/ble/connect-gatt-server) and [service discovery](https://developer.android.com/develop/connectivity/bluetooth/ble/transfer-ble-data).
