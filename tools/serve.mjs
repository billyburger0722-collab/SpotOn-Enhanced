import { createServer } from "node:http";
import { readFile } from "node:fs/promises";
import { fileURLToPath } from "node:url";

// Explicit allowlist: never serve repository files, credentials or private records.
const assets = new Map([
  ["/", ["index.html", "text/html; charset=utf-8"]],
  ["/index.html", ["index.html", "text/html; charset=utf-8"]],
  ["/app.mjs", ["app.mjs", "text/javascript; charset=utf-8"]],
  ["/bluetooth.mjs", ["bluetooth.mjs", "text/javascript; charset=utf-8"]],
  ["/style.css", ["style.css", "text/css; charset=utf-8"]]
]);
export function createCompanionServer() {
  return createServer(async (req, res) => {
    const headers = {
      "Cache-Control": "no-store",
      "X-Content-Type-Options": "nosniff",
      "Referrer-Policy": "no-referrer",
      "X-Frame-Options": "DENY",
      "Permissions-Policy": "bluetooth=(self), geolocation=(), camera=(), microphone=()",
      "Content-Security-Policy": "default-src 'self'; script-src 'self'; style-src 'self'; connect-src 'none'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'none'"
    };
    // Reject DNS rebinding and foreign origins; do not enable CORS.
    const host = req.headers.host ?? "";
    const origin = req.headers.origin;
    if (!/^(localhost|127\.0\.0\.1)(:\d+)?$/.test(host) ||
        (origin && origin !== "http://" + host)) {
      res.writeHead(403, headers).end("Forbidden"); return;
    }
    if (!["GET", "HEAD"].includes(req.method)) {
      res.writeHead(405, { ...headers, Allow: "GET, HEAD" }).end(); return;
    }
    const asset = assets.get(req.url);
    if (!asset) { res.writeHead(404, headers).end("Not found"); return; }
    try {
      const data = await readFile(new URL("../companion/" + asset[0], import.meta.url));
      res.writeHead(200, { ...headers, "Content-Type": asset[1] });
      res.end(req.method === "HEAD" ? undefined : data);
    } catch {
      res.writeHead(500, headers).end("Asset unavailable");
    }
  });
}
if (process.argv[1] === fileURLToPath(import.meta.url)) {
  const server = createCompanionServer();
  server.on("error", () => { console.error("Unable to start local server on port 8787."); process.exitCode = 1; });
  server.listen(8787, "127.0.0.1", () => console.log("Companion: http://127.0.0.1:8787"));
}

