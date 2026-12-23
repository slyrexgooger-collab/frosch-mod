package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.art.Art;
import de.slyrex.frosch.art.Px;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/**
 * Texture mixer: every category (end crystal, swords, totem, ...) gets one source: vanilla, a Frosch
 * original (own pixel art from {@link Art}), a color, a crew pack or one of the installed resource
 * packs. The pack "Frosch Mix" is built from that on this PC and switched on. Only the crew packs of
 * Slyrex and friends come with the mod (crew/packs.zip, their skies are in crew/sky/).
 */
public final class TextureMixer {
    public static final String MIX_NAME = "Frosch Mix";
    public static final String MIX_ID = "file/" + MIX_NAME;

    public record Category(String id, String group, String name, Item icon, String preview, Pattern files) {
        public ItemStack stack() {
            return Icons.of(icon);
        }
    }

    public record Style(String id, String name, String badge) {
    }

    public static final List<Category> CATEGORIES = new ArrayList<>();
    /** Frosch colors: name -> color */
    public static final Map<String, Integer> TINTS = new LinkedHashMap<>();
    /** Two-color gradients: name -> {dark, light} */
    public static final Map<String, int[]> GRADIENTS = new LinkedHashMap<>();
    /** Generated suns: name -> shape */
    public static final Map<String, String> SUNS = new LinkedHashMap<>();

    static {
        cat("end_crystal", "Crystal PvP", "End crystal", Items.END_CRYSTAL, "textures/entity/end_crystal/end_crystal.png",
                "textures/entity/end_crystal/.*|" + itemFiles("end_crystal"));
        cat("obsidian", "Crystal PvP", "Obsidian", Items.OBSIDIAN, "textures/block/obsidian.png",
                "textures/block/(crying_)?obsidian\\.png.*");
        cat("respawn_anchor", "Crystal PvP", "Respawn anchor", Items.RESPAWN_ANCHOR, "textures/block/respawn_anchor_top.png",
                "textures/block/respawn_anchor.*");
        cat("glowstone", "Crystal PvP", "Glowstone", Items.GLOWSTONE, "textures/block/glowstone.png",
                "textures/block/glowstone\\.png.*");
        cat("tnt", "Crystal PvP", "TNT & minecart", Items.TNT_MINECART, "textures/item/tnt_minecart.png",
                "textures/block/tnt_(top|side|bottom)\\.png.*|textures/entity/minecart\\.png.*|" + itemFiles("tnt_minecart"));
        cat("sword", "Weapons & tools", "Swords", Items.NETHERITE_SWORD, "textures/item/netherite_sword.png",
                itemFiles("[a-z_]*_sword"));
        cat("axe", "Weapons & tools", "Axes", Items.NETHERITE_AXE, "textures/item/netherite_axe.png",
                itemFiles("[a-z_]*_axe"));
        cat("pickaxe", "Weapons & tools", "Pickaxes", Items.NETHERITE_PICKAXE, "textures/item/netherite_pickaxe.png",
                itemFiles("[a-z_]*_pickaxe"));
        cat("shovel", "Weapons & tools", "Shovels", Items.NETHERITE_SHOVEL, "textures/item/netherite_shovel.png",
                itemFiles("[a-z_]*_shovel"));
        cat("spear", "Weapons & tools", "Spears", Items.DIAMOND_SPEAR, "textures/item/diamond_spear.png",
                itemFiles("[a-z_]*_spear"));
        cat("mace", "Weapons & tools", "Mace & wind charge", Items.MACE, "textures/item/mace.png",
                itemFiles("mace|wind_charge|breeze_rod") + "|textures/entity/projectiles/wind_charge\\.png.*");
        cat("trident", "Weapons & tools", "Trident", Items.TRIDENT, "textures/item/trident.png",
                itemFiles("trident") + "|textures/entity/trident\\.png.*");
        cat("bow", "Weapons & tools", "Bow & arrows", Items.BOW, "textures/item/bow.png",
                "(textures/item/(bow|crossbow|arrow|spectral_arrow|tipped_arrow)[a-z_0-9]*\\.png.*|models/item/(bow|crossbow)[a-z_0-9]*\\.json|items/(bow|crossbow)\\.json|textures/entity/projectiles/(?!wind_charge).*)");
        cat("armor_items", "Armor", "Armor (items)", Items.NETHERITE_CHESTPLATE, "textures/item/netherite_chestplate.png",
                itemFiles("[a-z_]*_(helmet|chestplate|leggings|boots)"));
        cat("armor_worn", "Armor", "Armor (worn)", Items.DIAMOND_CHESTPLATE, "textures/entity/equipment/humanoid/diamond.png",
                "textures/entity/equipment/humanoid(_leggings)?/.*");
        cat("shield", "Armor", "Shield", Items.SHIELD, "textures/entity/shield_base_nopattern.png",
                "textures/entity/shield_base(_nopattern)?\\.png.*|textures/entity/shield/.*");
        cat("elytra", "Armor", "Elytra", Items.ELYTRA, "textures/entity/equipment/wings/elytra.png",
                "textures/entity/equipment/wings/elytra\\.png.*|" + itemFiles("elytra"));
        cat("totem", "Healing & items", "Totem", Items.TOTEM_OF_UNDYING, "textures/item/totem_of_undying.png",
                itemFiles("totem_of_undying"));
        cat("gapple", "Healing & items", "Golden apples", Items.GOLDEN_APPLE, "textures/item/golden_apple.png",
                itemFiles("(enchanted_)?golden_apple"));
        cat("pearl", "Healing & items", "Ender pearls", Items.ENDER_PEARL, "textures/item/ender_pearl.png",
                itemFiles("ender_pearl"));
        cat("potion", "Healing & items", "Potions", Items.SPLASH_POTION, "textures/item/splash_potion.png",
                "(textures/item/(potion|splash_potion|lingering_potion|potion_overlay)\\.png.*)");
        cat("xp_bottle", "Healing & items", "XP bottles", Items.EXPERIENCE_BOTTLE, "textures/item/experience_bottle.png",
                itemFiles("experience_bottle"));
        cat("fire", "World", "Fire", Items.FLINT_AND_STEEL, "textures/block/fire_0.png",
                "textures/block/(soul_)?fire_[01]\\.png.*");
        cat("deepslate", "World", "Deepslate", Items.DEEPSLATE, "textures/block/deepslate.png",
                "textures/block/(cobbled_deepslate|polished_deepslate|chiseled_deepslate|deepslate(_bricks|_tiles|_top)?|cracked_deepslate_(bricks|tiles))\\.png.*");
        cat("stone", "World", "Stone", Items.STONE, "textures/block/stone.png",
                "textures/block/stone\\.png.*");
        cat("ores", "World", "Ores", Items.DIAMOND_ORE, "textures/block/diamond_ore.png",
                "textures/block/[a-z_]*_ore\\.png.*");
        cat("cobweb", "World", "Cobweb", Items.COBWEB, "textures/block/cobweb.png",
                "textures/block/cobweb\\.png.*");
        cat("rails", "World", "Rails", Items.RAIL, "textures/block/rail.png",
                "textures/block/((activator|detector|powered)_rail(_on)?|rail(_corner)?)\\.png.*");
        cat("custom_sky", "Sky", "Sky box", Items.STAINED_GLASS.pick(DyeColor.LIGHT_BLUE), "optifine/sky/world0/sky1.png",
                "optifine/sky/.*\\.(png|properties)");
        cat("sun_moon", "Sky", "Sun & moon", Items.SUNFLOWER, "textures/environment/celestial/sun.png",
                "textures/environment/celestial/.*");
        cat("clouds", "Sky", "Clouds", Items.WOOL.pick(DyeColor.WHITE), "textures/environment/clouds.png",
                "textures/environment/clouds\\.png.*");
        cat("weather", "Sky", "Rain & snow", Items.WATER_BUCKET, "textures/environment/rain.png",
                "textures/environment/(rain|snow)\\.png.*");
        cat("end_sky", "Sky", "End sky", Items.END_STONE, "textures/environment/end_sky.png",
                "textures/environment/end_sky\\.png.*");
        cat("hotbar", "Interface", "Hotbar", Items.COMPASS, "textures/gui/sprites/hud/hotbar.png",
                "textures/gui/sprites/hud/hotbar(_selection|_offhand_left|_offhand_right|_attack_indicator_[a-z]+)?\\.png.*");
        cat("crosshair", "Interface", "Crosshair", Items.TARGET, "textures/gui/sprites/hud/crosshair.png",
                "textures/gui/sprites/hud/crosshair(_attack_indicator_[a-z]+)?\\.png.*");
        cat("hearts", "Interface", "Hearts & hunger", Items.HEART_OF_THE_SEA, "textures/gui/sprites/hud/heart/full.png",
                "textures/gui/sprites/hud/(heart/[a-z_]+|food_[a-z_]+)\\.png.*");
        cat("inventory", "Interface", "Inventory & menus", Items.CHEST, "textures/gui/container/inventory.png",
                "textures/gui/(container|sprites/container)/.*");
        cat("font", "Interface", "Font", Items.NAME_TAG, "textures/font/ascii.png",
                "textures/font/[a-z_]+\\.png.*");
        cat("glint", "Interface", "Enchant glint", Items.ENCHANTED_BOOK, "textures/misc/enchanted_glint_item.png",
                "textures/misc/enchanted_glint_(item|armor)\\.png.*");

        TINTS.put("Frog green", 0x3DDC84);
        TINTS.put("Gold", 0xFFC83D);
        TINTS.put("Ruby", 0xFF4D5E);
        TINTS.put("Ice", 0x7FD8FF);
        TINTS.put("Purple", 0xB57FFF);
        TINTS.put("Snow", 0xF4F4F4);
        TINTS.put("Night", 0x3A3A48);

        GRADIENTS.put("Frog fade", new int[]{0x0E4A2A, 0xC8FFD8});
        GRADIENTS.put("Sunset", new int[]{0x7A1030, 0xFFD27A});
        GRADIENTS.put("Ocean", new int[]{0x0B2A6B, 0x8FF0FF});
        GRADIENTS.put("Aurora", new int[]{0x1E6B4A, 0xD7A8FF});
        GRADIENTS.put("Lava", new int[]{0x3A0A00, 0xFFB03D});
        GRADIENTS.put("Sakura", new int[]{0x7A2E55, 0xFFE0F0});
        GRADIENTS.put("Toxic", new int[]{0x1A2A00, 0xD8FF3D});
        GRADIENTS.put("Midnight", new int[]{0x05060F, 0x8A8FFF});

        SUNS.put("Frog sun", "frog");
        SUNS.put("Ring sun", "ring");
        SUNS.put("Star sun", "star");
        SUNS.put("Heart sun", "heart");
    }

