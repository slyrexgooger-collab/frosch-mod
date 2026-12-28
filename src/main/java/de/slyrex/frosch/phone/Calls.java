package de.slyrex.frosch.phone;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschConfig;
import net.minecraft.client.KeyMapping;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The call the player is in, with one or up to seven friends, and the one that rings. */
public final class Calls {
    /** The first byte of a piece says what it is. */
    static final byte SOUND = 1, PICTURE = 2, POSE = 3;
    /** What the camera shows: nothing, the player, or what the player sees. */
    public static final int NO_CAMERA = 0, FRONT = 1, BACK = 2;
    private static final int PATIENCE = 45_000, KEEP = 60;

    public static final class Member {
        final String id;
        /** The number of this person in the call, -1 while it still rings there. */
        volatile int slot = -1;
        boolean mic, sees;
        int camera;
        final Voice.Ear ear = new Voice.Ear();
        final Pictures.Pic film = Pictures.empty();
        final Selfie selfie = new Selfie();
        /** When the last picture came. */
        volatile long filmed;

        /** True while pictures come. The front camera of older versions only sends how the player moves. */
        boolean films() {
            return film.ready() && (camera == BACK || camera == FRONT && System.nanoTime() - filmed < 2_000_000_000L);
        }

        private Member(String id) {
            this.id = id;
            Integer loud = FroschConfig.get().phone.loudness.get(id);
            ear.loudness = loud == null ? 1 : loud / 100f;
        }

        boolean there() {
            return slot >= 0;
        }
    }

    /** A call in the list of the last calls. */
    static final class Past {
        String u = "";
        List<String> with = new ArrayList<>();
        boolean video, mine, missed;
        long at;
        int seconds;
    }

    record Ring(String id, String from, boolean video, List<String> inside, long since) {
    }

    private static final Map<String, Member> MEMBERS = new ConcurrentHashMap<>();
    private static String id;
    private static boolean active, connected;
    /** Whether the player speaks and what their camera shows. */
    private static volatile boolean mic;
    private static int camera;
    static boolean video;
    private static long began, joined, posed;
    private static Past log;
    private static String told = "";
    static Ring ring;

    /** The key for talking, for players who do not want an open microphone. */
    public static KeyMapping talkKey;
    static volatile boolean keyHeld;
    /** The same key while the phone is open; the game does not look at its own keys then. */
    static boolean heldInPhone;

    private Calls() {
    }

    // ---------- what is going on ----------

    public static boolean active() {
        return active;
    }

    /** True when somebody has answered. */
    static boolean connected() {
        return connected;
    }

    static Collection<Member> members() {
        return MEMBERS.values();
    }

    /** The others in a fixed order, those who are there first. */
    static List<Member> others() {
        List<Member> out = new ArrayList<>(MEMBERS.values());
        out.sort((a, b) -> a.there() != b.there() ? a.there() ? -1 : 1 : a.there() ? a.slot - b.slot : a.id.compareTo(b.id));
        return out;
    }

    static boolean mic() {
        return mic;
    }

    static boolean talks() {
        return connected && mic;
    }

    static int camera() {
        return camera;
    }

    static int seconds() {
        return connected ? (int) ((System.currentTimeMillis() - joined) / 1000) : 0;
    }

    static String title() {
        List<Member> all = others();
        if (all.isEmpty()) return "Call";
        String first = People.name(all.getFirst().id);
        return all.size() == 1 ? first : first + " and " + (all.size() - 1) + " more";
    }

    // ---------- what the player does ----------

    static void start(List<String> to, boolean video) {
        if (to.isEmpty()) return;
        if (!Line.on()) {
            Phone.say("No connection", Line.problem().isEmpty() ? "Turn off airplane mode to call somebody." : Line.problem());
            return;
        }
        if (active) leave();
        begin(video, true);
        for (String u : to) if (MEMBERS.size() < 7) MEMBERS.put(u, new Member(u));
        log.u = to.getFirst();
        log.with = new ArrayList<>(MEMBERS.keySet());
        JsonObject o = message("call.new");
        o.add("to", Phone.list(log.with));
        o.addProperty("v", video);
        Line.send(o);
    }

