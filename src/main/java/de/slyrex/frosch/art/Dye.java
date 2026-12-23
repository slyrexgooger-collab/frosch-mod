package de.slyrex.frosch.art;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * New colors for the textures of the game: one color, a fade of two colors, or an effect in a
 * palette of two colors. Some effects move. It works on plain ARGB pixels and uses no Minecraft
 * classes, so the effects can also be looked at outside the game.
 *
 * <p>Styles are written as "tint:3ddc84", "grad:dark:light" and "fx:neon:dark:light".
 */
public final class Dye {
    /** moves: made of {@link #FRAMES} pictures, for textures the game can animate. */
    public record Effect(String id, String name, boolean moves) {
    }

    /** Pictures of a moving effect and how many ticks each one stays. */
    public static final int FRAMES = 16, TICKS = 2;

    public static final List<Effect> EFFECTS = List.of(
            new Effect("neon", "Neon", false), new Effect("outline", "Outline", false), new Effect("clean", "Clean", false),
            new Effect("shine", "Shine", false), new Effect("dark", "Dark", false), new Effect("pastel", "Pastel", false),
            new Effect("fade", "Fade", false), new Effect("duo", "Duo", false), new Effect("stripes", "Stripes", false),
            new Effect("gem", "Gem", false), new Effect("chrome", "Chrome", false), new Effect("frost", "Frost", false),
            new Effect("toy", "Toy", false), new Effect("comic", "Comic", false), new Effect("glass", "Glass", false),
            new Effect("glitter", "Glitter", false), new Effect("rainbow", "Rainbow", false),
            new Effect("flow", "Light wave", true), new Effect("pulse", "Heartbeat", true), new Effect("plasma", "Plasma", true),
            new Effect("ember", "Flames", true), new Effect("stars", "Starlight", true), new Effect("scan", "Scanner", true),
            new Effect("aura", "Orbit", true), new Effect("wave", "Rainbow wave", true));

    /** One color: name -> color. */
    public static final Map<String, Integer> TINTS = new LinkedHashMap<>();
    /** Palettes: name -> {dark, light}. */
    public static final Map<String, int[]> PALETTES = new LinkedHashMap<>();

    static {
        TINTS.put("Frog green", 0x3DDC84);
        TINTS.put("Gold", 0xFFC83D);
        TINTS.put("Ruby", 0xFF4D5E);
        TINTS.put("Ice", 0x7FD8FF);
        TINTS.put("Purple", 0xB57FFF);
        TINTS.put("Snow", 0xF4F4F4);
        TINTS.put("Night", 0x3A3A48);
        TINTS.put("Pink", 0xFF7ACB);
        TINTS.put("Orange", 0xFF8A3D);
        TINTS.put("Lime", 0xB6F03C);
        TINTS.put("Mint", 0x8FF0C0);
        TINTS.put("Turquoise", 0x2FD5C8);
        TINTS.put("Blue", 0x4D7CFF);
        TINTS.put("Coffee", 0xA97448);

        PALETTES.put("Frog fade", new int[]{0x0E4A2A, 0xC8FFD8});
        PALETTES.put("Sunset", new int[]{0x7A1030, 0xFFD27A});
        PALETTES.put("Ocean", new int[]{0x0B2A6B, 0x8FF0FF});
        PALETTES.put("Aurora", new int[]{0x1E6B4A, 0xD7A8FF});
        PALETTES.put("Lava", new int[]{0x3A0A00, 0xFFB03D});
        PALETTES.put("Sakura", new int[]{0x7A2E55, 0xFFE0F0});
        PALETTES.put("Toxic", new int[]{0x1A2A00, 0xD8FF3D});
        PALETTES.put("Midnight", new int[]{0x05060F, 0x8A8FFF});
        PALETTES.put("Galaxy", new int[]{0x23104F, 0xFF9BF0});
        PALETTES.put("Cotton candy", new int[]{0x4B6BFF, 0xFFB3E6});
        PALETTES.put("Cyber", new int[]{0xE0197F, 0x3FF3FF});
        PALETTES.put("Retro", new int[]{0x3B1470, 0xFFB02E});
        PALETTES.put("Gold rush", new int[]{0x4A2A00, 0xFFE77A});
        PALETTES.put("Glacier", new int[]{0x1B4B7A, 0xEAFBFF});
        PALETTES.put("Blood", new int[]{0x1A0004, 0xFF4D5E});
        PALETTES.put("Jade", new int[]{0x0F4F4A, 0xB8FFE6});
        PALETTES.put("Grape", new int[]{0x2A0F4F, 0xD9A8FF});
        PALETTES.put("Mono", new int[]{0x101014, 0xF4F4F8});
    }

