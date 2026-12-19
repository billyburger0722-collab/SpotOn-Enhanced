package com.spotonenhanced.identifier;

import android.bluetooth.*;
import android.content.*;
import android.os.Build;
import java.util.UUID;
import android.os.Handler;
import java.util.Locale;

@android.annotation.SuppressLint("MissingPermission")
public final class GattInventory implements DiscoverySession.Transport {
    private final Context context;
    private final BluetoothDevice device;
    private final Handler handler;
    private BluetoothGatt gatt;
    private boolean closed;
    private BluetoothGattCharacteristic pending;
    private DiscoverySession.ReadResult readCallback;
    private Runnable readTimeout;
    private boolean receiverRegistered;
    private final BroadcastReceiver bonding = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent intent) {
            BluetoothDevice changed = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (device.equals(changed) && intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, -1) == BluetoothDevice.BOND_BONDING) {
                if (readCallback != null) deliverRead(5, null);
                close();
            }
        }
    };
    public GattInventory(Context context, BluetoothDevice device, Handler handler) {
        this.context = context; this.device = device; this.handler = handler;
    }
    public void open(DiscoverySession.Listener listener) {
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(bonding, filter, Context.RECEIVER_EXPORTED);
        else context.registerReceiver(bonding, filter);
        receiverRegistered = true;
        gatt = device.connectGatt(context, false, new BluetoothGattCallback() {
            @Override public void onConnectionStateChange(BluetoothGatt source, int status, int state) {
                handler.post(() -> {
                    if (closed || source != gatt) { release(source); return; }
                    if (status != BluetoothGatt.GATT_SUCCESS || state == BluetoothProfile.STATE_DISCONNECTED)
                        listener.disconnected(status);
                    else if (state == BluetoothProfile.STATE_CONNECTED) listener.connected();
                });
            }
            @Override public void onCharacteristicRead(BluetoothGatt source, BluetoothGattCharacteristic item, byte[] value, int status) {
                handleRead(source, item, value, status);
            }
            @Override public void onCharacteristicRead(BluetoothGatt source, BluetoothGattCharacteristic item, int status) {
                if (Build.VERSION.SDK_INT < 33) handleRead(source, item, item.getValue(), status);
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
    private void handleRead(BluetoothGatt source, BluetoothGattCharacteristic item, byte[] bytes, int status) {
        byte[] snapshot = bytes == null ? null : bytes.clone();
        handler.post(() -> {
            if (closed || source != gatt || pending == null || readCallback == null) return;
            if (item != pending) { deliverRead(-3, null); return; }
            deliverRead(status, snapshot);
        });
    }
    private void deliverRead(int status, byte[] bytes) {
        DiscoverySession.ReadResult result = readCallback;
        readCallback = null; pending = null;
        if (readTimeout != null) handler.removeCallbacks(readTimeout);
        readTimeout = null;
        if (result != null) result.complete(status, bytes);
    }
    public boolean read(String id, DiscoverySession.ReadResult result) {
        if (closed || gatt == null || pending != null) return false;
        String serviceId = ReadPolicy.IDS.contains(id) ? ReadPolicy.SERVICE : StatusCheck.service(id);
        if (serviceId == null) return false;
        if (device.getBondState() == BluetoothDevice.BOND_BONDING) return false;
        BluetoothGattService service = null;
        for (BluetoothGattService candidate : gatt.getServices()) {
            if (candidate.getUuid().toString().equals(serviceId)) {
                if (service != null) return false;
                service = candidate;
            }
        }
        if (service == null) return false;
        BluetoothGattCharacteristic characteristic = null;
        for (BluetoothGattCharacteristic candidate : service.getCharacteristics()) {
            if (candidate.getUuid().toString().equals(id)) {
                if (characteristic != null) return false;
                characteristic = candidate;
            }
        }
        if (characteristic == null || service.getType() != BluetoothGattService.SERVICE_TYPE_PRIMARY) return false;
        int flags = characteristic.getProperties();
        if (!ReadPolicy.allowed(serviceId, id, flags) && !StatusCheck.allowed(serviceId, id, flags)) return false;
        pending = characteristic; readCallback = result;
        readTimeout = () -> deliverRead(-2, null);
        handler.postDelayed(readTimeout, 5000);
        return gatt.readCharacteristic(characteristic);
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
        if (readTimeout != null) handler.removeCallbacks(readTimeout);
        readTimeout = null; pending = null; readCallback = null;
        if (receiverRegistered) {
            try { context.unregisterReceiver(bonding); } catch (RuntimeException ignored) { }
            receiverRegistered = false;
        }
        BluetoothGatt previous = gatt; gatt = null;
        if (previous != null) release(previous);
    }
}
