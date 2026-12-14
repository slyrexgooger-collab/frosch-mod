package de.ringsmp.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import de.ringsmp.frosch.FroschClient;
import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Textur-Mixer: pro Kategorie (Endkristall, Schwerter, Totem, ...) eine Quelle wählen -
 * Vanilla, eine Frosch-Färbung, der Frosch-Totem oder eines deiner installierten Resource-Packs.
 * Daraus wird lokal das Pack "Frosch Mix" gebaut und aktiviert. Es werden keine fremden
 * Dateien mitgeliefert: alles entsteht auf deinem PC aus deinen eigenen Packs bzw. dem Spiel.
 */
public final class TextureMixer {
    public static final String MIX_NAME = "Frosch Mix";
    public static final String MIX_ID = "file/" + MIX_NAME;

    public record Category(String id, String group, String name, Item icon, String preview, Pattern files) {
        public ItemStack stack() {
            return new ItemStack(icon);
        }
    }

    public record Style(String id, String name, String badge) {
    }

    public static final List<Category> CATEGORIES = new ArrayList<>();
    /** Frosch-Färbungen: Name -> Farbe */
    public static final Map<String, Integer> TINTS = new LinkedHashMap<>();
    /** Two-color gradients: name -> {dark, light} */
    public static final Map<String, int[]> GRADIENTS = new LinkedHashMap<>();
    /** Generated suns: name -> shape */
    public static final Map<String, String> SUNS = new LinkedHashMap<>();

