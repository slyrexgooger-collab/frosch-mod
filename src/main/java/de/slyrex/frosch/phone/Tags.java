package de.slyrex.frosch.phone;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.TagSettings;
import de.slyrex.frosch.cosmetic.Tag;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** How the names of the others with the mod look. The looks come and go over the line of the phone. */
public final class Tags {
    /** Milliseconds without a change before the own look is sent: whoever tries ten signs sends only the last one. */
    private static final long WAIT = 3000;

    private static final Map<UUID, Tag> OTHERS = new HashMap<>();
    /** What the server knows about the own name, and what it should know. */
    private static String sent = "", wanted = "";
    private static long changed;

    private Tags() {
    }

    /** The look of the name of another player, or null. */
    public static Tag of(UUID player) {
        return OTHERS.get(player);
    }

    /** True if the others get the look right now. */
    public static boolean shared() {
        return Line.on() && !sent.isEmpty();
    }

    static void welcome(JsonObject cards) {
        OTHERS.clear();
        sent = "";
        for (Map.Entry<String, JsonElement> e : cards.entrySet()) got(e.getKey(), e.getValue().getAsString());
    }

    static void got(String id, String look) {
        if (id.equals(People.me())) {
            sent = look;
            return;
        }
        Tag t = Tag.read(look);
        if (t == null) OTHERS.remove(People.uuid(id));
        else OTHERS.put(People.uuid(id), t);
    }

    /** Called every second. */
    static void tick() {
        TagSettings c = FroschConfig.get().tag;
        String look = c.on && c.share ? Tag.mine().code() : "";
        long now = System.currentTimeMillis();
        if (!look.equals(wanted)) {
            wanted = look;
            changed = now;
        }
        if (look.equals(sent) || now - changed < WAIT) return;
        JsonObject o = new JsonObject();
        o.addProperty("t", "card");
        o.addProperty("x", look);
        if (Line.send(o)) sent = look;
    }
}
