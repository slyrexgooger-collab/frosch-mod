package de.slyrex.frosch.phone;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschConfig;
import net.minecraft.util.Util;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/** Messages. They lie on this computer only; the server throws a message away as soon as it was delivered. */
public final class Chats {
    /** How far a message got. */
    static final int FAILED = -1, WAITS = 0, SENT = 1, THERE = 2, READ = 3;
    /** Older messages are thrown away. */
    private static final int KEEP = 400;
    /** The faces somebody can put on a message. The place in this list is what is sent. */
    static final String[] REACTIONS = {"❤", "☺", "★", "☠", "⚔", "☹"};

    static final class Msg {
        /** Its id, who wrote it, the text, and the id of the message it answers. */
        String id, u, x = "", re;
        /** True when a picture belongs to it. The file has the name of the message. */
        boolean p;
        long at;
        int s;
        /** Account id -> number of the reaction. */
        Map<String, Integer> e;

        boolean mine() {
            return People.me().equals(u);
        }

        Path picture() {
            return Store.folder().resolve("pictures").resolve(id + ".jpg");
        }
    }

    public static final class Chat {
        /** The account id of a friend, or the id of a group. */
        String id;
        /** Only groups have these two. */
        String name;
        List<String> members;
        List<Msg> list = new ArrayList<>();
        int unread;
        boolean muted;
        /** What was typed but not sent. */
        String draft = "";
        /** Who is typing right now, and since when. */
        transient Map<String, Long> typing = new HashMap<>();
        /** The last message the others know was read, and the last one of mine they have read. */
        transient String told;

        /** Fills what is missing in a file that was changed by hand. */
        void repair() {
            list = list == null ? new ArrayList<>() : new ArrayList<>(list);
            list.removeIf(m -> m == null || m.id == null || m.u == null);
            for (Msg m : list) if (m.x == null) m.x = "";
            if (draft == null) draft = "";
            if (members != null) members.removeIf(Objects::isNull);
            typing = new HashMap<>();
        }

        boolean group() {
            return members != null;
        }

        String title() {
            return group() ? name == null || name.isBlank() ? "Group" : name : People.name(id);
        }

        Msg last() {
            return list.isEmpty() ? null : list.getLast();
        }

        Msg find(String id) {
            for (int i = list.size() - 1; i >= 0; i--) if (list.get(i).id.equals(id)) return list.get(i);
            return null;
        }

        /** True if messages can be sent: to friends and to groups you are still in. */
        boolean open() {
            return group() ? members.contains(People.me()) : People.bond(id) == People.Bond.FRIEND;
        }

        /** Who is typing right now, or null. */
        String typist() {
            long now = System.currentTimeMillis();
            typing.values().removeIf(t -> now - t > 6000);
            return typing.isEmpty() ? null : typing.keySet().iterator().next();
        }
    }

    private Chats() {
    }

    // ---------- lists ----------

    /** Chats with messages and all groups, the newest first. */
    static List<Chat> all() {
        List<Chat> out = new ArrayList<>(Store.get().chats.values());
        out.removeIf(c -> c.list.isEmpty() && !c.group());
        out.sort((a, b) -> Long.compare(at(b), at(a)));
        return out;
    }

    private static long at(Chat c) {
        Msg m = c.last();
        return m == null ? 0 : m.at;
    }

    /** The name of a friend or of a group. */
    static String name(String id) {
        Chat c = Store.get().chats.get(id);
        return c != null && c.group() ? c.title() : People.name(id);
    }

    /** A few words about a friend or a group for a list. */
    static String about(String id) {
        Chat c = Store.get().chats.get(id);
        return c != null && c.group() ? c.members.size() + " people" : People.status(id);
    }

    /** The ids of all friends, those who are online first. */
    static List<String> friends() {
        List<String> out = new ArrayList<>();
        for (People.Friend f : People.all(People.Bond.FRIEND)) out.add(f.id);
        return out;
    }

    /** Everybody something can be sent to: open chats first, then all other friends. */
    static List<String> targets() {
        List<String> out = new ArrayList<>();
        for (Chat c : all()) if (c.open()) out.add(c.id);
        for (String id : friends()) if (!out.contains(id)) out.add(id);
        return out;
    }

