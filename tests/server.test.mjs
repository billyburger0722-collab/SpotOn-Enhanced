import test from "node:test";
import assert from "node:assert/strict";
import { request } from "node:http";
import { createCompanionServer } from "../tools/serve.mjs";

test("local server restricts assets, methods, host and origin", async t => {
  const server = createCompanionServer();
  await new Promise(resolve => server.listen(0, "127.0.0.1", resolve));
  t.after(() => new Promise(resolve => server.close(resolve)));
  const base = "http://127.0.0.1:" + server.address().port;
  const home = await fetch(base);
  assert.equal(home.status, 200);
  assert.match(await home.text(), /Local collar diagnostics/);
  assert.match(home.headers.get("content-security-policy"), /connect-src 'none'/);
  assert.equal(home.headers.get("cache-control"), "no-store");
  for (const path of ["/.git/config", "/private/record.json", "/README.md", "/%2e%2e/LICENSE"]) {
    assert.equal((await fetch(base + path)).status, 404);
  }
  assert.equal((await fetch(base, { method: "POST", body: "secret" })).status, 405);
  assert.equal((await fetch(base, { headers: { Origin: "https://untrusted.example" } })).status, 403);
  const status = await new Promise((resolve, reject) => {
    const req = request(base, { headers: { Host: "attacker.example" } }, res => {
      res.resume(); resolve(res.statusCode);
    });
    req.on("error", reject); req.end();
  });
  assert.equal(status, 403);
  assert.match((await fetch(base + "/app.mjs")).headers.get("content-type"), /javascript/);
});

