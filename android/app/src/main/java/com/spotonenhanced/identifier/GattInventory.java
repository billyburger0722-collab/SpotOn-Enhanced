package com.spotonenhanced.identifier;

import android.bluetooth.*;
import android.content.Context;
import android.os.Handler;
import java.util.Locale;

@android.annotation.SuppressLint("MissingPermission")
public final class GattInventory implements DiscoverySession.Transport {
    private final Context context;
    private final BluetoothDevice device;
    private final Handler handler;
    private BluetoothGatt gatt;
    private boolean closed;
    public GattInventory(Context context, BluetoothDevice device, Handler handler) {
        this.context = context; this.device = device; this.handler = handler;
    }
    public void open(DiscoverySession.Listener listener) {
        gatt = device.connectGatt(context, false, new BluetoothGattCallback() {
            @Override public void onConnectionStateChange(BluetoothGatt source, int status, int state) {
                handler.post(() -> {
                    if (closed || source != gatt) { release(source); return; }
                    if (status != BluetoothGatt.GATT_SUCCESS || state == BluetoothProfile.STATE_DISCONNECTED)
                        listener.disconnected(status);
                    else if (state == BluetoothProfile.STATE_CONNECTED) listener.connected();
                });
            }
            @Override public void onServicesDiscovered(BluetoothGatt source, int status) {
                handler.post(() -> {
                    if (closed || source != gatt) { release(source); return; }
                    listener.discovered(status);
                });
            }
        }, BluetoothDevice.TRANSPORT_LE);
        if (gatt == null) throw new IllegalStateException();
    }
    public boolean discover() { return !closed && gatt != null && gatt.discoverServices(); }
    public String inventory() {
        StringBuilder out = new StringBuilder("GATT metadata (Android may cache services):\n");
        int count = 0;
        for (BluetoothGattService service : gatt.getServices()) {
            count++;
            out.append("Service ").append(service.getUuid()).append(" type=").append(service.getType()).append('\n');
            for (BluetoothGattCharacteristic item : service.getCharacteristics()) {
                out.append("  Characteristic ").append(item.getUuid()).append(String.format(Locale.ROOT,
                    " properties=0x%02X", item.getProperties())).append('\n');
                for (BluetoothGattDescriptor descriptor : item.getDescriptors())
                    out.append("    Descriptor ").append(descriptor.getUuid()).append('\n');
            }
        }
        out.append("Services found: ").append(count).append("\nProperties describe advertised capabilities, not verified commands.\n");
        return out.toString();
    }
    private void release(BluetoothGatt connection) {
        try { connection.disconnect(); } catch (RuntimeException ignored) { }
        try { connection.close(); } catch (RuntimeException ignored) { }
    }
    public void close() {
        closed = true;
        BluetoothGatt previous = gatt; gatt = null;
        if (previous != null) release(previous);
    }
}
