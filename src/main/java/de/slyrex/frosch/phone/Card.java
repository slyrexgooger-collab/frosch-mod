package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;

import java.util.Locale;

/** Messages that are more than words: a place, a sticker or a game result. They travel as a text that also makes sense in an older version. */
final class Card {
    /** kind is "place", "game" or "sticker". */
    record Info(String kind, String[] parts) {
    }

    private Card() {
    }

    static String place(FroschConfig.Place p) {
        return "[[place;" + p.name.replaceAll("[;\\[\\]]", " ") + ";" + p.x + ";" + p.y + ";" + p.z + ";" + p.dimension + ";" + Integer.toHexString(p.color & 0xFFFFFF) + "]]";
    }

    static String result(String game, String title, String value) {
        return "[[game;" + game + ";" + title + ";" + value + "]]";
    }

    static Info read(String text) {
        if (!text.startsWith("[[") || !text.endsWith("]]")) return null;
        String[] p = text.substring(2, text.length() - 2).split(";", -1);
        return p[0].equals("place") && p.length == 7 || p[0].equals("game") && p.length == 4 || p[0].equals("sticker") && p.length == 2 ? new Info(p[0], p) : null;
    }

    /** What a list or a notice shows of a message. */
    static String plain(Chats.Msg m) {
        if (m == null) return "";
        Info i = read(m.x);
        if (i != null) return i.kind.equals("sticker") ? "Sticker" : i.kind.equals("place") ? "Place: " + i.parts[1] : i.parts[2] + ": " + i.parts[3];
        return m.p ? m.x.isEmpty() ? "Picture" : "Picture: " + m.x : m.x;
    }

    /** The saved place out of a message, or null if somebody made up nonsense. */
    static FroschConfig.Place place(Info i) {
        try {
            FroschConfig.Place p = new FroschConfig.Place();
            p.name = i.parts[1].strip().isEmpty() ? "Place" : i.parts[1].strip();
            p.x = Integer.parseInt(i.parts[2]);
            p.y = Integer.parseInt(i.parts[3]);
            p.z = Integer.parseInt(i.parts[4]);
            p.dimension = i.parts[5].toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_:/.-]", "");
            p.color = Integer.parseInt(i.parts[6], 16) & 0xFFFFFF;
            return p;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