    private Dye() {
    }

    public static boolean isColor(String style) {
        return style.startsWith("tint:") || style.startsWith("grad:") || style.startsWith("fx:");
    }

    public static Effect effect(String style) {
        if (!style.startsWith("fx:")) return null;
        String id = style.substring(3, style.indexOf(':', 3));
        for (Effect e : EFFECTS) if (e.id().equals(id)) return e;
        return null;
    }

    public static boolean moves(String style) {
        Effect e = effect(style);
        return e != null && e.moves();
    }

    /** "fx:neon" or "grad" with the two colors of a palette. */
    public static String style(String kind, int dark, int light) {
        return kind + ":" + Integer.toHexString(dark & 0xFFFFFF) + ":" + Integer.toHexString(light & 0xFFFFFF);
    }

    /**
     * Repaints one picture of w x h pixels. unit is how many pixels a pixel of the normal game has
     * here (2 on a 32x32 item). time runs from 0 to 1 and only counts for moving effects.
     */
    public static void paint(int[] px, int w, int h, int unit, String style, float time) {
        String[] p = style.split(":");
        switch (p[0]) {
            case "tint" -> tint(px, hex(p[1]));
            case "grad" -> {
                int dark = hex(p[1]), light = hex(p[2]);
                for (int i = 0; i < px.length; i++) {
                    if (px[i] >>> 24 != 0) px[i] = px[i] & 0xFF000000 | lerp(dark, light, Math.min(1, lum(px[i]) * 1.15f));
                }
            }
            case "fx" -> effect(px, w, h, Math.max(1, unit), p[1], hex(p[2]), hex(p[3]), time);
            default -> {
            }
        }
    }

    private static int hex(String s) {
        return Integer.parseInt(s, 16) & 0xFFFFFF;
    }

