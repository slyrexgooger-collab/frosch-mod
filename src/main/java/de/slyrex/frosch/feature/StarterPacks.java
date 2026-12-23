package de.slyrex.frosch.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Hand-picked packs from Modrinth. They are never shipped inside the mod - they are downloaded
 * from their Modrinth pages into the resourcepacks folder and belong to their authors. The starter
 * packs come by themselves on the first start, all others when the player wants them.
 */
public final class StarterPacks {
    public enum Group {
        PVP("PvP", "Small changes that make fights clearer"),
        ITEMS("Items", "Glowing, moving and 3D items"),
        MENUS("Menus & text", "Inventories, hearts and the font"),
        WORLD("World", "Trees, water, lights and skies"),
        STYLE("Full styles", "Use them whole or mix single things in the Texture mixer");

        public final String title, desc;

        Group(String title, String desc) {
            this.title = title;
            this.desc = desc;
        }
    }

    /** starter: comes by itself on the first start. */
    public record Pack(String id, String slug, String title, String author, String desc, Group group, Item icon, boolean starter) {
        public ItemStack stack() {
            return Icons.of(icon);
        }

        public String url() {
            return "https://modrinth.com/resourcepack/" + slug;
        }
    }

    public static final List<Pack> PACKS = List.of(
            starter("CZrLuVQo", "low-shield-pack", "Low Shield", "Oculie", "Lowers your shield for a clear view", Group.PVP, Items.SHIELD),
            starter("YSKIEHWP", "small-totem-pop", "Small Totem Pop", "JanCantCode", "A smaller totem animation on your screen", Group.PVP, Items.TOTEM_OF_UNDYING),
            starter("BpaObV8j", "short-pvp-swords", "PvP Swords", "achrp", "Shorter swords in your hand", Group.PVP, Items.DIAMOND_SWORD),
            starter("ZmyjTSjb", "mini-items-pack", "Mini Items", "ewanhowell5195", "Half-size items in your hand", Group.PVP, Items.ENDER_PEARL),
            starter("XsLCz9bM", "almost-vanilla-potions", "Almost Vanilla Potions", "Delled", "Every potion type looks different", Group.PVP, Items.SPLASH_POTION),
            pack("RRxvWKNC", "low-on-fire", "Low On Fire", "Haikis", "Less fire on your screen when you burn", Group.PVP, Items.FLINT_AND_STEEL),
            pack("VYrNveoF", "no-explosion-particles", "No Explosion Particles", "MasterofDeath", "See through the smoke of crystals and TNT", Group.PVP, Items.TNT),
            pack("jgv5LTWT", "reduced-particles", "Reduced Particles", "CapTommy", "Fewer particles in fights", Group.PVP, Items.GUNPOWDER),
            pack("pEFVyTpN", "low-mace", "Low Mace", "Remeshko", "The mace takes less of your screen", Group.PVP, Items.MACE),
            pack("akF2aZYV", "cobweb-outline", "Cobweb Outline", "GAMER_TIGE99", "Cobwebs with a clear frame", Group.PVP, Items.COBWEB),
            pack("iQRsGaVM", "no-pumpkin-blur", "No Pumpkin Blur", "Creanter", "Wear a pumpkin and still see everything", Group.PVP, Items.CARVED_PUMPKIN),
            pack("xF16hku7", "smp-basics", "SMP Basics", "CapTommy", "Small, tidy items for survival fights", Group.PVP, Items.GOLDEN_APPLE),
            pack("Q2JYZUmr", "dungeons-crit-sound", "Dungeons Crit Sound", "SylveHart", "Crits sound like in Minecraft Dungeons", Group.PVP, Items.NOTE_BLOCK),

            starter("6udpuGCH", "even-better-enchants", "Even Better Enchants", "mythitorium", "Every enchanted book looks different", Group.ITEMS, Items.ENCHANTED_BOOK),
            starter("tPtjib62", "visual-armor-trims", "Visual Armor Trims", "thanos", "See armor trims in your inventory", Group.ITEMS, Items.NETHERITE_CHESTPLATE),
            starter("sNfe5Lxl", "fresh-weapons-and-tools", "Fresh Weapons & Tools", "BlueHDGaming", "Detailed weapons and tools", Group.ITEMS, Items.DIAMOND_AXE),
            starter("o962rBDR", "eating-animation-resourcepack", "Eating Animation", "ThatCuteOne", "Food and potions move while you eat and drink", Group.ITEMS, Items.COOKED_BEEF),
            pack("A32gwfe8", "glowing-glints", "Enchantment Outlines", "tixul", "Enchanted items get a glowing outline", Group.ITEMS, Items.ENCHANTED_BOOK),
            pack("m3tqASqD", "enchantment-glows", "Enchantment Glows", "Sinnelar", "Enchantments glow in their own color", Group.ITEMS, Items.EXPERIENCE_BOTTLE),
            pack("uBBepXuH", "animated-items", "Animated Items", "palettemc", "Many items move a little", Group.ITEMS, Items.CLOCK),
            pack("pUsTu0Hi", "tools-and-utils", "Weskerson's 3D Items", "weskerson", "Tools and items as 3D models", Group.ITEMS, Items.SPYGLASS),
            pack("LGnScTVE", "glowing-3d-totem", "Glowing 3D Totem", "tixul", "A 3D totem with glowing eyes", Group.ITEMS, Items.TOTEM_OF_UNDYING),
            pack("PivlO0XW", "teddy", "Teddy Totems", "nino", "Your totem is a teddy bear", Group.ITEMS, Items.WOOL.pick(DyeColor.BROWN)),
            pack("603Xdxiy", "3dendcrystal", "3D End Crystal", "banana_monkey123", "The end crystal item in 3D", Group.ITEMS, Items.END_CRYSTAL),
            pack("nywbZI8D", "animated-3d-end-crystals", "Animated 3D End Crystals", "4RER", "A 3D end crystal that turns in your hand", Group.ITEMS, Items.END_CRYSTAL),
            pack("NkeCwvex", "elytra-fairy-wings", "Elytra Fairy Wings", "Avrok", "Fairy wings in many colors", Group.ITEMS, Items.ELYTRA),

            starter("6SLU7tS5", "default-dark-mode", "Default Dark Mode", "nebulr", "Dark menus and inventories", Group.MENUS, Items.CONCRETE.pick(DyeColor.BLACK)),
            pack("BaY1UdGV", "unique-dark", "Unique Dark", "amongstreality", "A new dark design for every menu", Group.MENUS, Items.BLACKSTONE),
            pack("lewweaHO", "recolourful-containers-gui", "Recolourful Containers", "Vi_Tul", "Every container gets its own colors", Group.MENUS, Items.CHEST),
            pack("sdu8xEBa", "fresh-hearts", "Fresh Hearts", "navzary", "New hearts for your health bar", Group.MENUS, Items.HEART_OF_THE_SEA),
            pack("NITh4Uod", "clearer-slot-highlight", "Clearer Slot Highlight", "blockerlocker", "See which slot your mouse is on", Group.MENUS, Items.ITEM_FRAME),
            pack("FA4ebMMU", "qraftys-capitalized-font", "Capitalized Font", "qrafty", "All text in small capital letters", Group.MENUS, Items.NAME_TAG),

            starter("uvpymuxq", "better-leaves", "Better Leaves", "Motschen", "Bushy, fuller leaves", Group.WORLD, Items.OAK_LEAVES),
            starter("dspVZXKP", "fast-better-grass", "Fast Better Grass", "Fabulously Optimized", "Grass on the sides of blocks", Group.WORLD, Items.GRASS_BLOCK),
            pack("XlqZTP4W", "round-trees", "Round Trees", "Motschen", "Tree trunks that are really round", Group.WORLD, Items.OAK_LOG),
            pack("PGGrfcvL", "better-lanterns", "Better Lanterns", "Nico4play", "Finer lanterns with chains", Group.WORLD, Items.LANTERN),
            pack("mxJcvjho", "crystal-clear-water", "Crystal Clear Water", "Sh1de", "See the ground through the water", Group.WORLD, Items.WATER_BUCKET),
            pack("ivUZsvzp", "better-flame-particles", "Better Flame Particles", "Tschipcraft", "Torches and fire with moving flames", Group.WORLD, Items.TORCH),
            pack("5aPp18Lx", "3d-default", "3D Default", "GeForceLegend", "Vanilla blocks with real depth", Group.WORLD, Items.CRAFTING_TABLE),
            pack("2YyNMled", "dramatic-skys", "Dramatic Skys", "thebaum64", "Realistic clouds, day and night", Group.WORLD, Items.SUNFLOWER),
            pack("li4z04oR", "lads-skybox", "Nebulous Nights", "Magpyka", "A colorful galaxy at night", Group.WORLD, Items.AMETHYST_SHARD),

            starter("w0TnApzs", "faithful-32x", "Faithful 32x", "Faithful Resource Pack", "The vanilla look in double resolution", Group.STYLE, Items.ITEM_FRAME),
            starter("rox3U8B6", "bare-bones", "Bare Bones", "RobotPants", "Minecraft in the style of the trailers", Group.STYLE, Items.BONE),
            starter("I1HDemew", "spunky-pvp-texture-pack", "Spunky PvP", "spunkyinsaan", "Animated PvP textures", Group.STYLE, Items.NETHERITE_SWORD),
            pack("r4GILswZ", "faithful-64x", "Faithful 64x", "Faithful Resource Pack", "The vanilla look, four times as sharp", Group.STYLE, Items.PAINTING),
            pack("orfTV6nk", "default-hd-128x", "Default HD 128x", "thebaum64", "The vanilla look in very high resolution", Group.STYLE, Items.DIAMOND_BLOCK),
            pack("4YkvO5Rp", "whimscape", "Whimscape", "kavast", "A cozy fairy tale world", Group.STYLE, Items.PINK_TULIP),
            pack("LSmohupN", "ashen", "Ashen", "Aim_Boot", "Dark, calm and medieval", Group.STYLE, Items.DEEPSLATE),
            pack("BFzJ6aQL", "golden-days", "Golden Days", "PoeticRainbow", "The look of the very first versions", Group.STYLE, Items.GOLD_BLOCK),
            pack("Q9KwAZ06", "resprited", "Resprited", "Infernalizard", "The old look, drawn again", Group.STYLE, Items.BRICKS),
            pack("r1IbSpu7", "dripped-pvp", "Dripped PvP", "CapTommy", "PvP textures with style", Group.STYLE, Items.NETHERITE_HELMET),
            pack("eEFgAnQ5", "white-pvp-texturpack", "White PvP", "kaesitius", "Fights in white and silver", Group.STYLE, Items.CONCRETE.pick(DyeColor.WHITE)),
            pack("kYum4T1S", "pink-dreams", "Pink Dreams", "CapTommy", "PvP textures all in pink", Group.STYLE, Items.DYE.pick(DyeColor.PINK)),
            pack("VEwj4zYu", "rgb-pvp", "RGB PvP", "CapTommy", "Crystals and obsidian in moving colors", Group.STYLE, Items.DYE.pick(DyeColor.RED)),
            pack("iQx2ijVe", "pvp-for-cuties", "PvP for Cuties", "ThatCuteOne", "Cute PvP textures", Group.STYLE, Items.WOOL.pick(DyeColor.PINK))
    );

