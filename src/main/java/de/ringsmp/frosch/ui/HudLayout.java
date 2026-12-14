package de.ringsmp.frosch.ui;

/** Positions of movable HUD panels, stored as fractions of the free screen space. */
public final class HudLayout {
    private HudLayout() {
    }

    /** Returns {x, y}. A fraction below 0 means "use the default position". */
    public static int[] place(float fx, float fy, int w, int h, int sw, int sh, int defX, int defY) {
        int x, y;
        if (fx < 0 || fy < 0) {
            x = defX;
            y = defY;
        } else {
            x = Math.round(fx * Math.max(0, sw - w));
            y = Math.round(fy * Math.max(0, sh - h));
        }
        x = Math.max(0, Math.min(x, Math.max(0, sw - w)));
        y = Math.max(0, Math.min(y, Math.max(0, sh - h)));
        return new int[]{x, y};
    }

    public static float fraction(int pos, int size, int screen) {
        int free = screen - size;
        return free <= 0 ? 0f : Math.max(0f, Math.min(1f, pos / (float) free));
    }
}
