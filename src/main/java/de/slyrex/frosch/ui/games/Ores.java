package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The 2048 game with blocks: two equal ones become the next better one, from coal to netherite and beyond. The field is 100 units wide. */
final class Ores extends Game {
    private static final int SIZE = 4;
    private static final Item[] BLOCKS = {Items.COAL_BLOCK, Items.RAW_COPPER_BLOCK, Items.IRON_BLOCK, Items.AMETHYST_BLOCK, Items.LAPIS_BLOCK, Items.REDSTONE_BLOCK, Items.GOLD_BLOCK, Items.EMERALD_BLOCK,
            Items.DIAMOND_BLOCK, Items.ANCIENT_DEBRIS, Items.NETHERITE_BLOCK, Items.BEACON, Items.DRAGON_EGG};
    private static final String[] NAMES = {"Coal", "Copper", "Iron", "Amethyst", "Lapis", "Redstone", "Gold", "Emerald", "Diamond", "Ancient debris", "Netherite", "Beacon", "Dragon egg"};
    /** The color of the tile behind every block. */
    private static final int[] COLORS = {0x5A626C, 0xC9794F, 0xD5D8DA, 0xB48AE8, 0x3F68D8, 0xD23A2C, 0xF2C53D, 0x35CE6C, 0x5CE0DC, 0x9A6B58, 0x6A5F66, 0xA8F0F5, 0x8A4FD0};
    private static final ItemStack[] STACKS = new ItemStack[BLOCKS.length];
    private static final int NETHERITE = 11;
    private static final float GAP = 3, TILE = (100 - GAP * (SIZE + 1)) / SIZE, SLIDE = 0.09f, POP = 0.17f;

    /** A block on its way. One that joins disappears in the block at its goal. */
    private record Slide(int from, int to, int level) {
    }

    /** 0 = empty, 1 = coal and so on. */
    private int[] board = new int[SIZE * SIZE];
    /** When a block came into the picture, and when two became one there. */
    private final float[] born = new float[SIZE * SIZE], joined = new float[SIZE * SIZE];
    private final List<Slide> slides = new ArrayList<>();
    private float slid = -9, bumped = -9, ended;
    private int top = 1, moves, bumpWay;
    /** Where the mouse took hold, and whether this pull already moved the blocks. */
    private float holdX, holdY;
    private boolean pulled;

    private static ItemStack stack(int level) {
        int i = level - 1;
        if (STACKS[i] == null) STACKS[i] = Icons.of(BLOCKS[i]);
        return STACKS[i];
    }

    @Override
    protected void fit(float maxW, float maxH) {
        w = h = (float) Math.floor(Math.min(maxW, maxH));
        px = w / 100;
    }

    @Override
    protected void start() {
        Arrays.fill(born, -9);
        Arrays.fill(joined, -9);
        add(0);
        add(0);
    }

    /** A new block in an empty place, mostly coal. */
    private void add(float at) {
        int free = 0;
        for (int v : board) if (v == 0) free++;
        int pick = free == 0 ? -1 : RANDOM.nextInt(free);
        for (int i = 0; i < board.length && pick >= 0; i++) {
            if (board[i] != 0 || pick-- > 0) continue;
            board[i] = RANDOM.nextFloat() < 0.1f ? 2 : 1;
            born[i] = at;
        }
    }

    @Override
    protected void update(float dt) {
    }

    @Override
    protected void key(Key k) {
        if (k.ordinal() <= Key.DOWN.ordinal()) push(k == Key.RIGHT ? 0 : k == Key.DOWN ? 1 : k == Key.LEFT ? 2 : 3);
    }

    @Override
    protected boolean drags() {
        return true;
    }

    @Override
    protected void press(float mx, float my, boolean right) {
        holdX = mx;
        holdY = my;
        pulled = false;
    }

    @Override
    protected void drag(float mx, float my) {
        float dx = mx - holdX, dy = my - holdY;
        if (pulled || over || Math.max(Math.abs(dx), Math.abs(dy)) < 14) return;
        pulled = true;
        push(Math.abs(dx) > Math.abs(dy) ? dx > 0 ? 0 : 2 : dy > 0 ? 1 : 3);
    }

