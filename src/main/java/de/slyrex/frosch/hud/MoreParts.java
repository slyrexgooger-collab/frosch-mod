package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.feature.Shopping;
import de.slyrex.frosch.feature.Warnings;
import de.slyrex.frosch.hud.HudPart.Group;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** All the small parts the player can add to the HUD, one line each. Everything is the player's own or stands in F3. */
final class MoreParts {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm"), DATE = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
    private static final String[] SIDES = {"North", "North-east", "East", "South-east", "South", "South-west", "West", "North-west"};
    private static final String[] MOONS = {"Full moon", "Waning gibbous", "Last quarter", "Waning crescent", "New moon", "Waxing crescent", "First quarter", "Waxing gibbous"};
    /** The parts stand in columns at the left side until the player moves them. */
    private static int places;

    private MoreParts() {
    }

    private static final class Line extends LinePart {
        private final Function<Minecraft, String> value;
        private ToIntFunction<Minecraft> color = mc -> 0;
        private Function<LocalPlayer, ItemStack> picture;

        Line(String id, String title, String about, Group group, Item icon, String label, String example, Function<Minecraft, String> value) {
            super(id, title, about, group, icon, label, example, 0, 0, 5 + places / 12 * 100, 96 + places++ % 12 * 19);
            this.value = value;
        }

        Line color(ToIntFunction<Minecraft> color) {
            this.color = color;
            return this;
        }

        Line picture(Function<LocalPlayer, ItemStack> picture) {
            this.picture = picture;
            return this;
        }

        @Override
        protected String value(Minecraft mc) {
            return value.apply(mc);
        }

        @Override
        protected int color(Minecraft mc) {
            return color.applyAsInt(mc);
        }

        @Override
        protected ItemStack picture() {
            LocalPlayer me = Minecraft.getInstance().player;
            ItemStack s = picture == null || me == null ? ItemStack.EMPTY : picture.apply(me);
            return s.isEmpty() ? icon() : s;
        }
    }

