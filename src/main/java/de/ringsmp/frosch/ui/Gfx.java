package de.ringsmp.frosch.ui;

import de.ringsmp.frosch.FroschClient;
import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Drawing helpers: glass, rounded shapes, the Inter font, theme colors and smooth animations. */
public final class Gfx {
    public static final FontDescription INTER = new FontDescription.Resource(FroschClient.id("inter"));
    public static final FontDescription INTER_BOLD = new FontDescription.Resource(FroschClient.id("inter_bold"));

    /** Accent colors for the theme picker: name, RGB. */
    public static final String[] ACCENT_NAMES = {"Frog", "Mint", "Ice", "Ocean", "Lavender", "Pink", "Ruby", "Sunset", "Gold", "Snow"};
    public static final int[] ACCENTS = {0x4ADE80, 0x5EEAD4, 0x7DD3FC, 0x60A5FA, 0xB197FC, 0xF9A8D4, 0xFB7185, 0xFDBA74, 0xFCD34D, 0xE5E7EB};

    // Theme colors (ARGB). They follow the accent color picked in the settings.
    public static int ACCENT, ACCENT_DIM, ACCENT_BG, ON_ACCENT;
    public static int GLASS, PANEL, CARD, CARD_HOVER, TEXT, MUTED, DIM;
    public static final int STROKE = 0x30FFFFFF;
    public static final int STROKE_SOFT = 0x18FFFFFF;
    public static final int RED = 0xFFFF6B6B;
    public static final int GOLD = 0xFFFFD166;

    static {
        applyTheme(0x4ADE80);
    }

    private Gfx() {
    }

    /** Derives every theme color from one accent color. */
    public static void applyTheme(int rgb) {
        rgb &= 0xFFFFFF;
        ACCENT = 0xFF000000 | rgb;
        ACCENT_DIM = 0xFF000000 | mix(rgb, 0x000000, 0.35f);
        ACCENT_BG = 0x40000000 | rgb;
        ON_ACCENT = luminance(rgb) > 0.5f ? 0xFF08130D : 0xFFFFFFFF;
        GLASS = 0xC8000000 | mix(0x0A0F0D, rgb, 0.07f);
        PANEL = 0x66000000 | mix(0x050807, rgb, 0.05f);
        CARD = 0x4C000000 | mix(0x1E2622, rgb, 0.20f);
        CARD_HOVER = 0x70000000 | mix(0x26332C, rgb, 0.32f);
        TEXT = 0xFF000000 | mix(0xF4F7F5, rgb, 0.05f);
        MUTED = 0xFF000000 | mix(0xAEB9B3, rgb, 0.22f);
        DIM = 0xFF000000 | mix(0x707D76, rgb, 0.18f);
    }

    public static void applyTheme() {
        applyTheme(FroschConfig.get().accent);
    }

    public static float luminance(int rgb) {
        return (0.299f * ((rgb >> 16) & 255) + 0.587f * ((rgb >> 8) & 255) + 0.114f * (rgb & 255)) / 255f;
    }

