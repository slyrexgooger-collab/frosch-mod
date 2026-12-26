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
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Ad filter, times, mentions, second chat window and warnings about teleport requests. */
public final class ChatFeatures {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final Map<String, Pattern> PATTERNS = new HashMap<>();
    /** True while the mod itself adds a line. */
    private static boolean adding;
    /** True while the mod writes a message of its own. */
    private static boolean own;
    /** The line that is on its way to the main chat is a private message. */
    private static boolean privateLine;

    /** A line of the second window. who = the other player of a private message, else null. */
    public static final class SecondLine {
        public final Component text;
        public final String who;
        public final boolean out;
        public final long time = System.currentTimeMillis();
        private List<FormattedCharSequence> rows;
        private int width;

        SecondLine(Component text, String who, boolean out) {
            this.text = text;
            this.who = who;
            this.out = out;
        }

        /** The text broken into rows; kept, because the window asks for it in every frame. */
        public List<FormattedCharSequence> rows(int width) {
            if (rows == null || this.width != width) {
                rows = Minecraft.getInstance().font.split(text, width);
                this.width = width;
            }
            return rows;
        }
    }

    public static final List<SecondLine> SECOND_CHAT = new ArrayList<>();
    /** The last lines that were no private message, so that the player can show the mod one it did not recognize. */
    public static final List<String> RECENT = new ArrayList<>();

    private ChatFeatures() {
    }

    /** Writes a message of the mod. It must not be read like one from the server, or the mod would answer itself forever. */
    public static void own(Runnable write) {
        own = true;
        try {
            write.run();
        } finally {
            own = false;
        }
    }

    /** A line from the server or a player, before the chat gets it. False = the main chat does not show it. */
    public static boolean receive(Component message) {
        privateLine = false;
        if (own) return true;
        FroschConfig c = FroschConfig.get();
        String plain = ChatFormatting.stripFormatting(message.getString());
        if (plain == null || plain.isBlank() || plain.startsWith("[Frosch] ")) return true;
        PrivateChats.Found pm = PrivateChats.find(message, plain);
        // somebody the player already talks to is never an ad
        boolean known = pm != null && (pm.out() || PrivateChats.get(pm.name()) != null);
        if (c.adBlock && !known && containsAny(plain, c.adWords)) return false;
        if (pm != null) {
            PrivateChats.take(pm, plain);
            privateLine = true;
        } else {
            PrivateChats.refused(plain);
            checkTeleport(plain);
            RECENT.add(plain);
            if (RECENT.size() > 14) RECENT.remove(0);
        }
        if (pm != null ? c.secondChatPms : containsAny(plain, c.secondChatWords)) {
            second(c.streamerMode && pm != null ? hidden() : message, pm == null ? null : pm.name(), pm != null && pm.out());
            return pm == null || !c.secondChat || !c.secondChatHidePmsInMain;
        }
        return true;
    }

    private static Component hidden() {
        return Component.literal("Private message, hidden by the streamer mode").withStyle(ChatFormatting.GRAY);
    }

    /** Adds a line to the second window. */
    static void second(Component text, String who, boolean out) {
        FroschConfig c = FroschConfig.get();
        if (!c.secondChat || who != null && !c.secondChatPms) return;
        MutableComponent line = Component.empty();
        if (c.secondChatTime) line.append(Component.literal(LocalTime.now().format(TIME) + " ").withColor(0x84968E));
        SECOND_CHAT.add(new SecondLine(line.append(text), who, out));
        while (SECOND_CHAT.size() > 200) SECOND_CHAT.remove(0);
    }

    /** Lets the mod add a line the same way Minecraft does (implemented by ChatComponentMixin). */
    public interface Access {
        void frosch$add(Component message, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag);
    }

    /** Called for every line of the main chat. True = it was added again with the time or a mark, or without the private text. */
    public static boolean onMessage(ChatComponent chat, Component message, MessageSignature sig, GuiMessageSource source, GuiMessageTag tag) {
        if (adding) return false;
        FroschConfig c = FroschConfig.get();
        String plain = ChatFormatting.stripFormatting(message.getString());
        if (plain == null || plain.isEmpty() || plain.startsWith("[Frosch]")) return false;
        boolean secret = privateLine && c.streamerMode, mention = c.mentions && !privateLine && isMention(plain);
        privateLine = false;
        if (mention) Moments.happened(Moments.Moment.MENTION);
        if (mention && c.mentionSound) sound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.4f);
        if (!c.chatTimestamps && !mention && !secret) return false;

        MutableComponent out = Component.empty();
        if (c.chatTimestamps) out.append(Component.literal("[" + LocalTime.now().format(TIME) + "] ").withStyle(ChatFormatting.DARK_GRAY));
        if (mention) out.append(Component.literal("» ").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        adding = true;
        try {
            ((Access) chat).frosch$add(out.append(secret ? hidden() : message), sig, source, tag);
        } finally {
            adding = false;
        }
        return true;
    }

    static void sound(SoundEvent sound, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), pitch, 0.25f)));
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

    private static String asked = "";
    private static long askedAt;

    private static void checkTeleport(String plain) {
        FroschConfig c = FroschConfig.get();
        if (!c.tpaGuard && !c.checkStrangers) return;
        String here = sender(plain, c.tpaHerePatterns), to = here == null ? sender(plain, c.tpaToYouPatterns) : null, name = here != null ? here : to;
        if (name == null) return;
        // some servers write the same request in two lines, and one warning is enough
        String request = name + (here != null);
        long now = System.currentTimeMillis();
        if (request.equals(asked) && now - askedAt < 2000) return;
        asked = request;
        askedAt = now;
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
    static Matcher match(String pattern, String text) {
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