    static Chat with(String id) {
        return Store.get().chats.computeIfAbsent(id, k -> {
            Chat c = new Chat();
            c.id = k;
            return c;
        });
    }

    static int unread() {
        int n = 0;
        for (Chat c : Store.get().chats.values()) if (!c.muted) n += c.unread;
        return n;
    }

    static void delete(Chat c) {
        List<Path> pictures = new ArrayList<>();
        for (Msg m : c.list) if (m.p) pictures.add(m.picture());
        if (!pictures.isEmpty()) Util.ioPool().execute(() -> pictures.forEach(f -> f.toFile().delete()));
        if (c.group()) {
            c.list.clear();
            c.unread = 0;
        } else Store.get().chats.remove(c.id);
        Store.save();
    }

    static String newId() {
        StringBuilder b = new StringBuilder(12);
        for (int i = 0; i < 12; i++) b.append("abcdefghijklmnopqrstuvwxyz0123456789".charAt(ThreadLocalRandom.current().nextInt(36)));
        return b.toString();
    }

    // ---------- send ----------

    static Msg write(Chat c, String text, Msg answers) {
        return add(c, text, answers, null);
    }

    /** Sends a picture that is already small enough. */
    static Msg write(Chat c, String text, byte[] jpeg) {
        return add(c, text, null, jpeg);
    }

    private static Msg add(Chat c, String text, Msg answers, byte[] jpeg) {
        Msg m = new Msg();
        m.id = newId();
        m.u = People.me();
        m.x = text.strip();
        m.at = System.currentTimeMillis();
        if (answers != null) m.re = answers.id;
        if (jpeg != null) {
            m.p = true;
            Path file = m.picture();
            Pictures.put(file, jpeg);
            Util.ioPool().execute(() -> Store.put(file, jpeg));
        }
        c.list.add(m);
        while (c.list.size() > KEEP) c.list.removeFirst();
        c.draft = "";
        Store.save();
        post(c, m, jpeg);
        return m;
    }

    private static void post(Chat c, Msg m, byte[] jpeg) {
        JsonObject o = to("msg", c);
        o.addProperty("id", m.id);
        o.addProperty("x", m.x);
        if (m.re != null) o.addProperty("re", m.re);
        if (jpeg != null) o.addProperty("p", Base64.getEncoder().encodeToString(jpeg));
        Line.send(o);
    }

    private static JsonObject to(String type, Chat c) {
        JsonObject o = new JsonObject();
        o.addProperty("t", type);
        o.addProperty("to", c.id);
        return o;
    }

    /** Sends what could not be sent before. */
    static void again() {
        long old = System.currentTimeMillis() - 7 * 86_400_000L;
        for (Chat c : Store.get().chats.values()) for (Msg m : c.list) if (m.s == WAITS && m.mine() && m.at > old) again(c, m);
    }

    static void again(Chat c, Msg m) {
        m.s = WAITS;
        if (!m.p) post(c, m, null);
        else Pictures.bytes(m.picture(), b -> post(c, m, b));
    }

    static void react(Chat c, Msg m, int face) {
        String me = People.me();
        if (m.e == null) m.e = new LinkedHashMap<>();
        boolean off = Integer.valueOf(face).equals(m.e.get(me));
        if (off) m.e.remove(me);
        else m.e.put(me, face);
        Store.save();
        JsonObject o = to("react", c);
        o.addProperty("id", m.id);
        o.addProperty("e", off ? -1 : face);
        Line.send(o);
    }

    static void typing(Chat c) {
        Line.send(to("typing", c));
    }

    /** The player looks at the chat. */
    static void seen(Chat c) {
        if (c.unread > 0) {
            c.unread = 0;
            Store.save();
        }
        Msg last = null;
        for (int i = c.list.size() - 1; i >= 0 && last == null; i--) if (!c.list.get(i).mine()) last = c.list.get(i);
        if (last == null || last.id.equals(c.told) || !FroschConfig.get().phone.receipts || !Line.on()) return;
        c.told = last.id;
        JsonObject o = to("read", c);
        o.addProperty("id", last.id);
        Line.send(o);
    }

    // ---------- receive ----------

