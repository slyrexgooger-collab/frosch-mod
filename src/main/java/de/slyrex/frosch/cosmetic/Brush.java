package de.slyrex.frosch.cosmetic;

import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static de.slyrex.frosch.cosmetic.Curves.cos;
import static de.slyrex.frosch.cosmetic.Curves.lerp;
import static de.slyrex.frosch.cosmetic.Curves.sin;

/**
 * Builds small 3D models out of boxes, pictures and light, in model pixels (16 = one block): x goes
 * to the right when you look at the face, y up and z to where the player looks. It knows nothing
 * about Minecraft, so the same model can stand in the world, in the menu and in a test picture.
 */
public final class Brush {
    /** Normal surfaces, see-through surfaces, and light that is added to what is behind it. */
    public static final int SOLID = 0, GLASS = 1, GLOW = 2;
    /** Width and height of the texture all models share. */
    public static final int SHEET = 512;

    /** A part of the texture. */
    public record Pic(int u, int v, int w, int h) {
    }

    /** Surfaces: patterns of 32 x 32 pixels that are tinted with the color of the box. */
    public static final Pic SMOOTH = new Pic(0, 0, 32, 32), GRAIN = new Pic(32, 0, 32, 32), METAL = new Pic(64, 0, 32, 32), GEM = new Pic(96, 0, 32, 32),
            FUR = new Pic(128, 0, 32, 32), SCALES = new Pic(160, 0, 32, 32), WOOD = new Pic(192, 0, 32, 32), STRAW = new Pic(224, 0, 32, 32);

    /** Small pictures. */
    public static final Pic HEART = small(0, 9, 8), STAR = small(1, 9, 9), GLINT = small(2, 9, 9), NOTE = small(3, 7, 9), NOTES = small(4, 9, 9), FLAKE = small(5, 9, 9),
            PETAL = small(6, 6, 6), LEAF = small(7, 8, 8), SKULL = small(8, 9, 9), COIN = small(9, 8, 8), INGOT = small(10, 12, 7), EMERALD = small(11, 7, 9), ZERO = small(12, 5, 7),
            ONE = small(13, 5, 7), BOLT = small(14, 7, 10), FROG = small(15, 14, 12), BUBBLE = small(16, 8, 8), MONEY = small(17, 12, 7), DIAMOND = small(18, 10, 9), FEATHER = small(19, 9, 9);
    /** Bigger ones of 64 x 64, then wings and circles of 128 x 128. */
    public static final Pic LILY = new Pic(0, 64, 64, 64), BURNT = new Pic(64, 64, 64, 64), SOFT = new Pic(128, 64, 64, 64), SWIRL = new Pic(192, 64, 64, 64),
            SWORD = new Pic(256, 64, 64, 64), CLOUD = new Pic(320, 64, 64, 64), RIP = new Pic(384, 64, 64, 64), CIRCLE = new Pic(448, 64, 64, 64);
    public static final Pic ANGEL = big(0), BAT = big(1), BAT_GLOW = big(2), PHOENIX = big(3), BUTTERFLY = big(4), FAIRY = big(5), GALAXY = big(6), NEON = big(7), ICE = big(8),
            LEAVES = big(9), RUNES = big(10), FROG_SEAL = big(11);

    private static Pic small(int n, int w, int h) {
        return new Pic(n * 16, 32, w, h);
    }

    private static Pic big(int n) {
        return new Pic(n % 4 * 128, 128 + n / 4 * 128, 128, 128);
    }

    /** Faces of one kind, four corners each. */
    public static final class Faces {
        /** x, y, z, u and v of every corner. */
        public float[] at = new float[5 * 4 * 48];
        public int[] color = new int[4 * 48];
        /** Per face: where it looks, and how far away from 0, 0, 0 it is in this direction. */
        public float[] plane = new float[4 * 48];
        /** Per face: shines by itself; belongs to a closed box, so its back is never seen. */
        public boolean[] bright = new boolean[48], closed = new boolean[48];
        /** Per face: belongs to a round body. Then every corner has its own direction, so the light flows over the edges. */
        public boolean[] round = new boolean[48];
        public float[] normal = new float[0];
        public int count;

        private void grow() {
            if (count < bright.length) {
                round[count] = false;
                return;
            }
            int n = count * 2;
            at = Arrays.copyOf(at, n * 20);
            color = Arrays.copyOf(color, n * 4);
            plane = Arrays.copyOf(plane, n * 4);
            bright = Arrays.copyOf(bright, n);
            closed = Arrays.copyOf(closed, n);
            round = Arrays.copyOf(round, n);
        }

        private void rounded(int i) {
            if (normal.length < round.length * 12) normal = Arrays.copyOf(normal, round.length * 12);
            round[i] = true;
        }
    }

    public final Faces[] faces = {new Faces(), new Faces(), new Faces()};
    private static final float PIXEL = 1f / SHEET;
    /**
     * Where x, y and z of the next parts point to, and where their 0, 0, 0 is. Single numbers and no matrix object:
     * painting is mostly this, and it is about twice as fast this way.
     */
    private float xx = 1, xy, xz, yx, yy = 1, yz, zx, zy, zz = 1, ox, oy, oz;
    private final float[] stack = new float[16 * 12];
    private int depth;
    private Pic skin = GRAIN;
    private boolean bright, light;
    private float fade = 1;
    /** Where the face looks that is being made. */
    private float fx, fy, fz;
    /** x, y and z of the corners of the box that is being made; where its right, upper and front side look; whether it is in a mirrored part. */
    private final float[] corners = new float[8 * 3];
    private float rightX, rightY, rightZ, upX, upY, upZ, frontX, frontY, frontZ;
    private boolean mirrored;
    /** Faces that are smaller than this from corner to corner are left out: far away they are less than a pixel of the screen. */
    float least;

    /** Starts again with an empty model. */
    public Brush clear() {
        for (Faces f : faces) f.count = 0;
        xx = yy = zz = 1;
        xy = xz = yx = yz = zx = zy = ox = oy = oz = 0;
        depth = 0;
        skin = GRAIN;
        bright = light = false;
        fade = grain = 1;
        curl = 0;
        return this;
    }

    // ---------- place and look ----------

    public Brush push() {
        float[] s = stack;
        int i = depth++ * 12;
        s[i] = xx;
        s[i + 1] = xy;
        s[i + 2] = xz;
        s[i + 3] = yx;
        s[i + 4] = yy;
        s[i + 5] = yz;
        s[i + 6] = zx;
        s[i + 7] = zy;
        s[i + 8] = zz;
        s[i + 9] = ox;
        s[i + 10] = oy;
        s[i + 11] = oz;
        return this;
    }

