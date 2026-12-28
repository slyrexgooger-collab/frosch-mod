package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** The building blocks of all apps: lists in boxes, switches, bars, bubbles. x1 and x2 are the edges of the app that is drawn. */
final class Kit {
    static final float TITLE = 14, HEAD = 7.5f, TEXT = 7, SUB = 6, TINY = 5;
    static final float ROW = 21, PAD = 8, NAV = 20;

    static float x1, x2;

    private Kit() {
    }

    // ---------- texts ----------

    static void text(String s, float x, float y, int color) {
        Gfx.text(false, TEXT, s, x, y, color);
    }

    static void bold(String s, float x, float y, int color) {
        Gfx.text(true, TEXT, s, x, y, color);
    }

    static void sub(String s, float x, float y, int color) {
        Gfx.text(false, SUB, s, x, y, color);
    }

    static void right(boolean bold, float size, String s, float x, float y, int color) {
        Gfx.text(bold, size, s, x - Gfx.measure(bold, size, s), y, color);
    }

    static float width(String s) {
        return Gfx.measure(false, TEXT, s);
    }

    /** Text over several lines around the middle. Returns the y below it. */
    static float centered(String s, float y, float w, float size, int color) {
        for (String line : Gfx.lines(s, w, size)) {
            Gfx.centered(false, size, line, (x1 + x2) / 2, y, color);
            y += size + 2.5f;
        }
        return y;
    }

    /** Small gray words above or below a box. */
    static float note(String s, float y) {
        for (String line : Gfx.lines(s, x2 - x1 - 2 * PAD - 12, SUB)) {
            sub(line, x1 + PAD + 6, y, Style.MUTED);
            y += 8;
        }
        return y;
    }

    static float heading(String s, float y) {
        Gfx.text(true, SUB, s, x1 + PAD + 6, y, Style.MUTED);
        return y + 10;
    }

    /** The big title at the top of an app. */
    static float title(String s, float y) {
        Gfx.text(true, TITLE, s, x1 + PAD + 2, y, Style.TEXT);
        return y + 21;
    }

    // ---------- bars ----------

    /** The bar at the top: a way back on the left, a title in the middle, and one or two icons on the right. Returns the y below it. */
    static float bar(float y, String back, Runnable goBack, String title, Object... icons) {
        Gfx.fill(x1, y - PhoneScreen.BAR, x2, y + NAV, Style.BAR);
        Gfx.fill(x1, y + NAV - Gfx.pixel(), x2, y + NAV, Style.LINE);
        float left = x1 + 5, right = x2 - 5;
        for (int i = icons.length - 2; i >= 0; i -= 2) {
            icon((Icon) icons[i], right - 8, y + 9, 11, Style.TINT, (Runnable) icons[i + 1]);
            right -= 18;
        }
        if (back != null) {
            float w = 9 + Gfx.measure(false, TEXT, back);
            boolean over = Ui.over(left - 3, y, left + w + 3, y + NAV);
            int c = over ? Gfx.lerpColor(Style.TINT, Style.TEXT, 0.35f) : Style.TINT;
            Icon.BACK.draw(left + 3, y + 9, 10, c);
            text(back, left + 9, y + 5.5f, c);
            Ui.hit(left - 5, y, left + w + 3, y + NAV, goBack);
            left += w;
        }
        float room = 2 * Math.min((x1 + x2) / 2 - left, right - (x1 + x2) / 2) - 4;
        if (title != null) Gfx.centered(true, TEXT, Gfx.clip(title, room, true, TEXT), (x1 + x2) / 2, y + 5.5f, Style.TEXT);
        return y + NAV;
    }

    /** An icon that can be clicked. */
    static void icon(Icon icon, float cx, float cy, float size, int color, Runnable action) {
        float r = Math.max(8, size * 0.75f);
        boolean over = action != null && Ui.over(cx - r, cy - r, cx + r, cy + r);
        float a = Anim.on(Anim.id("kitIcon" + icon + (int) cx, (int) cy), over);
        icon.draw(cx, cy, size, Gfx.lerpColor(color, Style.TEXT, 0.35f * a));
        if (action != null) Ui.hit(cx - r, cy - r, cx + r, cy + r, action);
    }

