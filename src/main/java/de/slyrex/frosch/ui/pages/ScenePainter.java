package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.ui.Gfx;

import java.util.ArrayList;
import java.util.List;

/** Paints the scenes of the start page pixel by pixel. All colors are 0xRRGGBB, all sizes are pixels of the picture. */
final class ScenePainter {
    /** Order in which the pixels between two colors change, so that the edge looks rough and not blurred. */
    private static final int[] ROUGH = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    final int w, h;
    /** Where the ground starts, the place of the sun or moon, and where lava falls down. */
    final int g, lx, ly, fall;
    /** Crystals that shine: x, y, color. */
    final List<int[]> gems = new ArrayList<>();
    /** The feet of the figure. */
    private final int fx, fy;
    private final int[] at;
    /** Where the hills begin (from below) and where the ceiling ends, for every column. */
    private final int[] tops, ends;

    ScenePainter(int w, int h, int fx, int fy) {
        this.w = w;
        this.h = h;
        this.fx = fx;
        this.fy = fy;
        at = new int[w * h];
        tops = new int[w];
        ends = new int[w];
        g = h - Math.max(10, Math.min(38, Math.round(h * 0.34f)));
        // the light is next to the figure, on the side that has more room
        // on a phone the time is at the top, so the moon hangs below it
        boolean tall = h > w * 1.4f;
        lx = tall ? w * 3 / 4 : fx > h * 1.5f ? fx - Math.round(h * 0.95f) : w - fx > h * 0.6f ? fx + (w - fx) * 2 / 3 : fx / 3;
        ly = Math.max(7, Math.round(h * (tall ? 0.36f : 0.24f)));
        fall = Math.max(6, fx - Math.round(h * 0.62f));
    }

    /** A number from 0 to 1 that is always the same for the same i and k. */
    static float dice(int i, int k) {
        int v = i * 374761393 + k * 668265263 + 1013;
        v = (v ^ v >>> 13) * 1274126177;
        return ((v ^ v >>> 16) & 0xFFFF) / 65536f;
    }

    int color(int x, int y) {
        return at[y * w + x];
    }

    ScenePainter paint(HomeScenes.Kind kind) {
        switch (kind) {
            case NIGHT, DAY -> pond(kind == HomeScenes.Kind.DAY);
            case CHERRY -> cherry();
            case NETHER -> nether();
            case END -> end();
            case SNOW -> snow();
            case CAVE -> cave();
            case DESERT -> desert();
            case COINS -> coins();
            case BANANAS -> bananas();
            case SMOKE -> redNight();
            case SHEEP -> meadow();
        }
        return this;
    }

