package de.slyrex.frosch.ui;

import net.minecraft.client.Minecraft;
import org.joml.Matrix3x2f;

/**
 * Boxes for things that are on the screen all the time, like the HUD. Their round corners are small
 * pictures in the atlas, so a box with a line around it needs 15 quads and not the 80 of
 * {@link Gfx#glass}. The edges always lie on whole pixels. Not for things that are turned.
 */
public final class Boxes {
    /** Keeps the names of the corners apart from those of letters and icons. */
    private static final long KEY = 1L << 50;

    /** The box in real pixels, and how the pose gets there. */
    private static int x1, y1, x2, y2;
    private static float zoomX, zoomY, moveX, moveY;

    private Boxes() {
    }

    /** Filled box with round corners. */
    public static void fill(float left, float top, float right, float bottom, float radius, int color) {
        if (color >>> 24 == 0 || !begin(left, top, right, bottom)) return;
        int r = radius(radius);
        if (r == 0) {
            plain(x1, y1, x2, y2, color);
            return;
        }
        corners(r, 0, color);
        plain(x1 + r, y1, x2 - r, y1 + r, color);
        plain(x1, y1 + r, x2, y2 - r, color);
        plain(x1 + r, y2 - r, x2 - r, y2, color);
    }

    /** Line inside of the edge of a box. */
    public static void line(float left, float top, float right, float bottom, float radius, float width, int color) {
        if (color >>> 24 == 0 || !begin(left, top, right, bottom)) return;
        int w = Math.max(1, Math.round(width * zoomX)), r = radius(radius), side = Math.max(r, w);
        if (r > 0) corners(r, w, color);
        plain(x1 + r, y1, x2 - r, y1 + w, color);
        plain(x1 + r, y2 - w, x2 - r, y2, color);
        plain(x1, y1 + side, x1 + w, y2 - side, color);
        plain(x2 - w, y1 + side, x2, y2 - side, color);
    }

    private static boolean begin(float left, float top, float right, float bottom) {
        Matrix3x2f m = Gfx.pose();
        float scale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
        zoomX = scale * m.m00;
        zoomY = scale * m.m11;
        moveX = scale * m.m20;
        moveY = scale * m.m21;
        x1 = Math.round(zoomX * left + moveX);
        y1 = Math.round(zoomY * top + moveY);
        x2 = Math.round(zoomX * right + moveX);
        y2 = Math.round(zoomY * bottom + moveY);
        return x2 > x1 && y2 > y1;
    }

    private static int radius(float radius) {
        return Math.max(0, Math.min(Math.round(radius * zoomX), Math.min(x2 - x1, y2 - y1) / 2));
    }

    /** One picture of the top left corner is enough for all four. */
    private static void corners(int r, int width, int color) {
        long key = KEY | (long) width << 16 | r;
        Atlas.Cell c = Atlas.get(key);
        if (c == null) {
            c = Atlas.add(key, r, r, 0, 0, (x, y) -> {
                float d = (float) Math.hypot(r - x - 0.5f, r - y - 0.5f), disc = Anim.clamp(r - d + 0.5f);
                return Math.round(255 * (width == 0 ? disc : disc - Anim.clamp(r - width - d + 0.5f)));
            });
        }
        float u1 = c.x() / (float) Atlas.SIZE, v1 = c.y() / (float) Atlas.SIZE, u2 = (c.x() + c.w()) / (float) Atlas.SIZE, v2 = (c.y() + c.h()) / (float) Atlas.SIZE;
        quad(x1, y1, x1 + r, y1 + r, u1, v1, u2, v2, color);
        quad(x2 - r, y1, x2, y1 + r, u2, v1, u1, v2, color);
        quad(x1, y2 - r, x1 + r, y2, u1, v2, u2, v1, color);
        quad(x2 - r, y2 - r, x2, y2, u2, v2, u1, v1, color);
    }

    private static void plain(float left, float top, float right, float bottom, int color) {
        if (right > left && bottom > top) quad(left, top, right, bottom, Atlas.WHITE, Atlas.WHITE, Atlas.WHITE, Atlas.WHITE, color);
    }

    private static void quad(float left, float top, float right, float bottom, float u1, float v1, float u2, float v2, int color) {
        left = (left - moveX) / zoomX;
        right = (right - moveX) / zoomX;
        top = (top - moveY) / zoomY;
        bottom = (bottom - moveY) / zoomY;
        Gfx.corner(left, top, u1, v1, color);
        Gfx.corner(left, bottom, u1, v2, color);
        Gfx.corner(right, bottom, u2, v2, color);
        Gfx.corner(right, top, u2, v1, color);
    }
}
