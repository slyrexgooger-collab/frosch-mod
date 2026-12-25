package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.SearchSettings;
import de.slyrex.frosch.feature.ItemQuery;
import de.slyrex.frosch.feature.ItemSearch;
import de.slyrex.frosch.feature.ItemWords;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

/** The item search: a chest to try it out on the left, the settings and the saved searches on the right. */
public class SearchPage extends Page {
    private static final String[] PLACES = {"Above", "Below"}, SIDES = {"Left", "Middle", "Right"}, STYLES = {"Frame", "Corners", "Light"}, DOUBLE = {"Never", "While searching", "Always"};
    /** What can be typed, and what it means. */
    private static final String[][] EXAMPLES = {
            {"diamond", "Every word has to be in the name, an enchantment or the lore. It also looks into boxes."},
            {"\"stone\"", "In quotes: only this exact name, no cobblestone."},
            {"stone -brick", "A minus leaves things out."},
            {"sword, axe", "A comma means that one of them is enough."},
            {"#logs", "A tag of Minecraft, for example #planks, #swords or #wool."},
            {"@minecraft", "Everything that comes from one mod."}};
    private static final int COLS = 9, ROWS = 3;

    private final Scroll list = new Scroll();
    private final List<ItemStack> chest = sample();
    private final List<ItemWords> words = chest.stream().map(s -> s.isEmpty() ? null : ItemWords.of(s)).toList();
    private ItemQuery query = new ItemQuery("");
    private ItemQuery looked;
    private int lookedWith;
    private final int[] found = new int[COLS * ROWS];
    private final TextField field = new TextField("Try it here", 60, t -> query = new ItemQuery(t)).icon(Icon.SEARCH);

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        int left = half(), stage = Math.max(96, Math.min(190, bottom - y - 74));
        stage(x1, y, left, stage);
        examples(x1, y + stage + 8, left);
        int x = x1 + left + 10, w = x2 - x - 4, start = list.begin(x, y, x + w, bottom);
        list.end(start, settings(x, start, w));
        return bottom;
    }

    // ---------- the chest ----------

    private void stage(int x, int y, int w, int h) {
        SearchSettings c = FroschConfig.get().search;
        Gfx.round(x, y, x + w, y + h, 8, Gfx.WELL);
        int cell = Math.max(12, Math.min(26, Math.min((w - 28) / COLS, (h - 56) / ROWS))), cw = cell * COLS + 12, ch = cell * ROWS + 22;
        boolean used = field.focusedNow() || !field.isEmpty();
        // the field moves around the chest like it does in the game
        float below = Anim.to("searchTryPlace", c.place == 1 ? 1 : 0, 12), fw = Anim.to("searchTryWide", used ? cw : Math.min(cw, 96), 18);
        float cx = x + (w - cw) / 2f, cy = y + (h - ch) / 2f + 11 - 22 * below, fx = cx + (cw - fw) * Anim.to("searchTrySide", Math.clamp(c.side, 0, 2) / 2f, 12);
        Gfx.shadow(cx, cy + 2, cx + cw, cy + ch + 2, 6, 8, 0x66000000);
        Gfx.round(cx, cy, cx + cw, cy + ch, 6, Gfx.PANEL);
        Gfx.outline(cx, cy, cx + cw, cy + ch, 6, Gfx.STROKE);
        look(c);
        int sum = 0;
        float strength = Anim.to("searchTry", query.isEmpty() ? 0 : 1, 16), size = cell - 2;
        for (int i = 0; i < chest.size(); i++) {
            float sx = cx + 7 + i % COLS * cell, sy = cy + 17 + i / COLS * cell;
            ItemStack stack = chest.get(i);
            Gfx.fill(sx, sy, sx + size, sy + size, Gfx.WELL);
            Gfx.item(stack, sx + size / 16, sy + size / 16, size * 0.875f);
            if (stack.getCount() > 1) Gfx.smallRight(String.valueOf(stack.getCount()), sx + size, sy + size - 7, 0xFFFFFFFF);
            sum += found[i];
            if (strength > 0.01f) ItemSearch.mark(Gfx::fill, sx, sy, size, found[i] > 0, strength);
        }
        Gfx.text("Chest", cx + 8, cy + 5, Gfx.MUTED);
        if (!query.isEmpty()) Gfx.smallRight(sum == 0 ? "Nothing found" : sum + " found", cx + cw - 8, cy + 6, sum == 0 ? Gfx.DIM : Gfx.ACCENT);
        field.draw(fx, cy - 22 + (ch + 26) * below, fw);
    }

    /** Works out what fits, when the words or the settings changed. Without words the old marks stay, because they fade out. */
    private void look(SearchSettings c) {
        int now = (c.details ? 1 : 0) + (c.inside ? 2 : 0);
        if (query == looked && now == lookedWith || query.isEmpty()) return;
        looked = query;
        lookedWith = now;
        for (int i = 0; i < found.length; i++) found[i] = words.get(i) == null ? 0 : query.found(words.get(i));
    }

    private static List<ItemStack> sample() {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < COLS * ROWS; i++) out.add(ItemStack.EMPTY);
        Item[] items = {Items.DIAMOND_SWORD, Items.STONE, Items.COBBLESTONE, Items.STONE_BRICKS, null, Items.OAK_LOG, Items.BIRCH_LOG, Items.OAK_PLANKS, Items.GOLDEN_APPLE,
                Items.DIAMOND, Items.IRON_INGOT, null, Items.IRON_AXE, Items.ENDER_PEARL, Items.DYED_SHULKER_BOX.pick(DyeColor.LIGHT_BLUE), Items.ARROW, null, Items.TORCH,
                Items.NETHERITE_SWORD, null, Items.BLAZE_ROD, Items.WOOL.pick(DyeColor.CYAN), Items.REDSTONE, Items.BREAD, null, Items.STONE_AXE, Items.MOSSY_STONE_BRICKS};
        int[] amounts = {1, 64, 64, 32, 0, 48, 16, 64, 3, 12, 27, 0, 1, 16, 1, 64, 0, 64, 1, 0, 1, 24, 40, 18, 0, 1, 20};
        for (int i = 0; i < items.length; i++) if (items[i] != null) out.set(i, Icons.of(items[i], amounts[i]));
        out.get(14).set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(Icons.of(Items.DIAMOND, 24), Icons.of(Items.OAK_LOG, 64))));
        out.get(20).set(DataComponents.CUSTOM_NAME, Component.literal("Old friend"));
        out.get(20).set(DataComponents.LORE, new ItemLore(List.of(Component.literal("Found in the Nether"))));
        return out;
    }

    private void examples(int x, int y, int w) {
        int at = x;
        String about = "Click an example, or type your own words into the field.";
        for (String[] e : EXAMPLES) {
            if (at > x && at + Gfx.width(e[0]) + 16 > x + w) {
                at = x;
                y += 20;
            }
            boolean on = field.trimmed().equals(e[0]);
            at = Ui.chip(at, y, e[0], on, () -> {
                field.set(on ? "" : e[0]);
                query = new ItemQuery(field.get());
            });
            if (on) about = e[1];
        }
        Gfx.wrapSmall(about, x + 2, y + 21, w - 4, Gfx.MUTED);
    }

    // ---------- the settings ----------

    private int settings(int x, int y, int w) {
        SearchSettings c = FroschConfig.get().search;
        y = Ui.toggle(x, y, w, "Item search", "A search field at chests and your inventory. It only marks items, it never moves them.", c.on, v -> c.on = v) + 4;
        float old = Gfx.fade(Anim.to("searchPageOn", c.on ? 1 : 0.45f, 14));
        y = Ui.section(x, y, w, "Where it is");
        y = Ui.toggle(x, y, w, "At chests and boxes", c.chests, v -> c.chests = v);
        y = Ui.toggle(x, y, w, "At your inventory", c.inventory, v -> c.inventory = v);
        y = Ui.toggle(x, y, w, "Everywhere else", "Furnaces, villagers, hoppers and so on.", c.others, v -> c.others = v);
        y = Ui.choice(x, y, w, "Place", PLACES, c.place, v -> c.place = v);
        y = Ui.choice(x, y, w, "Side", SIDES, c.side, v -> c.side = v);
        y = Ui.toggle(x, y, w, "Ctrl + F opens it", "With the mouse on an item it searches for that item right away.", c.key, v -> c.key = v);
        y = Ui.toggle(x, y, w, "Hide it until then", "The field only appears after Ctrl + F.", c.hidden, v -> c.hidden = v) + 4;
        y = Ui.section(x, y, w, "How it looks");
        y = Ui.choice(x, y, w, "Mark", STYLES, c.style, v -> c.style = v);
        y = Ui.color(x, y, w, "Color", c.color == 0 ? Gfx.ACCENT & 0xFFFFFF : c.color, Gfx.ACCENTS, v -> c.color = v == (Gfx.ACCENT & 0xFFFFFF) ? 0 : v);
        y = Ui.slider(x, y, w, "Darkness", c.dark, 0, 90, 5, " %", v -> c.dark = v) + 4;
        y = Ui.section(x, y, w, "What it finds");
        y = Ui.toggle(x, y, w, "Enchantments and lore", c.details, v -> c.details = v);
        y = Ui.toggle(x, y, w, "Things inside of boxes", "Shulker boxes and bundles light up when something in them fits.", c.inside, v -> c.inside = v);
        y = Ui.toggle(x, y, w, "Keep it for the next chest", "For two minutes after a chest was closed. Good for looking through a whole storage room.", c.keep, v -> c.keep = v);
        y = Ui.choice(x, y, w, "Double click", DOUBLE, c.doubleClick, v -> c.doubleClick = v) + 4;
        y = favorites(x, y, w);
        Gfx.unfade(old);
        return y;
    }

    private int favorites(int x, int y, int w) {
        List<String> all = ItemSearch.favorites();
        String now = field.trimmed();
        boolean can = !now.isEmpty() && !all.contains(now);
        y = can ? Ui.section(x, y, w, "Favorites", "Save this search", () -> ItemSearch.like(now)) : Ui.section(x, y, w, "Favorites");
        if (all.isEmpty()) return Ui.empty(x, y, w, Icon.STAR, "Save a search with the star in the field");
        for (String f : List.copyOf(all)) {
            Ui.surface(Anim.id("searchFavorite" + f), x, y, x + w, y + Ui.ROW, 6, now.equals(f));
            Icon.STAR_ON.draw(x + 12, y + 10, 8, Gfx.GOLD);
            Gfx.text(Gfx.clip(f, w - 50), x + 22, y + 6, Gfx.TEXT);
            Ui.hit(x, y, x + w - 22, y + Ui.ROW, () -> {
                field.set(f);
                query = new ItemQuery(f);
            });
            Ui.remove(x + w - 12, y + 10, () -> ItemSearch.like(f));
            y += Ui.ROW + Ui.GAP;
        }
        Gfx.wrapSmall("In the field they are above it, or on the arrow keys.", x + 2, y + 2, w - 4, Gfx.DIM);
        return y + 14;
    }

    // ---------- the card ----------

    /** The small moving picture on the card of this page. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        Item[] items = {Items.STONE, Items.DIAMOND, Items.BREAD, Items.TORCH, Items.DIAMOND_SWORD, Items.REDSTONE, Items.ENDER_PEARL, Items.DIAMOND, Items.OAK_LOG, Items.GOLDEN_APPLE};
        // every few seconds it looks for something else
        int[][] found = {{1, 4, 7}, {2, 9}, {3, 5}};
        float size = Math.min((x2 - x1 - 12) / 5, (y2 - y1 - 8) / 2), left = (x1 + x2 - size * 5) / 2, top = (y1 + y2 - size * 2) / 2, phase = t / 2.6f;
        int turn = (int) phase % found.length;
        float in = Anim.clamp((phase - (int) phase) * 6), dark = 0.62f * in;
        for (int i = 0; i < items.length; i++) {
            float x = left + i % 5 * size, y = top + i / 5 * size, s = size - 2;
            boolean hit = false;
            for (int f : found[turn]) hit |= f == i;
            Gfx.fill(x, y, x + s, y + s, Gfx.WELL);
            float grow = hit ? s * (0.8f + 0.1f * in + 0.06f * lift) : s * 0.8f;
            Gfx.item(Icons.of(items[i]), x + (s - grow) / 2, y + (s - grow) / 2, grow);
            if (hit) Gfx.outline(x - 0.5f, y - 0.5f, x + s + 0.5f, y + s + 0.5f, 1.5f, 1, Gfx.alpha(Gfx.ACCENT, in));
            else Gfx.fill(x, y, x + s, y + s, Gfx.alpha(0xFF000000, dark));
        }
    }
}
