package de.slyrex.frosch.art;

/**
 * Drawing along the item diagonal x + y = 15 (handle bottom left, tip top right).
 * A pixel (x, y) has s = x + y (across the item) and t = x - y (along it, tip = 15).
 */
final class Diag {
    static final int C = 15;

    private Diag() {
    }

    interface Mask {
        boolean in(int s, int t);
    }

    interface Shader {
        /** Color for a pixel of the shape; edge = it touches the outside. 0 leaves the pixel as it is. */
        int color(int s, int t, boolean edge);
    }

    /** Fills a shape given in (s, t) space. */
    static void draw(Px img, Mask m, Shader sh) {
        for (int y = 0; y < img.h; y++) {
            for (int x = 0; x < img.w; x++) {
                int s = x + y, t = x - y;
                if (!m.in(s, t)) continue;
                boolean edge = !inside(img, m, x - 1, y) || !inside(img, m, x + 1, y)
                        || !inside(img, m, x, y - 1) || !inside(img, m, x, y + 1);
                int c = sh.color(s, t, edge);
                if (c != 0) img.set(x, y, c);
            }
        }
    }

    private static boolean inside(Px img, Mask m, int x, int y) {
        return img.in(x, y) && m.in(x + y, x - y);
    }

    /** Blade from t0 to t1 with half width k(t) around the center line (d = s - 15 is -k..k). */
    static void blade(Px img, Pal pal, int t0, int t1, java.util.function.IntUnaryOperator k, BladeShade shade) {
        draw(img, (s, t) -> t >= t0 && t <= t1 && Math.abs(s - C) <= k.applyAsInt(t),
                (s, t, edge) -> pal.get(edge ? 'o' : shade.at(s - C, k.applyAsInt(t), t)));
    }

    interface BladeShade {
        char at(int d, int k, int t);
    }

    /** A one pixel wide handle with an outline; wrap gives the letter for each step along it. */
    static void handle(Px img, Pal pal, int t0, int t1, char outline, java.util.function.IntFunction<Character> wrap) {
        draw(img, (s, t) -> t >= t0 && t <= t1 && Math.abs(s - C) <= 1,
                (s, t, edge) -> pal.get(edge ? outline : wrap.apply(t)));
    }

    /** A cross guard: kt steps thick along the item, half steps long to each side. */
    static void guard(Px img, Pal pal, int tc, int kt, int half, char outline, GuardShade shade) {
        draw(img, (s, t) -> Math.abs(t - tc) <= kt && Math.abs(s - C) <= half,
                (s, t, edge) -> pal.get(edge ? outline : shade.at(t - tc, s - C)));
    }

    interface GuardShade {
        /** dt > 0 is the side toward the tip, ds < 0 the upper left end. */
        char at(int dt, int ds);
    }

    interface Area {
        boolean in(double u, double v);
    }

    interface AreaShade {
        int color(double u, double v, boolean edge);
    }

    /** The head of an axe: u goes from the handle to the cutting edge (upper left), v along the handle to its top; both are 0 on the handle at step t0. */
    static void head(Px img, int t0, Area area, AreaShade shade) {
        final double r2 = Math.sqrt(2);
        draw(img, (s, t) -> area.in((C - s) / r2, (t - t0) / r2), (s, t, edge) -> shade.color((C - s) / r2, (t - t0) / r2, edge));
    }

    /** Sets a pixel given in (s, t) space. */
    static void dot(Px img, Pal pal, int s, int t, char c) {
        if (((s + t) & 1) != 0) return;
        img.set((s + t) / 2, (s - t) / 2, pal.get(c));
    }
}
