package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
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

/** Ad filter, times, mentions, private messages, second chat window and warnings about teleport requests. */
public final class ChatFeatures {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final Map<String, Pattern> PATTERNS = new HashMap<>();
    /** True while the mod itself adds a line. */
    private static boolean adding;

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

    /** Conversations, the newest last. The key is the name in lower case. */
    public static final Map<String, Conversation> CONVERSATIONS = new LinkedHashMap<>();
    public static final List<SecondLine> SECOND_CHAT = new ArrayList<>();

    private ChatFeatures() {
    }

    /** Lets the mod add a line the same way Minecraft does (implemented by ChatComponentMixin). */
    public interface Access {
        void frosch$add(Component message, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag);
    }

    /** Called for every line of the chat. True = do not show it in the main chat. */
    public static boolean onMessage(ChatComponent chat, Component message, MessageSignature sig, GuiMessageSource source, GuiMessageTag tag) {
        if (adding) return false;
        FroschConfig c = FroschConfig.get();
        String plain = ChatFormatting.stripFormatting(message.getString());
        if (plain == null || plain.isEmpty() || plain.startsWith("[Frosch]")) return false;
        if (c.adBlock && containsAny(plain, c.adWords)) return true;
        checkTeleport(plain);

        boolean pm = privateMessage(plain, c.pmPatternsIn, false) || privateMessage(plain, c.pmPatternsOut, true);
        if (c.secondChat && (pm && c.secondChatPms || containsAny(plain, c.secondChatWords))) {
            SECOND_CHAT.add(new SecondLine(c.streamerMode && pm
                    ? Component.literal("[PM hidden - streamer mode]").withStyle(ChatFormatting.GRAY) : message, System.currentTimeMillis()));
            while (SECOND_CHAT.size() > 100) SECOND_CHAT.remove(0);
            if (pm && c.secondChatHidePmsInMain) return true;
        }

        boolean mention = c.mentions && !pm && isMention(plain);
        if (mention && c.mentionSound) sound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.4f);
        if (!c.chatTimestamps && !mention) return false;

        MutableComponent out = Component.empty();
        if (c.chatTimestamps) out.append(Component.literal("[" + LocalTime.now().format(TIME) + "] ").withStyle(ChatFormatting.DARK_GRAY));
        if (mention) out.append(Component.literal("» ").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        adding = true;
        try {
            ((Access) chat).frosch$add(out.append(message), sig, source, tag);
        } finally {
            adding = false;
        }
        return true;
    }

    private static void sound(SoundEvent sound, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), pitch, 0.25f)));
    }

    // ---------- private messages ----------

    private static boolean privateMessage(String plain, List<String> patterns, boolean out) {
        for (String p : patterns) {
            Matcher m = match(p, plain);
            if (m == null) continue;
            try {
                String name = m.group("name");
                if (name == null && p.contains("(?<name2>")) name = m.group("name2");
                remember(name, m.group("msg"), out);
                return true;
            } catch (IllegalArgumentException e) {
                // a pattern without the groups name and msg
            }
        }
        return false;
    }

    private static void remember(String name, String text, boolean out) {
        if (name == null || text == null) return;
        Conversation conv = CONVERSATIONS.remove(name.toLowerCase(Locale.ROOT));
        if (conv == null) conv = new Conversation(name);
        conv.messages.add(new Msg(out, text.trim(), System.currentTimeMillis()));
        while (conv.messages.size() > 200) conv.messages.remove(0);
        if (!out) {
            conv.unread++;
            if (!isTrusted(name)) Reputation.checkStranger(name);
        }
        conv.last = System.currentTimeMillis();
        CONVERSATIONS.put(name.toLowerCase(Locale.ROOT), conv);
        while (CONVERSATIONS.size() > 40) CONVERSATIONS.remove(CONVERSATIONS.keySet().iterator().next());
    }

    /** Opens a conversation with somebody who has not written yet. */
    public static void start(String name) {
        CONVERSATIONS.putIfAbsent(name.toLowerCase(Locale.ROOT), new Conversation(name));
    }

    public static int totalUnread() {
        int n = 0;
        for (Conversation c : CONVERSATIONS.values()) n += c.unread;
        return n;
    }

    /** Sends an answer. Only called when the player presses Enter or the send button. */
    public static void sendPm(String name, String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || text.isBlank()) return;
        String cmd = FroschConfig.get().msgCommand.replace("{name}", name).replace("{text}", text.trim());
        mc.player.connection.sendCommand(cmd.startsWith("/") ? cmd.substring(1) : cmd);
    }

    // ---------- mentions ----------

    private static boolean isMention(String plain) {
        // only the text after the name of the sender counts
        String lower = plain.toLowerCase(Locale.ROOT);
        int from = -1;
        for (String s : new String[]{": ", "» ", "> "}) {
            int i = lower.indexOf(s);
            if (i >= 0 && (from < 0 || i < from)) from = i;
        }
        String body = from >= 0 ? lower.substring(from + 2) : lower;
        List<String> words = new ArrayList<>(FroschConfig.get().mentionWords);
        words.add(Minecraft.getInstance().getUser().getName());
        for (String w : words) {
            if (w != null && !w.isBlank() && match("(?i)(?<![A-Za-z0-9_])" + Pattern.quote(w.trim()) + "(?![A-Za-z0-9_])", body) != null) return true;
        }
        return false;
    }

    // ---------- teleport requests ----------

    private static void checkTeleport(String plain) {
        FroschConfig c = FroschConfig.get();
        if (!c.tpaGuard && !c.checkStrangers) return;
        String here = sender(plain, c.tpaHerePatterns), to = here == null ? sender(plain, c.tpaToYouPatterns) : null, name = here != null ? here : to;
        if (name == null) return;
        boolean trusted = isTrusted(name);
        if (!trusted) Reputation.checkStranger(name);
        if (!c.tpaGuard) return;
        String wish = here != null ? " wants you to teleport to them" : " wants to teleport to you";
        if (trusted) FroschClient.notify(name + wish + " (trusted).", ChatFormatting.GREEN);
        else {
            FroschClient.notify((here != null ? "Warning: " : "Careful: ") + name + wish + " and is not on your trusted list.", here != null ? ChatFormatting.RED : ChatFormatting.GOLD);
            sound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f);
        }
    }

    private static String sender(String plain, List<String> patterns) {
        for (String p : patterns) {
            Matcher m = match(p, plain);
            if (m == null) continue;
            try {
                return m.group("name");
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return null;
    }

    public static boolean isTrusted(String name) {
        for (String t : FroschConfig.get().trustedPlayers) if (t.equalsIgnoreCase(name)) return true;
        return false;
    }

    // ---------- helpers ----------

    private static boolean containsAny(String plain, List<String> words) {
        String lower = plain.toLowerCase(Locale.ROOT);
        for (String w : words) {
            if (w != null && !w.isBlank() && lower.contains(w.toLowerCase(Locale.ROOT).trim())) return true;
        }
        return false;
    }

    /** First match of a pattern from the settings, or null. A broken pattern never matches. */
    private static Matcher match(String pattern, String text) {
        if (!PATTERNS.containsKey(pattern)) {
            Pattern p = null;
            try {
                p = Pattern.compile(pattern);
            } catch (Exception e) {
                FroschClient.LOG.warn("Broken pattern in the settings: {}", pattern);
            }
            PATTERNS.put(pattern, p);
        }
        Pattern p = PATTERNS.get(pattern);
        Matcher m = p == null ? null : p.matcher(text);
        return m != null && m.find() ? m : null;
    }
}
