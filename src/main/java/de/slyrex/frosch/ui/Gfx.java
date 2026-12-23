package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import de.slyrex.frosch.FroschConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything the menu and the HUD draw: shapes with smooth edges, sharp text, line icons, items.
 * Shapes, letters and icons are collected and handed to Minecraft in one piece. Call {@link #begin}
 * before and {@link #end} after drawing.
 */
public final class Gfx {
    /** Text sizes in menu units. */
    public static final float SMALL = 6.5f, BODY = 8f;

    /** Accent colors for the theme picker: name, RGB. */
    public static final String[] ACCENT_NAMES = {"Frog", "Mint", "Ice", "Ocean", "Lavender", "Pink", "Ruby", "Sunset", "Gold", "Snow"};
    public static final int[] ACCENTS = {0x4ADE80, 0x5EEAD4, 0x7DD3FC, 0x60A5FA, 0xB197FC, 0xF9A8D4, 0xFB7185, 0xFDBA74, 0xFCD34D, 0xE5E7EB};

    // Theme colors (ARGB). They follow the accent color picked in the settings.
    public static int ACCENT, ACCENT_BG, ON_ACCENT, WINDOW_TOP, WINDOW_BOTTOM, PANEL, CARD, CARD_HOVER, TEXT, MUTED, DIM, WATER, DEEP;
    public static final int STROKE = 0x26FFFFFF, STROKE_SOFT = 0x14FFFFFF, WELL = 0x4A000000;
    public static final int RED = 0xFFFF7070, GOLD = 0xFFFFD166;

    static {
        applyTheme(0x4ADE80);
    }

    private static GuiGraphicsExtractor g;
    /** Real pixels per GUI unit, and per menu unit (the menu may be drawn smaller than the GUI). */
    private static float scale = 2, unit = 2;
    private static float fade = 1;
    private static boolean glide;
    /** The picture the vertices are cut out of; null means the letters and icons of the menu. */
    private static TextureSetup picture;

    /** What waits to be handed over. */
    private static Batch.Store store = new Batch.Store();
    private static int count;
    private static float minX, minY, maxX, maxY;

    private Gfx() {
    }

    // ---------- theme ----------

    /** Derives every theme color from one accent color. */
    public static void applyTheme(int rgb) {
        rgb &= 0xFFFFFF;
        ACCENT = 0xFF000000 | rgb;
        ACCENT_BG = 0x33000000 | rgb;
        ON_ACCENT = luminance(rgb) > 0.5f ? 0xFF07120C : 0xFFFFFFFF;
        WINDOW_TOP = 0xF4000000 | mix(0x111917, rgb, 0.05f);
        WINDOW_BOTTOM = 0xF8000000 | mix(0x080D0C, rgb, 0.03f);
        PANEL = 0xFA000000 | mix(0x141D1A, rgb, 0.05f);
        CARD = 0x12000000 | mix(0xFFFFFF, rgb, 0.25f);
        CARD_HOVER = 0x22000000 | mix(0xFFFFFF, rgb, 0.35f);
        TEXT = 0xFF000000 | mix(0xF3F6F5, rgb, 0.04f);
        MUTED = 0xFF000000 | mix(0xA3AFAA, rgb, 0.12f);
        DIM = 0xFF000000 | mix(0x6C7873, rgb, 0.12f);
        WATER = 0xFF000000 | mix(0x12303A, rgb, 0.20f);
        DEEP = 0xFF000000 | mix(0x050D12, rgb, 0.05f);
    }

    public static void applyTheme() {
        applyTheme(FroschConfig.get().accent);
    }

    // ---------- frame ----------

    /** Starts drawing with the size of the normal GUI. */
    public static void begin(GuiGraphicsExtractor graphics) {
        begin(graphics, 1);
    }

    /** Starts drawing; menuScale is how much the caller scaled the pose. */
    static void begin(GuiGraphicsExtractor graphics, float menuScale) {
        // the game makes a new one for every frame; within a frame the letters must stay where they are
        Atlas.begin(g != graphics);
        g = graphics;
        scale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
        unit = scale * menuScale;
        fade = 1;
        glide = false;
        picture = null;
        count = 0;
        resetBounds();
        Anim.clean();
    }

    public static void end() {
        flush();
        Atlas.upload();
    }

    /** Tells the text that the pose is scaled by k, so that it stays sharp in resized parts of the HUD. Returns the old value for {@link #unitBack}. */
    public static float unit(float k) {
        float old = unit;
        unit *= k;
        return old;
    }

    public static void unitBack(float old) {
        unit = old;
    }

    /** The size of a real pixel. */
    public static float pixel() {
        return 1 / unit;
    }

    /** The nearest place on a whole real pixel. */
    public static float snap(float v) {
        return Math.round(v * unit) / unit;
    }

    /** Letters and icons normally sit on whole pixels to be sharp. Things that never stand still glide between them instead. */
    static void glide(boolean on) {
        glide = on;
    }

    /**
     * With a big GUI scale (e.g. "Auto" on 1080p) the menu would be cramped. Then it is drawn one
     * whole scale step smaller, so it stays sharp and has room for its columns.
     */
    static float menuScale() {
        Window w = Minecraft.getInstance().getWindow();
        int gs = Math.max(1, w.getGuiScale()), e = gs;
        while (e > 2 && (w.getWidth() / e < 560 || w.getHeight() / e < 330)) e--;
        return e / (float) gs;
    }

    /** Hands over everything drawn so far, so that Minecraft's own drawing lands on top of it. */
    private static void flush() {
        if (count == 0) return;
        ScreenRectangle clip = g.scissorStack.peek();
        int x = (int) Math.floor(minX), y = (int) Math.floor(minY);
        ScreenRectangle bounds = new ScreenRectangle(x, y, (int) Math.ceil(maxX) - x, (int) Math.ceil(maxY) - y);
        if (clip != null) bounds = clip.intersection(bounds);
        if (bounds != null) {
            g.guiRenderState.addGuiElement(new Batch(store, count, picture == null ? Atlas.setup() : picture, clip, bounds));
            store = Batch.Store.take();
        }
        count = 0;
        resetBounds();
    }

    private static void resetBounds() {
        minX = minY = Float.MAX_VALUE;
        maxX = maxY = -Float.MAX_VALUE;
    }

    /** For Minecraft's own drawing calls. */
    public static GuiGraphicsExtractor raw() {
        flush();
        return g;
    }

    public static void push() {
        g.pose().pushMatrix();
    }

    public static void pop() {
        g.pose().popMatrix();
    }

    public static void move(float x, float y) {
        g.pose().translate(x, y);
    }

    /** Makes everything bigger or smaller around a point. */
    public static void zoom(float k, float cx, float cy) {
        zoom(k, k, cx, cy);
    }

    public static void zoom(float kx, float ky, float cx, float cy) {
        g.pose().translate(cx, cy);
        g.pose().scale(kx, ky);
        g.pose().translate(-cx, -cy);
    }

    public static void turn(float degrees, float cx, float cy) {
        g.pose().translate(cx, cy);
        g.pose().rotate((float) Math.toRadians(degrees));
        g.pose().translate(-cx, -cy);
    }

    /** Makes everything drawn from now on more see-through. Returns the old value for {@link #unfade}. */
    public static float fade(float a) {
        float old = fade;
        fade *= Math.max(0, Math.min(1, a));
        return old;
    }

    public static void unfade(float old) {
        fade = old;
    }

    /** Shows only what is inside of a box. Minecraft cuts at whole GUI units, so the box may get a little bigger, but never smaller. */
    static void clip(float x1, float y1, float x2, float y2) {
        flush();
        Matrix3x2f m = g.pose();
        int x = (int) Math.floor(m.m00 * x1 + m.m20 + 0.01f), y = (int) Math.floor(m.m11 * y1 + m.m21 + 0.01f);
        int w = (int) Math.ceil(m.m00 * x2 + m.m20 - 0.01f) - x, h = (int) Math.ceil(m.m11 * y2 + m.m21 - 0.01f) - y;
        g.scissorStack.push(new ScreenRectangle(x, y, Math.max(0, w), Math.max(0, h)));
    }

    static void unclip() {
        flush();
        g.disableScissor();
    }

    // ---------- vertices ----------

    private static void vertex(float x, float y, float u, float v, int color) {
        if (count == store.color.length) store.grow();
        float[] at = store.at;
        int k = count * 4;
        at[k] = x;
        at[k + 1] = y;
        at[k + 2] = u;
        at[k + 3] = v;
        store.color[count++] = color;
        if (x < minX) minX = x;
        if (x > maxX) maxX = x;
        if (y < minY) minY = y;
        if (y > maxY) maxY = y;
    }

    /** Four corners in order around the shape, each with its own color. */
    static void quad(float ax, float ay, int ca, float bx, float by, int cb, float cx, float cy, int cc, float dx, float dy, int cd) {
        if (((ca | cb | cc | cd) & 0xFF000000) == 0) return;
        Matrix3x2f m = g.pose();
        float x1 = m.m00 * ax + m.m10 * ay + m.m20, y1 = m.m01 * ax + m.m11 * ay + m.m21;
        float x2 = m.m00 * bx + m.m10 * by + m.m20, y2 = m.m01 * bx + m.m11 * by + m.m21;
        float x3 = m.m00 * cx + m.m10 * cy + m.m20, y3 = m.m01 * cx + m.m11 * cy + m.m21;
        float x4 = m.m00 * dx + m.m10 * dy + m.m20, y4 = m.m01 * dx + m.m11 * dy + m.m21;
        final float w = Atlas.WHITE;
        // Minecraft skips shapes that are seen from behind, so the corners always go the same way around
        if ((x3 - x1) * (y4 - y2) - (x4 - x2) * (y3 - y1) <= 0) {
            vertex(x1, y1, w, w, ca);
            vertex(x2, y2, w, w, cb);
            vertex(x3, y3, w, w, cc);
            vertex(x4, y4, w, w, cd);
        } else {
            vertex(x1, y1, w, w, ca);
            vertex(x4, y4, w, w, cd);
            vertex(x3, y3, w, w, cc);
            vertex(x2, y2, w, w, cb);
        }
    }

    /** Half a real pixel: the width over which an edge fades out. */
    private static float feather() {
        return 0.5f / Math.max(0.01f, scale * zoomOf(g.pose()));
    }

    /** How much bigger the pose makes things. */
    private static float zoomOf(Matrix3x2f m) {
        return (float) Math.sqrt(m.m00 * m.m00 + m.m01 * m.m01);
    }

    /** Thinnest line that is still easy to see, in menu units. */
    public static float hair() {
        return Math.max(1, Math.round(unit / 3)) / unit;
    }

    // ---------- shapes: the left side of an outline; the right side is its mirror image ----------

    private static final float[] PX = new float[64], PY = new float[64], NX = new float[64], NY = new float[64];
    private static int points;
    private static float mirror;
    private static int paintA, paintB;
    private static float paintFrom, paintTo;
    private static boolean sideways;

    private static void paint(int color) {
        paintA = paintB = alpha(color, fade);
    }

    private static void paint(int a, int b, float from, float to, boolean horizontal) {
        paintA = alpha(a, fade);
        paintB = alpha(b, fade);
        paintFrom = from;
        paintTo = to;
        sideways = horizontal;
    }

    private static int paintAt(float x, float y, float a) {
        int c = paintA == paintB ? paintA : lerpColor(paintA, paintB, ((sideways ? x : y) - paintFrom) / (paintTo - paintFrom));
        return a == 1 ? c : alpha(c, a);
    }

    private static void box(float x1, float y1, float x2, float y2, float top, float bottom) {
        points = 0;
        mirror = x1 + x2;
        float max = Math.min(x2 - x1, y2 - y1) / 2;
        top = Math.min(top, max);
        bottom = Math.min(bottom, max);
        corner(x1 + top, y1 + top, top, top, true);
        corner(x1 + bottom, y2 - bottom, bottom, bottom, false);
    }

    private static void corner(float cx, float cy, float rx, float ry, boolean upper) {
        if (rx < 0.01f || ry < 0.01f) {
            point(cx, cy, -1, upper ? -1 : 1);
            return;
        }
        int steps = Math.max(2, Math.min(ARCS.length - 1, Math.round((float) Math.sqrt(Math.max(rx, ry) * unit) * 1.3f)));
        float[] arc = ARCS[steps];
        for (int i = 0; i <= steps; i++) {
            int k = upper ? i : steps - i;
            float s = arc[k], c = upper ? -arc[steps - k] : arc[steps - k], ex = s * ry, ey = c * rx, l = (float) Math.sqrt(ex * ex + ey * ey);
            point(cx - rx * s, cy + ry * c, -ex / l, ey / l);
        }
    }

    /** Quarter circles in 0 to 24 steps: the sines of their angles. Read from the end they are the cosines. */
    private static final float[][] ARCS = new float[25][];

    static {
        for (int n = 1; n < ARCS.length; n++) {
            ARCS[n] = new float[n + 1];
            for (int i = 0; i <= n; i++) ARCS[n][i] = (float) Math.sin(Math.PI / 2 * i / n);
        }
    }

    private static void point(float x, float y, float nx, float ny) {
        PX[points] = x;
        PY[points] = y;
        NX[points] = nx;
        NY[points++] = ny;
    }

    /** Fills the space between two copies of the outline, moved outwards by d1 and d2. */
    private static void band(float d1, float a1, float d2, float a2) {
        for (int i = 0; i + 1 < points; i++) {
            float ax = PX[i] + NX[i] * d1, ay = PY[i] + NY[i] * d1, bx = PX[i + 1] + NX[i + 1] * d1, by = PY[i + 1] + NY[i + 1] * d1;
            float cx = PX[i + 1] + NX[i + 1] * d2, cy = PY[i + 1] + NY[i + 1] * d2, dx = PX[i] + NX[i] * d2, dy = PY[i] + NY[i] * d2;
            quad(ax, ay, paintAt(ax, ay, a1), bx, by, paintAt(bx, by, a1), cx, cy, paintAt(cx, cy, a2), dx, dy, paintAt(dx, dy, a2));
            ax = mirror - ax;
            bx = mirror - bx;
            cx = mirror - cx;
            dx = mirror - dx;
            quad(ax, ay, paintAt(ax, ay, a1), bx, by, paintAt(bx, by, a1), cx, cy, paintAt(cx, cy, a2), dx, dy, paintAt(dx, dy, a2));
        }
        for (int i = 0; i < points; i += points - 1) {
            float ax = PX[i] + NX[i] * d1, ay = PY[i] + NY[i] * d1, bx = PX[i] + NX[i] * d2, by = PY[i] + NY[i] * d2;
            quad(ax, ay, paintAt(ax, ay, a1), bx, by, paintAt(bx, by, a2),
                    mirror - bx, by, paintAt(mirror - bx, by, a2), mirror - ax, ay, paintAt(mirror - ax, ay, a1));
            if (points == 1) break;
        }
    }

    private static void fillShape() {
        float f = feather();
        for (int i = 0; i + 1 < points; i++) {
            float ax = PX[i] - NX[i] * f, ay = PY[i] - NY[i] * f, bx = PX[i + 1] - NX[i + 1] * f, by = PY[i + 1] - NY[i + 1] * f;
            if (by <= ay) continue;
            quad(ax, ay, paintAt(ax, ay, 1), bx, by, paintAt(bx, by, 1),
                    mirror - bx, by, paintAt(mirror - bx, by, 1), mirror - ax, ay, paintAt(mirror - ax, ay, 1));
        }
        band(-f, 1, f, 0);
    }

    /** Filled box with round corners. */
    public static void round(float x1, float y1, float x2, float y2, float r, int color) {
        round(x1, y1, x2, y2, r, r, color, color);
    }

    /** Box with different corners at the top and bottom, colored from top to bottom. */
    public static void round(float x1, float y1, float x2, float y2, float rTop, float rBottom, int top, int bottom) {
        if (((top | bottom) & 0xFF000000) == 0 || x2 <= x1 || y2 <= y1) return;
        paint(top, bottom, y1, y2, false);
        box(x1, y1, x2, y2, rTop, rBottom);
        fillShape();
    }

    /** Thin line around a box. */
    public static void outline(float x1, float y1, float x2, float y2, float r, int color) {
        outline(x1, y1, x2, y2, r, hair(), color);
    }

    public static void outline(float x1, float y1, float x2, float y2, float r, float width, int color) {
        if (color >>> 24 == 0 || x2 <= x1 || y2 <= y1) return;
        paint(color);
        box(x1, y1, x2, y2, r, r);
        strokeShape(width);
    }

    private static void strokeShape(float width) {
        float f = feather();
        width = Math.max(width, 2 * f);
        band(-width - f, 0, -width + f, 1);
        if (width > 2.01f * f) band(-width + f, 1, -f, 1);
        band(-f, 1, f, 0);
    }

    /** Light around a point, for example the mouse, that only falls on a box with round corners. */
    static void light(float x1, float y1, float x2, float y2, float r, float lx, float ly, float size, int color) {
        color = alpha(color, fade);
        if (color >>> 24 == 0) return;
        int cols = Math.max(2, Math.round((x2 - x1) / 9)), rows = Math.max(6, Math.round((y2 - y1) / 4));
        float h = (y2 - y1) / rows;
        for (int j = 0; j < rows; j++) {
            float ya = y1 + j * h, yb = ya + h, ia = inset(ya, y1, y2, r), ib = inset(yb, y1, y2, r);
            float wa = (x2 - x1 - 2 * ia) / cols, wb = (x2 - x1 - 2 * ib) / cols;
            for (int i = 0; i < cols; i++) {
                float a = x1 + ia + i * wa, b = x1 + ib + i * wb;
                quad(a, ya, lit(a - lx, ya - ly, size, color), b, yb, lit(b - lx, yb - ly, size, color),
                        b + wb, yb, lit(b + wb - lx, yb - ly, size, color), a + wa, ya, lit(a + wa - lx, ya - ly, size, color));
            }
        }
    }

    /** How far a round corner moves the side of a box inwards at a height. */
    private static float inset(float y, float y1, float y2, float r) {
        float k = r - Math.min(y - y1, y2 - y);
        return k <= 0 ? 0 : r - (float) Math.sqrt(Math.max(0, r * r - k * k));
    }

    private static int lit(float dx, float dy, float size, int color) {
        float k = Math.max(0, 1 - (dx * dx + dy * dy) / (size * size));
        return alpha(color, k * k);
    }

    /** Soft shadow (or colored glow) around a box. */
    public static void shadow(float x1, float y1, float x2, float y2, float r, float size, int color) {
        if (color >>> 24 == 0 || x2 <= x1 || y2 <= y1) return;
        paint(color);
        box(x1, y1, x2, y2, Math.max(1, r), Math.max(1, r));
        for (int i = 0; i < 5; i++) {
            float a = 1 - i / 5f, b = 1 - (i + 1) / 5f;
            band(size * i / 5f, a * a, size * (i + 1) / 5f, b * b);
        }
    }

    /** Surface with a light edge, for panels that float above the game. */
    public static void glass(float x1, float y1, float x2, float y2, float r, int fill, int stroke) {
        round(x1, y1, x2, y2, r, fill);
        outline(x1, y1, x2, y2, r, stroke);
    }

    public static void pill(float x1, float y1, float x2, float y2, int color) {
        round(x1, y1, x2, y2, (y2 - y1) / 2, color);
    }

    public static void circle(float cx, float cy, float r, int color) {
        ellipse(cx, cy, r, r, color);
    }

    public static void ellipse(float cx, float cy, float rx, float ry, int color) {
        ellipse(cx, cy, rx, ry, color, color);
    }

    public static void ellipse(float cx, float cy, float rx, float ry, int top, int bottom) {
        if (((top | bottom) & 0xFF000000) == 0 || rx <= 0 || ry <= 0) return;
        paint(top, bottom, cy - ry, cy + ry, false);
        oval(cx, cy, rx, ry);
        fillShape();
    }

    public static void ellipseLine(float cx, float cy, float rx, float ry, float width, int color) {
        if (color >>> 24 == 0 || rx <= 0 || ry <= 0) return;
        paint(color);
        oval(cx, cy, rx, ry);
        strokeShape(width);
    }

    private static void oval(float cx, float cy, float rx, float ry) {
        points = 0;
        mirror = 2 * cx;
        corner(cx, cy, rx, ry, true);
        corner(cx, cy, rx, ry, false);
    }

    /** Plain box without smooth edges, e.g. for pixel art and lines. */
    public static void fill(float x1, float y1, float x2, float y2, int color) {
        fill(x1, y1, x2, y2, color, color);
    }

    /** Plain box colored from top to bottom. */
    public static void fill(float x1, float y1, float x2, float y2, int top, int bottom) {
        int a = alpha(top, fade), b = alpha(bottom, fade);
        quad(x1, y1, a, x1, y2, b, x2, y2, b, x2, y1, a);
    }

    /** Plain box colored from left to right. */
    public static void fillSideways(float x1, float y1, float x2, float y2, int left, int right) {
        int a = alpha(left, fade), b = alpha(right, fade);
        quad(x1, y1, a, x1, y2, a, x2, y2, b, x2, y1, b);
    }

    /** Column of an area under a curve: from the slanted top edge down to the bottom. */
    static void strip(float x1, float top1, float x2, float top2, float bottom1, float bottom2, int top, int bottom) {
        int a = alpha(top, fade), b = alpha(bottom, fade);
        quad(x1, top1, a, x1, bottom1, b, x2, bottom2, b, x2, top2, a);
    }

    static void triangle(float ax, float ay, float bx, float by, float cx, float cy, int color) {
        int c = alpha(color, fade);
        quad(ax, ay, c, bx, by, c, cx, cy, c, ax, ay, c);
    }

    /** Shows the hand cursor in this frame. */
    static void hand() {
        g.requestCursor(CursorTypes.POINTING_HAND);
    }

    /** Horizontal hairline. */
    public static void rule(float x1, float x2, float y, int color) {
        fill(x1, y, x2, y + hair(), color);
    }

    public static void line(float x1, float y1, float x2, float y2, float width, int color) {
        float dx = x2 - x1, dy = y2 - y1, l = (float) Math.sqrt(dx * dx + dy * dy);
        if (l < 1e-3f || color >>> 24 == 0) return;
        int c = alpha(color, fade), none = c & 0xFFFFFF;
        float ux = -dy / l, uy = dx / l, f = feather(), h = Math.max(width / 2, f);
        float in = h - f, out = h + f;
        quad(x1 - ux * out, y1 - uy * out, none, x1 - ux * in, y1 - uy * in, c, x2 - ux * in, y2 - uy * in, c, x2 - ux * out, y2 - uy * out, none);
        if (in > 0) quad(x1 - ux * in, y1 - uy * in, c, x1 + ux * in, y1 + uy * in, c, x2 + ux * in, y2 + uy * in, c, x2 - ux * in, y2 - uy * in, c);
        quad(x1 + ux * in, y1 + uy * in, c, x1 + ux * out, y1 + uy * out, none, x2 + ux * out, y2 + uy * out, none, x2 + ux * in, y2 + uy * in, c);
    }

    /** Part of a ring; 0 degrees is at the top, going clockwise. */
    public static void arc(float cx, float cy, float r, float width, float from, float to, int color) {
        if (color >>> 24 == 0 || to <= from) return;
        int c = alpha(color, fade), none = c & 0xFFFFFF;
        float f = feather();
        float[] at = {r - width - f, r - width + f, r - f, r + f};
        int[] shade = {none, c, c, none};
        int steps = Math.max(2, Math.round((to - from) / 360 * Math.max(16, (float) Math.sqrt(r * unit) * 8)));
        double last = Math.toRadians(from);
        for (int i = 1; i <= steps; i++) {
            double next = Math.toRadians(from + (to - from) * i / steps);
            float s1 = (float) Math.sin(last), c1 = -(float) Math.cos(last), s2 = (float) Math.sin(next), c2 = -(float) Math.cos(next);
            for (int k = 0; k < 3; k++) {
                quad(cx + s1 * at[k], cy + c1 * at[k], shade[k], cx + s1 * at[k + 1], cy + c1 * at[k + 1], shade[k + 1],
                        cx + s2 * at[k + 1], cy + c2 * at[k + 1], shade[k + 1], cx + s2 * at[k], cy + c2 * at[k], shade[k]);
            }
            last = next;
        }
    }

    /** Soft light that gets weaker towards its edge. */
    public static void glow(float cx, float cy, float rx, float ry, int color) {
        cell(Atlas.glow(), cx - rx, cy - ry, 2 * rx, 2 * ry, alpha(color, fade));
    }

    private static void cell(Atlas.Cell c, float x, float y, float w, float h, int color) {
        Matrix3x2f m = g.pose();
        corners(c, m.m00 * x + m.m20, m.m11 * y + m.m21, m.m00 * (x + w) + m.m20, m.m11 * (y + h) + m.m21, color);
    }

    private static void corners(Atlas.Cell c, float x1, float y1, float x2, float y2, int color) {
        if (c.w() == 0 || color >>> 24 == 0) return;
        float u1 = c.x() / (float) Atlas.SIZE, v1 = c.y() / (float) Atlas.SIZE;
        float u2 = (c.x() + c.w()) / (float) Atlas.SIZE, v2 = (c.y() + c.h()) / (float) Atlas.SIZE;
        vertex(x1, y1, u1, v1, color);
        vertex(x1, y2, u1, v2, color);
        vertex(x2, y2, u2, v2, color);
        vertex(x2, y1, u2, v1, color);
    }

    // ---------- pictures ----------

    /** Item icon at any size (16 = normal). Fades in by growing, because items cannot be see-through. */
    public static void item(ItemStack stack, float x, float y, float size) {
        if (fade < 0.3f || stack.isEmpty()) return;
        float k = size / 16f;
        flush();
        g.pose().pushMatrix();
        if (fade < 1) zoom(grown(), x + size / 2, y + size / 2);
        g.pose().translate(x, y);
        g.pose().scale(k, k);
        g.item(stack, 0, 0);
        g.pose().popMatrix();
    }

    /** From now on {@link #corner} takes its picture from this texture; null when all corners are drawn. */
    static void picture(Identifier texture) {
        flush();
        if (texture == null) {
            picture = null;
            return;
        }
        AbstractTexture t = Minecraft.getInstance().getTextureManager().getTexture(texture);
        picture = TextureSetup.singleTexture(t.getTextureView(), t.getSampler());
    }

    /** Corner of a picture; u and v go from 0 to 1. Four of them make a quad, starting at the top left and going down first. */
    static void corner(float x, float y, float u, float v, int color) {
        Matrix3x2f m = g.pose();
        vertex(m.m00 * x + m.m10 * y + m.m20, m.m01 * x + m.m11 * y + m.m21, u, v, alpha(color, fade));
    }

    /** Part of a texture, with u and v from 0 to 1. It moves without small jumps, other than {@link #image}. */
    public static void picture(Identifier texture, float x1, float y1, float x2, float y2, float u1, float v1, float u2, float v2, int color) {
        picture(texture);
        corner(x1, y1, u1, v1, color);
        corner(x1, y2, u1, v2, color);
        corner(x2, y2, u2, v2, color);
        corner(x2, y1, u2, v1, color);
        picture(null);
    }

    /** How big something is drawn that cannot be see-through: it grows while the page around it fades in. */
    static float grown() {
        return fade >= 1 ? 1 : Anim.out((fade - 0.3f) / 0.7f);
    }

    /** Part of a texture (u, v, partW, partH in texture pixels) drawn into a box. */
    public static void image(Identifier texture, float x, float y, float w, float h, float u, float v, int partW, int partH, int texW, int texH, int color) {
        color = alpha(color, fade);
        if (color >>> 24 == 0) return;
        flush();
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(w / partW, h / partH);
        g.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, u, v, partW, partH, partW, partH, texW, texH, color);
        g.pose().popMatrix();
    }

    static void icon(Icon icon, float cx, float cy, float size, int color) {
        color = alpha(color, fade);
        if (color >>> 24 == 0) return;
        // sizes in the code are halves (7, 9.5, ...); anything else is an icon that grows or shrinks. It is
        // scaled from a few pictures, because one for every size would fill up the atlas
        boolean rest = Math.abs(size * 2 - Math.round(size * 2)) < 0.002f;
        int px = rest ? Math.max(4, Math.round(size * unit)) : Math.max(8, (int) Math.ceil(size * unit / 8) * 8);
        Atlas.Cell c = icon.cell(px);
        Matrix3x2f m = g.pose();
        float now = scale * zoomOf(m), s = rest ? px / unit : size;
        if (Math.abs(m.m01) > 0.001f) {
            // turned: draw through the pose
            float u1 = c.x() / (float) Atlas.SIZE, v1 = c.y() / (float) Atlas.SIZE, u2 = (c.x() + px) / (float) Atlas.SIZE, v2 = (c.y() + px) / (float) Atlas.SIZE;
            float[] xs = {cx - s / 2, cx - s / 2, cx + s / 2, cx + s / 2}, ys = {cy - s / 2, cy + s / 2, cy + s / 2, cy - s / 2};
            float[] us = {u1, u1, u2, u2}, vs = {v1, v2, v2, v1};
            for (int i = 0; i < 4; i++) vertex(m.m00 * xs[i] + m.m10 * ys[i] + m.m20, m.m01 * xs[i] + m.m11 * ys[i] + m.m21, us[i], vs[i], color);
            return;
        }
        float half = s * now / 2, x = scale * (m.m00 * cx + m.m20) - half, y = scale * (m.m11 * cy + m.m21) - half, sharp = rest ? sharp(now) : 0;
        x += (Math.round(x) - x) * sharp;
        y += (Math.round(y) - y) * sharp;
        corners(c, x / scale, y / scale, (x + 2 * half) / scale, (y + 2 * half) / scale, color);
    }

    /**
     * How much letters and icons are pulled to whole pixels: 1 at their normal size, 0 while they are
     * zoomed or glide. In between it changes slowly, so nothing jumps when an animation ends.
     */
    private static float sharp(float now) {
        return glide ? 0 : Math.max(0, 1 - Math.abs(now / unit - 1) * 20);
    }

    // ---------- text ----------

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    /** Digits all get the same width, so numbers that change do not wobble. */
    private static float advance(int face, int cp) {
        return Type.advance(face, cp >= '0' && cp <= '9' ? '0' : cp);
    }

    /** Draws a line of text on its base line and returns the x after it. */
    private static float write(int face, float size, String s, float x, float base, int color) {
        int c = alpha(color, fade);
        Matrix3x2f m = g.pose();
        float now = scale * m.m00, sharp = sharp(now);
        boolean still = sharp > 0.99f;
        int px = Math.max(4, Math.round(size * unit));
        float k = still ? 1 : now / unit;
        float penY = scale * (m.m11 * base + m.m21);
        penY += (Math.round(penY) - penY) * sharp;
        int subs = !still ? 1 : px < 20 ? 4 : px < 34 ? 2 : 1;
        int n = s.length();
        for (int i = 0; i < n; ) {
            int cp = s.codePointAt(i);
            float adv = advance(face, cp);
            if (Float.isNaN(adv)) {
                // not in the menu font: use Minecraft's font for this part
                int j = i;
                while (j < n && Float.isNaN(advance(face, s.codePointAt(j)))) j += Character.charCount(s.codePointAt(j));
                String part = s.substring(i, j);
                if (c >>> 24 > 8) {
                    flush();
                    g.pose().pushMatrix();
                    g.pose().translate(x, base - 7 * size / 8);
                    g.pose().scale(size / 8, size / 8);
                    g.text(font(), part, 0, 0, c, false);
                    g.pose().popMatrix();
                }
                x += font().width(part) * size / 8;
                i = j;
                continue;
            }
            if (cp != ' ' && c >>> 24 != 0) {
                float pen = scale * (m.m00 * x + m.m20);
                if (cp >= '0' && cp <= '9') pen += (adv - Type.advance(face, cp)) * size * now / 2;
                int sub = 0;
                if (still) {
                    pen += 0.5f / subs;
                    float whole = (float) Math.floor(pen);
                    sub = (int) ((pen - whole) * subs) * (4 / subs);
                    pen = whole;
                }
                Atlas.Cell cell = Type.glyph(face, px, sub, cp);
                if (cell != null) {
                    float x1 = pen + cell.left() * k, y1 = penY - cell.top() * k;
                    corners(cell, x1 / scale, y1 / scale, (x1 + cell.w() * k) / scale, (y1 + cell.h() * k) / scale, c);
                }
            }
            x += adv * size;
            i += Character.charCount(cp);
        }
        return x;
    }

    public static float measure(boolean bold, float size, String s) {
        int face = bold ? Type.BOLD : Type.REGULAR;
        float w = 0;
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            float adv = advance(face, cp);
            w += Float.isNaN(adv) ? font().width(Character.toString(cp)) / 8f : adv;
            i += Character.charCount(cp);
        }
        return w * size;
    }

    /** Text of any size; y is the top of the line like everywhere else. */
    public static void text(boolean bold, float size, String s, float x, float y, int color) {
        write(bold ? Type.BOLD : Type.REGULAR, size, s, x, y + size * 0.875f, color);
    }

    public static int width(String s) {
        return (int) Math.ceil(measure(false, BODY, s));
    }

    public static int widthBold(String s) {
        return (int) Math.ceil(measure(true, BODY, s));
    }

    public static int smallWidth(String s) {
        return (int) Math.ceil(measure(false, SMALL, s));
    }

    public static int smallBoldWidth(String s) {
        return (int) Math.ceil(measure(true, SMALL, s));
    }

    public static void text(String s, float x, float y, int color) {
        text(false, BODY, s, x, y, color);
    }

    public static void bold(String s, float x, float y, int color) {
        text(true, BODY, s, x, y, color);
    }

    public static void small(String s, float x, float y, int color) {
        text(false, SMALL, s, x, y, color);
    }

    public static void smallBold(String s, float x, float y, int color) {
        text(true, SMALL, s, x, y, color);
    }

    public static void centered(boolean bold, float size, String s, float cx, float y, int color) {
        text(bold, size, s, cx - measure(bold, size, s) / 2, y, color);
    }

    public static void textCentered(String s, float cx, float y, int color) {
        centered(false, BODY, s, cx, y, color);
    }

    public static void boldCentered(String s, float cx, float y, int color) {
        centered(true, BODY, s, cx, y, color);
    }

    public static void smallCentered(String s, float cx, float y, int color) {
        centered(false, SMALL, s, cx, y, color);
    }

    /** Text that ends at x. */
    public static void textRight(String s, float x, float y, int color) {
        text(s, x - measure(false, BODY, s), y, color);
    }

    public static void smallRight(String s, float x, float y, int color) {
        small(s, x - measure(false, SMALL, s), y, color);
    }

    /** Shortens a text with "…" so it fits. */
    public static String clip(String s, float maxW, boolean bold, float size) {
        if (s == null) return "";
        if (measure(bold, size, s) <= maxW) return s;
        float left = maxW - measure(bold, size, "…");
        int i = 0;
        while (i < s.length()) {
            int next = i + Character.charCount(s.codePointAt(i));
            left -= measure(bold, size, s.substring(i, next));
            if (left < 0) break;
            i = next;
        }
        return s.substring(0, i).stripTrailing() + "…";
    }

    public static String clip(String s, float maxW) {
        return clip(s, maxW, false, BODY);
    }

    public static String clipBold(String s, float maxW) {
        return clip(s, maxW, true, BODY);
    }

    public static String clipSmall(String s, float maxW) {
        return clip(s, maxW, false, SMALL);
    }

    /** Breaks a text into lines. */
    public static List<String> lines(String s, float w, float size) {
        List<String> out = new ArrayList<>();
        for (String part : s.split("\n", -1)) {
            StringBuilder line = new StringBuilder();
            float used = 0, space = measure(false, size, " ");
            for (String word : part.split(" ")) {
                float ww = measure(false, size, word);
                if (!line.isEmpty() && used + space + ww > w) {
                    out.add(line.toString());
                    line.setLength(0);
                    used = 0;
                }
                if (!line.isEmpty()) {
                    line.append(' ');
                    used += space;
                }
                // a single word that is too long is cut
                while (ww > w && word.length() > 1) {
                    int k = word.length() - 1;
                    while (k > 1 && measure(false, size, word.substring(0, k)) > w) k--;
                    out.add(word.substring(0, k));
                    word = word.substring(k);
                    ww = measure(false, size, word);
                }
                line.append(word);
                used += ww;
            }
            out.add(line.toString());
        }
        return out;
    }

    /** Draws a text over several lines and returns the y below it. */
    public static int wrap(String s, float x, int y, float w, int color) {
        for (String line : lines(s, w, BODY)) {
            text(line, x, y, color);
            y += 11;
        }
        return y;
    }

    public static int wrapSmall(String s, float x, int y, float w, int color) {
        for (String line : lines(s, w, SMALL)) {
            small(line, x, y, color);
            y += 9;
        }
        return y;
    }

    public static int wrapSmallHeight(String s, float w) {
        return lines(s, w, SMALL).size() * 9;
    }

    /** Text with Minecraft's own font and formatting (chat previews, emojis). */
    public static void vanilla(Component text, float x, float y, float size, int color) {
        color = alpha(color, fade);
        if (color >>> 24 <= 8) return;
        flush();
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(size / 8, size / 8);
        g.text(font(), text, 0, 0, color, false);
        g.pose().popMatrix();
    }

    /**
     * An emoji or sign of Minecraft's font around a point. The size is rounded to whole pixels of the
     * 16 x 16 picture, so it stays sharp.
     */
    public static void emoji(String text, float cx, float cy, float size, int color) {
        float s = Math.max(1, Math.round(size * unit / 16)) * 16 / unit, w = (font().width(text) - 1) * s / 8;
        vanilla(Component.literal(text), snap(cx - w / 2), snap(cy - s / 2), s, color);
    }

    public static float vanillaWidth(Component text, float size) {
        return font().width(text) * size / 8;
    }

    // ---------- colors ----------

    public static float luminance(int rgb) {
        return (0.299f * ((rgb >> 16) & 255) + 0.587f * ((rgb >> 8) & 255) + 0.114f * (rgb & 255)) / 255f;
    }

    /** Mixes two RGB colors (t = 0 gives a, t = 1 gives b). */
    public static int mix(int a, int b, float t) {
        return lerpColor(a & 0xFFFFFF, b & 0xFFFFFF, t);
    }

    public static int lerpColor(int a, int b, float t) {
        if (t <= 0) return a;
        if (t >= 1) return b;
        int k = Math.round(t * 256);
        int al = (a >>> 24) + (((b >>> 24) - (a >>> 24)) * k >> 8);
        int r = (a >> 16 & 255) + (((b >> 16 & 255) - (a >> 16 & 255)) * k >> 8);
        int gr = (a >> 8 & 255) + (((b >> 8 & 255) - (a >> 8 & 255)) * k >> 8);
        int bl = (a & 255) + (((b & 255) - (a & 255)) * k >> 8);
        return al << 24 | r << 16 | gr << 8 | bl;
    }

    /** The same color, more see-through. */
    public static int alpha(int color, float a) {
        if (a >= 1) return color;
        return Math.round((color >>> 24) * Math.max(0, a)) << 24 | color & 0xFFFFFF;
    }

    /** RGB from hue, saturation and brightness (0 to 1 each). */
    public static int hsv(float h, float s, float v) {
        return java.awt.Color.HSBtoRGB(h, s, v) & 0xFFFFFF;
    }

    /** Rainbow color that slowly changes. */
    public static int rainbow(float offset) {
        return 0xFF000000 | hsv(((Anim.millis() % 4000L) / 4000f + offset) % 1f, 0.65f, 1f);
    }

    /** Red to gold to green for a value from 0 (bad) to 1 (good). */
    public static int health(float t) {
        return t < 0.5f ? lerpColor(RED, GOLD, t * 2) : lerpColor(GOLD, 0xFF4ADE80, t * 2 - 1);
    }
}
