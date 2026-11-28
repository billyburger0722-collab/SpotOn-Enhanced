package com.spotonenhanced.identifier;
import java.util.*;

public final class ReportText {
    private ReportText() {}
    public static String session(Collection<Evidence> evidence, int completedPhases) {
        List<Evidence> sorted = new ArrayList<>(evidence);
        sorted.sort(Comparator.comparingInt(Evidence::contrast).reversed().thenComparingInt(e -> e.label));
        long matches = sorted.stream().filter(Evidence::followsMovement).count();
        StringBuilder out = new StringBuilder("SpotOn Companion 0.5.0 — Bluetooth report\n");
        out.append("Omni identity: UNVERIFIED. Proximity is not authentication.\n");
        out.append("Completed positions: ").append(Math.max(0, Math.min(3, completedPhases))).append("/3\n");
        out.append("Observed devices: ").append(sorted.size()).append("\n");
        out.append("Movement candidates: ").append(matches).append("\n");
        if (sorted.isEmpty()) out.append("No advertisements recorded in this session.\n");
        out.append("All observed devices, ordered by movement contrast. Names are self-advertised, not verified identities.\n");
        for (Evidence item : sorted)
            out.append("\n").append(item.summary()).append("\n");
        out.append("\nIncludes advertised names, Bluetooth addresses and raw advertising data. No GPS or account credentials are collected.\n");
        return out.toString();
    }
    public static String candidate(Evidence evidence) {
        return "SpotOn Companion 0.5.0 — candidate report\n"
            + "Omni identity: UNVERIFIED. Proximity is not authentication.\n"
            + evidence.summary() + "\n";
    }
}