    /** The tabs at the bottom of an app. */
    static void tabs(float bottom, String id, Icon[] icons, String[] names, int[] badges, int open, IntConsumer set) {
        float y = bottom - 22, w = (x2 - x1) / names.length;
        Gfx.fill(x1, y, x2, bottom + PhoneScreen.FOOT, Style.BAR);
        Gfx.fill(x1, y, x2, y + Gfx.pixel(), Style.LINE);
        for (int i = 0; i < names.length; i++) {
            int tab = i;
            float cx = x1 + w * (i + 0.5f), on = Anim.to(Anim.id("tab" + id, i), i == open ? 1 : 0, 18);
            int c = Gfx.lerpColor(Style.MUTED, Style.TINT, on);
            icons[i].draw(cx, y + 8, 11 + on, c);
            Gfx.centered(false, TINY, names[i], cx, y + 15.5f, c);
            if (badges != null && badges[i] > 0) badge(cx + 7, y + 4, badges[i]);
            Ui.hit(cx - w / 2, y, cx + w / 2, bottom + 4, () -> set.accept(tab));
        }
    }

    static void badge(float cx, float cy, int n) {
        String s = n > 99 ? "99+" : String.valueOf(n);
        float w = Math.max(9, Gfx.measure(true, TINY, s) + 5);
        Gfx.pill(cx - w / 2, cy - 4.5f, cx + w / 2, cy + 4.5f, Style.RED);
        Gfx.centered(true, TINY, s, cx, cy - 2.6f, 0xFFFFFFFF);
    }

    // ---------- things to click ----------

    static void button(float x1, float y1, float x2, float y2, String label, int color, int text, Runnable action) {
        boolean over = Ui.over(x1, y1, x2, y2), down = Ui.pressed(x1, y1, x2, y2);
        float a = Anim.on(Anim.id("kitButton" + label, (int) y1), over);
        Gfx.push();
        if (down) Gfx.zoom(0.97f, (x1 + x2) / 2, (y1 + y2) / 2);
        Gfx.round(x1, y1, x2, y2, Math.min(9, (y2 - y1) / 2), Gfx.lerpColor(color, Style.on(text) == 0xFFFFFFFF ? 0xFF000000 : 0xFFFFFFFF, 0.12f * a));
        Gfx.centered(true, TEXT, Gfx.clip(label, x2 - x1 - 6, true, TEXT), (x1 + x2) / 2, (y1 + y2) / 2 - 3.6f, text);
        Gfx.pop();
        Ui.hit(x1, y1, x2, y2, action);
    }

    /** The important button over the full width. Returns the y below it. */
    static float big(float y, String label, Runnable action) {
        button(x1 + PAD, y, x2 - PAD, y + 22, label, Style.TINT, Style.on(Style.TINT), action);
        return y + 28;
    }

    /** A round button with an icon, like in a call. */
    static void round(float cx, float cy, float r, Icon icon, int color, int ink, String label, Runnable action) {
        // its name can be clicked, too
        float low = cy + r + (label == null || label.isEmpty() ? 0 : 10);
        boolean over = Ui.over(cx - r, cy - r, cx + r, low), down = Ui.pressed(cx - r, cy - r, cx + r, low);
        float a = Anim.on(Anim.id("kitRound" + icon + label, (int) cx), over);
        Gfx.push();
        if (down) Gfx.zoom(0.94f, cx, cy);
        Gfx.circle(cx, cy, r, Gfx.lerpColor(color, 0xFF000000 | 0xFFFFFF & ink, 0.13f * a));
        icon.draw(cx, cy, r * 1.05f, ink);
        Gfx.pop();
        if (label != null && !label.isEmpty()) Gfx.centered(false, TINY + 0.3f, label, cx, cy + r + 3, 0xD0FFFFFF);
        if (action != null) Ui.hit(cx - r, cy - r, cx + r, low, action);
    }

    static void toggleAt(long id, float x, float y, boolean on) {
        float a = Anim.to(id, on ? 1 : 0, 16);
        Gfx.pill(x, y, x + 20, y + 12, Gfx.lerpColor(Style.light ? 0xFFE1E1E6 : 0xFF39393D, Style.GREEN, a));
        Gfx.circle(x + 6 + 8 * a, y + 6, 5, 0xFFFFFFFF);
    }

    /** Pick one of a few words next to each other. */
    static float segments(String id, float y, String[] names, int open, IntConsumer set) {
        float a = x1 + PAD, w = (x2 - x1 - 2 * PAD) / names.length, at = Anim.to("segments" + id, open, 18);
        Gfx.round(a, y, x2 - PAD, y + 16, 6, Style.FIELD);
        Gfx.round(a + at * w + 1, y + 1, a + (at + 1) * w - 1, y + 15, 5, Style.light ? 0xFFFFFFFF : 0xFF636366);
        for (int i = 0; i < names.length; i++) {
            int n = i;
            Gfx.centered(i == open, SUB, Gfx.clip(names[i], w - 4, i == open, SUB), a + w * (i + 0.5f), y + 4.8f, Style.TEXT);
            Ui.hit(a + w * i, y, a + w * (i + 1), y + 16, () -> set.accept(n));
        }
        return y + 23;
    }

