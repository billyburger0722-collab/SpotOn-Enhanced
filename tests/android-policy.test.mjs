import test from "node:test";
import assert from "node:assert/strict";
import { readFile, readdir } from "node:fs/promises";

test("Android collector has no network permission or collar control calls", async () => {
  const manifest = await readFile(new URL("../android/app/src/main/AndroidManifest.xml", import.meta.url), "utf8");
  const source = await readFile(new URL("../android/app/src/main/java/com/spotonenhanced/identifier/MainActivity.java", import.meta.url), "utf8");
  assert.doesNotMatch(manifest, /android.permission.(INTERNET|ACCESS_BACKGROUND_LOCATION|BLUETOOTH_ADVERTISE)/);
  assert.match(manifest, /android:allowBackup="false"/);
  const folder = new URL("../android/app/src/main/java/com/spotonenhanced/identifier/", import.meta.url);
  const files = await readdir(folder);
  const allSource = (await Promise.all(files.filter(f => f.endsWith(".java")).map(f => readFile(new URL(f, folder), "utf8")))).join("\n");
  assert.doesNotMatch(allSource, /(?:createBond|writeCharacteristic|writeDescriptor|readDescriptor|setCharacteristicNotification|requestLocationUpdates)\s*\(/);
  assert.match(allSource, /connectGatt\(context, false/);
  assert.match(allSource, /discoverServices\(\)/);
  assert.match(source, /60000/);
  assert.match(source, /20000/);
  assert.match(source, /cancelProbe\("Discovery stopped because the app left the foreground/);
  assert.match(source, /15000/);
  const transport = await readFile(new URL("GattInventory.java", folder), "utf8");
  assert.equal((allSource.match(/\.readCharacteristic\s*\(/g) || []).length, 1);
  assert.match(transport, /ReadPolicy.allowed/);
  assert.match(transport, /BOND_BONDING/);
  assert.match(transport, /5000/);
});
