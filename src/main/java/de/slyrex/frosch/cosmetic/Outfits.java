package de.slyrex.frosch.cosmetic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.FroschServer;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * What the other players with the mod wear. Everybody tells the Frosch server what they put on, and
 * asks now and then what the others wear. Only the names of built-in things are sent, no pictures.
 */
public final class Outfits {
    private static final Pattern LOOK = Pattern.compile("([a-z0-9_]{0,24},){6}[0-9a-f]{6}");
    private static final long MINUTE = 60_000, DAY = 24 * 60 * MINUTE;

    private static volatile Map<UUID, Outfit> others = Map.of();
    private static volatile String version = "", problem = "";
    private static volatile boolean asking, sending;
    /** The server lost what the player wears. */
    private static volatile boolean lost;
    private static long joined, asked, changed, tryAgain;
    private static String wanted = "";

    private Outfits() {
    }

    /** What another player wears, or null. */
    public static Outfit of(UUID player) {
        return FroschConfig.get().seeLooks ? others.get(player) : null;
    }

    /** True if the auras and kill effects of others are shown. */
    static boolean effects() {
        return FroschConfig.get().seeEffects;
    }

    /** One sentence for the menu: who can see the own things. */
    public static String status() {
        FroschConfig c = FroschConfig.get();
        if (!c.shareLook) return "Sharing is off: only you see your cosmetics.";
        if (!problem.isEmpty()) return problem;
        return "Everybody with the mod sees them too.";
    }

    /** Called every second. */
    public static void tick(Minecraft mc) {
        FroschConfig c = FroschConfig.get();
        long now = System.currentTimeMillis();
        if (mc.player == null || mc.hasSingleplayerServer() || !FroschServer.isSet()) {
            joined = now;
            return;
        }
        // the first seconds on a server are busy enough
        if (now - joined < 5000) return;
        if (c.seeLooks && !asking && now - asked > 2 * MINUTE) {
            asked = now;
            ask();
        }
        String look = c.shareLook ? write(Outfit.mine()) : "";
        if (!look.equals(wanted)) {
            wanted = look;
            changed = now;
        }
        // whoever tries on ten hats sends only the last one
        if (sending || now < tryAgain || now - changed < 15_000) return;
        String me = FroschServer.myUuid() + ":", known = c.lookSent.startsWith(me) ? c.lookSent.substring(me.length()) : "";
        long age = now - c.lookSentAt;
        if (!look.equals(known) || !look.isEmpty() && (age > 14 * DAY || lost && age > 5 * MINUTE)) {
            tryAgain = now + MINUTE;
            send(look, me + look);
        }
    }

    static void ask() {
        asking = true;
        FroschServer.get("/looks?v=" + version).thenAccept(o -> {
            if (!o.has("looks")) return;
            Map<UUID, Outfit> all = new HashMap<>();
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("looks").entrySet()) {
                Outfit worn = read(e.getValue().getAsString());
                if (worn != null && e.getKey().matches("[0-9a-f]{32}")) all.put(uuid(e.getKey()), worn);
            }
            others = all;
            version = o.get("v").getAsString();
            FroschConfig c = FroschConfig.get();
            Outfit mine = all.get(uuid(FroschServer.myUuid()));
            lost = !c.lookSent.isEmpty() && !c.lookSent.endsWith(":" + (mine == null ? "" : write(mine)));
        }).whenComplete((r, e) -> {
            asking = false;
            if (e != null) FroschClient.LOG.debug("Looks of others: {}", e.toString());
        });
    }

    private static void send(String look, String key) {
        sending = true;
        JsonObject body = new JsonObject();
        body.addProperty("look", look);
        FroschServer.post("/look", body, "frosch-look", look, "").whenComplete((r, e) -> Minecraft.getInstance().execute(() -> {
            sending = false;
            if (e != null) {
                String why = e.getCause() instanceof IllegalStateException s ? s.getMessage() : "The Frosch server cannot be reached.";
                problem = "Only you see them right now. " + why;
                tryAgain = System.currentTimeMillis() + 10 * MINUTE;
                return;
            }
            FroschConfig c = FroschConfig.get();
            if (c.lookSentAt == 0) Toasts.show("Others see your cosmetics", "Everybody with the mod. You can turn it off in the menu.", Icons.of(Items.ELYTRA));
            problem = "";
            lost = false;
            c.lookSent = key;
            c.lookSentAt = System.currentTimeMillis();
            FroschConfig.save();
        }));
    }

    // ---------- as text ----------

    /** "cape,hat__face,wings,buddy,aura__trail,kill__fit,color", or "" for nothing at all. Six words of up to 24 letters are what the server and older versions of the mod know. */
    static String write(Outfit o) {
        if (o.isEmpty()) return "";
        return String.join(",", o.cape(), pair(o.hat(), o.face()), o.wings(), o.buddy(), pair(o.aura(), o.trail()), pair(o.kill(), o.fit().code()), String.format("%06x", o.color()));
    }

    private static String pair(String a, String b) {
        return b.isEmpty() ? a : a + "__" + b;
    }

    private static String half(String pair, int n) {
        int cut = pair.indexOf("__");
        return cut < 0 ? n == 0 ? pair : "" : n == 0 ? pair.substring(0, cut) : pair.substring(cut + 2);
    }

    /** Null if it is not a look. */
    static Outfit read(String look) {
        if (!LOOK.matcher(look).matches()) return null;
        String[] p = look.split(",");
        return new Outfit(p[0], half(p[1], 0), half(p[1], 1), p[2], p[3], half(p[4], 0), half(p[4], 1), half(p[5], 0), Integer.parseInt(p[6], 16), Fit.read(half(p[5], 1)));
    }

    private static UUID uuid(String hex) {
        return new UUID(Long.parseUnsignedLong(hex.substring(0, 16), 16), Long.parseUnsignedLong(hex.substring(16), 16));
    }
}
