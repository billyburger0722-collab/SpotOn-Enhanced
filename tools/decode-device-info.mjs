import { readFile } from 'node:fs/promises';
import { pathToFileURL } from 'node:url';

const allowed = new Set(['0004', '0006', '0008', '000c', '0010', '0012']);
// Pure offline interpretation. No transport, network, writes, or automatic file output.
export function decodeDeviceInfo(report) {
  const results = [];
  const seen = new Set();
  for (const line of report.split(/\r?\n/)) {
    const match = /^(10ad([0-9a-f]{4})-57a7-4e61-9b8c-811bc53f72fd) UNKNOWN; bytes=(\d+); hex=([0-9a-f]*)$/i.exec(line);
    if (!match || !allowed.has(match[2].toLowerCase())) continue;
    const id = match[1].toLowerCase();
    if (seen.has(id)) throw new Error('Duplicate characteristic record; use one read-test report.');
    seen.add(id);
    const hex = match[4];
    if (hex.length % 2 || hex.length > 1024 || Number(match[3]) !== hex.length / 2)
      throw new Error('Invalid value length in report.');
    const bytes = Buffer.from(hex, 'hex');
    const item = { characteristic: id, bytes: bytes.length, status: 'unknown' };
    switch (id.slice(4, 8)) {
      case '0004':
        if (bytes.length === 4) Object.assign(item, { status: 'owner-correlated on one collar', field: 'serial candidate', value: bytes.readUInt32LE(0) });
        break;
      case '0008':
        if (bytes.length === 6) Object.assign(item, { status: 'scan-correlated on one collar', field: 'Bluetooth address candidate', value: [...bytes].reverse().map(b => b.toString(16).padStart(2, '0')).join(':').toUpperCase() });
        break;
      case '000c':
        if (bytes.length === 7) Object.assign(item, { status: 'tentative; one software-version match', field: 'collar software candidate', value: [...bytes.subarray(0, 4)].reverse().join('.'), unexplainedTrailingBytes: 3 });
        break;
      case '0012':
        if (bytes.length > 0 && [...bytes].every(b => b >= 32 && b <= 126)) Object.assign(item, { status: 'literal ASCII; field meaning inferred', field: 'module-version text candidate', value: bytes.toString('ascii') });
        break;
    }
    // Unknown cellular/identity bytes are not interpreted or echoed by this summary.
    results.push(item);
  }
  return { scope: 'Single-collar observations, not a universal protocol or authentication proof', fields: results };
}
if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  if (process.argv.length !== 3) {
    console.error('Usage: node tools/decode-device-info.mjs <private report.txt>');
    process.exitCode = 2;
  } else {
    try { console.log(JSON.stringify(decodeDeviceInfo(await readFile(process.argv[2], 'utf8')), null, 2)); }
    catch { console.error('Unable to decode report. Check the file and value lengths; no raw data logged.'); process.exitCode = 1; }
  }
}
