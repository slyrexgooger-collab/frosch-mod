package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschClient;
import de.ringsmp.frosch.FroschConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Werbefilter, Zeitstempel, Erwähnungen, Privatnachrichten, zweites Chatfenster und TPA-Wächter. */
public final class ChatFeatures {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final Map<String, Pattern> PATTERN_CACHE = new HashMap<>();
    private static boolean reentry;

    public record Msg(boolean out, String text, long time) {
    }

    public static final class Conversation {
        public final String name;
        public final List<Msg> messages = new ArrayList<>();
        public int unread;
        public long last;

        Conversation(String name) {
            this.name = name;
        }
    }

    public record SecondLine(Component text, long time) {
    }

    /** Gespräche, neuestes zuletzt. Schlüssel = Name in Kleinbuchstaben. */
    public static final Map<String, Conversation> CONVERSATIONS = new LinkedHashMap<>();
    public static final List<SecondLine> SECOND_CHAT = new ArrayList<>();

    private ChatFeatures() {
    }

    /** Wird für jede Chatzeile aufgerufen. true = Zeile nicht im Hauptchat zeigen. */
    /** Lets the mod add a line the same way Minecraft does (implemented by ChatComponentMixin). */
    public interface Access {
        void frosch$add(Component message, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag);
    }

    public static boolean onMessage(ChatComponent chat, Component message, MessageSignature sig, GuiMessageSource source, GuiMessageTag tag) {
        if (reentry) return false;
        FroschConfig c = FroschConfig.get();
        String plain = ChatFormatting.stripFormatting(message.getString());
        if (plain == null || plain.isEmpty() || plain.startsWith("[Frosch]")) return false;

        if (c.adBlock && containsAny(plain, c.adWords)) return true;

        if (c.tpaGuard) checkTpa(plain);

        boolean pm = detectPm(plain);
        boolean toSecond = c.secondChat && ((pm && c.secondChatPms) || containsAny(plain, c.secondChatWords));
        if (toSecond) {
            Component line = c.streamerMode && pm ? Component.literal("[PM hidden - streamer mode]").withStyle(ChatFormatting.GRAY) : message;
            addSecond(line);
            if (pm && c.secondChatHidePmsInMain) return true;
        }

        boolean mention = c.mentions && !pm && isMention(plain);
        if (mention && c.mentionSound) playPing();

        if (c.chatTimestamps || mention) {
            MutableComponent out = Component.empty();
            if (c.chatTimestamps) out.append(Component.literal("[" + LocalTime.now().format(TIME) + "] ").withStyle(ChatFormatting.DARK_GRAY));
            if (mention) out.append(Component.literal("» ").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
            out.append(message);
            reentry = true;
            try {
                ((Access) chat).frosch$add(out, sig, source, tag);
            } finally {
                reentry = false;
            }
            return true;
        }
        return false;
    }

    // ---------- Zweites Chatfenster ----------

    private static void addSecond(Component line) {
        SECOND_CHAT.add(new SecondLine(line, System.currentTimeMillis()));
        while (SECOND_CHAT.size() > 100) SECOND_CHAT.remove(0);
    }

    // ---------- Privatnachrichten ----------

    private static boolean detectPm(String plain) {
        FroschConfig c = FroschConfig.get();
        if (matchPm(plain, c.pmPatternsIn, false)) return true;
        return matchPm(plain, c.pmPatternsOut, true);
    }

    private static boolean matchPm(String plain, List<String> patterns, boolean out) {
        for (String p : patterns) {
            Pattern pattern = compile(p);
            if (pattern == null) continue;
            Matcher m = pattern.matcher(plain);
            if (m.find()) {
                try {
                    String name = m.group("name");
                    if (name == null && p.contains("(?<name2>")) name = m.group("name2");
                    record(name, m.group("msg"), out);
                    return true;
                } catch (IllegalArgumentException ignored) {
                    // Muster ohne Gruppen name/msg
                }
            }
        }
        return false;
    }

    private static void record(String name, String text, boolean out) {
        if (name == null || text == null) return;
        Conversation conv = CONVERSATIONS.remove(name.toLowerCase(Locale.ROOT));
        if (conv == null) conv = new Conversation(name);
        conv.messages.add(new Msg(out, text.trim(), System.currentTimeMillis()));
        while (conv.messages.size() > 200) conv.messages.remove(0);
        if (!out) conv.unread++;
        conv.last = System.currentTimeMillis();
        CONVERSATIONS.put(name.toLowerCase(Locale.ROOT), conv);
        while (CONVERSATIONS.size() > 40) CONVERSATIONS.remove(CONVERSATIONS.keySet().iterator().next());
    }

    public static int totalUnread() {
        int n = 0;
        for (Conversation c : CONVERSATIONS.values()) n += c.unread;
        return n;
    }

    /** Antwort senden - nur wenn der Spieler selbst Enter drückt. */
    public static void sendPm(String name, String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || text.isBlank()) return;
        String cmd = FroschConfig.get().msgCommand.replace("{name}", name).replace("{text}", text.trim());
        if (cmd.startsWith("/")) cmd = cmd.substring(1);
        mc.player.connection.sendCommand(cmd);
    }

