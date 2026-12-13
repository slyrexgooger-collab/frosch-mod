package de.ringsmp.frosch.ui;

import de.ringsmp.frosch.FroschClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Moderne Zeichenhilfen: Glas, runde Ecken, Inter-Schrift, sanfte Animationen. */
public final class Gfx {
    public static final FontDescription INTER = new FontDescription.Resource(FroschClient.id("inter"));
    public static final FontDescription INTER_BOLD = new FontDescription.Resource(FroschClient.id("inter_bold"));

    // Farben (ARGB) - Glas-Look in Grün
    public static final int GLASS = 0xB80A1410;
    public static final int GLASS_LIGHT = 0x5A1E3A28;
    public static final int CARD = 0x48203A2A;
    public static final int CARD_HOVER = 0x6A2E5A3E;
    public static final int STROKE = 0x30FFFFFF;
    public static final int STROKE_SOFT = 0x18FFFFFF;
    public static final int ACCENT = 0xFF4ADE80;
    public static final int ACCENT_DIM = 0xFF22A35A;
    public static final int ACCENT_BG = 0x404ADE80;
    public static final int TEXT = 0xFFF1FFF5;
    public static final int MUTED = 0xFFA3C4AE;
    public static final int DIM = 0xFF6F8F79;
    public static final int RED = 0xFFFF6B6B;
    public static final int GOLD = 0xFFFFD166;

    private static final Map<String, Float> ANIM = new HashMap<>();
    private static long lastFrame = System.nanoTime();
    private static float frameDelta = 0.016f;

    private Gfx() {
    }

    // ---------- Schrift ----------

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

    public static void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font(), t(s), x, y, color, false);
    }

    public static void bold(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font(), b(s), x, y, color, false);
    }

    public static void textCentered(GuiGraphics g, String s, int cx, int y, int color) {
        text(g, s, cx - width(s) / 2, y, color);
    }

    /** Kleiner Text (75 %). */
    public static void small(GuiGraphics g, String s, int x, int y, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(0.78f, 0.78f);
        g.drawString(font(), t(s), 0, 0, color, false);
        g.pose().popMatrix();
    }

    public static int smallWidth(String s) {
        return Math.round(width(s) * 0.78f);
    }

    /** Großer fetter Text (Faktor). */
    public static void big(GuiGraphics g, String s, int x, int y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.drawString(font(), b(s), 0, 0, color, false);
        g.pose().popMatrix();
    }

    public static String clip(String s, int maxW) {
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

    /** Zeichnet umbrochenen Text, gibt die neue y-Position zurück. */
    public static int wrap(GuiGraphics g, String s, int x, int y, int w, int color) {
        List<FormattedCharSequence> lines = font().split(FormattedText.of(s, Style.EMPTY.withFont(INTER)), w);
        for (FormattedCharSequence line : lines) {
            g.drawString(font(), line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    // ---------- Formen ----------

    private static int inset(int r, int row) {
        double dy = r - row - 0.5;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    /** Gefülltes Rechteck mit runden Ecken. */
    public static void round(GuiGraphics g, int x1, int y1, int x2, int y2, int r, int color) {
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

    /** 1-Pixel-Rand mit runden Ecken. */
    public static void outline(GuiGraphics g, int x1, int y1, int x2, int y2, int r, int color) {
        if ((color >>> 24) == 0) return;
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
            // oben links / oben rechts
            g.fill(x1 + from, y1 + i, x1 + from + w, y1 + i + 1, color);
            g.fill(x2 - from - w, y1 + i, x2 - from, y1 + i + 1, color);
            // unten links / unten rechts
            g.fill(x1 + from, y2 - i - 1, x1 + from + w, y2 - i, color);
            g.fill(x2 - from - w, y2 - i - 1, x2 - from, y2 - i, color);
            prev = in;
        }
    }

    /** Glas-Fläche: halbdurchsichtig, runde Ecken, heller Rand. */
    public static void glass(GuiGraphics g, int x1, int y1, int x2, int y2, int r, int fill, int stroke) {
        round(g, x1, y1, x2, y2, r, fill);
        // leichter Glanz oben
        round(g, x1 + 1, y1 + 1, x2 - 1, y1 + Math.min(12, (y2 - y1) / 3), Math.max(0, r - 1), 0x0CFFFFFF);
        outline(g, x1, y1, x2, y2, r, stroke);
    }

    public static void pill(GuiGraphics g, int x1, int y1, int x2, int y2, int fill) {
        round(g, x1, y1, x2, y2, (y2 - y1) / 2, fill);
    }

    public static void circle(GuiGraphics g, int cx, int cy, int r, int color) {
        round(g, cx - r, cy - r, cx + r, cy + r, r, color);
    }

    // ---------- Animation ----------

    public static void beginFrame() {
        long now = System.nanoTime();
        frameDelta = Math.min(0.1f, (now - lastFrame) / 1_000_000_000f);
        lastFrame = now;
    }

    /** Bewegt einen Wert weich zum Ziel (0..1). */
    public static float anim(String key, float target) {
        float v = ANIM.getOrDefault(key, target);
        float speed = 12f * frameDelta;
        v += (target - v) * Math.min(1f, speed);
        if (Math.abs(target - v) < 0.002f) v = target;
        ANIM.put(key, v);
        return v;
    }

    public static int lerpColor(int a, int b, float t) {
        int aa = (a >>> 24), ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24), br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    public static int alpha(int color, float a) {
        int al = Math.round((color >>> 24) * Math.max(0, Math.min(1, a)));
        return (al << 24) | (color & 0xFFFFFF);
    }
}
