package de.slyrex.frosch.hud;

import de.slyrex.frosch.ui.Banana;
import de.slyrex.frosch.ui.Critter;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.feature.Secrets;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Boxes;
import de.slyrex.frosch.ui.Coin;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * One part of the HUD. The player can move, resize, restyle and switch it in the HUD editor. A part
 * draws its box, texts and pictures with the methods at the end of this class, then every style
 * works for it.
 */
public abstract class HudPart {
    /** The groups of the list in the HUD editor. */
    public enum Group {
        BASICS("Basics"), GEAR("Items and gear"), FIGHT("Fights"), WORLD("World"), TOOLS("Tools"), FUN("Fun"), MINECRAFT("From Minecraft");

        public final String title;

        Group(String title) {
            this.title = title;
        }
    }

    public static final float MIN_SIZE = 0.5f, MAX_SIZE = 3;
    /** The kinds of boxes, and the opacity in percent that fits to each of them. The coins belong to a secret and have to stay the last one. */
    public static final String[] BOXES = {"Glass", "Solid", "Outline", "No box", "Tooltip", "Pixel frame", "Coins", "Bananas", "Red frog", "Blue sheep"};
    public static final int[] OPACITY = {66, 100, 100, 100, 94, 100, 92, 96, 94, 94};
    public static final int GLASS = 0, SOLID = 1, OUTLINE = 2, NO_BOX = 3, TOOLTIP = 4, PIXEL = 5, COINS = 6, BANANAS = 7, SMOKE = 8, SHEEP = 9;

    public final String id, title, about;
    public final Group group;
    private final Item icon;
    private ItemStack stack;
    /** Place before anybody moved it: 0 = left or top edge, 1 = right or bottom edge, plus a distance. */
    private final float homeX, homeY;
    private final int dx, dy;
    private final long topId, shownId;

    protected HudPart(String id, String title, float homeX, float homeY, int dx, int dy) {
        this(id, title, "", Group.BASICS, Items.PAPER, homeX, homeY, dx, dy);
    }

    /** id is saved and never changes. about is one short sentence for the list, icon the picture there. */
    protected HudPart(String id, String title, String about, Group group, Item icon, float homeX, float homeY, int dx, int dy) {
        this.id = id;
        this.title = title;
        this.about = about;
        this.group = group;
        this.icon = icon;
        this.homeX = homeX;
        this.homeY = homeY;
        this.dx = dx;
        this.dy = dy;
        topId = Anim.id("hudTop" + id);
        shownId = Anim.id("hudShown" + id);
    }

    public final ItemStack icon() {
        if (stack == null) stack = Icons.of(icon);
        return stack;
    }

    /** Parts that are not there from the start are off until the player adds them. */
    public boolean on() {
        FroschConfig.Spot s = spot();
        return s != null && s.on != null ? s.on : onFromStart();
    }

    public void set(boolean on) {
        change().on = on;
    }

    protected boolean onFromStart() {
        return false;
    }

    /** False while there is nothing to show, e.g. no timer is running. */
    protected boolean filled() {
        return true;
    }

    /** False for parts that draw no {@link #box}. */
    protected boolean boxed() {
        return true;
    }

    /** Size at 100 %. A sample is what the HUD editor shows when there is nothing real to show. */
    public abstract int width(boolean sample);

    public abstract int height(boolean sample);

    /** Draws the part with its top left corner at 0, 0. */
    protected abstract void draw(boolean sample);

    /** Draws the part's own settings (rows of Ui) into the editor and returns the y below them. Most parts have none. */
    public int options(int x, int y, int w) {
        return y;
    }

    /** A small own setting of a part, see HudSettings.choices. */
    protected static int choice(String key) {
        return FroschConfig.get().hud.choices.getOrDefault(key, 0);
    }

    protected static void choose(String key, int n) {
        FroschConfig.get().hud.choices.put(key, n);
        FroschConfig.save();
    }

    // ---------- place and size ----------