    // ---------- Erwähnungen ----------

    private static boolean isMention(String plain) {
        Minecraft mc = Minecraft.getInstance();
        String lower = plain.toLowerCase(Locale.ROOT);
        // Nur den Text nach dem Namen des Absenders prüfen (nach ':', '»' oder '>')
        int sep = -1;
        for (String s : new String[]{": ", "» ", "> "}) {
            int i = lower.indexOf(s);
            if (i >= 0 && (sep < 0 || i < sep)) sep = i;
        }
        String body = sep >= 0 ? lower.substring(sep + 2) : lower;
        List<String> words = new ArrayList<>(FroschConfig.get().mentionWords);
        if (mc.getUser() != null) words.add(mc.getUser().getName());
        for (String w : words) {
            if (w == null || w.isBlank()) continue;
            Pattern p = compile("(?i)(?<![A-Za-z0-9_])" + Pattern.quote(w.trim()) + "(?![A-Za-z0-9_])");
            if (p != null && p.matcher(body).find()) return true;
        }
        return false;
    }

    private static void playPing() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EXPERIENCE_ORB_PICKUP), 1.4f, 0.25f)));
    }

    // ---------- TPA-Wächter ----------

    private static void checkTpa(String plain) {
        FroschConfig c = FroschConfig.get();
        String here = findName(plain, c.tpaHerePatterns);
        if (here != null) {
            if (isTrusted(here)) {
                FroschClient.notify(here + " wants you to teleport to them (trusted).", ChatFormatting.GREEN);
            } else {
                FroschClient.notify("WARNING: " + here + " wants YOU to teleport to THEM! Not on your trusted list.", ChatFormatting.RED);
                warnSound();
            }
            return;
        }
        String to = findName(plain, c.tpaToYouPatterns);
        if (to != null) {
            if (isTrusted(to)) {
                FroschClient.notify(to + " wants to teleport to you (trusted).", ChatFormatting.GREEN);
            } else {
                FroschClient.notify("Careful: " + to + " is not on your trusted list.", ChatFormatting.GOLD);
                warnSound();
            }
        }
    }

    private static String findName(String plain, List<String> patterns) {
        for (String p : patterns) {
            Pattern pattern = compile(p);
            if (pattern == null) continue;
            Matcher m = pattern.matcher(plain);
            if (m.find()) {
                try {
                    return m.group("name");
                } catch (IllegalArgumentException e) {
                    return null;
                }
            }
        }
        return null;
    }

    private static boolean isTrusted(String name) {
        for (String t : FroschConfig.get().trustedPlayers) if (t.equalsIgnoreCase(name)) return true;
        return false;
    }

    private static void warnSound() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS, 0.6f, 0.25f)));
    }

    // ---------- Hilfen ----------

    private static boolean containsAny(String plain, List<String> words) {
        String lower = plain.toLowerCase(Locale.ROOT);
        for (String w : words) {
            if (w != null && !w.isBlank() && lower.contains(w.toLowerCase(Locale.ROOT).trim())) return true;
        }
        return false;
    }

    private static Pattern compile(String p) {
        return PATTERN_CACHE.computeIfAbsent(p, k -> {
            try {
                return Pattern.compile(k);
            } catch (Exception e) {
                FroschClient.LOG.warn("Ungueltiges Muster: {}", k);
                return null;
            }
        });
    }
}
