package de.slyrex.frosch.feature;

import de.slyrex.frosch.Calc;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.SearchSettings;
import de.slyrex.frosch.mixin.ContainerScreenAccessor;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.SearchField;
import net.fabricmc.fabric.api.client.rendering.v1.ExtractItemDecorationsCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Finds items in chests, shulker boxes and the inventory. It only marks them, it never moves anything. */
public final class ItemSearch {
    /** Something that fills a box with a color: the menu, or Minecraft at a slot. */
    public interface Painter {
        void fill(float x1, float y1, float x2, float y2, int color);
    }

    /** So many milliseconds after a chest was closed the next one is still searched for the same thing. */
    private static final long KEEP = 120_000;
    /** With this many slots of its own a screen counts as a chest. */
    private static final int CHEST = 27;

    private static String text = "", kept = "";
    private static long closed;
    private static ItemQuery query = new ItemQuery("");

    /** The open screen, and what is known about each of its slots. */
    private static AbstractContainerScreen<?> screen;
    private static ItemStack[] stacks = {};
    private static ItemWords[] words = {};
    private static int[] sizes = {}, found = {};
    /** This slot is read again although it looks the same: some changes happen inside of an item. */
    private static int again;
    /** Minecraft draws the slots in order, so the next one is looked for from here on. */
    private static int next;
    /** 0 to 1: how strong the marks are right now. */
    private static float strength;
    private static int slots, theirs, own;

    static {
        ExtractItemDecorationsCallback.EVENT.register((g, font, stack, x, y) -> slot(g, stack, x, y));
    }

    private ItemSearch() {
    }

    /** Called when a screen with items opens, and again when the window changes its size. */
    public static void attach(AbstractContainerScreen<?> s) {
        SearchSettings c = FroschConfig.get().search;
        // creative mode has its own search and does not pass typed letters on
        if (!c.on || s instanceof CreativeModeInventoryScreen) return;
        if (s != screen) {
            text = wanted(s) && c.keep && System.currentTimeMillis() - closed < KEEP ? kept : "";
            query = new ItemQuery(text);
            show(s);
        }
        Screens.getWidgets(s).add(new SearchField(s));
        ScreenEvents.remove(s).register(x -> {
            if (s != screen) return;
            closed = System.currentTimeMillis();
            show(null);
        });
    }

    private static void show(AbstractContainerScreen<?> s) {
        screen = s;
        stacks = new ItemStack[0];
        strength = 0;
    }

    /** True when the field is there without being called. */
    public static boolean wanted(AbstractContainerScreen<?> s) {
        SearchSettings c = FroschConfig.get().search;
        if (s instanceof InventoryScreen) return c.inventory;
        return s.getMenu().slots.stream().filter(x -> !mine(x)).count() >= CHEST ? c.chests : c.others;
    }

    private static boolean mine(Slot slot) {
        return slot.container instanceof Inventory;
    }

    public static String text() {
        return text;
    }

    public static boolean active() {
        return !query.isEmpty();
    }

    public static List<String> favorites() {
        SearchSettings c = FroschConfig.get().search;
        if (c.favorites == null) c.favorites = new ArrayList<>();
        return c.favorites;
    }

    /** Adds a search to the favorites or takes it out again. */
    public static void like(String search) {
        String s = search.trim();
        if (!s.isEmpty() && !favorites().remove(s)) favorites().add(s);
        FroschConfig.save();
    }

    /** The search for exactly this item. */
    public static String exact(ItemStack stack) {
        return '"' + stack.getHoverName().getString().replace("\"", "") + '"';
    }

    public static void search(String typed) {
        text = kept = typed;
        query = new ItemQuery(typed);
        // without a search the old marks fade out, so they are not forgotten
        if (active()) for (int i = 0; i < stacks.length; i++) found[i] = words[i] == null ? 0 : query.found(words[i]);
    }