    private static void cat(String id, String group, String name, Item icon, String preview, String regex) {
        CATEGORIES.add(new Category(id, group, name, icon, preview, Pattern.compile(regex)));
    }

    private static String itemFiles(String name) {
        return "(textures/item/(" + name + ")(_[a-z0-9_]+)?\\.png(\\.mcmeta)?|models/item/(" + name + ")[a-z0-9_]*\\.json|items/(" + name + ")\\.json)";
    }

    // =====================================================================
    // Scanning the installed packs
    // =====================================================================

    /** Pack name -> files below assets/minecraft/ */
    private static final Map<String, Set<String>> PACK_FILES = new ConcurrentHashMap<>();
    private static volatile boolean scanning;
    private static volatile String status = "";

    public static String status() {
        return status;
    }

    public static boolean scanning() {
        return scanning;
    }

    public static void scanAsync() {
        if (scanning) return;
        scanning = true;
        status = "Looking for resource packs …";
        Thread t = new Thread(() -> {
            try {
                PACK_FILES.clear();
                Path dir = Minecraft.getInstance().getResourcePackDirectory();
                if (Files.isDirectory(dir)) {
                    try (Stream<Path> s = Files.list(dir)) {
                        for (Path p : s.toList()) {
                            String name = p.getFileName().toString();
                            if (name.equals(MIX_NAME)) continue;
                            try {
                                Set<String> files = listPack(p);
                                if (!files.isEmpty()) PACK_FILES.put(name, files);
                            } catch (Exception e) {
                                FroschClient.LOG.debug("Could not read the pack {}", name);
                            }
                        }
                    }
                }
                int own = PACK_FILES.size();
                for (Map.Entry<String, Map<String, byte[]>> e : crew().entrySet()) PACK_FILES.put(e.getKey(), new TreeSet<>(e.getValue().keySet()));
                for (Map.Entry<String, Map<String, String>> e : crewSky().entrySet()) PACK_FILES.put(e.getKey(), new TreeSet<>(e.getValue().keySet()));
                computeSignatures();
                status = own + " packs found, " + (PACK_FILES.size() - own) + " crew packs";
            } catch (Exception e) {
                status = "Error while searching";
            } finally {
                STYLES.clear();
                scanning = false;
            }
        }, "Frosch-PackScan");
        t.setDaemon(true);
        t.start();
    }

