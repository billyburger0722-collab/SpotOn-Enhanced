import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import vm from "node:vm";
const code = (await readFile(new URL("../companion/app.mjs", import.meta.url), "utf8"))
  .replace(/^import .*;\r?\n/, "");
function page(navigator) {
  const elements = new Map();
  const element = id => {
    if (!elements.has(id)) elements.set(id, {
      hidden: true, textContent: "", value: "", checked: false,
      handlers: {}, addEventListener(name, fn) { this.handlers[name] = fn; },
      focus() {}, select() { this.selected = true; }
    });
    return elements.get(id);
  };
  class Diagnostics {
    supported = true;
    report() { return { connection: "idle", battery: null, error: null, identity: "unverified" }; }
  }
  vm.runInNewContext(code, {
    BluetoothDiagnostics: Diagnostics, safeError: () => "error", navigator,
    document: { getElementById: element },
    window: { isSecureContext: true, addEventListener() {} }
  });
  return { element, click: id => element(id).handlers.click() };
}
test("copy gives explicit paste instructions after writing the report", async () => {
  let copied;
  const p = page({clipboard: {writeText: async text => { copied = text; }}});
  await p.click("copy-report");
  assert.equal(JSON.parse(copied).identity, "unverified");
  assert.match(p.element("report-status").textContent, /Report copied/);
});
test("denied clipboard exposes selected text instead of claiming success", async () => {
  const p = page({clipboard: {writeText: async () => { throw new Error("denied"); }}});
  await p.click("copy-report");
  assert.equal(p.element("manual-copy").hidden, false);
  assert.equal(p.element("manual-copy").selected, true);
  assert.equal(JSON.parse(p.element("manual-copy").value).connection, "idle");
  assert.match(p.element("report-status").textContent, /unavailable/);
});
test("missing share support provides manual copy", async () => {
  const p = page({});
  await p.click("share-report");
  assert.equal(p.element("manual-copy").hidden, false);
});
test("cancelled native share does not claim delivery", async () => {
  const p = page({share: async () => { throw {name:"AbortError"}; }});
  await p.click("share-report");
  assert.match(p.element("report-status").textContent, /cancelled/);
});
