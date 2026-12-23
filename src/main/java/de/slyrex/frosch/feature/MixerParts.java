package de.slyrex.frosch.feature;

import de.slyrex.frosch.feature.TextureMixer.Category;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Everything the texture mixer can change: which files belong to it and what its picture is. */
final class MixerParts {
    private MixerParts() {
    }

    private static final List<Category> LIST = new ArrayList<>();
    private static String group = "";

    /** One color would make text unreadable, ores or poisoned hearts look the same, or gets mixed with a color of the game (water). */
    static final Set<String> PACKS_ONLY = Set.of("font", "ores", "hearts", "custom_sky", "water", "wool");

    /**
     * Files that belong to something but never get a color: the banner patterns of shields (every
     * banner would turn that color), the panorama of the title screen, and plants the game colors
     * itself by biome (their color comes from the maps in textures/colormap/, those are colored).
     */
    static final Pattern KEEP = Pattern.compile("textures/entity/shield/(?!shield_base).*|textures/gui/title/background/.*"
            + "|textures/block/(grass_block_(top|side_overlay)|short_grass|tall_grass_(top|bottom)|fern|large_fern_(top|bottom)|vine|lily_pad|(oak|spruce|birch|jungle|acacia|dark_oak|mangrove)_leaves)\\.png");