    private static Set<String> listPack(Path p) throws IOException {
        Set<String> out = new TreeSet<>();
        String prefix = "assets/minecraft/";
        if (Files.isDirectory(p)) {
            Path root = p.resolve("assets").resolve("minecraft");
            if (!Files.isDirectory(root)) return out;
            try (Stream<Path> w = Files.walk(root)) {
                w.filter(Files::isRegularFile).forEach(f -> out.add(root.relativize(f).toString().replace('\\', '/')));
            }
        } else if (p.toString().toLowerCase(Locale.ROOT).endsWith(".zip")) {
            try (ZipFile zip = new ZipFile(p.toFile())) {
                zip.stream().filter(e -> !e.isDirectory() && e.getName().startsWith(prefix))
                        .forEach(e -> out.add(e.getName().substring(prefix.length())));
            }
        }
        return out;
    }

    /** The finished lists, because the menu asks for them every frame. During a search the old ones stay. */
    private static final Map<String, List<Style>> STYLES = new ConcurrentHashMap<>();

    /** Every style a category can have. */
    public static List<Style> styles(Category c) {
        return STYLES.computeIfAbsent(c.id(), id -> findStyles(c));
    }

    private static List<Style> findStyles(Category c) {
        List<Style> list = new ArrayList<>();
        list.add(new Style("vanilla", "Vanilla", "Minecraft"));
        for (Art.Design d : Art.forCategory(c.id())) list.add(new Style("orig:" + d.id(), d.name(), "Original"));
        if (c.id().equals("sun_moon")) {
            for (Map.Entry<String, String> e : SUNS.entrySet()) list.add(new Style("sun:" + e.getValue(), e.getKey(), "Original"));
        }
        // one color for everything would make text unreadable and ores or poisoned hearts look the same
        if (!Set.of("font", "ores", "hearts", "custom_sky").contains(c.id())) {
            for (Map.Entry<String, Integer> e : TINTS.entrySet()) {
                list.add(new Style("tint:" + Integer.toHexString(e.getValue()), e.getKey(), "Color"));
            }
            for (Map.Entry<String, int[]> e : GRADIENTS.entrySet()) {
                list.add(new Style("grad:" + Integer.toHexString(e.getValue()[0]) + ":" + Integer.toHexString(e.getValue()[1]), e.getKey(), "Color"));
            }
            for (Map.Entry<String, String> fx : EFFECTS.entrySet()) {
                for (Map.Entry<String, int[]> e : GRADIENTS.entrySet()) {
                    list.add(new Style("fx:" + fx.getKey() + ":" + Integer.toHexString(e.getValue()[0]) + ":" + Integer.toHexString(e.getValue()[1]),
                            fx.getValue() + " " + e.getKey(), "Slyrex"));
                }
            }
        }
        List<String> packs = new ArrayList<>(PACK_FILES.keySet());
        // your own packs first, then the crew packs
        packs.sort(Comparator.comparing((String s) -> s.startsWith(CREW)).thenComparing(s -> packName(s).toLowerCase(Locale.ROOT)));
        Set<String> seen = new java.util.HashSet<>();
        for (String pack : packs) {
            String sig = SIGNATURES.get(pack + "|" + c.id());
            // hide packs that change nothing here or look exactly like a pack already listed
            if (sig == null || sig.isEmpty() || !seen.add(sig)) continue;
            String badge = pack.startsWith(CREW) ? "Crew" : StarterPacks.forFile(pack) != null ? "Starter" : "Your pack";
            list.add(new Style("pack:" + pack, packName(pack), badge));
        }
        return list;
    }

    /** Shown name of a pack: the file name without .zip, for crew packs without their folder. */
    private static String packName(String pack) {
        return stripZip(pack.startsWith(CREW) ? pack.substring(pack.lastIndexOf('/') + 1) : pack);
    }

    // =====================================================================
    // Crew packs: made by Slyrex and friends, shipped in the jar (crew/packs.zip)
    // =====================================================================

    /** Pack id prefix of the crew packs: "crew:<folder>/<name>.zip". */
    private static final String CREW = "crew:";
    /** Crew pack -> file under assets/minecraft/ -> content. Read once from the jar (about 5 MB). */
    private static volatile Map<String, Map<String, byte[]>> crewPacks;

    private static Map<String, Map<String, byte[]>> crew() {
        Map<String, Map<String, byte[]>> packs = crewPacks;
        if (packs != null) return packs;
        packs = new HashMap<>();
        try (InputStream in = TextureMixer.class.getResourceAsStream("/crew/packs.zip")) {
            if (in != null) {
                ZipInputStream outer = new ZipInputStream(in);
                for (ZipEntry e; (e = outer.getNextEntry()) != null; ) {
                    Map<String, byte[]> files = new HashMap<>();
                    ZipInputStream inner = new ZipInputStream(new ByteArrayInputStream(outer.readAllBytes()));
                    for (ZipEntry f; (f = inner.getNextEntry()) != null; ) {
                        if (f.getName().startsWith("assets/minecraft/")) files.put(f.getName().substring("assets/minecraft/".length()), inner.readAllBytes());
                    }
                    packs.put(CREW + e.getName(), files);
                }
            }
        } catch (IOException e) {
            FroschClient.LOG.warn("Could not read the crew packs", e);
        }
        crewPacks = packs;
        return packs;
    }

    /**
     * Crew sky packs (OptiFine format, drawn by CustomSky): crew sky pack -> file -> picture in
     * crew/sky/. Only the list is kept; the pictures (about 32 MB) are read when needed.
     */
    private static volatile Map<String, Map<String, String>> crewSkies;