    public Brush pop() {
        float[] s = stack;
        int i = --depth * 12;
        xx = s[i];
        xy = s[i + 1];
        xz = s[i + 2];
        yx = s[i + 3];
        yy = s[i + 4];
        yz = s[i + 5];
        zx = s[i + 6];
        zy = s[i + 7];
        zz = s[i + 8];
        ox = s[i + 9];
        oy = s[i + 10];
        oz = s[i + 11];
        return this;
    }

    public Brush move(float x, float y, float z) {
        ox += x * xx + y * yx + z * zx;
        oy += x * xy + y * yy + z * zy;
        oz += x * xz + y * yz + z * zz;
        return this;
    }

    public Brush turnX(float degrees) {
        return turnX(sin(degrees), cos(degrees));
    }

    private Brush turnX(float s, float c) {
        float x = yx, y = yy, z = yz;
        yx = x * c + zx * s;
        yy = y * c + zy * s;
        yz = z * c + zz * s;
        zx = zx * c - x * s;
        zy = zy * c - y * s;
        zz = zz * c - z * s;
        return this;
    }

    public Brush turnY(float degrees) {
        return turnY(sin(degrees), cos(degrees));
    }

    private Brush turnY(float s, float c) {
        float x = xx, y = xy, z = xz;
        xx = x * c - zx * s;
        xy = y * c - zy * s;
        xz = z * c - zz * s;
        zx = zx * c + x * s;
        zy = zy * c + y * s;
        zz = zz * c + z * s;
        return this;
    }

    public Brush turnZ(float degrees) {
        float s = sin(degrees), c = cos(degrees), x = xx, y = xy, z = xz;
        xx = x * c + yx * s;
        xy = y * c + yy * s;
        xz = z * c + yz * s;
        yx = yx * c - x * s;
        yy = yy * c - y * s;
        yz = yz * c - z * s;
        return this;
    }

    public Brush size(float s) {
        return size(s, s, s);
    }

    public Brush size(float x, float y, float z) {
        xx *= x;
        xy *= x;
        xz *= x;
        yx *= y;
        yy *= y;
        yz *= y;
        zx *= z;
        zy *= z;
        zz *= z;
        return this;
    }

    /** Hats are made for a head with hair. This makes the next one fit on a head where the hair reaches out this far: 0 for none, 1 for a helmet. */
    Brush fit(float hair) {
        return move(0, 4, 0).size((4.06f + hair) / 4.56f).move(0, -4, 0);
    }

    /** Surface of the next boxes. */
    public Brush skin(Pic pattern) {
        skin = pattern;
        return this;
    }

    /** The next parts shine in the dark. */
    public Brush bright(boolean on) {
        bright = on;
        return this;
    }

    /** The next parts are only light, added to what is behind them. */
    public Brush light(boolean on) {
        light = on;
        return this;
    }

    /** Makes everything that follows more see-through; returns the old value for {@link #unfade}. */
    public float fade(float a) {
        float old = fade;
        fade *= Curves.clamp(a);
        return old;
    }

    public void unfade(float old) {
        fade = old;
    }

    // ---------- faces ----------

    /** Colors are 0xRRGGBB, or 0xAARRGGBB to be see-through. */
    private int tint(int color) {
        int a = color >>> 24;
        if (a == 0) a = 255;
        return (fade == 1 ? a : Math.round(a * fade)) << 24 | color & 0xFFFFFF;
    }

    private Faces into(int alpha) {
        return faces[light ? GLOW : alpha < 252 ? GLASS : SOLID];
    }

    private static void corner(Faces f, int i, float x, float y, float z, float u, float v, int color) {
        int c = f.count * 4 + i, o = c * 5;
        float[] a = f.at;
        a[o] = x;
        a[o + 1] = y;
        a[o + 2] = z;
        a[o + 3] = u * PIXEL;
        a[o + 4] = v * PIXEL;
        f.color[c] = color;
    }

    /** All four corners are there; fx, fy and fz are where the face looks. */
    private void finish(Faces f, boolean closed) {
        int i = f.count, k = i * 4, o = i * 20;
        float[] a = f.at, p = f.plane;
        float x = a[o], y = a[o + 1], z = a[o + 2];
        if (least > 0 && sq(a[o + 10] - x) + sq(a[o + 11] - y) + sq(a[o + 12] - z) < least * least) return;
        p[k] = fx;
        p[k + 1] = fy;
        p[k + 2] = fz;
        p[k + 3] = fx * x + fy * y + fz * z;
        f.bright[i] = bright;
        f.closed[i] = closed;
        f.count = i + 1;
    }

    /** Finds out where the sides of the next boxes look. Not simply along the lines of the box: a squeezed one can be crooked. */
    private void directions() {
        rightX = yy * zz - yz * zy;
        rightY = yz * zx - yx * zz;
        rightZ = yx * zy - yy * zx;
        // a mirrored part looks to the other side
        mirrored = rightX * xx + rightY * xy + rightZ * xz < 0;
        float s = mirrored ? -1 : 1;
        rightX *= s;
        rightY *= s;
        rightZ *= s;
        upX = s * (zy * xz - zz * xy);
        upY = s * (zz * xx - zx * xz);
        upZ = s * (zx * xy - zy * xx);
        frontX = s * (xy * yz - xz * yy);
        frontY = s * (xz * yx - xx * yz);
        frontZ = s * (xx * yy - xy * yx);
    }

    private void look(float x, float y, float z) {
        float a = rightX * x + upX * y + frontX * z, b = rightY * x + upY * y + frontY * z, c = rightZ * x + upZ * y + frontZ * z;
        float k = 1 / (float) Math.sqrt(a * a + b * b + c * c);
        fx = a * k;
        fy = b * k;
        fz = c * k;
    }

    /** The next side is the one behind the last one. */
    private void lookBack() {
        fx = -fx;
        fy = -fy;
        fz = -fz;
    }

    /** A box from its lowest corner. */
    public Brush box(float x, float y, float z, float w, float h, float d, int color) {
        int c = tint(color);
        if (c >>> 24 < 3) return this;
        directions();
        block(x, y, z, w, h, d, c);
        return this;
    }

