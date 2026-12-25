package de.slyrex.frosch.feature;

import com.google.gson.Gson;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Heads;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.sounds.SoundEvents;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Private messages as conversations. What others write is read from the chat (see PmReader). What the player
 * sends with /msg and the like is known from the command itself, so it shows up on every server; the line the
 * server answers with is only used to correct the name. Stored in config/froschmod/messages.json on this PC.
 */
public final class PrivateChats {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("froschmod").resolve("messages.json");
    private static final Gson GSON = new Gson();
    private static final int MOST_CHATS = 60, MOST_LINES = 300;
    private static final Set<String> SEND = Set.of("msg", "tell", "whisper", "pm", "pn", "dm", "message", "nachricht", "privatemessage", "directmessage",
            "emsg", "etell", "ewhisper", "epm");
    /** Short commands that mean something else on some servers: they only count with a player from the tab list. */
    private static final Set<String> MAYBE_SEND = Set.of("w", "m", "t", "mp", "pv", "schreib", "schreibe", "flüster");
    private static final Set<String> REPLY = Set.of("r", "reply", "er", "ereply", "respond", "antwort", "antworten", "re");
    private static final Pattern REFUSED = Pattern.compile("(?i)(?:player|spieler|person|nobody|user|recipient|empfänger|niemand|target).{0,60}?(?:not found|nicht gefunden|n.t online|not online"
            + "|offline|nicht online|existiert nicht|does not exist|doesn.t exist|ignor|disabled|deaktiviert|block|reply|antwort)|no player was found|kein(?:en)? spieler|unknown player|unbekannter spieler"
            + "|can(?:no|.)t (?:send|message)|could ?n.t (?:find|send)|you (?:are|have been) muted|stummgeschaltet|unknown or incomplete command|unknown command|unbekannter befehl");

    public static final class Msg {
        public boolean out;
        public String text = "";
        public long time;
        /** What the server said when it did not send the message. */
        public String refused;

        Msg() {
        }

        Msg(boolean out, String text) {
            this.out = out;
            this.text = text.trim();
            time = System.currentTimeMillis();
        }
    }

    public static final class Conversation {
        public String name = "";
        public List<Msg> messages = new ArrayList<>();
        public int unread;

        Conversation() {
        }

        Conversation(String name) {
            this.name = name;
        }
    }

    /** A private message in a line of the chat. */
    record Found(String name, String text, boolean out, boolean sure) {
    }

    /** A message that was just sent and that the server has not answered yet. */
    private static final class Waiting {
        String name;
        final Msg msg;
        /** Sent with /reply: the name is only what the player most likely meant. */
        final boolean guess;
        boolean shown;

        Waiting(String name, Msg msg, boolean guess) {
            this.name = name;
            this.msg = msg;
            this.guess = guess;
        }

        long age() {
            return System.currentTimeMillis() - msg.time;
        }
    }

    /** The newest last. The key is the name in small letters. */
    private static final Map<String, Conversation> ALL = new LinkedHashMap<>();
    private static final List<Waiting> WAITING = new ArrayList<>();
    /** Shown name on this server -> real name, learned from the answers of the server. */
    private static final Map<String, String> NICKS = new HashMap<>();
    /** Names other than the real one that the server shows for the player. */
    private static final Set<String> OWN = new HashSet<>();
    private static String partner = "", world = "";
    private static boolean changed;

    private PrivateChats() {
    }

    // ---------- the conversations ----------

    /** Newest first. */
    public static List<Conversation> all() {
        List<Conversation> out = new ArrayList<>(ALL.values());
        java.util.Collections.reverse(out);
        return out;
    }

    public static Conversation get(String name) {
        return ALL.get(key(name));
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    /** Opens a conversation with somebody who has not written yet. */
    public static Conversation start(String name) {
        return ALL.computeIfAbsent(key(name), k -> new Conversation(name));
    }

    public static void delete(Conversation c) {
        ALL.remove(key(c.name));
        changed = true;
    }

    public static int unread() {
        int n = 0;
        for (Conversation c : ALL.values()) n += c.unread;
        return n;
    }

    public static void read(Conversation c) {
        if (c.unread == 0) return;
        c.unread = 0;
        changed = true;
    }

    private static void add(String name, Msg m) {
        Conversation c = ALL.remove(key(name));
        if (c == null) c = new Conversation(name);
        c.messages.add(m);
        while (c.messages.size() > MOST_LINES) c.messages.remove(0);
        if (!m.out) c.unread++;
        ALL.put(key(name), c);
        while (ALL.size() > MOST_CHATS) ALL.remove(ALL.keySet().iterator().next());
        changed = true;
    }

    // ---------- sending ----------

    /** Sends a message. Only called when the player presses Enter or the send button. */
    public static void send(String name, String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || text.isBlank()) return;
        String cmd = FroschConfig.get().msgCommand.replace("{name}", name).replace("{text}", text.trim());
        mc.player.connection.sendCommand(cmd.startsWith("/") ? cmd.substring(1) : cmd);
    }

