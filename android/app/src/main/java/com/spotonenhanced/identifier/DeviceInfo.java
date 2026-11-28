package com.spotonenhanced.identifier;
import java.util.Locale;
public final class DeviceInfo {
    private DeviceInfo() {}
    public static String describe(String id, byte[] b) {
        if (id.equals(ReadPolicy.IDS.get(0)) && b.length == 4) {
            long serial = 0;
            for (int i=0;i<4;i++) serial |= ((long)b[i] & 255) << (8*i);
            return "Serial number candidate (matched on one collar): " + serial;
        }
        if (id.equals(ReadPolicy.IDS.get(2)) && b.length == 6) {
            StringBuilder out = new StringBuilder("Bluetooth address candidate: ");
            for(int i=5;i>=0;i--) out.append(String.format(Locale.ROOT,"%02X%s", b[i]&255, i==0 ? "" : ":"));
            return out.toString();
        }
        if (id.equals(ReadPolicy.IDS.get(3)) && b.length == 7)
            return "Software version candidate (tentative): " + (b[3]&255) + "." + (b[2]&255) + "." + (b[1]&255) + "." + (b[0]&255) + "; 3 trailing bytes unknown";
        return "Meaning unknown";
    }
}
