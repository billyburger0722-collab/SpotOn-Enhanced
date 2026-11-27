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

## Optional read experiment: SpotOn Reader 0.4.0

Install the separate Reader APK (previous debug signatures cannot be reused). Scan near with the collar off-dog, remember your collar again in this app, then within one minute choose **Read six unknown values** and **Run read test**. Do not change fence settings. The app discovers services and reads only the six exact IDs under the observed 10ad service, checking properties equal 0x02 each time. No other characteristic or descriptor is read, no writes or subscriptions occur.

Each read has 5 seconds, the whole connection has 50 seconds. Any failure, unexpected callback, bonding event, timeout, cancellation or backgrounding stops the experiment; prior successful values remain labeled UNKNOWN. Cancel any Android pairing prompt. Android manages lower-level authentication; this app never bypasses it or explicitly requests pairing. The app disconnects after the test.

Review the report locally, then Copy Bluetooth report to share privately. Unknown values may contain private identifiers; they are not automatically published or saved. GPS, battery and fence-state meanings remain unverified.

Android references: https://developer.android.com/reference/android/bluetooth/BluetoothGatt#readCharacteristic(android.bluetooth.BluetoothGattCharacteristic) and https://developer.android.com/reference/android/bluetooth/BluetoothGattCallback .
