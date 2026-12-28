package de.slyrex.frosch.phone;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.feature.FroschServer;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Friends, and the names and faces of everybody else. People are known by their account id: 32 letters without dashes. */
public final class People {
    public enum Bond {NONE, ASKED, ASKS, FRIEND, BLOCKED}

    public static final class Friend {
        public final String id;
        public Bond bond = Bond.NONE;
        public boolean on;
        /** When this friend was here the last time, 0 = they do not want to show it. */
        public long seen;

        private Friend(String id) {
            this.id = id;
        }
    }

    /** What Mojang says about somebody. */
    private static final class Face {
        private volatile Supplier<PlayerSkin> skin;
        private long asked;
    }

    private static final Map<String, Friend> ALL = new LinkedHashMap<>();
    private static final Map<String, Face> FACES = new HashMap<>();

    private People() {
    }

    public static String me() {
        return FroschServer.myUuid();
    }

    static UUID uuid(String id) {
        return new UUID(Long.parseUnsignedLong(id, 0, 16, 16), Long.parseUnsignedLong(id, 16, 32, 16));
    }

    public static String id(UUID uuid) {
        return uuid.toString().replace("-", "");
    }

    static boolean isId(String s) {
        return s != null && s.length() == 32 && s.chars().allMatch(c -> c >= '0' && c <= '9' || c >= 'a' && c <= 'f');
    }

    // ---------- friends ----------

    public static Bond bond(String id) {
        Friend f = ALL.get(id);
        return f == null ? Bond.NONE : f.bond;
    }

    /** Everybody with this bond; friends who are here come first, then by their name. */
    public static List<Friend> all(Bond bond) {
        List<Friend> out = new ArrayList<>();
        for (Friend f : ALL.values()) if (f.bond == bond) out.add(f);
        out.sort(Comparator.comparing((Friend f) -> !f.on).thenComparing(f -> name(f.id).toLowerCase(Locale.ROOT)));
        return out;
    }

    public static boolean here(String id) {
        Friend f = ALL.get(id);
        return f != null && f.on && Line.on();
    }

    /** "Online", "5 min ago" or nothing. */
    static String status(String id) {
        Friend f = ALL.get(id);
        if (f == null || f.bond != Bond.FRIEND) return "";
        if (here(id)) return "Online";
        return f.seen == 0 ? "" : "Seen " + Time.ago(f.seen);
    }

    static void welcome(JsonArray list) {
        ALL.clear();
        for (JsonElement e : list) change(e.getAsJsonObject());
    }

    static Friend change(JsonObject o) {
        String id = o.get("u").getAsString();
        if (!isId(id)) return null;
        Friend f = ALL.computeIfAbsent(id, Friend::new);
        f.bond = switch (o.get("s").getAsString()) {
            case "asked" -> Bond.ASKED;
            case "asks" -> Bond.ASKS;
            case "friend" -> Bond.FRIEND;
            case "blocked" -> Bond.BLOCKED;
            default -> Bond.NONE;
        };
        f.on = o.has("on") && o.get("on").getAsBoolean();
        f.seen = o.has("at") ? o.get("at").getAsLong() : 0;
        if (f.bond == Bond.NONE) ALL.remove(id);
        return f;
    }

    static void here(String id, boolean on, long at) {
        Friend f = ALL.get(id);
        if (f == null) return;
        f.on = on;
        f.seen = at;
    }

    static void forget() {
        ALL.clear();
    }

    private static void tell(String type, String id) {
        JsonObject o = new JsonObject();
        o.addProperty("t", type);
        o.addProperty("u", id);
        Line.send(o);
    }

    public static void ask(String id) {
        tell("friend.add", id);
    }

    public static void accept(String id) {
        tell("friend.yes", id);
    }

    /** Says no, takes a question back or ends a friendship. */
    public static void remove(String id) {
        tell("friend.no", id);
    }

    public static void block(String id) {
        tell("friend.block", id);
    }

    public static void unblock(String id) {
        tell("friend.free", id);
    }

    // ---------- names ----------

    /** The name of somebody. Until Mojang has answered it is a short piece of the id. */
    public static String name(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (id.equals(me())) return mc.getUser().getName();
        PlayerInfo info = info(id);
        if (info != null) {
            String name = info.getProfile().name();
            if (!name.equals(Store.get().names.put(id, name))) Store.save();
            return name;
        }
        String known = Store.get().names.get(id);
        if (known == null) face(id);
        return known == null ? "Player " + id.substring(0, 4) : known;
    }

