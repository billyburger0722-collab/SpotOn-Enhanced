package com.spotonenhanced.identifier;

import java.util.*;

public final class Evidence {
    public final int label;
    public final List<List<Integer>> samples = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    public final Set<String> services = new TreeSet<>();
    public final Map<Integer, Set<Integer>> manufacturerLengths = new TreeMap<>();
    public boolean advertisedName;
    public Evidence(int label) { this.label = label; }
    public void add(int phase, int rssi) {
        if (phase < 0 || phase > 2 || rssi < -127 || rssi > 0) return;
        List<Integer> list = samples.get(phase);
        if (list.size() < 300) list.add(rssi);
    }
    public static int median(List<Integer> values) {
        if (values.isEmpty()) return -127;
        List<Integer> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        return sorted.get(sorted.size() / 2);
    }
    public boolean sufficient() { return samples.stream().allMatch(s -> s.size() >= 3); }
    public int contrast() {
        if (!sufficient()) return Integer.MIN_VALUE;
        return Math.min(median(samples.get(0)), median(samples.get(2))) - median(samples.get(1));
    }
    public boolean followsMovement() {
        return sufficient() && contrast() >= 10
            && Math.abs(median(samples.get(0)) - median(samples.get(2))) <= 12;
    }
    public String summary() {
        StringBuilder text = new StringBuilder("Candidate " + label + " — ");
        text.append(followsMovement() ? "follows movement; identity UNVERIFIED" :
            sufficient() ? "no clear movement match" : "insufficient samples");
        text.append("\nMedian RSSI near / away / back: ");
        for (List<Integer> phase : samples) text.append(phase.isEmpty() ? "—" : median(phase)).append(" ");
        text.append("dBm\nSamples: ");
        for (List<Integer> phase : samples) text.append(phase.size()).append(" ");
        text.append("\nAdvertised name present: ").append(advertisedName);
        text.append("\nService UUIDs: ").append(services.isEmpty() ? "not advertised" : services);
        text.append("\nManufacturer IDs and payload lengths: ");
        if (manufacturerLengths.isEmpty()) text.append("not advertised");
        manufacturerLengths.forEach((id, lengths) -> text.append(String.format(Locale.ROOT,
            "0x%04X=%s bytes ", id, lengths)));
        return text.toString();
    }
}
