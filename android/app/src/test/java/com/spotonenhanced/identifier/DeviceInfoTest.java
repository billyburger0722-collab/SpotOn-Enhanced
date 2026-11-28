package com.spotonenhanced.identifier;
import org.junit.Test;
import static org.junit.Assert.*;
public class DeviceInfoTest {
    @Test public void serialUsesUnsignedLittleEndian() {
        assertTrue(DeviceInfo.describe(ReadPolicy.IDS.get(0),new byte[]{-1,-1,-1,-1}).contains("4294967295"));
    }
    @Test public void softwareIsTentativeAndTrailingBytesRemainUnknown() {
        String text=DeviceInfo.describe(ReadPolicy.IDS.get(3),new byte[]{4,3,2,1,10,11,12});
        assertTrue(text.contains("1.2.3.4")); assertTrue(text.contains("tentative")); assertTrue(text.contains("3 trailing bytes unknown"));
    }
    @Test public void addressReversesOnlyExactLength() {
        assertTrue(DeviceInfo.describe(ReadPolicy.IDS.get(2),new byte[]{6,5,4,3,2,1}).endsWith("01:02:03:04:05:06"));
        assertEquals("Meaning unknown",DeviceInfo.describe(ReadPolicy.IDS.get(2),new byte[]{1}));
    }
    @Test public void unknownIdAndLengthsNeverGainMeaning() {
        assertEquals("Meaning unknown",DeviceInfo.describe("other",new byte[]{1,2,3,4}));
        assertEquals("Meaning unknown",DeviceInfo.describe(ReadPolicy.IDS.get(0),new byte[]{1,2}));
        assertEquals("Meaning unknown",DeviceInfo.describe(ReadPolicy.IDS.get(4),new byte[]{0,2}));
    }
}
