package com.spotonenhanced.identifier;

/** One bounded foreground connection, one explicit read plan. No app retries. */
public final class DiscoverySession {
    public interface Listener { void connected(); void disconnected(int status); void discovered(int status); }
    public interface ReadResult { void complete(int status, byte[] value); }
    public interface Transport {
        void open(Listener listener);
        boolean discover();
        String inventory();
        default boolean read(String id, ReadResult callback) { return false; }
        void close();
    }
    public interface Result { void complete(String text); }
    private final Transport transport;
    private final Result result;
    private final boolean readValues;
    private final StatusCheck check;
    private final java.util.List<String> ids;
    private int readIndex;
    private final StringBuilder values = new StringBuilder();
    private int state = 0; // idle, connecting, discovering, finished
    public DiscoverySession(Transport transport, Result result) { this(transport, result, false); }
    public DiscoverySession(Transport transport, Result result, boolean readValues) {
        this(transport, result, readValues, null);
    }
    DiscoverySession(Transport transport, Result result, boolean readValues, StatusCheck check) {
        this.check = check;
        this.ids = check == null ? ReadPolicy.IDS : check.ids;
        this.transport = transport; this.result = result; this.readValues = readValues || check != null;
    }
    private void nextRead() {
        if (state != 4) return;
        if (readIndex == ids.size()) { finish(check != null ? "Test complete." : "Six reads completed. Values are UNKNOWN, not decoded telemetry."); return; }
        final int expected = readIndex;
        String id = ids.get(expected);
        try {
            if (!transport.read(id, (status, value) -> {
                if (state != 4 || readIndex != expected) return;
                if (status != 0) { finish("Read stopped at " + id + ". Android/local status: " + status + ". Authentication/access errors are not bypassed."); return; }
                if (value == null || value.length == 0 || value.length > 512) { finish("Read stopped: missing or oversized value."); return; }
                if (check != null) {
                    values.append(check.describe(id, value)).append('\n');
                } else {
                    values.append(id).append(" UNKNOWN; bytes=").append(value.length)
                    .append("; hex=").append(Evidence.hex(value)).append('\n');
                    values.append(DeviceInfo.describe(id, value)).append('\n');
                }
                readIndex++;
                nextRead();
            })) finish("Read not started: missing, ambiguous or changed read-only characteristic, or Android rejected the operation: " + id);
        } catch (RuntimeException e) { finish("Read denied or Bluetooth unavailable."); }
    }
    public void start() {
        if (state != 0) return;
        state = 1;
        try {
            transport.open(new Listener() {
                public void connected() {
                    if (state != 1) return;
                    state = 2;
                    try { if (!transport.discover()) finish("Service discovery could not start."); }
                    catch (RuntimeException e) { finish("Discovery denied or Bluetooth unavailable."); }
                }
                public void disconnected(int status) {
                    if (state == 1 || state == 2 || state == 4) finish("Connection ended before test completed. Android status: " + status);
                }
                public void discovered(int status) {
                    if (state != 2) return;
                    if (status != 0) { finish("Service discovery failed. Android status: " + status); return; }
                    try { if (readValues) { state = 4; nextRead(); } else finish("Service discovery completed.\n" + transport.inventory()); }
                    catch (RuntimeException e) { finish("Could not retrieve service metadata."); }
                }
            });
        } catch (RuntimeException e) { finish("Connection denied or Bluetooth unavailable."); }
    }
    public void cancel(String reason) { if (state == 1 || state == 2 || state == 4) finish(reason); }
    private void finish(String text) {
        if (state == 3) return;
        state = 3;
        try { transport.close(); } catch (RuntimeException ignored) { }
        result.complete((check != null ? check.header() + readIndex + "/" + ids.size() + " read.\n" + values : readValues ? "READ TEST: " + readIndex + "/6 values read. Meaning UNKNOWN.\n" + values : "") + text
            + (readValues ? "\nConnection closed. No writes, subscriptions or explicit pairing requests." : "\nConnection closed. No characteristic values read, writes, subscriptions or pairing requested."));
    }
}
