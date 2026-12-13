package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Emote shortcuts: ":heart:" in YOUR OWN message becomes ❤ when you press Enter.
 * Only symbols that Minecraft's font can show are used.
 */
public final class Emotes {
    public static final Map<String, String> BUILT_IN = new LinkedHashMap<>();

    static {
        BUILT_IN.put("heart", "❤");
        BUILT_IN.put("star", "★");
        BUILT_IN.put("smile", "☺");
        BUILT_IN.put("sad", "☹");
        BUILT_IN.put("check", "✔");
        BUILT_IN.put("x", "✘");
        BUILT_IN.put("sword", "⚔");
        BUILT_IN.put("skull", "☠");
        BUILT_IN.put("sun", "☀");
        BUILT_IN.put("cloud", "☁");
        BUILT_IN.put("snow", "❄");
        BUILT_IN.put("zap", "⚡");
        BUILT_IN.put("note", "♪");
        BUILT_IN.put("music", "♫");
        BUILT_IN.put("arrow", "➜");
        BUILT_IN.put("flower", "✿");
        BUILT_IN.put("crown", "♛");
        BUILT_IN.put("diamond", "♦");
        BUILT_IN.put("spark", "✦");
        BUILT_IN.put("inf", "∞");
        BUILT_IN.put("shrug", "¯\\_(ツ)_/¯");
        BUILT_IN.put("flip", "(╯°□°)╯︵ ┻━┻");
        BUILT_IN.put("lenny", "( ͡° ͜ʖ ͡°)");
        BUILT_IN.put("frog", "(ºдº)");
        BUILT_IN.put("gg", "ᴳᴳ");
    }

    private Emotes() {
    }

    public static Map<String, String> all() {
        Map<String, String> m = new LinkedHashMap<>(BUILT_IN);
        m.putAll(FroschConfig.get().customEmotes);
        return m;
    }

    public static String apply(String msg) {
        if (!FroschConfig.get().emotes || msg.indexOf(':') < 0) return msg;
        String out = msg;
        for (Map.Entry<String, String> e : all().entrySet()) out = out.replace(":" + e.getKey() + ":", e.getValue());
        return out;
    }
}
