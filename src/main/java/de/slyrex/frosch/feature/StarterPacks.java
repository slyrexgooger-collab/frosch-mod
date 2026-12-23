package de.slyrex.frosch.feature;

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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The Frosch starter packs: a hand-picked set of popular packs. They are never
 * shipped inside the mod - they are downloaded from their Modrinth pages into the
 * resourcepacks folder (once, on the first start) and belong to their authors.
 */
public final class StarterPacks {
    public enum Group {
        PVP("PvP", "Small changes that make fights clearer"),
        CLEAN("Clean look", "A tidy, modern look for the whole game"),
        STYLE("Texture styles", "Use them whole or mix single items in the Texture mixer");

        public final String title, desc;

        Group(String title, String desc) {
            this.title = title;
            this.desc = desc;
        }
    }

    public record Pack(String id, String slug, String title, String author, String desc, Group group, Item icon) {
        public ItemStack stack() {
            return Icons.of(icon);
        }

        public String url() {
            return "https://modrinth.com/resourcepack/" + slug;
        }
    }

    public record Preset(String id, String name, String desc, Item icon, List<String> packs) {
        public ItemStack stack() {
            return Icons.of(icon);
        }
    }

    public static final List<Pack> PACKS = List.of(
            new Pack("CZrLuVQo", "low-shield-pack", "Low Shield", "Oculie", "Lowers your shield for a clear view", Group.PVP, Items.SHIELD),
            new Pack("YSKIEHWP", "small-totem-pop", "Small Totem Pop", "JanCantCode", "A smaller totem animation on your screen", Group.PVP, Items.TOTEM_OF_UNDYING),
            new Pack("BpaObV8j", "short-pvp-swords", "PvP Swords", "achrp", "Shorter swords in your hand", Group.PVP, Items.DIAMOND_SWORD),
            new Pack("ZmyjTSjb", "mini-items-pack", "Mini Items", "ewanhowell5195", "Half-size items in your hand", Group.PVP, Items.ENDER_PEARL),
            new Pack("XsLCz9bM", "almost-vanilla-potions", "Almost Vanilla Potions", "Delled", "Every potion type looks different", Group.PVP, Items.SPLASH_POTION),
            new Pack("6SLU7tS5", "default-dark-mode", "Default Dark Mode", "nebulr", "Dark menus and inventories", Group.CLEAN, Items.CONCRETE.pick(DyeColor.BLACK)),
            new Pack("uvpymuxq", "better-leaves", "Better Leaves", "Motschen", "Bushy, fuller leaves", Group.CLEAN, Items.OAK_LEAVES),
            new Pack("dspVZXKP", "fast-better-grass", "Fast Better Grass", "Fabulously Optimized", "Grass on the sides of blocks", Group.CLEAN, Items.GRASS_BLOCK),
            new Pack("6udpuGCH", "even-better-enchants", "Even Better Enchants", "mythitorium", "Every enchanted book looks different", Group.CLEAN, Items.ENCHANTED_BOOK),
            new Pack("tPtjib62", "visual-armor-trims", "Visual Armor Trims", "thanos", "See armor trims in your inventory", Group.CLEAN, Items.NETHERITE_CHESTPLATE),
            new Pack("rox3U8B6", "bare-bones", "Bare Bones", "RobotPants", "Minecraft in the style of the trailers", Group.STYLE, Items.BONE),
            new Pack("w0TnApzs", "faithful-32x", "Faithful 32x", "Faithful Resource Pack", "The vanilla look in double resolution", Group.STYLE, Items.ITEM_FRAME),
            new Pack("I1HDemew", "spunky-pvp-texture-pack", "Spunky PvP", "spunkyinsaan", "Animated PvP textures", Group.STYLE, Items.NETHERITE_SWORD),
            new Pack("sNfe5Lxl", "fresh-weapons-and-tools", "Fresh Weapons & Tools", "BlueHDGaming", "Detailed weapons and tools", Group.STYLE, Items.DIAMOND_AXE),
            new Pack("o962rBDR", "eating-animation-resourcepack", "Eating Animation", "ThatCuteOne", "Food and potions animate while you eat and drink", Group.STYLE, Items.GOLDEN_APPLE)
    );