    /** The cell of a line that is k steps away from the side to which everything moves. */
    private static int cell(int way, int line, int k) {
        int at = way < 2 ? SIZE - 1 - k : k;
        return way % 2 == 0 ? line * SIZE + at : at * SIZE + line;
    }

    /** Moves everything to a side: 0 = right, 1 = down, 2 = left, 3 = up. */
    private void push(int way) {
        int[] next = new int[board.length];
        List<Slide> found = new ArrayList<>();
        boolean moved = false;
        int sum = 0, best = 0;
        for (int line = 0; line < SIZE; line++) {
            int to = 0, before = 0;
            for (int k = 0; k < SIZE; k++) {
                int from = cell(way, line, k), v = board[from];
                if (v == 0) continue;
                boolean joins = v == before && v < BLOCKS.length;
                int goal = cell(way, line, joins ? to - 1 : to++);
                next[goal] = joins ? v + 1 : v;
                before = joins ? 0 : v;
                found.add(new Slide(from, goal, v));
                moved |= goal != from;
                if (!joins) continue;
                joined[goal] = time + SLIDE;
                sum += 1 << v + 1;
                best = Math.max(best, v + 1);
                burst(mid(goal % SIZE), mid(goal / SIZE), 6 + v, 34 + 3 * v, 0.45f, COLORS[v], 0xFFFFFF);
            }
        }
        if (!moved) {
            bumped = time;
            bumpWay = way;
            Beep.TICK.play(0.6f);
            return;
        }
        board = next;
        slides.clear();
        slides.addAll(found);
        slid = time;
        moves++;
        score += sum;
        if (best > 0) Beep.CHIME.play(0.62f + 0.1f * best);
        else Beep.SLIDE.play();
        if (best > top) reached(best);
        add(time + SLIDE);
        if (!stuck()) return;
        over = true;
        ended = time + 0.3f;
        Beep.OVER.play();
    }

    private void reached(int level) {
        top = level;
        if (level < 4) return;
        sparks.word(NAMES[level - 1], 50, 46, 0xFF000000 | Gfx.mix(COLORS[level - 1], 0xFFFFFF, 0.4f));
        Beep.GROW.play(level >= NETHERITE ? 0.8f : 1);
        if (level >= NETHERITE) for (int i = 0; i < 4; i++) burst(20 + 20 * i, 40, 20, 80, 1, 0xFFD166, 0x7DD3FC, 0xF9A8D4, 0xFFFFFF);
    }

    /** True when there is no move left. */
    private boolean stuck() {
        for (int i = 0; i < board.length; i++) {
            if (board[i] == 0 || board[i] < BLOCKS.length && (i % SIZE < SIZE - 1 && board[i] == board[i + 1] || i / SIZE < SIZE - 1 && board[i] == board[i + SIZE])) return false;
        }
        return true;
    }

    private static float mid(float cell) {
        return GAP + TILE / 2 + cell * (TILE + GAP);
    }

    // ---------- drawing ----------

    @Override
    protected void draw() {
        Gfx.fill(x, y, x + w, y + h, Gfx.WATER, Gfx.DEEP);
        for (int i = 0; i < board.length; i++) {
            float ax = sx(mid(i % SIZE) - TILE / 2), ay = sy(mid(i / SIZE) - TILE / 2);
            Gfx.round(ax, ay, ax + TILE * px, ay + TILE * px, 6, 0x40000000);
        }
        float push = Anim.clamp(1 - (time - bumped) / 0.14f), off = 2.2f * (float) Math.sin(push * Math.PI), t = (time - slid) / SLIDE;
        Gfx.push();
        Gfx.move((bumpWay == 0 ? off : bumpWay == 2 ? -off : 0) * px, (bumpWay == 1 ? off : bumpWay == 3 ? -off : 0) * px);
        if (t < 1) {
            float u = Anim.out(t);
            for (Slide s : slides) tile(s.level, Anim.lerp(s.from % SIZE, s.to % SIZE, u), Anim.lerp(s.from / SIZE, s.to / SIZE, u), 1);
        } else for (int i = 0; i < board.length; i++) {
            if (board[i] == 0 || time < born[i]) continue;
            float grow = Anim.back(Anim.clamp((time - born[i]) / POP)), join = Anim.clamp((time - joined[i]) / POP);
            tile(board[i], i % SIZE, i / SIZE, grow * (1 + 0.16f * (float) Math.sin(join * Math.PI)));
            // at the end everything turns gray, one block after the other
            if (over) veil(i, 0.6f * Anim.clamp((time - ended) * 4 - i * 0.14f));
        }
        Gfx.pop();
    }

