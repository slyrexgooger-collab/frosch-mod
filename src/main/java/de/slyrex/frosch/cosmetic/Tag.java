package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.TagSettings;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.Optional;

/**
 * How the name above a head looks. The others get it as a short code of seven words with dots between
 * them. A word this version does not know counts as nothing, and more words at the end are ignored.
 */
public record Tag(String plate, int mode, int first, int second, String icon, String title, int flags) {
    public static final String[] MODES = {"One color", "Two colors", "Flowing", "Rainbow", "Shine", "Glitter"};
    public static final int PLAIN = 0, FADE = 1, FLOW = 2, RAINBOW = 3, SHINE = 4, GLITTER = 5;
    /** Added up in the flags. */
    public static final int BOLD = 1, SHADOW = 2;
    /** What the server takes. */
    private static final int LONGEST = 60;

    /** What the player has set. */
    public static Tag mine() {
        TagSettings s = FroschConfig.get().tag;
        return new Tag(s.plate, s.mode, s.first, s.second, s.icon, s.title, (s.bold ? BOLD : 0) | (s.shadow ? SHADOW : 0));
    }

    public String code() {
        return plate + "." + mode + "." + String.format("%06x.%06x", first & 0xFFFFFF, second & 0xFFFFFF) + "." + icon + "." + title + "." + flags;
    }

    /** What others sent can be anything. Null if it is no look. */
    public static Tag read(String code) {
        if (code.length() > LONGEST || !code.matches("[a-z0-9_]*\\.[0-9]\\.[0-9a-f]{6}\\.[0-9a-f]{6}\\.[a-z0-9_]*\\.[a-z0-9_]*\\.[0-9]{1,2}(\\..*)?")) return null;
        String[] p = code.split("\\.", -1);
        return new Tag(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2], 16), Integer.parseInt(p[3], 16), p[4], p[5], Integer.parseInt(p[6]));
    }

    /** True if the picture changes all the time. */
    boolean moves() {
        return mode >= FLOW || TagArt.plate(plate).moves();
    }

    /** Color of a letter. at goes from 0 at the first letter to 1 at the last one. */
    public int color(float at, int i, float t) {
        return switch (mode) {
            case FADE -> Curves.mix(first, second, at);
            case FLOW -> Curves.mix(first, second, 0.5f + 0.5f * Curves.sin(360 * (at * 0.6f - t * 0.35f)));
            case RAINBOW -> Curves.hue(Curves.fract(at * 0.7f - t * 0.22f));
            case SHINE -> Curves.mix(first, 0xFFFFFF, 0.85f * Curves.clamp(1 - 4 * Math.abs(at - (Curves.fract(t * 0.38f) * 2.2f - 0.6f))));
            case GLITTER -> Curves.mix(first, second, Curves.clamp(1.6f * Curves.sin(360 * (t * 0.6f + Curves.rnd(i * 7 + 3))) - 0.4f));
            default -> first;
        } & 0xFFFFFF;
    }

    /** The name with its colors and room for the picture. Whatever a server writes around it stays as it is. Null if the name is not in there: then the server hides who this is, and the look would tell. */
    public Component write(Component whole, String name, float t) {
        MutableComponent out = Component.empty();
        if (TagArt.picture(icon) != null) out.append(TagArt.ROOM);
        boolean[] found = {false};
        whole.visitUnbounded((style, text) -> {
            int at = found[0] ? -1 : text.indexOf(name);
            if (at < 0) {
                out.append(Component.literal(text).withStyle(style));
                return Optional.empty();
            }
            found[0] = true;
            if (at > 0) out.append(Component.literal(text.substring(0, at)).withStyle(style));
            letters(out, name, style, t);
            if (at + name.length() < text.length()) out.append(Component.literal(text.substring(at + name.length())).withStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        return found[0] ? out : null;
    }

    private void letters(MutableComponent out, String name, Style style, float t) {
        if ((flags & BOLD) != 0) style = style.withBold(true);
        int n = name.length(), last = -1, from = 0;
        for (int i = 0; i <= n; i++) {
            int c = i == n ? -2 : color(n == 1 ? 0 : i / (n - 1f), i, t);
            if (i > 0 && c != last) {
                Style s = style.withColor(last);
                if ((flags & SHADOW) != 0) s = s.withShadowColor(0xFF000000 | Curves.shade(last, 0.28f));
                out.append(Component.literal(name.substring(from, i)).withStyle(s));
                from = i;
            }
            last = c;
        }
    }
}
