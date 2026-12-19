package com.spotonenhanced.identifier;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusCheckTest {
    @Test public void rejectUnreviewedTargetsAndFlags() {
        assertEquals(4, new HashSet<>(StatusCheck.FIELDS).size());
        for (String id : StatusCheck.FIELDS) {
            String service = StatusCheck.service(id);
            assertTrue(StatusCheck.allowed(service,id,18));
            assertFalse(StatusCheck.allowed(StatusCheck.BAS,id,18));
            for (int flags : new int[]{0,2,4,8,10,16,22,26,32})
                assertFalse(StatusCheck.allowed(service,id,flags));
            assertFalse(StatusCheck.allowed(service,id+"x",18));
        }
        assertTrue(StatusCheck.allowed(StatusCheck.BAS,StatusCheck.LEVEL,2));
        assertTrue(StatusCheck.allowed(StatusCheck.BAS,StatusCheck.LEVEL,18));
        assertFalse(StatusCheck.allowed(StatusCheck.BAS,StatusCheck.LEVEL,10));
    }
    @Test public void standardOnlyAcceptsOneValidByte() {
        StatusCheck c = new StatusCheck();
        for (int n : new int[]{0,65,100})
            assertTrue(c.describe(StatusCheck.LEVEL,new byte[]{(byte)n}).endsWith(n+"%"));
        for (byte[] data : new byte[][]{{},{101},{-1},{32,0}})
            assertTrue(c.describe(StatusCheck.LEVEL,data).contains("unknown"));
    }
    @Test public void comparisonDoesNotExposePayloadOrInferState() {
        ReadSessionTest.Fake t = new ReadSessionTest.Fake();
        List<String> out = new ArrayList<>();
        new DiscoverySession(t,out::add,false,new StatusCheck(68,"Active")).start();
        t.ready();
        for (byte[] data : new byte[][]{{34,68,99},{1},{-1},{0,0}}) t.pending.complete(0,data);
        assertEquals(StatusCheck.FIELDS,t.ids);
        String report = out.get(0);
        assertTrue(report.contains("match@1"));
        assertTrue(report.contains("binary field=1 (meaning unknown)"));
        assertTrue(report.contains("Fence from BLE: unknown"));
        assertFalse(report.contains("224463"));
        assertFalse(report.contains("hex="));
        assertEquals(1,t.closes);
    }
    @Test public void noFallbackOrRetryAfterDenial() {
        for (StatusCheck check : List.of(new StatusCheck(),new StatusCheck(77,"Unknown"))) {
            ReadSessionTest.Fake t = new ReadSessionTest.Fake();
            List<String> out = new ArrayList<>();
            new DiscoverySession(t,out::add,false,check).start();
            t.ready();
            t.pending.complete(5,null);
            t.pending.complete(0,new byte[]{77});
            assertEquals(1,t.ids.size());
            assertEquals(1,t.closes);
            assertEquals(1,out.size());
            assertTrue(out.get(0).contains("Read stopped"));
        }
    }
    @Test(expected=IllegalArgumentException.class) public void invalidReference() {
        new StatusCheck(101,"Active");
    }
}
