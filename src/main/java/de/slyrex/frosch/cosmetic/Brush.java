package de.slyrex.frosch.cosmetic;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Arrays;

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
    private final Matrix4f[] stack = new Matrix4f[16];
    private int depth;
    private Matrix4f m = new Matrix4f();
    private Pic skin = GRAIN;
    private boolean bright, light;
    private float fade = 1;
    private final Vector3f p = new Vector3f(), n = new Vector3f();
    /** The corners of the box that is being made; where its right, upper and front side look; whether it is in a mirrored part. */
    private final float[] cx = new float[8], cy = new float[8], cz = new float[8];
    private final Vector3f right = new Vector3f(), up = new Vector3f(), front = new Vector3f();
    private boolean mirrored;

    public Brush() {
        for (int i = 0; i < stack.length; i++) stack[i] = new Matrix4f();
    }

    /** Starts again with an empty model. */
    public Brush clear() {
        for (Faces f : faces) f.count = 0;
        m.identity();
        depth = 0;
        skin = GRAIN;
        bright = light = false;
        fade = 1;
        curl = 0;
        return this;
    }

    // ---------- place and look ----------

    public Brush push() {
        stack[depth++].set(m);
        return this;
    }

    public Brush pop() {
        m.set(stack[--depth]);
        return this;
    }

    public Brush move(float x, float y, float z) {
        m.translate(x, y, z);
        return this;
    }

    public Brush turnX(float degrees) {
        m.rotateX((float) Math.toRadians(degrees));
        return this;
    }

    public Brush turnY(float degrees) {
        m.rotateY((float) Math.toRadians(degrees));
        return this;
    }

    public Brush turnZ(float degrees) {
        m.rotateZ((float) Math.toRadians(degrees));
        return this;
    }

    public Brush size(float s) {
        m.scale(s);
        return this;
    }

    public Brush size(float x, float y, float z) {
        m.scale(x, y, z);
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
        return Math.round((a == 0 ? 255 : a) * fade) << 24 | color & 0xFFFFFF;
    }

    private Faces into(int alpha) {
        return faces[light ? GLOW : alpha < 252 ? GLASS : SOLID];
    }

    private void corner(Faces f, int i, float x, float y, float z, float u, float v, int color) {
        int c = f.count * 4 + i, o = c * 5;
        float[] a = f.at;
        a[o] = x;
        a[o + 1] = y;
        a[o + 2] = z;
        a[o + 3] = u / SHEET;
        a[o + 4] = v / SHEET;
        f.color[c] = color;
    }

    /** All four corners are there; n is where the face looks. */
    private void finish(Faces f, boolean closed) {
        int i = f.count * 4, o = f.count * 20;
        f.plane[i] = n.x;
        f.plane[i + 1] = n.y;
        f.plane[i + 2] = n.z;
        f.plane[i + 3] = n.x * f.at[o] + n.y * f.at[o + 1] + n.z * f.at[o + 2];
        f.bright[f.count] = bright;
        f.closed[f.count++] = closed;
    }

    /** Finds out where the sides of the next box look. Not simply along the lines of the box: a squeezed one can be crooked. */
    private void directions() {
        Vector3f x = m.getColumn(0, p), y = m.getColumn(1, n);
        front.set(x).cross(y);
        m.getColumn(2, up);
        right.set(y).cross(up);
        mirrored = right.dot(x) < 0;
        up.cross(x);
        if (!mirrored) return;
        right.negate();
        up.negate();
        front.negate();
    }

    private void look(float x, float y, float z) {
        n.set(right.x * x + up.x * y + front.x * z, right.y * x + up.y * y + front.y * z, right.z * x + up.z * y + front.z * z).normalize();
    }

    /** A box from its lowest corner. */
    public Brush box(float x, float y, float z, float w, float h, float d, int color) {
        int c = tint(color);
        if (c >>> 24 < 3) return this;
        directions();
        m.transformPosition(p.set(x, y, z));
        for (int i = 0; i < 8; i++) {
            float a = (i & 1) * w, b = (i >> 1 & 1) * h, e = (i >> 2) * d;
            cx[i] = p.x + a * m.m00() + b * m.m10() + e * m.m20();
            cy[i] = p.y + a * m.m01() + b * m.m11() + e * m.m21();
            cz[i] = p.z + a * m.m02() + b * m.m12() + e * m.m22();
        }
        // where on the pattern: always whole pixels, different for every box, the same in every frame
        int s = Math.abs(Math.round(x * 7 + y * 13 + z * 5 + w * 3));
        Faces f = into(c >>> 24);
        look(0, 0, 1);
        side(f, 6, 7, 5, 4, w, h, s, c);
        n.negate();
        side(f, 3, 2, 0, 1, w, h, s + 3, c);
        look(1, 0, 0);
        side(f, 7, 3, 1, 5, d, h, s + 5, c);
        n.negate();
        side(f, 2, 6, 4, 0, d, h, s + 7, c);
        look(0, 1, 0);
        side(f, 2, 3, 7, 6, w, d, s + 2, c);
        n.negate();
        side(f, 4, 5, 1, 0, w, d, s + 9, c);
        return this;
    }

    /** One side of a box; n is where it looks. */
    private void side(Faces f, int a, int b, int c, int d, float w, float h, int seed, int color) {
        f.grow();
        w = Math.min(w, skin.w);
        h = Math.min(h, skin.h);
        float u = skin.u + Math.min(seed % 16, skin.w - w), v = skin.v + Math.min(seed / 5 % 16, skin.h - h);
        // in a mirrored part (the other wing) the corners have to go around the other way, or the game lights the wrong side
        int turn = mirrored ? 3 : 0;
        corner(f, turn, cx[a], cy[a], cz[a], u, v, color);
        corner(f, 1 ^ turn, cx[b], cy[b], cz[b], u + w, v, color);
        corner(f, 2 ^ turn, cx[c], cy[c], cz[c], u + w, v + h, color);
        corner(f, 3 ^ turn, cx[d], cy[d], cz[d], u, v + h, color);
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
            float w = ((i & 2) == 0 ? w0 : w1) / 2, d = ((i & 2) == 0 ? d0 : d1) / 2;
            m.transformPosition(p.set((i & 1) == 0 ? x - w : x + w, (i & 2) == 0 ? y : y + h, (i & 4) == 0 ? z - d : z + d));
            cx[i] = p.x;
            cy[i] = p.y;
            cz[i] = p.z;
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
        n.negate();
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
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len > 1e-4f) m.rotateY((float) Math.atan2(dx, dz)).rotateX((float) -Math.asin(Math.max(-1, Math.min(1, dy / len))));
        return this;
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
        n.set(bx - ax, by - ay, bz - az).cross(ex - ax, ey - ay, ez - az);
        m.transformDirection(n);
        if (n.lengthSquared() < 1e-9f) n.set(0, 1, 0);
        n.normalize();
        put(f, 0, ax, ay, az, SMOOTH.u + 4, SMOOTH.v + 4, a);
        put(f, 1, bx, by, bz, SMOOTH.u + 5, SMOOTH.v + 4, b);
        put(f, 2, dx, dy, dz, SMOOTH.u + 5, SMOOTH.v + 5, c);
        put(f, 3, ex, ey, ez, SMOOTH.u + 4, SMOOTH.v + 5, d);
        finish(f, false);
    }

    private void put(Faces f, int i, float x, float y, float z, float u, float v, int color) {
        m.transformPosition(p.set(x, y, z));
        corner(f, i, p.x, p.y, p.z, u, v, color);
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
        n.set(0, 1, 0);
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
    private final Matrix3f turned = new Matrix3f();
    /** How many pixels of the pattern lie on one unit. */
    private float grain = 1, curl;
    /** The next models are far away: half as many sides are enough. */
    boolean rough;

    /** Sine and cosine of all corners of a circle. */
    private static float[] circle(int sides) {
        float[] c = CIRCLES[sides];
        if (c == null) {
            c = new float[sides * 2 + 2];
            for (int i = 0; i <= sides; i++) {
                c[i * 2] = sin(360f * i / sides);
                c[i * 2 + 1] = cos(360f * i / sides);
            }
            CIRCLES[sides] = c;
        }
        return c;
    }

    /** Bends the next round bodies up at their left and right, like the brim of a cowboy hat; 0 for straight again. */
    public Brush curl(float up) {
        curl = up;
        return this;
    }

    /** How much bigger the next parts are drawn than they say. */
    private float scale() {
        return (float) Math.cbrt(Math.abs(m.determinant3x3()));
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
        float[] nr = new float[n], ny = new float[n];
        // where every band looks: a quarter turn away from its way
        for (int k = 0; k < n - 1; k++) {
            float dr = outline[k * 2 + 2] - outline[k * 2], dy = outline[k * 2 + 3] - outline[k * 2 + 1], len = (float) Math.sqrt(dr * dr + dy * dy);
            if (len < 1e-5f) continue;
            nr[k] = dy / len;
            ny[k] = -dr / len;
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
        m.normal(turned);
        boolean flip = m.determinant3x3() < 0;
        float[] c = circle(sides);
        for (int k = 0; k < n - 1; k++) {
            int color = tint(colors[k % colors.length]);
            float r0 = outline[k * 2], y0 = outline[k * 2 + 1], r1 = outline[k * 2 + 2], y1 = outline[k * 2 + 3];
            if (color >>> 24 < 3 || r0 < 1e-4f && r1 < 1e-4f) continue;
            Faces f = into(color >>> 24);
            float w = Math.min(skin.w, 6.2832f * grain * Math.max(r0, r1) / sides), h = Math.min(skin.h, grain * (float) Math.sqrt((r1 - r0) * (r1 - r0) + (y1 - y0) * (y1 - y0)));
            float v = skin.v + Math.min(Math.abs(Math.round(y0 * 5 + r0 * 3)) % 16, skin.h - h);
            int next = smooth ? k + 1 : k;
            float p0 = square == null ? 2 : square[k], p1 = square == null ? 2 : square[k + 1];
            for (int i = from; i < to; i++) {
                int at = Math.floorMod(i, sides) * 2;
                float s0 = c[at], c0 = c[at + 1], s1 = c[at + 2], c1 = c[at + 3];
                float u = skin.u + (w >= skin.w ? 0 : at / 2 * w % (skin.w - w));
                f.grow();
                f.rounded(f.count);
                around(f, 0, flip, s0, c0, p1, r1, y1, nr[next], ny[next], u, v, color);
                around(f, 1, flip, s1, c1, p1, r1, y1, nr[next], ny[next], u + w, v, color);
                around(f, 2, flip, s1, c1, p0, r0, y0, nr[k], ny[k], u + w, v + h, color);
                around(f, 3, flip, s0, c0, p0, r0, y0, nr[k], ny[k], u, v + h, color);
                closeRound(f);
            }
        }
        return this;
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

    /** A point of an outline, turned to a direction. */
    private void around(Faces f, int i, boolean flip, float s, float c, float power, float r, float y, float nr, float ny, float u, float v, int color) {
        if (power <= 2.01f) {
            round(f, i, flip, s * r, y, c * r, u, v, s * nr, ny, c * nr, color);
            return;
        }
        float a = (float) Math.pow(Math.abs(s), power - 1), b = (float) Math.pow(Math.abs(c), power - 1);
        float far = r * (float) Math.pow(a * Math.abs(s) + b * Math.abs(c), -1 / power), len = (float) Math.sqrt(a * a + b * b);
        round(f, i, flip, s * far, y, c * far, u, v, Math.signum(s) * a / len * nr, ny, Math.signum(c) * b / len * nr, color);
    }

    /** One corner of a round body, with the direction the surface looks there. */
    private void round(Faces f, int i, boolean flip, float x, float y, float z, float u, float v, float nx, float ny, float nz, int color) {
        if (flip) i ^= 3;
        if (curl != 0) {
            y += curl * x * x;
            nx -= 2 * curl * x * ny;
        }
        put(f, i, x, y, z, u, v, color);
        turned.transform(n.set(nx, ny, nz));
        float len = n.length();
        if (len > 1e-6f) n.div(len);
        int o = (f.count * 4 + i) * 3;
        f.normal[o] = n.x;
        f.normal[o + 1] = n.y;
        f.normal[o + 2] = n.z;
    }

    /** The face itself looks to where its corners look together, but exactly square to its surface. */
    private void closeRound(Faces f) {
        int o = f.count * 20, q = f.count * 12;
        float[] a = f.at, e = f.normal;
        // the two diagonals: they work even if two corners are the same point
        float ax = a[o + 10] - a[o], ay = a[o + 11] - a[o + 1], az = a[o + 12] - a[o + 2], bx = a[o + 15] - a[o + 5], by = a[o + 16] - a[o + 6], bz = a[o + 17] - a[o + 7];
        n.set(ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx);
        if (n.lengthSquared() < 1e-10f) return;
        n.normalize();
        if (n.x * (e[q] + e[q + 3] + e[q + 6] + e[q + 9]) + n.y * (e[q + 1] + e[q + 4] + e[q + 7] + e[q + 10]) + n.z * (e[q + 2] + e[q + 5] + e[q + 8] + e[q + 11]) < 0) n.negate();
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
        float wide = Math.max(rx, rz) * scale(), r = Math.max(wide, ry * scale());
        push().move(x, y, z).size(rx, ry, rz);
        part(sides(wide), Math.max(colors.length, r < 0.7f ? 3 : r < 1.6f ? 4 : r < 3 ? 6 : 8), -90, 90, (rx + ry) / 2, colors);
        return pop();
    }

    /** The upper half of a ball, open below. */
    public Brush dome(float x, float y, float z, float r, float h, int... colors) {
        float wide = r * scale();
        push().move(x, y, z).size(r, h, r);
        part(sides(wide), Math.max(colors.length, wide < 2 ? 3 : 5), 0, 90, (r + h) / 2, colors);
        return pop();
    }

    /** A part of a ball with radius 1 between two heights in degrees. */
    private void part(int sides, int bands, float low, float high, float size, int[] colors) {
        float[] o = new float[bands * 2 + 2];
        for (int i = 0; i <= bands; i++) {
            float a = lerp(low, high, i / (float) bands);
            o[i * 2] = Math.abs(a) > 89.9f ? 0 : cos(a);
            o[i * 2 + 1] = sin(a);
        }
        int[] all = colors;
        if (colors.length > 1 && colors.length != bands) {
            all = new int[bands];
            for (int i = 0; i < bands; i++) all[i] = colors[i * colors.length / bands];
        }
        // the pattern is as big as the ball, not as the ball of radius 1
        grain = size;
        lathe(sides, true, o, all);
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
        int n = way.length / 4;
        m.normal(turned);
        boolean flip = m.determinant3x3() < 0;
        float[] c = circle(sides), ring = new float[n * (sides + 1) * 6];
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
            len = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
            ux /= len;
            uy /= len;
            uz /= len;
            float vx = ty * uz - tz * uy, vy = tz * ux - tx * uz, vz = tx * uy - ty * ux, r = way[k * 4 + 3];
            // how fast it gets thinner tilts the surface
            float slope = (way[a + 3] - way[b + 3]) / Math.max(0.01f, (float) Math.sqrt(sq(way[b] - way[a]) + sq(way[b + 1] - way[a + 1]) + sq(way[b + 2] - way[a + 2])));
            for (int i = 0; i <= sides; i++) {
                float s = c[i * 2], e = c[i * 2 + 1], x = ux * e + vx * s, y = uy * e + vy * s, z = uz * e + vz * s;
                int o = (k * (sides + 1) + i) * 6;
                ring[o] = way[k * 4] + x * r;
                ring[o + 1] = way[k * 4 + 1] + y * r;
                ring[o + 2] = way[k * 4 + 2] + z * r;
                ring[o + 3] = x + tx * slope;
                ring[o + 4] = y + ty * slope;
                ring[o + 5] = z + tz * slope;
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
                int low = (k * (sides + 1) + i) * 6, high = low + (sides + 1) * 6;
                f.grow();
                f.rounded(f.count);
                round(f, 0, flip, ring, high, u, v, color);
                round(f, 1, flip, ring, high + 6, u + w, v, color);
                round(f, 2, flip, ring, low + 6, u + w, v + h, color);
                round(f, 3, flip, ring, low, u, v + h, color);
                closeRound(f);
            }
        }
        // the ends
        for (int end = 0; end < 2; end++) {
            int k = end == 0 ? 0 : n - 1, o = k * 4, q = (end == 0 ? 1 : n - 2) * 4;
            if (way[o + 3] < 0.05f) continue;
            int color = tint(colors[(end == 0 ? 0 : n - 2) % colors.length]);
            if (color >>> 24 < 3) continue;
            Faces f = into(color >>> 24);
            float nx = way[o] - way[q], ny = way[o + 1] - way[q + 1], nz = way[o + 2] - way[q + 2];
            for (int i = 0; i < sides; i += 2) {
                // two sides at a time; with an odd number the last one is alone
                int a = (k * (sides + 1) + i) * 6, e = (k * (sides + 1) + Math.min(i + 2, sides)) * 6;
                f.grow();
                f.rounded(f.count);
                boolean turn = flip == (end == 0);
                round(f, 0, turn, way[o], way[o + 1], way[o + 2], skin.u + 2, skin.v + 2, nx, ny, nz, color);
                round(f, 1, turn, ring[a], ring[a + 1], ring[a + 2], skin.u + 3, skin.v + 2, nx, ny, nz, color);
                round(f, 2, turn, ring[a + 6], ring[a + 7], ring[a + 8], skin.u + 3, skin.v + 3, nx, ny, nz, color);
                round(f, 3, turn, ring[e], ring[e + 1], ring[e + 2], skin.u + 2, skin.v + 3, nx, ny, nz, color);
                closeRound(f);
            }
        }
        return this;
    }

    private static float sq(float v) {
        return v * v;
    }

    private void round(Faces f, int i, boolean flip, float[] ring, int o, float u, float v, int color) {
        round(f, i, flip, ring[o], ring[o + 1], ring[o + 2], u, v, ring[o + 3], ring[o + 4], ring[o + 5], color);
    }

    // ---------- light ----------

    /** The wall of a tube with n sides, from radius r0 at y0 to r1 at y1. */
    public void tube(int sides, float y0, float r0, int c0, float y1, float r1, int c1) {
        for (int i = 0; i < sides; i++) {
            float a = 360f * i / sides, b = 360f * (i + 1) / sides;
            quad(cos(a) * r0, y0, sin(a) * r0, c0, cos(b) * r0, y0, sin(b) * r0, c0, cos(b) * r1, y1, sin(b) * r1, c1, cos(a) * r1, y1, sin(a) * r1, c1);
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
