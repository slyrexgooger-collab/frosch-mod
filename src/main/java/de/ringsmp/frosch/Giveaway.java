package de.ringsmp.frosch;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Tägliches Giveaway vom 14.12. bis 24.12.: jeden Tag 1 Gewinner. */
public final class Giveaway {
    public static final int MONTH = 12;
    public static final int FIRST_DAY = 14;
    public static final int LAST_DAY = 24;

    private static final Map<String, String> remoteWinners = new ConcurrentHashMap<>();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static long lastFetch;

    private Giveaway() {
    }

    public static int year() {
        return LocalDate.now().getYear();
    }

    public static List<LocalDate> days() {
        List<LocalDate> list = new ArrayList<>();
        for (int d = FIRST_DAY; d <= LAST_DAY; d++) list.add(LocalDate.of(year(), MONTH, d));
        return list;
    }

    public static LocalDateTime drawTime(LocalDate day) {
        FroschConfig c = FroschConfig.get();
        return day.atTime(clamp(c.giveawayHour, 0, 23), clamp(c.giveawayMinute, 0, 59));
    }

    public static boolean isGiveawayDay(LocalDate day) {
        return day.getMonthValue() == MONTH && day.getDayOfMonth() >= FIRST_DAY && day.getDayOfMonth() <= LAST_DAY;
    }

    /** Nächste Ziehung ab jetzt oder null, wenn alle vorbei sind. */
    public static LocalDateTime nextDraw(LocalDateTime now) {
        for (LocalDate d : days()) {
            LocalDateTime t = drawTime(d);
            if (t.isAfter(now)) return t;
        }
        return null;
    }

    public static boolean isOver(LocalDateTime now) {
        return nextDraw(now) == null;
    }

    public static String winner(LocalDate day) {
        String key = day.toString();
        String w = remoteWinners.get(key);
        if (w == null || w.isBlank()) w = FroschConfig.get().giveawayWinners.get(key);
        return w == null || w.isBlank() ? null : w;
    }

    public static String countdown(LocalDateTime now, LocalDateTime target) {
        long s = Math.max(0, Duration.between(now, target).getSeconds());
        long days = s / 86400;
        long h = (s % 86400) / 3600;
        long m = (s % 3600) / 60;
        long sec = s % 60;
        if (days > 0) return String.format("%dd %02d:%02d:%02d", days, h, m, sec);
        return String.format("%02d:%02d:%02d", h, m, sec);
    }

    public static String timeLabel() {
        FroschConfig c = FroschConfig.get();
        return String.format("%02d:%02d", clamp(c.giveawayHour, 0, 23), clamp(c.giveawayMinute, 0, 59));
    }

    /** Lädt die Gewinnerliste von der eingestellten Adresse (höchstens alle 5 Minuten). */
    public static void refreshWinners(boolean force) {
        String url = FroschConfig.get().giveawayWinnersUrl;
        if (url == null || url.isBlank()) return;
        long now = System.currentTimeMillis();
        if (!force && now - lastFetch < 5 * 60_000L) return;
        lastFetch = now;
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url.trim()))
                    .timeout(Duration.ofSeconds(10))
                    .header("User-Agent", "FroschMod")
                    .GET().build();
            HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(res -> {
                if (res.statusCode() != 200) return;
                JsonElement root = JsonParser.parseString(res.body());
                if (!root.isJsonObject()) return;
                JsonObject obj = root.getAsJsonObject();
                for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                    if (e.getValue().isJsonPrimitive()) remoteWinners.put(e.getKey(), e.getValue().getAsString());
                }
            }).exceptionally(t -> null);
        } catch (Exception e) {
            FroschClient.LOG.warn("Ungueltige Gewinner-Adresse: {}", url);
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