    static List<HudPart> all() {
        List<HudPart> all = new ArrayList<>();
        // new parts
        all.add(new Line("fps", "FPS", "Pictures per second", Group.BASICS, Items.REDSTONE, "FPS", "144", mc -> "" + mc.getFps()).color(mc -> rate(mc.getFps(), 60, 30)));
        all.add(new Line("ping", "Ping", "How long the server needs to answer", Group.BASICS, Items.ENDER_PEARL, "Ping", "24 ms", mc -> Session.ping() <= 0 ? "" : Session.ping() + " ms").color(mc -> rate(-Session.ping(), -80, -180)));
        all.add(new Line("clock", "Clock", "The real time", Group.BASICS, Items.CLOCK, "", "20:15", mc -> LocalTime.now().format(CLOCK)));
        all.add(new Line("date", "Date", "The real day", Group.BASICS, Items.WRITABLE_BOOK, "", "24 Dec", mc -> LocalDate.now().format(DATE)));
        all.add(new Line("session", "Session", "How long you are playing here", Group.BASICS, Items.CAKE, "Playing", "42 min", mc -> Session.time()));
        all.add(new Line("shopping", "Shopping list", "What is missing next on the list of the builder page", Group.TOOLS, Items.WRITABLE_BOOK, "", "Bricks 64 / 320", mc -> Shopping.next()));
        all.add(new Line("server", "Server", "Server or world, hidden in streamer mode", Group.BASICS, Items.BEACON, "", "My world", mc -> secret() ? "" : Gfx.clip(Session.world(), 140)));
        all.add(new Line("online", "Players online", "Players in the tab list", Group.BASICS, Items.PLAYER_HEAD, "Online", "18", mc -> mc.getConnection() == null ? "" : "" + mc.getConnection().getOnlinePlayers().size()));
        all.add(new Line("memory", "Memory", "How full the memory of the game is", Group.BASICS, Items.CHEST, "Memory", "48 %", mc -> memory() + " %").color(mc -> rate(-memory(), -80, -92)));

        all.add(new Line("coords", "Coordinates", "Hidden in streamer mode", Group.WORLD, Items.FILLED_MAP, "", "120  64  -35", mc -> secret() ? "" : place(mc.player.blockPosition(), 1, 1)));
        all.add(new Line("othercoords", "Nether coordinates", "The same place in the Nether, or from there in the Overworld", Group.WORLD, Items.OBSIDIAN, "", "15  -4", mc -> secret() ? "" : other(mc.player.blockPosition())));
        all.add(new Line("facing", "Direction", "Where you look", Group.WORLD, Items.COMPASS, "", "South 184°", mc -> facing(mc.player)));
        all.add(new Line("speed", "Speed", "Blocks per second", Group.WORLD, Items.SUGAR, "Speed", "5.6", mc -> String.format(Locale.ROOT, "%.1f", speed(mc.player))));
        all.add(new Line("biome", "Biome", "Where you are", Group.WORLD, Items.OAK_SAPLING, "", "Cherry grove", mc -> mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(k -> nice(k.identifier().getPath())).orElse("")));
        all.add(new Line("light", "Block light", "Light of torches at your feet, red where monsters appear", Group.WORLD, Items.TORCH, "Light", "12", mc -> "" + light(mc)).color(mc -> light(mc) == 0 ? Gfx.RED : 0));
        all.add(new Line("day", "Day", "How many days old the world is", Group.WORLD, Items.SUNFLOWER, "Day", "128", mc -> "" + mc.level.getOverworldClockTime() / 24000));
        all.add(new Line("worldtime", "World time", "The clock of the world", Group.WORLD, Items.DAYLIGHT_DETECTOR, "World", "18:30", mc -> worldTime(mc.level.getOverworldClockTime())));
        all.add(new Line("weather", "Weather", "Rain and thunder", Group.WORLD, Items.WATER_BUCKET, "", "Clear", mc -> mc.level.isThundering() ? "Thunder" : mc.level.isRaining() ? "Rain" : "Clear"));
        all.add(new Line("moon", "Moon", "The moon of this night", Group.WORLD, Items.END_STONE, "", "Full moon", mc -> MOONS[(int) Math.floorMod(mc.level.getOverworldClockTime() / 24000, 8L)]));
        all.add(new Line("target", "Block you look at", "Name of the block", Group.WORLD, Items.SPYGLASS, "", "Grass block", mc -> target(mc) == null ? "" : target(mc).getName().getString())
                .picture(me -> target(Minecraft.getInstance()) == null ? ItemStack.EMPTY : Icons.of(target(Minecraft.getInstance()))));
        all.add(new Line("nearplace", "Nearest place", "The nearest of your saved places", Group.WORLD, Items.RECOVERY_COMPASS, "", "Base 120 m", mc -> nearest(false)));
        all.add(new Line("lastdeath", "Last death", "How far it is to your things", Group.WORLD, Items.SKELETON_SKULL, "Death", "64 m", mc -> nearest(true)));

        all.add(new Line("held", "Item in hand", "What is left of it", Group.GEAR, Items.DIAMOND_PICKAXE, "", "1240 left", mc -> held(mc.player)).color(mc -> worn(mc.player.getMainHandItem())).picture(LocalPlayer::getMainHandItem));
        all.add(new Line("offhand", "Off hand", "What is left of it", Group.GEAR, Items.SHIELD, "", "336 left", mc -> left(mc.player, mc.player.getOffhandItem())).color(mc -> worn(mc.player.getOffhandItem())).picture(LocalPlayer::getOffhandItem));
        count(all, "totems", "Totems", Items.TOTEM_OF_UNDYING);
        count(all, "arrows", "Arrows", Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW);
        count(all, "pearls", "Ender pearls", Items.ENDER_PEARL);
        count(all, "gapples", "Golden apples", Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE);
        count(all, "crystals", "End crystals", Items.END_CRYSTAL);
        count(all, "obsidian", "Obsidian", Items.OBSIDIAN);
        count(all, "xpbottles", "Experience bottles", Items.EXPERIENCE_BOTTLE);
        count(all, "rockets", "Rockets", Items.FIREWORK_ROCKET);
        all.add(new Line("food", "Food", "Food and saturation", Group.GEAR, Items.COOKED_BEEF, "Food", "20 + 12", mc -> mc.player.getFoodData().getFoodLevel() + " + " + Math.round(mc.player.getFoodData().getSaturationLevel())).color(mc -> rate(mc.player.getFoodData().getFoodLevel(), 13, 7)));
        all.add(new Line("level", "Level", "Your level and the way to the next one", Group.GEAR, Items.EXPERIENCE_BOTTLE, "Level", "30 (45 %)", mc -> mc.player.experienceLevel + " (" + (int) (mc.player.experienceProgress * 100) + " %)"));

        all.add(new Line("health", "Own health", "Your hearts as a number, with absorption", Group.FIGHT, Items.GLISTERING_MELON_SLICE, "Health", "20", mc -> health(mc.player)).color(mc -> rate((int) mc.player.getHealth(), 11, 6)));
        all.add(new Line("killrow", "Kills in a row", "Since your last death", Group.FIGHT, Items.NETHERITE_SWORD, "In a row", "3", mc -> Hits.row() == 0 ? "" : "" + Hits.row()));
        all.add(new Line("popped", "Totems used", "Your own ones since your last death", Group.FIGHT, Items.TOTEM_OF_UNDYING, "Used", "2", mc -> Warnings.ownTotemPops == 0 ? "" : "" + Warnings.ownTotemPops));
        all.add(new Line("elytra", "Elytra", "Speed and what is left of it, while you fly", Group.GEAR, Items.ELYTRA, "", "32 b/s, 87 %", mc -> !mc.player.isFallFlying() ? "" : Math.round(mc.player.getDeltaMovement().length() * 20) + " b/s, " + Warnings.percent(mc.player.getItemBySlot(EquipmentSlot.CHEST)) + " %"));
        all.add(new GearParts.Clicks());
        all.add(new GearParts.Armor());
        all.add(new GearParts.Backpack());
        all.add(new GearParts.Cooldowns());
        all.add(new GearParts.Swing());
        all.add(new GearParts.SmallBuddy());
        all.add(new BuddyPart());
        all.add(new CallPart());
        return all;
    }

