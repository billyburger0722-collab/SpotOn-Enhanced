package com.spotonenhanced.identifier;
import java.util.List;
public final class ReadPolicy {
    private ReadPolicy() {}
    public static final String SERVICE = "10ad0000-57a7-4e61-9b8c-811bc53f72fd";
    public static final List<String> IDS = List.of(
        "10ad0004-57a7-4e61-9b8c-811bc53f72fd", "10ad0006-57a7-4e61-9b8c-811bc53f72fd",
        "10ad0008-57a7-4e61-9b8c-811bc53f72fd", "10ad000c-57a7-4e61-9b8c-811bc53f72fd",
        "10ad0010-57a7-4e61-9b8c-811bc53f72fd", "10ad0012-57a7-4e61-9b8c-811bc53f72fd");
    public static boolean allowed(String service, String characteristic, int properties) {
        return SERVICE.equals(service) && IDS.contains(characteristic) && properties == 0x02;
    }
}
