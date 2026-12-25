package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayDeque;
import java.util.List;

/** Minesweeper with creepers. After every field comes a bigger one, until one of them explodes. */
final class Creepers extends Game {
    /** Columns, rows and creepers of the fields. After the last one there are only more creepers. */
    private static final int[][] FIELDS = {{9, 6, 7}, {10, 7, 10}, {12, 8, 15}, {13, 9, 20}, {15, 10, 27}, {16, 10, 31}, {17, 11, 38}};
    private static final int[] NUMBERS = {0, 0xFF9BD8FF, 0xFF8BE58B, 0xFFFFD166, 0xFFFFAB6B, 0xFFFF7B7B, 0xFFD3A6FF, 0xFFFFFFFF, 0xFFCFCFCF};
    private static final int EARTH = 0xFF69503B, DARK = 0xFF5D4633, HEAD = 20;
    private static final Art CAT = new Art(new int[]{0xE8973A, 0x1A1410, 0xFF9E9E, 0xF7D9A8}, "a.....a", "aa...aa", "aaaaaaa", "abaaaba", "aadcdaa", ".ddddd.");

    private int cols, rows, creepers, field, opened, cats = 1, cleared;
    private boolean[] creeper, open, flag;
    private int[] count;
    /** When a spot opens or shows its creeper: far away from the click a little later. */
    private float[] at;
    private boolean placed, boomed;
    /** When this field began, and when it was done (or -1). */
    private float from, done = -1, boom;
    private int hit;
    /** The size of a spot, and the spot the keys are on (-1 = the mouse is used). */
    private float cell, left, up;
    private int cursor = -1;

    @Override
    protected void fit(float maxW, float maxH) {
        w = (float) Math.floor(Math.min(maxW, maxH * 1.75f));
        h = (float) Math.floor(maxH);
        px = near(maxH / 140);
        if (cols > 0) lay();
    }

    private void lay() {
        cell = whole(Math.min(32, Math.min((w - 10) / cols, (h - HEAD - 8) / rows)));
        left = Gfx.snap((w - cols * cell) / 2);
        up = Gfx.snap(HEAD + (h - HEAD - rows * cell) / 2);
    }

    @Override
    protected void start() {
        int[] f = FIELDS[Math.min(field, FIELDS.length - 1)];
        cols = f[0];
        rows = f[1];
        creepers = f[2] + 3 * Math.max(0, field - FIELDS.length + 1);
        int n = cols * rows;
        creeper = new boolean[n];
        open = new boolean[n];
        flag = new boolean[n];
        count = new int[n];
        at = new float[n];
        placed = false;
        opened = 0;
        from = time;
        done = -1;
        if (cursor >= 0) cursor = rows / 2 * cols + cols / 2;
        lay();
    }

    /** The creepers hide only after the first click, so it never hits one. */
    private void hide(int first) {
        placed = true;
        from = time;
        for (int left = creepers; left > 0; ) {
            int i = RANDOM.nextInt(creeper.length);
            if (creeper[i] || Math.abs(i % cols - first % cols) < 2 && Math.abs(i / cols - first / cols) < 2) continue;
            creeper[i] = true;
            left--;
            for (int k = 0; k < 9; k++) if (next(i, k) >= 0) count[next(i, k)]++;
        }
    }

    /** One of the nine spots around a spot (4 is the spot itself), or -1 outside of the field. */
    private int next(int i, int k) {
        int c = i % cols + k % 3 - 1, r = i / cols + k / 3 - 1;
        return c < 0 || r < 0 || c >= cols || r >= rows ? -1 : r * cols + c;
    }

    // ---------- moves ----------

    @Override
    protected void press(float mx, float my, boolean right) {
        cursor = -1;
        int i = under(mx, my);
        if (i < 0) return;
        if (right) mark(i);
        else dig(i);
    }

    private int under(float mx, float my) {
        int c = (int) Math.floor((mx - x - left) / cell), r = (int) Math.floor((my - y - up) / cell);
        return c < 0 || r < 0 || c >= cols || r >= rows ? -1 : r * cols + c;
    }

