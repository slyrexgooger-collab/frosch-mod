package de.ringsmp.frosch.ui;

import net.minecraft.world.item.DyeColor;
import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.pages.CalcPage;
import de.ringsmp.frosch.ui.pages.CapePage;
import de.ringsmp.frosch.ui.pages.ItemModelPage;
import de.ringsmp.frosch.ui.pages.ChatPage;
import de.ringsmp.frosch.ui.pages.ColorsPage;
import de.ringsmp.frosch.ui.pages.CrosshairPage;
import de.ringsmp.frosch.ui.pages.EmotesPage;
import de.ringsmp.frosch.ui.pages.GiveawayPage;
import de.ringsmp.frosch.ui.pages.HomePage;
import de.ringsmp.frosch.ui.pages.HudPage;
import de.ringsmp.frosch.ui.pages.KeystrokesPage;
import de.ringsmp.frosch.ui.pages.KitsPage;
import de.ringsmp.frosch.ui.pages.LooksPage;
import de.ringsmp.frosch.ui.pages.MapArtPage;
import de.ringsmp.frosch.ui.pages.MessagesPage;
import de.ringsmp.frosch.ui.pages.MixerPage;
import de.ringsmp.frosch.ui.pages.PacksPage;
import de.ringsmp.frosch.ui.pages.ParticlesPage;
import de.ringsmp.frosch.ui.pages.RulesPage;
import de.ringsmp.frosch.ui.pages.ScamPage;
import de.ringsmp.frosch.ui.pages.SettingsPage;
import de.ringsmp.frosch.ui.pages.SoundsPage;
import de.ringsmp.frosch.ui.pages.TodosPage;
import de.ringsmp.frosch.ui.pages.TpaPage;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

/** Every page of the menu, in sidebar order. */
public enum Module {
    HOME("Home", "Your Frosch dashboard", null, Items.LILY_PAD, HomePage::new, false),

    PACKS("Packs", "Starter packs and more from Modrinth", Cat.LOOKS, Items.PAINTING, PacksPage::new, true),
    MIXER("Texture mixer", "Mix single items from different packs", Cat.LOOKS, Items.END_CRYSTAL, MixerPage::new, false),
    LOOKS("Colors & sky", "Hit color, totem colors and sky", Cat.LOOKS, Items.TOTEM_OF_UNDYING, LooksPage::new, false),
    CROSSHAIR("Crosshair & outline", "Crosshair and block outline", Cat.LOOKS, Items.SPYGLASS, CrosshairPage::new, false),
    CAPE("Frosch cape", "A cape that only you can see", Cat.LOOKS, Items.BANNER.pick(DyeColor.GREEN), CapePage::new, true),
    ITEM_MODEL("Item model", "Item size on the ground and in your hand", Cat.LOOKS, Items.DIAMOND_SWORD, ItemModelPage::new, true),
    PARTICLES("Particles & effects", "Particles, fire and totem animation", Cat.LOOKS, Items.BLAZE_POWDER, ParticlesPage::new, false),

    HUD("HUD & warnings", "Info panel, armor and totem counter", Cat.PVP, Items.CLOCK, HudPage::new, false),
    KEYSTROKES("Keystrokes", "Your keys and clicks per second", Cat.PVP, Items.TARGET, KeystrokesPage::new, true),
    KITS("Fight kits", "See what is missing from your kit", Cat.PVP, Items.CHEST, KitsPage::new, false),
    SOUNDS("Sound muffler", "Make loud sounds quieter", Cat.PVP, Items.NOTE_BLOCK, SoundsPage::new, false),

    CHAT("Chat", "Second window, ad filter and mentions", Cat.CHAT, Items.PAPER, ChatPage::new, false),
    MESSAGES("Messages", "Private messages as their own chat", Cat.CHAT, Items.WRITABLE_BOOK, MessagesPage::new, false),
    COLORS("Color codes", "Gradients for names and chat", Cat.CHAT, Items.NAME_TAG, ColorsPage::new, false),
    EMOTES("Emotes", "Type :heart: and send ❤", Cat.CHAT, Items.POPPY, EmotesPage::new, false),
    TPA("TPA guard", "Warns about requests from strangers", Cat.CHAT, Items.ENDER_PEARL, TpaPage::new, false),
    SCAM("Scammer check", "Look up players, vote fair or scammer", Cat.CHAT, Items.SHIELD, ScamPage::new, true),

    GIVEAWAY("Giveaway", "Daily 10m for Frosch Mod players", Cat.EXTRAS, Items.GOLD_INGOT, GiveawayPage::new, false),
    MAPART("Map art", "Turn an image into a block list", Cat.EXTRAS, Items.FILLED_MAP, MapArtPage::new, false),
    CALC("Calculator", "Calculate with k, m and b", Cat.EXTRAS, Items.GOLD_NUGGET, CalcPage::new, false),
    TODOS("To-dos", "Your tasks with check marks", Cat.EXTRAS, Items.BOOK, TodosPage::new, false),
    RULES("Rules", "The RingSmp server rules", Cat.EXTRAS, Items.OAK_SIGN, RulesPage::new, false),
    SETTINGS("Settings", "Theme, sounds and menu", Cat.EXTRAS, Items.COMPARATOR, SettingsPage::new, false);

    public enum Cat {
        LOOKS("Looks"), PVP("PvP"), CHAT("Chat"), EXTRAS("Extras");

        public final String title;

        Cat(String title) {
            this.title = title;
        }
    }

    public final String title;
    public final String sub;
    public final Cat cat;
    public final Item icon;
    public final boolean isNew;
    private final Supplier<Page> factory;
    private ItemStack stack;

    Module(String title, String sub, Cat cat, Item icon, Supplier<Page> factory, boolean isNew) {
        this.title = title;
        this.sub = sub;
        this.cat = cat;
        this.icon = icon;
        this.factory = factory;
        this.isNew = isNew;
    }

    public Page create() {
        return factory.get();
    }

    public ItemStack stack() {
        if (stack == null) stack = Icons.of(icon);
        return stack;
    }

    /** On/off state for the sidebar dot, or null if the page has no single switch. */
    public Boolean enabled() {
        FroschConfig c = FroschConfig.get();
        return switch (this) {
            case CROSSHAIR -> c.crosshairCustom || c.outlineEnabled;
            case TPA -> c.tpaGuard;
            case HUD -> c.hudEnabled;
            case KEYSTROKES -> c.keystrokes;
            case CAPE -> c.capeEnabled;
            case MIXER -> !c.textureMix.isEmpty();
            case CHAT -> c.secondChat || c.adBlock || c.mentions;
            case LOOKS -> c.hitColorEnabled || c.totemColors > 0 || c.skyEnabled;
            case EMOTES -> c.emotes;
            default -> null;
        };
    }

    public boolean matches(String query) {
        return (title + " " + sub + " " + (cat == null ? "" : cat.title)).toLowerCase(java.util.Locale.ROOT).contains(query);
    }
}