    private static void begin(boolean video, boolean mine) {
        active = true;
        connected = false;
        id = null;
        mic = true;
        camera = video ? FRONT : NO_CAMERA;
        Calls.video = video;
        began = System.currentTimeMillis();
        told = "";
        MEMBERS.clear();
        log = new Past();
        log.mine = mine;
        log.video = video;
        log.at = began;
    }

    static void accept(boolean video) {
        Ring r = ring;
        if (r == null) return;
        ring = null;
        if (active) leave();
        begin(video, false);
        log.u = r.from;
        for (String u : r.inside) MEMBERS.put(u, new Member(u));
        log.with = new ArrayList<>(MEMBERS.keySet());
        id = r.id;
        JsonObject o = message("call.yes");
        o.addProperty("id", r.id);
        Line.send(o);
    }

    static void decline() {
        Ring r = ring;
        if (r == null) return;
        ring = null;
        past(r, false);
        JsonObject o = message("call.no");
        o.addProperty("id", r.id);
        Line.send(o);
    }

    static void invite(List<String> more) {
        if (!active || more.isEmpty()) return;
        for (String u : more) if (MEMBERS.size() < 7) MEMBERS.computeIfAbsent(u, Member::new);
        JsonObject o = message("call.add");
        o.add("to", Phone.list(more));
        o.addProperty("v", video);
        Line.send(o);
    }

    static void leave() {
        if (!active) return;
        Line.send(message("call.leave"));
        end(null);
    }

    static void mute(boolean on) {
        mic = !on;
        tell();
    }

    static void camera(int what) {
        camera = what;
        if (what != NO_CAMERA) video = true;
        tell();
    }

    /** Tells the others whether the microphone and the camera are on, and the server whether their pictures are needed here. */
    private static void tell() {
        if (!active || id == null) return;
        boolean sees = Phone.showsVideo();
        String now = mic + " " + camera + " " + sees;
        if (now.equals(told)) return;
        told = now;
        JsonObject o = message("call.me");
        o.addProperty("mic", mic);
        o.addProperty("cam", camera);
        o.addProperty("see", sees);
        Line.send(o);
    }

    private static JsonObject message(String type) {
        JsonObject o = new JsonObject();
        o.addProperty("t", type);
        return o;
    }

    private static void end(String why) {
        if (!active) return;
        active = false;
        Voice.stop();
        Cam.stop();
        for (Member m : MEMBERS.values()) m.film.close();
        MEMBERS.clear();
        id = null;
        log.seconds = connected ? Math.max(1, (int) ((System.currentTimeMillis() - joined) / 1000)) : 0;
        if (connected) Tone.HANG_UP.play();
        connected = false;
        remember(log);
        if (why != null) Phone.say(why, "");
    }

    private static void remember(Past p) {
        List<Past> all = Store.get().calls;
        all.addFirst(p);
        while (all.size() > KEEP) all.removeLast();
        Store.save();
    }

    private static void past(Ring r, boolean missed) {
        Past p = new Past();
        p.u = r.from;
        p.with = new ArrayList<>(r.inside);
        p.video = r.video;
        p.missed = missed;
        p.at = r.since;
        remember(p);
        if (missed) Phone.missed(p);
    }

    // ---------- what the server says ----------

    static void ring(JsonObject o) {
        List<String> inside = new ArrayList<>();
        for (JsonElement e : o.getAsJsonArray("m")) inside.add(e.getAsString());
        ring = new Ring(o.get("id").getAsString(), o.get("u").getAsString(), o.get("v").getAsBoolean(), inside, System.currentTimeMillis());
        PhoneScreen.rings();
    }