    /** A box, after {@link #directions}. */
    private void block(float x, float y, float z, float w, float h, float d, int c) {
        float px = ox + x * xx + y * yx + z * zx, py = oy + x * xy + y * yy + z * zy, pz = oz + x * xz + y * yz + z * zz;
        // the three ways along its edges
        float wx = w * xx, wy = w * xy, wz = w * xz, hx = h * yx, hy = h * yy, hz = h * yz, dx = d * zx, dy = d * zy, dz = d * zz;
        point(0, px, py, pz);
        point(1, px + wx, py + wy, pz + wz);
        point(2, px + hx, py + hy, pz + hz);
        point(3, px + wx + hx, py + wy + hy, pz + wz + hz);
        point(4, px + dx, py + dy, pz + dz);
        point(5, px + wx + dx, py + wy + dy, pz + wz + dz);
        point(6, px + hx + dx, py + hy + dy, pz + hz + dz);
        point(7, px + wx + hx + dx, py + wy + hy + dy, pz + wz + hz + dz);
        // where on the pattern: always whole pixels, different for every box, the same in every frame
        int s = Math.abs(Math.round(x * 7 + y * 13 + z * 5 + w * 3));
        Faces f = into(c >>> 24);
        look(0, 0, 1);
        side(f, 6, 7, 5, 4, w, h, s, c);
        lookBack();
        side(f, 3, 2, 0, 1, w, h, s + 3, c);
        look(1, 0, 0);
        side(f, 7, 3, 1, 5, d, h, s + 5, c);
        lookBack();
        side(f, 2, 6, 4, 0, d, h, s + 7, c);
        look(0, 1, 0);
        side(f, 2, 3, 7, 6, w, d, s + 2, c);
        lookBack();
        side(f, 4, 5, 1, 0, w, d, s + 9, c);
    }

    private void point(int i, float x, float y, float z) {
        float[] c = corners;
        i *= 3;
        c[i] = x;
        c[i + 1] = y;
        c[i + 2] = z;
    }

    /** One side of a box between four of its corners. */
    private void side(Faces f, int a, int b, int c, int d, float w, float h, int seed, int color) {
        f.grow();
        Pic pic = skin;
        if (w > pic.w) w = pic.w;
        if (h > pic.h) h = pic.h;
        float u = pic.u + Math.min(seed % 16, pic.w - w), v = pic.v + Math.min(seed / 5 % 16, pic.h - h);
        float left = u * PIXEL, right = (u + w) * PIXEL, top = v * PIXEL, low = (v + h) * PIXEL;
        // in a mirrored part (the other wing) the corners have to go around the other way, or the game lights the wrong side
        if (mirrored) {
            int e = a;
            a = d;
            d = e;
            e = b;
            b = c;
            c = e;
            float o = top;
            top = low;
            low = o;
        }
        float[] at = f.at, p = corners;
        int o = f.count * 20, k = f.count * 4;
        a *= 3;
        at[o] = p[a];
        at[o + 1] = p[a + 1];
        at[o + 2] = p[a + 2];
        at[o + 3] = left;
        at[o + 4] = top;
        b *= 3;
        at[o + 5] = p[b];
        at[o + 6] = p[b + 1];
        at[o + 7] = p[b + 2];
        at[o + 8] = right;
        at[o + 9] = top;
        c *= 3;
        at[o + 10] = p[c];
        at[o + 11] = p[c + 1];
        at[o + 12] = p[c + 2];
        at[o + 13] = right;
        at[o + 14] = low;
        d *= 3;
        at[o + 15] = p[d];
        at[o + 16] = p[d + 1];
        at[o + 17] = p[d + 2];
        at[o + 18] = left;
        at[o + 19] = low;
        int[] colors = f.color;
        colors[k] = colors[k + 1] = colors[k + 2] = colors[k + 3] = color;
        finish(f, true);
    }

    /** A box that stands on y, with its middle at x and z. */
    public Brush on(float x, float y, float z, float w, float h, float d, int color) {
        return box(x - w / 2, y, z - d / 2, w, h, d, color);
    }

    /** A box around its middle. */
    public Brush cube(float x, float y, float z, float w, float h, float d, int color) {
        return box(x - w / 2, y - h / 2, z - d / 2, w, h, d, color);
    }

    public Brush cube(float x, float y, float z, float s, int color) {
        return box(x - s / 2, y - s / 2, z - s / 2, s, s, s, color);
    }

    /** A box that gets wider or thinner towards the top; w1 and d1 of 0 make a point. */
    public void taper(float x, float y, float z, float w0, float d0, float h, float w1, float d1, int color) {
        int c = tint(color);
        if (c >>> 24 < 3) return;
        directions();
        for (int i = 0; i < 8; i++) {
            boolean top = (i & 2) != 0;
            float w = (top ? w1 : w0) / 2, d = (top ? d1 : d0) / 2;
            float a = (i & 1) == 0 ? x - w : x + w, b = top ? y + h : y, e = (i & 4) == 0 ? z - d : z + d;
            point(i, ox + a * xx + b * yx + e * zx, oy + a * xy + b * yy + e * zy, oz + a * xz + b * yz + e * zz);
        }
        int s = Math.abs(Math.round(x * 7 + y * 13 + z * 5 + w0 * 3));
        float nz = (d0 - d1) / 2, nx = (w0 - w1) / 2;
        Faces f = into(c >>> 24);
        look(0, nz, h);
        side(f, 6, 7, 5, 4, w0, h, s, c);
        look(0, nz, -h);
        side(f, 3, 2, 0, 1, w0, h, s + 3, c);
        look(h, nx, 0);
        side(f, 7, 3, 1, 5, d0, h, s + 5, c);
        look(-h, nx, 0);
        side(f, 2, 6, 4, 0, d0, h, s + 7, c);
        look(0, 1, 0);
        if (w1 > 0.02f && d1 > 0.02f) side(f, 2, 3, 7, 6, w1, d1, s + 2, c);
        lookBack();
        if (w0 > 0.02f && d0 > 0.02f) side(f, 4, 5, 1, 0, w0, d0, s + 9, c);
    }

    /** A square ring that stands on y: r is half of the space inside. */
    public Brush ring(float y, float h, float r, float thick, int color) {
        float o = r + thick;
        box(-o, y, r, o * 2, h, thick, color);
        box(-o, y, -o, o * 2, h, thick, color);
        box(-o, y, -r, thick, h, r * 2, color);
        box(r, y, -r, thick, h, r * 2, color);
        return this;
    }