    static float field(TextField f, float y) {
        Gfx.round(x1 + PAD, y, x2 - PAD, y + TextField.HEIGHT, 7, Style.FIELD);
        // fields with an icon keep their own distance to the edge
        int in = f.hasIcon() ? 0 : 6;
        f.draw(x1 + PAD + in, y, x2 - x1 - 2 * PAD - in);
        return y + TextField.HEIGHT + 7;
    }

    /** Friendly words when a list is empty. */
    static float empty(Icon icon, String title, String text, float y) {
        float cx = (x1 + x2) / 2;
        icon.draw(cx, y + 14, 24, Style.FAINT);
        Gfx.centered(true, HEAD, title, cx, y + 34, Style.TEXT);
        return centered(text, y + 46, x2 - x1 - 34, SUB, Style.MUTED) + 8;
    }

    // ---------- lists ----------

    private static final Map<String, float[]> SIZES = new HashMap<>();

    /** Rows in a box with round corners. The box is as big as it was in the last picture. */
    static final class Group {
        private final String id;
        private final float top, a, b;
        private final int count;
        private float y;
        private int n;

        Group(String id, float y) {
            this.id = id;
            top = this.y = y;
            a = x1 + PAD;
            b = x2 - PAD;
            float[] size = SIZES.get(id);
            count = size == null ? 0 : (int) size[1];
            if (size != null && size[0] > 0) Gfx.round(a, y, b, y + size[0], 9, Style.CARD);
        }

        /** The ground of the next row. False when it cannot be seen. */
        private boolean row(float h, float inset, Runnable action) {
            boolean seen = Ui.visible(y, y + h);
            if (seen) {
                if (action != null && Ui.pressed(a, y, b, y + h)) Gfx.round(a, y, b, y + h, n == 0 ? 9 : 0, n == count - 1 ? 9 : 0, Style.PRESSED, Style.PRESSED);
                else if (action != null && Ui.over(a, y, b, y + h)) Gfx.round(a, y, b, y + h, n == 0 ? 9 : 0, n == count - 1 ? 9 : 0, Gfx.alpha(Style.PRESSED, 0.35f), Gfx.alpha(Style.PRESSED, 0.35f));
                if (n > 0) Gfx.fill(a + inset, y, b, y + Gfx.pixel(), Style.LINE);
            }
            if (action != null) Ui.hit(a, y, b, y + h, action);
            n++;
            y += h;
            return seen;
        }

        /** A colored square with an icon, a word, a value and an arrow. */
        Group link(Icon icon, int color, String label, String value, Runnable action) {
            float inset = icon == null ? 8 : 26, at = y;
            if (!row(ROW, inset, action)) return this;
            if (icon != null) {
                Gfx.round(a + 6, at + 3.5f, a + 20, at + 17.5f, 3.8f, color);
                icon.draw(a + 13, at + 10.5f, 9, 0xFFFFFFFF);
            }
            float end = b - 7;
            if (action != null) {
                Icon.NEXT.draw(b - 8, at + 10.5f, 7, Style.FAINT);
                end -= 7;
            }
            float lw = Math.min(width(label), end - a - inset);
            if (value != null && !value.isEmpty()) right(false, TEXT, Gfx.clip(value, end - a - inset - lw - 5, false, TEXT), end, at + 6.8f, Style.MUTED);
            text(Gfx.clip(label, end - a - inset, false, TEXT), a + inset, at + 6.8f, Style.TEXT);
            return this;
        }

        /** A word in the middle that does something, for example in red. */
        Group action(String label, int color, Runnable action) {
            float at = y;
            if (row(ROW, 8, action)) Gfx.centered(false, TEXT, label, (a + b) / 2, at + 6.8f, color);
            return this;
        }

        Group toggle(Icon icon, int color, String label, boolean on, Consumer<Boolean> set) {
            float inset = icon == null ? 8 : 26, at = y;
            if (!row(ROW, inset, () -> set.accept(!on))) return this;
            if (icon != null) {
                Gfx.round(a + 6, at + 3.5f, a + 20, at + 17.5f, 3.8f, color);
                icon.draw(a + 13, at + 10.5f, 9, 0xFFFFFFFF);
            }
            text(Gfx.clip(label, b - a - inset - 32, false, TEXT), a + inset, at + 6.8f, Style.TEXT);
            toggleAt(Anim.id("toggle" + id, n), b - 27, at + 4.5f, on);
            return this;
        }

