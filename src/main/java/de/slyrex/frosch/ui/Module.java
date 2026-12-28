package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.pages.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Every page of the menu. The last text holds more words for the search, also German ones. */
public enum Module {
    PACKS(Tab.LOOKS, "Texture packs", "Ready-made looks and packs from Modrinth", Items.PAINTING, PacksPage::new, null, false,
            "texturen pakete modrinth look preset design aussehen"),
    MIXER(Tab.LOOKS, "Texture mixer", "Mix single items from different packs", Items.END_CRYSTAL, MixerPage::new, null, false,
            "texturen mischen schwert crystal totem erze"),
    COSMETICS(Tab.LOOKS, "Cosmetics", "Hats, faces, wings, buddies, auras, trails and finishers", Items.GOLDEN_HELMET, CosmeticsPage::new, null, true,
            "krone hut huete hüte maske brille gesicht fluegel flügel begleiter haustier pet aura spur fussspuren fußspuren kill effekt animation kosmetik verkleiden"),
    CAPE(Tab.LOOKS, "Capes", "Animated capes, others with the mod see them too", Items.ELYTRA, CapePage::new,
            new Main(c -> c.capeEnabled, (c, on) -> c.capeEnabled = on), false, "umhang cape elytra eigenes bild"),
    NAMETAGS(Tab.LOOKS, "Nametags", "Signs, colors, pictures and titles for your name", Items.NAME_TAG, NametagPage::new,
            new Main(c -> c.tag.on, (c, on) -> c.tag.on = on), true, "name namensschild schild titel rang farbe eigener name sehen f5"),
    MOVES(Tab.LOOKS, "Emotes", "Wave, dance, hop like a frog, or high five a friend", Items.ARMOR_STAND, MovesPage::new, null, true,
            "emote tanzen tanz dance winken wave bewegung animation abklatschen umarmen hug zu zweit zusammen rad wheel taste b schere stein papier"),
    LOOKS(Tab.LOOKS, "Colors and sky", "Hit color, totem colors and your own sky", Items.TOTEM_OF_UNDYING, LooksPage::new, null, false,
            "farben himmel treffer rot hit totem"),
    ITEM_MODEL(Tab.LOOKS, "Item model", "Item size on the ground and in your hand, or lying flat", Items.DIAMOND_SWORD, ItemModelPage::new, null, false,
            "gegenstand groesse größe hand boden klein"),
    PARTICLES(Tab.LOOKS, "Effects", "Particles, fire and totem animation", Items.BLAZE_POWDER, ParticlesPage::new, null, false,
            "partikel feuer explosion effekte"),
    SCREEN(Tab.LOOKS, "Screen effects", "Color looks, film bars, frames and falling petals", Items.SPYGLASS, ScreenPage::new, null, false,
            "filter farbfilter kino film unschaerfe unschärfe bewegungsunschaerfe schwarz weiss bild"),

    CROSSHAIR(Tab.PVP, "Crosshair", "Many shapes, or paint your own", Items.TARGET, CrosshairPage::new,
            new Main(c -> c.crosshairCustom, (c, on) -> c.crosshairCustom = on), false, "fadenkreuz visier kreuz punkt malen"),
    HITS(Tab.PVP, "Hits and kills", "Hit marker, sounds, combo and kill banner", Items.IRON_SWORD, HitsPage::new, null, false,
            "treffer hitmarker kombo combo kill banner ton sound schlag serie"),
    COMPASS(Tab.PVP, "Compass", "Directions and places at the top", Items.COMPASS, CompassPage::new,
            new Main(c -> c.compass, (c, on) -> c.compass = on), false, "kompass richtung norden himmelsrichtung"),
    HUD(Tab.PVP, "HUD", "Place, size and color every part as you like", Items.CLOCK, HudPage::new,
            new Main(c -> c.hudEnabled, (c, on) -> c.hudEnabled = on), false, "anzeige fps koordinaten uhr totem warnung ping effekte"),
    KEYSTROKES(Tab.PVP, "Keystrokes", "Your keys and clicks per second", Items.TRIAL_KEY, KeystrokesPage::new,
            new Main(c -> c.keystrokes, (c, on) -> c.keystrokes = on), false, "tasten cps klicks wasd"),
    KITS(Tab.PVP, "Fight kits", "See what is missing from your kit", Items.NETHERITE_CHESTPLATE, KitsPage::new, null, false,
            "ausruestung ausrüstung kit kampf fehlt"),
    OUTLINE(Tab.PVP, "Block outline", "Color and width of the frame around blocks", Items.GRASS_BLOCK, OutlinePage::new,
            new Main(c -> c.outlineEnabled, (c, on) -> c.outlineEnabled = on), false, "block rahmen umrandung linie"),
    ZOOM(Tab.PVP, "Zoom", "Hold a key to look closer", Items.SPYGLASS, ZoomPage::new,
            new Main(c -> c.zoom, (c, on) -> c.zoom = on), false, "zoom lupe fernglas ranzoomen"),
    SOUNDS(Tab.PVP, "Sounds", "Make loud sounds quieter", Items.NOTE_BLOCK, SoundsPage::new, null, false,
            "ton geraeusche geräusche leise laut"),