    static List<Category> all() {
        group = "Crystal PvP";
        cat("end_crystal", "End crystal", Items.END_CRYSTAL, "textures/entity/end_crystal/end_crystal.png",
                "textures/entity/end_crystal/.*|" + family("end_crystal"));
        cat("obsidian", "Obsidian", Items.OBSIDIAN, "textures/block/obsidian.png", blocks("(crying_)?obsidian"));
        cat("respawn_anchor", "Respawn anchor", Items.RESPAWN_ANCHOR, "textures/block/respawn_anchor_top.png", "textures/block/respawn_anchor.*");
        cat("glowstone", "Glowstone", Items.GLOWSTONE, "textures/block/glowstone.png", blocks("glowstone"));
        cat("tnt", "TNT & minecart", Items.TNT_MINECART, "textures/item/tnt_minecart.png",
                blocks("tnt_(top|side|bottom)") + "|textures/entity/(minecart/)?minecart\\.png.*|" + family("tnt_minecart"));

        group = "Weapons & tools";
        cat("sword", "Swords", Items.NETHERITE_SWORD, "textures/item/netherite_sword.png", family("[a-z_]*_sword"));
        cat("axe", "Axes", Items.NETHERITE_AXE, "textures/item/netherite_axe.png", family("[a-z_]*_axe"));
        cat("pickaxe", "Pickaxes", Items.NETHERITE_PICKAXE, "textures/item/netherite_pickaxe.png", family("[a-z_]*_pickaxe"));
        cat("shovel", "Shovels", Items.NETHERITE_SHOVEL, "textures/item/netherite_shovel.png", family("[a-z_]*_shovel"));
        cat("hoe", "Hoes", Items.NETHERITE_HOE, "textures/item/netherite_hoe.png", family("[a-z_]*_hoe"));
        cat("spear", "Spears", Items.DIAMOND_SPEAR, "textures/item/diamond_spear.png", family("[a-z_]*_spear"));
        cat("mace", "Mace & wind charge", Items.MACE, "textures/item/mace.png",
                family("mace|wind_charge|breeze_rod") + "|textures/entity/projectiles/wind_charge\\.png.*");
        cat("trident", "Trident", Items.TRIDENT, "textures/item/trident.png", family("trident") + "|textures/entity/(trident/)?trident\\.png.*");
        cat("bow", "Bow & arrows", Items.BOW, "textures/item/bow.png",
                "(textures/item/(bow|crossbow|arrow|spectral_arrow|tipped_arrow)[a-z_0-9]*\\.png.*|models/item/(bow|crossbow)[a-z_0-9]*\\.json|items/(bow|crossbow)\\.json|textures/entity/projectiles/(?!wind_charge).*)");
        cat("tools", "Rod, shears & more", Items.FISHING_ROD, "textures/item/fishing_rod.png",
                items("fishing_rod(_cast)?|shears|flint_and_steel|brush|spyglass(_model)?|lead|(carrot|warped_fungus)_on_a_stick")
                        + "|textures/entity/([a-z_]+/)?(fishing_hook|lead_knot)\\.png.*");
        cat("compass", "Compass & clock", Items.CLOCK, "textures/item/clock_00.png", family("(recovery_)?compass|clock"));

        group = "Armor";
        cat("armor_items", "Armor (items)", Items.NETHERITE_CHESTPLATE, "textures/item/netherite_chestplate.png",
                family("[a-z_]*_(helmet|chestplate|leggings|boots)"));
        cat("armor_worn", "Armor (worn)", Items.DIAMOND_CHESTPLATE, "textures/entity/equipment/humanoid/diamond.png",
                "textures/entity/equipment/humanoid(_leggings)?/.*");
        cat("shield", "Shield", Items.SHIELD, "textures/entity/shield_base_nopattern.png",
                "textures/entity/shield_base(_nopattern)?\\.png.*|textures/entity/shield/.*");
        cat("elytra", "Elytra", Items.ELYTRA, "textures/entity/equipment/wings/elytra.png",
                "textures/entity/equipment/wings/elytra\\.png.*|" + family("elytra"));
        cat("horse_armor", "Animal armor", Items.DIAMOND_HORSE_ARMOR, "textures/item/diamond_horse_armor.png",
                items("[a-z]+_(horse|nautilus)_armor(_overlay)?|wolf_armor(_overlay)?|saddle|[a-z_]+_harness")
                        + "|textures/entity/equipment/([a-z_]+_body|[a-z_]*saddle)/.*");

        group = "Items & food";
        cat("totem", "Totem", Items.TOTEM_OF_UNDYING, "textures/item/totem_of_undying.png", family("totem_of_undying"));
        cat("gapple", "Golden apples", Items.GOLDEN_APPLE, "textures/item/golden_apple.png", family("(enchanted_)?golden_apple"));
        cat("pearl", "Ender pearls", Items.ENDER_PEARL, "textures/item/ender_pearl.png", family("ender_pearl"));
        cat("potion", "Potions", Items.SPLASH_POTION, "textures/item/splash_potion.png",
                "(textures/item/(potion|splash_potion|lingering_potion|potion_overlay)\\.png.*)");
        cat("xp_bottle", "XP bottles", Items.EXPERIENCE_BOTTLE, "textures/item/experience_bottle.png", family("experience_bottle"));
        cat("food", "Food", Items.COOKED_BEEF, "textures/item/cooked_beef.png",
                items("apple|bread|cookie|cake|pumpkin_pie|(glistering_)?melon_slice|(sweet|glow)_berries|(golden_)?carrot|(baked_|poisonous_)?potato"
                        + "|beetroot|dried_kelp|honey_bottle|(popped_)?chorus_fruit|rotten_flesh|(cooked_)?(beef|porkchop|chicken|mutton|rabbit|cod|salmon)"
                        + "|tropical_fish|pufferfish|(mushroom|rabbit|suspicious)_stew|beetroot_soup"));
        cat("gems", "Gems & ingots", Items.DIAMOND, "textures/item/diamond.png",
                items("diamond|emerald|(gold|iron|copper|netherite)_ingot|netherite_scrap|(gold|iron|copper)_nugget|raw_(gold|iron|copper)|lapis_lazuli"
                        + "|redstone|quartz|amethyst_shard|coal|charcoal|nether_star|echo_shard|prismarine_(shard|crystals)|heart_of_the_sea|glowstone_dust"));
        cat("books", "Books & maps", Items.ENCHANTED_BOOK, "textures/item/enchanted_book.png",
                items("(enchanted_|writable_|written_|knowledge_)?book|map|filled_map(_markings)?|paper|name_tag")
                        + "|textures/entity/([a-z_]+/)?enchanting_table_book\\.png.*");
        cat("buckets", "Buckets", Items.WATER_BUCKET, "textures/item/water_bucket.png",
                items("bucket|(water|lava|milk|powder_snow|cod|salmon|pufferfish|tropical_fish|axolotl|tadpole)_bucket"));
        cat("fireworks", "Fireworks", Items.FIREWORK_ROCKET, "textures/item/firework_rocket.png",
                items("firework_rocket|firework_star(_overlay)?|fire_charge"));
        cat("throw", "Snowballs & eggs", Items.SNOWBALL, "textures/item/snowball.png", items("snowball|(blue_|brown_)?egg"));
        cat("discs", "Music discs & horn", Items.GOAT_HORN, "textures/item/music_disc_cat.png", items("music_disc_[a-z0-9_]+|disc_fragment_5|goat_horn"));
        cat("drops", "Mob drops", Items.ENDER_EYE, "textures/item/ender_eye.png",
                items("ender_eye|blaze_(rod|powder)|magma_cream|ghast_tear|slime_ball|gunpowder|string|bone|bone_meal|feather|leather|phantom_membrane|shulker_shell"
                        + "|spider_eye|fermented_spider_eye|rabbit_(foot|hide)|(glow_)?ink_sac|honeycomb|nautilus_shell|turtle_scute|armadillo_scute|dragon_breath"));

        group = "Blocks";
        cat("stone", "Stone", Items.STONE, "textures/block/stone.png", blocks("stone"));
        cat("bricks", "Cobble & stone bricks", Items.STONE_BRICKS, "textures/block/stone_bricks.png",
                blocks("(mossy_)?cobblestone|(cracked_|mossy_|chiseled_)?stone_bricks|smooth_stone(_slab_side)?|(polished_)?(andesite|diorite|granite)|(chiseled_|polished_)?tuff(_bricks)?(_top)?|calcite|bricks|mud_bricks|bedrock"));
        cat("deepslate", "Deepslate", Items.DEEPSLATE, "textures/block/deepslate.png",
                blocks("cobbled_deepslate|polished_deepslate|chiseled_deepslate|deepslate(_bricks|_tiles|_top)?|cracked_deepslate_(bricks|tiles)"));
        cat("ores", "Ores", Items.DIAMOND_ORE, "textures/block/diamond_ore.png", blocks("[a-z_]*_ore"));
        cat("mineral", "Mineral blocks", Items.DIAMOND_BLOCK, "textures/block/diamond_block.png",
                blocks("(diamond|emerald|gold|iron|lapis|redstone|coal|netherite|amethyst|raw_gold|raw_iron|raw_copper)_block|budding_amethyst|amethyst_cluster|(small|medium|large)_amethyst_bud|iron_(bars|chain|door_top|door_bottom|trapdoor)"));
        cat("copper", "Copper", Items.COPPER_INGOT, "textures/block/copper_block.png",
                blocks("((exposed|weathered|oxidized)_)?(copper(_block|_grate|_bars|_chain|_door_top|_door_bottom|_trapdoor|_bulb(_lit)?(_powered)?)?|cut_copper|chiseled_copper|lightning_rod)|lightning_rod_on"));
        cat("planks", "Planks & doors", Items.OAK_PLANKS, "textures/block/oak_planks.png",
                blocks("[a-z_]+_planks|bamboo_mosaic|ladder|bookshelf|chiseled_bookshelf_[a-z]+|(?![a-z_]*copper|iron)[a-z_]+_(door_top|door_bottom|trapdoor|shelf)"));
        cat("logs", "Logs", Items.OAK_LOG, "textures/block/oak_log.png",
                blocks("(?!campfire)[a-z_]+_log(_top)?|(stripped_)?(crimson|warped)_stem(_top)?|(stripped_)?bamboo_block(_top)?|(muddy_)?mangrove_roots_(side|top)"));
        cat("dirt", "Dirt & paths", Items.COARSE_DIRT, "textures/block/dirt.png",
                blocks("dirt|coarse_dirt|rooted_dirt|dirt_path_(side|top)|farmland(_moist)?|grass_block_(side|snow)|podzol_(side|top)|mycelium_(side|top)|mud|packed_mud"));
        cat("grass", "Grass & leaves", Items.GRASS_BLOCK, "textures/colormap/grass.png",
                "textures/colormap/(dry_)?(grass|foliage)\\.png.*|" + blocks("grass_block_(top|side_overlay)|short_grass|tall_grass_(top|bottom)|fern|large_fern_(top|bottom)|vine|[a-z_]+_leaves|(pale_)?moss_(block|carpet)|azalea_(top|side|plant)|flowering_azalea_(top|side)"));
        cat("sand", "Sand & gravel", Items.SAND, "textures/block/sand.png",
                blocks("(red_)?sand|gravel|clay|(red_)?sandstone(_top|_bottom)?|(cut|chiseled)_(red_)?sandstone|suspicious_(sand|gravel)_[0-3]"));
        cat("ice", "Ice, snow & prismarine", Items.PACKED_ICE, "textures/block/packed_ice.png",
                blocks("ice|(packed|blue)_ice|frosted_ice_[0-3]|snow|powder_snow|(dark_)?prismarine(_bricks)?|sea_lantern"));
        cat("glass", "Glass", Items.GLASS, "textures/block/glass.png", blocks("glass(_pane_top)?|tinted_glass|[a-z_]+_stained_glass(_pane_top)?"));
        cat("nether", "Nether blocks", Items.NETHERRACK, "textures/block/netherrack.png",
                blocks("netherrack|(red_|cracked_|chiseled_)?nether_bricks|soul_(sand|soil)|magma|(polished_)?basalt_(side|top)|smooth_basalt|blackstone(_top)?"
                        + "|(chiseled_)?polished_blackstone(_bricks)?|cracked_polished_blackstone_bricks|gilded_blackstone|(crimson|warped)_(nylium(_side)?|fungus|roots)|nether_sprouts|(weeping|twisting)_vines(_plant)?|(nether|warped)_wart_block|shroomlight|(chiseled_)?quartz_[a-z_]+"));
        cat("end_blocks", "End blocks", Items.END_STONE, "textures/block/end_stone.png",
                blocks("end_stone(_bricks)?|purpur_(block|pillar|pillar_top)|chorus_(plant|flower|flower_dead)|end_rod|dragon_egg"));
        cat("sculk", "Sculk", Items.ECHO_SHARD, "textures/block/sculk.png", blocks("(calibrated_)?sculk[a-z_0-9]*"));
        cat("coral", "Corals", Items.TROPICAL_FISH, "textures/block/tube_coral_block.png", blocks("[a-z_]+_coral(_block|_fan)?|sea_pickle|seagrass|tall_seagrass_[a-z]+"));
        cat("work", "Work blocks & redstone", Items.CRAFTING_TABLE, "textures/block/crafting_table_front.png",
                blocks("crafting_table_[a-z]+|((blast_)?furnace|smoker|enchanting_table|cauldron|hopper|loom|smithing_table|cartography_table|fletching_table|grindstone|stonecutter"
                        + "|lectern|composter|jukebox|lodestone|barrel|observer|dispenser|dropper|piston|crafter|target)_[a-z0-9_]+|(repeater|comparator)(_on)?|daylight_detector_[a-z_]+|(chipped_|damaged_)?anvil(_top)?|brewing_stand(_base)?|beacon|note_block|lever|slime_block|honey_block_[a-z]+"));
        cat("chests", "Chests & shulker boxes", Items.CHEST, "textures/entity/chest/normal.png",
                "textures/entity/(chest|shulker)/.*|" + blocks("([a-z_]+_)?shulker_box") + "|" + items("([a-z_]+_)?shulker_box"));
        cat("beds", "Beds", Items.BED.pick(DyeColor.RED), "textures/entity/bed/red.png|textures/block/red_bed_head_up.png",
                "textures/entity/bed/.*|" + blocks("([a-z_]+_)?bed_(head|foot|down)[a-z_]*") + "|" + items("[a-z_]+_bed"));
        cat("wool", "Wool & concrete", Items.WOOL.pick(DyeColor.RED), "textures/block/red_wool.png",
                blocks("[a-z_]+_(wool|concrete|concrete_powder|terracotta)|terracotta"));

        group = "World";
        cat("fire", "Fire", Items.FLINT_AND_STEEL, "textures/block/fire_0.png", blocks("(soul_)?fire_[01]"));
        cat("lava", "Lava", Items.LAVA_BUCKET, "textures/block/lava_still.png", blocks("lava_(still|flow)"));
        cat("water", "Water", Items.WATER_BUCKET, "textures/block/water_still.png", blocks("water_(still|flow|overlay)"));
        cat("portal", "Portals", Items.CRYING_OBSIDIAN, "textures/block/nether_portal.png",
                blocks("nether_portal|end_portal_frame_(top|side|eye)") + "|textures/entity/([a-z_]+/)?(end_portal|end_gateway_beam)\\.png.*");
        cat("lights", "Torches & lanterns", Items.LANTERN, "textures/block/torch.png",
                blocks("(soul_|redstone_|copper_)?torch(_off)?|(?!sea_)([a-z_]+_)?lantern|redstone_lamp(_on)?|(soul_)?campfire_(fire|log|log_lit)|jack_o_lantern|([a-z_]+_)?candle(_lit)?")
                        + "|" + items("(soul_|[a-z_]*copper_)?lantern|(soul_)?campfire|([a-z_]+_)?candle"));
        cat("flowers", "Flowers & mushrooms", Items.POPPY, "textures/block/poppy.png",
                blocks("dandelion|poppy|blue_orchid|allium|azure_bluet|(red|orange|white|pink)_tulip|oxeye_daisy|cornflower|lily_of_the_valley|wither_rose|(sunflower|lilac|rose_bush|peony)_[a-z]+"
                        + "|torchflower|pink_petals|wildflowers|(red|brown)_mushroom|lily_pad|spore_blossom(_base)?|(open|closed)_eyeblossom(_emissive)?|cactus_flower|[a-z_]+_sapling"));
        cat("crops", "Crops", Items.WHEAT, "textures/block/wheat_stage7.png",
                blocks("[a-z_]+_stage_?[0-9][a-z_]*|melon_(side|top)|pumpkin_(side|top)|carved_pumpkin|hay_block_(side|top)|sugar_cane|cactus_(side|top|bottom)|kelp(_plant)?"));
        cat("cobweb", "Cobweb", Items.COBWEB, "textures/block/cobweb.png", blocks("cobweb"));
        cat("rails", "Rails", Items.RAIL, "textures/block/rail.png", blocks("(activator|detector|powered)_rail(_on)?|rail(_corner)?"));

        group = "Mobs";
        mob("creeper", "Creeper", Items.CREEPER_HEAD, "textures/entity/creeper/creeper.png", "creeper/.*", 8, 8, 8, 8, 64, 32);
        mob("zombie", "Zombie", Items.ZOMBIE_HEAD, "textures/entity/zombie/zombie.png", "zombie(_villager)?/.*", 8, 8, 8, 8, 64, 64);
        mob("skeleton", "Skeleton", Items.SKELETON_SKULL, "textures/entity/skeleton/skeleton.png", "skeleton/.*", 8, 8, 8, 8, 64, 32);
        mob("enderman", "Enderman", Items.ENDER_PEARL, "textures/entity/enderman/enderman.png", "enderman/.*", 8, 8, 8, 8, 64, 32);
        mob("spider", "Spider", Items.SPIDER_EYE, "textures/entity/spider/spider.png", "(spider/.*|spider_eyes\\.png.*)", 40, 12, 8, 8, 64, 32);
        mob("villager", "Villager", Items.EMERALD, "textures/entity/villager/villager.png", "(villager/.*|([a-z_]+/)?wandering_trader\\.png.*)", 8, 8, 8, 10, 64, 64);
        mob("piglin", "Piglin", Items.PIGLIN_HEAD, "textures/entity/piglin/piglin.png", "piglin/.*", 8, 8, 10, 8, 64, 64);
        mob("blaze", "Blaze", Items.BLAZE_ROD, "textures/entity/blaze.png", "(blaze/)?blaze\\.png.*", 8, 8, 8, 8, 64, 32);
        mob("ghast", "Ghast", Items.GHAST_TEAR, "textures/entity/ghast/ghast.png", "ghast/.*", 16, 16, 16, 16, 64, 32);
        mob("slime", "Slime", Items.SLIME_BALL, "textures/entity/slime/slime.png", "slime/.*", 8, 8, 8, 8, 64, 32);
        mob("wither", "Wither", Items.WITHER_SKELETON_SKULL, "textures/entity/wither/wither.png", "wither/.*", 8, 8, 8, 8, 64, 64);
        mob("golem", "Iron golem", Items.IRON_BLOCK, "textures/entity/iron_golem/iron_golem.png", "iron_golem/.*", 8, 8, 8, 10, 128, 128);
        mob("dragon", "Ender dragon", Items.DRAGON_HEAD, "textures/entity/enderdragon/dragon.png", "enderdragon/.*", 128, 46, 16, 16, 256, 256);
        mob("wolf", "Wolf", Items.BONE, "textures/entity/wolf/wolf.png", "wolf/.*", 4, 4, 6, 6, 64, 32);
        mob("pig", "Pig", Items.PORKCHOP, "textures/entity/pig/temperate_pig.png|textures/entity/pig/pig_temperate.png", "pig/.*", 8, 8, 8, 8, 64, 64);

        group = "Sky";
        cat("custom_sky", "Sky box", Items.SPYGLASS, "optifine/sky/world0/sky1.png", "optifine/sky/.*\\.(png|properties)");
        cat("sun_moon", "Sun & moon", Items.SUNFLOWER, "textures/environment/celestial/sun.png", "textures/environment/celestial/.*");
        cat("clouds", "Clouds", Items.SNOW_BLOCK, "textures/environment/clouds.png", "textures/environment/clouds\\.png.*");
        cat("weather", "Rain & snow", Items.WATER_BUCKET, "textures/environment/rain.png", "textures/environment/(rain|snow)\\.png.*");
        cat("end_sky", "End sky", Items.END_STONE, "textures/environment/end_sky.png", "textures/environment/end_sky\\.png.*");

        group = "Particles & overlays";
        cat("crits", "Crits & sweep", Items.DIAMOND_SWORD, "textures/particle/critical_hit.png", particles("critical_hit|enchanted_hit|damage|sweep_[0-7]"));
        cat("explosion", "Explosions", Items.TNT, "textures/particle/explosion_6.png", particles("explosion_[0-9]+|big_smoke_[0-9]+|sonic_boom_[0-9]+|flash|gust_[0-9]+|small_gust_[0-9]+"));
        cat("particles", "Flames & hearts", Items.BLAZE_POWDER, "textures/particle/heart.png",
                particles("([a-z]+_)*flame|lava|heart|goldheart_[0-2]|angry|glow|firefly|nautilus|note|bubble|bubble_pop_[0-4]|splash_[0-3]|cherry_[0-9]+"));
        cat("glint", "Enchant glint", Items.ENCHANTED_BOOK, "textures/misc/enchanted_glint_item.png", "textures/misc/enchanted_glint_(item|armor)\\.png.*");
        cat("overlay", "Screen overlays", Items.CARVED_PUMPKIN, "textures/misc/pumpkinblur.png",
                "textures/misc/(pumpkinblur|powder_snow_outline|vignette|underwater|nausea|spyglass_scope|forcefield)\\.png.*");

        group = "Interface";
        cat("hotbar", "Hotbar", Items.COMPASS, "textures/gui/sprites/hud/hotbar.png",
                "textures/gui/sprites/hud/hotbar(_selection|_offhand_left|_offhand_right|_attack_indicator_[a-z]+)?\\.png.*");
        cat("crosshair", "Crosshair", Items.TARGET, "textures/gui/sprites/hud/crosshair.png", "textures/gui/sprites/hud/crosshair(_attack_indicator_[a-z]+)?\\.png.*");
        cat("hearts", "Hearts & hunger", Items.HEART_OF_THE_SEA, "textures/gui/sprites/hud/heart/full.png", "textures/gui/sprites/hud/(heart/[a-z_]+|food_[a-z_]+|armor_[a-z]+)\\.png.*");
        cat("xp_bar", "XP bar", Items.EXPERIENCE_BOTTLE, "textures/gui/sprites/hud/experience_bar_progress.png",
                "textures/gui/sprites/hud/(experience_bar_[a-z]+|jump_bar_[a-z]+|locator_bar[a-z_/0-9]*)\\.png.*");
        cat("boss_bar", "Boss bars", Items.DRAGON_HEAD, "textures/gui/sprites/boss_bar/purple_progress.png", "textures/gui/sprites/boss_bar/.*");
        cat("effect_icons", "Effect icons", Items.POTION, "textures/mob_effect/strength.png", "textures/mob_effect/.*|textures/gui/sprites/hud/effect_background.*");
        cat("inventory", "Inventory & menus", Items.CHEST, "textures/gui/container/inventory.png", "textures/gui/(container|sprites/container)/.*");
        cat("buttons", "Buttons & sliders", Items.STONE_BUTTON, "textures/gui/sprites/widget/button.png", "textures/gui/sprites/widget/.*");
        cat("toasts", "Toasts & advancements", Items.GOLD_INGOT, "textures/gui/sprites/toast/advancement.png", "textures/gui/sprites/(toast|advancements)/.*");
        cat("tooltip", "Tooltips", Items.NAME_TAG, "textures/gui/sprites/tooltip/background.png", "textures/gui/sprites/tooltip/.*");
        cat("title", "Title screen", Items.GRASS_BLOCK, "textures/gui/title/minecraft.png", "textures/gui/title/.*");
        cat("font", "Font", Items.WRITABLE_BOOK, "textures/font/ascii.png", "textures/font/[a-z_]+\\.png.*");
        return List.copyOf(LIST);
    }

