package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Looks;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Module;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** Everything that can be turned on and off from the start page. The player picks which of them are there. */
final class QuickSwitches {
    record Quick(String id, String title, String about, ItemStack icon, Module page, Predicate<FroschConfig> is, BiConsumer<FroschConfig, Boolean> change) {
        boolean on() {
            return is.test(FroschConfig.get());
        }

        void set(boolean on) {
            change.accept(FroschConfig.get(), on);
            FroschConfig.save();
        }
    }

    static final Map<String, Quick> ALL = new LinkedHashMap<>();

    static {
        page("hud", Module.HUD);
        page("crosshair", Module.CROSSHAIR);
        page("compass", Module.COMPASS);
        page("keystrokes", Module.KEYSTROKES);
        page("zoom", Module.ZOOM);
        page("outline", Module.OUTLINE);
        add("hitmarker", "Hit marker", "A mark at the crosshair when a hit counts", Items.IRON_SWORD, Module.HITS, c -> c.hitMarker, (c, on) -> c.hitMarker = on);
        add("combo", "Combo counter", "Your hits in a row", Items.BLAZE_ROD, Module.HITS, c -> c.comboCounter, (c, on) -> c.comboCounter = on);
        add("killbanner", "Kill banner", "Shows who you have beaten", Items.SKELETON_SKULL, Module.HITS, c -> c.killBanner, (c, on) -> c.killBanner = on);
        add("hitcolor", "Hit color", "Who you hit lights up in your color", Items.DYE.pick(DyeColor.RED), Module.LOOKS, c -> c.hitColorEnabled, (c, on) -> {
            c.hitColorEnabled = on;
            Looks.applyHitColor();
        });
        add("sky", "Own sky", "The sky in your colors", Items.DYE.pick(DyeColor.LIGHT_BLUE), Module.LOOKS, c -> c.skyEnabled, (c, on) -> c.skyEnabled = on);
        page("cape", Module.CAPE);
        add("effects", "Effects of others", "Auras, trails and finishers of other players", Items.FIREWORK_STAR, Module.COSMETICS, c -> c.seeEffects, (c, on) -> c.seeEffects = on);
        add("cosmetics", "Cosmetics of others", "Capes, hats and wings of other players", Items.LEATHER_HELMET, Module.COSMETICS, c -> c.seeLooks, (c, on) -> c.seeLooks = on);
        add("secondchat", "Second chat", "Private messages in their own window", Items.PAPER, Module.CHAT, c -> c.secondChat, (c, on) -> c.secondChat = on);
        add("adfilter", "Ad filter", "Hides advertising in the chat", Items.BARRIER, Module.CHAT, c -> c.adBlock, (c, on) -> c.adBlock = on);
        add("mentions", "Mentions", "Marks your name in the chat", Items.BELL, Module.CHAT, c -> c.mentions, (c, on) -> c.mentions = on);
        page("emojis", Module.EMOTES);
        add("scam", "Scammer warning", "Tells you when a stranger wants to teleport", Items.SHIELD, Module.SCAM, c -> c.tpaGuard, (c, on) -> c.tpaGuard = on);
        page("calculator", Module.CALC);
        add("search", "Item search", "A search field at chests and your inventory", Items.HOPPER, Module.SEARCH, c -> c.search.on, (c, on) -> c.search.on = on);
        add("places", "Places", "Marks and beams at the places you saved", Items.RECOVERY_COMPASS, Module.PLACES, c -> c.placesShow, (c, on) -> c.placesShow = on);
        add("flatitems", "Flat items", "Dropped items lie on the ground", Items.DIAMOND, Module.ITEM_MODEL, c -> c.flatItems, (c, on) -> c.flatItems = on);
        add("shulker", "Shulker preview", "Shows what is inside of a shulker box", Items.SHULKER_BOX, Module.TOOLTIPS, c -> c.shulkerPreview, (c, on) -> c.shulkerPreview = on);
        add("armor", "Armor warning", "Tells you when your armor breaks soon", Items.NETHERITE_CHESTPLATE, Module.HUD, c -> c.armorWarn, (c, on) -> c.armorWarn = on);
        add("streamer", "Streamer mode", "Hides coordinates and private messages", Items.ENDER_EYE, null, c -> c.streamerMode, (c, on) -> c.streamerMode = on);
        add("popups", "Notifications", "The messages at the top right", Items.JUKEBOX, null, c -> c.toasts, (c, on) -> c.toasts = on);
    }

    private QuickSwitches() {
    }

    private static void page(String id, Module m) {
        ALL.put(id, new Quick(id, m.title, m.sub, m.stack(), m, m.main()::get, m.main()::set));
    }

    private static void add(String id, String title, String about, Item icon, Module page, Predicate<FroschConfig> is, BiConsumer<FroschConfig, Boolean> change) {
        ALL.put(id, new Quick(id, title, about, Icons.of(icon), page, is, change));
    }

    /** The switches on the start page in the order of the player. */
    static List<Quick> mine() {
        List<Quick> out = new ArrayList<>();
        for (String id : FroschConfig.get().quickSwitches) if (ALL.containsKey(id)) out.add(ALL.get(id));
        return out;
    }

    static void save(List<Quick> list) {
        List<String> ids = new ArrayList<>();
        for (Quick q : list) ids.add(q.id);
        FroschConfig.get().quickSwitches = ids;
        FroschConfig.save();
    }
}