    /** No page of the menu: it opens in front of the game. */
    PHONE(Tab.CHAT, "Frog-Phone", "Calls, messages, friends and games", Items.BELL, null, null, true,
            "handy telefon anrufen anruf videoanruf freunde nachricht gruppe schach apps taste h"),
    MESSAGES(Tab.CHAT, "Messages", "Private messages as their own chat", Items.WRITABLE_BOOK, MessagesPage::new, null, false,
            "nachrichten pn msg privat schreiben"),
    EMOTES(Tab.CHAT, "Emojis", "Click to copy, or pick them in the chat", Items.SUNFLOWER, EmotesPage::new,
            new Main(c -> c.emotes, (c, on) -> c.emotes = on), false, "emojis smiley herz zeichen kopieren symbole"),
    SCAM(Tab.CHAT, "Player check", "Vote on players and get warned about scammers", Items.SHIELD, ScamPage::new, null, false,
            "scammer betrueger betrüger vote bewerten tpa spieler warnung"),
    COLORS(Tab.CHAT, "Color text", "Gradients for names and chat", Items.NAME_TAG, ColorsPage::new, null, false,
            "farben verlauf farbcode text bunt"),
    CHAT(Tab.CHAT, "Chat", "Second window, ad filter and mentions", Items.PAPER, ChatPage::new, null, false,
            "werbung filter zweites fenster erwaehnung erwähnung uhrzeit"),

    CALC(Tab.TOOLS, "Calculator", "With k, m and b, also in your inventory", Items.EMERALD, CalcPage::new,
            new Main(c -> c.calcInventory, (c, on) -> c.calcInventory = on), false, "taschenrechner rechnen plus mal preis inventar"),
    PLACES(Tab.TOOLS, "Places", "Save coordinates and find your way back", Items.RECOVERY_COMPASS, PlacesPage::new, null, false,
            "orte koordinaten wegpunkt strahl beacon base tod gestorben"),
    TODOS(Tab.TOOLS, "To-dos and timers", "Your tasks, and timers that ring", Items.BOOK, TodosPage::new, null, false,
            "aufgaben liste timer wecker erinnerung uhr"),
    TOOLTIPS(Tab.TOOLS, "Item info", "Prices, durability and a look into shulker boxes", Items.SHULKER_BOX, TooltipsPage::new, null, false,
            "shulker inhalt preis ah order haltbarkeit tooltip"),
    MAPART(Tab.TOOLS, "Map art", "Turn a picture into a building plan, flat or with several levels", Items.FILLED_MAP, MapArtPage::new, null, false,
            "karte bild bloecke blöcke stufen mehrstoeckig mehrstöckig treppe staircase"),
    SEARCH(Tab.TOOLS, "Item search", "Find items in chests and shulker boxes", Items.HOPPER, SearchPage::new, null, false,
            "suche suchen kiste truhe finden inventar gegenstand"),
    GALLERY(Tab.TOOLS, "Gallery", "Your screenshots as a wall of pictures", Items.ITEM_FRAME, GalleryPage::new, null, false,
            "bilder fotos screenshots kamera aufnahme foto"),
    BUILDER(Tab.TOOLS, "Builder", "Circles, block colors, portals and amounts", Items.BRICKS, BuilderPage::new, null, false,
            "bauen kreis kugel farben verlauf nether portal koordinaten stacks menge"),