    private static void cat(String id, String name, Item icon, String preview, String regex) {
        LIST.add(new Category(id, group, name, icon, preview, Pattern.compile(regex), null));
    }

    /** The picture of a mob is its face: x, y, width and height on a skin of tw x th pixels. */
    private static void mob(String id, String name, Item icon, String preview, String regex, int x, int y, int w, int h, int tw, int th) {
        LIST.add(new Category(id, group, name, icon, preview, Pattern.compile("textures/entity/" + regex), new int[]{x, y, w, h, tw, th}));
    }

    private static String blocks(String names) {
        return "textures/block/(" + names + ")\\.png.*";
    }

    private static String particles(String names) {
        return "textures/particle/(" + names + ")\\.png.*";
    }

    /** Items with exactly these names. */
    private static String items(String names) {
        return "(textures/item/(" + names + ")\\.png(\\.mcmeta)?|models/item/(" + names + ")\\.json|items/(" + names + ")\\.json)";
    }

    /** Items with these names and everything that starts like them (bow, bow_pulling_0). */
    private static String family(String names) {
        return "(textures/item/(" + names + ")(_[a-z0-9_]+)?\\.png(\\.mcmeta)?|models/item/(" + names + ")[a-z0-9_]*\\.json|items/(" + names + ")\\.json)";
    }
}