    /** What stands in the chat line before the text, e.g. "/msg Bob ". */
    public static String prefix(String name) {
        String cmd = FroschConfig.get().msgCommand.replace("{name}", name);
        int text = cmd.indexOf("{text}");
        return (cmd.startsWith("/") ? "" : "/") + (text < 0 ? cmd + " " : cmd.substring(0, text));
    }

    private static String word(String command) {
        String w = command.trim().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        if (w.startsWith("/")) w = w.substring(1);
        return w.substring(w.indexOf(':') + 1);
    }

    /** The player sends a command. A private message goes into its conversation right away. */
    public static void command(String command) {
        String[] p = command.trim().split("\\s+", 3);
        String cmd = word(command);
        if (REPLY.contains(cmd)) {
            String text = command.trim().substring(p[0].length()).trim();
            if (!text.isEmpty() && !partner.isEmpty()) sent(partner, text, true);
            return;
        }
        boolean clear = SEND.contains(cmd) || cmd.equals(word(FroschConfig.get().msgCommand));
        if (!clear && !MAYBE_SEND.contains(cmd) || p.length < 3) return;
        String name = online(p[1]);
        if (name == null) {
            if (!clear || !p[1].matches("[.*~+]?[\\p{L}\\p{N}_]{2,20}")) return;
            name = NICKS.getOrDefault(key(p[1]), p[1]);
        }
        sent(name, p[2], false);
    }

    private static void sent(String name, String text, boolean guess) {
        Msg m = new Msg(true, text);
        add(name, m);
        WAITING.add(new Waiting(name, m, guess));
        partner = name;
    }

    /** The name in the tab list: the same one, or the only one that starts like this. */
    private static String online(String typed) {
        String only = null;
        for (String n : Heads.names()) {
            if (n.equalsIgnoreCase(typed)) return n;
            if (typed.length() >= 3 && key(n).startsWith(key(typed))) only = only == null ? n : "";
        }
        return only == null || only.isEmpty() ? null : only;
    }

    // ---------- receiving ----------

    private static boolean own(String name) {
        return name.equalsIgnoreCase(Minecraft.getInstance().getUser().getName()) || OWN.contains(key(name));
    }

    /** Looks for a private message in a line of the chat. Changes nothing yet. */
    static Found find(Component line, String plain) {
        Found f = translated(line, 0);
        if (f != null) return f.text == null ? null : f;
        FroschConfig c = FroschConfig.get();
        f = pattern(plain, c.pmPatternsIn, false);
        if (f == null) f = pattern(plain, c.pmPatternsOut, true);
        if (f == null) {
            PmReader.Pm pm = PmReader.read(plain, PrivateChats::own, Heads::online);
            if (pm != null) f = new Found(NICKS.getOrDefault(key(pm.name()), pm.name()), pm.text(), pm.out(), pm.sure());
        }
        Waiting w = answer(plain, f);
        if (w != null) return new Found(f == null || !f.sure && !w.guess ? w.name : f.name, w.msg.text, true, true);
        // "To Bob: hi" can only be a message when there is already a chat with Bob
        Conversation chat = f == null ? null : get(f.name);
        return f != null && (f.sure || chat != null && !chat.messages.isEmpty()) ? f : null;
    }

    /** Minecraft's own /msg, in every language. A line of the public chat has a found without a text. */
    private static Found translated(Component c, int depth) {
        if (c.getContents() instanceof TranslatableContents t) {
            String key = t.getKey();
            boolean out = key.equals("commands.message.display.outgoing");
            if ((out || key.equals("commands.message.display.incoming")) && t.getArgs().length > 1) return new Found(string(t.getArgs()[0]), string(t.getArgs()[1]), out, true);
            if (key.startsWith("chat.type.")) return new Found("", null, false, false);
        }
        if (depth < 2) for (Component s : c.getSiblings()) {
            Found f = translated(s, depth + 1);
            if (f != null && f.text != null) return f;
        }
        return null;
    }

    private static String string(Object o) {
        String s = ChatFormatting.stripFormatting(o instanceof Component c ? c.getString() : String.valueOf(o));
        return s == null ? "" : s;
    }

    /** Patterns the player taught the mod. */
    private static Found pattern(String plain, List<String> patterns, boolean out) {
        for (String p : patterns) {
            Matcher m = ChatFeatures.match(p, plain);
            if (m == null) continue;
            try {
                String name = m.group("name"), text = m.group("msg");
                if (name != null && text != null) return new Found(NICKS.getOrDefault(key(name), name), text, out, true);
            } catch (IllegalArgumentException e) {
                // a pattern without the groups name and msg
            }
        }
        return null;
    }

    private static String even(String s) {
        return s.trim().replaceAll("\\s+", " ");
    }