    private FroschConfig.Spot spot() {
        return FroschConfig.get().hudSpots.get(id);
    }

    private FroschConfig.Spot change() {
        return FroschConfig.get().hudSpots.computeIfAbsent(id, k -> new FroschConfig.Spot());
    }

    public float size() {
        return size(spot());
    }

    private static float size(FroschConfig.Spot s) {
        return s == null || !(s.size > 0) ? 1 : Math.max(MIN_SIZE, Math.min(MAX_SIZE, s.size));
    }

    /** True when the player gave it a place. */
    public boolean moved() {
        FroschConfig.Spot s = spot();
        return s != null && s.x >= 0;
    }

    /** Width and height at 100 %, with the padding of its style. */
    public float[] extent(boolean sample) {
        return extent(1, sample);
    }

    private float[] extent(float k, boolean sample) {
        HudPart before = turn(this);
        float old = Gfx.unit(k);
        float[] out = {(width(sample) + 2 * pad) * k, (height(sample) + 2 * pad) * k};
        Gfx.unitBack(old);
        turn(before);
        return out;
    }

    /** Where the part is on a screen of this size: x, y, width, height. */
    public float[] place(int screenW, int screenH, boolean sample) {
        FroschConfig.Spot s = spot();
        return at(s, s == null ? null : FroschConfig.get().hud.pins.get(id), extent(size(s), sample), screenW, screenH, s != null && s.y >= 0 ? 0 : top(sample));
    }

    /** Where it would be in a layout that is not used right now. */
    float[] place(HudSettings.Layout l, int screenW, int screenH) {
        FroschConfig.Spot s = l.spots.get(id);
        float top = dy;
        for (HudPart a = above(); a != null; a = a.above()) if (Layouts.has(l, a)) top += a.extent(true)[1] + 4;
        return at(s, l.pins.get(id), extent(size(s), true), screenW, screenH, top);
    }

    /** At its pin, or at a fraction of the free space like in 3.2, or at its first place. */
    private float[] at(FroschConfig.Spot s, HudSettings.Pin pin, float[] extent, int screenW, int screenH, float top) {
        float freeX = Math.max(0, screenW - extent[0]), freeY = Math.max(0, screenH - extent[1]);
        float x = s != null && s.x >= 0 ? s.x * freeX : homeX * freeX + dx;
        float y = s != null && s.y >= 0 ? s.y * freeY : homeY * freeY + top;
        if (pin != null && s != null && pin.x == s.x && pin.y == s.y) {
            x = pin.ax * freeX + pin.dx;
            y = pin.ay * freeY + pin.dy;
        }
        return new float[]{Gfx.snap(Math.max(0, Math.min(freeX, x))), Gfx.snap(Math.max(0, Math.min(freeY, y))), extent[0], extent[1]};
    }

    /** Extra distance to the top while something of Minecraft is in the way. */
    protected float pushDown() {
        return 0;
    }

    /** The part this one stands under until the player moves one of them. */
    protected HudPart above() {
        return null;
    }

    private float top(boolean sample) {
        HudPart a = above();
        if (a == null) return dy + pushDown();
        FroschConfig.Spot s = a.spot();
        float y = a.top(sample);
        if (a.on() && (sample || a.ready()) && (s == null || s.x < 0 && s.y < 0)) y += a.extent(a.size(), sample)[1] + 4;
        return sample ? y : Anim.to(topId, y, 16);
    }

    /** Remembers a new place: as fractions of the free space, and pinned to the nearest edge or the middle. */
    public void moveTo(float x, float y, int screenW, int screenH, boolean sample) {
        FroschConfig.Spot s = change();
        float[] extent = extent(size(s), sample);
        float freeX = Math.max(0, screenW - extent[0]), freeY = Math.max(0, screenH - extent[1]);
        s.x = freeX == 0 ? 0 : Anim.clamp(x / freeX);
        s.y = freeY == 0 ? 0 : Anim.clamp(y / freeY);
        HudSettings.Pin p = new HudSettings.Pin();
        p.x = s.x;
        p.y = s.y;
        p.ax = edge(x + extent[0] / 2, screenW);
        p.ay = edge(y + extent[1] / 2, screenH);
        p.dx = x - p.ax * freeX;
        p.dy = y - p.ay * freeY;
        FroschConfig.get().hud.pins.put(id, p);
    }

