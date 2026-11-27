package com.spotonenhanced.identifier;
import java.util.*;

public final class ReportText {
    private ReportText() {}
    public static String session(Collection<Evidence> evidence, int completedPhases) {
        List<Evidence> sorted = new ArrayList<>(evidence);
        sorted.sort(Comparator.comparingInt(Evidence::contrast).reversed().thenComparingInt(e -> e.label));
        long matches = sorted.stream().filter(Evidence::followsMovement).count();
        StringBuilder out = new StringBuilder("SpotOn Reports 0.2.1 — Bluetooth report\n");
        out.append("Omni identity: UNVERIFIED. Proximity is not authentication.\n");
        out.append("Completed positions: ").append(Math.max(0, Math.min(3, completedPhases))).append("/3\n");
        out.append("Observed devices: ").append(sorted.size()).append("\n");
        out.append("Movement candidates: ").append(matches).append("\n");
        if (sorted.isEmpty()) out.append("No advertisements recorded in this session.\n");
        if (sorted.size() > 10) out.append("Showing the top 10 by movement contrast; use individual candidate reports for others.\n");
        for (Evidence item : sorted.subList(0, Math.min(10, sorted.size())))
            out.append("\n").append(item.summary()).append("\n");
        out.append("\nNo MAC addresses, raw names, raw manufacturer payloads or GPS included.\n");
        return out.toString();
    }
    public static String candidate(Evidence evidence) {
        return "SpotOn Reports 0.2.1 — candidate report\n"
            + "Omni identity: UNVERIFIED. Proximity is not authentication.\n"
            + evidence.summary() + "\n";
    }
}
