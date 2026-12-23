package de.slyrex.frosch.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Player check: players vote others up (can be trusted) or down (scammer) on the Frosch server. A
 * vote is signed with the player's Mojang chat key, so nobody can vote in someone else's name.
 */
public final class Reputation {
    /** Reasons to pick from; the server only knows these keys. */
    public static final Map<String, String> BAD = new LinkedHashMap<>(), GOOD = new LinkedHashMap<>();

    static {
        BAD.put("trade", "Scammed a trade");
        BAD.put("tpa", "TPA trap");
        BAD.put("fake", "Fake shop or offer");
        BAD.put("debt", "Never paid back");
        BAD.put("other", "Something else");
        GOOD.put("fair", "Fair trade");
        GOOD.put("help", "Helped me");
        GOOD.put("known", "I know them well");
    }

    /** Votes for one name. reasons counts how often each reason was given, lastBad is the day of the newest warning. */
    public record Result(String name, int up, int down, Map<String, Integer> reasons, String lastBad) {
        public int votes() {
            return up + down;
        }

        /** The own vote: -1, 0 or 1. */
        public int mine() {
            return FroschConfig.get().myVotes.getOrDefault(key(name), 0);
        }

        /** -2 = warn, -1 = careful, 0 = nobody knows yet, 1 = trusted. */
        public int verdict() {
            if (down >= 3 && down >= up * 2) return -2;
            if (down > 0 && down >= up) return -1;
            return up >= 3 && up >= down * 3 ? 1 : 0;
        }

        /** The reason that was given most often, or null. */
        public String topReason() {
            return reasons.entrySet().stream().filter(e -> BAD.containsKey(e.getKey()) && !e.getKey().equals("other"))
                    .max(Map.Entry.comparingByValue()).map(e -> BAD.get(e.getKey())).orElse(null);
        }
    }

    private static final long KEEP = 10 * 60_000L;
    private static final Map<String, Result> CACHE = new ConcurrentHashMap<>();
    /** Names the automatic check already asked for, and when. */
    private static final Map<String, Long> ASKED = new ConcurrentHashMap<>();
    /** When the player voted, because the server needs up to a minute until everybody sees it. */
    private static final Map<String, Long> VOTED = new ConcurrentHashMap<>();

    private Reputation() {
    }

    public static boolean validName(String name) {
        return name.matches("[A-Za-z0-9_]{3,16}");
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    /** The last known votes of a player, or null. */
    public static Result known(String name) {
        return CACHE.get(key(name));
    }

    public static CompletableFuture<Result> lookup(String name) {
        return FroschServer.get("/rep?name=" + URLEncoder.encode(name, StandardCharsets.UTF_8)).thenApply(res -> {
            Result r = parse(res), old = CACHE.get(key(name));
            Long voted = VOTED.get(key(name));
            // right after a vote the server can still answer with the old numbers
            if (old != null && voted != null && System.currentTimeMillis() - voted < 90_000) return old;
            CACHE.put(key(name), r);
            return r;
        });
    }

    /** vote: 1 = trusted, -1 = scammer, 0 = take the vote back. */
    public static CompletableFuture<Result> vote(String name, int vote, String reason) {
        JsonObject body = new JsonObject();
        body.addProperty("target", name);
        body.addProperty("vote", vote);
        if (!reason.isEmpty()) body.addProperty("reason", reason);
        return FroschServer.post("/rep/vote", body, "frosch-vote", key(name) + "|" + vote, reason.isEmpty() ? "" : "|" + reason).thenApply(res -> {
            Result r = parse(res);
            VOTED.put(key(name), System.currentTimeMillis());
            CACHE.put(key(name), r);
            Minecraft.getInstance().execute(() -> {
                Map<String, Integer> mine = FroschConfig.get().myVotes;
                if (vote == 0) mine.remove(key(name));
                else mine.put(key(name), vote);
                FroschConfig.save();
            });
            return r;
        });
    }

    private static Result parse(JsonObject o) {
        Map<String, Integer> reasons = new LinkedHashMap<>();
        if (o.has("reasons") && o.get("reasons").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("reasons").entrySet()) reasons.put(e.getKey(), e.getValue().getAsInt());
        }
        return new Result(o.get("name").getAsString(), o.get("up").getAsInt(), o.get("down").getAsInt(), reasons,
                o.has("lastBad") ? o.get("lastBad").getAsString() : "");
    }

    // ---------- warning about strangers ----------

    /** Looks up a player who wrote or wants to teleport, and warns if others voted against them. */
    static void checkStranger(String name) {
        if (!FroschConfig.get().checkStrangers || !validName(name)) return;
        long now = System.currentTimeMillis();
        Long last = ASKED.get(key(name));
        if (last != null && now - last < KEEP) return;
        ASKED.put(key(name), now);
        lookup(name).thenAccept(r -> {
            if (r.verdict() >= 0) return;
            String votes = r.down + (r.down == 1 ? " player warns" : " players warn") + " about " + r.name + (r.up > 0 ? ", " + r.up + " trust them" : "");
            String why = r.topReason() == null ? "" : " (" + r.topReason().toLowerCase(Locale.ROOT) + ")";
            FroschClient.notify("Careful: " + votes + why + ".", r.verdict() == -2 ? ChatFormatting.RED : ChatFormatting.GOLD);
            Toasts.show(r.verdict() == -2 ? "Likely a scammer" : "Be careful", votes, Icons.of(Items.SHIELD));
        }).exceptionally(e -> null);
    }
}