    private static Map<String, Map<String, String>> crewSky() {
        Map<String, Map<String, String>> skies = crewSkies;
        if (skies != null) return skies;
        skies = new HashMap<>();
        try (InputStream in = TextureMixer.class.getResourceAsStream("/crew/sky/index.txt")) {
            if (in != null) {
                for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                    String[] p = line.trim().split("\t");
                    if (p.length == 3) skies.computeIfAbsent(CREW + "sky/" + p[0], k -> new HashMap<>()).put(p[1], p[2]);
                }
            }
        } catch (IOException e) {
            FroschClient.LOG.warn("Could not read the crew skies", e);
        }
        crewSkies = skies;
        return skies;
    }

    /** Sky box preview: the band of side views (lower half of the OptiFine picture) of the pack's biggest sky picture. */
    private static NativeImage skyPreview(String pack) throws IOException {
        Set<String> files = packFiles(pack);
        if (files == null) return null;
        byte[] best = null;
        for (String f : files) {
            if (!f.startsWith("optifine/sky/world0/") || !f.endsWith(".png")) continue;
            byte[] data = readFromPack(pack, f);
            if (data != null && (best == null || data.length > best.length)) best = data;
        }
        return best == null ? null : CustomSky.panorama(best, 192);
    }

    // =====================================================================
    // Duplicates
    // =====================================================================

    /** pack|category -> hash of all files that differ from vanilla ("" = nothing changed) */
    private static final Map<String, String> SIGNATURES = new ConcurrentHashMap<>();
    private static final Map<String, String> VANILLA_HASH = new ConcurrentHashMap<>();

    private static String hash(byte[] data) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-1");
            return java.util.HexFormat.of().formatHex(md.digest(data));
        } catch (Exception e) {
            return Integer.toHexString(java.util.Arrays.hashCode(data));
        }
    }

    private static boolean sameAsVanilla(String path, byte[] data) {
        String vh = VANILLA_HASH.computeIfAbsent(path, p -> {
            try {
                IoSupplier<InputStream> sup = vanilla(p);
                if (sup == null) return "-";
                try (InputStream in = sup.get()) {
                    return hash(in.readAllBytes());
                }
            } catch (Exception e) {
                return "-";
            }
        });
        return vh.equals(hash(data));
    }

    private static void computeSignatures() {
        SIGNATURES.clear();
        for (Map.Entry<String, Set<String>> e : PACK_FILES.entrySet()) {
            String pack = e.getKey();
            for (Category c : CATEGORIES) {
                StringBuilder sb = new StringBuilder();
                for (String f : e.getValue()) {
                    if (!c.files().matcher(f).matches()) continue;
                    try {
                        byte[] data = readFromPack(pack, f);
                        if (data == null || sameAsVanilla(f, data)) continue;
                        sb.append(f).append('=').append(hash(data)).append(';');
                    } catch (Exception ignored) {
                        // unreadable entry
                    }
                }
                SIGNATURES.put(pack + "|" + c.id(), sb.isEmpty() ? "" : hash(sb.toString().getBytes(StandardCharsets.UTF_8)));
            }
        }
    }

    /**
     * Moves packs that are byte-for-byte copies of another pack into
     * resourcepacks/.frosch-duplicates (nothing is deleted for good).
     */
    public static void removeDuplicatePacksAsync() {
        if (scanning) return;
        scanning = true;
        status = "Looking for duplicate packs …";
        Thread t = new Thread(() -> {
            int moved = 0;
            try {
                Path dir = Minecraft.getInstance().getResourcePackDirectory();
                Path trash = dir.resolve(".frosch-duplicates");
                Map<String, Path> seen = new HashMap<>();
                List<Path> files;
                try (Stream<Path> s = Files.list(dir)) {
                    files = s.filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".zip")).sorted().toList();
                }
                for (Path p : files) {
                    String h = hash(Files.readAllBytes(p));
                    if (seen.containsKey(h)) {
                        Files.createDirectories(trash);
                        Files.move(p, trash.resolve(p.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        moved++;
                    } else {
                        seen.put(h, p);
                    }
                }
                status = moved == 0 ? "No duplicate packs found" : moved + " duplicate pack(s) moved to .frosch-duplicates";
            } catch (Exception e) {
                status = "Error: " + e.getMessage();
            } finally {
                scanning = false;
            }
            scanAsync();
        }, "Frosch-Dedupe");
        t.setDaemon(true);
        t.start();
    }

    private static String stripZip(String s) {
        return s.toLowerCase(Locale.ROOT).endsWith(".zip") ? s.substring(0, s.length() - 4) : s;
    }

    public static String selected(Category c) {
        return normalize(FroschConfig.get().textureMix.getOrDefault(c.id(), "vanilla"));
    }

    /** Older versions saved the frog totem as "frog"; it is now the Frog king original. */
    private static String normalize(String style) {
        return style.equals("frog") ? "orig:frog_king_totem" : style;
    }

    /** Picks every design of a theme (Frosch, Crystal, Royal) and builds the pack right away. */
    public static void applyTheme(String theme) {
        for (Art.Design d : Art.inTheme(theme)) {
            for (Category c : CATEGORIES) {
                if (c.id().equals(d.category())) FroschConfig.get().textureMix.put(c.id(), "orig:" + d.id());
            }
        }
        FroschConfig.save();
        buildAsync();
    }

    /** True when every design of the theme is picked. */
    public static boolean themeActive(String theme) {
        List<Art.Design> list = Art.inTheme(theme);
        if (list.isEmpty()) return false;
        for (Art.Design d : list) {
            if (!("orig:" + d.id()).equals(normalize(FroschConfig.get().textureMix.getOrDefault(d.category(), "vanilla")))) return false;
        }
        return true;
    }

    /** Copies a drawing of the Frosch originals into a Minecraft image. */
    public static NativeImage toNative(Px px) {
        NativeImage img = new NativeImage(px.w, px.h, true);
        for (int y = 0; y < px.h; y++) for (int x = 0; x < px.w; x++) img.setPixel(x, y, px.get(x, y));
        return img;
    }

    public static void select(Category c, String style) {
        if (style.equals(selected(c))) return;
        if (style.equals("vanilla")) FroschConfig.get().textureMix.remove(c.id());
        else FroschConfig.get().textureMix.put(c.id(), style);
        FroschConfig.save();
        dirty = true;
        status = "Not applied yet - press Apply or close the menu";
    }

    /** True when the selection changed since the last build. */
    private static volatile boolean dirty;

    public static boolean pending() {
        return dirty;
    }

    /** Builds only if something changed (used when the menu closes). */
    public static void applyIfPending() {
        if (dirty) buildAsync();
    }

    // =====================================================================
    // Reading and coloring images
    // =====================================================================

    private static IoSupplier<InputStream> vanilla(String path) {
        return Minecraft.getInstance().getVanillaPackResources().fullResources()
                .getResource(PackType.CLIENT_RESOURCES, Identifier.withDefaultNamespace(path));
    }

    private static byte[] readFromPack(String pack, String path) throws IOException {
        if (crewSky().containsKey(pack)) {
            String blob = crewSky().get(pack).get(path);
            if (blob == null) return null;
            try (InputStream in = TextureMixer.class.getResourceAsStream("/crew/sky/" + blob)) {
                return in == null ? null : in.readAllBytes();
            }
        }
        if (pack.startsWith(CREW)) {
            Map<String, byte[]> files = crew().get(pack);
            return files == null ? null : files.get(path);
        }
        Path p = Minecraft.getInstance().getResourcePackDirectory().resolve(pack);
        if (Files.isDirectory(p)) {
            Path f = p.resolve("assets/minecraft/" + path);
            return Files.exists(f) ? Files.readAllBytes(f) : null;
        }
        try (ZipFile zip = new ZipFile(p.toFile())) {
            ZipEntry e = zip.getEntry("assets/minecraft/" + path);
            if (e == null) return null;
            try (InputStream in = zip.getInputStream(e)) {
                return in.readAllBytes();
            }
        }
    }

    /** Colors an image: the brightness stays, the color is replaced. */
    public static void tint(NativeImage img, int rgb) {
        int tr = (rgb >> 16) & 255, tg = (rgb >> 8) & 255, tb = rgb & 255;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int p = img.getPixel(x, y);
                int a = p >>> 24;
                if (a == 0) continue;
                int r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
                float l = (0.299f * r + 0.587f * g + 0.114f * b) / 255f;
                float k = Math.min(1.35f, l * 1.45f);
                int nr = clamp((int) (tr * k * 0.88f + r * 0.12f));
                int ng = clamp((int) (tg * k * 0.88f + g * 0.12f));
                int nb = clamp((int) (tb * k * 0.88f + b * 0.12f));
                img.setPixel(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
    }

    /** Maps brightness onto a two-color gradient (dark -> light). */
    public static void gradient(NativeImage img, int dark, int light) {
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int p = img.getPixel(x, y);
                int a = p >>> 24;
                if (a == 0) continue;
                int r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
                float l = Math.min(1f, (0.299f * r + 0.587f * g + 0.114f * b) / 255f * 1.15f);
                int nr = clamp((int) (((dark >> 16) & 255) * (1 - l) + ((light >> 16) & 255) * l));
                int ng = clamp((int) (((dark >> 8) & 255) * (1 - l) + ((light >> 8) & 255) * l));
                int nb = clamp((int) ((dark & 255) * (1 - l) + (light & 255) * l));
                img.setPixel(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
    }

    // ---------- Slyrex collection: generated effects ----------

    /** Effect id -> display name. Combined with every gradient palette. */
    public static final Map<String, String> EFFECTS = new LinkedHashMap<>();

    static {
        EFFECTS.put("neon", "Neon");
        EFFECTS.put("outline", "Outline");
        EFFECTS.put("clean", "Clean");
        EFFECTS.put("shine", "Shine");
        EFFECTS.put("dark", "Dark");
        EFFECTS.put("pastel", "Pastel");
    }

    private static int lerp(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int g = (int) (((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int bl = (int) ((a & 255) + (((b & 255) - (a & 255)) * t));
        return (clamp(r) << 16) | (clamp(g) << 8) | clamp(bl);
    }

    private static float lum(int p) {
        return (0.299f * ((p >> 16) & 255) + 0.587f * ((p >> 8) & 255) + 0.114f * (p & 255)) / 255f;
    }

    /** Animated textures are stacked square frames; edges are found per frame. */
    private static boolean transparentAt(int[] src, int w, int x, int y, int frameTop, int frameH) {
        if (x < 0 || x >= w || y < frameTop || y >= frameTop + frameH) return true;
        return (src[y * w + x] >>> 24) < 16;
    }

    /** Generates the "Slyrex" look: effect + two-color palette, from the vanilla texture. */
    public static void effect(NativeImage img, String fx, int dark, int light) {
        int w = img.getWidth(), h = img.getHeight();
        int frameH = h > w && h % w == 0 ? w : h;
        int[] src = new int[w * h];
        boolean opaque = true;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                src[y * w + x] = img.getPixel(x, y);
                if ((src[y * w + x] >>> 24) < 16) opaque = false;
            }
        }
        int border = Math.max(1, w / 16);
        for (int y = 0; y < h; y++) {
            int frameTop = (y / frameH) * frameH;
            for (int x = 0; x < w; x++) {
                int p = src[y * w + x];
                int a = p >>> 24;
                float l = lum(p);
                boolean edge;
                if (opaque) {
                    int fy = y - frameTop;
                    edge = x < border || y - frameTop < border || x >= w - border || fy >= frameH - border;
                } else {
                    edge = a >= 16 && (transparentAt(src, w, x - 1, y, frameTop, frameH) || transparentAt(src, w, x + 1, y, frameTop, frameH)
                            || transparentAt(src, w, x, y - 1, frameTop, frameH) || transparentAt(src, w, x, y + 1, frameTop, frameH));
                }
                int out;
                switch (fx) {
                    case "neon" -> {
                        if (a < 16) {
                            img.setPixel(x, y, p);
                            continue;
                        }
                        out = edge ? lerp(light, 0xFFFFFF, 0.25f) : lerp(0x000000, dark, 0.35f + 0.5f * l * l);
                    }
                    case "outline" -> {
                        if (a < 16) {
                            // glow ring around items
                            boolean near = !opaque && (!transparentAt(src, w, x - 1, y, frameTop, frameH) || !transparentAt(src, w, x + 1, y, frameTop, frameH)
                                    || !transparentAt(src, w, x, y - 1, frameTop, frameH) || !transparentAt(src, w, x, y + 1, frameTop, frameH));
                            img.setPixel(x, y, near ? (0xB0 << 24) | light : p);
                            continue;
                        }
                        out = opaque && edge ? light : lerp(dark, light, Math.min(1f, l * 1.1f));
                    }
                    case "clean" -> {
                        if (a < 16) {
                            img.setPixel(x, y, p);
                            continue;
                        }
                        float q = Math.round(Math.min(1f, l * 1.1f) * 3f) / 3f;
                        out = lerp(dark, light, q);
                    }
                    case "shine" -> {
                        if (a < 16) {
                            img.setPixel(x, y, p);
                            continue;
                        }
                        out = lerp(dark, light, Math.min(1f, l * 1.15f));
                        int d = (x + (y - frameTop)) * 16 / w;
                        if (d >= 9 && d <= 11) out = lerp(out, 0xFFFFFF, d == 10 ? 0.55f : 0.3f);
                    }
                    case "dark" -> {
                        if (a < 16) {
                            img.setPixel(x, y, p);
                            continue;
                        }
                        float t = (float) Math.pow(l, 1.8);
                        out = lerp(0x08080C, l > 0.75f ? light : dark, Math.min(1f, t * 1.4f));
                        if (edge) out = lerp(out, light, 0.6f);
                    }
                    default -> { // pastel
                        if (a < 16) {
                            img.setPixel(x, y, p);
                            continue;
                        }
                        out = lerp(lerp(dark, 0xFFFFFF, 0.55f), lerp(light, 0xFFFFFF, 0.35f), Math.min(1f, l * 1.1f));
                    }
                }
                img.setPixel(x, y, (Math.max(a, 16) << 24) | out);
            }
        }
    }

    /** Applies a tint, gradient or effect style to an image. */
    private static void applyColorStyle(NativeImage img, String style) {
        if (style.startsWith("fx:")) {
            String[] p = style.substring(3).split(":");
            effect(img, p[0], Integer.parseInt(p[1], 16), Integer.parseInt(p[2], 16));
        } else if (style.startsWith("tint:")) {
            tint(img, Integer.parseInt(style.substring(5), 16));
        } else if (style.startsWith("grad:")) {
            String[] p = style.substring(5).split(":");
            gradient(img, Integer.parseInt(p[0], 16), Integer.parseInt(p[1], 16));
        }
    }

    /** Draws an original 32x32 sun texture. */
    public static NativeImage generatedSun(String shape) {
        NativeImage img = new NativeImage(32, 32, true);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                float dx = x - 15.5f, dy = y - 15.5f;
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                int c = 0;
                switch (shape) {
                    case "ring" -> {
                        if (d < 7) c = 0xFFFFF6C8;
                        else if (d > 10 && d < 13) c = 0xFF7DF0A8;
                    }
                    case "star" -> {
                        double ang = Math.atan2(dy, dx);
                        double rad = 9 + 5 * Math.cos(5 * ang);
                        if (d < rad) c = d < 5 ? 0xFFFFFFFF : 0xFFFFE07A;
                    }
                    case "heart" -> {
                        float hx = dx / 11f, hy = -dy / 11f + 0.25f;
                        float v = hx * hx + hy * hy - 1;
                        if (v * v * v - hx * hx * hy * hy * hy < 0) c = 0xFFFF6B8A;
                    }
                    default -> {
                        if (d < 13) c = 0xFF3DDC84;
                        if (d < 13 && dy > 3 && dy < 6 && Math.abs(dx) < 7) c = 0xFF1E8C4E;
                        if ((Math.abs(dx + 6) < 3 || Math.abs(dx - 6) < 3) && dy > -11 && dy < -4) c = 0xFFFFFFFF;
                        if ((Math.abs(dx + 6) < 1.5f || Math.abs(dx - 6) < 1.5f) && dy > -8 && dy < -5) c = 0xFF0B1A10;
                    }
                }
                img.setPixel(x, y, c);
            }
        }
        return img;
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    /** Reads the preview image of a style, or null. */
    private static NativeImage previewImage(Category c, String style) throws IOException {
        style = normalize(style);
        if (style.startsWith("orig:")) {
            Art.Design d = Art.get(style.substring(5));
            return d == null ? null : toNative(Art.preview(d));
        }
        if (style.startsWith("sun:")) return generatedSun(style.substring(4));
        if (c.id().equals("custom_sky")) return style.startsWith("pack:") ? skyPreview(style.substring(5)) : null;
        if (style.startsWith("pack:")) {
            byte[] data = readFromPack(style.substring(5), c.preview());
            if (data == null) {
                // any image of the pack that fits
                Set<String> files = packFiles(style.substring(5));
                if (files != null) {
                    for (String f : files) {
                        if (f.endsWith(".png") && c.files().matcher(f).matches()) {
                            data = readFromPack(style.substring(5), f);
                            break;
                        }
                    }
                }
            }
            return data == null ? null : NativeImage.read(data);
        }
        IoSupplier<InputStream> sup = vanilla(c.preview());
        if (sup == null) return null;
        NativeImage img;
        try (InputStream in = sup.get()) {
            img = NativeImage.read(in);
        }
        applyColorStyle(img, style);
        return img;
    }

    /**
     * w x h is the part to show; texH the full height (animated textures stack their frames).
     * anim is set for animated originals: the menu then plays them. since is when it was ready.
     */
    public record Preview(Identifier id, int w, int h, int texH, de.slyrex.frosch.art.Anim anim, long since) {
        /** 0 while the picture is still being made, then it fades in to 1. */
        public float seen() {
            return id == null ? 0 : Anim.clamp((Anim.now() - since) / 160e6f);
        }

        /** Top of the frame to show now (the menu runs on the clock, also while the game is paused). */
        public int v() {
            if (texH <= h) return 0;
            long tick = System.currentTimeMillis() / 50;
            // packs and the game: one frame every 2 ticks, like most animated textures
            int frame = anim != null ? anim.frameAt(tick) : (int) (tick / 2 % (texH / h));
            return Math.min(frame, texH / h - 1) * h;
        }
    }

    private static final Map<String, Preview> PREVIEWS = new HashMap<>();
    private static final Preview LOADING = new Preview(null, 1, 1, 1, null, 0);
    /** Reads and paints the pictures; on the render thread the first look at a page would stutter. */
    private static final ExecutorService PAINTER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Frosch-Previews");
        t.setDaemon(true);
        return t;
    });
    /** Goes up when the pictures are thrown away, so that one that is still being made is not used. */
    private static int round;

    private static de.slyrex.frosch.art.Anim previewAnim(String style) {
        style = normalize(style);
        if (!style.startsWith("orig:")) return null;
        Art.Design d = Art.get(style.substring(5));
        return d == null ? null : Art.preview(d).anim;
    }

    /** The preview as a menu texture; it is kept for the next time. Null if there is none. */
    public static Preview preview(Category c, String style) {
        return picture(c.id() + "|" + style, () -> previewImage(c, style), () -> previewAnim(style));
    }

    private static Preview picture(String key, Callable<NativeImage> make, Supplier<de.slyrex.frosch.art.Anim> anim) {
        if (PREVIEWS.containsKey(key)) return PREVIEWS.get(key);
        PREVIEWS.put(key, LOADING);
        int now = round;
        PAINTER.execute(() -> {
            NativeImage img = null;
            try {
                img = make.call();
            } catch (Exception e) {
                FroschClient.LOG.debug("No preview for {}", key);
            }
            NativeImage done = img;
            Minecraft.getInstance().execute(() -> {
                if (now == round) PREVIEWS.put(key, done == null ? null : register(key, done, anim.get()));
                else if (done != null) done.close();
            });
        });
        return LOADING;
    }

    /**
     * Any texture of a style, for the 3D previews (the side of a block, the leggings layer).
     * Files the style does not change come from the game itself.
     */
    public static Preview layer(Category c, String style, String path) {
        return picture(c.id() + "|" + style + "|" + path, () -> layerImage(c, normalize(style), path), () -> null);
    }

    private static NativeImage layerImage(Category c, String style, String path) throws IOException {
        if (style.startsWith("orig:")) {
            Art.Design d = Art.get(style.substring(5));
            Px px = d == null ? null : Art.textures(d).get(path);
            if (px != null) return toNative(px);
        } else if (style.startsWith("pack:")) {
            byte[] data = readFromPack(style.substring(5), path);
            if (data != null) return NativeImage.read(data);
        }
        IoSupplier<InputStream> sup = vanilla(path);
        if (sup == null) return null;
        NativeImage img;
        try (InputStream in = sup.get()) {
            img = NativeImage.read(in);
        }
        if (c.files().matcher(path).matches()) applyColorStyle(img, style);
        return img;
    }

    private static Preview register(String key, NativeImage img, de.slyrex.frosch.art.Anim anim) {
        int w = img.getWidth(), texH = img.getHeight();
        // animated textures stack square frames: show one at a time
        int h = texH > w && texH % w == 0 ? w : texH;
        Identifier id = FroschClient.id("preview/" + Integer.toHexString(key.hashCode() & 0x7fffffff));
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "frosch-preview", img));
        return new Preview(id, w, h, texH, anim, Anim.now());
    }

    public static void clearPreviews() {
        for (Preview p : PREVIEWS.values()) {
            if (p != null && p != LOADING) Minecraft.getInstance().getTextureManager().release(p.id());
        }
        PREVIEWS.clear();
        round++;
    }

    // =====================================================================
    // Pack bauen
    // =====================================================================

    private static volatile boolean building;

    public static boolean building() {
        return building;
    }

    /** Another build was requested while one was running. */
    private static volatile boolean rebuildAfter;

    /** After a Minecraft update the old Frosch Mix has the wrong pack format and Minecraft turns it off: build it again. */
    public static void rebuildIfOutdated() {
        if (FroschConfig.get().textureMix.isEmpty()) return;
        Path meta = Minecraft.getInstance().getResourcePackDirectory().resolve(MIX_NAME).resolve("pack.mcmeta");
        int format = net.minecraft.SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES).major();
        try {
            if (Files.readString(meta).contains("\"pack_format\":" + format + ",")) return;
        } catch (IOException ignored) {
            // missing: build it
        }
        buildAsync();
    }

    public static void buildAsync() {
        if (building) {
            rebuildAfter = true;
            return;
        }
        building = true;
        dirty = false;
        status = "Building Frosch Mix …";
        Map<String, String> mix = new HashMap<>(FroschConfig.get().textureMix);
        int format = net.minecraft.SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES).major();
        Map<String, byte[]> restore = itemDefsToRestore(mix);
        Thread t = new Thread(() -> {
            int count = 0;

            try {
                // packs are needed for "pack:" styles: wait for a running scan
                for (int i = 0; i < 100 && scanning; i++) Thread.sleep(100);
                Path dir = Minecraft.getInstance().getResourcePackDirectory().resolve(MIX_NAME);
                deleteDir(dir);
                Files.createDirectories(dir);
                Files.writeString(dir.resolve("pack.mcmeta"),
                        "{\"pack\":{\"description\":\"§aFrosch Mix §7- built with the Frosch Mod\",\"pack_format\":" + format
                                + ",\"min_format\":" + format + ",\"max_format\":" + format + "}}",
                        StandardCharsets.UTF_8);
                try (InputStream icon = TextureMixer.class.getResourceAsStream("/assets/froschmod/icon.png")) {
                    if (icon != null) Files.write(dir.resolve("pack.png"), icon.readAllBytes());
                }
                Path assets = dir.resolve("assets/minecraft");

                for (Category c : CATEGORIES) {
                    String style = mix.get(c.id());
                    if (style == null || style.equals("vanilla")) continue;
                    style = normalize(style);
                    if (style.startsWith("orig:")) {
                        Art.Design d = Art.get(style.substring(5));
                        if (d == null) continue;
                        for (Map.Entry<String, Px> e : Art.textures(d).entrySet()) {
                            Path out = assets.resolve(e.getKey());
                            Files.createDirectories(out.getParent());
                            try (NativeImage img = toNative(e.getValue())) {
                                img.writeToFile(out);
                            }
                            String meta = Art.meta(e.getKey(), e.getValue());
                            if (meta != null) Files.writeString(assets.resolve(e.getKey() + ".mcmeta"), meta, StandardCharsets.UTF_8);
                            count++;
                        }
                    } else if (style.startsWith("pack:")) {
                        count += copyPack(c, style.substring(5), assets);
                    } else if (style.startsWith("sun:")) {
                        Path out = assets.resolve("textures/environment/celestial/sun.png");
                        Files.createDirectories(out.getParent());
                        try (NativeImage img = generatedSun(style.substring(4))) {
                            img.writeToFile(out);
                        }
                        count++;
                    } else if (style.startsWith("tint:") || style.startsWith("grad:") || style.startsWith("fx:")) {
                        count += tintVanilla(c, style, assets);
                    }
                }
                for (Map.Entry<String, byte[]> e : restore.entrySet()) {
                    Path out = assets.resolve(e.getKey());
                    Files.createDirectories(out.getParent());
                    Files.write(out, e.getValue());
                }
                final int files = count;

                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> {
                    activate(files > 0);
                    status = files == 0 ? "Everything is vanilla - Frosch Mix turned off"
                            : "Applied: " + files + " textures in Frosch Mix";
                });
            } catch (Exception e) {
                FroschClient.LOG.warn("Could not build Frosch Mix", e);
                status = "Error: " + e.getMessage() + " - try Apply again";
                dirty = true;
            } finally {
                building = false;
                if (rebuildAfter) {
                    rebuildAfter = false;
                    Minecraft.getInstance().execute(TextureMixer::buildAsync);
                }
            }
        }, "Frosch-MixBuild");
        t.setDaemon(true);
        t.start();
    }

    /**
     * Some packs swap the item definition (items/potion.json and so on) or the item model (a 3D
     * totem in models/item/totem_of_undying.json) for their own, so a Frosch original drawn for that
     * item would never be used. For those items Frosch Mix puts the game's own file back on top. Only
     * files changed by resource packs of the player are restored, and only for items the player gave
     * a Frosch original. A changed model that still uses the item's texture (a smaller totem) stays.
     */
    private static Map<String, byte[]> itemDefsToRestore(Map<String, String> mix) {
        Map<String, byte[]> out = new HashMap<>();
        Minecraft mc = Minecraft.getInstance();
        for (String style : mix.values()) {
            style = normalize(style);
            if (!style.startsWith("orig:")) continue;
            Art.Design d = Art.get(style.substring(5));
            if (d == null) continue;
            for (String path : Art.textures(d).keySet()) {
                if (!path.startsWith("textures/item/") || !path.endsWith(".png")) continue;
                String name = path.substring("textures/item/".length(), path.length() - 4);
                restoreVanilla(mc, "items/" + name + ".json", null, out);
                restoreVanilla(mc, "models/item/" + name + ".json", "item/" + name + "\"", out);
            }
        }
        return out;
    }

    /** Puts the game's own file into out when a pack of the player changed it, unless that pack's file contains keepIf. */
    private static void restoreVanilla(Minecraft mc, String path, String keepIf, Map<String, byte[]> out) {
        Identifier id = Identifier.withDefaultNamespace(path);
        Resource top = null;
        for (Resource r : mc.getResourceManager().getResourceStack(id)) {
            if (!r.sourcePackId().equals(MIX_ID)) top = r;
        }
        if (top == null || !top.sourcePackId().startsWith("file/")) return;
        IoSupplier<InputStream> in = mc.getVanillaPackResources().fullResources().getResource(PackType.CLIENT_RESOURCES, id);
        if (in == null) return;
        try {
            if (keepIf != null) {
                try (InputStream s = top.open()) {
                    if (new String(s.readAllBytes(), StandardCharsets.UTF_8).contains(keepIf)) return;
                }
            }
            try (InputStream s = in.get()) {
                out.put(path, s.readAllBytes());
            }
        } catch (IOException e) {
            FroschClient.LOG.debug("Could not read {}", path);
        }
    }

    /** A quoted model or texture ref in a model or item file, like "minecraft:item/smaller_util". */
    private static final Pattern REF = Pattern.compile("\"(?:minecraft:)?((?:item|block|entity|misc|gui)/[a-z0-9_./-]+)\"");

    /** The files of a pack; reads them itself when the packs were not scanned yet (e.g. a rebuild at start). */
    private static Set<String> packFiles(String pack) {
        Set<String> files = PACK_FILES.get(pack);
        if (files != null) return files;
        if (crewSky().containsKey(pack)) files = new TreeSet<>(crewSky().get(pack).keySet());
        else if (crew().containsKey(pack)) files = new TreeSet<>(crew().get(pack).keySet());
        else {
            try {
                files = listPack(Minecraft.getInstance().getResourcePackDirectory().resolve(pack));
            } catch (Exception e) {
                return null;
            }
        }
        if (files != null && !files.isEmpty()) PACK_FILES.put(pack, files);
        return files;
    }

    /**
     * Copies the files of one category from a pack. Models and textures they point to that only this
     * pack has (a "smaller_util" parent model of a small totem) come along under a name with the
     * category in it, so two packs with different files of the same name cannot overwrite each other.
     */
    private static int copyPack(Category c, String pack, Path assets) throws IOException {
        Set<String> files = packFiles(pack);
        if (files == null) return 0;
        ArrayDeque<String> todo = new ArrayDeque<>();
        Map<String, String> target = new HashMap<>(); // path in the pack -> path in Frosch Mix
        for (String f : files) {
            if (c.files().matcher(f).matches()) {
                todo.add(f);
                target.put(f, f);
            }
        }
        int count = 0;
        while (!todo.isEmpty()) {
            String f = todo.poll();
            byte[] data = readFromPack(pack, f);
            boolean part = !target.get(f).equals(f);
            if (data == null || !part && sameAsVanilla(f, data)) continue;
            if (f.endsWith(".json")) data = linkParts(c, files, data, todo, target);
            Path out = assets.resolve(target.get(f));
            Files.createDirectories(out.getParent());
            Files.write(out, data);
            count++;
        }
        return count;
    }

    /** Points the refs of a model or item file at the renamed copies of the pack's own parts and queues those parts. */
    private static byte[] linkParts(Category c, Set<String> files, byte[] data, ArrayDeque<String> todo, Map<String, String> target) {
        Matcher m = REF.matcher(new String(data, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String ref = m.group(1);
            int slash = ref.lastIndexOf('/') + 1;
            String copy = ref.substring(0, slash) + "frosch_" + c.id() + "_" + ref.substring(slash);
            boolean own = false;
            for (String[] kind : new String[][]{{"models/", ".json"}, {"textures/", ".png"}, {"textures/", ".png.mcmeta"}}) {
                String partPath = kind[0] + ref + kind[1];
                if (!files.contains(partPath) || c.files().matcher(partPath).matches() || vanilla(partPath) != null) continue;
                own = true;
                if (target.putIfAbsent(partPath, kind[0] + copy + kind[1]) == null) todo.add(partPath);
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(own ? "\"" + copy + "\"" : m.group()));
        }
        m.appendTail(sb);
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static int tintVanilla(Category c, String style, Path assets) {
        int[] count = {0};
        var vanilla = Minecraft.getInstance().getVanillaPackResources().fullResources();
        String root = c.preview().substring(0, c.preview().indexOf('/', "textures/".length()) + 1);
        vanilla.listResources(PackType.CLIENT_RESOURCES, "minecraft", root.substring(0, root.length() - 1), (id, sup) -> {
            String path = id.getPath();
            // shield/ holds the banner pattern masks: colored, every banner on a shield would turn that color
            if (!path.endsWith(".png") || !c.files().matcher(path).matches() || path.startsWith("textures/entity/shield/")) return;
            try (InputStream in = sup.get(); NativeImage img = NativeImage.read(in)) {
                applyColorStyle(img, style);
                Path out = assets.resolve(path);
                Files.createDirectories(out.getParent());
                img.writeToFile(out);
                count[0]++;
            } catch (IOException e) {
                FroschClient.LOG.debug("Could not color {}", path);
            }
        });
        return count[0];
    }

    /** Turns the pack "Frosch Mix" on (at the very top) or off and loads the textures again. */
    public static void activate(boolean on) {
        Minecraft mc = Minecraft.getInstance();
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();
        boolean wasOn = repo.getSelectedIds().contains(MIX_ID);
        List<String> selected = new ArrayList<>(repo.getSelectedIds());
        selected.remove(MIX_ID);
        boolean nowOn = on && repo.isAvailable(MIX_ID);
        if (nowOn) selected.add(MIX_ID);
        repo.setSelected(selected);
        // Minecraft only reloads when the pack list changes. If Frosch Mix was already on,
        // its files changed but the list did not, so reload ourselves.
        mc.options.updateResourcePacks(repo);
        if (wasOn && nowOn) mc.reloadResourcePacks();
        clearPreviews();
    }

    public static void resetAll() {
        FroschConfig.get().textureMix.clear();
        FroschConfig.save();
        dirty = false;
        activate(false);
        status = "All textures back to vanilla";
    }

    private static void deleteDir(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        try (Stream<Path> w = Files.walk(dir)) {
            for (Path p : w.sorted(Comparator.reverseOrder()).toList()) {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException e) {
                    // a locked file is simply overwritten later
                    FroschClient.LOG.debug("Could not delete {}", p);
                }
            }
        }
    }
}