    /** The nearest edge (0 or 1) or the middle of the screen, for the middle of a part. */
    public static float edge(float middle, float screen) {
        return middle < screen / 3 ? 0 : middle > screen * 2 / 3 ? 1 : 0.5f;
    }

    public void resize(float size) {
        change().size = Math.max(MIN_SIZE, Math.min(MAX_SIZE, size));
    }

    /** Back to its first place and size. It stays on or off. */
    public void reset() {
        FroschConfig.Spot s = FroschConfig.get().hudSpots.remove(id);
        FroschConfig.get().hud.pins.remove(id);
        if (s != null && s.on != null) set(s.on);
    }

    // ---------- showing it ----------

    /** Asks in its own style whether there is something to show, because the size of texts depends on it. */
    private boolean ready() {
        HudPart before = turn(this);
        boolean yes = filled();
        turn(before);
        return yes;
    }

    /** How much of it can be seen right now, 0 to 1. Its rule lets it fade in and out. */
    final float visible() {
        if (!on()) return 0;
        HudSettings h = FroschConfig.get().hud;
        HudSettings.When w = h.when.isEmpty() ? null : h.when.get(id);
        float a = w == null ? 1 : Anim.to(shownId, Rules.allow(w) ? 1 : 0, 9);
        return a > 0.02f && ready() ? a : 0;
    }

    final void show(float x, float y, float alpha) {
        float old = Gfx.fade(alpha);
        strength = alpha;
        showAt(x, y, size(), false);
        strength = 1;
        Gfx.unfade(old);
    }

    /** Draws the part at its place. */
    public final void show(int screenW, int screenH, boolean sample) {
        float[] p = place(screenW, screenH, sample);
        showAt(p[0], p[1], size(), sample);
    }

    /** Draws the part somewhere else, e.g. as a preview in the menu. */
    public final void showAt(float x, float y, float size, boolean sample) {
        HudPart before = turn(this);
        originX = x + pad * size;
        originY = y + pad * size;
        zoom = size;
        Gfx.push();
        Gfx.move(originX, originY);
        Gfx.zoom(size, 0, 0);
        float old = Gfx.unit(size);
        try {
            draw(sample);
        } finally {
            Gfx.unitBack(old);
            Gfx.pop();
            turn(before);
        }
    }

    // ---------- items: they wait for the boxes and texts of all parts, then those are one big picture and not a hundred small ones ----------

    private static final ItemStack[] ITEMS = new ItemStack[160];
    /** x, y, size and alpha of each of them on the screen. */
    private static final float[] ITEMS_AT = new float[ITEMS.length * 4];
    private static int items;
    private static boolean holding;
    /** Where the part is drawn, how big, and how much of it can be seen. */
    private static float originX, originY, zoom = 1, strength = 1;

    static void holdItems(boolean on) {
        holding = on;
    }

    static void drawItems() {
        for (int i = 0; i < items; i++) {
            float old = Gfx.fade(ITEMS_AT[i * 4 + 3]);
            Gfx.item(ITEMS[i], ITEMS_AT[i * 4], ITEMS_AT[i * 4 + 1], ITEMS_AT[i * 4 + 2]);
            Gfx.unfade(old);
            ITEMS[i] = null;
        }
        items = 0;
    }

    /** An item. Nothing of the same part may lie on top of it. */
    protected static void item(ItemStack stack, float x, float y, float size) {
        if (!holding || items == ITEMS.length) {
            Gfx.item(stack, x, y, size);
            return;
        }
        int k = items * 4;
        ITEMS[items++] = stack;
        ITEMS_AT[k] = originX + x * zoom;
        ITEMS_AT[k + 1] = originY + y * zoom;
        ITEMS_AT[k + 2] = size * zoom;
        ITEMS_AT[k + 3] = strength;
    }

