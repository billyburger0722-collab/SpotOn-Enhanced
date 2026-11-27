package com.spotonenhanced.identifier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class DiscoverySessionTest {
    private static class Fake implements DiscoverySession.Transport {
        DiscoverySession.Listener listener;
        int opens, discoveries, closes;
        boolean allowed = true, throwsOpen, throwsInventory;
        public void open(DiscoverySession.Listener l) { opens++; listener=l; if(throwsOpen) throw new SecurityException(); }
        public boolean discover() { discoveries++; return allowed; }
        public String inventory() { if(throwsInventory) throw new IllegalStateException(); return "Service test-uuid"; }
        public void close() { closes++; }
    }
    @Test public void successfulDiscoveryClosesExactlyOnce() {
        Fake t=new Fake(); List<String> results=new ArrayList<>();
        DiscoverySession s=new DiscoverySession(t, results::add);
        s.start(); s.start(); t.listener.connected(); t.listener.connected(); t.listener.discovered(0);
        t.listener.disconnected(0); t.listener.discovered(0);
        assertEquals(1,t.opens); assertEquals(1,t.discoveries); assertEquals(1,t.closes);
        assertEquals(1,results.size()); assertTrue(results.get(0).contains("Service test-uuid"));
    }
    @Test public void timeoutIgnoresLateCallbacksAndCannotRestart() {
        Fake t=new Fake(); List<String> results=new ArrayList<>();
        DiscoverySession s=new DiscoverySession(t, results::add); s.start(); s.cancel("timeout");
        t.listener.connected(); t.listener.discovered(0); s.start(); s.cancel("again");
        assertEquals(0,t.discoveries); assertEquals(1,t.closes); assertEquals(1,results.size());
        assertTrue(results.get(0).contains("timeout"));
    }
    @Test public void backgroundCancellationDuringDiscoveryCloses() {
        Fake t=new Fake(); List<String> results=new ArrayList<>();
        DiscoverySession s=new DiscoverySession(t, results::add); s.start(); t.listener.connected();
        s.cancel("background"); t.listener.discovered(0);
        assertEquals(1,t.closes); assertFalse(results.get(0).contains("Service test-uuid"));
    }
    @Test public void connectionErrorStopsWithoutDiscovery() {
        Fake t=new Fake(); List<String> results=new ArrayList<>();
        new DiscoverySession(t,results::add).start(); t.listener.disconnected(133);
        assertEquals(0,t.discoveries); assertEquals(1,t.closes); assertTrue(results.get(0).contains("133"));
    }
    @Test public void failedStartAndPermissionRevocationClose() {
        for(boolean denied: new boolean[]{false,true}) {
            Fake t=new Fake(); t.allowed=false; t.throwsOpen=denied;
            List<String> results=new ArrayList<>(); new DiscoverySession(t,results::add).start();
            if(!denied) t.listener.connected();
            assertEquals(1,t.closes); assertEquals(1,results.size());
            assertFalse(results.get(0).contains("completed"));
        }
    }
    @Test public void discoveryErrorDoesNotClaimSuccess() {
        Fake t=new Fake(); List<String> results=new ArrayList<>();
        new DiscoverySession(t,results::add).start(); t.listener.connected(); t.listener.discovered(5);
        assertEquals(1,t.closes); assertTrue(results.get(0).contains("failed"));
    }
    @Test public void metadataFailureCloses() {
        Fake t=new Fake(); t.throwsInventory=true; List<String> results=new ArrayList<>();
        new DiscoverySession(t,results::add).start(); t.listener.connected(); t.listener.discovered(0);
        assertEquals(1,t.closes); assertTrue(results.get(0).contains("Could not retrieve"));
    }
    @Test public void identityRequiresBothSavedNameAndAddress() {
        Evidence e=new Evidence(1); e.address="12:34:56:78:9A:BC"; e.recordName("Test collar");
        assertFalse(CollarIdentity.matches(e,"",""));
        assertFalse(CollarIdentity.matches(e,e.address,"Different name"));
        assertFalse(CollarIdentity.matches(e,"00:00:00:00:00:00",e.displayName()));
        assertTrue(CollarIdentity.matches(e,e.address,e.displayName()));
    }
}