    /** Mixes two RGB colors (t = 0 gives a, t = 1 gives b). */
    public static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int g = Math.round(((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int bl = Math.round((a & 255) + (((b & 255) - (a & 255)) * t));
        return (r << 16) | (g << 8) | bl;
    }

    // ---------- Text ----------

    public static MutableComponent t(String s) {
        return Component.literal(s).withStyle(Style.EMPTY.withFont(INTER));
    }

    public static MutableComponent b(String s) {
        return Component.literal(s).withStyle(Style.EMPTY.withFont(INTER_BOLD));
    }

    public static Font font() {
        return Minecraft.getInstance().font;
    }

    public static int width(String s) {
        return font().width(t(s));
    }

    public static int widthBold(String s) {
        return font().width(b(s));
    }

    public static void text(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.text(font(), t(s), x, y, color, false);
    }

    public static void bold(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.text(font(), b(s), x, y, color, false);
    }

    public static void textCentered(GuiGraphicsExtractor g, String s, int cx, int y, int color) {
        text(g, s, cx - width(s) / 2, y, color);
    }

    public static void boldCentered(GuiGraphicsExtractor g, String s, int cx, int y, int color) {
        bold(g, s, cx - widthBold(s) / 2, y, color);
    }

    /** Small text (78 %). */
    public static void small(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(0.78f, 0.78f);
        g.text(font(), t(s), 0, 0, color, false);
        g.pose().popMatrix();
    }

    public static void smallBold(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(0.78f, 0.78f);
        g.text(font(), b(s), 0, 0, color, false);
        g.pose().popMatrix();
    }

    public static int smallWidth(String s) {
        return Math.round(width(s) * 0.78f);
    }

    public static int smallBoldWidth(String s) {
        return Math.round(widthBold(s) * 0.78f);
    }

    /** Big bold text (scale factor). */
    public static void big(GuiGraphicsExtractor g, String s, int x, int y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font(), b(s), 0, 0, color, false);
        g.pose().popMatrix();
    }

    public static int bigWidth(String s, float scale) {
        return Math.round(widthBold(s) * scale);
    }

    public static String clip(String s, int maxW) {
        if (s == null) return "";
        if (width(s) <= maxW) return s;
        String dots = "…";
        int w = maxW - width(dots);
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (width(sb.toString() + c) > w) break;
            sb.append(c);
        }
        return sb + dots;
    }

    /** Clips text for small() so it fits into maxW real pixels. */
    public static String clipSmall(String s, int maxW) {
        return clip(s, Math.round(maxW / 0.78f));
    }

