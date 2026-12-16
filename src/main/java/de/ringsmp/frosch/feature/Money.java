package de.ringsmp.frosch.feature;

import java.util.Locale;

/** Reads and writes money amounts like "1,234.50", "2.5k" or "$10m". */
public final class Money {
    private Money() {
    }

    /** Parses "1,234.50", "1.234,50", "2.5k", "10m". */
    public static Double parse(String s) {
        if (s == null) return null;
        s = s.trim().replace(" ", "").replace("$", "");
        double mult = 1;
        char last = Character.toLowerCase(s.isEmpty() ? ' ' : s.charAt(s.length() - 1));
        if (last == 'k' || last == 'm' || last == 'b') {
            mult = last == 'k' ? 1e3 : last == 'm' ? 1e6 : 1e9;
            s = s.substring(0, s.length() - 1);
        }
        boolean comma = s.contains(","), dot = s.contains(".");
        if (comma && dot) {
            if (s.lastIndexOf(',') > s.lastIndexOf('.')) s = s.replace(".", "").replace(',', '.');
            else s = s.replace(",", "");
        } else if (comma) {
            s = s.matches("\\d{1,3}(,\\d{3})+") ? s.replace(",", "") : s.replace(',', '.');
        } else if (dot && s.matches("\\d{1,3}(\\.\\d{3})+")) {
            s = s.replace(".", "");
        }
        try {
            return Double.parseDouble(s) * mult;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String fmt(double v) {
        double a = Math.abs(v);
        String s;
        if (a >= 1e9) s = trim(a / 1e9) + "b";
        else if (a >= 1e6) s = trim(a / 1e6) + "m";
        else if (a >= 1e3) s = trim(a / 1e3) + "k";
        else s = trim(a);
        return (v < 0 ? "-" : "") + "$" + s;
    }

    private static String trim(double v) {
        String s = String.format(Locale.ROOT, "%.2f", v);
        while (s.contains(".") && (s.endsWith("0") || s.endsWith("."))) s = s.substring(0, s.length() - 1);
        return s;
    }
}
