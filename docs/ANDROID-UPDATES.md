# Stable Android app and updates — 0.5.0

**0.6.0** uses the same package and signing identity with version code 7. See [offline battery and fence comparison](ANDROID-STATUS.md). The 0.5.0 notes below describe the original baseline.

The continuing app is **SpotOn Companion**, application ID `com.spotonenhanced.companion`. Install 0.5.0 once alongside earlier Identifier/Reports/Devices/Explorer/Reader apps. Earlier versions used ephemeral debug certificates, so their app-private remembered identity cannot be transferred silently. Select and remember your collar once in Companion. Future signed Companion updates preserve preferences when installed over the same package; uninstalling or clearing app data removes them. Physical upgrade installation has not yet been exercised.

Release APKs use a dedicated RSA signing key, not the CI debug key. The encrypted PKCS12 backup and password are in the owner's ignored `private/signing/` directory with inheritance removed and access restricted to the current Windows account. They must be backed up securely; losing both the local key and recoverable signing material prevents normal future updates. Never commit, attach, print or upload these files as build artifacts.

GitHub Actions stores `SPOTON_KEYSTORE_BASE64` and `SPOTON_KEY_PASSWORD` as encrypted repository secrets. Only a push on `development/safe-bluetooth-foundation` restores the key into a runner temporary file, builds release and verifies the expected certificate. Pull requests build an isolated `.debug` application and do not receive signing secrets. The temporary key is removed in an always step. Do not change this to pull_request_target or run untrusted code with signing secrets. Repository administrators who can change trusted workflows can use the key; protect their access.

Certificate SHA256 (public, pinned in CI): `063a668ebe82e915c64f847c91db60814e950b835f188e9fff991973a05e2e6e`.

For every release keep the application ID and certificate, increase versionCode, run tests/lint, verify the signature fingerprint, and publish the tested release APK and checksum. Debug APKs cannot replace Companion release builds. Do not replace the key as a routine fix.

## Using Companion

1. Keep the collar off-dog and fence settings unchanged; confirm the checkbox.
2. Tap **Find my collar**. This is one 15-second scan; no movement test or connection happens automatically.
3. The first time, choose **Remember my collar**, select the advertised name you recognize and confirm. Saved identity stays local. Future scans prioritize that name/address match. Changed addresses still require re-confirmation.
4. Within a minute, optionally inspect services or run the existing six-read test. No new read targets or controls were added.
5. **Copy collar report** includes only the remembered/inspected collar, the last captured UTC timestamp, connection outcome and results. **Copy full diagnostic report** and individual device reports remain available.

The advanced three-position movement test remains optional. Nearby/seen is distinct from connected. After tests, status is disconnected. Battery, GPS and fence status stay unknown. Software parsing is labeled tentative; serial/address interpretations are correlations on one collar. Unknown bytes are not assigned meanings. Read results are not saved across app restarts; only owner-confirmed identity persists.

References: https://developer.android.com/studio/publish/app-signing and https://docs.github.com/en/rest/actions/secrets .
