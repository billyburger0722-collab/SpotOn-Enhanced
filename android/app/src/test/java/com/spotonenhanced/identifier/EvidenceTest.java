package com.spotonenhanced.identifier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
public class EvidenceTest {
    private Evidence data(int a, int b, int c) {
        Evidence e = new Evidence(1);
        for (int i = 0; i < 5; i++) { e.add(0,a); e.add(1,b); e.add(2,c); }
        return e;
    }
    @Test public void detectsRepeatableMovement() { assertTrue(data(-40,-65,-42).followsMovement()); }
    @Test public void stationaryDoesNotMatch() { assertFalse(data(-50,-52,-51).followsMovement()); }
    @Test public void oneWayMovementDoesNotMatch() { assertFalse(data(-40,-65,-70).followsMovement()); }
    @Test public void insufficientDoesNotMatch() {
        Evidence e = new Evidence(1); e.add(0,-40); e.add(1,-70); e.add(2,-40);
        assertFalse(e.followsMovement());
    }
    @Test public void medianResistsOutlier() { assertEquals(-50, Evidence.median(List.of(-50,-51,-10))); }
    @Test public void boundsSamples() {
        Evidence e = new Evidence(1);
        for (int i=0;i<1000;i++) e.add(0,-50);
        e.add(1,127); e.add(1,-128);
        assertEquals(300,e.samples.get(0).size()); assertTrue(e.samples.get(1).isEmpty());
    }
    @Test public void reportNeverClaimsVerifiedIdentity() {
        assertTrue(data(-40,-70,-40).summary().contains("UNVERIFIED"));
    }
}
