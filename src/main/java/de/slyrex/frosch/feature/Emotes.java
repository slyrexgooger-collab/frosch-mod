package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;

import java.util.List;
import java.util.Locale;

/** Emoji shortcuts: ":heart:" in the player's own message becomes ❤ when they press Enter. */
public final class Emotes {
    private Emotes() {
    }

    /** The text behind a :name:, or null. Own shortcuts win. */
    private static String find(String name) {
        String own = FroschConfig.get().customEmotes.get(name);
        if (own != null) return own;
        Emojis.Emoji e = Emojis.named(name);
        return e == null ? null : e.text();
    }

    public static String apply(String message) {
        if (!FroschConfig.get().emotes || message.indexOf(':') < 0) return message;
        StringBuilder out = new StringBuilder();
        int at = 0;
        while (true) {
            int open = message.indexOf(':', at), close = open < 0 ? -1 : message.indexOf(':', open + 1);
            if (close < 0) return out.append(message, at, message.length()).toString();
            String text = find(message.substring(open + 1, close).toLowerCase(Locale.ROOT));
            if (text == null) {
                // the second colon can be the start of the next name, e.g. "10:30 :heart:"
                out.append(message, at, close);
                at = close;
            } else {
                out.append(message, at, open).append(text);
                at = close + 1;
            }
        }
    }

    // ---------- favorites and recently used ----------

    public static boolean favorite(String text) {
        return FroschConfig.get().emojiFavorites.contains(text);
    }

    public static void toggleFavorite(String text) {
        List<String> f = FroschConfig.get().emojiFavorites;
        if (!f.remove(text)) f.add(text);
        FroschConfig.save();
    }

    public static void used(String text) {
        List<String> r = FroschConfig.get().emojiRecent;
        r.remove(text);
        r.add(0, text);
        while (r.size() > 27) r.remove(r.size() - 1);
        FroschConfig.save();
    }
}