    @Override
    protected void key(Key k) {
        if (cursor < 0) {
            cursor = rows / 2 * cols + cols / 2;
            return;
        }
        int c = cursor % cols, r = cursor / cols;
        switch (k) {
            case LEFT -> c--;
            case RIGHT -> c++;
            case UP -> r--;
            case DOWN -> r++;
            case JUMP -> dig(cursor);
            case FLAG -> mark(cursor);
            default -> {
            }
        }
        // a new field can have begun
        cursor = Math.floorMod(r, rows) * cols + Math.floorMod(c, cols);
    }

    private void mark(int i) {
        if (open[i] || done >= 0) return;
        flag[i] = !flag[i];
        Beep.FLAG.play(flag[i] ? 1.2f : 0.9f);
    }

    private void dig(int i) {
        if (done >= 0 || flag[i]) return;
        if (!placed) hide(i);
        if (!open[i]) {
            step(i);
            return;
        }
        // a number that has all its flags opens the spots around it
        int flags = 0;
        for (int k = 0; k < 9; k++) if (next(i, k) >= 0 && flag[next(i, k)]) flags++;
        if (count[i] == 0 || flags != count[i]) return;
        for (int k = 0; k < 9 && !over && done < 0; k++) {
            int n = next(i, k);
            if (n >= 0 && !open[n] && !flag[n]) step(n);
        }
    }

    private void step(int i) {
        if (!creeper[i]) {
            flood(i);
            return;
        }
        if (cats > 0) {
            cats--;
            flag[i] = true;
            Beep.CAT.play();
            shake = 1.5f;
            burst(u(i), v(i), 14, 50, 0.6f, 0xE8973A, 0xF7D9A8, 0x5DBB4F);
            sparks.word("Your cat chased it away", w / 2 / px, v(i) - 6, 0xFFFFD166);
            return;
        }
        over = true;
        hit = i;
        boom = time + 0.85f;
        Beep.FUSE.play();
    }

    /** Opens a spot, and everything around it as long as no creeper is near. */
    private void flood(int first) {
        ArrayDeque<Integer> todo = new ArrayDeque<>();
        todo.add(first);
        open[first] = true;
        at[first] = time;
        int n = 0;
        while (!todo.isEmpty()) {
            int i = todo.poll();
            n++;
            if (count[i] > 0) continue;
            for (int k = 0; k < 9; k++) {
                int o = next(i, k);
                if (o < 0 || open[o] || flag[o]) continue;
                open[o] = true;
                at[o] = at[i] + 0.028f;
                todo.add(o);
            }
        }
        opened += n;
        score += n * (field + 1);
        Beep.DIG.play(n > 5 ? 0.8f : random(1, 1.2f));
        burst(u(first), v(first), Math.min(14, 4 + n), 40, 0.4f, 0x69503B, 0x5DAA4A);
        if (opened == open.length - creepers) clear();
    }

    private void clear() {
        int quick = Math.max(0, Math.round(open.length * 0.8f - (time - from))), worth = 15 * (field + 1) + quick;
        done = time;
        cleared++;
        score += worth;
        if (field % 2 == 1) cats = Math.min(3, cats + 1);
        for (int i = 0; i < flag.length; i++) flag[i] = creeper[i];
        Beep.GROW.play();
        sparks.word("Field " + (field + 1) + " done, +" + worth, w / 2 / px, h / 2 / px, 0xFFFFD166);
        for (int i = 0; i < 3; i++) burst(w * (0.3f + 0.2f * i) / px, h * 0.4f / px, 16, 70, 0.9f, 0xFFD166, 0x8BE58B, 0xFFFFFF);
    }

    @Override
    protected void update(float dt) {
        if (done < 0 || time - done < 1.5f) return;
        field++;
        start();
    }