    static void msg(JsonObject o) {
        String chat = o.get("c").getAsString(), from = o.get("u").getAsString(), id = o.get("id").getAsString();
        Chat c = with(chat);
        c.typing.remove(from);
        // it came a second time, because the first "got it" was lost
        if (c.find(id) != null) return;
        Msg m = new Msg();
        m.id = id;
        m.u = from;
        m.x = o.get("x").getAsString();
        m.at = o.get("at").getAsLong();
        if (o.has("re")) m.re = o.get("re").getAsString();
        if (o.has("p")) {
            try {
                byte[] jpeg = Base64.getDecoder().decode(o.get("p").getAsString());
                m.p = true;
                Path file = m.picture();
                Util.ioPool().execute(() -> Store.put(file, jpeg));
                Pictures.put(file, jpeg);
            } catch (IllegalArgumentException e) {
                m.x = "Picture could not be read";
            }
        }
        c.list.add(m);
        while (c.list.size() > KEEP) c.list.removeFirst();
        c.unread++;
        Store.save();
        Phone.messageCame(c, m);
    }

    static void sent(JsonObject o) {
        Msg m = message(o);
        if (m == null) return;
        m.s = Math.max(m.s, SENT);
        m.at = o.get("at").getAsLong();
        Store.save();
    }

    static void there(JsonObject o) {
        Msg m = message(o);
        if (m == null) return;
        m.s = Math.max(m.s, THERE);
        Store.save();
    }

    static void failed(String id) {
        for (Chat c : Store.get().chats.values()) {
            Msg m = c.find(id);
            if (m == null || m.s != WAITS) continue;
            m.s = FAILED;
            Store.save();
        }
    }

    /** Somebody read everything up to a message of mine. */
    static void read(JsonObject o) {
        Chat c = Store.get().chats.get(o.get("c").getAsString());
        if (c == null) return;
        String upTo = o.get("id").getAsString();
        for (Msg m : c.list) {
            if (m.mine() && m.s >= SENT) m.s = READ;
            if (m.id.equals(upTo)) break;
        }
        Store.save();
    }

    static void react(JsonObject o) {
        Msg m = message(o);
        if (m == null) return;
        int face = o.get("e").getAsInt();
        if (m.e == null) m.e = new LinkedHashMap<>();
        if (face < 0 || face >= REACTIONS.length) m.e.remove(o.get("u").getAsString());
        else m.e.put(o.get("u").getAsString(), face);
        Store.save();
    }

    private static Msg message(JsonObject o) {
        Chat c = Store.get().chats.get(o.get("c").getAsString());
        return c == null ? null : c.find(o.get("id").getAsString());
    }

    static void typing(JsonObject o) {
        with(o.get("c").getAsString()).typing.put(o.get("u").getAsString(), System.currentTimeMillis());
    }

    // ---------- groups ----------

    static void welcome(JsonArray groups) {
        List<String> there = new ArrayList<>();
        for (JsonElement e : groups) there.add(group(e.getAsJsonObject()).id);
        // left on another computer
        for (Chat c : Store.get().chats.values()) if (c.group() && !there.contains(c.id)) c.members.remove(People.me());
    }

    static Chat group(JsonObject g) {
        Chat c = with(g.get("id").getAsString());
        c.name = g.get("name").getAsString();
        c.members = new ArrayList<>();
        for (JsonElement e : g.getAsJsonArray("m")) c.members.add(e.getAsString());
        Store.save();
        return c;
    }

    static void left(String id) {
        Chat c = Store.get().chats.remove(id);
        if (c != null) Store.save();
    }

    static void newGroup(String name, List<String> members) {
        JsonObject o = new JsonObject();
        o.addProperty("t", "group.new");
        o.addProperty("name", name);
        o.add("m", Phone.list(members));
        Line.send(o);
    }

    static void rename(Chat c, String name) {
        group("group.name", c, "name", name);
    }

    static void invite(Chat c, String who) {
        group("group.add", c, "u", who);
    }

    static void leave(Chat c) {
        if (c.open()) group("group.leave", c, "u", People.me());
        else left(c.id);
    }

    private static void group(String type, Chat c, String key, String value) {
        JsonObject o = new JsonObject();
        o.addProperty("t", type);
        o.addProperty("id", c.id);
        o.addProperty(key, value);
        Line.send(o);
    }
}
