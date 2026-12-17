package de.ringsmp.frosch.ui;

import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;

/**
 * Immediate-mode widgets for the Frosch menu. Every frame the page draws its widgets and
 * registers click areas; a click runs the first area under the mouse.
 */
public final class Ui {
    public static final int ROW = 20;
    public static final int ROW_GAP = 3;

    private record Hit(int x1, int y1, int x2, int y2, Runnable action, boolean sound) {
        boolean contains(double x, double y) {
            return x >= x1 && x < x2 && y >= y1 && y < y2;
        }
    }

    private static final List<Hit> HITS = new ArrayList<>();
    public static int mx, my;
    public static double clickX, clickY;
    private static int clipY1 = -1, clipY2 = -1;
    /** Called while the mouse is dragged after a click on a slider. */
    private static DoubleConsumer drag;
    private static String tooltip;

    private Ui() {
    }

    public static void begin(int mouseX, int mouseY) {
        HITS.clear();
        mx = mouseX;
        my = mouseY;
        clipY1 = clipY2 = -1;
        tooltip = null;
    }

    // ---------- clipping ----------

    public static void clip(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
        g.enableScissor(x1, y1, x2, y2);
        clipY1 = y1;
        clipY2 = y2;
    }

    public static void unclip(GuiGraphicsExtractor g) {
        g.disableScissor();
        clipY1 = clipY2 = -1;
    }

    public static boolean inClip(int y) {
        return clipY1 < 0 || (y >= clipY1 && y < clipY2);
    }

    /** True when a box is at least partly inside the clip area. */
    public static boolean visible(int y1, int y2) {
        return clipY1 < 0 || (y2 > clipY1 && y1 < clipY2);
    }

    public static boolean over(int x1, int y1, int x2, int y2) {
        return mx >= x1 && mx < x2 && my >= y1 && my < y2 && inClip(my);
    }

    // ---------- click areas ----------

    public static void hit(int x1, int y1, int x2, int y2, Runnable action) {
        add(false, x1, y1, x2, y2, action, true);
    }

    /** A click area that wins over areas registered before (small buttons inside rows). */
    public static void hitFront(int x1, int y1, int x2, int y2, Runnable action) {
        add(true, x1, y1, x2, y2, action, true);
    }

    public static void hitSilent(int x1, int y1, int x2, int y2, Runnable action) {
        add(false, x1, y1, x2, y2, action, false);
    }

    private static void add(boolean front, int x1, int y1, int x2, int y2, Runnable action, boolean sound) {
        if (clipY1 >= 0) {
            y1 = Math.max(y1, clipY1);
            y2 = Math.min(y2, clipY2);
            if (y1 >= y2) return;
        }
        Hit h = new Hit(x1, y1, x2, y2, action, sound);
        if (front) HITS.add(0, h);
        else HITS.add(h);
    }

    /** Runs the click area under the mouse. */
    public static boolean click(double x, double y) {
        clickX = x;
        clickY = y;
        for (Hit h : List.copyOf(HITS)) {
            if (h.contains(x, y)) {
                if (h.sound()) sound();
                h.action().run();
                return true;
            }
        }
        return false;
    }

    public static boolean dragTo(double x) {
        if (drag == null) return false;
        drag.accept(x);
        return true;
    }

    public static void release() {
        if (drag != null) FroschConfig.save();
        drag = null;
    }