    /** The message this line answers: the server repeats what was sent. */
    private static Waiting answer(String plain, Found f) {
        String line = even(plain);
        for (Waiting w : WAITING) {
            String text = even(w.msg.text);
            if (f != null && even(f.text).equals(text) && (f.out || f.name.equalsIgnoreCase(w.name))) return w;
            if (f == null && line.endsWith(text) && line.length() > text.length() && (w.guess || key(line).contains(key(w.name)))
                    && !line.startsWith("<") && !own(line.split("[^\\p{L}\\p{N}_]+", 2)[0])) return w;
        }
        return null;
    }

    /** Takes a message that was found into its conversation. */
    static void take(Found f, String plain) {
        partner = f.name;
        if (!f.out) {
            boolean stranger = get(f.name) == null || get(f.name).messages.isEmpty();
            add(f.name, new Msg(false, f.text));
            Moments.happened(Moments.Moment.MESSAGE, f.name);
            if (FroschConfig.get().pmSound) ChatFeatures.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6f);
            if (stranger && !ChatFeatures.isTrusted(f.name)) Reputation.checkStranger(f.name);
            return;
        }
        for (Waiting w : WAITING) {
            if (!even(w.msg.text).equals(even(f.text))) continue;
            WAITING.remove(w);
            if (!w.name.equalsIgnoreCase(f.name)) rename(w, f.name);
            partner = w.name;
            return;
        }
        // sent in a way the mod did not see
        Conversation c = get(f.name);
        Msg last = c == null || c.messages.isEmpty() ? null : c.messages.get(c.messages.size() - 1);
        if (last != null && last.out && even(last.text).equals(even(f.text)) && System.currentTimeMillis() - last.time < 3000) return;
        add(f.name, new Msg(true, f.text));
    }

    /** The player just taught the mod how this line is meant. */
    public static void learned(String line) {
        ChatFeatures.RECENT.remove(line);
        Found f = find(Component.literal(line), line);
        if (f != null) take(f, line);
    }

    /** The server answered with another name than the one that was typed: half a name, a nickname or another partner of /reply. */
    private static void rename(Waiting w, String shown) {
        boolean half = key(shown).startsWith(key(w.name));
        if (!w.guess && !half) {
            NICKS.put(key(shown), w.name);
            return;
        }
        Conversation old = get(w.name);
        if (old != null) {
            old.messages.remove(w.msg);
            if (old.messages.isEmpty()) ALL.remove(key(w.name));
        }
        w.name = NICKS.getOrDefault(key(shown), shown);
        add(w.name, w.msg);
    }

    /** The server says that a message could not be sent. */
    static void refused(String plain) {
        for (int i = WAITING.size() - 1; i >= 0; i--) {
            Waiting w = WAITING.get(i);
            if (w.age() > 4000 || !REFUSED.matcher(plain).find()) continue;
            w.msg.refused = plain;
            WAITING.remove(i);
            return;
        }
    }

    // ---------- every tick, loading and saving ----------

    private static int ticks;

    public static void tick() {
        String now = Session.world();
        if (!now.equals(world)) {
            world = now;
            NICKS.clear();
            OWN.clear();
            WAITING.clear();
        }
        for (Waiting w : WAITING) {
            // no answer from the server: the second window still shows what was sent
            if (w.shown || w.age() < 1200) continue;
            w.shown = true;
            ChatFeatures.second(Component.literal("To " + w.name + ": ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(w.msg.text).withStyle(ChatFormatting.WHITE)), w.name, true);
        }
        WAITING.removeIf(w -> w.age() > 9000);
        if (++ticks % 200 == 0) save(false);
    }

    public static void load() {
        if (!FroschConfig.get().pmKeep || !Files.exists(FILE)) return;
        try {
            Conversation[] saved = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Conversation[].class);
            if (saved == null) return;
            for (Conversation c : saved) {
                if (c == null || c.name == null || c.messages == null) continue;
                c.messages.removeIf(m -> m == null || m.text == null);
                if (!c.messages.isEmpty()) ALL.put(key(c.name), c);
            }
        } catch (Exception e) {
            FroschClient.LOG.warn("Could not read the saved messages: {}", e.toString());
        }
    }

    /** Writes the conversations if something changed; in the background while the game runs. */
    public static void save(boolean closing) {
        if (!changed) return;
        changed = false;
        String json = FroschConfig.get().pmKeep ? GSON.toJson(ALL.values()) : null;
        if (closing) write(json);
        else CompletableFuture.runAsync(() -> write(json));
    }

    /** After the switch "Keep after a restart" was changed. */
    public static void keep(boolean on) {
        FroschConfig.get().pmKeep = on;
        changed = true;
        save(false);
    }

    private static synchronized void write(String json) {
        try {
            if (json == null) {
                Files.deleteIfExists(FILE);
                return;
            }
            Files.createDirectories(FILE.getParent());
            Path fresh = FILE.resolveSibling("messages.json.tmp");
            Files.writeString(fresh, json, StandardCharsets.UTF_8);
            Files.move(fresh, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            FroschClient.LOG.warn("Could not save the messages: {}", e.toString());
        }
    }
}