    // ---------- the style: every part draws its box, names and values with these, so that the player can change them ----------

    /** The part that is measured or drawn right now, its style, and the extra space inside of its box. */
    private static HudPart now;
    private static HudSettings.Style look = new HudSettings.Style();
    private static float pad;

    /** From now on the style of this part counts. Returns the part before, which gets its turn again afterwards. */
    private static HudPart turn(HudPart p) {
        HudPart before = now;
        now = p;
        look = p == null ? FroschConfig.get().hud.style : p.style();
        colors(p != null);
        pad = p != null && p.boxed() && look.box != NO_BOX ? Math.max(0, Math.min(8, look.padding)) : 0;
        return before;
    }

    /** The colors of a light menu, while a box that is always dark has its turn. */
    private static Object day;

    /** Some boxes are dark in every design, so their texts must not get dark in a light one. */
    private static void colors(boolean on) {
        if (day != null) Gfx.undress(day);
        boolean night = on && Gfx.light() && (look.box == TOOLTIP || look.box >= COINS);
        day = night ? Gfx.night(look.box == TOOLTIP ? Gfx.ACCENT : look.box == SMOKE ? 0xE6E6CC : look.box == SHEEP ? 0xFFB27A : 0xFFD92E) : null;
    }

    /** Its own style, or the one of all parts. */
    public final HudSettings.Style style() {
        HudSettings h = FroschConfig.get().hud;
        HudSettings.Style own = h.styles.isEmpty() ? null : h.styles.get(id);
        return own != null ? own : h.style;
    }

    /** A small example of a style for the menu: a box with a value in it. */
    public static void example(HudSettings.Style style, String text, float x1, float y1, float x2, float y2) {
        HudSettings.Style old = look;
        float before = pad;
        look = style;
        pad = 0;
        colors(true);
        box(x1, y1, x2, y2);
        center(true, Gfx.BODY, text, (x1 + x2) / 2, (y1 + y2) / 2 - 4, plain());
        colors(false);
        look = old;
        pad = before;
    }

    /** The kinds of boxes the player can pick. */
    public static int[] kinds() {
        return Secrets.open(BOXES.length);
    }

    /** The extra space of the style on each side of a box. */
    protected static int padding() {
        return (int) pad;
    }

    protected static int boxKind() {
        return look.box;
    }

    /** The color of the box when the player picked one, else the given one. */
    protected static int boxColor(int theme) {
        return 0xFF000000 | (look.boxColor < 0 ? theme : look.boxColor) & 0xFFFFFF;
    }

    protected static float corners() {
        return Math.max(0, Math.min(10, look.round));
    }

    /** The box a part sits on. */
    protected static void box(float x1, float y1, float x2, float y2) {
        box(x1, y1, x2, y2, corners());
    }

    /** The same with other corners, for the kinds of boxes that have round ones. */
    protected static void box(float x1, float y1, float x2, float y2, float r) {
        x1 -= pad;
        y1 -= pad;
        x2 += pad;
        y2 += pad;
        float a = Anim.clamp(look.opacity / 100f);
        switch (look.box) {
            case NO_BOX -> {
            }
            case OUTLINE -> Boxes.line(x1, y1, x2, y2, r, Math.max(1, Gfx.hair()), Gfx.alpha(boxColor(Gfx.ACCENT), a));
            case TOOLTIP -> tooltip(x1, y1, x2, y2, a);
            case PIXEL -> frame(x1, y1, x2, y2, boxColor(Gfx.WINDOW_TOP), a);
            case COINS -> coins(x1, y1, x2, y2, a);
            case BANANAS -> bananas(x1, y1, x2, y2, a);
            case SMOKE -> smoke(x1, y1, x2, y2, a);
            case SHEEP -> sheep(x1, y1, x2, y2, a);
            default -> {
                Boxes.fill(x1, y1, x2, y2, r, Gfx.alpha(boxColor(Gfx.WINDOW_TOP), a));
                if (look.box != SOLID) Boxes.line(x1, y1, x2, y2, r, Gfx.hair(), Gfx.STROKE_SOFT);
            }
        }
    }