    /** One-click looks. Pack ids from bottom to top. */
    public static final List<Preset> PRESETS = List.of(
            new Preset("pvp", "PvP", "Dark menus, low shield, small totem pop, short swords, clear potions", Items.END_CRYSTAL,
                    List.of("6SLU7tS5", "6udpuGCH", "XsLCz9bM", "BpaObV8j", "YSKIEHWP", "CZrLuVQo")),
            new Preset("clean", "Clean", "Dark menus, bushy leaves, better grass, trims", Items.OAK_LEAVES,
                    List.of("6SLU7tS5", "dspVZXKP", "uvpymuxq", "6udpuGCH", "tPtjib62")),
            new Preset("hd", "HD", "Faithful 32x with dark menus and better grass", Items.ITEM_FRAME,
                    List.of("w0TnApzs", "dspVZXKP", "6SLU7tS5")),
            new Preset("vanilla", "Vanilla", "All starter packs off, your own packs stay", Items.GRASS_BLOCK, List.of())
    );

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
    private static volatile String pendingPreset;
    private static volatile String current = "";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Frosch-StarterPacks");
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

    public static int installedCount() {
        int n = 0;
        for (Pack p : PACKS) if (installed(p)) n++;
        return n;
    }

    /** Installed packs that Minecraft can load. */
    public static int readyCount() {
        int n = 0;
        for (Pack p : PACKS) if (installed(p) && !unusable(p)) n++;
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

    /** True if the file belongs to a starter pack. */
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
            if (!c.starterTried.contains(p.id()) && !installed(p)) install(p, false);
        }
    }

    public static void installAll() {
        for (Pack p : PACKS) if (!installed(p)) install(p, false);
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
        String preset = pendingPreset;
        pendingPreset = null;
        if (preset != null) {
            for (Preset pr : PRESETS) if (pr.id().equals(preset)) apply(pr, false);
        } else if (!on.isEmpty()) {
            ResourcePacks.set(on, List.of());
        }
        if (downloaded > 0) {
            Toasts.show("Starter packs ready", "Pick a look in the Frosch menu (" + readyCount() + "/" + PACKS.size() + " packs)", Icons.of(Items.PAINTING));
        }
    }

    // ---------- presets ----------

    public static void apply(Preset preset) {
        apply(preset, true);
    }

    private static void apply(Preset preset, boolean announce) {
        FroschConfig c = FroschConfig.get();
        c.lookPreset = preset.id();
        FroschConfig.save();
        List<String> on = new ArrayList<>();
        List<String> off = new ArrayList<>();
        boolean missing = false;
        for (Pack p : PACKS) {
            String f = file(p);
            if (f != null && !preset.packs().contains(p.id())) off.add(f);
        }
        for (String id : preset.packs()) {
            Pack p = byId(id);
            if (p == null) continue;
            String f = file(p);
            if (f != null) {
                if (unusable(p)) off.add(f);
                else on.add(f);
            } else {
                missing = true;
                install(p, false);
            }
        }
        if (missing) pendingPreset = preset.id();
        ResourcePacks.set(on, off);
        if (announce) {
            Toasts.show("Look: " + preset.name(), missing ? "Downloading the missing packs …" : "Packs switched", preset.stack());
        }
    }

    // ---------- icons ----------

    /** The pack's own pack.png (once it is installed), loaded in the background. */
    public static Identifier icon(Pack p) {
        Identifier id = ICONS.get(p.id());
        if (id != null) return id;
        String f = file(p);
        if (f == null || !ICON_TRIED.add(p.id())) return null;
        Path zip = Minecraft.getInstance().getResourcePackDirectory().resolve(f);
        Identifier tex = FroschClient.id("starter/" + p.id().toLowerCase(Locale.ROOT));
        WORKER.submit(() -> {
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
