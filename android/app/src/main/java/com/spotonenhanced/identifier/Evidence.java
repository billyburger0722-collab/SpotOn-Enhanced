package com.spotonenhanced.identifier;

import java.util.*;

public final class Evidence {
    public final int label;
    public final List<List<Integer>> samples = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    public final Set<String> services = new TreeSet<>();
    public final Map<Integer, Set<Integer>> manufacturerLengths = new TreeMap<>();
    public boolean advertisedName;
    public long lastSeenElapsed;
    public String address = "unavailable";
    public final Set<String> names = new TreeSet<>();
    public final Map<Integer, String> manufacturerData = new TreeMap<>();
    public final Map<String, String> serviceData = new TreeMap<>();
    // Escape controls so nearby advertisements cannot forge report lines.
    public static String printable(String value) {
        StringBuilder out = new StringBuilder();
        value.codePoints().forEach(c -> {
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT)
                out.append(String.format(Locale.ROOT, "\\u%04X", c));
            else out.appendCodePoint(c);
        });
        return out.toString();
    }
    public static String hex(byte[] bytes) {
        if (bytes == null) return "";
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) out.append(String.format(Locale.ROOT, "%02X", b & 255));
        return out.toString();
    }
    public void recordName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            advertisedName = true;
            if (names.size() < 8) names.add(printable(name));
        }
    }
    public String displayName() {
        return names.isEmpty() ? "Unknown device (no advertised name)" : String.join(" / ", names);
    }
    public String title() { return displayName() + " • " + address + " • Candidate " + label; }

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
        text.append("\nAdvertised name: ").append(displayName());
        text.append("\nBluetooth address (may rotate): ").append(address);
        text.append("\nService UUIDs: ").append(services.isEmpty() ? "not advertised" : services);
        text.append("\nManufacturer IDs and payload lengths: ");
        if (manufacturerLengths.isEmpty()) text.append("not advertised");
        manufacturerLengths.forEach((id, lengths) -> text.append(String.format(Locale.ROOT,
            "0x%04X=%s bytes ", id, lengths)));
        text.append("\nManufacturer payloads (latest observed, hex): ");
        if (manufacturerData.isEmpty()) text.append("not advertised");
        manufacturerData.forEach((id, data) -> text.append(String.format(Locale.ROOT, "0x%04X=%s ", id, data)));
        text.append("\nService data (latest observed, hex): ").append(serviceData.isEmpty() ? "not advertised" : serviceData);
        return text.toString();
    }
}