    /** Like the box around the name of an item: cut corners, and a line that gets darker towards the bottom. */
    private static void tooltip(float x1, float y1, float x2, float y2, float a) {
        int own = look.boxColor;
        int back = Gfx.alpha(own < 0 ? 0xFF100010 : 0xFF000000 | Gfx.mix(own, 0, 0.88f), a);
        int top = own < 0 ? 0x505000FF : 0xC0000000 | own, bottom = own < 0 ? 0x5028007F : 0xC0000000 | Gfx.mix(own, 0, 0.5f);
        Gfx.fill(x1 + 1, y1, x2 - 1, y2, back);
        Gfx.fill(x1, y1 + 1, x1 + 1, y2 - 1, back);
        Gfx.fill(x2 - 1, y1 + 1, x2, y2 - 1, back);
        Gfx.fill(x1 + 1, y1 + 1, x1 + 2, y2 - 1, top, bottom);
        Gfx.fill(x2 - 2, y1 + 1, x2 - 1, y2 - 1, top, bottom);
        Gfx.fill(x1 + 2, y1 + 1, x2 - 2, y1 + 2, top);
        Gfx.fill(x1 + 2, y2 - 2, x2 - 2, y2 - 1, bottom);
    }

    /** Black, with an edge that is notched like the one of a coin, and a small coin on the corner. */
    private static void coins(float x1, float y1, float x2, float y2, float a) {
        int light = Gfx.alpha(0xFFFFE61F, a), dark = Gfx.alpha(0xFFD79A00, a), notch = Gfx.alpha(0xFF6B4A00, a);
        Gfx.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, Gfx.alpha(0xFF14120B, a), Gfx.alpha(0xFF0A0906, a));
        Gfx.fill(x1 + 2, y1, x2 - 2, y1 + 1, light);
        Gfx.fill(x1, y1 + 2, x1 + 1, y2 - 2, light, dark);
        Gfx.fill(x2 - 1, y1 + 2, x2, y2 - 2, light, dark);
        Gfx.fill(x1 + 2, y2 - 1, x2 - 2, y2, dark);
        Gfx.fill(x1 + 1, y1 + 1, x1 + 2, y1 + 2, light);
        Gfx.fill(x2 - 2, y1 + 1, x2 - 1, y1 + 2, light);
        Gfx.fill(x1 + 1, y2 - 2, x1 + 2, y2 - 1, dark);
        Gfx.fill(x2 - 2, y2 - 2, x2 - 1, y2 - 1, dark);
        for (float x = x1 + 7; x < x2 - 5; x += 4) {
            Gfx.fill(x, y1, x + 1, y1 + 1, dark);
            Gfx.fill(x, y2 - 1, x + 1, y2, notch);
        }
        Coin.draw(x1 + 1.5f, y1 + 1.5f, 3.5f, 0);
    }

    /** Dark wood in a yellow peel with brown spots and brown ends, and a banana on the corner. */
    private static void bananas(float x1, float y1, float x2, float y2, float a) {
        int light = Gfx.alpha(0xFFFFF08A, a), peel = Gfx.alpha(0xFFFFD92E, a), low = Gfx.alpha(0xFFDDA41A, a), brown = Gfx.alpha(0xFF6B4420, a);
        Gfx.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, Gfx.alpha(0xFF2E1F10, a), Gfx.alpha(0xFF20150A, a));
        Gfx.fill(x1 + 2, y1 - 0.5f, x2 - 2, y1 + 1, light, peel);
        Gfx.fill(x1 - 0.5f, y1 + 2, x1 + 1, y2 - 2, peel, low);
        Gfx.fill(x2 - 1, y1 + 2, x2 + 0.5f, y2 - 2, peel, low);
        Gfx.fill(x1 + 2, y2 - 1, x2 - 2, y2 + 0.5f, low);
        Gfx.fill(x1 + 0.5f, y1 + 0.5f, x1 + 2, y1 + 2, light);
        Gfx.fill(x2 - 2, y1 + 0.5f, x2 - 0.5f, y1 + 2, brown);
        Gfx.fill(x1 + 0.5f, y2 - 2, x1 + 2, y2 - 0.5f, brown);
        Gfx.fill(x2 - 2, y2 - 2, x2 - 0.5f, y2 - 0.5f, low);
        for (float x = x1 + 12, i = 0; x < x2 - 5; x += 9 + 5 * (i++ % 3)) {
            Gfx.fill(x, y1 - 0.5f, x + 2, y1 + 0.5f, brown);
            Gfx.fill(x + 5, y2 - 0.5f, x + 6, y2 + 0.5f, brown);
        }
        Banana.draw(x1 + 1.5f, y1 + 1, 4.6f, -12);
    }

    /** Dark red in a cream line, with the frog that smokes on the corner. */
    private static void smoke(float x1, float y1, float x2, float y2, float a) {
        int cream = Gfx.alpha(0xFFE6E6CC, a), low = Gfx.alpha(0xFFB98A84, a), red = Gfx.alpha(0xFF8E1622, a);
        Gfx.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, Gfx.alpha(0xFF450008, a), Gfx.alpha(0xFF240303, a));
        Gfx.fill(x1 + 2, y1, x2 - 2, y1 + 1, cream);
        Gfx.fill(x1, y1 + 2, x1 + 1, y2 - 2, cream, low);
        Gfx.fill(x2 - 1, y1 + 2, x2, y2 - 2, cream, low);
        Gfx.fill(x1 + 2, y2 - 1, x2 - 2, y2, low);
        for (int i = 0; i < 4; i++) {
            float x = i % 2 == 0 ? x1 + 1 : x2 - 2, y = i < 2 ? y1 + 1 : y2 - 2;
            Gfx.fill(x, y, x + 1, y + 1, red);
        }
        Critter.stand(false, x1 + 1, y1 + 4, 4.6f);
    }

    /** Dark blue with wool all around, and the sheep on the corner. */
    private static void sheep(float x1, float y1, float x2, float y2, float a) {
        int light = Gfx.alpha(0xFFD6F7FF, a), wool = Gfx.alpha(0xFF8FE0F2, a), low = Gfx.alpha(0xFF3FB4CE, a);
        Gfx.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, Gfx.alpha(0xFF0E4A5A, a), Gfx.alpha(0xFF08323E, a));
        Gfx.fill(x1 + 1, y1, x2 - 1, y1 + 1, wool);
        Gfx.fill(x1, y1 + 1, x1 + 1, y2 - 1, wool, low);
        Gfx.fill(x2 - 1, y1 + 1, x2, y2 - 1, wool, low);
        Gfx.fill(x1 + 1, y2 - 1, x2 - 1, y2, low);
        // small curls
        for (float x = x1 + 3; x < x2 - 4; x += 5) {
            Gfx.fill(x, y1 - 1, x + 3, y1, light);
            Gfx.fill(x, y2, x + 3, y2 + 1, low);
        }
        for (float y = y1 + 3; y < y2 - 4; y += 5) {
            Gfx.fill(x1 - 1, y, x1, y + 3, wool);
            Gfx.fill(x2, y, x2 + 1, y + 3, wool);
        }
        Critter.draw(true, x1 + 1.5f, y1 + 1, 4.8f, -8);
    }

    /** A frame of single pixels with cut corners, lit from the top left like the windows of Minecraft. */
    private static void frame(float x1, float y1, float x2, float y2, int color, float a) {
        int dark = Gfx.alpha(0xFF000000 | Gfx.mix(color, 0, 0.75f), a), light = Gfx.alpha(0xFF000000 | Gfx.mix(color, 0xFFFFFF, 0.3f), a);
        int shade = Gfx.alpha(0xFF000000 | Gfx.mix(color, 0, 0.4f), a);
        Gfx.fill(x1 + 1, y1, x2 - 1, y1 + 1, dark);
        Gfx.fill(x1 + 1, y2 - 1, x2 - 1, y2, dark);
        Gfx.fill(x1, y1 + 1, x1 + 1, y2 - 1, dark);
        Gfx.fill(x2 - 1, y1 + 1, x2, y2 - 1, dark);
        Gfx.fill(x1 + 1, y1 + 1, x2 - 2, y1 + 2, light);
        Gfx.fill(x1 + 1, y1 + 2, x1 + 2, y2 - 2, light);
        Gfx.fill(x1 + 2, y2 - 2, x2 - 1, y2 - 1, shade);
        Gfx.fill(x2 - 2, y1 + 2, x2 - 1, y2 - 2, shade);
        Gfx.fill(x1 + 2, y1 + 2, x2 - 2, y2 - 2, Gfx.alpha(color, a));
    }

    /** Color of names and other quiet texts. */
    protected static int quiet() {
        return paint(look.names, Gfx.MUTED);
    }

    /** Color of values and normal texts. */
    protected static int plain() {
        return paint(look.values, Gfx.TEXT);
    }

    /** Color of the one important thing. */
    protected static int accent() {
        return paint(look.marks, Gfx.ACCENT);
    }

    /** The rainbow runs over the whole screen, so neighbors do not have the same color. */
    private static int paint(int wish, int theme) {
        return wish == HudSettings.RAINBOW ? Gfx.rainbow((originX + originY) * 0.003f) : wish < 0 ? theme : 0xFF000000 | wish & 0xFFFFFF;
    }

    /** Whether lines have a small picture in front of them. */
    protected static boolean icons() {
        return look.icons;
    }

    /** How much of the part can be seen, for Minecraft's own drawing calls. */
    protected static float strength() {
        return strength;
    }

    /** Text of the HUD: in the font of the style, and with a shadow when it has one. */
    protected static void write(boolean bold, float size, String s, float x, float y, int color) {
        int dark = Gfx.alpha(0xB0000000, (color >>> 24) / 255f);
        if (!look.pixelFont) {
            float d = Math.max(Gfx.pixel(), size / 14);
            if (look.shadow) Gfx.text(bold, size, s, x + d, y + d, dark);
            Gfx.text(bold, size, s, x, y, color);
            return;
        }
        // both fonts stand on the same line
        float px = pixelSize(size), top = Gfx.snap(y + (size - px) * 0.875f), left = Gfx.snap(x);
        Component text = Component.literal(s);
        if (look.shadow) Gfx.vanilla(text, left + px / 8, top + px / 8, px, dark);
        Gfx.vanilla(text, left, top, px, color);
    }

    /** Text that ends at x. */
    protected static void right(boolean bold, float size, String s, float x, float y, int color) {
        write(bold, size, s, x - measure(bold, size, s), y, color);
    }

    protected static void center(boolean bold, float size, String s, float cx, float y, int color) {
        write(bold, size, s, cx - measure(bold, size, s) / 2, y, color);
    }

    protected static float measure(boolean bold, float size, String s) {
        return look.pixelFont ? Minecraft.getInstance().font.width(s) * pixelSize(size) / 8 : Gfx.measure(bold, size, s);
    }

    /** Shortens a text with "…" so it fits. */
    protected static String clip(boolean bold, float size, String s, float w) {
        if (!look.pixelFont) return Gfx.clip(s, w, bold, size);
        if (measure(bold, size, s) <= w) return s;
        return Minecraft.getInstance().font.plainSubstrByWidth(s, (int) ((w - measure(bold, size, "…")) * 8 / pixelSize(size))) + "…";
    }

    /** Minecraft's letters are 8 pixels high and only sharp when each of them is a whole number of real pixels. */
    private static float pixelSize(float size) {
        return Math.max(1, Math.round(size / 8 / Gfx.pixel())) * 8 * Gfx.pixel();
    }
}