    public static void sound() {
        if (!FroschConfig.get().uiSounds) return;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 0.22f));
    }

    public static void tooltip(String text) {
        tooltip = text;
    }

    public static void renderTooltip(GuiGraphicsExtractor g, int screenW) {
        if (tooltip == null || tooltip.isEmpty()) return;
        int w = Math.min(220, Gfx.width(tooltip) + 12);
        int h = Gfx.wrapHeight(tooltip, w - 12) + 8;
        int x = Math.min(mx + 10, screenW - w - 4);
        int y = my + 12;
        Gfx.round(g, x, y, x + w, y + h, 5, 0xF0080D0A);
        Gfx.outline(g, x, y, x + w, y + h, 5, Gfx.alpha(Gfx.ACCENT, 0.5f));
        Gfx.wrap(g, tooltip, x + 6, y + 4, w - 12, Gfx.TEXT);
    }

    // ---------- layout pieces ----------

    /** Small accent heading with a line. Returns the y below it. */
    public static int section(GuiGraphicsExtractor g, int x, int y, int w, String title) {
        String t = title.toUpperCase(Locale.ROOT);
        Gfx.smallBold(g, t, x + 1, y + 3, Gfx.ACCENT);
        int tw = Gfx.smallBoldWidth(t);
        g.fill(x + tw + 8, y + 6, x + w, y + 7, Gfx.STROKE_SOFT);
        return y + 15;
    }

    /** A section heading with a clickable link on the right ("All packs ›"). */
    public static int sectionLink(GuiGraphicsExtractor g, int x, int y, int w, String title, String link, Runnable action) {
        int lw = Gfx.smallWidth(link);
        String t = title.toUpperCase(Locale.ROOT);
        Gfx.smallBold(g, t, x + 1, y + 3, Gfx.ACCENT);
        int tw = Gfx.smallBoldWidth(t);
        g.fill(x + tw + 8, y + 6, x + w - lw - 8, y + 7, Gfx.STROKE_SOFT);
        boolean hover = over(x + w - lw - 4, y, x + w, y + 11);
        Gfx.small(g, link, x + w - lw, y + 3, hover ? Gfx.ACCENT : Gfx.MUTED);
        hit(x + w - lw - 4, y, x + w, y + 11, action);
        return y + 15;
    }

    public static void card(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
        Gfx.glass(g, x1, y1, x2, y2, 8, Gfx.CARD, Gfx.STROKE_SOFT);
    }

    /** Background of a settings row (lights up under the mouse). */
    public static boolean row(GuiGraphicsExtractor g, int x, int y, int w) {
        boolean hover = over(x, y, x + w, y + ROW);
        float a = Gfx.anim("row:" + x + "," + y, hover ? 1f : 0f, 18f);
        Gfx.round(g, x, y, x + w, y + ROW, 6, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
        Gfx.outline(g, x, y, x + w, y + ROW, 6, Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.STROKE, a * 0.6f));
        return hover;
    }

    /** Draws an animated on/off switch (22 x 12). */
    public static void switchAt(GuiGraphicsExtractor g, int x, int y, boolean on, String key) {
        float a = Gfx.anim("sw:" + key, on ? 1f : 0f, 16f);
        Gfx.pill(g, x, y, x + 22, y + 12, Gfx.lerpColor(0x40FFFFFF, Gfx.ACCENT, a));
        int kx = Math.round(x + 6 + 10 * a);
        Gfx.circle(g, kx, y + 6, 4, 0xFFFFFFFF);
    }

    public static int toggle(GuiGraphicsExtractor g, int x, int y, int w, String label, boolean value, Consumer<Boolean> set) {
        row(g, x, y, w);
        Gfx.text(g, Gfx.clip(label, w - 44), x + 9, y + 6, Gfx.TEXT);
        switchAt(g, x + w - 30, y + 4, value, label + x);
        hit(x, y, x + w, y + ROW, () -> {
            set.accept(!value);
            FroschConfig.save();
        });
        return y + ROW + ROW_GAP;
    }

    public static int cycle(GuiGraphicsExtractor g, int x, int y, int w, String label, String value, Runnable next) {
        row(g, x, y, w);
        Gfx.text(g, Gfx.clip(label, w / 2 - 10), x + 9, y + 6, Gfx.TEXT);
        int bw = Math.min(w / 2, Math.max(64, Gfx.width(value) + 24));
        int bx = x + w - bw - 4;
        boolean hover = over(x, y, x + w, y + ROW);
        Gfx.pill(g, bx, y + 3, bx + bw, y + 17, hover ? Gfx.ACCENT_BG : 0x28FFFFFF);
        Gfx.text(g, Gfx.clip(value, bw - 22), bx + 8, y + 6, hover ? Gfx.ACCENT : Gfx.TEXT);
        Gfx.text(g, "›", bx + bw - 10, y + 6, hover ? Gfx.ACCENT : Gfx.DIM);
        hit(x, y, x + w, y + ROW, () -> {
            next.run();
            FroschConfig.save();
        });
        return y + ROW + ROW_GAP;
    }

    public static int stepper(GuiGraphicsExtractor g, int x, int y, int w, String label, int value, int min, int max, IntConsumer set) {
        row(g, x, y, w);
        Gfx.text(g, Gfx.clip(label, w - 84), x + 9, y + 6, Gfx.TEXT);
        int bx = x + w - 70;
        circleButton(g, bx, y + 3, 14, "−", () -> {
            set.accept(Math.max(min, value - 1));
            FroschConfig.save();
        });
        String v = String.valueOf(value);
        Gfx.bold(g, v, bx + 35 - Gfx.widthBold(v) / 2, y + 6, Gfx.ACCENT);
        circleButton(g, bx + 52, y + 3, 14, "+", () -> {
            set.accept(Math.min(max, value + 1));
            FroschConfig.save();
        });
        return y + ROW + ROW_GAP;
    }

    /** 0-100 % slider. Click or drag. */
    public static int slider(GuiGraphicsExtractor g, int x, int y, int w, String label, int value, IntConsumer set) {
        return slider(g, x, y, w, label, value, 0, 100, 5, " %", set);
    }

    public static int slider(GuiGraphicsExtractor g, int x, int y, int w, String label, int value, int min, int max, int step,
                             String unit, IntConsumer set) {
        row(g, x, y, w);
        Gfx.text(g, Gfx.clip(label, Math.min(130, w / 3) - 14), x + 9, y + 6, Gfx.TEXT);
        int lw = Math.min(130, w / 3);
        int bx = x + lw;
        int bw = w - lw - 56;
        float t = (value - min) / (float) Math.max(1, max - min);
        float a = Gfx.anim("sl:" + label + x, t, 20f);
        Gfx.pill(g, bx, y + 8, bx + bw, y + 12, 0x38FFFFFF);
        Gfx.pill(g, bx, y + 8, bx + Math.max(4, Math.round(bw * a)), y + 12, Gfx.ACCENT);
        boolean hover = over(bx - 6, y, bx + bw + 6, y + ROW);
        Gfx.circle(g, bx + Math.round(bw * a), y + 10, hover ? 6 : 5, 0xFFFFFFFF);
        String v = value + unit;
        Gfx.text(g, v, x + w - 9 - Gfx.width(v), y + 6, Gfx.MUTED);
        DoubleConsumer apply = px -> {
            double f = Math.max(0, Math.min(1, (px - bx) / bw));
            int raw = (int) Math.round(min + f * (max - min));
            int stepped = Math.max(min, Math.min(max, Math.round(raw / (float) step) * step));
            set.accept(stepped);
        };
        hitFront(bx - 6, y, bx + bw + 6, y + ROW, () -> {
            apply.accept(clickX);
            drag = apply;
            FroschConfig.save();
        });
        return y + ROW + ROW_GAP;
    }

    /** Color dots. Returns the y below. */
    public static int swatches(GuiGraphicsExtractor g, int x, int y, int w, String label, int selected, int[] colors, IntConsumer set) {
        row(g, x, y, w);
        int n = Math.max(1, colors.length);
        // dots shrink when space is short; the label hides (and becomes a tooltip) last
        int step = Math.min(15, (w - Gfx.width(label) - 24) / n);
        boolean showLabel = step >= 12;
        if (!showLabel) step = Math.max(8, Math.min(15, (w - 10) / n));
        int r = step >= 14 ? 6 : step >= 11 ? 5 : 4;
        if (showLabel) Gfx.text(g, label, x + 9, y + 6, Gfx.TEXT);
        else if (over(x, y, x + w, y + ROW)) tooltip(label);
        int total = colors.length * step;
        int sx = showLabel ? x + w - total - 5 : x + (w - total) / 2;
        for (int col : colors) {
            boolean sel = (col & 0xFFFFFF) == (selected & 0xFFFFFF);
            boolean hover = over(sx, y + 3, sx + step - 1, y + 17);
            int cx = sx + step / 2;
            Gfx.circle(g, cx, y + 10, r, sel ? 0xFFFFFFFF : hover ? 0x90FFFFFF : 0x30FFFFFF);
            Gfx.circle(g, cx, y + 10, r - 2, 0xFF000000 | col);
            hitFront(sx, y + 3, sx + step - 1, y + 17, () -> {
                set.accept(col);
                FroschConfig.save();
            });
            sx += step;
        }
        return y + ROW + ROW_GAP;
    }

    /** Pill-shaped tab. Returns the x after it. */
    public static int chip(GuiGraphicsExtractor g, int x, int y, String label, boolean active, Runnable action) {
        int w = Gfx.width(label) + 16;
        boolean hover = over(x, y, x + w, y + 16);
        Gfx.pill(g, x, y, x + w, y + 16, active ? Gfx.ACCENT : hover ? Gfx.CARD_HOVER : Gfx.CARD);
        Gfx.text(g, label, x + 8, y + 4, active ? Gfx.ON_ACCENT : Gfx.TEXT);
        hit(x, y, x + w, y + 16, action);
        return x + w + 5;
    }

    public static void button(GuiGraphicsExtractor g, int x, int y, int w, int h, String label, Runnable action) {
        boolean hover = over(x, y, x + w, y + h);
        float a = Gfx.anim("btn:" + x + "," + y, hover ? 1f : 0f, 18f);
        Gfx.round(g, x, y, x + w, y + h, 6, Gfx.lerpColor(0x2CFFFFFF, 0x4CFFFFFF, a));
        Gfx.outline(g, x, y, x + w, y + h, 6, Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.alpha(Gfx.ACCENT, 0.6f), a));
        Gfx.textCentered(g, Gfx.clip(label, w - 8), x + w / 2, y + (h - 8) / 2 + 1, Gfx.TEXT);
        hitFront(x, y, x + w, y + h, action);
    }

    public static void primary(GuiGraphicsExtractor g, int x, int y, int w, int h, String label, Runnable action) {
        boolean hover = over(x, y, x + w, y + h);
        float a = Gfx.anim("pbtn:" + x + "," + y, hover ? 1f : 0f, 18f);
        Gfx.round(g, x, y, x + w, y + h, 6, Gfx.lerpColor(Gfx.alpha(Gfx.ACCENT, 0.88f), 0xFF000000 | Gfx.mix(Gfx.ACCENT, 0xFFFFFF, 0.25f), a));
        String l = Gfx.clip(label, w - 8);
        Gfx.bold(g, l, x + w / 2 - Gfx.widthBold(l) / 2, y + (h - 8) / 2 + 1, Gfx.ON_ACCENT);
        hitFront(x, y, x + w, y + h, action);
    }

    /** A button that looks pressed while busy and ignores clicks. */
    public static void busyButton(GuiGraphicsExtractor g, int x, int y, int w, int h, String label, double progress) {
        Gfx.round(g, x, y, x + w, y + h, 6, 0x30FFFFFF);
        if (progress >= 0) {
            Gfx.round(g, x, y, x + Math.max(6, (int) Math.round(w * Math.min(1, progress))), y + h, 6, Gfx.alpha(Gfx.ACCENT, 0.55f));
        }
        Gfx.textCentered(g, Gfx.clip(label, w - 8), x + w / 2, y + (h - 8) / 2 + 1, Gfx.TEXT);
    }

    public static void circleButton(GuiGraphicsExtractor g, int x, int y, int size, String label, Runnable action) {
        boolean hover = over(x, y, x + size, y + size);
        Gfx.circle(g, x + size / 2, y + size / 2, size / 2, hover ? Gfx.ACCENT_BG : 0x28FFFFFF);
        Gfx.textCentered(g, label, x + size / 2, y + size / 2 - 4, hover ? Gfx.ACCENT : Gfx.TEXT);
        hitFront(x, y, x + size, y + size, action);
    }

    /** Small "×" that removes something. */
    public static void removeX(GuiGraphicsExtractor g, int x, int y, Runnable action) {
        boolean hover = over(x - 3, y - 3, x + 9, y + 10);
        Gfx.text(g, "×", x, y, hover ? Gfx.RED : Gfx.DIM);
        hitFront(x - 3, y - 3, x + 9, y + 10, action);
    }

    /** Frame for a text box; positions the box inside it. */
    public static void field(GuiGraphicsExtractor g, EditBox b, int x, int y, int w) {
        if (b == null) return;
        boolean visible = clipY1 < 0 || (y >= clipY1 && y + 18 <= clipY2);
        b.visible = visible;
        b.setX(x + 8);
        b.setY(y + 5);
        b.setWidth(w - 16);
        b.setHeight(10);
        if (!visible) return;
        Gfx.round(g, x, y, x + w, y + 18, 6, 0x50000000);
        Gfx.outline(g, x, y, x + w, y + 18, 6, b.isFocused() ? Gfx.alpha(Gfx.ACCENT, 0.85f) : Gfx.STROKE);
    }

    public static void scrollbar(GuiGraphicsExtractor g, int x, int y1, int y2, int scroll, int max) {
        if (max <= 0) return;
        int track = y2 - y1;
        int bar = Math.max(18, track * track / (track + max));
        int by = y1 + (track - bar) * scroll / max;
        Gfx.pill(g, x, by, x + 3, by + bar, 0x60FFFFFF);
    }

    /** A thin progress bar. */
    public static void progress(GuiGraphicsExtractor g, int x, int y, int w, double value) {
        Gfx.pill(g, x, y, x + w, y + 4, 0x30FFFFFF);
        if (value > 0) Gfx.pill(g, x, y, x + Math.max(4, (int) Math.round(w * Math.min(1, value))), y + 4, Gfx.ACCENT);
    }
}
