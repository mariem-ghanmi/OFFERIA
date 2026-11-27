package com.offeria.util;

public final class PhoneUtil {
    private PhoneUtil() {}

    /** Normalise un numéro tunisien en +216XXXXXXXX ; renvoie null si invalide. */
    public static String normalizeTn(String raw) {
        if (raw == null) return null;
        String s = raw.replaceAll("[\\s.-]", "");
        if (s.startsWith("00216")) s = s.substring(5);
        else if (s.startsWith("+216")) s = s.substring(4);
        if (!s.matches("[2-579]\\d{7}")) return null;
        return "+216" + s;
    }
}