    /** First the creeper hisses, then it explodes and the others show up. */
    @Override
    protected void after(float dt) {
        if (boomed || time < boom) return;
        boomed = true;
        shake = 7;
        Beep.BOOM.play();
        burst(u(hit), v(hit), 60, 150, 0.9f, 0xFFFFFF, 0xFFD166, 0xFF8A4A, 0x5A5A5A);
        for (int i = 0; i < at.length; i++) if (creeper[i]) at[i] = time + 0.07f * (float) Math.hypot(i % cols - hit % cols, i / cols - hit / cols);
    }

    /** The middle of a spot for the sparks, which count in pixels. */
    private float u(int i) {
        return (left + (i % cols + 0.5f) * cell) / px;
    }

    private float v(int i) {
        return (up + (i / cols + 0.5f) * cell) / px;
    }

    // ---------- drawing ----------

    @Override
    protected void draw() {
        Gfx.fill(x, y, x + w, y + h, Gfx.WATER, Gfx.DEEP);
        head();
        int over = cursor >= 0 ? cursor : this.over || done >= 0 ? -1 : under(Ui.mouseX, Ui.mouseY);
        int leaf = Gfx.lerpColor(Gfx.lerpColor(Gfx.DEEP, 0xFF62B24E, 0.8f), Gfx.ACCENT, 0.18f), low = Gfx.lerpColor(leaf, 0xFF0A1A10, 0.14f);
        // a new field grows into the picture
        float in = Anim.out(Anim.clamp((time - from) / 0.25f));
        if (!placed && field > 0) {
            Gfx.push();
            Gfx.zoom(0.9f + 0.1f * in, x + w / 2, y + h / 2);
        }
        for (int i = 0; i < open.length; i++) spot(i, (i % cols + i / cols) % 2 == 0 ? leaf : low, (i % cols + i / cols) % 2 == 0 ? EARTH : DARK, i == over);
        if (!placed && field > 0) Gfx.pop();
    }

    /** The number of the field, the creepers that have no flag yet, and the cats. */
    private void head() {
        int flags = 0;
        for (boolean f : flag) if (f) flags++;
        Gfx.bold("Field " + (field + 1), x + 8, y + 7, 0xFFFFFFFF);
        float mid = x + w / 2;
        Art.CREEPER.draw(mid - 15, y + 5, whole(1.5f));
        Gfx.bold(Integer.toString(creepers - flags), mid + 2, y + 7, 0xFFFFFFFF);
        for (int i = 0; i < cats; i++) CAT.draw(x + w - 20 - i * 16, y + 6, whole(1.5f));
    }

    private void spot(int i, int leaf, int earth, boolean hover) {
        float ax = x + left + i % cols * cell, ay = y + up + i / cols * cell, bx = ax + cell, by = ay + cell, p = whole(cell / 12), age = time - at[i];
        if (open[i] && age >= 0) {
            Gfx.fill(ax, ay, bx, by, earth);
            if (i >= cols && !open[i - cols]) Gfx.fill(ax, ay, bx, ay + p, 0x40000000);
            if (count[i] > 0) Gfx.centered(true, cell * 0.56f, Integer.toString(count[i]), (ax + bx) / 2, ay + cell * 0.22f, NUMBERS[count[i]]);
            if (age < 0.16f) Gfx.fill(ax, ay, bx, by, Gfx.alpha(leaf, 1 - age / 0.16f));
            if (hover && count[i] > 0) Gfx.fill(ax, ay, bx, by, 0x18FFFFFF);
            return;
        }
        Gfx.fill(ax, ay, bx, by, leaf);
        Gfx.fill(ax, ay, bx, ay + p, 0x30FFFFFF);
        Gfx.fill(ax, by - p, bx, by, 0x30000000);
        // some blades of grass
        int k = i * 7 % 5;
        Gfx.fill(ax + (2 + k) * p, ay + 4 * p, ax + (3 + k) * p, ay + 6 * p, 0x24FFFFFF);
        Gfx.fill(ax + (8 - k) * p, ay + 7 * p, ax + (9 - k) * p, ay + 9 * p, 0x24000000);
        float q = whole(cell / 10), cx = (ax + bx) / 2, cy = (ay + by) / 2;
        if (over && creeper[i] && (i == hit || boomed && age >= 0)) creeper(i, cx, cy, q);
        else if (flag[i]) Art.FLAG.at(cx + q * 0.5f, cy, q, false);
        if (hover) Gfx.fill(ax, ay, bx, by, 0x38FFFFFF);
        if (i == cursor) Gfx.outline(ax, ay, bx, by, 0, 1.5f, 0xFFFFFFFF);
    }

