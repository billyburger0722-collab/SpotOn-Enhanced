import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";

test("Android collector has no network permission or collar control calls", async () => {
  const manifest = await readFile(new URL("../android/app/src/main/AndroidManifest.xml", import.meta.url), "utf8");
  const source = await readFile(new URL("../android/app/src/main/java/com/spotonenhanced/identifier/MainActivity.java", import.meta.url), "utf8");
  assert.doesNotMatch(manifest, /android.permission.(INTERNET|ACCESS_BACKGROUND_LOCATION|BLUETOOTH_ADVERTISE)/);
  assert.match(manifest, /android:allowBackup="false"/);
  assert.doesNotMatch(source, /connectGatt\s*\(|createBond\s*\(|writeCharacteristic\s*\(|requestLocationUpdates\s*\(/);
  assert.match(source, /15000/);
});