        /** Goes through some words: a click takes the next one, the arrows go to both sides. */
        Group choice(String label, String[] names, int i, IntConsumer set) {
            int now = Math.floorMod(i, names.length);
            float at = y;
            if (!row(ROW, 8, () -> set.accept((now + 1) % names.length))) return this;
            text(label, a + 8, at + 6.8f, Style.TEXT);
            float w = Gfx.measure(false, TEXT, names[now]), end = b - 16;
            right(false, TEXT, names[now], end, at + 6.8f, Style.MUTED);
            Icon.NEXT.draw(b - 9, at + 10.5f, 8, Style.TINT);
            Icon.BACK.draw(end - w - 7, at + 10.5f, 8, Style.TINT);
            Ui.hit(end - w - 14, at, end - w / 2, at + ROW, () -> set.accept((now + names.length - 1) % names.length));
            return this;
        }

        Group slider(Icon icon, String label, int value, int min, int max, String unit, IntConsumer set) {
            float at = y;
            if (!row(29, 8, null)) return this;
            float from = a + 8;
            if (icon != null) {
                icon.draw(a + 13, at + 20, 9, Style.MUTED);
                from += 14;
            }
            sub(label, a + 8, at + 5, Style.MUTED);
            right(false, SUB, value + unit, b - 8, at + 5, Style.MUTED);
            Kit.slider(from, b - 9, at + 20, (value - min) / (float) (max - min), v -> set.accept(min + Math.round(v * (max - min))));
            return this;
        }

        Group field(TextField f) {
            float at = y;
            if (row(ROW, 8, null)) f.draw(a + 6, at + 1.5f, b - a - 8);
            return this;
        }

        /** Somebody with a face. sub may be empty; icons and what they do come in pairs. */
        Group person(String who, String name, String sub, boolean here, Runnable action, Object... icons) {
            float at = y;
            if (!row(27, 31, action)) return this;
            People.avatar(who, a + 17, at + 13.5f, 9.5f);
            if (here) {
                Gfx.circle(a + 24, at + 20.5f, 3.6f, Style.CARD);
                Gfx.circle(a + 24, at + 20.5f, 2.5f, Style.GREEN);
            }
            float end = b - 7;
            for (int i = icons.length - 3; i >= 0; i -= 3) {
                icon((Icon) icons[i], end - 7, at + 13.5f, 12, (Integer) icons[i + 1], (Runnable) icons[i + 2]);
                end -= 20;
            }
            boolean two = sub != null && !sub.isEmpty();
            Gfx.text(true, TEXT, Gfx.clip(name, end - a - 34, true, TEXT), a + 32, at + (two ? 5.5f : 9.8f), Style.TEXT);
            if (two) Kit.sub(Gfx.clip(sub, end - a - 34, false, SUB), a + 32, at + 15, Style.MUTED);
            return this;
        }

        /** Room for something of its own. */
        Group own(float h, Runnable action, Consumer<float[]> painter) {
            float at = y;
            if (row(h, 8, action)) painter.accept(new float[]{a, at, b, at + h});
            return this;
        }

        float end() {
            SIZES.put(id, new float[]{y - top, n});
            return y + 11;
        }
    }

    /** A line with a knob; value goes from 0 to 1. */
    static void slider(float a, float b, float cy, float value, Consumer<Float> set) {
        float v = Anim.clamp(value), at = a + (b - a) * v;
        Gfx.pill(a, cy - 1.5f, b, cy + 1.5f, Style.light ? 0xFFD8D8DD : 0xFF3A3A3D);
        Gfx.pill(a, cy - 1.5f, at, cy + 1.5f, Style.TINT);
        Gfx.shadow(at - 5, cy - 4, at + 5, cy + 6, 5, 3, 0x40000000);
        Gfx.circle(at, cy, 5, 0xFFFFFFFF);
        Ui.hitDrag(a - 6, cy - 7, b + 6, cy + 7, (x, y) -> set.accept(Anim.clamp((x - a) / (b - a))));
    }

    /** A choice on the sheet that comes up from below. */
    record Option(Icon icon, String label, int color, Runnable action) {
        Option(Icon icon, String label, Runnable action) {
            this(icon, label, 0, action);
        }
    }

    static List<Option> sure(String label, Runnable action) {
        return List.of(new Option(Icon.TRASH, label, Style.RED, action));
    }
}
