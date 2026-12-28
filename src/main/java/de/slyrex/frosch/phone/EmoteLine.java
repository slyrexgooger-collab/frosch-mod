package de.slyrex.frosch.phone;

import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Emote;
import de.slyrex.frosch.cosmetic.EmotePlay;

import java.util.UUID;

/** Emotes on their way to the others and back, over the line of the phone. */
public final class EmoteLine {
    private EmoteLine() {
    }

    /** The player starts an emote; "stop" ends it. */
    public static void start(String emote) {
        JsonObject o = new JsonObject();
        o.addProperty("t", "emote");
        o.addProperty("e", emote);
        Line.send(o);
    }

    /** The player joins somebody who waits for a partner. */
    public static void join(UUID who, String emote) {
        JsonObject o = new JsonObject();
        o.addProperty("t", "emote.yes");
        o.addProperty("u", People.id(who));
        o.addProperty("e", emote);
        if (!Line.send(o)) Phone.say("Emotes", "The Frog-Phone has no connection right now.");
    }

    /** Somebody starts an emote. */
    static void got(JsonObject o) {
        String who = o.get("u").getAsString(), id = o.get("e").getAsString();
        Emote e = Emote.get(id);
        if (id.equals("stop")) EmotePlay.end(People.uuid(who));
        else if (e != null && FroschConfig.get().moves.others && People.bond(who) != People.Bond.BLOCKED) EmotePlay.begin(People.uuid(who), e);
    }

    /** Two have found each other. */
    static void pair(JsonObject o) {
        Emote e = Emote.get(o.get("e").getAsString());
        if (e != null && e.two()) EmotePlay.pair(People.uuid(o.get("a").getAsString()), People.uuid(o.get("b").getAsString()), e, o.get("r").getAsInt());
    }
}