    static {
        cat("end_crystal", "Crystal PvP", "End crystal", Items.END_CRYSTAL, "textures/entity/end_crystal/end_crystal.png",
                "textures/entity/end_crystal/.*");
        cat("obsidian", "Crystal PvP", "Obsidian", Items.OBSIDIAN, "textures/block/obsidian.png",
                "textures/block/(crying_)?obsidian\\.png.*");
        cat("respawn_anchor", "Crystal PvP", "Respawn anchor", Items.RESPAWN_ANCHOR, "textures/block/respawn_anchor_top.png",
                "textures/block/respawn_anchor.*");
        cat("glowstone", "Crystal PvP", "Glowstone", Items.GLOWSTONE, "textures/block/glowstone.png",
                "textures/block/glowstone\\.png.*");
        cat("sword", "Weapons & tools", "Swords", Items.NETHERITE_SWORD, "textures/item/netherite_sword.png",
                itemFiles("[a-z_]*_sword"));
        cat("axe", "Weapons & tools", "Axes", Items.NETHERITE_AXE, "textures/item/netherite_axe.png",
                itemFiles("[a-z_]*_axe"));
        cat("pickaxe", "Weapons & tools", "Pickaxes", Items.NETHERITE_PICKAXE, "textures/item/netherite_pickaxe.png",
                itemFiles("[a-z_]*_pickaxe"));
        cat("shovel", "Weapons & tools", "Shovels", Items.NETHERITE_SHOVEL, "textures/item/netherite_shovel.png",
                itemFiles("[a-z_]*_shovel"));
        cat("mace", "Weapons & tools", "Mace", Items.MACE, "textures/item/mace.png",
                itemFiles("mace|wind_charge|breeze_rod"));
        cat("bow", "Weapons & tools", "Bow & arrows", Items.BOW, "textures/item/bow.png",
                "(textures/item/(bow|crossbow|arrow|spectral_arrow|tipped_arrow)[a-z_0-9]*\\.png.*|models/item/(bow|crossbow)[a-z_0-9]*\\.json|items/(bow|crossbow)\\.json|textures/entity/projectiles/.*)");
        cat("armor_items", "Armor", "Armor (items)", Items.NETHERITE_CHESTPLATE, "textures/item/netherite_chestplate.png",
                itemFiles("[a-z_]*_(helmet|chestplate|leggings|boots)"));
        cat("armor_worn", "Armor", "Armor (worn)", Items.DIAMOND_CHESTPLATE, "textures/entity/equipment/humanoid/diamond.png",
                "textures/entity/equipment/humanoid(_leggings)?/.*");
        cat("shield", "Armor", "Shield", Items.SHIELD, "textures/entity/shield_base_nopattern.png",
                "textures/entity/shield_base(_nopattern)?\\.png.*");
        cat("elytra", "Armor", "Elytra", Items.ELYTRA, "textures/entity/equipment/wings/elytra.png",
                "textures/entity/equipment/wings/elytra\\.png.*");
        cat("totem", "Healing & items", "Totem", Items.TOTEM_OF_UNDYING, "textures/item/totem_of_undying.png",
                itemFiles("totem_of_undying"));
        cat("gapple", "Healing & items", "Golden apples", Items.GOLDEN_APPLE, "textures/item/golden_apple.png",
                itemFiles("(enchanted_)?golden_apple"));
        cat("pearl", "Healing & items", "Ender pearls", Items.ENDER_PEARL, "textures/item/ender_pearl.png",
                itemFiles("ender_pearl"));
        cat("potion", "Healing & items", "Potions", Items.SPLASH_POTION, "textures/item/splash_potion.png",
                "(textures/item/(potion|splash_potion|lingering_potion|potion_overlay)\\.png.*)");
        cat("fire", "World", "Fire", Items.FLINT_AND_STEEL, "textures/block/fire_0.png",
                "textures/block/(soul_)?fire_[01]\\.png.*");
        cat("deepslate", "World", "Deepslate", Items.DEEPSLATE, "textures/block/deepslate.png",
                "textures/block/(cobbled_deepslate|polished_deepslate|chiseled_deepslate|deepslate(_bricks|_tiles|_top)?|cracked_deepslate_(bricks|tiles))\\.png.*");
        cat("cobweb", "World", "Cobweb", Items.COBWEB, "textures/block/cobweb.png",
                "textures/block/cobweb\\.png.*");
        cat("sun_moon", "Sky", "Sun & moon", Items.SUNFLOWER, "textures/environment/celestial/sun.png",
                "textures/environment/celestial/.*");
        cat("clouds", "Sky", "Clouds", Items.WHITE_WOOL, "textures/environment/clouds.png",
                "textures/environment/clouds\\.png.*");
        cat("weather", "Sky", "Rain & snow", Items.WATER_BUCKET, "textures/environment/rain.png",
                "textures/environment/(rain|snow)\\.png.*");
        cat("end_sky", "Sky", "End sky", Items.END_STONE, "textures/environment/end_sky.png",
                "textures/environment/end_sky\\.png.*");
        cat("hotbar", "Interface", "Hotbar", Items.COMPASS, "textures/gui/sprites/hud/hotbar.png",
                "textures/gui/sprites/hud/hotbar(_selection|_offhand_left|_offhand_right)?\\.png.*");
        cat("inventory", "Interface", "Inventory", Items.CHEST, "textures/gui/container/inventory.png",
                "textures/gui/container/inventory\\.png.*");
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
    // Installierte Packs scannen
    // =====================================================================

    /** Packname -> Dateien unter assets/minecraft/ */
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
                                FroschClient.LOG.debug("Pack nicht lesbar: {}", name);
                            }
                        }
                    }
                }
                computeSignatures();
                status = PACK_FILES.size() + " packs found";
            } catch (Exception e) {
                status = "Error while searching";
            } finally {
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

    /** Alle Stile, die für eine Kategorie möglich sind. */
    public static List<Style> styles(Category c) {
        List<Style> list = new ArrayList<>();
        list.add(new Style("vanilla", "Vanilla", "Minecraft"));
        if (c.id().equals("totem")) list.add(new Style("frog", "Frog totem", "Frosch"));
        for (Map.Entry<String, Integer> e : TINTS.entrySet()) {
            list.add(new Style("tint:" + Integer.toHexString(e.getValue()), e.getKey(), "Frosch"));
        }
        for (Map.Entry<String, int[]> e : GRADIENTS.entrySet()) {
            list.add(new Style("grad:" + Integer.toHexString(e.getValue()[0]) + ":" + Integer.toHexString(e.getValue()[1]), e.getKey(), "Frosch"));
        }
        for (Map.Entry<String, String> fx : EFFECTS.entrySet()) {
            for (Map.Entry<String, int[]> e : GRADIENTS.entrySet()) {
                list.add(new Style("fx:" + fx.getKey() + ":" + Integer.toHexString(e.getValue()[0]) + ":" + Integer.toHexString(e.getValue()[1]),
                        fx.getValue() + " " + e.getKey(), "Slyrex"));
            }
        }
        if (c.id().equals("sun_moon")) {
            for (Map.Entry<String, String> e : SUNS.entrySet()) list.add(new Style("sun:" + e.getValue(), e.getKey(), "Frosch"));
        }
        List<String> packs = new ArrayList<>(PACK_FILES.keySet());
        packs.sort(Comparator.comparing(s -> s.toLowerCase(Locale.ROOT)));
        Set<String> seen = new java.util.HashSet<>();
        for (String pack : packs) {
            String sig = SIGNATURES.get(pack + "|" + c.id());
            // hide packs that change nothing here or look exactly like a pack already listed
            if (sig == null || sig.isEmpty() || !seen.add(sig)) continue;
            list.add(new Style("pack:" + pack, stripZip(pack), StarterPacks.forFile(pack) != null ? "Starter" : "Your pack"));
        }
        return list;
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

    public static int packCount() {
        return PACK_FILES.size();
    }

    private static String stripZip(String s) {
        return s.toLowerCase(Locale.ROOT).endsWith(".zip") ? s.substring(0, s.length() - 4) : s;
    }

    public static String selected(Category c) {
        return FroschConfig.get().textureMix.getOrDefault(c.id(), "vanilla");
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
    // Bilder lesen / färben
    // =====================================================================

    private static IoSupplier<InputStream> vanilla(String path) {
        return Minecraft.getInstance().getVanillaPackResources()
                .getResource(PackType.CLIENT_RESOURCES, Identifier.withDefaultNamespace(path));
    }

    private static byte[] readFromPack(String pack, String path) throws IOException {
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

    /** Färbt ein Bild: Helligkeit bleibt, Farbe wird ersetzt. */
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

    private static final String[] FROG_TOTEM = {
            "................",
            ".....GG..GG.....",
            "....GWBGGWBG....",
            "....GGGGGGGG....",
            "...GGGGGGGGGG...",
            "...GDDDDDDDDG...",
            "...GGGGGGGGGG...",
            "..GGLLLLLLLLGG..",
            ".GG.GLLLLLLG.GG.",
            ".G..GLLLLLLG..G.",
            "....GLLLLLLG....",
            "....GGGGGGGG....",
            "....GG....GG....",
            "...GGG....GGG...",
            "................",
            "................",
    };

    public static NativeImage frogTotem() {
        NativeImage img = new NativeImage(16, 16, true);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = switch (FROG_TOTEM[y].charAt(x)) {
                    case 'G' -> 0xFF3DDC84;
                    case 'D' -> 0xFF1E8C4E;
                    case 'L' -> 0xFFB8F5C8;
                    case 'W' -> 0xFFFFFFFF;
                    case 'B' -> 0xFF0B1A10;
                    default -> 0x00000000;
                };
                img.setPixel(x, y, c);
            }
        }
        return img;
    }

    /** Liest das Vorschaubild für Stil + Kategorie, oder null. */
    private static NativeImage previewImage(Category c, String style) throws IOException {
        if (style.equals("frog")) return frogTotem();
        if (style.startsWith("sun:")) return generatedSun(style.substring(4));
        if (style.startsWith("pack:")) {
            byte[] data = readFromPack(style.substring(5), c.preview());
            if (data == null) {
                // irgendein passendes Bild aus dem Pack
                Set<String> files = PACK_FILES.get(style.substring(5));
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

    public record Preview(Identifier id, int w, int h) {
    }

    private static final Map<String, Preview> PREVIEWS = new HashMap<>();

    /** Vorschau als GUI-Textur (wird zwischengespeichert). */
    public static Preview preview(Category c, String style) {
        String key = c.id() + "|" + style;
        if (PREVIEWS.containsKey(key)) return PREVIEWS.get(key);
        Preview result = null;
        try {
            NativeImage img = previewImage(c, style);
            if (img != null) {
                int w = img.getWidth();
                int h = Math.min(img.getHeight(), w); // animierte Texturen: erstes Bild
                Identifier id = FroschClient.id("preview/" + Integer.toHexString(key.hashCode() & 0x7fffffff));
                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "frosch-preview", img));
                result = new Preview(id, w, h == 0 ? w : h);
            }
        } catch (Exception e) {
            FroschClient.LOG.debug("Keine Vorschau für {}", key);
        }
        PREVIEWS.put(key, result);
        return result;
    }

    public static void clearPreviews() {
        for (Preview p : PREVIEWS.values()) {
            if (p != null) Minecraft.getInstance().getTextureManager().release(p.id());
        }
        PREVIEWS.clear();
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
                    if (style.equals("frog")) {
                        Path out = assets.resolve("textures/item/totem_of_undying.png");
                        Files.createDirectories(out.getParent());
                        try (NativeImage img = frogTotem()) {
                            img.writeToFile(out);
                        }
                        count++;
                    } else if (style.startsWith("pack:")) {
                        String pack = style.substring(5);
                        Set<String> files = PACK_FILES.get(pack);
                        if (files == null) continue;
                        for (String f : files) {
                            if (!c.files().matcher(f).matches()) continue;
                            byte[] data = readFromPack(pack, f);
                            if (data == null || sameAsVanilla(f, data)) continue;
                            Path out = assets.resolve(f);
                            Files.createDirectories(out.getParent());
                            Files.write(out, data);
                            count++;
                        }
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
                final int files = count;

                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> {
                    activate(files > 0);
                    status = files == 0 ? "Everything is vanilla - Frosch Mix turned off"
                            : "Applied: " + files + " textures in Frosch Mix";
                });
            } catch (Exception e) {
                FroschClient.LOG.warn("Frosch Mix konnte nicht gebaut werden", e);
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

    private static int tintVanilla(Category c, String style, Path assets) {
        int[] count = {0};
        var vanilla = Minecraft.getInstance().getVanillaPackResources();
        String root = c.preview().substring(0, c.preview().indexOf('/', "textures/".length()) + 1);
        vanilla.listResources(PackType.CLIENT_RESOURCES, "minecraft", root.substring(0, root.length() - 1), (id, sup) -> {
            String path = id.getPath();
            if (!path.endsWith(".png") || !c.files().matcher(path).matches()) return;
            try (InputStream in = sup.get(); NativeImage img = NativeImage.read(in)) {
                applyColorStyle(img, style);
                Path out = assets.resolve(path);
                Files.createDirectories(out.getParent());
                img.writeToFile(out);
                count[0]++;
            } catch (IOException e) {
                FroschClient.LOG.debug("Konnte {} nicht färben", path);
            }
        });
        return count[0];
    }

    /** Schaltet das Pack "Frosch Mix" an (ganz oben) oder aus und lädt die Texturen neu. */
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
                    FroschClient.LOG.debug("Konnte {} nicht löschen", p);
                }
            }
        }
    }
}
