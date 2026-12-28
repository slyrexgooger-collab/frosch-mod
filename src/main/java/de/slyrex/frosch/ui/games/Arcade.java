package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Supplier;

/** Every small game. The last texts are the keys and what they do. Exercises for a training page fit in here too (game = false): the window then shows their last rounds as a chart. */
public enum Arcade {
    HOP("hop", "Frog Hop", "Jump from pad to pad, as high as you can. Mushrooms throw you up, old leaves break.", Items.LILY_PAD, true, Unit.POINTS, Hop::new, Hop::card,
            "Mouse", "the frog follows it", "A D", "steer, also through the walls"),
    CATCHER("catcher", "Fly Catcher", "Catch flies before the frog gets too hungry. Several with one shot count more.", Items.FROGSPAWN, true, Unit.POINTS, Catcher::new, Catcher::card,
            "Click", "shoot the tongue", "Wasps", "sting, stay away"),
    TADPOLE("tadpole", "Tadpole", "Eat flies and grow, until the tadpole is a frog. Do not swim into stones or yourself.", Items.TADPOLE_BUCKET, true, Unit.POINTS, Tadpole::new, Tadpole::card,
            "W A S D", "swim there", "Click", "turn to that side"),
    ORES("ores", "Ore Merge", "Two equal blocks become the next better one. Can you make netherite?", Items.DIAMOND_BLOCK, true, Unit.POINTS, Ores::new, Ores::card,
            "W A S D", "push all blocks", "Mouse", "pull to a side"),
    CREEPERS("creepers", "Creeper Field", "The numbers say how many creepers hide around a spot. A cat saves you once.", Items.CREEPER_HEAD, true, Unit.POINTS, Creepers::new, Creepers::card,
            "Click", "dig, or open around a number", "Right click", "put a flag");

    /** How a result is written, and whether less is better. */
    enum Unit {
        POINTS("points", false), PERCENT("percent", false), MILLIS("milliseconds", true), SPEED("clicks a second", false);

        final String title;
        final boolean lowWins;

        Unit(String title, boolean lowWins) {
            this.title = title;
            this.lowWins = lowWins;
        }

        String show(int value) {
            return this == PERCENT ? value + " %" : this == MILLIS ? value + " ms" : this == SPEED ? value / 10 + "." + value % 10 : Game.number(value);
        }
    }

    /** The small moving picture on a card. t are seconds, lift goes to 1 while the mouse is on the card. */
    interface Card {
        void draw(float x1, float y1, float x2, float y2, float t, float lift);
    }

    public static final List<Arcade> GAMES = List.of(values());

    public final String id, title;
    final String about;
    final boolean game;
    final Unit unit;
    final Supplier<Game> maker;
    final Card card;
    final String[] keys;
    private final Item item;
    private ItemStack stack;

    Arcade(String id, String title, String about, Item item, boolean game, Unit unit, Supplier<Game> maker, Card card, String... keys) {
        this.id = id;
        this.title = title;
        this.about = about;
        this.item = item;
        this.game = game;
        this.unit = unit;
        this.maker = maker;
        this.card = card;
        this.keys = keys;
    }

    public ItemStack icon() {
        if (stack == null) stack = Icons.of(item);
        return stack;
    }

    /** Under which name the results are saved. */
    String saved() {
        return id;
    }

    /** Draws the picture of a game or exercise into a box, for example for the overview of the menu. */
    public void picture(float x1, float y1, float x2, float y2, float t, float lift) {
        Game.pixel = Gfx.pixel();
        card.draw(x1, y1, x2, y2, t, lift);
    }
}
