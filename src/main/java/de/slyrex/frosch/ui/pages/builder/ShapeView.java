package de.slyrex.frosch.ui.pages.builder;

import de.slyrex.frosch.feature.Shape;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;

import java.util.Arrays;
import java.util.Objects;

/**
 * A whole shape from the side: finished up to the layer that is built right now, and like glass above it. It is painted
 * into a picture, and only again when something changes. Dragging turns it.
 */
final class ShapeView {
    /** The picture never gets more pixels than this on a side, so that turning a big ball stays smooth. */
    private static final int MOST = 420;
    private static final float GLASS = 0.2f;

    private final Picture picture = new Picture("shape");
    private float yaw = 0.6f, pitch = 0.5f, fromX, fromY;
    private Shape shown;
    private int shownAs;
    /** How far away the nearest thing in every pixel is, for the finished blocks and for the glass. */
    private float[] near = {}, nearGlass = {};
    private int[] glass = {};

    void draw(Shape shape, int layer, int rgb, float x, float y, float size) {
        int n = Math.min(MOST, Math.round(size / Gfx.pixel())), as = Objects.hash(layer, rgb, Gfx.ACCENT, yaw, pitch, n);
        if (shape != shown || as != shownAs) {
            shown = shape;
            shownAs = as;
            paint(shape, layer, rgb, n);
        }
        Gfx.round(x, y, x + size, y + size, 8, Gfx.WELL);
        picture.show(x, y, x + size, y + size);
        Ui.hitDrag(x, y, x + size, y + size, (px, py) -> {
            if (Ui.dragged()) {
                yaw += (px - fromX) * 0.012f;
                pitch = Math.clamp(pitch + (py - fromY) * 0.012f, -1.45f, 1.45f);
            }
            fromX = px;
            fromY = py;
        });
        if (!Ui.dragging()) Ui.tip(x, y, x + size, y + size, "Drag to turn it");
    }

    private void paint(Shape s, int layer, int rgb, int n) {
        picture.start(n, n);
        if (near.length != n * n) {
            near = new float[n * n];
            nearGlass = new float[n * n];
            glass = new int[n * n];
        }
        Arrays.fill(near, Float.MAX_VALUE);
        Arrays.fill(nearGlass, Float.MAX_VALUE);
        Arrays.fill(glass, 0);
        double cy = Math.cos(yaw), sy = Math.sin(yaw), cp = Math.cos(pitch), sp = Math.sin(pitch), wide = Math.max(s.w, s.d);
        boolean round = s.kind == Shape.Kind.BALL || s.kind == Shape.Kind.DOME || s.kind == Shape.Kind.EGG;
        double k = 0.9 * n / (round ? Math.max(wide, s.h) : Math.max(wide, s.h * cp + wide * Math.abs(sp)));
        // where one block to the right, up and to the front leads in the picture: right, down, and away from the eye
        double[] ex = {cy * k, sy * sp * k, -sy * cp * k}, ey = {0, -cp * k, -sp * k}, ez = {-sy * k, cy * sp * k, -cy * cp * k}, zero = new double[3];
        for (int i = 0; i < 3; i++) zero[i] = (i < 2 ? n / 2.0 : 0) - (ex[i] * s.w + ey[i] * s.h + ez[i] * s.d) / 2;
        // only three sides of a block can be seen at the same time
        int dx = sy > 0 ? 1 : -1, dy = sp > 0 ? 1 : -1, dz = cy > 0 ? 1 : -1;
        double line = k < 5 ? 0 : 0.8 / k;
        for (int y = 0; y < s.h; y++) {
            boolean above = y > layer;
            int color = y == layer && s.h > 1 ? Gfx.ACCENT : rgb;
            float[] depth = above ? nearGlass : near;
            int[] out = above ? glass : picture.pixels;
            // glass hides what is behind glass, but a finished layer must not have holes where the glass starts
            int top = above ? s.h : layer;
            for (int z = 0; z < s.d; z++) {
                int start = s.start(y, z), hole = s.hole(y, z);
                for (int x = start; x < s.w - start; x++) {
                    if (x == hole && hole < s.w - hole) x = s.w - hole;
                    double px = zero[0] + ex[0] * x + ey[0] * y + ez[0] * z, py = zero[1] + ex[1] * x + ey[1] * y + ez[1] * z, pz = zero[2] + ex[2] * x + ey[2] * y + ez[2] * z;
                    if (y + dy > top || !s.at(x, y + dy, z)) side(px, py, pz, dy > 0 ? ey : null, ex, ez, shade(color, 1), line, depth, out, n);
                    if (!s.at(x + dx, y, z)) side(px, py, pz, dx > 0 ? ex : null, ey, ez, shade(color, 0.62f), line, depth, out, n);
                    if (!s.at(x, y, z + dz)) side(px, py, pz, dz > 0 ? ez : null, ex, ey, shade(color, 0.8f), line, depth, out, n);
                }
            }
        }
        for (int i = 0; i < glass.length; i++) {
            if (glass[i] == 0 || nearGlass[i] > near[i]) continue;
            int below = picture.pixels[i];
            picture.pixels[i] = below == 0 ? Gfx.alpha(glass[i], GLASS) : 0xFF000000 | Gfx.mix(below, glass[i], GLASS);
        }
        picture.done();
    }

    private static int shade(int rgb, float light) {
        return 0xFF000000 | Gfx.mix(0, rgb & 0xFFFFFF, light);
    }

    /** Paints one side of a block. It starts at a corner of the block (moved by "to" for the far sides) and goes along two edges. */
    private static void side(double px, double py, double pz, double[] to, double[] a, double[] b, int color, double line, float[] depth, int[] out, int n) {
        double det = a[0] * b[1] - a[1] * b[0];
        if (Math.abs(det) < 0.05) return;
        if (to != null) {
            px += to[0];
            py += to[1];
            pz += to[2];
        }
        int x1 = Math.max(0, (int) Math.floor(px + Math.min(0, a[0]) + Math.min(0, b[0]) - 0.5)), x2 = Math.min(n - 1, (int) Math.ceil(px + Math.max(0, a[0]) + Math.max(0, b[0])));
        int y1 = Math.max(0, (int) Math.floor(py + Math.min(0, a[1]) + Math.min(0, b[1]) - 0.5)), y2 = Math.min(n - 1, (int) Math.ceil(py + Math.max(0, a[1]) + Math.max(0, b[1])));
        for (int y = y1; y <= y2; y++) {
            for (int x = x1; x <= x2; x++) {
                double qx = x + 0.5 - px, qy = y + 0.5 - py, u = (qx * b[1] - qy * b[0]) / det, v = (a[0] * qy - a[1] * qx) / det;
                if (u < 0 || u >= 1 || v < 0 || v >= 1) continue;
                float far = (float) (pz + u * a[2] + v * b[2]);
                int i = y * n + x;
                if (far >= depth[i]) continue;
                depth[i] = far;
                // a thin dark line between the blocks
                out[i] = u < line || v < line || u > 1 - line || v > 1 - line ? shade(color, 0.82f) : color;
            }
        }
    }
}