    /** The one that was hit swells and blinks, like in the game. */
    private void creeper(int i, float cx, float cy, float q) {
        float left = boom - time;
        if (i == hit && boomed) {
            float r = cell / 2;
            Gfx.fill(cx - r, cy - r, cx + r, cy + r, 0xFF2A211B);
            return;
        }
        float grow = i == hit ? 1 + 0.5f * Anim.clamp(1 - left / 0.85f) : Anim.back(Anim.clamp((time - at[i]) / 0.18f));
        Gfx.push();
        Gfx.zoom(grow, cx, cy);
        Art.CREEPER.at(cx, cy, q, false);
        if (i == hit && left % 0.2f < 0.1f) Gfx.fill(cx - 4 * q, cy - 4 * q, cx + 4 * q, cy + 4 * q, 0xB0FFFFFF);
        Gfx.pop();
    }

    // ---------- result ----------

    @Override
    protected int side(int x, int y, int w) {
        Gfx.small(Gfx.clipSmall(cats == 0 ? "No cat left" : cats == 1 ? "1 cat watches over you" : cats + " cats watch over you", w), x, y + 3, Gfx.MUTED);
        return y + 13;
    }

    @Override
    protected String end() {
        return "Boom";
    }

    @Override
    protected List<String> facts() {
        return List.of("Fields done", number(cleared), "Time", (int) time / 60 + " min " + (int) time % 60 + " s");
    }

    @Override
    protected int flies() {
        return Math.min(5, cleared * 2);
    }

    @Override
    protected float rest() {
        return 2.3f;
    }

    private static final int[] CARD = {-1, -1, 1, 0, 0, 1, -1, -1, -1, 2, 1, 1, 2, -1, -1, -1, -1, -1, -1, -1, -1};

    static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float c = whole((y2 - y1) / 3.5f), ax = Gfx.snap((x1 + x2) / 2 - 3.5f * c), ay = Gfx.snap((y1 + y2) / 2 - 1.5f * c), p = whole(c / 12);
        int leaf = Gfx.lerpColor(Gfx.lerpColor(Gfx.DEEP, 0xFF62B24E, 0.8f), Gfx.ACCENT, 0.18f);
        for (int i = 0; i < CARD.length; i++) {
            float a = ax + i % 7 * c, b = ay + i / 7 * c;
            boolean even = (i % 7 + i / 7) % 2 == 0;
            Gfx.fill(a, b, a + c, b + c, CARD[i] >= 0 ? even ? EARTH : DARK : even ? leaf : Gfx.lerpColor(leaf, 0xFF0A1A10, 0.14f));
            if (CARD[i] > 0) Gfx.centered(true, c * 0.56f, Integer.toString(CARD[i]), a + c / 2, b + c * 0.22f, NUMBERS[CARD[i]]);
            else if (CARD[i] < 0) Gfx.fill(a, b, a + c, b + p, 0x30FFFFFF);
        }
        Art.FLAG.at(ax + 1.5f * c, ay + 0.5f * c, whole(c / 10), false);
        // now and then a creeper looks out of the grass
        float look = Anim.clamp((float) Math.sin(t * 1.3f) * 3), q = whole(c / 10), hx = ax + 5.5f * c, hy = ay + 1.5f * c;
        Gfx.push();
        Gfx.zoom((0.2f + 0.8f * look) * (1 + 0.25f * lift), hx, hy);
        if (look > 0.05f) Art.CREEPER.at(hx, hy, q, false);
        if (look > 0.05f && lift > 0.3f && t % 0.3f < 0.15f) Gfx.fill(hx - 4 * q, hy - 4 * q, hx + 4 * q, hy + 4 * q, 0xA0FFFFFF);
        Gfx.pop();
    }
}