    /** Who is in the call now. */
    static void state(JsonObject o) {
        if (!active) return;
        id = o.get("id").getAsString();
        List<String> all = new ArrayList<>();
        boolean somebody = false;
        for (JsonElement e : o.getAsJsonArray("m")) {
            JsonObject p = e.getAsJsonObject();
            String u = p.get("u").getAsString();
            if (u.equals(People.me())) continue;
            all.add(u);
            Member m = MEMBERS.computeIfAbsent(u, Member::new);
            int slot = p.get("s").getAsInt();
            if (slot >= 0) {
                if (!m.there() && connected) Tone.JOINED.play();
                somebody = true;
                m.mic = p.get("mic").getAsBoolean();
                m.camera = p.get("cam").getAsInt();
                m.sees = p.get("see").getAsBoolean();
                if (!log.with.contains(u)) log.with.add(u);
            }
            m.slot = slot;
        }
        for (Member m : MEMBERS.values()) if (!all.contains(m.id)) remove(m);
        if (somebody && !connected) {
            connected = true;
            joined = System.currentTimeMillis();
            Tone.CONNECTED.play();
            Voice.start();
        }
        tell();
    }

    private static void remove(Member m) {
        MEMBERS.remove(m.id);
        m.film.close();
        if (m.there() && !MEMBERS.isEmpty()) Tone.LEFT.play();
    }

    static void no(JsonObject o) {
        String u = o.get("u").getAsString();
        Member m = MEMBERS.get(u);
        if (!active || m == null || m.there()) return;
        String name = People.name(u);
        Phone.say(name, switch (o.get("why").getAsString()) {
            case "busy" -> "is in another call.";
            case "offline" -> "is not online. They will see that you called.";
            default -> "declined.";
        });
        remove(m);
        if (MEMBERS.isEmpty()) leave();
    }

    static void ended(JsonObject o) {
        String which = o.get("id").getAsString();
        if (ring != null && ring.id.equals(which)) {
            Ring r = ring;
            ring = null;
            past(r, true);
        } else if (active && (id == null || which.equals(id))) end(connected ? "Call ended" : null);
    }

    /** Somebody called while the phone was off. */
    static void missed(JsonObject o) {
        past(new Ring("", o.get("u").getAsString(), o.get("v").getAsBoolean(), List.of(o.get("u").getAsString()), o.get("at").getAsLong()), true);
    }

    static void offline() {
        ring = null;
        end("Connection lost");
    }

    /** Voice, video and movements of somebody. Comes from the thread of the connection. */
    static void media(byte[] b) {
        if (b.length < 3) return;
        for (Member m : MEMBERS.values()) {
            if (m.slot != b[0]) continue;
            switch (b[1]) {
                case SOUND -> m.ear.hear(b, 2);
                case PICTURE -> {
                    m.filmed = System.nanoTime();
                    Cam.show(m.film, b);
                }
                case POSE -> m.selfie.read(b, 1);
                default -> {
                    // something from a newer version
                }
            }
            return;
        }
    }

    // ---------- every tick ----------

    static void tick() {
        long now = System.currentTimeMillis();
        keyHeld = talkKey != null && talkKey.isDown() || heldInPhone;
        if (ring != null && now - ring.since > PATIENCE + 5000) {
            Ring r = ring;
            ring = null;
            past(r, true);
        }
        if (!active) return;
        if (!connected && now - began > PATIENCE) {
            Phone.say("No answer", "");
            leave();
            return;
        }
        tell();
        // how the player moves, for friends with an older version, and for everybody when there are no pictures
        if (connected && camera == FRONT && now - posed >= (Cam.films() ? 240 : 120) && watched()) {
            posed = now;
            byte[] pose = Selfie.write();
            if (pose != null) Line.media(pose);
        }
    }

    /** True if somebody looks at the video of the player. */
    static boolean watched() {
        for (Member m : MEMBERS.values()) if (m.there() && m.sees) return true;
        return false;
    }
}
