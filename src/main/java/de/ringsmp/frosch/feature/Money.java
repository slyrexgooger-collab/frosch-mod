package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Money tracker: reads money messages from chat (session, today, this week). */
public final class Money {
    public static double sessionIn, sessionOut;
    private static final Map<String, Pattern> CACHE = new HashMap<>();

    public record Entry(boolean in, double amount, long time) {
    }

    public static final List<Entry> RECENT = new ArrayList<>();

    private Money() {
    }

    public static void onChat(String plain) {
        FroschConfig c = FroschConfig.get();
        if (!c.moneyTracker || plain.startsWith("<")) return;
        Double in = match(plain, c.moneyPatternsIn);
        if (in != null) {
            add(true, in);
            return;
        }
        Double out = match(plain, c.moneyPatternsOut);
        if (out != null) add(false, out);
    }

    private static void add(boolean in, double amount) {
        FroschConfig c = FroschConfig.get();
        String day = LocalDate.now().toString();
        if (in) {
            sessionIn += amount;
            c.moneyEarned.merge(day, amount, Double::sum);
        } else {
            sessionOut += amount;
            c.moneySpent.merge(day, amount, Double::sum);
        }
        RECENT.add(new Entry(in, amount, System.currentTimeMillis()));
        while (RECENT.size() > 30) RECENT.remove(0);
        FroschConfig.save();
    }

    private static Double match(String plain, List<String> patterns) {
        for (String p : patterns) {
            Pattern pattern = CACHE.computeIfAbsent(p, k -> {
                try {
                    return Pattern.compile(k, Pattern.CASE_INSENSITIVE);
                } catch (Exception e) {
                    return null;
                }
            });
            if (pattern == null) continue;
            Matcher m = pattern.matcher(plain);
            if (m.find()) {
                try {
                    Double v = parse(m.group("amount"));
                    if (v != null) return v;
                } catch (IllegalArgumentException ignored) {
                    // pattern without "amount" group
                }
            }
        }
        return null;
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

    public static double today(boolean in) {
        return (in ? FroschConfig.get().moneyEarned : FroschConfig.get().moneySpent).getOrDefault(LocalDate.now().toString(), 0.0);
    }

    public static double week(boolean in) {
        Map<String, Double> map = in ? FroschConfig.get().moneyEarned : FroschConfig.get().moneySpent;
        LocalDate d = LocalDate.now().with(DayOfWeek.MONDAY);
        double sum = 0;
        for (int i = 0; i < 7; i++) sum += map.getOrDefault(d.plusDays(i).toString(), 0.0);
        return sum;
    }

    public static double dayNet(LocalDate d) {
        String k = d.toString();
        return FroschConfig.get().moneyEarned.getOrDefault(k, 0.0) - FroschConfig.get().moneySpent.getOrDefault(k, 0.0);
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

    public static void resetSession() {
        sessionIn = sessionOut = 0;
        RECENT.clear();
    }
}