    /** The brightness stays, the color is replaced. */
    private static void tint(int[] px, int rgb) {
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            if (p >>> 24 == 0) continue;
            px[i] = p & 0xFF000000 | lerp(times(rgb, Math.min(1.35f, lum(p) * 1.45f)), p, 0.12f);
        }
    }

    // ---------- effects ----------

    private static void effect(int[] px, int w, int h, int u, String fx, int dark, int light, float time) {
        int[] src = px.clone();
        // the part that is painted at all, for fades from its top to its bottom
        int x0 = w, y0 = h, x1 = 0, y1 = 0;
        boolean opaque = true;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (src[y * w + x] >>> 24 < 16) {
                    opaque = false;
                    continue;
                }
                x0 = Math.min(x0, x);
                x1 = Math.max(x1, x);
                y0 = Math.min(y0, y);
                y1 = Math.max(y1, y);
            }
        }
        float turn = (float) (time * Math.PI * 2);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x, p = src[i], a = p >>> 24;
                boolean left = clear(src, w, h, x - u, y, opaque), up = clear(src, w, h, x, y - u, opaque),
                        right = clear(src, w, h, x + u, y, opaque), down = clear(src, w, h, x, y + u, opaque);
                if (a < 16) {
                    // a glowing ring around items
                    if (!opaque && !(left && right && up && down) && (fx.equals("outline") || fx.equals("aura"))) {
                        float k = fx.equals("outline") ? 0.69f : 0.2f + 0.8f * peak((float) (Math.atan2(y - (y0 + y1) / 2f, x - (x0 + x1) / 2f) / Math.PI / 2) * 2 - time, 2);
                        px[i] = Math.round(255 * k) << 24 | light;
                    }
                    continue;
                }
                boolean edge = left || right || up || down;
                float l = lum(p), down01 = (y - y0) / (float) Math.max(1, y1 - y0), diag = (x + y) / (float) (w + h);
                float soft = 0.14f + 0.9f * l; // so that dark textures like obsidian keep some color
                int gx = x / u, gy = y / u, base = lerp(dark, light, Math.min(1, l * 1.1f)), out;
                switch (fx) {
                    case "neon" -> out = edge ? lerp(light, 0xFFFFFF, 0.25f) : lerp(0, dark, 0.35f + 0.5f * l * l);
                    case "outline" -> out = opaque && edge ? light : base;
                    case "clean" -> out = lerp(dark, light, Math.round(Math.min(1, l * 1.1f) * 3) / 3f);
                    case "shine" -> {
                        int d = (x + y) * 16 / w;
                        out = lerp(dark, light, Math.min(1, l * 1.15f));
                        if (d >= 9 && d <= 11) out = lerp(out, 0xFFFFFF, d == 10 ? 0.55f : 0.3f);
                    }
                    case "dark" -> {
                        out = lerp(0x08080C, l > 0.75f ? light : dark, Math.min(1, (float) Math.pow(l, 1.8) * 1.4f));
                        if (edge) out = lerp(out, light, 0.6f);
                    }
                    case "pastel" -> out = lerp(lerp(dark, 0xFFFFFF, 0.55f), lerp(light, 0xFFFFFF, 0.35f), Math.min(1, l * 1.1f));
                    case "fade" -> out = shade(lerp(light, lerp(dark, light, 0.12f), down01), soft);
                    case "duo" -> out = shade(diag < 0.5f ? light : lerp(dark, light, 0.18f), soft);
                    case "stripes" -> out = shade(((gx + gy) / 3 & 1) == 0 ? light : lerp(dark, light, 0.22f), soft);
                    case "gem" -> {
                        float facet = hash(Math.floorDiv(gx + gy, 3), Math.floorDiv(gx - gy, 3));
                        out = lerp(dark, light, Math.min(1, l * 0.55f + facet * 0.55f));
                        if (left || up) out = lerp(out, 0xFFFFFF, 0.5f);
                        else if (edge) out = lerp(out, 0, 0.35f);
                    }
                    case "chrome" -> {
                        // a horizon in the middle, like polished metal
                        float t = down01 < 0.46f ? 0.6f + 0.4f * down01 / 0.46f : down01 < 0.56f ? 0.08f : 0.2f + 0.6f * (down01 - 0.56f) / 0.44f;
                        float v = t * 0.75f + l * 0.4f;
                        out = v > 0.8f ? lerp(light, 0xFFFFFF, Math.min(1, (v - 0.8f) * 2.6f)) : lerp(dark, light, v / 0.8f);
                    }
                    case "frost" -> {
                        int snow = 0;
                        while (snow < 4 && !clear(src, w, h, x, y - (snow + 1) * u, opaque)) snow++;
                        out = lerp(dark, light, 0.3f + 0.6f * l);
                        if (snow <= hash(gx, 7) * 2.4f) out = lerp(0xFFFFFF, light, 0.12f + 0.15f * snow);
                        else if (hash(gx, gy) > 0.93f) out = 0xFFFFFF;
                    }
                    case "toy" -> {
                        out = lerp(dark, light, 0.62f + 0.2f * (l - 0.5f));
                        if (left || up) out = lerp(light, 0xFFFFFF, 0.55f);
                        else if (right || down) out = lerp(dark, light, 0.12f);
                    }
                    case "comic" -> {
                        if (edge) out = lerp(0x0B0B10, dark, 0.25f);
                        else if (l > 0.6f) out = lerp(light, 0xFFFFFF, 0.25f);
                        else if (l > 0.35f) out = lerp(dark, light, 0.65f);
                        else out = lerp(dark, light, (gx + gy & 1) == 0 ? 0.12f : 0.45f);
                    }
                    case "glass" -> {
                        int d = (x + y) * 16 / w;
                        boolean gleam = d % 11 == 9 || d % 11 == 8;
                        out = edge ? lerp(light, 0xFFFFFF, 0.35f) : gleam ? lerp(light, 0xFFFFFF, 0.6f) : base;
                        if (!opaque) a = edge ? 235 : gleam ? 170 : 105;
                        else if (!edge) out = lerp(out, gleam ? 0xFFFFFF : dark, gleam ? 0.2f : 0.35f);
                    }
                    case "glitter" -> {
                        float r = hash(gx, gy);
                        out = r > 0.88f ? lerp(base, 0xFFFFFF, 0.85f) : r > 0.74f ? lerp(base, light, 0.8f) : base;
                    }
                    case "rainbow" -> out = shade(hue(diag * 1.1f), soft + 0.08f);
                    case "flow" -> out = lerp(base, 0xFFFFFF, 0.75f * peak(diag - time, 7));
                    case "pulse" -> {
                        float k = peak(time, 1);
                        out = lerp(dark, light, Math.min(1, l * (0.45f + 0.75f * k)));
                        if (edge) out = lerp(out, light, k);
                    }
                    case "plasma" -> {
                        double v = Math.sin(gx * 0.62 + turn) + Math.sin(gy * 0.75 - turn) + Math.sin((gx + gy) * 0.45 + turn + 2) + Math.sin(Math.hypot(gx - 7.5, gy - 7.5) * 0.8 - turn);
                        float t = (float) (0.5 + v / 6);
                        out = shade(t > 0.75f ? lerp(light, 0xFFFFFF, (t - 0.75f) * 2) : lerp(lerp(dark, light, 0.1f), light, Math.max(0, t) / 0.75f), soft + 0.1f);
                    }
                    case "ember" -> {
                        // flames that climb from the bottom; the noise repeats after 16 rows, so the loop has no jump
                        float n = noise(gx * 0.55f, (gy + time * 16) * 0.5f, 8) * 0.65f + noise(gx * 1.1f + 5, (gy + time * 32) * 0.5f, 8) * 0.35f;
                        float f = n * 1.35f + down01 * 0.95f - 0.85f;
                        out = lerp(0, dark, 0.35f + 0.75f * l);
                        if (f > 0) out = f > 0.5f ? lerp(light, 0xFFFFFF, Math.min(1, (f - 0.5f) * 1.6f)) : lerp(out, light, f * 2);
                    }
                    case "stars" -> {
                        float r = hash(gx, gy);
                        out = lerp(lerp(0, dark, 0.75f), lerp(dark, light, 0.55f), Math.min(1, l * 1.05f));
                        if (edge) out = lerp(out, light, 0.35f);
                        if (r > 0.8f) out = lerp(out, 0xFFFFFF, peak(r * 57 + time, 10));
                    }
                    case "scan" -> {
                        float d = (time * (h + 8 * u) - y) / u;
                        out = edge ? lerp(dark, light, 0.75f) : lerp(0, dark, 0.35f + 0.5f * l * l);
                        if (d >= 0 && d < 1.2f) out = lerp(light, 0xFFFFFF, 0.7f);
                        else if (d >= 1.2f && d < 7) out = lerp(out, light, 0.6f * (7 - d) / 6);
                    }
                    case "aura" -> out = opaque && edge ? lerp(base, lerp(light, 0xFFFFFF, 0.3f), peak((float) (Math.atan2(y - h / 2f + 0.5f, x - w / 2f + 0.5f) / Math.PI / 2) * 2 - time, 2)) : base;
                    case "wave" -> out = shade(hue(diag * 1.1f - time), soft + 0.08f);
                    default -> out = p;
                }
                px[i] = Math.max(a, 16) << 24 | out & 0xFFFFFF;
            }
        }
    }

    /** Is there nothing at this pixel? A picture without holes ends at its border, others are cut out. */
    private static boolean clear(int[] src, int w, int h, int x, int y, boolean opaque) {
        if (x < 0 || y < 0 || x >= w || y >= h) return true;
        return !opaque && src[y * w + x] >>> 24 < 16;
    }

    // ---------- color helpers ----------

    private static float lum(int p) {
        return (0.299f * (p >> 16 & 255) + 0.587f * (p >> 8 & 255) + 0.114f * (p & 255)) / 255f;
    }

    private static int lerp(int a, int b, float t) {
        int r = (int) ((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * t);
        int g = (int) ((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return Px.clamp(r) << 16 | Px.clamp(g) << 8 | Px.clamp(bl);
    }

    private static int times(int c, float k) {
        return Px.clamp((int) ((c >> 16 & 255) * k)) << 16 | Px.clamp((int) ((c >> 8 & 255) * k)) << 8 | Px.clamp((int) ((c & 255) * k));
    }

    /** A color with the light and shadow of the old pixel. */
    private static int shade(int c, float l) {
        return l > 0.72f ? lerp(c, 0xFFFFFF, Math.min(0.7f, (l - 0.72f) * 2)) : times(c, 0.3f + 0.98f * l);
    }

    /** 1 where t is a whole number, falling to 0 in between; the higher sharp, the narrower. */
    private static float peak(float t, int sharp) {
        return (float) Math.pow(0.5 + 0.5 * Math.cos(t * Math.PI * 2), sharp);
    }

    private static int hue(float t) {
        t = (t - (float) Math.floor(t)) * 6;
        float r = Math.abs(t - 3) - 1, g = 2 - Math.abs(t - 2), b = 2 - Math.abs(t - 4);
        return lerp(times(0xFF0000, clamp01(r)) | times(0xFF00, clamp01(g)) | times(0xFF, clamp01(b)), 0xFFFFFF, 0.22f);
    }

    private static float clamp01(float v) {
        return Math.max(0, Math.min(1, v));
    }

    private static float hash(int x, int y) {
        int n = x * 374761393 + y * 668265263;
        n = (n ^ n >>> 13) * 1274126177;
        return ((n ^ n >>> 16) & 0xFFFF) / 65535f;
    }

    /** Smooth noise that repeats in y after rows lattice points. */
    private static float noise(float x, float y, int rows) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y);
        float fx = x - xi, fy = y - yi;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        int y0 = Math.floorMod(yi, rows), y1 = Math.floorMod(yi + 1, rows);
        float a = hash(xi, y0) + (hash(xi + 1, y0) - hash(xi, y0)) * fx, b = hash(xi, y1) + (hash(xi + 1, y1) - hash(xi, y1)) * fx;
        return a + (b - a) * fy;
    }
}
