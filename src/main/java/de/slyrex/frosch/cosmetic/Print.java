package de.slyrex.frosch.cosmetic;

import java.util.Arrays;

import static de.slyrex.frosch.cosmetic.Curves.cos;
import static de.slyrex.frosch.cosmetic.Curves.sin;

/** A model as flat quads for the menu: turned, lit and sorted from back to front, because the menu has no depth of its own. */
public final class Print {
    /** Per corner: x and y in model pixels from the middle of the picture (y goes down), then the place on the texture. */
    public float[] at = new float[0];
    public int[] color = new int[0];
    /** Number of corners. Four of them make a quad: top left, bottom left, bottom right, top right. */
    public int count;

    /** Every quad before it is sorted: its corners, its middle (x, y, depth), its size and how near it counts. */
    private float[] corners = new float[0], x = corners, y = corners, z = corners, size = corners, near = corners;
    private int[] colors = new int[0];
    private long[] order = new long[0];
    private final float[] px = new float[4], py = new float[4], pz = new float[4];

    /** The biggest quads. Whatever lies on one of them or behind it is compared with it exactly. */
    private static final int BIG = 28;
    private final int[] big = new int[BIG];
    /** Per big quad: one corner (x, y, depth) and its two sides. */
    private final float[][] plane = new float[BIG][9];

    /** Takes a picture of a model: yaw 0 = from the front, 180 = from behind; pitch = how far from above; mx, my, mz = the point in the middle. */
    public Print take(Brush b, float yaw, float pitch, float mx, float my, float mz) {
        int most = b.faces[0].count + b.faces[1].count + b.faces[2].count, n = 0, bigs = 0;
        if (order.length < most) {
            int room = most * 5 / 4 + 16;
            order = new long[room];
            corners = new float[room * 16];
            at = new float[room * 16];
            colors = new int[room * 4];
            color = new int[room * 4];
            x = new float[room];
            y = new float[room];
            z = new float[room];
            size = new float[room];
            near = new float[room];
        }
        float c = cos(-yaw), s = sin(-yaw), d = cos(pitch), e = sin(pitch);
        for (int layer = 0; layer < 3; layer++) {
            Brush.Faces f = b.faces[layer];
            for (int i = 0; i < f.count; i++) {
                float back = Float.MAX_VALUE, low = Float.MAX_VALUE, high = -Float.MAX_VALUE;
                for (int k = 0, o = i * 20; k < 4; k++, o += 5) {
                    float ax = f.at[o] - mx, ay = f.at[o + 1] - my, az = f.at[o + 2] - mz, zz = az * c - ax * s;
                    px[k] = ax * c + az * s;
                    py[k] = zz * e - ay * d;
                    pz[k] = ay * e + zz * d;
                    back = Math.min(back, pz[k]);
                    low = Math.min(low, ay);
                    high = Math.max(high, ay);
                }
                float area = (px[2] - px[0]) * (py[3] - py[1]) - (py[2] - py[0]) * (px[3] - px[1]);
                boolean front = area > 0, closed = f.closed[i];
                if (Math.abs(area) < 0.002f || closed && !front) continue;
                x[n] = (px[0] + px[1] + px[2] + px[3]) / 4;
                y[n] = (py[0] + py[1] + py[2] + py[3]) / 4;
                z[n] = (pz[0] + pz[1] + pz[2] + pz[3]) / 4;
                size[n] = Math.abs(area);
                // pictures on the ground lie under everything that stands on them
                near[n] = !closed && high - low < 0.05f ? back - 1 : z[n];
                if (closed && !f.round[i] && layer != Brush.GLOW && size[n] > 12) bigs = remember(n, bigs);
                boolean shines = layer == Brush.GLOW || f.bright[i], round = f.round[i] && !shines;
                float light = shines ? 1 : light(f.plane, i * 4, c, s, d, e, closed);
                // seen from behind the picture is the other way around
                for (int k = 0; k < 4; k++) {
                    int from = front ? -k & 3 : k, o = (i * 4 + from) * 5, to = (n * 4 + k) * 4;
                    corners[to] = px[from];
                    corners[to + 1] = py[from];
                    // light has no picture on it
                    corners[to + 2] = layer == Brush.GLOW ? (Brush.SMOOTH.u() + 4.5f) / Brush.SHEET : f.at[o + 3];
                    corners[to + 3] = layer == Brush.GLOW ? (Brush.SMOOTH.v() + 4.5f) / Brush.SHEET : f.at[o + 4];
                    int rgb = f.color[i * 4 + from];
                    if (round) light = light(f.normal, (i * 4 + from) * 3, c, s, d, e, closed);
                    colors[n * 4 + k] = light < 1 ? Curves.shade(rgb, light) : rgb;
                }
                n++;
            }
        }
        // the middle of an eye can be further away than the middle of the face it is on
        for (int k = 0; k < bigs; k++) compare(big[k], k);
        for (int i = 0; i < n; i++) compare(i, bigs);
        for (int i = 0; i < n; i++) order[i] = (long) Math.round(near[i] * 1024) << 32 | i;
        Arrays.sort(order, 0, n);
        for (int i = 0; i < n; i++) {
            int from = (int) order[i];
            System.arraycopy(corners, from * 16, at, i * 16, 16);
            System.arraycopy(colors, from * 4, color, i * 4, 4);
        }
        count = n * 4;
        return this;
    }

    /** Keeps the biggest quads, the biggest one first. px, py and pz still hold the corners of this one. */
    private int remember(int n, int bigs) {
        int k = bigs < BIG ? bigs : BIG - 1;
        if (bigs == BIG && size[big[k]] >= size[n]) return bigs;
        float[] p = plane[k];
        for (; k > 0 && size[big[k - 1]] < size[n]; k--) {
            big[k] = big[k - 1];
            plane[k] = plane[k - 1];
        }
        big[k] = n;
        plane[k] = p;
        for (int i = 0; i < 3; i++) {
            float[] v = i == 0 ? px : i == 1 ? py : pz;
            p[i] = v[0];
            p[3 + i] = v[1] - v[0];
            p[6 + i] = v[3] - v[0];
        }
        return Math.min(BIG, bigs + 1);
    }

    /** Puts a quad in front of the big ones it lies on, and behind the big ones that hide it. */
    private void compare(int i, int bigs) {
        for (int k = 0; k < bigs; k++) {
            int f = big[k];
            if (f == i || size[f] < size[i] * 1.5f) continue;
            float[] p = plane[k];
            float dx = x[i] - p[0], dy = y[i] - p[1], all = p[3] * p[7] - p[4] * p[6];
            float a = (dx * p[7] - dy * p[6]) / all, b = (dy * p[3] - dx * p[4]) / all;
            if (a < 0 || a > 1 || b < 0 || b > 1) continue;
            if (z[i] > p[2] + a * p[5] + b * p[8]) near[i] = Math.max(near[i], near[f] + 0.01f);
            else if (near[i] > near[f]) near[i] = near[f] - 0.01f;
        }
    }

    /** Lit from above and a little from the front, with some light from the right side. */
    private static float light(float[] n, int o, float c, float s, float d, float e, boolean closed) {
        float nx = n[o], ny = n[o + 1], nz = n[o + 2];
        float x = nx * c + nz * s, zz = nz * c - nx * s, y = ny * d - zz * e, z = ny * e + zz * d;
        if (!closed && z < 0) {
            x = -x;
            y = -y;
            z = -z;
        }
        return Math.min(1, 0.42f + 0.55f * Math.max(0, -0.27f * x + 0.9f * y + 0.34f * z) + 0.26f * Math.max(0, 0.7f * x + 0.7f * z));
    }
}
