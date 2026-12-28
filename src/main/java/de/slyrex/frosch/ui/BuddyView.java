package de.slyrex.frosch.ui;

import de.slyrex.frosch.cosmetic.Brush;
import de.slyrex.frosch.cosmetic.BuddyLife;
import de.slyrex.frosch.cosmetic.Ink;
import de.slyrex.frosch.cosmetic.Motion;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Print;
import de.slyrex.frosch.cosmetic.Rig;
import de.slyrex.frosch.cosmetic.Sets;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;

import java.util.HashMap;
import java.util.Map;

/** Your buddy as a living model in the menu and in the HUD: it feels and does the same there as next to you. Also its speech bubble, its food and the pictures of the sets. */
public final class BuddyView {
    private static final String[] WINGS_UP = {"a...a", ".a.a.", "..b..", ".cbc."}, WINGS_DOWN = {".....", "aabaa", "..b..", ".cbc."};

    private final BuddyLife life = BuddyLife.mine();
    private final Brush brush = new Brush();
    private final Print print = new Print();
    private final Motion motion = new Motion();
    private long painted;

    /** How high it is in its own pixels. */
    public float top() {
        return life.top();
    }

    /**
     * Draws it standing on a point.
     *
     * @param pixel size of one of its pixels
     * @param yaw   0 = it looks out of the screen, above 0 to the left
     * @param rate  how many new pictures a second it may cost
     */
    public void draw(float cx, float feet, float pixel, float yaw, int rate) {
        long now = Anim.now();
        if (now - painted > 1_000_000_000L / rate) {
            painted = now;
            float t = Anim.time();
            motion.color = Gfx.ACCENT & 0xFFFFFF;
            motion.beats = t * 0.42f;
            life.paint(brush.clear(), t, motion);
            print.take(brush, yaw, 10, 0, 0, 0);
        }
        put(print, cx, feet, pixel);
    }

    private static void put(Print p, float cx, float cy, float size) {
        Gfx.picture(Ink.SHEET);
        for (int i = 0, k = 0; i < p.count; i++, k += 4) Gfx.corner(cx + p.at[k] * size, cy + p.at[k + 1] * size, p.at[k + 2], p.at[k + 3], p.color[i]);
        Gfx.picture(null);
    }

    /** It builds itself: all of its surfaces fly together one after the other. t in seconds, after 5.8 it is gone. */
    void build(float cx, float feet, float pixel, float t) {
        draw(cx, feet, 0, 20, 30);
        java.util.Random rnd = new java.util.Random(9);
        Gfx.picture(Ink.SHEET);
        for (int i = 0, k = 0; i + 3 < print.count; i += 4) {
            float start = rnd.nextFloat() * 2.2f, dx = (rnd.nextFloat() - 0.5f) * 160, dy = -40 - rnd.nextFloat() * 40;
            float a = Anim.out((t - start) / 0.7f) * Anim.clamp((5.8f - t) / 0.3f);
            for (int j = 0; j < 4; j++, k += 4) {
                if (a > 0.01f) Gfx.corner(cx + print.at[k] * pixel + dx * (1 - a), feet + print.at[k + 1] * pixel + dy * (1 - a), print.at[k + 2], print.at[k + 3], Gfx.alpha(print.color[i + j], a));
            }
        }
        Gfx.picture(null);
    }

    // ---------- tiles ----------

    /** The picture of a buddy that stands still. */
    private static final class Still {
        final Print print = new Print();
        int style = -1;
        boolean moved;
    }

    private static final Map<String, Still> STILLS = new HashMap<>();
    private static final Brush BRUSH = new Brush();
    private static final Motion MOTION = new Motion();
    private static final Print DOLL = new Print();

    /** A kind of buddy in a square around a point. It is painted once and moves only while the mouse is on it, hover goes from 0 to 1. */
    public static void tile(Thing buddy, float cx, float cy, float size, float hover) {
        Still s = STILLS.computeIfAbsent(buddy.id(), k -> new Still());
        int style = Outfit.remembered(Slot.BUDDY, buddy.id());
        if (s.style != style || hover > 0.01f || s.moved) {
            float t = hover > 0.01f ? Anim.time() : 0.4f;
            s.style = MOTION.style = style;
            s.moved = hover > 0.01f;
            MOTION.color = Gfx.ACCENT & 0xFFFFFF;
            MOTION.beats = t * 0.42f;
            Rig.paint(buddy, BRUSH.clear(), t, MOTION);
            s.print.take(BRUSH, 20 + 26 * hover * (float) Math.sin(t * 2.4f), 10, 0, 3.5f, 0);
        }
        put(s.print, cx, cy, size * 0.053f);
    }