    BUDDY(Tab.PLAY, "Your buddy", "Name, level, mood and tricks", Items.FROGSPAWN, BuddyPage::new, null, false,
            "begleiter haustier freund fuettern füttern streicheln level name"),
    TASKS(Tab.PLAY, "Tasks", "Daily tasks and long goals", Items.WRITTEN_BOOK, TasksPage::new, null, false,
            "aufgaben erfolge ziele belohnung quests taeglich täglich"),
    STATS(Tab.PLAY, "Statistics", "What you did today and over time", Items.KNOWLEDGE_BOOK, StatsPage::new, null, false,
            "statistik zahlen spielzeit kills bloecke blöcke verlauf"),
    GAMES(Tab.PLAY, "Games", "Small games for waiting times", Items.SLIME_BALL, GamesPage::new, null, true,
            "spiele minispiel snake schlange 2048 huepfen hüpfen warten"),

    DESIGN(Tab.SETTINGS, "Design", "Colors, shapes, fonts and motion of the menu", Items.PAINTING, DesignPage::new, null, false,
            "farbe theme aussehen schrift rund eckig hell dunkel menue menü oberflaeche oberfläche"),
    PROFILES(Tab.SETTINGS, "Profiles", "Save everything, share it, switch by server", Items.ENDER_CHEST, ProfilesPage::new, null, false,
            "profil speichern teilen code server wechseln sichern"),
    HOTKEYS(Tab.SETTINGS, "Hotkeys", "Own keys for switches, looks and pages", Items.TRIAL_KEY, HotkeysPage::new, null, false,
            "tasten kuerzel kürzel belegung taste"),
    PERFORMANCE(Tab.SETTINGS, "Performance", "How much the mod may cost", Items.RABBIT_FOOT, PerformancePage::new, null, false,
            "leistung fps schnell lag ruckeln"),
    GENERAL(Tab.SETTINGS, "General", "Sounds, privacy and downloads", Items.COMPARATOR, SettingsPage::new, null, true,
            "einstellungen allgemein ton streamer update menuetaste menütaste"),
    NEWS(Tab.SETTINGS, "What is new", "Everything that came with this version", Items.FIREWORK_ROCKET, NewsPage::new, null, true,
            "neu neuigkeiten version aenderungen änderungen");

    /** The one switch that turns the whole page on or off. */
    public record Main(Predicate<FroschConfig> is, BiConsumer<FroschConfig, Boolean> change) {
        public boolean get(FroschConfig c) {
            return is.test(c);
        }

        public void set(FroschConfig c, boolean on) {
            change.accept(c, on);
            FroschConfig.save();
        }
    }

    public final Tab tab;
    public final String title, sub;
    final Main main;
    private final Item icon;
    private final Supplier<Page> factory;
    private final boolean isNew;
    private final String words;
    private ItemStack stack;

    Module(Tab tab, String title, String sub, Item icon, Supplier<Page> factory, Main main, boolean isNew, String words) {
        this.tab = tab;
        this.title = title;
        this.sub = sub;
        this.icon = icon;
        this.factory = factory;
        this.main = main;
        this.isNew = isNew;
        this.words = words;
    }

    /** The main switch, or null when the page has none. */
    public Main main() {
        return main;
    }

    Page create() {
        return factory.get();
    }

    public ItemStack stack() {
        if (stack == null) stack = new ItemStack(icon);
        return stack;
    }

    /** New in this version and not opened yet. */
    boolean fresh() {
        return isNew && !FroschConfig.get().seenPages.contains(name() + "5.0");
    }

    void seen() {
        if (!fresh()) return;
        FroschConfig.get().seenPages.add(name() + "5.0");
        FroschConfig.save();
    }

    private static final Map<Tab, List<Module>> BY_TAB = new EnumMap<>(Tab.class);

    static List<Module> of(Tab tab) {
        return BY_TAB.computeIfAbsent(tab, t -> {
            List<Module> out = new ArrayList<>();
            for (Module m : values()) if (m.tab == t) out.add(m);
            return out;
        });
    }

    /** Best matches for what was typed: title first, then description and keywords. */
    static List<Module> search(String query, int max) {
        String q = query.toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : values()) if (m.rank(q) < 9) out.add(m);
        out.sort(Comparator.comparingInt(m -> m.rank(q)));
        return out.size() > max ? out.subList(0, max) : out;
    }

    private int rank(String q) {
        String t = title.toLowerCase(Locale.ROOT);
        if (t.startsWith(q)) return 0;
        if (t.contains(q)) return 1;
        if ((" " + words).contains(" " + q)) return 2;
        if ((sub + " " + tab.title).toLowerCase(Locale.ROOT).contains(q)) return 3;
        return words.contains(q) ? 4 : 9;
    }
}
