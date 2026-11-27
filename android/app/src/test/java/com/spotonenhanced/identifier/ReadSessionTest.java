package com.spotonenhanced.identifier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class ReadSessionTest {
    static class Fake implements DiscoverySession.Transport {
        DiscoverySession.Listener listener;
        DiscoverySession.ReadResult pending;
        List<String> ids = new ArrayList<>(); int closes; boolean accepted=true;
        public void open(DiscoverySession.Listener l) { listener=l; }
        public boolean discover() { return true; }
        public String inventory() { return "metadata"; }
        public boolean read(String id, DiscoverySession.ReadResult callback) { ids.add(id); pending=callback; return accepted; }
        public void close() { closes++; }
        void ready() { listener.connected(); listener.discovered(0); }
    }
    @Test public void exactAllowlistRejectsWritesUnknownServiceAndUnknownId() {
        assertEquals(6, new HashSet<>(ReadPolicy.IDS).size());
        for(String id: ReadPolicy.IDS) {
            assertTrue(ReadPolicy.allowed(ReadPolicy.SERVICE,id,2));
            for(int flags: new int[]{0,4,8,10,18}) assertFalse(ReadPolicy.allowed(ReadPolicy.SERVICE,id,flags));
            assertFalse(ReadPolicy.allowed("unknown",id,2));
        }
        assertFalse(ReadPolicy.allowed(ReadPolicy.SERVICE,"unknown",2));
    }
    @Test public void sixReadsAreSequentialAndDuplicateCallbacksIgnored() {
        Fake t=new Fake(); List<String> out=new ArrayList<>();
        new DiscoverySession(t,out::add,true).start(); t.ready();
        for(int i=0;i<6;i++) {
            assertEquals(i+1,t.ids.size()); DiscoverySession.ReadResult callback=t.pending;
            callback.complete(0,new byte[]{(byte)i}); callback.complete(0,new byte[]{99});
        }
        assertEquals(ReadPolicy.IDS,t.ids); assertEquals(1,t.closes); assertEquals(1,out.size());
        assertTrue(out.get(0).contains("6/6")); assertTrue(out.get(0).contains("UNKNOWN"));
    }
    @Test public void allErrorsStopAndKeepEarlierReadWithoutRetry() {
        for(int status: new int[]{5,8,15,133,-2,-3}) {
            Fake t=new Fake(); List<String> out=new ArrayList<>();
            new DiscoverySession(t,out::add,true).start(); t.ready();
            t.pending.complete(0,new byte[]{1}); t.pending.complete(status,null);
            assertEquals(2,t.ids.size()); assertEquals(1,t.closes); assertTrue(out.get(0).contains("1/6"));
        }
    }
    @Test public void cancellationSuppressesLateRead() {
        Fake t=new Fake(); List<String> out=new ArrayList<>();
        DiscoverySession s=new DiscoverySession(t,out::add,true); s.start(); t.ready(); s.cancel("background");
        t.pending.complete(0,new byte[]{1}); t.listener.discovered(0);
        assertEquals(1,t.ids.size()); assertEquals(1,t.closes); assertTrue(out.get(0).contains("0/6"));
    }
    @Test public void rejectedReadCloses() {
        Fake t=new Fake(); t.accepted=false; List<String> out=new ArrayList<>();
        new DiscoverySession(t,out::add,true).start(); t.ready();
        assertEquals(1,t.closes); assertTrue(out.get(0).contains("not started"));
    }
    @Test public void missingAndOversizedValuesStop() {
        for(byte[] bytes: new byte[][]{null,new byte[513]}) {
            Fake t=new Fake(); List<String> out=new ArrayList<>();
            new DiscoverySession(t,out::add,true).start(); t.ready(); t.pending.complete(0,bytes);
            assertEquals(1,t.ids.size()); assertEquals(1,t.closes); assertTrue(out.get(0).contains("0/6"));
        }
    }
    @Test public void metadataModeNeverReadsValues() {
        Fake t=new Fake(); List<String> out=new ArrayList<>();
        new DiscoverySession(t,out::add).start(); t.ready();
        assertEquals(0,t.ids.size()); assertTrue(out.get(0).contains("metadata"));
    }
}
