package com.spotonenhanced.identifier;

public final class CollarIdentity {
    private CollarIdentity() {}
    public static boolean matches(Evidence evidence, String address, String name) {
        return !address.isEmpty() && !name.isEmpty() && evidence.address.equals(address)
            && evidence.displayName().equals(name);
    }
}
