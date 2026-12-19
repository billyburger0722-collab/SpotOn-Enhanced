package com.spotonenhanced.identifier;

import java.util.List;

/** A reference entered by the owner is never a measured collar state. */
final class StatusCheck {
    static final String BAS = "0000180f-0000-1000-8000-00805f9b34fb";
    static final String LEVEL = "00002a19-0000-1000-8000-00805f9b34fb";
    private static final String A = "-afaf-484f-bdc9-223364570ab5";
    private static final String B = "-b431-42a8-86a3-e2b19908d254";
    static final List<String> FIELDS = List.of("04fa0004"+A, "04fa0008"+A, "04fa000c"+A, "c4f80004"+B);

    static String service(String id) {
        if (LEVEL.equals(id)) return BAS;
        if (FIELDS.contains(id)) return id.startsWith("04fa") ? "04fa0000"+A : "c4f80000"+B;
        return null;
    }
    static boolean allowed(String service, String id, int flags) {
        return service != null && service.equals(service(id))
            && (flags == 0x12 || (LEVEL.equals(id) && flags == 2));
    }

    final List<String> ids;
    private final int battery;
    private final String fence;
    StatusCheck() { ids = List.of(LEVEL); battery = -1; fence = "Unknown"; }
    StatusCheck(int battery, String fence) {
        if (battery < 0 || battery > 100 || !List.of("Unknown","Active","Inactive").contains(fence))
            throw new IllegalArgumentException();
        this.battery = battery;
        this.fence = fence;
        ids = FIELDS;
    }
    String header() {
        return "SpotOn Companion 0.6.0 • Bluetooth snapshot\nUnauthenticated. Fence from BLE: unknown.\n"
            + (battery < 0 ? "Standard battery test\n" :
               "Battery from BLE: unknown.\nOwner reference only: " + battery + "% / fence " + fence
               + "\nExperimental matches, not decoded status. Offsets start at 0.\n");
    }
    String describe(String id, byte[] data) {
        if (LEVEL.equals(id)) {
            if (data.length != 1 || (data[0] & 255) > 100) return "Battery: unknown (invalid standard value)";
            return "Standard BLE battery: " + (data[0] & 255) + "%";
        }
        StringBuilder hits = new StringBuilder();
        // Compare on device. Never export arbitrary values or reassemble location data.
        for (int i = 0; i < Math.min(data.length, 32); i++) {
            if ((data[i] & 255) == battery) hits.append(" % match@").append(i);
        }
        if (data.length == 1 && !fence.equals("Unknown") && (data[0] == 0 || data[0] == 1))
            hits.append(" binary field=").append(data[0]).append(" (meaning unknown)");
        return id.substring(0,8) + " (" + data.length + " bytes):"
            + (hits.length() == 0 ? " no match" : hits.toString())
            + (data.length > 32 ? " [first 32 checked]" : "");
    }
}
