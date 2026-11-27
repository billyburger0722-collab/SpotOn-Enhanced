import test from 'node:test';
import assert from 'node:assert/strict';
import { decodeDeviceInfo } from '../tools/decode-device-info.mjs';
const line = (id, hex, size = hex.length / 2) => `10ad${id}-57a7-4e61-9b8c-811bc53f72fd UNKNOWN; bytes=${size}; hex=${hex}`;
test('offline decoder interprets only synthetic device-info fields with evidence labels', () => {
  const report = [line('0004','78563412'),line('0008','665544332211'),line('000c','04030201AABBCC'),line('0012','544553542D312E30')].join('\n');
  const fields = decodeDeviceInfo(report).fields;
  assert.equal(fields[0].value,0x12345678);
  assert.equal(fields[1].value,'11:22:33:44:55:66');
  assert.equal(fields[2].value,'1.2.3.4');
  assert.equal(fields[2].unexplainedTrailingBytes,3);
  assert.match(fields[2].status,/tentative/);
  assert.equal(fields[3].value,'TEST-1.0');
});
test('unknown fields and unexpected lengths remain uninterpreted', () => {
  for (const entry of [line('0006','414243'),line('0010','FFFF'),line('0004','0102'),line('000c','01020304'),line('0012','0001')]) {
    const field=decodeDeviceInfo(entry).fields[0];
    assert.equal(field.status,'unknown'); assert.equal(field.value,undefined);
  }
});
test('invalid lengths and duplicate records fail instead of guessing', () => {
  assert.throws(()=>decodeDeviceInfo(line('0004','123',2)));
  assert.throws(()=>decodeDeviceInfo(line('0004','0102',4)));
  assert.throws(()=>decodeDeviceInfo([line('0004','01000000'),line('0004','02000000')].join('\n')));
  assert.throws(()=>decodeDeviceInfo(line('0006','00'.repeat(513))));
});
test('other services and non-report lines are not decoded', () => {
  assert.deepEqual(decodeDeviceInfo('No successful reads').fields,[]);
  assert.deepEqual(decodeDeviceInfo(line('0014','0102')).fields,[]);
  assert.deepEqual(decodeDeviceInfo(line('0004','01000000').replace('10ad','20ad')).fields,[]);
});