    private static void count(List<HudPart> all, String id, String title, Item... items) {
        all.add(new Line(id, title, "How many you have with you", Group.GEAR, items[0], "", "12", mc -> "" + GearParts.count(mc.player, items)).color(mc -> GearParts.count(mc.player, items) == 0 ? Gfx.RED : 0));
    }

    /** Green is not needed: normal when it is good, gold and red when it gets bad. */
    private static int rate(int value, int good, int bad) {
        return value >= good ? 0 : value >= bad ? Gfx.GOLD : Gfx.RED;
    }

    private static boolean secret() {
        return FroschConfig.get().streamerMode;
    }

    private static int memory() {
        Runtime r = Runtime.getRuntime();
        return (int) ((r.totalMemory() - r.freeMemory()) * 100 / r.maxMemory());
    }

    private static String place(BlockPos p, int times, int parts) {
        return p.getX() * times / parts + "  " + (times == parts ? p.getY() + "  " : "") + p.getZ() * times / parts;
    }

    private static String other(BlockPos p) {
        return switch (Session.dimension()) {
            case "overworld" -> Math.floorDiv(p.getX(), 8) + "  " + Math.floorDiv(p.getZ(), 8);
            case "the_nether" -> place(p, 8, 1);
            default -> "";
        };
    }

    private static String facing(LocalPlayer me) {
        int d = Math.floorMod(Math.round(me.getYRot()) + 180, 360);
        return SIDES[Math.round(d / 45f) % 8] + " " + d + "°";
    }

    private static double speed(LocalPlayer me) {
        Entity e = me.getRootVehicle();
        return Math.hypot(e.getX() - e.xo, e.getZ() - e.zo) * 20;
    }

    private static int light(Minecraft mc) {
        return mc.level.getBrightness(LightLayer.BLOCK, mc.player.blockPosition());
    }

    private static String worldTime(long time) {
        long t = Math.floorMod(time + 6000, 24000L);
        return String.format("%02d:%02d", t / 1000, t % 1000 * 60 / 1000);
    }

    private static Block target(Minecraft mc) {
        return mc.level != null && mc.hitResult instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK ? mc.level.getBlockState(b.getBlockPos()).getBlock() : null;
    }

    private static String nearest(boolean death) {
        FroschConfig.Place best = null;
        if (!secret()) for (FroschConfig.Place p : Places.here()) if (p.death == death && (best == null || Places.distance(p) < Places.distance(best))) best = p;
        return best == null ? "" : (death ? "" : Gfx.clip(best.name, 80) + " ") + Places.meters(Places.distance(best));
    }

    private static String held(LocalPlayer me) {
        return left(me, me.getMainHandItem());
    }

    /** Uses that are left, or how many of it are in the inventory. */
    private static String left(LocalPlayer me, ItemStack s) {
        return s.isEmpty() ? "" : s.isDamageableItem() ? s.getMaxDamage() - s.getDamageValue() + " left" : "" + GearParts.count(me, s.getItem());
    }

    private static int worn(ItemStack s) {
        return s.isDamageableItem() ? rate(Warnings.percent(s), 30, 12) : 0;
    }

    private static String health(LocalPlayer me) {
        String more = me.getAbsorptionAmount() > 0 ? " + " + (int) Math.ceil(me.getAbsorptionAmount()) : "";
        return (int) Math.ceil(me.getHealth()) + more;
    }

    /** cherry_grove -> Cherry grove */
    private static String nice(String id) {
        String s = id.substring(id.lastIndexOf('/') + 1).replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
