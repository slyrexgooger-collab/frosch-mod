package de.slyrex.frosch.phone;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.feature.Secrets;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** The middle of the Frog-Phone: gets everything the server says, and keeps the notices. */
public final class Phone {
    /** Something that happened while the player did not look. */
    static final class Notice {
        /** Id of the app it belongs to, and the person it is about ("" = nobody). */
        final String app, person, title, text;
        final long at = System.currentTimeMillis();
        /** Opens the right place in the app. */
        final Runnable open;

        Notice(String app, String person, String title, String text, Runnable open) {
            this.app = app;
            this.person = person;
            this.title = title;
            this.text = text;
            this.open = open;
        }
    }

    private static final int KEEP = 30;

    static final List<Notice> NOTICES = new ArrayList<>();
    public static KeyMapping key;
    /** The highest number of a message that waits on the server; 0 = nothing to confirm. */
    private static long got;
    private static int ticks;

    private Phone() {
    }

    public static void init() {
        KeyMapping.Category category = FroschClient.openKey().getCategory();
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.froschmod.phone", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, category));
        Calls.talkKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.froschmod.talk", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), category));
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            Calls.leave();
            Store.write(true);
        });
    }

    /** Opens the phone in one of its apps, or where it was if the name is empty. */
    public static void open(String app) {
        PhoneScreen.open();
        if (!app.isEmpty()) PhoneScreen.app(app);
    }

    /** The camera is open: what is in the glass has no crosshair. */
    public static boolean filming() {
        return PhoneScreen.front("camera");
    }

    static PhoneSettings settings() {
        return FroschConfig.get().phone;
    }

    public static void tick(Minecraft mc) {
        while (key.consumeClick()) if (mc.gui.screen() == null) PhoneScreen.open();
        Line.tick();
        Calls.tick();
        Tone.loop(Calls.ring != null ? settings().quiet ? null : Tone.ringtone() : Calls.active() && !Calls.connected() ? Tone.WAITING : Alarms.rings != null ? Tone.ALARM : null);
        if (got > 0) {
            JsonObject o = new JsonObject();
            o.addProperty("t", "got");
            o.addProperty("n", got);
            if (Line.send(o)) got = 0;
        }
        if (++ticks % 20 != 0) return;
        Store.tick();
        Pictures.tick();
        Alarms.tick();
        MusicApp.tick();
        Boards.tick();
        Tags.tick();
    }

    /** True if the player has found the secret of the coins. */
    static boolean coins() {
        return Secrets.has(Secrets.Secret.COINS);
    }

    /** True while the design of the coins is switched on. */
    static boolean coinLook() {
        return Secrets.on(Secrets.Secret.COINS);
    }

    /** True while the design of the bananas is switched on. */
    static boolean bananaLook() {
        return Secrets.on(Secrets.Secret.BANANAS);
    }

    /** True while one of the designs with an animal is switched on; {@link #sheepLook} says which one. */
    static boolean critterLook() {
        return sheepLook() || Secrets.on(Secrets.Secret.SMOKE);
    }

    static boolean sheepLook() {
        return Secrets.on(Secrets.Secret.SHEEP);
    }

    /** How full the battery is: the health or the food of the player, 0 to 1. */
    static float battery() {
        LocalPlayer me = Minecraft.getInstance().player;
        if (me == null || settings().battery == 2) return 1;
        return settings().battery == 1 ? me.getFoodData().getFoodLevel() / 20f : Math.max(0, Math.min(1, me.getHealth() / me.getMaxHealth()));
    }

    static JsonArray list(Collection<String> all) {
        JsonArray a = new JsonArray();
        all.forEach(a::add);
        return a;
    }

    // ---------- the server ----------

    /** A message from the server, in the game thread. */
    static void receive(String type, JsonObject o) {
        try {
            handle(type, o);
        } catch (RuntimeException e) {
            // a broken or newer message must not end the game
            FroschClient.LOG.warn("Frog-Phone: message {} cannot be used", type, e);
        }
        if (o.has("n") && !type.equals("hi")) got = Math.max(got, o.get("n").getAsLong());
    }

    private static void handle(String type, JsonObject o) {
        switch (type) {
            case "welcome" -> {
                People.welcome(o.getAsJsonArray("friends"));
                Chats.welcome(o.getAsJsonArray("groups"));
                Matches.welcome(o.getAsJsonArray("games"));
                settings().hideOnline = o.get("hide").getAsBoolean();
                Tags.welcome(o.getAsJsonObject("cards"));
                Chats.again();
            }
            case "on", "off" -> People.here(o.get("u").getAsString(), type.equals("on"), o.has("at") ? o.get("at").getAsLong() : 0);
            case "friend" -> friend(o);
            case "group" -> {
                boolean known = Store.get().chats.containsKey(o.getAsJsonObject("g").get("id").getAsString());
                Chats.Chat c = Chats.group(o.getAsJsonObject("g"));
                if (o.has("by") && !known) {
                    if (!People.me().equals(o.get("by").getAsString()))
                        notice(new Notice("messages", o.get("by").getAsString(), c.title(), People.name(o.get("by").getAsString()) + " added you to this group.", () -> PhoneScreen.chat(c.id)));
                    else if (PhoneScreen.front("messages")) PhoneScreen.chat(c.id);
                }
            }
            case "group.gone" -> Chats.left(o.get("id").getAsString());
            case "msg" -> Chats.msg(o);
            case "sent" -> Chats.sent(o);
            case "there" -> Chats.there(o);
            case "read" -> Chats.read(o);
            case "react" -> Chats.react(o);
            case "typing" -> Chats.typing(o);
            case "missed" -> Calls.missed(o);
            case "ring" -> Calls.ring(o);
            case "call" -> Calls.state(o);
            case "call.no" -> Calls.no(o);
            case "call.end" -> Calls.ended(o);
            case "game" -> Matches.game(o);
            case "game.gone" -> Matches.gone(o);
            case "move" -> Matches.move(o);
            case "boards" -> Boards.got(o);
            case "card" -> Tags.got(o.get("u").getAsString(), o.get("x").getAsString());
            case "emote" -> EmoteLine.got(o);
            case "duo" -> EmoteLine.pair(o);
            case "wiped" -> settings().started = false;
            case "no" -> no(o);
            default -> FroschClient.LOG.debug("Frog-Phone: unknown message {}", type);
        }
    }

    private static void friend(JsonObject o) {
        String id = o.get("u").getAsString();
        People.Bond before = People.bond(id);
        People.change(o);
        People.Bond now = People.bond(id);
        if (now == People.Bond.ASKS) notice(new Notice("friends", id, People.name(id), "wants to be your friend.", () -> PhoneScreen.app("friends")));
        else if (now == People.Bond.FRIEND && before == People.Bond.ASKED) notice(new Notice("friends", id, People.name(id), "is your friend now.", () -> PhoneScreen.person(id)));
    }

    private static void no(JsonObject o) {
        String of = o.get("of").getAsString(), why = o.get("why").getAsString();
        if (of.equals("msg") && o.has("id")) Chats.failed(o.get("id").getAsString());
        else if (of.equals("friend.add")) say("Friends", why.equals("already") ? "You are friends already." : why.equals("full") ? "Your list is full." : "That did not work.");
        else if (why.equals("slow")) say("Slow down", "That was too fast. Try again in a moment.");
        else if (why.equals("full")) say("Too many", "There is no room for more.");
        else FroschClient.LOG.debug("Frog-Phone: {} did not work: {}", of, why);
    }

    /** The connection is gone. */
    static void offline() {
        Calls.offline();
    }

    // ---------- notices ----------

    static void notice(Notice n) {
        NOTICES.addFirst(n);
        while (NOTICES.size() > KEEP) NOTICES.removeLast();
        if (settings().quiet) return;
        Tone.message().play();
        PhoneHud.banner(n);
    }

    static void messageCame(Chats.Chat c, Chats.Msg m) {
        if (PhoneScreen.looksAt(c)) {
            Chats.seen(c);
            Tone.SENT.play();
            return;
        }
        if (c.muted) return;
        String who = People.name(m.u), text = Card.plain(m);
        notice(new Notice("messages", m.u, c.group() ? c.title() : who, c.group() ? who + ": " + text : text, () -> PhoneScreen.chat(c.id)));
    }

    /** Takes away the notices of an app, or only the ones about a person. */
    static void clear(String app, String person) {
        NOTICES.removeIf(n -> n.app.equals(app) && (person == null || n.person.equals(person)));
        PhoneHud.clear(app, person);
    }

    /** A short word from the phone itself. */
    static void say(String title, String text) {
        PhoneHud.banner(new Notice(PhoneScreen.front(), "", title, text, null));
    }

    static int badge(String app) {
        return switch (app) {
            case "messages" -> Chats.unread();
            case "friends" -> People.all(People.Bond.ASKS).size();
            case "games" -> Matches.waiting();
            case "phone" -> (int) NOTICES.stream().filter(n -> n.app.equals("phone")).count();
            default -> 0;
        };
    }

    // ---------- calls ----------

    static void missed(Calls.Past p) {
        notice(new Notice("phone", p.u, People.name(p.u), p.video ? "Missed video call" : "Missed call", () -> PhoneScreen.app("phone")));
    }

    /** True while the videos of the others are on the screen somewhere. */
    static boolean showsVideo() {
        return PhoneScreen.showsCall() || PhoneHud.showsVideo();
    }
}
