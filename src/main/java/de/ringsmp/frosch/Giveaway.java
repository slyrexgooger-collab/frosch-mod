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
        String url = winnersUrl();
        if (url.isEmpty()) return;
        long now = System.currentTimeMillis();
        LocalDateTime t = LocalDateTime.now();
        boolean nearDraw = isGiveawayDay(t.toLocalDate()) && !t.isBefore(drawTime(t.toLocalDate())) && t.isBefore(drawTime(t.toLocalDate()).plusMinutes(20));
        if (!force && now - lastFetch < (nearDraw ? 60_000L : 5 * 60_000L)) return;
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
            }).exceptionally(ex -> null);
        } catch (Exception e) {
            FroschClient.LOG.warn("Ungueltige Gewinner-Adresse: {}", url);
        }
    }


    // ---------- Automatic entry ----------

    private static final java.security.SecureRandom RNG = new java.security.SecureRandom();
    private static final java.util.Set<String> announced = ConcurrentHashMap.newKeySet();
    private static volatile boolean joining;
    private static volatile long lastJoinTry;
    /** Last error of the automatic entry, shown in the menu (null = none). */
    public static volatile String joinError;

    public static String serverBase() {
        String s = FroschConfig.get().giveawayServer;
        if (s == null) return "";
        s = s.trim();
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }

    private static String winnersUrl() {
        String url = FroschConfig.get().giveawayWinnersUrl;
        if (url != null && !url.isBlank()) return url.trim();
        String base = serverBase();
        return base.isEmpty() ? "" : base + "/winners";
    }

    /** Number of entries for a day as reported by the server, or -1. */
    public static int entryCount(LocalDate day) {
        String v = remoteWinners.get("count:" + day);
        try {
            return v == null ? -1 : Integer.parseInt(v);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static boolean onGiveawayServer(net.minecraft.client.Minecraft mc) {
        if (mc.player == null) return false;
        net.minecraft.client.multiplayer.ServerData sd = mc.getCurrentServer();
        if (sd == null) return false;
        String match = FroschConfig.get().giveawayServerMatch;
        if (match == null || match.isBlank()) return true;
        // joined by IP or a short domain: the name in the server list or the server description still says RingSmp
        String seen = squash(sd.ip + " " + sd.name + " " + (sd.motd == null ? "" : sd.motd.getString()));
        for (String m : match.split(",")) {
            if (!squash(m).isEmpty() && seen.contains(squash(m))) return true;
        }
        return false;
    }

    /** "Ring SMP" -> "ringsmp" */
    private static String squash(String s) {
        return s == null ? "" : s.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    public static boolean joinedToday(net.minecraft.client.Minecraft mc) {
        return FroschConfig.get().giveawayJoined.contains(LocalDate.now() + ":" + mc.getUser().getProfileId());
    }

    /** Short status for the menu. */
    public static String joinStatus(net.minecraft.client.Minecraft mc) {
        FroschConfig c = FroschConfig.get();
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        if (!c.giveawayAutoJoin) return "Automatic entry is off";
        if (serverBase().isEmpty()) return "Giveaway server not set up yet";
        if (!isGiveawayDay(today)) return isOver(now) ? "Giveaway is over" : "Starts on Dec " + FIRST_DAY;
        if (joinedToday(mc)) return "You are in today's draw!";
        if (!now.isBefore(drawTime(today))) return "Today's draw is done, next entry tomorrow";
        if (joinError != null) return "Entry failed: " + joinError;
        return "Join RingSmp to be entered automatically";
    }

    /** Called every second: enters the player once a day and announces the winner. */
    public static void tick(net.minecraft.client.Minecraft mc) {
        FroschConfig c = FroschConfig.get();
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        if (mc.player == null || !isGiveawayDay(today)) return;

        String w = winner(today);
        if (w != null && !now.isBefore(drawTime(today)) && announced.add(today.toString())) {
            if (w.equalsIgnoreCase(mc.getUser().getName())) {
                FroschClient.notify("You won today's " + c.giveawayPrize + " giveaway! Contact Slyrex to get your prize.", net.minecraft.ChatFormatting.GOLD);
            } else {
                FroschClient.notify("Today's " + c.giveawayPrize + " giveaway winner: " + w, net.minecraft.ChatFormatting.WHITE);
            }
        }

        if (!c.giveawayAutoJoin || serverBase().isEmpty() || joining) return;
        if (!now.isBefore(drawTime(today)) || joinedToday(mc) || !onGiveawayServer(mc)) return;
        long ms = System.currentTimeMillis();
        if (ms - lastJoinTry < 5 * 60_000L) return;
        lastJoinTry = ms;
        joining = true;

        net.minecraft.client.User user = mc.getUser();
        com.mojang.authlib.minecraft.MinecraftSessionService sessions = mc.services().sessionService();
        String url = serverBase() + "/join";
        java.util.concurrent.CompletableFuture.runAsync(() -> {
            try {
                byte[] b = new byte[20];
                RNG.nextBytes(b);
                StringBuilder serverId = new StringBuilder();
                for (byte x : b) serverId.append(String.format("%02x", x));
                // Proves to Mojang that this is the real account, exactly like joining a server.
                sessions.joinServer(user.getProfileId(), user.getAccessToken(), serverId.toString());

                JsonObject body = new JsonObject();
                body.addProperty("name", user.getName());
                body.addProperty("uuid", user.getProfileId().toString());
                body.addProperty("serverId", serverId.toString());
                HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                        .timeout(Duration.ofSeconds(15))
                        .header("User-Agent", "FroschMod")
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
                HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
                if (res.statusCode() == 200) {
                    String key = today + ":" + user.getProfileId();
                    net.minecraft.client.Minecraft.getInstance().execute(() -> {
                        if (!c.giveawayJoined.contains(key)) c.giveawayJoined.add(key);
                        c.giveawayJoined.removeIf(k -> !k.startsWith(String.valueOf(today.getYear())));
                        FroschConfig.save();
                    });
                    joinError = null;
                    FroschClient.notify("You are in today's " + c.giveawayPrize + " giveaway draw (" + timeLabel() + "). Good luck!", net.minecraft.ChatFormatting.WHITE);
                    refreshWinners(true);
                } else {
                    String reason = "server said " + res.statusCode();
                    try {
                        JsonObject o = JsonParser.parseString(res.body()).getAsJsonObject();
                        if (o.has("reason")) reason = o.get("reason").getAsString().replace('_', ' ');
                    } catch (Exception ignored) {
                    }
                    joinError = reason;
                }
            } catch (com.mojang.authlib.exceptions.AuthenticationException e) {
                joinError = "account could not be verified";
            } catch (Exception e) {
                joinError = "giveaway server not reachable";
            } finally {
                joining = false;
                // say it once a day in chat, so a failed entry does not go unnoticed
                String err = joinError;
                if (err != null && announced.add("error:" + today)) {
                    FroschClient.LOG.warn("Giveaway entry failed: {}", err);
                    FroschClient.notify("Giveaway entry failed (" + err + "). The mod tries again every 5 minutes.", net.minecraft.ChatFormatting.RED);
                }
            }
        });
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
