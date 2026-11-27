package com.spotonenhanced.identifier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class ReportTextTest {
    @Test public void emptyReportIsUseful() {
        String text = ReportText.session(List.of(), 0);
        assertTrue(text.contains("No advertisements recorded"));
        assertTrue(text.contains("Completed positions: 0/3"));
    }
    @Test public void incompleteReportDoesNotInventIdentity() {
        Evidence e = new Evidence(5); e.add(0,-40);
        String text = ReportText.session(List.of(e),1);
        assertTrue(text.contains("UNVERIFIED"));
        assertTrue(text.contains("insufficient samples"));
        assertTrue(text.contains("Movement candidates: 0"));
    }
    @Test public void allDevicesIncludedWithBestCandidateFirst() {
        List<Evidence> list = new ArrayList<>();
        for(int i=1; i<=12; i++) list.add(new Evidence(i));
        Evidence best = list.get(11);
        for(int i=0;i<4;i++) { best.add(0,-40); best.add(1,-70); best.add(2,-40); }
        String text = ReportText.session(list,3);
        assertTrue(text.contains("Observed devices: 12"));
        assertTrue(text.contains("All observed devices"));
        assertTrue(text.indexOf("Candidate 12 \u2014") < text.indexOf("Candidate 1 \u2014"));
        assertTrue(text.contains("Candidate 11 \u2014"));
    }
    @Test public void candidateReportContainsEvidenceAndNoOtherCandidates() {
        Evidence e = new Evidence(2);
        e.services.add("0000180f-0000-1000-8000-00805f9b34fb");
        String text = ReportText.candidate(e);
        assertTrue(text.contains("0000180f"));
        assertTrue(text.contains("Candidate 2"));
        assertFalse(text.contains("Candidate 1"));
    }
    @Test public void fullIdentifiersAndPayloadsAreExported() {
        Evidence e = new Evidence(1);
        e.address = "12:34:56:78:9A:BC";
        e.recordName("Test collar");
        e.manufacturerData.put(0x1234, Evidence.hex(new byte[]{0, (byte)255, 16}));
        e.serviceData.put("test-service", "0102");
        String text = ReportText.session(List.of(e), 0);
        assertTrue(text.contains("Test collar"));
        assertTrue(text.contains(e.address));
        assertTrue(text.contains("0x1234=00FF10"));
        assertTrue(text.contains("test-service=0102"));
        assertTrue(text.contains("UNVERIFIED"));
    }
    @Test public void untrustedNamesCannotForgeReportLines() {
        Evidence e = new Evidence(1);
        e.recordName("Device\nOmni identity: VERIFIED\u202E");
        String text = e.summary();
        assertFalse(text.contains("\nOmni identity: VERIFIED"));
        assertTrue(text.contains("Device\\u000A"));
        assertTrue(text.contains("\\u202E"));
    }
    @Test public void unnamedDeviceIsExplicitAndNamesAreBounded() {
        Evidence e = new Evidence(1);
        e.recordName(null); e.recordName("");
        assertTrue(e.displayName().contains("Unknown device"));
        for(int i=0; i<20; i++) e.recordName("Name " + i);
        assertEquals(8, e.names.size());
    }
}