    private static Pack starter(String id, String slug, String title, String author, String desc, Group group, Item icon) {
        return new Pack(id, slug, title, author, desc, group, icon, true);
    }

    private static Pack pack(String id, String slug, String title, String author, String desc, Group group, Item icon) {
        return new Pack(id, slug, title, author, desc, group, icon, false);
    }

    public static final class Status {
        public volatile String text = "";
        public volatile double progress = -1;
        public volatile boolean busy;
        public volatile boolean failed;
    }

    private static final Map<String, Status> STATUS = new ConcurrentHashMap<>();
    private static final Set<String> QUEUED = ConcurrentHashMap.newKeySet();
    /** Downloaded files Minecraft has not scanned yet. */
    private static final Set<String> UNSCANNED = ConcurrentHashMap.newKeySet();
    private static final Map<String, Seen> SEEN = new ConcurrentHashMap<>();

    /** Whether a file was there, and when that was checked. */
    private record Seen(boolean there, long at) {
    }
    private static final Set<String> ENABLE_AFTER = ConcurrentHashMap.newKeySet();
    private static final Map<String, Identifier> ICONS = new ConcurrentHashMap<>();
    private static final Set<String> ICON_TRIED = ConcurrentHashMap.newKeySet();
    private static final AtomicInteger DOWNLOADED = new AtomicInteger();
    /** What to do when everything is downloaded. */
    private static final List<Runnable> AFTER = new ArrayList<>();
    private static volatile String current = "";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Frosch-StarterPacks");
        t.setDaemon(true);
        return t;
    });
    /** Apart from the downloads, so that pictures do not wait for a big pack. */
    private static final ExecutorService ICON_READER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Frosch-PackIcons");
        t.setDaemon(true);
        return t;
    });

    private StarterPacks() {
    }

    public static Pack byId(String id) {
        for (Pack p : PACKS) if (p.id().equals(id)) return p;
        return null;
    }

    public static Status status(Pack p) {
        return STATUS.computeIfAbsent(p.id(), k -> new Status());
    }

    /** File name in the resourcepacks folder, or null if the pack is not there. */
    public static String file(Pack p) {
        String f = FroschConfig.get().starterFiles.get(p.id());
        if (f == null) return null;
        // the menu asks every frame: remember the answer for a second instead of asking the disk
        long now = System.currentTimeMillis();
        Seen seen = SEEN.get(f);
        if (seen == null || now - seen.at > 1000) {
            SEEN.put(f, seen = new Seen(Files.exists(Minecraft.getInstance().getResourcePackDirectory().resolve(f)), now));
        }
        return seen.there ? f : null;
    }

    public static boolean installed(Pack p) {
        return file(p) != null;
    }

    /**
     * True if the pack is in the folder but Minecraft cannot read its pack.mcmeta (for example
     * after a broken update by its author). Minecraft then lists it with an unknown version, and
     * the mod never turns it on. Packs that are only marked as made for an older version still
     * work and are fine. Files that were just downloaded count only after the next pack scan.
     */
    public static boolean unusable(Pack p) {
        String f = file(p);
        if (f == null || UNSCANNED.contains(f)) return false;
        net.minecraft.server.packs.repository.Pack pack = Minecraft.getInstance().getResourcePackRepository().getPack(ResourcePacks.id(f));
        return pack == null || pack.getCompatibility() == PackCompatibility.UNKNOWN;
    }

    /** Starter packs that are not there. */
    public static int missing() {
        int n = 0;
        for (Pack p : PACKS) if (p.starter() && !installed(p)) n++;
        return n;
    }

    public static int installedCount() {
        int n = 0;
        for (Pack p : PACKS) if (installed(p)) n++;
        return n;
    }

    public static boolean busy() {
        return !QUEUED.isEmpty();
    }

    /** "Installing Faithful 32x · 45 %" or "". */
    public static String activity() {
        if (QUEUED.isEmpty()) return "";
        Pack p = byId(current);
        if (p == null) return "Preparing packs …";
        Status s = status(p);
        return "Installing " + p.title() + (s.progress >= 0 ? " · " + Math.round(s.progress * 100) + " %" : " …");
    }

    public static double activityProgress() {
        Pack p = byId(current);
        return p == null ? -1 : status(p).progress;
    }

    /** The pack from the list this file belongs to, or null. */
    public static Pack forFile(String fileName) {
        for (Map.Entry<String, String> e : FroschConfig.get().starterFiles.entrySet()) {
            if (e.getValue().equals(fileName)) return byId(e.getKey());
        }
        return null;
    }

    // ---------- installing ----------

    /** First start: download every starter pack that was never installed before. */
    public static void autoInstall() {
        FroschConfig c = FroschConfig.get();
        if (!c.starterAutoInstall) return;
        for (Pack p : PACKS) {
            if (p.starter() && !c.starterTried.contains(p.id()) && !installed(p)) install(p, false);
        }
    }

    /** Downloads the starter packs that are missing. */
    public static void installAll() {
        for (Pack p : PACKS) if (p.starter() && !installed(p)) install(p, false);
    }

    public static void install(Pack p, boolean enableAfter) {
        if (installed(p)) return;
        if (enableAfter) ENABLE_AFTER.add(p.id());
        if (!QUEUED.add(p.id())) return;
        Status s = status(p);
        s.text = "Waiting …";
        s.progress = -1;
        s.busy = true;
        s.failed = false;
        WORKER.submit(() -> run(p, s));
    }

    private static void run(Pack p, Status s) {
        Minecraft mc = Minecraft.getInstance();
        current = p.id();
        try {
            s.text = "Checking …";
            Modrinth.FileInfo f = Modrinth.bestFile(p.id());
            if (f == null) throw new IOException("no pack file found");
            Path dir = mc.getResourcePackDirectory();
            Files.createDirectories(dir);
            String name = findExisting(dir, f);
            if (name == null) {
                name = freeName(dir, Modrinth.safeName(p.title()) + ".zip");
                s.text = "Downloading …";
                s.progress = 0;
                Modrinth.download(f, dir.resolve(name), v -> s.progress = v);
                DOWNLOADED.incrementAndGet();
            }
            final String fileName = name;
            UNSCANNED.add(fileName);
            SEEN.remove(fileName);
            mc.execute(() -> {
                FroschConfig c = FroschConfig.get();
                c.starterFiles.put(p.id(), fileName);
                if (!c.starterTried.contains(p.id())) c.starterTried.add(p.id());
                FroschConfig.save();
            });
            s.text = "Ready";
            s.failed = false;
        } catch (Exception e) {
            s.text = "Failed - try again";
            s.failed = true;
            FroschClient.LOG.warn("Starter pack {} could not be installed: {}", p.title(), e.toString());
        } finally {
            s.busy = false;
            s.progress = -1;
            QUEUED.remove(p.id());
            if (QUEUED.isEmpty()) mc.execute(StarterPacks::queueDone);
        }
    }

    /** Uses a pack that is already in the folder (same size and checksum) instead of downloading it again. */
    private static String findExisting(Path dir, Modrinth.FileInfo f) {
        if (f.size() <= 0 || f.sha1().isEmpty()) return null;
        try (Stream<Path> files = Files.list(dir)) {
            for (Path p : files.toList()) {
                if (!Files.isRegularFile(p) || !p.toString().toLowerCase(Locale.ROOT).endsWith(".zip")) continue;
                if (Files.size(p) != f.size()) continue;
                if (Modrinth.sha1(p).equalsIgnoreCase(f.sha1())) return p.getFileName().toString();
            }
        } catch (IOException ignored) {
            // just download it
        }
        return null;
    }

    private static String freeName(Path dir, String name) {
        if (!Files.exists(dir.resolve(name))) return name;
        String base = name.substring(0, name.length() - 4);
        for (int i = 2; i < 100; i++) {
            String n = base + " (" + i + ").zip";
            if (!Files.exists(dir.resolve(n))) return n;
        }
        return base + " " + System.currentTimeMillis() + ".zip";
    }

    /** Runs on the main thread when all downloads are finished. */
    private static void queueDone() {
        current = "";
        int downloaded = DOWNLOADED.getAndSet(0);
        // let Minecraft look at the new files now, so packs it cannot load are known
        Minecraft.getInstance().getResourcePackRepository().reload();
        UNSCANNED.clear();
        for (Pack p : PACKS) {
            if (!unusable(p)) continue;
            Status s = status(p);
            s.text = "Broken pack";
            s.failed = true;
            FroschClient.LOG.warn("Starter pack {} is installed, but Minecraft cannot read its pack.mcmeta", p.title());
        }
        TextureMixer.scanAsync();
        List<String> on = new ArrayList<>();
        for (String id : List.copyOf(ENABLE_AFTER)) {
            Pack p = byId(id);
            if (p != null && installed(p) && !unusable(p)) on.add(file(p));
        }
        ENABLE_AFTER.clear();
        if (!on.isEmpty()) ResourcePacks.set(on, List.of());
        List<Runnable> next = List.copyOf(AFTER);
        AFTER.clear();
        next.forEach(Runnable::run);
        if (downloaded > 0) {
            Toasts.show(downloaded == 1 ? "Texture pack ready" : downloaded + " texture packs ready", "Turn them on in the Frosch menu or mix them", Icons.of(Items.PAINTING));
        }
    }

    /** Runs once on the main thread when all downloads are finished. */
    public static void then(Runnable action) {
        AFTER.add(action);
    }

    // ---------- what they change, icons and numbers from Modrinth ----------

    private static final Map<String, Set<String>> PARTS = new HashMap<>();

    static {
        // made from the packs with a tool: id, then the things of the Texture mixer it has textures for
        try (InputStream in = StarterPacks.class.getResourceAsStream("/assets/froschmod/packs.txt")) {
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                String[] p = line.split(" ");
                PARTS.put(p[0], Set.of(p));
            }
        } catch (IOException | RuntimeException e) {
            FroschClient.LOG.warn("Could not read the list of pack parts", e);
        }
    }

    /** Does the pack have a texture for this thing of the Texture mixer? */
    public static boolean has(Pack p, String category) {
        return PARTS.getOrDefault(p.id(), Set.of()).contains(category);
    }

    private record Info(String icon, long downloads) {
    }

    private static final Map<String, Info> INFO = new ConcurrentHashMap<>();
    private static boolean asked;

    /** Downloads on Modrinth, or -1 while they are not known. Asks Modrinth once, for all packs together. */
    public static long downloads(Pack p) {
        if (!asked) {
            asked = true;
            ICON_READER.submit(() -> {
                try {
                    String ids = PACKS.stream().map(k -> "\"" + k.id() + "\"").collect(Collectors.joining(",", "[", "]"));
                    for (JsonElement e : Modrinth.getJson(Modrinth.API + "/projects?ids=" + Modrinth.enc(ids)).getAsJsonArray()) {
                        JsonObject o = e.getAsJsonObject();
                        INFO.put(Modrinth.str(o, "id"), new Info(Modrinth.str(o, "raw_icon_url"), o.get("downloads").getAsLong()));
                    }
                } catch (Exception e) {
                    FroschClient.LOG.debug("No numbers from Modrinth: {}", e.toString());
                }
            });
        }
        Info i = INFO.get(p.id());
        return i == null ? -1 : i.downloads();
    }

    /** The picture of the pack: its own pack.png once it is installed, before that the one on Modrinth. */
    public static Identifier icon(Pack p) {
        Identifier id = ICONS.get(p.id());
        if (id != null) return id;
        String f = file(p);
        Identifier tex = FroschClient.id("starter/" + p.id().toLowerCase(Locale.ROOT));
        if (f == null) {
            downloads(p);
            Info i = INFO.get(p.id());
            if (i != null && ICON_TRIED.add(p.id())) Modrinth.loadIcon(i.icon(), tex, done -> ICONS.put(p.id(), done));
            return null;
        }
        if (!ICON_TRIED.add(f)) return null;
        Path zip = Minecraft.getInstance().getResourcePackDirectory().resolve(f);
        ICON_READER.submit(() -> {
            try (ZipFile z = new ZipFile(zip.toFile())) {
                ZipEntry e = z.getEntry("pack.png");
                if (e == null || e.getSize() > 4L * 1024 * 1024) return;
                try (InputStream in = z.getInputStream(e)) {
                    Modrinth.registerPng(in.readAllBytes(), tex, done -> ICONS.put(p.id(), done));
                }
            } catch (Exception ignored) {
                // no icon then
            }
        });
        return null;
    }
}
