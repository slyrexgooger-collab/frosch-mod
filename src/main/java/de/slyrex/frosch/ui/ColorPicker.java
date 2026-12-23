package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;

import java.util.Locale;
import java.util.function.IntConsumer;

/** Popup with a color field, a hue bar and a hex code. */
final class ColorPicker implements Ui.Popup {
    static final int WIDTH = 136;
    private static final int FIELD_H = 74;

    private float hue, sat, val;
    private final IntConsumer set;
    private final TextField hex = new TextField("Hex code", 7, this::typed).only(c -> c == '#' || Character.digit(c, 16) >= 0);

    ColorPicker(int rgb, IntConsumer set) {
        this.set = set;
        from(rgb);
        hex.set(code(rgb));
    }

    private static String code(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }

    private void from(int rgb) {
        float[] f = java.awt.Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
        if (f[1] > 0 && f[2] > 0) hue = f[0];
        sat = f[1];
        val = f[2];
    }

    private void typed(String s) {
        String h = s.replace("#", "");
        if (h.length() != 6) return;
        int rgb = Integer.parseInt(h, 16);
        from(rgb);
        set.accept(rgb);
        FroschConfig.save();
    }

    private void moved() {
        int rgb = Gfx.hsv(hue, sat, val);
        hex.set(code(rgb));
        set.accept(rgb);
    }

    @Override
    public int width() {
        return WIDTH;
    }

    @Override
    public int height() {
        return FIELD_H + 52;
    }

    @Override
    public void draw(int x, int y) {
        int l = x + 8, t = y + 8, r = x + WIDTH - 8, b = t + FIELD_H, full = 0xFF000000 | Gfx.hsv(hue, 1, 1);
        Gfx.fillSideways(l, t, r, b, 0xFFFFFFFF, full);
        Gfx.fill(l, t, r, b, 0x00000000, 0xFF000000);
        float px = l + (r - l) * sat, py = t + (b - t) * (1 - val);
        Gfx.circle(px, py, 4.5f, 0xFFFFFFFF);
        Gfx.circle(px, py, 3.2f, 0xFF000000 | Gfx.hsv(hue, sat, val));
        Ui.hitDrag(l - 2, t - 2, r + 2, b + 2, (mx, my) -> {
            sat = Anim.clamp((mx - l) / (r - l));
            val = 1 - Anim.clamp((my - t) / (b - t));
            moved();
        });
        int hy = b + 7;
        for (int i = 0; i < 6; i++) {
            float a = l + (r - l) * i / 6f, e = l + (r - l) * (i + 1) / 6f;
            Gfx.fillSideways(a, hy, e, hy + 6, 0xFF000000 | Gfx.hsv(i / 6f, 1, 1), 0xFF000000 | Gfx.hsv((i + 1) / 6f, 1, 1));
        }
        float hx = l + (r - l) * hue;
        Gfx.circle(hx, hy + 3, 5, 0xFFFFFFFF);
        Gfx.circle(hx, hy + 3, 3.6f, full);
        Ui.hitDrag(l - 2, hy - 3, r + 2, hy + 9, (mx, my) -> {
            hue = Math.min(0.9999f, Anim.clamp((mx - l) / (r - l)));
            moved();
        });
        hex.draw(l, hy + 13, r - l - 24);
        Gfx.round(r - 18, hy + 13, r, hy + 31, 6, 0xFF000000 | Gfx.hsv(hue, sat, val));
        Gfx.outline(r - 18, hy + 13, r, hy + 31, 6, Gfx.STROKE);
    }
}