    /** Called every frame before the slots are drawn. Only slots that changed are read, and one more in turn. */
    public static void frame() {
        if (screen == null) return;
        List<Slot> all = screen.getMenu().slots;
        int n = all.size();
        if (stacks.length != n) {
            stacks = new ItemStack[n];
            words = new ItemWords[n];
            sizes = new int[n];
            found = new int[n];
        }
        next = slots = theirs = own = 0;
        strength = Anim.to("searchMarks", active() ? 1 : 0, 18);
        if (!active()) return;
        again = (again + 1) % Math.max(1, n);
        for (int i = 0; i < n; i++) {
            Slot slot = all.get(i);
            ItemStack stack = slot.getItem();
            if (stack != stacks[i] || stack.getCount() != sizes[i] || i == again) {
                stacks[i] = stack;
                sizes[i] = stack.getCount();
                words[i] = stack.isEmpty() ? null : ItemWords.of(stack);
                found[i] = words[i] == null ? 0 : query.found(words[i]);
            }
            if (found[i] == 0 || !slot.isActive()) continue;
            slots++;
            if (mine(slot)) own += found[i];
            else theirs += found[i];
        }
    }

    /** How many items were found. */
    public static int items() {
        return own + theirs;
    }

    /** "128 in here, 64 in your inventory" */
    public static String summary() {
        if (items() == 0) return "Nothing found";
        String where = slots == 1 ? "one slot" : slots + " slots";
        if (screen instanceof InventoryScreen) return Calc.formatLong(items()) + " in " + where;
        return Calc.formatLong(theirs) + " in here, " + Calc.formatLong(own) + " in your inventory";
    }

    /** Minecraft has just drawn the item of a slot. Tooltips and the item on the cursor come later and stay above the mark. */
    private static void slot(GuiGraphicsExtractor g, ItemStack stack, int x, int y) {
        if (strength < 0.01f || screen == null || Minecraft.getInstance().gui.screen() != screen) return;
        List<Slot> all = screen.getMenu().slots;
        int i = next, n = Math.min(stacks.length, all.size());
        // since 26.4 slots are widgets, so x and y count from the corner of the window
        int left = ((ContainerScreenAccessor) screen).frosch$left(), top = ((ContainerScreenAccessor) screen).frosch$top();
        while (i < n && (all.get(i).x + left != x || all.get(i).y + top != y || all.get(i).getItem() != stack)) i++;
        if (i == n) return;
        Painter p = (x1, y1, x2, y2, color) -> g.fill((int) x1, (int) y1, (int) x2, (int) y2, color);
        // empty slots are never drawn, so the first item brings the darkness for all of them
        if (next == 0) for (Slot s : all) if (s.isActive() && s.getItem().isEmpty()) mark(p, s.x + left, s.y + top, 16, false, strength);
        next = i + 1;
        mark(p, x, y, 16, found[i] > 0, strength);
    }

    /** Marks a slot: what was found gets a sign, everything else gets dark. */
    public static void mark(Painter p, float x, float y, float size, boolean hit, float strength) {
        SearchSettings c = FroschConfig.get().search;
        float x2 = x + size, y2 = y + size, line = size / 16;
        if (!hit) {
            p.fill(x, y, x2, y2, Math.round(2.55f * Math.clamp(c.dark, 0, 95) * strength) << 24);
            return;
        }
        int rgb = c.color == 0 ? Gfx.ACCENT & 0xFFFFFF : c.color & 0xFFFFFF, color = Math.round(255 * strength) << 24 | rgb;
        float x0 = x - line, y0 = y - line, x3 = x2 + line, y3 = y2 + line;
        if (c.style == 1) {
            float arm = 5 * line;
            for (int k = 0; k < 4; k++) {
                float cx = k % 2 == 0 ? x0 : x3 - line, cy = k < 2 ? y0 : y3 - line;
                p.fill(k % 2 == 0 ? x0 : x3 - arm, cy, k % 2 == 0 ? x0 + arm : x3, cy + line, color);
                p.fill(cx, k < 2 ? y0 + line : y3 - arm, cx + line, k < 2 ? y0 + arm : y3 - line, color);
            }
            return;
        }
        if (c.style == 2) {
            float wave = 0.24f + 0.12f * (float) Math.sin(Anim.time() * 4);
            p.fill(x, y, x2, y2, Math.round(255 * wave * strength) << 24 | rgb);
            color = Math.round(120 * strength) << 24 | rgb;
        }
        p.fill(x0, y0, x3, y, color);
        p.fill(x0, y2, x3, y3, color);
        p.fill(x0, y, x, y2, color);
        p.fill(x2, y, x3, y2, color);
    }
}
