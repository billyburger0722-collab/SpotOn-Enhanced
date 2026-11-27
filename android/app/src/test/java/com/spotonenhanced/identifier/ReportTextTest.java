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
    @Test public void bestCandidateIncludedWhenReportIsBounded() {
        List<Evidence> list = new ArrayList<>();
        for(int i=1; i<=12; i++) list.add(new Evidence(i));
        Evidence best = list.get(11);
        for(int i=0;i<4;i++) { best.add(0,-40); best.add(1,-70); best.add(2,-40); }
        String text = ReportText.session(list,3);
        assertTrue(text.contains("Observed devices: 12"));
        assertTrue(text.contains("top 10"));
        assertTrue(text.indexOf("Candidate 12") < text.indexOf("Candidate 1 —"));
        assertFalse(text.contains("Candidate 11 —"));
    }
    @Test public void candidateReportContainsEvidenceAndNoOtherCandidates() {
        Evidence e = new Evidence(2);
        e.services.add("0000180f-0000-1000-8000-00805f9b34fb");
        String text = ReportText.candidate(e);
        assertTrue(text.contains("0000180f"));
        assertTrue(text.contains("Candidate 2"));
        assertFalse(text.contains("Candidate 1"));
    }
}