    /** The show of a set around a plain figure, for when there is no world. Without a set only the figure is there. */
    public static void doll(Sets.Family set, float cx, float feet, float pixel) {
        BRUSH.clear().skin(Brush.GRAIN);
        BRUSH.box(-4, 24, -4, 8, 8, 8, 0x3D6B58).box(-3, 27, 4, 2, 2, 0.05f, 0xB9F5D0).box(1, 27, 4, 2, 2, 0.05f, 0xB9F5D0);
        BRUSH.box(-4, 12, -2, 8, 12, 4, 0x2F5546).box(-8, 12, -2, 4, 12, 4, 0x3D6B58).box(4, 12, -2, 4, 12, 4, 0x3D6B58).box(-4, 0, -2, 4, 12, 4, 0x3D6B58).box(0, 0, -2, 4, 12, 4, 0x3D6B58);
        if (set != null) Sets.draw(BRUSH, Anim.time(), MOTION, set, true);
        put(DOLL.take(BRUSH, 22, 14, 0, 0, 0), cx, feet, pixel);
    }

    /** The small picture of a set in a square around a point. */
    public static void icon(Sets.Family set, float cx, float cy, float size) {
        Sets.Piece p = set.icon();
        if (p.pic() != null) {
            float k = size / Math.max(p.pic().w(), p.pic().h()) / 2, w = p.pic().w() * k, h = p.pic().h() * k, s = Brush.SHEET;
            Gfx.picture(Ink.SHEET, cx - w, cy - h, cx + w, cy + h, p.pic().u() / s, p.pic().v() / s, (p.pic().u() + p.pic().w()) / s, (p.pic().v() + p.pic().h()) / s, 0xFF000000 | p.colors()[0]);
            return;
        }
        float px = size / Math.max(p.art().length, p.art()[0].length());
        pixels(p.art(), cx - p.art()[0].length() * px / 2, cy - p.art().length * px / 2, px, p.colors());
    }

    /** Draws rows of letters as pixels: a is the first color, b the second one. */
    static void pixels(String[] rows, float x, float y, float px, int... colors) {
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length(); ) {
                char k = rows[r].charAt(c);
                int end = c + 1;
                while (end < rows[r].length() && rows[r].charAt(end) == k) end++;
                if (k != '.') Gfx.fill(x + c * px, y + r * px, x + end * px, y + (r + 1) * px, 0xFF000000 | colors[k - 'a']);
                c = end;
            }
        }
    }

    // ---------- small things ----------

    /** A fly, 5 pixels wide, that beats its wings. */
    public static void fly(float cx, float cy, float px) {
        pixels((int) (Anim.time() * 14) % 2 == 0 ? WINGS_UP : WINGS_DOWN, cx - 2.5f * px, cy - 2 * px, px, 0xD6EAF5, 0x4A5468, 0xFF6B5E);
    }

    /**
     * A speech bubble above a point (or below it) that points there and stays between left and right.
     *
     * @param show 0 to 1, how much of it is there
     */
    public static void bubble(String text, float x, float y, boolean above, float left, float right, float show) {
        if (text.isEmpty() || show <= 0) return;
        String s = Gfx.clipSmall(text, Math.min(180, right - left - 14));
        float w = Gfx.smallWidth(s) + 13, h = 15, x1 = Math.max(left, Math.min(right - w, x - w / 2)), y1 = above ? y - h - 4 : y + 4, tip = Math.max(x1 + 8, Math.min(x1 + w - 8, x));
        int fill = 0xF2000000 | Gfx.WINDOW_TOP & 0xFFFFFF;
        float old = Gfx.fade(show);
        Gfx.push();
        Gfx.zoom(0.8f + 0.2f * show, tip, y);
        Gfx.round(x1, y1, x1 + w, y1 + h, 6, fill);
        Gfx.outline(x1, y1, x1 + w, y1 + h, 6, Gfx.STROKE);
        if (above) Gfx.triangle(tip - 4, y1 + h - 0.5f, tip, y1 + h + 4, tip + 4, y1 + h - 0.5f, fill);
        else Gfx.triangle(tip - 4, y1 + 0.5f, tip + 4, y1 + 0.5f, tip, y1 - 4, fill);
        Gfx.small(s, x1 + 6.5f, y1 + 4.5f, Gfx.TEXT);
        Gfx.pop();
        Gfx.unfade(old);
    }
}
