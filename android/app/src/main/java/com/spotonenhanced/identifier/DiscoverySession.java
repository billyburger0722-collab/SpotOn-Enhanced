package com.spotonenhanced.identifier;

/** One foreground, metadata-only connection. No retries and no value operations. */
public final class DiscoverySession {
    public interface Listener { void connected(); void disconnected(int status); void discovered(int status); }
    public interface Transport {
        void open(Listener listener);
        boolean discover();
        String inventory();
        void close();
    }
    public interface Result { void complete(String text); }
    private final Transport transport;
    private final Result result;
    private int state = 0; // idle, connecting, discovering, finished
    public DiscoverySession(Transport transport, Result result) { this.transport = transport; this.result = result; }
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
                    if (state == 1 || state == 2) finish("Connection ended before discovery completed. Android status: " + status);
                }
                public void discovered(int status) {
                    if (state != 2) return;
                    if (status != 0) { finish("Service discovery failed. Android status: " + status); return; }
                    try { finish("Service discovery completed.\n" + transport.inventory()); }
                    catch (RuntimeException e) { finish("Could not retrieve service metadata."); }
                }
            });
        } catch (RuntimeException e) { finish("Connection denied or Bluetooth unavailable."); }
    }
    public void cancel(String reason) { if (state == 1 || state == 2) finish(reason); }
    private void finish(String text) {
        if (state == 3) return;
        state = 3;
        try { transport.close(); } catch (RuntimeException ignored) { }
        result.complete(text + "\nConnection closed. No characteristic values read, writes, subscriptions or pairing requested.");
    }
}