    /** Turns so that z points into a direction. */
    public Brush aim(float dx, float dy, float dz) {
        float flat = (float) Math.sqrt(dx * dx + dz * dz), len = (float) Math.sqrt(flat * flat + dy * dy);
        if (len <= 1e-4f) return this;
        // around y and then up or down; the sides of the triangle are the sine and cosine of both turns
        if (flat > 1e-6f) turnY(dx / flat, dz / flat);
        return turnX(-dy / len, flat / len);
    }

    /** A bar from one point to another. */
    public void bar(float x0, float y0, float z0, float x1, float y1, float z1, float w, int color) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-4f) return;
        push().move(x0, y0, z0).aim(dx, dy, dz);
        box(-w / 2, -w / 2, 0, w, w, len, color);
        pop();
    }

    /** Any four corners, going around, each with its own color. */
    public void quad(float ax, float ay, float az, int ca, float bx, float by, float bz, int cb,
                     float dx, float dy, float dz, int cd, float ex, float ey, float ez, int ce) {
        int a = tint(ca), b = tint(cb), c = tint(cd), d = tint(ce);
        // 1 stands for "fades to nothing", nobody can see it
        if ((a | b | c | d) >>> 24 <= 1) return;
        Faces f = faces[light ? GLOW : GLASS];
        f.grow();
        float px = bx - ax, py = by - ay, pz = bz - az, qx = ex - ax, qy = ey - ay, qz = ez - az;
        float x = py * qz - pz * qy, y = pz * qx - px * qz, z = px * qy - py * qx;
        fx = x * xx + y * yx + z * zx;
        fy = x * xy + y * yy + z * zy;
        fz = x * xz + y * yz + z * zz;
        float len = fx * fx + fy * fy + fz * fz;
        if (len < 1e-9f) {
            fx = fz = 0;
            fy = 1;
        } else {
            float k = 1 / (float) Math.sqrt(len);
            fx *= k;
            fy *= k;
            fz *= k;
        }
        put(f, 0, ax, ay, az, SMOOTH.u + 4, SMOOTH.v + 4, a);
        put(f, 1, bx, by, bz, SMOOTH.u + 5, SMOOTH.v + 4, b);
        put(f, 2, dx, dy, dz, SMOOTH.u + 5, SMOOTH.v + 5, c);
        put(f, 3, ex, ey, ez, SMOOTH.u + 4, SMOOTH.v + 5, d);
        finish(f, false);
    }

    private void put(Faces f, int i, float x, float y, float z, float u, float v, int color) {
        corner(f, i, ox + x * xx + y * yx + z * zx, oy + x * xy + y * yy + z * zy, oz + x * xz + y * yz + z * zz, u, v, color);
    }

    // ---------- pictures made of pixels ----------

    /** Every picture joined to as few rectangles as possible: x, y, width, height and letter of each. */
    private static final Map<String[], int[]> JOINED = Collections.synchronizedMap(new IdentityHashMap<>());

    private static int[] join(String[] rows) {
        int h = rows.length, n = 0;
        int[] out = new int[16 * 5];
        boolean[][] done = new boolean[h][];
        for (int y = 0; y < h; y++) done[y] = new boolean[rows[y].length()];
        for (int y = 0; y < h; y++) for (int x = 0; x < rows[y].length(); x++) {
            char c = rows[y].charAt(x);
            if (done[y][x] || c == '.' || c == ' ') continue;
            int w = 1, d = 1;
            while (x + w < rows[y].length() && rows[y].charAt(x + w) == c && !done[y][x + w]) w++;
            down:
            while (y + d < h && x + w <= rows[y + d].length()) {
                for (int k = x; k < x + w; k++) if (rows[y + d].charAt(k) != c || done[y + d][k]) break down;
                d++;
            }
            for (int j = y; j < y + d; j++) for (int k = x; k < x + w; k++) done[j][k] = true;
            if (n + 5 > out.length) out = Arrays.copyOf(out, out.length * 2);
            out[n] = x;
            out[n + 1] = h - y - d;
            out[n + 2] = w;
            out[n + 3] = d;
            out[n + 4] = c;
            n += 5;
        }
        return Arrays.copyOf(out, n);
    }

    /**
     * A picture that is written in the code and stands upright, looking to +z. Every text is a row of pixels from
     * the top to the bottom, 'a' is the first color, 'b' the second one and so on, a dot is empty. Capital letters
     * shine in the dark. x and y are the lower left corner, s is the size of a pixel. With a depth of 0 it is flat,
     * is only seen from the front and costs one side for each rectangle of one color; otherwise it is made of boxes
     * that reach from z to z + depth. Keep the rows in a static final field: they are looked up by it.
     */
    public Brush pixels(String[] rows, float x, float y, float z, float s, float depth, int... colors) {
        int[] r = JOINED.computeIfAbsent(rows, Brush::join);
        boolean shone = bright;
        directions();
        for (int i = 0; i < r.length; i += 5) {
            char letter = (char) r[i + 4];
            boolean big = letter >= 'A' && letter <= 'Z';
            int c = tint(colors[letter - (big ? 'A' : 'a')]);
            if (c >>> 24 < 3) continue;
            float px = x + r[i] * s, py = y + r[i + 1] * s, w = r[i + 2] * s, h = r[i + 3] * s;
            bright = shone || big;
            if (depth != 0) {
                block(px, py, z, w, h, depth, c);
                continue;
            }
            for (int k = 0; k < 4; k++) {
                float a = k == 1 || k == 2 ? px + w : px, b = k < 2 ? py + h : py;
                point(k, ox + a * xx + b * yx + z * zx, oy + a * xy + b * yy + z * zy, oz + a * xz + b * yz + z * zz);
            }
            look(0, 0, 1);
            side(into(c >>> 24), 0, 1, 2, 3, w, h, r[i] * 5 + r[i + 1] * 3, c);
        }
        bright = shone;
        return this;
    }

    /** A flat rectangle that stands upright and looks to +z, from its lower left corner. */
    public Brush rect(float x, float y, float z, float w, float h, int color) {
        int c = tint(color);
        if (c >>> 24 < 3) return this;
        directions();
        for (int k = 0; k < 4; k++) {
            float a = k == 1 || k == 2 ? x + w : x, b = k < 2 ? y + h : y;
            point(k, ox + a * xx + b * yx + z * zx, oy + a * xy + b * yy + z * zy, oz + a * xz + b * yz + z * zz);
        }
        look(0, 0, 1);
        side(into(c >>> 24), 0, 1, 2, 3, w, h, Math.abs(Math.round(x * 7 + y * 13)), c);
        return this;
    }

    /** A picture that stands upright with its middle at 0, 0, seen from both sides. */
    public Brush pic(Pic s, float w, float h, int color) {
        return pic(s, -w / 2, -h / 2, w, h, 0, color);
    }

    /** A picture from its lower left corner, at a depth. Its edges are soft, so it counts as see-through. */
    public Brush pic(Pic s, float x, float y, float w, float h, float z, int color) {
        int c = tint(color);
        if (c >>> 24 < 3) return this;
        Faces f = faces[light ? GLOW : GLASS];
        f.grow();
        // lit from above from both sides, otherwise pictures get dark when they turn
        fx = fz = 0;
        fy = 1;
        put(f, 0, x, y + h, z, s.u, s.v, c);
        put(f, 1, x + w, y + h, z, s.u + s.w, s.v, c);
        put(f, 2, x + w, y, z, s.u + s.w, s.v + s.h, c);
        put(f, 3, x, y, z, s.u, s.v + s.h, c);
        finish(f, false);
        return this;
    }

    /** A picture with some thickness, like an item in the hand. */
    public Brush thick(Pic s, float size, float depth, int color) {
        int dark = Curves.mix(color, 0, 0.35f);
        for (int i = 0; i < 4; i++) {
            float z = depth * (i / 3f - 0.5f);
            pic(s, -size / 2, -size / 2, size, size, z, i == 0 || i == 3 ? color : dark);
        }
        return this;
    }

    /** A picture that lies on the ground. */
    public Brush flat(Pic s, float y, float size, int color) {
        push();
        move(0, y, 0);
        turnX(-90);
        pic(s, size, size, color);
        return pop();
    }

    // ---------- round bodies ----------

    private static final float[][] CIRCLES = new float[65][];
    /** See {@link #shape} and {@link #arc}. */
    private static final Map<Long, float[]> SHAPES = new ConcurrentHashMap<>();
    private static final float[][][] ARCS = new float[2][33][];
    /** Where directions go in the place of the next parts: not the same as points when something is squeezed. */
    private float nxx, nxy, nxz, nyx, nyy, nyz, nzx, nzy, nzz;
    /** Room for the outline, for two rows of corners, for a pipe and its ends, and for one face. It is used again and again. */
    private float[] outR = new float[16], outY = new float[16], rowA = new float[33 * 6], rowB = new float[33 * 6], rings = new float[0], ends = new float[0];
    private final float[] spot = new float[4 * 6];
    /** How many pixels of the pattern lie on one unit. */
    private float grain = 1, curl;
    /** The next models are far away: half as many sides are enough. */
    boolean rough;

    /** Sine and cosine of all corners of a circle. */
    private static float[] circle(int sides) {
        float[] c = sides < CIRCLES.length ? CIRCLES[sides] : null;
        if (c == null) {
            c = new float[sides * 2 + 2];
            for (int i = 0; i <= sides; i++) {
                c[i * 2] = sin(360f * i / sides);
                c[i * 2 + 1] = cos(360f * i / sides);
            }
            if (sides < CIRCLES.length) CIRCLES[sides] = c;
        }
        return c;
    }

    /**
     * The corners of a body that is 1 wide and more like a square the bigger the power is; 2 is a circle. For each
     * corner x and z, and where the surface looks there. These powers are slow, so every shape is only worked out once.
     */
    private static float[] shape(int sides, float power) {
        if (power <= 2.01f) power = 2;
        long key = (long) sides << 32 | Float.floatToIntBits(power);
        float[] s = SHAPES.get(key);
        if (s != null) return s;
        float[] c = circle(sides);
        s = new float[(sides + 1) * 4];
        for (int i = 0, o = 0; i <= sides; i++, o += 4) {
            float x = c[i * 2], z = c[i * 2 + 1];
            if (power == 2) {
                s[o] = s[o + 2] = x;
                s[o + 1] = s[o + 3] = z;
                continue;
            }
            float a = (float) Math.pow(Math.abs(x), power - 1), b = (float) Math.pow(Math.abs(z), power - 1);
            float far = (float) Math.pow(a * Math.abs(x) + b * Math.abs(z), -1 / power), len = (float) Math.sqrt(a * a + b * b);
            s[o] = x * far;
            s[o + 1] = z * far;
            s[o + 2] = Math.signum(x) * a / len;
            s[o + 3] = Math.signum(z) * b / len;
        }
        // somebody may let the power change all the time
        if (SHAPES.size() > 400) SHAPES.clear();
        SHAPES.put(key, s);
        return s;
    }

    /** Gets ready for a round body. True if it is in a mirrored part: then its corners have to go around the other way. */
    private boolean turned() {
        directions();
        nxx = rightX;
        nxy = rightY;
        nxz = rightZ;
        nyx = upX;
        nyy = upY;
        nyz = upZ;
        nzx = frontX;
        nzy = frontY;
        nzz = frontZ;
        return mirrored;
    }

    /** Bends the next round bodies up at their left and right, like the brim of a cowboy hat; 0 for straight again. */
    public Brush curl(float up) {
        curl = up;
        return this;
    }

    /** How much bigger the next parts are drawn than they say. */
    private float scale() {
        return (float) Math.cbrt(Math.abs(xx * (yy * zz - yz * zy) + xy * (yz * zx - yx * zz) + xz * (yx * zy - yy * zx)));
    }

    /** As many sides as a circle needs to look round. */
    private static int sides(float r) {
        return r < 0.6f ? 6 : r < 1.3f ? 8 : r < 2.6f ? 12 : r < 5.6f ? 16 : r < 14 ? 24 : 32;
    }

    /**
     * Turns an outline around the y axis, like clay on a wheel. The outline goes around the body from the
     * bottom to the top as pairs of radius and height; what is right of the way is outside.
     *
     * @param smooth the bands flow into each other, like on a ball
     * @param colors one for every band, from the start again if there are less
     */
    public Brush lathe(int sides, boolean smooth, float[] outline, int... colors) {
        return lathe(sides, 0, sides, smooth, outline, colors);
    }

    /** Only a part of the turned body: from one side to another one. Side 0 is in front, then it goes to +x; numbers below 0 are fine. */
    public Brush lathe(int sides, int from, int to, boolean smooth, float[] outline, int... colors) {
        return lathe(sides, from, to, smooth, outline, null, colors);
    }

    /**
     * A turned body that can be more like a square with soft corners, so that it fits on a head: square has one number
     * for every point of the outline, 2 is a circle and 6 nearly a square.
     */
    public Brush lathe(int sides, int from, int to, boolean smooth, float[] outline, float[] square, int... colors) {
        if (rough && sides >= 12 && ((sides | from | to) & 1) == 0) {
            sides /= 2;
            from /= 2;
            to /= 2;
        }
        int n = outline.length / 2;
        if (outR.length < n) {
            outR = new float[n * 2];
            outY = new float[n * 2];
        }
        float[] nr = outR, ny = outY;
        // where every band looks: a quarter turn away from its way
        for (int k = 0; k < n - 1; k++) {
            float dr = outline[k * 2 + 2] - outline[k * 2], dy = outline[k * 2 + 3] - outline[k * 2 + 1], len = (float) Math.sqrt(dr * dr + dy * dy);
            nr[k] = len < 1e-5f ? 0 : dy / len;
            ny[k] = len < 1e-5f ? 0 : -dr / len;
        }
        if (smooth) {
            // at a point it looks to where its two bands look together; a point on the axis looks along it
            boolean loop = Math.abs(outline[0] - outline[n * 2 - 2]) + Math.abs(outline[1] - outline[n * 2 - 1]) < 1e-4f;
            float lr = loop ? nr[n - 2] : nr[0], ly = loop ? ny[n - 2] : ny[0], fr = nr[0], fy = ny[0];
            for (int k = 0; k < n; k++) {
                float r = k < n - 1 ? nr[k] : loop ? fr : lr, y = k < n - 1 ? ny[k] : loop ? fy : ly;
                float a = lr + r, b = ly + y, len = (float) Math.sqrt(a * a + b * b);
                lr = r;
                ly = y;
                if (outline[k * 2] < 1e-4f) {
                    a = 0;
                    len = Math.abs(b);
                }
                nr[k] = len < 1e-5f ? r : a / len;
                ny[k] = len < 1e-5f ? y : b / len;
            }
        }
        int turn = turned() ? 3 : 0, steps = to - from;
        if (rowA.length < (steps + 1) * 6) {
            rowA = new float[(steps + 1) * 6];
            rowB = new float[(steps + 1) * 6];
        }
        // the corners at the lower and at the upper edge of a band; smooth bands share them
        float[] low = rowA, high = rowB;
        boolean ready = false;
        for (int k = 0; k < n - 1; k++) {
            int color = tint(colors[k % colors.length]);
            float r0 = outline[k * 2], y0 = outline[k * 2 + 1], r1 = outline[k * 2 + 2], y1 = outline[k * 2 + 3];
            if (color >>> 24 < 3 || r0 < 1e-4f && r1 < 1e-4f) {
                ready = false;
                continue;
            }
            Faces f = into(color >>> 24);
            float w = Math.min(skin.w, 6.2832f * grain * Math.max(r0, r1) / sides), h = Math.min(skin.h, grain * (float) Math.sqrt((r1 - r0) * (r1 - r0) + (y1 - y0) * (y1 - y0)));
            float v = skin.v + Math.min(Math.abs(Math.round(y0 * 5 + r0 * 3)) % 16, skin.h - h);
            int next = smooth ? k + 1 : k;
            if (!ready) row(low, shape(sides, square == null ? 2 : square[k]), sides, from, steps, r0, y0, nr[k], ny[k]);
            row(high, shape(sides, square == null ? 2 : square[k + 1]), sides, from, steps, r1, y1, nr[next], ny[next]);
            for (int i = 0, o = 0; i < steps; i++, o += 6) {
                float u = skin.u + (w >= skin.w ? 0 : Math.floorMod(from + i, sides) * w % (skin.w - w));
                f.grow();
                f.rounded(f.count);
                take(f, turn, high, o, u, v, color);
                take(f, 1 ^ turn, high, o + 6, u + w, v, color);
                take(f, 2 ^ turn, low, o + 6, u + w, v + h, color);
                take(f, 3 ^ turn, low, o, u, v + h, color);
                closeRound(f);
            }
            float[] swap = low;
            low = high;
            high = swap;
            ready = smooth;
        }
        return this;
    }

    /** All corners of a turned body at one height. */
    private void row(float[] out, float[] shape, int sides, int from, int steps, float r, float y, float nr, float ny) {
        for (int i = 0, o = 0; i <= steps; i++, o += 6) {
            int c = Math.floorMod(from + i, sides) * 4;
            place(out, o, shape[c] * r, y, shape[c + 1] * r, shape[c + 2] * nr, ny, shape[c + 3] * nr);
        }
    }

    /** Puts one corner of a round body into place: where it is, and where the surface looks there. */
    private void place(float[] out, int o, float x, float y, float z, float nx, float ny, float nz) {
        if (curl != 0) {
            y += curl * x * x;
            nx -= 2 * curl * x * ny;
        }
        out[o] = ox + x * xx + y * yx + z * zx;
        out[o + 1] = oy + x * xy + y * yy + z * zy;
        out[o + 2] = oz + x * xz + y * yz + z * zz;
        float a = nx * nxx + ny * nyx + nz * nzx, b = nx * nxy + ny * nyy + nz * nzy, c = nx * nxz + ny * nyz + nz * nzz;
        float len = (float) Math.sqrt(a * a + b * b + c * c), k = len > 1e-12f ? 1 / len : 1;
        out[o + 3] = a * k;
        out[o + 4] = b * k;
        out[o + 5] = c * k;
    }

    /** Gives a corner that was put into place to a face. */
    private static void take(Faces f, int i, float[] from, int o, float u, float v, int color) {
        corner(f, i, from[o], from[o + 1], from[o + 2], u, v, color);
        int e = (f.count * 4 + i) * 3;
        float[] n = f.normal;
        n[e] = from[o + 3];
        n[e + 1] = from[o + 4];
        n[e + 2] = from[o + 5];
    }

    /** A shell around the head, from one side to another one of 24: a cube with soft corners. */
    public Brush wrap(int from, int to, boolean smooth, float[] outline, int... colors) {
        float[] square = new float[outline.length / 2];
        Arrays.fill(square, 5);
        return lathe(24, from, to, smooth, outline, square, colors);
    }

    /** How far the edge of a body with soft corners is away in a direction. */
    public static float edge(float degrees, float r, float square) {
        return r * (float) Math.pow(Math.pow(Math.abs(sin(degrees)), square) + Math.pow(Math.abs(cos(degrees)), square), -1 / square);
    }

    /** The face itself looks to where its corners look together, but exactly square to its surface. */
    private void closeRound(Faces f) {
        int o = f.count * 20, q = f.count * 12;
        float[] a = f.at, e = f.normal;
        // the two diagonals: they work even if two corners are the same point
        float ax = a[o + 10] - a[o], ay = a[o + 11] - a[o + 1], az = a[o + 12] - a[o + 2], bx = a[o + 15] - a[o + 5], by = a[o + 16] - a[o + 6], bz = a[o + 17] - a[o + 7];
        float x = ay * bz - az * by, y = az * bx - ax * bz, z = ax * by - ay * bx, len = x * x + y * y + z * z;
        if (len < 1e-10f) return;
        float k = 1 / (float) Math.sqrt(len);
        if (x * (e[q] + e[q + 3] + e[q + 6] + e[q + 9]) + y * (e[q + 1] + e[q + 4] + e[q + 7] + e[q + 10]) + z * (e[q + 2] + e[q + 5] + e[q + 8] + e[q + 11]) < 0) k = -k;
        fx = x * k;
        fy = y * k;
        fz = z * k;
        finish(f, true);
    }

    /** A round post that stands on y. */
    public Brush can(float x, float y, float z, float r, float h, int color) {
        return cone(x, y, z, r, h, r, color);
    }

    /** A round post that gets wider or thinner; a radius of 0 makes a point. */
    public Brush cone(float x, float y, float z, float r0, float h, float r1, int color) {
        push().move(x, y, z);
        lathe(sides(Math.max(r0, r1)), false, new float[]{0, 0, r0, 0, r1, h, 0, h}, color);
        return pop();
    }

    /** A round band around the y axis with flat sides: r is the space inside. */
    public Brush band(float y, float h, float r, float thick, int color) {
        float o = r + thick;
        return lathe(sides(o), false, new float[]{r, y, o, y, o, y + h, r, y + h, r, y}, color);
    }

    /** A ring like a donut around the y axis. */
    public Brush hoop(float y, float r, float thick, int color) {
        return hoop(sides(r), y, r, thick, color);
    }

    public Brush hoop(int sides, float y, float r, float thick, int... colors) {
        return lathe(sides, true, ringOutline(y, r, thick), colors);
    }

    /** A part of a donut, from one side to another one. */
    public Brush arch(int sides, int from, int to, float y, float r, float thick, int... colors) {
        return lathe(sides, from, to, true, ringOutline(y, r, thick), colors);
    }

    /** A donut that follows the head: square as in {@link #lathe}. */
    public Brush trim(float y, float r, float thick, float square, int... colors) {
        float[] o = ringOutline(y, r, thick), q = new float[o.length / 2];
        Arrays.fill(q, square);
        return lathe(24, 0, 24, true, o, q, colors);
    }

    private static float[] ringOutline(float y, float r, float thick) {
        int n = thick < 0.45f ? 6 : 8;
        float[] o = new float[n * 2 + 2];
        for (int i = 0; i <= n; i++) {
            float a = 360f * (i % n) / n - 180;
            o[i * 2] = r + thick * cos(a);
            o[i * 2 + 1] = y + thick * sin(a);
        }
        return o;
    }

    /** A ball. With more than one color it has stripes, from the bottom to the top. */
    public Brush ball(float x, float y, float z, float r, int... colors) {
        return ball(x, y, z, r, r, r, colors);
    }

    /** An egg: how far it reaches to the sides, up and to the front. */
    public Brush ball(float x, float y, float z, float rx, float ry, float rz, int... colors) {
        float big = scale(), wide = Math.max(rx, rz) * big, r = Math.max(wide, ry * big);
        push().move(x, y, z).size(rx, ry, rz);
        part(sides(wide), Math.max(colors.length, r < 0.7f ? 3 : r < 1.6f ? 4 : r < 3 ? 6 : 8), false, (rx + ry) / 2, colors);
        return pop();
    }

    /** The upper half of a ball, open below. */
    public Brush dome(float x, float y, float z, float r, float h, int... colors) {
        float wide = r * scale();
        push().move(x, y, z).size(r, h, r);
        part(sides(wide), Math.max(colors.length, wide < 2 ? 3 : 5), true, (r + h) / 2, colors);
        return pop();
    }

    /** The outline of a ball with radius 1, or only of its upper half. */
    private static float[] arc(boolean half, int bands) {
        float[][] known = ARCS[half ? 1 : 0];
        if (bands < known.length && known[bands] != null) return known[bands];
        float[] o = new float[bands * 2 + 2];
        for (int i = 0; i <= bands; i++) {
            float a = lerp(half ? 0 : -90, 90, i / (float) bands);
            o[i * 2] = Math.abs(a) > 89.9f ? 0 : cos(a);
            o[i * 2 + 1] = sin(a);
        }
        if (bands < known.length) known[bands] = o;
        return o;
    }

    /** A ball with radius 1, or its upper half. */
    private void part(int sides, int bands, boolean half, float size, int[] colors) {
        int[] all = colors;
        if (colors.length > 1 && colors.length != bands) {
            all = new int[bands];
            for (int i = 0; i < bands; i++) all[i] = colors[i * colors.length / bands];
        }
        // the pattern is as big as the ball, not as the ball of radius 1
        grain = size;
        lathe(sides, true, arc(half, bands), all);
        grain = 1;
    }

    /** A round rod from one point to another. */
    public Brush rod(float x0, float y0, float z0, float x1, float y1, float z1, float r, int color) {
        return pipe(r < 0.45f ? 6 : 8, new float[]{x0, y0, z0, r, x1, y1, z1, r}, color);
    }

    /**
     * A round, bent pipe through points of x, y, z and radius. A radius of 0 at an end makes a point.
     *
     * @param colors one for every piece, from the start again if there are less
     */
    public Brush pipe(int sides, float[] way, int... colors) {
        if (rough && sides >= 8) sides /= 2;
        int n = way.length / 4, row = (sides + 1) * 6;
        if (rings.length < n * row) rings = new float[n * row];
        if (ends.length < row) ends = new float[row];
        boolean flip = turned();
        int turn = flip ? 3 : 0;
        float[] c = circle(sides), ring = rings;
        // two directions across the way; they turn with it as little as possible
        float ux = 0, uy = 0, uz = 0;
        for (int k = 0; k < n; k++) {
            int a = Math.max(0, k - 1) * 4, b = Math.min(n - 1, k + 1) * 4;
            float tx = way[b] - way[a], ty = way[b + 1] - way[a + 1], tz = way[b + 2] - way[a + 2], len = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
            if (len < 1e-5f) len = 1;
            tx /= len;
            ty /= len;
            tz /= len;
            if (k == 0) {
                boolean steep = Math.abs(ty) > 0.9f;
                ux = steep ? 1 : 0;
                uy = steep ? 0 : 1;
            }
            float d = ux * tx + uy * ty + uz * tz;
            ux -= d * tx;
            uy -= d * ty;
            uz -= d * tz;
            len = Math.max(1e-5f, (float) Math.sqrt(ux * ux + uy * uy + uz * uz));
            ux /= len;
            uy /= len;
            uz /= len;
            float vx = ty * uz - tz * uy, vy = tz * ux - tx * uz, vz = tx * uy - ty * ux, r = way[k * 4 + 3];
            // how fast it gets thinner tilts the surface
            float slope = (way[a + 3] - way[b + 3]) / Math.max(0.01f, (float) Math.sqrt(sq(way[b] - way[a]) + sq(way[b + 1] - way[a + 1]) + sq(way[b + 2] - way[a + 2])));
            for (int i = 0; i <= sides; i++) {
                float s = c[i * 2], e = c[i * 2 + 1], x = ux * e + vx * s, y = uy * e + vy * s, z = uz * e + vz * s;
                float px = way[k * 4] + x * r, py = way[k * 4 + 1] + y * r, pz = way[k * 4 + 2] + z * r;
                place(ring, k * row + i * 6, px, py, pz, x + tx * slope, y + ty * slope, z + tz * slope);
                if (k != 0 && k != n - 1) continue;
                int o = (k == 0 ? 0 : (sides + 1) * 3) + i * 3;
                ends[o] = px;
                ends[o + 1] = py;
                ends[o + 2] = pz;
            }
        }
        for (int k = 0; k < n - 1; k++) {
            int color = tint(colors[k % colors.length]);
            if (color >>> 24 < 3) continue;
            Faces f = into(color >>> 24);
            float w = Math.min(skin.w, Math.max(0.5f, 6.2832f * Math.max(way[k * 4 + 3], way[k * 4 + 7]) / sides));
            float h = Math.min(skin.h, (float) Math.sqrt(sq(way[k * 4 + 4] - way[k * 4]) + sq(way[k * 4 + 5] - way[k * 4 + 1]) + sq(way[k * 4 + 6] - way[k * 4 + 2])));
            for (int i = 0; i < sides; i++) {
                float u = skin.u + i * w % (skin.w - w), v = skin.v + Math.min(k * 5 % 16, skin.h - h);
                int low = k * row + i * 6, high = low + row;
                f.grow();
                f.rounded(f.count);
                take(f, turn, ring, high, u, v, color);
                take(f, 1 ^ turn, ring, high + 6, u + w, v, color);
                take(f, 2 ^ turn, ring, low + 6, u + w, v + h, color);
                take(f, 3 ^ turn, ring, low, u, v + h, color);
                closeRound(f);
            }
        }
        for (int end = 0; end < 2; end++) {
            int k = end == 0 ? 0 : n - 1, o = k * 4, q = (end == 0 ? 1 : n - 2) * 4, first = end == 0 ? 0 : (sides + 1) * 3;
            if (way[o + 3] < 0.05f) continue;
            int color = tint(colors[(end == 0 ? 0 : n - 2) % colors.length]);
            if (color >>> 24 < 3) continue;
            Faces f = into(color >>> 24);
            float nx = way[o] - way[q], ny = way[o + 1] - way[q + 1], nz = way[o + 2] - way[q + 2];
            int back = flip == (end == 0) ? 3 : 0;
            place(spot, 0, way[o], way[o + 1], way[o + 2], nx, ny, nz);
            for (int i = 0; i < sides; i += 2) {
                // two sides at a time; with an odd number the last one is alone
                int a = first + i * 3, e = first + Math.min(i + 2, sides) * 3;
                place(spot, 6, ends[a], ends[a + 1], ends[a + 2], nx, ny, nz);
                place(spot, 12, ends[a + 3], ends[a + 4], ends[a + 5], nx, ny, nz);
                place(spot, 18, ends[e], ends[e + 1], ends[e + 2], nx, ny, nz);
                f.grow();
                f.rounded(f.count);
                take(f, back, spot, 0, skin.u + 2, skin.v + 2, color);
                take(f, 1 ^ back, spot, 6, skin.u + 3, skin.v + 2, color);
                take(f, 2 ^ back, spot, 12, skin.u + 3, skin.v + 3, color);
                take(f, 3 ^ back, spot, 18, skin.u + 2, skin.v + 3, color);
                closeRound(f);
            }
        }
        return this;
    }

    private static float sq(float v) {
        return v * v;
    }

    // ---------- light ----------

    /** The wall of a tube with n sides, from radius r0 at y0 to r1 at y1. */
    public void tube(int sides, float y0, float r0, int c0, float y1, float r1, int c1) {
        float[] c = circle(sides);
        for (int i = 0; i < sides * 2; i += 2) {
            float s = c[i], e = c[i + 1], s1 = c[i + 2], e1 = c[i + 3];
            quad(e * r0, y0, s * r0, c0, e1 * r0, y0, s1 * r0, c0, e1 * r1, y1, s1 * r1, c1, e * r1, y1, s * r1, c1);
        }
    }

    /** A flat ring at y, from radius r0 to r1. */
    public void disc(int sides, float y, float r0, int c0, float r1, int c1) {
        tube(sides, y, r0, c0, y, r1, c1);
    }

    /** Soft light around a point. Three discs through each other, so it looks round from every side. */
    public void glow(float x, float y, float z, float size, int rgb, float power) {
        boolean l = light;
        light = true;
        int a = Curves.alpha(rgb, power * 0.5f), b = Curves.alpha(rgb, power * 0.2f), c = 0x01000000 | rgb & 0xFFFFFF;
        push();
        move(x, y, z);
        for (int i = 0; i < 3; i++) {
            disc(8, 0, 0, a, size * 0.2f, b);
            disc(8, 0, size * 0.2f, b, size * 0.5f, c);
            if (i == 0) turnX(90);
            else turnZ(90);
        }
        pop();
        light = l;
    }
}