    /** Draws wrapped text and returns the new y position. */
    public static int wrap(GuiGraphicsExtractor g, String s, int x, int y, int w, int color) {
        List<FormattedCharSequence> lines = font().split(FormattedText.of(s, Style.EMPTY.withFont(INTER)), w);
        for (FormattedCharSequence line : lines) {
            g.text(font(), line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    public static int wrapHeight(String s, int w) {
        return font().split(FormattedText.of(s, Style.EMPTY.withFont(INTER)), w).size() * 10;
    }

    // ---------- Shapes ----------

    private static int inset(int r, int row) {
        double dy = r - row - 0.5;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    /** Filled rectangle with round corners. */
    public static void round(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int r, int color) {
        if ((color >>> 24) == 0 || x2 <= x1 || y2 <= y1) return;
        r = Math.max(0, Math.min(r, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
        if (r == 0) {
            g.fill(x1, y1, x2, y2, color);
            return;
        }
        g.fill(x1, y1 + r, x2, y2 - r, color);
        for (int i = 0; i < r; i++) {
            int in = inset(r, i);
            g.fill(x1 + in, y1 + i, x2 - in, y1 + i + 1, color);
            g.fill(x1 + in, y2 - i - 1, x2 - in, y2 - i, color);
        }
    }

    /** 1 pixel border with round corners. */
    public static void outline(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int r, int color) {
        if ((color >>> 24) == 0 || x2 <= x1 || y2 <= y1) return;
        r = Math.max(0, Math.min(r, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
        g.fill(x1 + r, y1, x2 - r, y1 + 1, color);
        g.fill(x1 + r, y2 - 1, x2 - r, y2, color);
        g.fill(x1, y1 + r, x1 + 1, y2 - r, color);
        g.fill(x2 - 1, y1 + r, x2, y2 - r, color);
        int prev = r;
        for (int i = 0; i < r; i++) {
            int in = inset(r, i);
            int from = Math.min(in, prev);
            int to = Math.max(in, prev);
            if (i == 0) {
                from = in;
                to = r;
            }
            int w = Math.max(1, to - from);
            g.fill(x1 + from, y1 + i, x1 + from + w, y1 + i + 1, color);
            g.fill(x2 - from - w, y1 + i, x2 - from, y1 + i + 1, color);
            g.fill(x1 + from, y2 - i - 1, x1 + from + w, y2 - i, color);
            g.fill(x2 - from - w, y2 - i - 1, x2 - from, y2 - i, color);
            prev = in;
        }
    }

    /** Glass surface: see-through, round corners, a light edge and a soft shine on top. */
    public static void glass(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int r, int fill, int stroke) {
        round(g, x1, y1, x2, y2, r, fill);
        round(g, x1 + 1, y1 + 1, x2 - 1, y1 + Math.min(12, (y2 - y1) / 3), Math.max(0, r - 1), 0x0AFFFFFF);
        outline(g, x1, y1, x2, y2, r, stroke);
    }

    /** Soft shadow around a box. */
    public static void shadow(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int r, float strength) {
        for (int i = 4; i >= 1; i--) {
            int a = Math.round(strength * (22 - i * 4));
            if (a <= 0) continue;
            round(g, x1 - i * 2, y1 - i * 2 + 2, x2 + i * 2, y2 + i * 2 + 2, r + i * 2, a << 24);
        }
    }

    public static void pill(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int fill) {
        round(g, x1, y1, x2, y2, (y2 - y1) / 2, fill);
    }

    public static void circle(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        round(g, cx - r, cy - r, cx + r, cy + r, r, color);
    }

    /** Horizontal gradient (left to right), drawn in thin strips. */
    public static void gradientH(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int from, int to) {
        int w = x2 - x1;
        if (w <= 0) return;
        int step = 3;
        for (int x = x1; x < x2; x += step) {
            float t = (x - x1) / (float) w;
            g.fill(x, y1, Math.min(x2, x + step), y2, lerpColor(from, to, t));
        }
    }

    /** Item icon at any size (16 = normal). */
    public static void item(GuiGraphicsExtractor g, ItemStack stack, int x, int y, float size) {
        if (Math.abs(size - 16f) < 0.01f) {
            g.item(stack, x, y);
            return;
        }
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(size / 16f, size / 16f);
        g.item(stack, 0, 0);
        g.pose().popMatrix();
    }

    // ---------- Animation ----------

    private static final class Anim {
        float value;
        long time;
    }

    private static final Map<String, Anim> ANIM = new HashMap<>();

    /** Kept for older callers; animations now track their own time. */
    public static void beginFrame() {
    }

    /** Moves a value smoothly towards the target (frame-rate independent). */
    public static float anim(String key, float target) {
        return anim(key, target, 12f);
    }

    public static float anim(String key, float target, float speed) {
        long now = System.nanoTime();
        Anim a = ANIM.get(key);
        if (a == null) {
            a = new Anim();
            a.value = target;
            a.time = now;
            ANIM.put(key, a);
            return target;
        }
        float dt = Math.min(0.1f, (now - a.time) / 1_000_000_000f);
        a.time = now;
        if (!FroschConfig.get().uiAnimations) {
            a.value = target;
            return target;
        }
        a.value += (target - a.value) * Math.min(1f, speed * dt);
        if (Math.abs(target - a.value) < 0.002f) a.value = target;
        return a.value;
    }

    /** Jumps an animation to a value (e.g. 0 to replay an intro). */
    public static void setAnim(String key, float value) {
        Anim a = ANIM.computeIfAbsent(key, k -> new Anim());
        a.value = value;
        a.time = System.nanoTime();
    }

    public static float easeOut(float t) {
        t = Math.max(0, Math.min(1, t));
        float u = 1 - t;
        return 1 - u * u * u;
    }

    public static int lerpColor(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int aa = (a >>> 24), ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24), br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    public static int alpha(int color, float a) {
        int al = Math.round((color >>> 24) * Math.max(0, Math.min(1, a)));
        return (al << 24) | (color & 0xFFFFFF);
    }

    /** Rainbow color that slowly cycles. */
    public static int rainbow(float offset) {
        float hue = ((System.currentTimeMillis() % 4000L) / 4000f + offset) % 1f;
        return 0xFF000000 | (java.awt.Color.HSBtoRGB(hue, 0.65f, 1f) & 0xFFFFFF);
    }
}
