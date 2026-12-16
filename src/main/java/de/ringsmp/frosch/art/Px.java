package de.ringsmp.frosch.art;

/**
 * A small ARGB image for the Frosch originals. It uses no Minecraft classes, so the
 * textures can also be drawn outside the game (for previews while designing them).
 */
public final class Px {
    public final int w, h;
    public final int[] p;
    /** Set for animated textures: the image is a column of square frames. */
    public Anim anim;

    public Px(int w, int h) {
        this.w = w;
        this.h = h;
        this.p = new int[w * h];
    }

    /** Stacks square frames into one column, the way Minecraft wants animated textures. */
    public static Px strip(java.util.List<Px> frames, Anim anim) {
        Px first = frames.get(0);
        Px out = new Px(first.w, first.w * frames.size());
        for (int i = 0; i < frames.size(); i++) out.paste(frames.get(i), 0, i * first.w);
        out.anim = anim;
        return out;
    }

    public int frames() {
        return anim == null ? 1 : h / w;
    }

    /** Frame i of an animated texture (the whole image for still ones). */
    public Px frame(int i) {
        return anim == null ? this : sub(0, i * w, w, w);
    }

    /** Parses rows of palette letters. '.' and ' ' are transparent. */
    public static Px of(Pal pal, String... rows) {
        int w = 0;
        for (String r : rows) w = Math.max(w, r.length());
        Px img = new Px(w, rows.length);
        for (int y = 0; y < rows.length; y++) {
            String r = rows[y];
            for (int x = 0; x < r.length(); x++) img.p[y * w + x] = pal.get(r.charAt(x));
        }
        return img;
    }

    public boolean in(int x, int y) {
        return x >= 0 && y >= 0 && x < w && y < h;
    }

    public int get(int x, int y) {
        return in(x, y) ? p[y * w + x] : 0;
    }

    public void set(int x, int y, int argb) {
        if (in(x, y)) p[y * w + x] = argb;
    }

    public boolean solid(int x, int y) {
        return (get(x, y) >>> 24) != 0;
    }

    public Px copy() {
        Px c = new Px(w, h);
        System.arraycopy(p, 0, c.p, 0, p.length);
        return c;
    }

    /** Draws src at (dx, dy). Transparent pixels of src are skipped, all others replace. */
    public Px paste(Px src, int dx, int dy) {
        for (int y = 0; y < src.h; y++) {
            for (int x = 0; x < src.w; x++) {
                int c = src.p[y * src.w + x];
                if ((c >>> 24) != 0) set(dx + x, dy + y, c);
            }
        }
        return this;
    }

    /** Alpha-blends a color over the pixel at (x, y). */
    public void blend(int x, int y, int argb) {
        if (!in(x, y)) return;
        int a = argb >>> 24;
        if (a == 0) return;
        int d = get(x, y);
        int da = d >>> 24;
        if (a == 255 || da == 0) {
            set(x, y, argb);
            return;
        }
        int oa = a + da * (255 - a) / 255;
        int r = (((argb >> 16) & 255) * a + ((d >> 16) & 255) * da * (255 - a) / 255) / Math.max(1, oa);
        int g = (((argb >> 8) & 255) * a + ((d >> 8) & 255) * da * (255 - a) / 255) / Math.max(1, oa);
        int b = ((argb & 255) * a + (d & 255) * da * (255 - a) / 255) / Math.max(1, oa);
        set(x, y, (oa << 24) | (r << 16) | (g << 8) | b);
    }

    public void fill(int x0, int y0, int x1, int y1, int argb) {
        for (int y = y0; y < y1; y++) for (int x = x0; x < x1; x++) set(x, y, argb);
    }

    public Px flipX() {
        Px c = new Px(w, h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) c.p[y * w + (w - 1 - x)] = p[y * w + x];
        return c;
    }

    public Px flipY() {
        Px c = new Px(w, h);
        for (int y = 0; y < h; y++) System.arraycopy(p, y * w, c.p, (h - 1 - y) * w, w);
        return c;
    }

    /** Rotates 90 degrees clockwise. */
    public Px rotate() {
        Px c = new Px(h, w);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) c.p[x * h + (h - 1 - y)] = p[y * w + x];
        return c;
    }

    public Px sub(int x0, int y0, int sw, int sh) {
        Px c = new Px(sw, sh);
        for (int y = 0; y < sh; y++) for (int x = 0; x < sw; x++) c.p[y * sw + x] = get(x0 + x, y0 + y);
        return c;
    }

    /** Nearest-neighbor enlargement. */
    public Px scale(int f) {
        Px c = new Px(w * f, h * f);
        for (int y = 0; y < c.h; y++) for (int x = 0; x < c.w; x++) c.p[y * c.w + x] = p[(y / f) * w + x / f];
        return c;
    }

    // ---------- color helpers ----------

    public static int rgb(int r, int g, int b) {
        return 0xFF000000 | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    public static int mix(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = a >>> 24, ba = b >>> 24;
        int al = Math.round(aa + (ba - aa) * t);
        int r = Math.round(((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int g = Math.round(((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int bl = Math.round((a & 255) + (((b & 255) - (a & 255)) * t));
        return (al << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(bl);
    }

    public static int alpha(int argb, int a) {
        return (clamp(a) << 24) | (argb & 0xFFFFFF);
    }

    public static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