    private void veil(int i, float a) {
        float ax = sx(mid(i % SIZE) - TILE / 2), ay = sy(mid(i / SIZE) - TILE / 2);
        Gfx.round(ax, ay, ax + TILE * px, ay + TILE * px, 6, Gfx.alpha(0xFF14181C, a));
    }

    private void tile(int level, float col, float row, float grow) {
        if (grow <= 0.02f) return;
        block(level, sx(mid(col)), sy(mid(row)), TILE * px * grow, true);
    }

    /** A block on its colored tile. */
    private static void block(int level, float cx, float cy, float size, boolean value) {
        int c = 0xFF000000 | COLORS[level - 1];
        float r = size / 2, item = size * 0.68f;
        Gfx.round(cx - r, cy - r, cx + r, cy + r, 6, 6, Gfx.lerpColor(c, 0xFF12181C, 0.42f), Gfx.lerpColor(c, 0xFF12181C, 0.66f));
        Gfx.outline(cx - r, cy - r, cx + r, cy + r, 6, Gfx.alpha(c, 0.7f));
        Gfx.item(stack(level), cx - item / 2, cy - item / 2 - (value ? size * 0.05f : 0), item);
        if (value && size > 26) Gfx.smallRight(Integer.toString(1 << level), cx + r - 4, cy + r - 9, 0xD0FFFFFF);
    }

    // ---------- result ----------

    @Override
    protected int side(int x, int y, int w) {
        for (int i = 0; i < 2; i++) {
            int level = Math.min(BLOCKS.length, top + i);
            Gfx.item(stack(level), x, y + i * 17, 13);
            Gfx.small(Gfx.clipSmall(i == 0 ? NAMES[level - 1] : level == top ? "Nothing is better" : "Next " + NAMES[level - 1], w - 18), x + 18, y + 4 + i * 17, i == 0 ? Gfx.TEXT : Gfx.DIM);
        }
        return y + 36;
    }

    @Override
    protected String end() {
        return top >= NETHERITE ? "What a treasure" : "No move left";
    }

    @Override
    protected List<String> facts() {
        return List.of("Best block", NAMES[top - 1], "Moves", number(moves));
    }

    @Override
    protected int flies() {
        return Math.min(4, score / 700);
    }

    @Override
    protected float rest() {
        return 1.3f;
    }

    static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float size = (y2 - y1) * 0.5f, cx = (x1 + x2) / 2, cy = (y1 + y2) / 2, beat = t / 1.5f, u = beat % 1;
        // one block waits, an equal one slides to it, and they become the next one
        int level = 1 + (int) beat % (NETHERITE - 1);
        float way = Anim.inOut(Anim.clamp(u / 0.3f)), join = Anim.clamp((u - 0.3f) / 0.16f);
        for (int i = -1; i < 2; i++) Gfx.round(cx + i * size * 1.12f - size / 2, cy - size / 2, cx + i * size * 1.12f + size / 2, cy + size / 2, 6, 0x40000000);
        if (u < 0.3f || t == 0) {
            block(level, cx, cy, size, false);
            block(level, cx - size * 1.12f * (1 - way), cy, size, false);
        } else block(level + 1, cx, cy, size * (1 + (0.14f + 0.08f * lift) * (float) Math.sin(join * Math.PI)), false);
    }
}
