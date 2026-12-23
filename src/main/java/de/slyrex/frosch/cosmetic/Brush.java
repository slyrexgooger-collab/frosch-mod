package de.slyrex.frosch.cosmetic;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Arrays;

import static de.slyrex.frosch.cosmetic.Curves.cos;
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
        public int count;

        private void grow() {
            if (count < bright.length) return;
            int n = count * 2;
            at = Arrays.copyOf(at, n * 20);
            color = Arrays.copyOf(color, n * 4);
            plane = Arrays.copyOf(plane, n * 4);
            bright = Arrays.copyOf(bright, n);
            closed = Arrays.copyOf(closed, n);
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
        if ((a | b | c | d) >>> 24 == 0) return;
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
    public void pic(Pic s, float w, float h, int color) {
        pic(s, -w / 2, -h / 2, w, h, 0, color);
    }

    /** A picture from its lower left corner, at a depth. Its edges are soft, so it counts as see-through. */
    public void pic(Pic s, float x, float y, float w, float h, float z, int color) {
        int c = tint(color);
        if (c >>> 24 < 3) return;
        Faces f = faces[light ? GLOW : GLASS];
        f.grow();
        // lit from above from both sides, otherwise pictures get dark when they turn
        n.set(0, 1, 0);
        put(f, 0, x, y + h, z, s.u, s.v, c);
        put(f, 1, x + w, y + h, z, s.u + s.w, s.v, c);
        put(f, 2, x + w, y, z, s.u + s.w, s.v + s.h, c);
        put(f, 3, x, y, z, s.u, s.v + s.h, c);
        finish(f, false);
    }

    /** A picture with some thickness, like an item in the hand. */
    public void thick(Pic s, float size, float depth, int color) {
        int dark = Curves.mix(color, 0, 0.35f);
        for (int i = 0; i < 4; i++) {
            float z = depth * (i / 3f - 0.5f);
            pic(s, -size / 2, -size / 2, size, size, z, i == 0 || i == 3 ? color : dark);
        }
    }

    /** A picture that lies on the ground. */
    public void flat(Pic s, float y, float size, int color) {
        push();
        move(0, y, 0);
        turnX(-90);
        pic(s, size, size, color);
        pop();
    }

    // ---------- round things ----------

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