    private static PlayerInfo info(String id) {
        var net = Minecraft.getInstance().getConnection();
        return net == null || !isId(id) ? null : net.getPlayerInfo(uuid(id));
    }

    /** Finds the account behind a name: first here, then at Mojang. */
    public static void find(String name, Consumer<String> found, Consumer<String> problem) {
        Minecraft mc = Minecraft.getInstance();
        if (!name.matches("[A-Za-z0-9_]{2,16}")) {
            problem.accept("That is not a Minecraft name.");
            return;
        }
        var net = mc.getConnection();
        if (net != null) for (PlayerInfo p : net.getOnlinePlayers()) {
            // servers without account check make up ids of version 3
            if (p.getProfile().name().equalsIgnoreCase(name) && p.getProfile().id().version() == 4) {
                found.accept(id(p.getProfile().id()));
                return;
            }
        }
        for (Map.Entry<String, String> e : Store.get().names.entrySet()) {
            if (e.getValue().equalsIgnoreCase(name)) {
                found.accept(e.getKey());
                return;
            }
        }
        Util.nonCriticalIoPool().execute(() -> {
            Optional<GameProfile> p;
            try {
                p = mc.services().profileResolver().fetchByName(name);
            } catch (RuntimeException e) {
                FroschClient.LOG.debug("Frog-Phone: name {}", e.toString());
                p = Optional.empty();
            }
            Optional<GameProfile> profile = p;
            mc.execute(() -> {
                if (profile.isEmpty()) problem.accept("Nobody has the name " + name + ".");
                else {
                    learn(profile.get());
                    found.accept(id(profile.get().id()));
                }
            });
        });
    }

    private static void learn(GameProfile p) {
        String id = id(p.id());
        if (!p.name().equals(Store.get().names.put(id, p.name()))) Store.save();
        FACES.computeIfAbsent(id, k -> new Face()).skin = Minecraft.getInstance().getSkinManager().createLookup(p, false);
    }

    // ---------- faces ----------

    private static Face face(String id) {
        Face f = FACES.computeIfAbsent(id, k -> new Face());
        long now = System.currentTimeMillis();
        if (f.skin != null || now - f.asked < 120_000 || !isId(id)) return f;
        f.asked = now;
        Minecraft mc = Minecraft.getInstance();
        UUID uuid = uuid(id);
        if (uuid.version() != 4) return f;
        Util.nonCriticalIoPool().execute(() -> {
            try {
                Optional<GameProfile> p = mc.services().profileResolver().fetchById(uuid);
                p.ifPresent(profile -> mc.execute(() -> learn(profile)));
            } catch (RuntimeException e) {
                FroschClient.LOG.debug("Frog-Phone: skin {}", e.toString());
            }
        });
        return f;
    }

    public static PlayerSkin skin(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (id.equals(me())) {
            if (mc.player != null) return mc.player.getSkin();
            Face mine = FACES.computeIfAbsent(id, k -> new Face());
            if (mine.skin == null) mine.skin = mc.getSkinManager().createLookup(mc.getGameProfile(), false);
            return mine.skin.get();
        }
        PlayerInfo info = info(id);
        if (info != null) return info.getSkin();
        Face f = face(id);
        return f.skin != null ? f.skin.get() : DefaultPlayerSkin.get(isId(id) ? uuid(id) : new UUID(0, 0));
    }

    /** The color that belongs to a person, always the same one. */
    static int color(String id) {
        return 0xFF000000 | Gfx.hsv((id.hashCode() * 31 & 1023) / 1023f, 0.42f, 0.72f);
    }

    /** The picture of a contact: a face in a circle. */
    public static void avatar(String id, float cx, float cy, float r) {
        int c = color(id);
        Gfx.ellipse(cx, cy, r, r, Gfx.lerpColor(c, 0xFFFFFFFF, 0.18f), Gfx.lerpColor(c, 0xFF000000, 0.22f));
        float size = r * 1.24f;
        drawFace(id, cx - size / 2, cy - size / 2, size);
    }

    static void drawFace(String id, float x, float y, float size) {
        var g = Gfx.raw();
        float k = size / 8f;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(k, k);
        PlayerFaceExtractor.extractRenderState(g, skin(id), 0, 0, 8);
        g.pose().popMatrix();
    }
}
