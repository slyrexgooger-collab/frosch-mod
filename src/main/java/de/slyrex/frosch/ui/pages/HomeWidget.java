package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Everything that can be on the start page. */
enum HomeWidget {
    ME("Me", "Your figure with everything it wears", Items.ARMOR_STAND, 3, 2, 2, 4, null),
    SWITCHES("Quick switches", "Turn things on and off with one click", Items.LEVER, 4, 1, 0, 0, null),
    LOOKS("Looks", "One click changes packs, cape, cosmetics and colors", Items.PAINTING, 4, 1, 0, 0, null),
    CLOCK("Clock", "The time, and how long you have been in this world", Items.CLOCK, 1, 1, 1, 2, HomeWidgets::clock),
    WORLD("Time and weather", "Day, time and weather of the world", Items.SUNFLOWER, 1, 1, 1, 2, HomeWidgets::world),
    BUDDY("Buddy", "Your buddy and how it feels", Items.FROGSPAWN, 1, 1, 1, 2, HomeWidgets::buddy),
    TODAY("Today", "Your day in numbers", Items.WRITTEN_BOOK, 1, 1, 1, 2, HomeWidgets::today),
    TIMERS("To-dos and timers", "Tick off tasks and see what is running", Items.BOOK, 1, 2, 1, 3, HomeWidgets::timers),
    PLACES("Places near you", "How far it is, and which way", Items.RECOVERY_COMPASS, 1, 2, 1, 3, HomeWidgets::places),
    MESSAGES("Last messages", "Who wrote to you", Items.WRITABLE_BOOK, 2, 2, 1, 3, HomeWidgets::messages),
    OUTFIT("Outfit", "What you wear, and something new with one click", Items.GOLDEN_HELMET, 2, 1, 1, 1, HomeWidgets::outfit),
    GAMES("Games", "Small games for waiting times", Items.SLIME_BALL, 1, 1, 1, 2, HomeWidgets::games),
    TIP("Tip of the day", "Things you may not know yet", Items.LANTERN, 2, 1, 1, 2, HomeWidgets::tip),
    NEWS("What is new", "What came with this version", Items.FIREWORK_ROCKET, 2, 1, 1, 2, HomeWidgets::news);

    /** Draws a part into its box. */
    interface Painter {
        void draw(FroschScreen s, int x1, int y1, int x2, int y2);
    }

    private static final Map<String, HomeWidget> BY_ID = new HashMap<>();

    static {
        for (HomeWidget w : values()) BY_ID.put(w.id, w);
    }

    /** Saved in the settings, so it never changes. */
    final String id = name().toLowerCase(Locale.ROOT);
    final String title, about;
    /** The size it has when it is added, and the fewest and most rows. */
    final int cols, rows, low, high;
    /** Null for the parts the page draws itself. */
    final Painter painter;
    private final Item icon;
    private ItemStack stack;

    HomeWidget(String title, String about, Item icon, int cols, int rows, int low, int high, Painter painter) {
        this.title = title;
        this.about = about;
        this.icon = icon;
        this.cols = cols;
        this.rows = rows;
        this.low = low;
        this.high = high;
        this.painter = painter;
    }

    /** True when it is as high as what is in it, so that only its width can be changed. */
    boolean grows() {
        return high == 0;
    }

    ItemStack stack() {
        if (stack == null) stack = Icons.of(icon);
        return stack;
    }

    static HomeWidget of(String id) {
        return BY_ID.get(id);
    }
}