    /** Darker where white texts lie. */
    void dim(int where) {
        if (where == HomeScenes.NONE) return;
        float wide = where == HomeScenes.LEFT ? Math.min(w * 0.62f, h * 2.9f) : Math.min(w * 0.4f, 50), high = where == HomeScenes.CORNER ? h * 0.26f : 0;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            float a = Math.max(0, 1 - x / wide), b = high == 0 ? 0 : Math.max(0, 1 - y / high);
            mix(x, y, 0x040B0A, 0.68f * Math.max(a, b * 0.9f));
        }
    }

    // ---------- the scenes ----------

    private void pond(boolean day) {
        sky(day ? 0x4F9BD9 : 0x07131F, day ? 0xC9E8F2 : Gfx.mix(0x1C4A4A, Gfx.ACCENT, 0.16f));
        if (!day) stars(w * g / 110, 0xDCEFFF);
        light(day ? 6 : 5, day ? 0xFFE98F : 0xE9F3E6, day ? 0xFFF6C8 : 0xBFE3D8, day ? 0.4f : 0.18f);
        if (!day) {
            box(lx - 3, ly - 3, 2, 2, 0xC5D6C8);
            box(lx + 1, ly - 1, 3, 2, 0xC5D6C8);
            box(lx - 2, ly + 2, 2, 1, 0xC5D6C8);
        }
        hills(4, 2.7f, 1.7f, 1.3f, day ? 0x86B894 : 0x14373A, day ? 0x9CCBA4 : 0x1D4B4B);
        hills(4, 1.2f, 1.1f, 4.1f, day ? 0x4E9560 : 0x0E2A2A, day ? 0x74BC72 : 0x173F3B);
        for (int x = 10 + fx % 29; x < w; x += 29) if (Math.abs(x - fx) > 12) oak(x, tops[x] + 1, day ? 0x3F7F4A : 0x0C2422, day ? 0x62A85C : 0x143733, day ? 0x5A4028 : 0x0A1B1A);
        water(day ? 0x4F9FB8 : Gfx.mix(Gfx.WATER, Gfx.ACCENT, 0.10f), day ? 0x2C6E8C : Gfx.DEEP, day ? 0xE6FAFF : 0x9FD8C8);
        for (int i = 0; i < 9; i++) reed(i < 5 ? 3 + i * 4 : w - 4 - (i - 5) * 4, h - 1, 12 + i * 7 % 4 * 3, day ? 0x3C7A46 : 0x0A1F1C, day ? 0x7A4B2A : 0x2A1C14);
        int leaf = Gfx.mix(day ? 0x4FB35E : 0x2F8F50, Gfx.ACCENT, 0.2f);
        pad(fx - h * 3 / 4, g + 5, 6, leaf);
        pad(fx - h / 2, h - 5, 7, leaf);
        pad(fx + h / 2, g + 7, 5, leaf);
        pad(fx, fy, 15, leaf);
    }

    private void cherry() {
        sky(0x86AEE6, 0xFBDCE8);
        light(5, 0xFFF6DD, 0xFFF0F4, 0.35f);
        hills(5, 3.1f, 2.1f, 2.2f, 0xB4A6DA, 0xD3C6EE);
        hills(4, 1.1f, 0.9f, 5, 0x7FB077, 0xA3D190);
        floor(0x6FAF5C, 0xA4D883, 0x3F7A41);
        for (int x : new int[]{fx - h * 5 / 4, fx - h * 3, fx - h * 4}) blossoms(x, g + 2, true);
        blossoms(fx - h * 2, g + 5, false);
        blossoms(fx + h * 2 / 3, g + 5, false);
        specks(w / 4, 0xF9B7D2);
        shadow();
    }

    private void nether() {
        sky(0x1C0606, 0x7A2013);
        hills(5, 2.4f, 1.9f, 1.9f, 0x3A0F10, 0x5A1C19);
        ceiling(5, 1.7f, 1.4f, 3.1f, 0x4A1616, 0x2E0C0D);
        for (int x : new int[]{lx, lx - h * 2}) {
            if (x < 8 || x > w - 8) continue;
            glow(x, ends[x] + 3, 15, 0xFFC66A, 0.4f);
            leaves(x - 5, ends[x] - 1, 11, 6, 0xC9913D, 0xFFE9A0);
        }
        for (int y = 0; y < g; y++) for (int i = 0; i < 5; i++) set(fall + i, y, i == 0 || i == 4 ? 0xD9540F : dice(i, y / 3) > 0.5f ? 0xFFB03A : 0xFF8A1E);
        for (int y = 1; y <= 14; y++) for (int x = 0; x < w; x++) mix(x, g - 3 - y, 0xFF7A1E, 0.36f * (1 - y / 14f));
        for (int x = 0; x < w; x++) for (int y = g - 3; y < g; y++) set(x, y, dice(x / 3, y) > 0.55f ? 0xFFC44D : 0xFF8A1E);
        floor(0x6B2020, 0xB23A42, 0x2E0B0D);
        for (int x : new int[]{fx - h * 3 / 4, fx + h * 3 / 5, fx - h * 5 / 2}) fungus(x, g + 4);
        shadow();
    }

    private void end() {
        sky(0x0B0714, 0x2A1840);
        stars(w * g / 70, 0xB99BE0);
        // an island with a pillar, and the crystal on top of it
        isle(lx, g - 5, Math.max(9, h / 5));
        for (int y = ly + 4; y < g - 5; y++) for (int i = -4; i <= 4; i++) set(lx + i, y, dice(i, y) > 0.8f ? 0x3B2A55 : i > 1 ? 0x120D1B : 0x1C1429);
        box(lx - 5, ly + 3, 11, 2, 0x55506A);
        box(lx - 2, ly - 2, 5, 5, 0xF6B8F0);
        box(lx - 1, ly - 1, 3, 3, 0xFFF2FD);
        isle(lx - h * 5 / 4, g / 2, 10);
        isle(fx + h * 2 / 3, g * 2 / 5, 9);
        hills(4, 0.9f, 0.9f, 2, 0xAEB17E, 0xD3D69F);
        floor(0xC3C78E, 0xE9EBBE, 0x7C805A);
        for (int x : new int[]{fx - h * 3 / 5, fx + h / 2, fx - h * 9 / 4}) chorus(x, g + 3);
        shadow();
    }

    private void snow() {
        sky(0x5E86B8, 0xDCE9F4);
        light(5, 0xFFF8E4, 0xFFFFFF, 0.3f);
        hills(5, 3.3f, 2.2f, 0.7f, 0x93AECD, 0xF2F8FD);
        hills(4, 1.2f, 1, 3.3f, 0xBFD3E5, 0xF8FCFF);
        for (int x = 6; x < w - 4; x += 13 + (int) (9 * dice(x, 2))) spruce(x, tops[x] + 2, 6 + (int) (4 * dice(x, 3)));
        floor(0xDCE9F3, 0xFFFFFF, 0x9DB9D2);
        for (int x : new int[]{fx - h * 2 / 3, fx + h * 3 / 5, fx - h * 9 / 4}) spruce(x, g + 4, 13);
        shadow();
    }

    private void cave() {
        sky(0x0C0A14, 0x1E1A33);
        for (int y = 0; y < g; y++) for (int x = 0; x < w; x++) if (dice(x / 4, y / 3 + 90) > 0.82f) mix(x, y, 0x3A3458, 0.4f);
        hills(4, 1.8f, 1.6f, 5.2f, 0x221E33, 0x3A3456);
        ceiling(4, 2.3f, 1.8f, 2.4f, 0x2A2640, 0x191628);
        floor(0x2D2944, 0x4F496F, 0x131020);
        int purple = 0xA678F0, blue = 0x57D6E8;
        cluster(fx - h * 2 / 3, g + 3, purple, 13);
        cluster(fx + h / 2, g + 4, blue, 11);
        cluster(fx - h * 7 / 4, g + 2, blue, 12);
        cluster(fx - h * 3, g + 3, purple, 14);
        for (int x : new int[]{lx, fx + h / 3, lx - h}) if (x > 4 && x < w - 4) {
            crystal(x, ends[x] - 1, 9, 2, 0.1f, 1, purple);
            crystal(x + 4, ends[x] - 1, 5, 1, 0.3f, 1, purple);
            gems.add(new int[]{x, ends[x] + 3, purple});
        }
        shadow();
    }

    private void desert() {
        sky(0x4C9CD8, 0xFBE3B0);
        light(7, 0xFFF3B0, 0xFFF8D8, 0.45f);
        pyramid(lx - h * 3 / 5, h * 2 / 5);
        pyramid(lx - h * 7 / 6, h / 4);
        hills(6, 0.8f, 0.8f, 0.9f, 0xDDB871, 0xF2D596);
        floor(0xE3C27E, 0xF8E3AC, 0xB08347);
        cactus(fx - h * 2 / 3, g + 5, 19);
        cactus(fx + h * 3 / 5, g + 4, 15);
        cactus(fx - h * 5 / 2, g + 4, 17);
        cactus(lx, g + 1, 9);
        shadow();
    }

    /** A black vault full of gold. The big coin turns, so it is not painted here. */
    private void coins() {
        sky(0x070705, 0x1D180A);
        // sprinkles like on the head of the coin itself
        int[] bits = {0xFFE61F, 0xFFB800, 0x9BD21A, 0xE6EC00};
        for (int i = 0; i < w * g / 70; i++) mix((int) (w * dice(i, 41)), (int) (g * dice(i, 42)), bits[i % 4], 0.12f + 0.4f * dice(i, 43) * dice(i, 44));
        glow(lx, ly, 26, 0xFFD21F, 0.2f);
        hills(4, 2.8f, 2.4f, 1.7f, 0x5A3E06, 0x8F6610);
        hills(3, 1.9f, 1.7f, 4.4f, 0xA87208, 0xFFD738);
        for (int x = 1; x < w - 1; x++) {
            int y = tops[x] + 1 + (int) (dice(x, 45) * (g - tops[x] - 1));
            if (y < g - 1) piece(x, y, 1);
        }
        floor(0xA87208, 0xE8B51A, 0x4A3202);
        for (int i = 0; i < w * (h - g) / 60; i++) {
            float d = dice(i, 46);
            piece((int) (w * dice(i, 47)), g + 1 + (int) (d * (h - g - 3)), 1 + Math.round(d * 1.6f));
        }
        shadow();
    }

    /** A coin that lies on the ground. */
    private void piece(int x, int y, int half) {
        box(x - half, y + 1, 2 * half + 1, 1, 0x8A5E02);
        box(x - half, y, 2 * half + 1, 1, 0xFFD021);
        set(x - half, y, 0xFFF23A);
        if (half > 1) box(x - half + 1, y - 1, 2 * half - 1, 1, 0xFFF7B8);
    }

    /** A beach with banana plants in front of a green island. */
    private void bananas() {
        sky(0x46AEE0, 0xFFF0B8);
        light(7, 0xFFE04A, 0xFFF6C0, 0.45f);
        hills(5, 3.1f, 2.3f, 2.2f, 0x5FA45C, 0x9ACB62);
        hills(4, 1.1f, 1.1f, 5.2f, 0x2F7A3C, 0x5AA844);
        water(0x38BFC6, 0x1E8FA6, 0xF2FFF4);
        // the sand begins behind the feet of the figure
        for (int x = 0; x < w; x++) {
            int from = g + Math.max(3, Math.round((h - g) * 0.36f + 1.6f * (float) Math.sin((x - fx) * 0.09f)));
            for (int y = from; y < h; y++) set(x, y, y == from ? 0xFFFBE2 : Gfx.mix(0xF6DC8E, 0xDDB45A, (y - from) / (float) (h - from)));
            if (dice(x, 51) > 0.4f) mix(x, from + 1 + (int) (dice(x, 52) * (h - from - 1)), 0xB8883A, 0.4f);
        }
        plant(fx - h * 5 / 8, g + 6, 25, 1);
        plant(fx + h * 5 / 8, g + 5, 22, -1);
        plant(fx - h * 9 / 5, g + 5, 20, 1);
        plant(fx + h * 3 / 2, g + 7, 27, -1);
        for (int i = 0; i < w / 22; i++) {
            int x = (int) (w * dice(i, 53)), y = h - 2 - (int) (dice(i, 54) * (h - g) * 0.4f);
            if (Math.abs(x - fx) > 13) fruit(x, y, i % 2 == 0 ? 1 : -1);
        }
        shadow();
    }

    /** A banana plant that leans to one side: rings on the trunk, long leaves that hang down, and its fruit below them. */
    private void plant(int x, int y, int high, int side) {
        int top = y - high, lean = 0;
        for (int i = 0; i < high; i++) {
            lean = side * Math.round(3.5f * i * i / (high * high));
            box(x + lean - 1, y - i, 3, 1, i % 4 == 3 ? 0x7A6A2C : 0xA8984A);
            set(x + lean - 1, y - i, i % 4 == 3 ? 0x94843A : 0xC8B862);
        }
        int cx = x + lean;
        for (int j = 0; j < 3; j++) box(cx - side * 4 - 2 + j % 2, top + 5 + 2 * j, 5 - j, 2, j == 1 ? 0xE9B428 : 0xFFDC3C);
        box(cx - side * 4, top + 11, 2, 2, 0x8E3A5A);
        float[][] ways = {{-1, 0.35f}, {-0.8f, 1}, {-0.25f, 1.35f}, {0.4f, 1.25f}, {0.9f, 0.85f}, {1, 0.2f}};
        for (int n = 0; n < ways.length; n++) {
            int len = Math.round(high * 0.62f) + n % 2 * 2, green = n % 2 == 0 ? 0x3F9A34 : 0x58B53C;
            for (int k = 0; k <= len; k++) {
                float p = k / (float) len;
                int lx = cx + Math.round(ways[n][0] * k), ly = top - Math.round(ways[n][1] * k * 0.8f - 1.25f * len * 0.5f * p * p * (0.6f + ways[n][1]));
                int half = p < 0.12f || p > 0.92f ? 0 : 1;
                for (int j = -half; j <= half + (half > 0 && k % 3 == 0 ? 0 : 1); j++) set(lx, ly + j, j == 0 ? 0xA6DC5C : j < 0 ? green : darker(green, 0.22f));
            }
        }
    }

    /** A banana in the sand. */
    private void fruit(int x, int y, int side) {
        box(x - 3, y + 1, 7, 1, 0xB8883A);
        box(x - 2, y, 5, 1, 0xF2C02A);
        set(x - 3 * side, y - 1, 0xFFE24A);
        set(x + 3 * side, y - 1, 0xFFE24A);
        set(x + 4 * side, y - 2, 0x6B4420);
    }

    /** The pond in red under a pale moon. */
    private void redNight() {
        sky(0x1C0104, 0x8A1620);
        stars(w * g / 130, 0xFFD8CC);
        light(7, 0xE6E6CC, 0xFF8A7A, 0.3f);
        box(lx - 4, ly - 4, 3, 2, 0xC9C2A8);
        box(lx + 1, ly - 1, 4, 3, 0xC9C2A8);
        box(lx - 3, ly + 3, 3, 2, 0xC9C2A8);
        hills(4, 2.9f, 1.9f, 1.3f, 0x5E0C16, 0x8E1A26);
        hills(4, 1.3f, 1.2f, 4.1f, 0x360308, 0x5A0A14);
        for (int x = 12 + fx % 31; x < w; x += 31) if (Math.abs(x - fx) > 12) oak(x, tops[x] + 1, 0x240204, 0x4A0810, 0x160102);
        water(0x9A1C28, 0x3A0308, 0xFFD0C0);
        for (int i = 0; i < 9; i++) reed(i < 5 ? 3 + i * 4 : w - 4 - (i - 5) * 4, h - 1, 12 + i * 7 % 4 * 3, 0x1E0204, 0xE6E6CC);
        pad(fx - h * 3 / 4, g + 5, 6, 0xC4303A);
        pad(fx - h / 2, h - 5, 7, 0xB02630);
        pad(fx + h / 2, g + 7, 5, 0xC4303A);
        pad(fx, fy, 15, 0xC4303A);
    }

    /** Blue hills, orange flowers and a fence. */
    private void meadow() {
        sky(0x2FBADC, 0xE4FAFF);
        light(7, 0xFFC68C, 0xFFE6C4, 0.45f);
        hills(5, 3.1f, 2.3f, 2.2f, 0x6FD2E4, 0xB4EEF8);
        hills(4, 1.2f, 1.1f, 5.2f, 0x2F9FBA, 0x66CFE2);
        floor(0x7ADDEA, 0xD4F9FF, 0x2FA2BC);
        for (int x = 0; x < w; x++) {
            if (x % 9 < 2) box(x, g - 7, 1, 8, x % 9 == 0 ? 0xF4FCFF : 0xB8DCE6);
            else {
                set(x, g - 6, 0xF4FCFF);
                set(x, g - 3, 0xDDF2F8);
            }
        }
        specks(w / 5, 0xF88A5A);
        specks(w / 6, 0xF4FCFF);
        shadow();
    }

    // ---------- the pieces ----------

    private void set(int x, int y, int color) {
        if (x >= 0 && y >= 0 && x < w && y < h) at[y * w + x] = 0xFF000000 | color;
    }

    private void mix(int x, int y, int color, float a) {
        if (x >= 0 && y >= 0 && x < w && y < h) at[y * w + x] = 0xFF000000 | Gfx.mix(at[y * w + x], color, a);
    }

    private void box(int x, int y, int bw, int bh, int color) {
        for (int j = y; j < y + bh; j++) for (int i = x; i < x + bw; i++) set(i, j, color);
    }

    private static int darker(int color, float a) {
        return Gfx.mix(color, 0, a);
    }

    /** From one color to another in steps, with rough edges between them. */
    private void fade(int y1, int y2, int top, int low, int steps) {
        for (int y = y1; y < y2; y++) {
            float v = (y - y1) / (float) (y2 - y1) * steps, rest = (v - (int) v - 0.5f) * 2.4f + 0.5f;
            for (int x = 0; x < w; x++) set(x, y, Gfx.mix(top, low, ((int) v + (rest * 16 > ROUGH[(y & 3) * 4 + (x & 3)] + 0.5f ? 1 : 0)) / (float) steps));
        }
    }

    private void sky(int top, int low) {
        fade(0, g, top, low, 9);
    }

    private void stars(int n, int color) {
        for (int i = 0; i < n; i++) mix((int) (w * dice(i, 11)), (int) (g * 0.8f * dice(i, 12)), color, 0.15f + 0.5f * dice(i, 13));
    }

    private void glow(int cx, int cy, int r, int color, float a) {
        for (int y = cy - r; y <= cy + r; y++) for (int x = cx - r; x <= cx + r; x++) {
            double d = Math.hypot(x - cx, y - cy) / r;
            // in steps, like everything here
            if (d < 1) mix(x, y, color, a * (float) Math.ceil((1 - d) * 5) / 5);
        }
    }

    /** The sun or the moon, square like in the game. */
    private void light(int r, int color, int shine, float a) {
        glow(lx, ly, r * 4, shine, a);
        box(lx - r, ly - r, 2 * r, 2 * r, color);
    }

    /** Hills out of blocks. high: how many blocks above the ground, rough: how much that changes. */
    private void hills(int size, float high, float rough, float seed, int color, int light) {
        for (int x = 0; x < w; x++) {
            // counted from the figure, so that it stands in front of the same hills in every size
            int b = Math.floorDiv(x - fx, size);
            double v = high + rough * (0.6 * Math.sin(b * 0.42 + seed) + 0.4 * Math.sin(b * 1.13 + seed * 2.7));
            tops[x] = g - size * (int) Math.max(0, Math.round(v));
            for (int y = tops[x]; y < g; y++) set(x, y, y < tops[x] + 2 ? light : dice(x / 2, y) > 0.88f ? darker(color, 0.14f) : color);
        }
    }

    /** The same from above. */
    private void ceiling(int size, float high, float rough, float seed, int color, int dark) {
        for (int x = 0; x < w; x++) {
            int b = Math.floorDiv(x - fx, size);
            ends[x] = size * (int) Math.max(1, Math.round(high + rough * (0.6 * Math.sin(b * 0.5 + seed) + 0.4 * Math.sin(b * 1.3 + seed * 2.7))));
            for (int y = 0; y < ends[x]; y++) set(x, y, y >= ends[x] - 1 ? dark : dice(x / 2, y + 40) > 0.85f ? darker(color, 0.25f) : color);
        }
    }

    /** The ground: light at the back, darker to the front, with small dashes that get longer the closer they are. */
    private void floor(int color, int light, int dark) {
        fade(g, h, color, Gfx.mix(color, dark, 0.6f), 4);
        box(0, g, w, 1, light);
        for (int i = 0; i < w * (h - g) / 34; i++) {
            float d = dice(i, 21);
            int y = g + 1 + (int) (d * (h - g - 1)), x = (int) (w * dice(i, 22));
            for (int j = 0; j < 2 + d * 4; j++) mix(x + j, y, i % 2 == 0 ? light : dark, 0.45f);
        }
    }

    private void specks(int n, int color) {
        for (int i = 0; i < n; i++) box((int) (w * dice(i, 31)), g + 1 + (int) ((h - g - 1) * dice(i, 32)), 1 + i % 2, 1, color);
    }

    private void water(int light, int deep, int shine) {
        fade(g, h, light, deep, 5);
        for (int x = 0; x < w; x++) mix(x, g, shine, 0.4f);
        for (int i = 0; i < w * (h - g) / 60; i++) {
            float d = dice(i, 23);
            for (int j = 0; j < 3 + d * 5; j++) mix((int) (w * dice(i, 24)) + j, g + 2 + (int) (d * (h - g - 2)), shine, 0.13f);
        }
    }

    /** Where the figure stands on solid ground. */
    private void shadow() {
        for (int j = -2; j <= 2; j++) for (int i = -11; i <= 11; i++) if (i * i / 121f + j * j / 5f <= 1) mix(fx + i, fy + j, 0, 0.32f);
    }

    /** A lily pad with its notch. */
    private void pad(int cx, int cy, int rx, int color) {
        int ry = Math.max(1, rx / 4);
        for (int j = -ry; j <= ry + 1; j++) for (int i = -rx; i <= rx; i++) {
            float d = i * i / (float) (rx * rx), v = d + j * j / (ry * ry + 0.6f), below = d + (j - 1) * (j - 1) / (ry * ry + 0.6f);
            boolean notch = j < 0 && Math.abs(i - rx / 3 + j) < -j;
            if (v <= 1 && !notch) set(cx + i, cy + j, v > 0.72f ? darker(color, 0.28f) : (i * 7 + j * 3) % 11 == 0 ? Gfx.mix(color, 0xFFFFFF, 0.18f) : color);
            else if (v > 1 && below <= 1) set(cx + i, cy + j, darker(color, 0.62f));
        }
    }

    private void reed(int x, int y, int high, int color, int head) {
        for (int i = 0; i < high; i++) set(x + (i > high * 0.6f ? 1 : 0), y - i, color);
        box(x + 1, y - high - 1, 2, 5, head);
    }

    /** Leaves with spots of light and shadow. */
    private void leaves(int x, int y, int lw, int lh, int color, int light) {
        for (int j = 0; j < lh; j++) for (int i = 0; i < lw; i++) {
            if ((i == 0 || i == lw - 1) && (j == 0 || j == lh - 1)) continue;
            float n = dice(x + i, y + j);
            set(x + i, y + j, j == 0 && n > 0.25f || n > 0.8f ? light : n < 0.18f || j == lh - 1 ? darker(color, 0.18f) : color);
        }
    }

    private void oak(int x, int y, int color, int light, int trunk) {
        box(x - 1, y - 7, 2, 7, trunk);
        leaves(x - 6, y - 13, 12, 6, color, light);
        leaves(x - 4, y - 17, 8, 5, color, light);
    }

    /** A cherry tree; the ones far away are smaller and paler. */
    private void blossoms(int x, int y, boolean far) {
        int pink = far ? 0xF0B3CF : 0xF08FB8, light = far ? 0xFAD6E5 : 0xFDC6DB, trunk = far ? 0x8A6470 : 0x5B3A3F;
        if (far) {
            box(x - 1, y - 9, 3, 9, trunk);
            leaves(x - 10, y - 16, 21, 7, pink, light);
            leaves(x - 6, y - 20, 13, 5, pink, light);
            return;
        }
        box(x - 2, y - 15, 4, 15, trunk);
        box(x - 2, y - 15, 1, 15, 0x7D555B);
        box(x + 2, y - 12, 5, 2, trunk);
        for (int i = -18; i < 20; i += 3) box(x + i, y - 18, 1, 2 + (int) (4 * dice(i, 41)), pink);
        leaves(x - 20, y - 22, 13, 6, pink, light);
        leaves(x + 8, y - 23, 14, 7, pink, light);
        leaves(x - 16, y - 28, 33, 10, pink, light);
        leaves(x - 10, y - 33, 22, 6, pink, light);
    }

    private void spruce(int x, int y, int rows) {
        box(x, y - 3, 2, 3, 0x4A3526);
        for (int i = 0; i < rows; i++) {
            int half = i % 3 + i / 3 + (i > 0 ? 1 : 0), top = y - 3 - (rows - i) * 2;
            box(x - half, top, 2 * half + 2, 2, i % 2 == 0 ? 0x35634C : 0x2A513E);
            // snow lies on the tips of the branches
            if (i % 3 != 2 && i > 0) continue;
            box(x - half, top, Math.max(1, half / 2 + 1), 1, 0xFFFFFF);
            box(x + half + 2 - Math.max(1, half / 2 + 1), top, Math.max(1, half / 2 + 1), 1, 0xE3EEF8);
        }
        box(x, y - 4 - rows * 2, 2, 1, 0xFFFFFF);
    }

    private void cactus(int x, int y, int high) {
        int arm = y - high / 2;
        for (int[] b : new int[][]{{x - 4, arm, 4, 2}, {x - 5, arm - 6, 3, 8}, {x + 4, arm + 3, 4, 2}, {x + 6, arm - 2, 3, 7}, {x, y - high, 4, high}}) {
            box(b[0], b[1], b[2], b[3], 0x4E8F3F);
            box(b[0], b[1], 1, b[3], 0x6BB052);
            box(b[0] + b[2] - 1, b[1], 1, b[3], 0x3A7030);
        }
        for (int i = 2; i < high; i += 4) set(x + 1 + i % 3 % 2, y - i, 0xD6E8B0);
    }

    /** One crystal. down: 1 grows from the ceiling, -1 from the ground; lean: pixels to the side for every pixel up. */
    private void crystal(int x, int y, int len, int half, float lean, int down, int color) {
        for (int i = 0; i < len; i++) {
            int r = Math.min(half, (len - 1 - i) / 2), cx = x + Math.round(lean * i);
            for (int d = -r; d <= r; d++) set(cx + d, y + down * i, d == -r && r > 0 ? Gfx.mix(color, 0xFFFFFF, 0.55f) : d > 0 ? darker(color, 0.35f) : color);
        }
    }

    private void cluster(int x, int y, int color, int high) {
        if (x < -6 || x > w + 6) return;
        glow(x, y - high / 2, high, color, 0.3f);
        crystal(x - 5, y, high * 2 / 3, 2, -0.45f, -1, color);
        crystal(x + 5, y, high * 3 / 5, 2, 0.5f, -1, color);
        crystal(x, y, high, 3, 0.06f, -1, color);
        gems.add(new int[]{x, y - high / 2, color});
    }

    private void fungus(int x, int y) {
        box(x - 1, y - 16, 3, 16, 0x6B1F33);
        box(x - 1, y - 16, 1, 16, 0x8E3049);
        box(x - 10, y - 16, 2, 4, 0x7A1717);
        box(x + 9, y - 16, 2, 3, 0x7A1717);
        leaves(x - 11, y - 21, 23, 6, 0x8E1B1B, 0xB93030);
        leaves(x - 7, y - 26, 15, 6, 0x8E1B1B, 0xB93030);
        for (int[] l : new int[][]{{-6, -19}, {4, -23}, {7, -18}}) {
            glow(x + l[0] + 1, y + l[1] + 1, 5, 0xFFB35C, 0.35f);
            box(x + l[0], y + l[1], 2, 2, 0xFFD08A);
        }
    }

    private void chorus(int x, int y) {
        for (int[] b : new int[][]{{0, -9, 3, 9}, {-6, -10, 13, 3}, {-6, -16, 3, 6}, {5, -14, 3, 5}, {-11, -17, 6, 3}, {-11, -21, 3, 4}}) {
            box(x + b[0], y + b[1], b[2], b[3], 0x6D4A7E);
            box(x + b[0], y + b[1], 1, b[3], 0x8E68A0);
        }
        for (int[] f : new int[][]{{-12, -25}, {4, -18}, {-7, -20}}) {
            box(x + f[0], y + f[1], 5, 4, 0xC9A3D8);
            box(x + f[0] + 1, y + f[1] + 1, 2, 2, 0xF0DDF7);
        }
    }

    /** An island of end stone that floats. */
    private void isle(int cx, int y, int half) {
        for (int i = 0; i < half; i++) {
            int r = Math.round(half * (1 - i / (float) half * (0.7f + 0.3f * dice(i, cx))));
            box(cx - r, y + i, 2 * r + 1, 1, i == 0 ? 0xE9EBBE : i < 3 ? 0xC3C78E : 0x8A8D66);
        }
    }

    private void pyramid(int cx, int high) {
        for (int i = 0; i < high; i++) {
            int r = i / 2 * 2 + 2;
            box(cx - r, g - high + i, r, 1, i % 4 == 0 ? 0xD0A760 : 0xE2BE7C);
            box(cx, g - high + i, r, 1, i % 4 == 0 ? 0xA97F43 : 0xBC9152);
        }
    }
}
