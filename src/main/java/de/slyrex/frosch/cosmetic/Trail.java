package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Curves.*;

/** The way somebody has just walked. Places are in pixels, seen from where they are now; the last point is the newest one. */
public final class Trail {
    private static final int MOST = 80;
    /** So many blocks have already been walked in the menu: distances below 0 would leave the first seconds empty. */
    private static final float WALKED = 60;

    final float[] x = new float[MOST], y = new float[MOST], z = new float[MOST];
    /** Where they looked while walking (0 = +z), how far they had walked in blocks, and how many seconds ago that was. */
    final float[] turn = new float[MOST], at = new float[MOST], age = new float[MOST];
    final boolean[] ground = new boolean[MOST];
    /** How high the ground is below them, NaN while nobody knows, and since how many seconds that is known. */
    final float[] floor = new float[MOST], known = new float[MOST];
    int count;

    void clear() {
        count = 0;
    }

    void add(float px, float py, float pz, float walked, float ago, boolean onGround) {
        if (count == MOST) return;
        int i = count++;
        x[i] = px;
        y[i] = py;
        z[i] = pz;
        at[i] = walked;
        age[i] = ago;
        ground[i] = onGround;
        floor[i] = onGround ? py : Float.NaN;
        known[i] = ago;
        if (onGround) land(i);
        turn[i] = 0;
        if (i == 0) return;
        float dx = px - x[i - 1], dz = pz - z[i - 1];
        turn[i] = dx * dx + dz * dz < 0.04f ? turn[i - 1] : (float) Math.toDegrees(Math.atan2(dx, dz));
        // corners are shared by both sides
        if (i == 1) turn[0] = turn[1];
        else turn[i - 1] += near(turn[i] - turn[i - 1]) / 2;
    }

    /** Who lands as high as they jumped off has jumped over flat ground. */
    private void land(int i) {
        int j = i - 1;
        while (j >= 0 && !ground[j]) j--;
        if (j < 0 || Math.abs(y[j] - y[i]) > 1 || at[i] - at[j] > 8) return;
        for (int k = j + 1; k < i; k++) {
            floor[k] = y[i];
            known[k] = age[i];
        }
    }

    static float near(float degrees) {
        return degrees - 360 * Math.round(degrees / 360);
    }

    /** Somebody runs in a circle: for the small pictures in the menu. */
    static Trail circle(float t, float life) {
        Trail w = new Trail();
        int n = 40;
        for (int i = 0; i <= n; i++) {
            float ago = life * (1 - i / (float) n), a = (t - ago) * 290 / life;
            w.add(sin(a) * 18, 0, cos(a) * 18, WALKED + (t - ago) * 5.7f / life, ago, true);
        }
        return w;
    }

    /** Somebody runs on the spot, to +z: for the figure in the menu. */
    static Trail run(float t, float life) {
        Trail w = new Trail();
        int n = 40;
        for (int i = 0; i <= n; i++) {
            float ago = life * (1 - i / (float) n);
            w.add(7 * (sin((t - ago) * 70) - sin(t * 70)), 0, -72 * ago, WALKED + (t - ago) * 4.5f, ago, true);
        }
        return w;
    }
}
