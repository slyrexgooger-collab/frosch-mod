package de.slyrex.frosch.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.art.Art;
import de.slyrex.frosch.art.Dye;
import de.slyrex.frosch.art.Px;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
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
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.CRC32;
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

    /** crop: for mobs the face on their skin (x, y, width, height, size of the skin), otherwise null. */
    public record Category(String id, String group, String name, Item icon, String preview, Pattern files, int[] crop) {
        public ItemStack stack() {
            return Icons.of(icon);
        }

        /** The texture shown in the menu, at the place where this version of the game keeps it. */
        @Override
        public String preview() {
            return real(preview);
        }

        /** Can it get one color or an effect? Otherwise only packs and originals change it. */
        public boolean colors() {
            return !MixerParts.PACKS_ONLY.contains(id);
        }
    }

    public record Style(String id, String name, String badge) {
    }

    public static final List<Category> CATEGORIES = MixerParts.all();
    /** Generated suns: name -> shape */
    public static final Map<String, String> SUNS = new LinkedHashMap<>();

    static {
        SUNS.put("Frog sun", "frog");
        SUNS.put("Ring sun", "ring");
        SUNS.put("Star sun", "star");
        SUNS.put("Heart sun", "heart");
    }

    public static Category category(String id) {
        for (Category c : CATEGORIES) if (c.id().equals(id)) return c;
        return CATEGORIES.getFirst();
    }

    // =====================================================================
    // Scanning the installed packs
    // =====================================================================

    /** A file of a pack: the checksum of its content and where it lies in the pack. */
    private record PackFile(long sum, String entry) {
    }

    /** Pack name -> path below assets/minecraft/ -> file. */
    private static final Map<String, Map<String, PackFile>> PACK_FILES = new ConcurrentHashMap<>();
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
                Map<String, Map<String, PackFile>> found = new HashMap<>();
                Path dir = Minecraft.getInstance().getResourcePackDirectory();
                if (Files.isDirectory(dir)) {
                    try (Stream<Path> s = Files.list(dir)) {
                        for (Path p : s.toList()) {
                            String name = p.getFileName().toString();
                            if (name.equals(MIX_NAME)) continue;
                            try {
                                Map<String, PackFile> files = listPack(p);
                                if (!files.isEmpty()) found.put(name, files);
                            } catch (Exception e) {
                                FroschClient.LOG.debug("Could not read the pack {}", name);
                            }
                        }
                    }
                }
                int own = found.size();
                for (String pack : crew().keySet()) found.put(pack, crewFiles(pack));
                for (String pack : crewSky().keySet()) found.put(pack, crewFiles(pack));
                computeSignatures(found);
                PACK_FILES.clear();
                PACK_FILES.putAll(found);
                status = own + (own == 1 ? " pack and " : " packs and ") + (found.size() - own) + " crew packs found";
            } catch (Exception e) {
                status = "Error while searching";
            } finally {
                STYLES.clear();
                scanning = false;
                Minecraft.getInstance().execute(TextureMixer::pickWanted);
            }
        }, "Frosch-PackScan");
        t.setDaemon(true);
        t.start();
    }

    private static Map<String, PackFile> listPack(Path p) throws IOException {
        Map<String, PackFile> out = new TreeMap<>();
        if (Files.isDirectory(p)) {
            Path meta = p.resolve("pack.mcmeta");
            for (String root : roots(Files.exists(meta) ? Files.readAllBytes(meta) : new byte[0])) {
                Path assets = p.resolve(root + "assets/minecraft");
                if (!Files.isDirectory(assets)) continue;
                try (Stream<Path> w = Files.walk(assets)) {
                    for (Path f : w.filter(Files::isRegularFile).toList()) {
                        String name = assets.relativize(f).toString().replace('\\', '/');
                        out.put(name, new PackFile(checksum(Files.readAllBytes(f)), root + "assets/minecraft/" + name));
                    }
                }
            }
        } else if (p.toString().toLowerCase(Locale.ROOT).endsWith(".zip")) {
            try (ZipFile zip = new ZipFile(p.toFile())) {
                ZipEntry meta = zip.getEntry("pack.mcmeta");
                List<String> roots = roots(meta == null ? new byte[0] : zip.getInputStream(meta).readAllBytes());
                boolean sky = zip.stream().anyMatch(e -> e.getName().contains("minecraft/optifine/sky/"));
                for (String root : roots) {
                    String all = root + "assets/", own = all + "minecraft/";
                    zip.stream().filter(e -> !e.isDirectory() && e.getName().startsWith(all)).forEach(e -> {
                        String name = e.getName();
                        if (name.startsWith(own)) out.put(name.substring(own.length()), new PackFile(e.getCrc(), name));
                            // sky packs may keep their pictures in a folder of their own: "../skybox/day.png"
                        else if (sky && name.endsWith(".png")) out.put("../" + name.substring(all.length()), new PackFile(e.getCrc(), name));
                    });
                }
            }
        }
        return out;
    }

    /** The folders of a pack that count in this version of the game: the pack itself and its overlays; later ones win. */
    private static List<String> roots(byte[] mcmeta) {
        List<String> out = new ArrayList<>(List.of(""));
        try {
            JsonObject o = JsonParser.parseString(new String(mcmeta, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("overlays");
            for (JsonElement e : o.getAsJsonArray("entries")) {
                String dir = e.getAsJsonObject().get("directory").getAsString();
                if (dir.matches("[-_a-zA-Z0-9.]+") && !dir.contains("..") && fits(e.getAsJsonObject())) out.add(dir + "/");
            }
        } catch (RuntimeException ignored) {
            // no overlays
        }
        return out;
    }

    private static boolean fits(JsonObject overlay) {
        var v = net.minecraft.SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES);
        int now = v.major() * 1000 + v.minor();
        JsonElement min = overlay.get("min_format"), max = overlay.get("max_format"), old = overlay.get("formats");
        if (min == null && old != null) {
            // the older way to write it: 18, [18, 22] or {min_inclusive, max_inclusive}
            min = old.isJsonArray() ? old.getAsJsonArray().get(0) : old.isJsonObject() ? old.getAsJsonObject().get("min_inclusive") : old;
            max = old.isJsonArray() ? old.getAsJsonArray().get(1) : old.isJsonObject() ? old.getAsJsonObject().get("max_inclusive") : old;
        }
        return min != null && max != null && now >= format(min, 0) && now <= format(max, 999);
    }

    /** A pack format, 75 or [75, 1], as one number. */
    private static int format(JsonElement e, int minor) {
        if (!e.isJsonArray()) return e.getAsInt() * 1000 + minor;
        return e.getAsJsonArray().get(0).getAsInt() * 1000 + (e.getAsJsonArray().size() > 1 ? e.getAsJsonArray().get(1).getAsInt() : minor);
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
        Set<String> seen = new java.util.HashSet<>();
        // the crew packs are at the very top, packs of the player and from the internet at the end
        packs(c, true, seen, list);
        for (Art.Design d : Art.forCategory(c.id())) list.add(new Style("orig:" + d.id(), d.name(), "Original"));
        if (c.id().equals("sun_moon")) {
            for (Map.Entry<String, String> e : SUNS.entrySet()) list.add(new Style("sun:" + e.getValue(), e.getKey(), "Original"));
        }
        if (c.colors()) {
            for (Map.Entry<String, Integer> e : Dye.TINTS.entrySet()) list.add(new Style("tint:" + Integer.toHexString(e.getValue()), e.getKey(), "Color"));
            for (Map.Entry<String, int[]> e : Dye.PALETTES.entrySet()) list.add(new Style(Dye.style("grad", e.getValue()[0], e.getValue()[1]), e.getKey(), "Color"));
        }
        packs(c, false, seen, list);
        return list;
    }

    private static void packs(Category c, boolean crew, Set<String> seen, List<Style> list) {
        List<String> packs = new ArrayList<>(PACK_FILES.keySet());
        packs.removeIf(p -> p.startsWith(CREW) != crew);
        packs.sort(Comparator.comparing(p -> packName(p).toLowerCase(Locale.ROOT)));
        for (String pack : packs) {
            String sig = SIGNATURES.get(pack + "|" + c.id());
            // hide packs that change nothing here or look exactly like a pack already listed
            if (sig == null || sig.isEmpty() || !seen.add(sig)) continue;
            String badge = crew ? "Crew" : StarterPacks.forFile(pack) != null ? "Modrinth" : "Your pack";
            list.add(new Style("pack:" + pack, packName(pack), badge));
        }
    }

    private static final Map<String, List<Style>> EFFECTS = new ConcurrentHashMap<>();

    /** Every effect in one palette; nothing for things that stay without a color. Skins of mobs and armor cannot move. */
    public static List<Style> effects(Category c, int dark, int light) {
        if (!c.colors()) return List.of();
        boolean move = canMove(c.preview());
        return EFFECTS.computeIfAbsent(dark + "|" + light + "|" + move, k -> {
            List<Style> list = new ArrayList<>();
            for (Dye.Effect e : Dye.EFFECTS) if (move || !e.moves()) list.add(new Style(Dye.style("fx:" + e.id(), dark, light), e.name(), e.moves() ? "Moving" : "Effect"));
            return list;
        });
    }

    /** What to call a style, also when it is not in the list (an effect in another palette, an own color). */
    public static String name(Category c, String style) {
        for (Style s : styles(c)) if (s.id().equals(style)) return s.name();
        String[] p = style.split(":");
        String colors = "own color";
        for (Map.Entry<String, int[]> e : Dye.PALETTES.entrySet()) {
            if (p.length > 2 && style.endsWith(Dye.style("", e.getValue()[0], e.getValue()[1]))) colors = e.getKey();
        }
        Dye.Effect fx = Dye.effect(style);
        if (fx != null) return fx.id().equals("rainbow") || fx.id().equals("wave") ? fx.name() : fx.name() + ", " + colors;
        return style.startsWith("pack:") ? packName(style.substring(5)) : style.equals("vanilla") ? "Vanilla" : Character.toUpperCase(colors.charAt(0)) + colors.substring(1);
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
            if (!f.endsWith(".png") || !f.startsWith("optifine/sky/world0/") && !f.startsWith("../")) continue;
            byte[] data = readFromPack(pack, f);
            if (data != null && (best == null || data.length > best.length)) best = data;
        }
        return best == null ? null : CustomSky.panorama(best, 192);
    }

    // =====================================================================
    // Duplicates
    // =====================================================================

    /** pack|category -> what the pack changes there ("" = nothing). Two packs with the same text look the same. */
    private static final Map<String, String> SIGNATURES = new ConcurrentHashMap<>();
    private static final Map<String, Long> GAME_SUMS = new ConcurrentHashMap<>();
    /** File -> the things it belongs to. Most packs have the same files, so every name is only looked at once. */
    private static final Map<String, List<Category>> OWNERS = new ConcurrentHashMap<>();

    private static long checksum(byte[] data) {
        CRC32 sum = new CRC32();
        sum.update(data);
        return sum.getValue();
    }

    /** Checksum of a file of the game, -1 if it has none with this name. */
    private static long gameSum(String path) {
        return GAME_SUMS.computeIfAbsent(path, p -> {
            try {
                IoSupplier<InputStream> sup = vanilla(p);
                if (sup == null) return -1L;
                try (InputStream in = sup.get()) {
                    return checksum(in.readAllBytes());
                }
            } catch (Exception e) {
                return -1L;
            }
        });
    }

    private static void computeSignatures(Map<String, Map<String, PackFile>> packs) {
        SIGNATURES.clear();
        for (Map.Entry<String, Map<String, PackFile>> pack : packs.entrySet()) {
            Map<String, StringBuilder> changes = new HashMap<>();
            for (Map.Entry<String, PackFile> f : pack.getValue().entrySet()) {
                long sum = f.getValue().sum();
                if (sum == gameSum(f.getKey())) continue;
                List<Category> owners = OWNERS.computeIfAbsent(f.getKey(), p -> CATEGORIES.stream().filter(c -> c.files().matcher(p).matches()).toList());
                for (Category c : owners) changes.computeIfAbsent(c.id(), k -> new StringBuilder()).append(f.getKey()).append('=').append(sum).append(';');
            }
            changes.forEach((c, text) -> SIGNATURES.put(pack.getKey() + "|" + c, text.toString()));
        }
    }

    /** A pack that is being downloaded for a thing: it is chosen as soon as it is there. Thing -> Modrinth id. */
    private static final Map<String, String> WANTED = new HashMap<>();

    public static void want(Category c, StarterPacks.Pack p) {
        WANTED.put(c.id(), p.id());
        StarterPacks.install(p, false);
    }

    private static void pickWanted() {
        for (Map.Entry<String, String> e : Map.copyOf(WANTED).entrySet()) {
            StarterPacks.Pack p = StarterPacks.byId(e.getValue());
            String file = p == null ? null : StarterPacks.file(p);
            if (file == null && p != null && StarterPacks.status(p).busy) continue;
            WANTED.remove(e.getKey());
            Category c = category(e.getKey());
            if (file == null) continue;
            if (styleFor(c, "pack:" + file) != null) select(c, "pack:" + file);
            else status = p.title() + " does not change this in your version";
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
                    String h = Modrinth.sha1(p);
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

    /** Can this thing have the style at all? */
    private static String styleFor(Category c, String style) {
        if (style.equals("vanilla")) return style;
        if (Dye.isColor(style)) return c.colors() ? style : null;
        if (style.startsWith("pack:")) return SIGNATURES.getOrDefault(style.substring(5) + "|" + c.id(), "").isEmpty() ? null : style;
        Art.Design from = style.startsWith("orig:") ? Art.get(style.substring(5)) : null;
        if (from == null || from.theme() == null) return null;
        for (Art.Design d : Art.inTheme(from.theme())) if (d.category().equals(c.id())) return "orig:" + d.id();
        return null;
    }

    /** Gives every thing of the same group the style of this one. Returns how many changed. */
    public static int spread(Category c) {
        String style = selected(c);
        int n = 0;
        for (Category o : CATEGORIES) {
            String s = o.group().equals(c.group()) ? styleFor(o, style) : null;
            if (s == null || s.equals(selected(o))) continue;
            select(o, s);
            n++;
        }
        return n;
    }

    /** A new mix for weapons, armor, items and crystal PvP: everything in one random palette, now and then an original. */
    public static void surprise() {
        java.util.Random r = new java.util.Random();
        List<int[]> palettes = new ArrayList<>(Dye.PALETTES.values());
        int[] p = palettes.get(r.nextInt(palettes.size()));
        for (Category c : CATEGORIES) {
            if (!Set.of("Crystal PvP", "Weapons & tools", "Armor", "Items & food").contains(c.group())) continue;
            List<Art.Design> own = Art.forCategory(c.id());
            Dye.Effect fx = Dye.EFFECTS.get(r.nextInt(Dye.EFFECTS.size()));
            select(c, !own.isEmpty() && r.nextInt(4) == 0 ? "orig:" + own.get(r.nextInt(own.size())).id() : Dye.style("fx:" + fx.id(), p[0], p[1]));
        }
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

    /** The files of the game itself. */
    private static PackResources game() {
        return Minecraft.getInstance().getVanillaPackResources().fullResources();
    }

    private static IoSupplier<InputStream> vanilla(String path) {
        return game().getResource(PackType.CLIENT_RESOURCES, Identifier.withDefaultNamespace(path));
    }

    private static volatile Map<String, IoSupplier<InputStream>> gameTextures;

    /** Every file under textures/ of the game (listed once). */
    private static Map<String, IoSupplier<InputStream>> gameTextures() {
        Map<String, IoSupplier<InputStream>> all = gameTextures;
        if (all == null) {
            Map<String, IoSupplier<InputStream>> found = new TreeMap<>();
            game().listResources(PackType.CLIENT_RESOURCES, "minecraft", "textures", (id, in) -> found.put(id.getPath(), in));
            gameTextures = all = found;
        }
        return all;
    }

    private static final Map<String, String> REAL = new ConcurrentHashMap<>();

    /**
     * Where this version of the game keeps a texture: newer versions moved some into a folder of
     * their own (entity/shield_base.png to entity/shield/shield_base.png). "a|b" are two names of one texture.
     */
    public static String real(String path) {
        return REAL.computeIfAbsent(path, p -> {
            String[] names = p.split("\\|");
            for (String n : names) if (vanilla(n) != null) return n;
            String file = names[0].substring(names[0].lastIndexOf('/'));
            if (p.startsWith("textures/entity/")) {
                for (String t : gameTextures().keySet()) if (t.startsWith("textures/entity/") && t.endsWith(file)) return t;
            }
            return names[0];
        });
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
        Map<String, PackFile> files = packMap(pack);
        PackFile f = files == null ? null : files.get(path);
        if (f == null) return null;
        Path p = Minecraft.getInstance().getResourcePackDirectory().resolve(pack);
        if (Files.isDirectory(p)) return Files.readAllBytes(p.resolve(f.entry()));
        try (ZipFile zip = new ZipFile(p.toFile())) {
            ZipEntry e = zip.getEntry(f.entry());
            if (e == null) return null;
            try (InputStream in = zip.getInputStream(e)) {
                return in.readAllBytes();
            }
        }
    }

    /** Frames of a texture of the game that already moves (fire, lava), 1 for all others. */
    private static int frames(String path, int w, int h) {
        JsonObject meta = gameMeta(path);
        return meta != null && meta.has("animation") ? Math.max(1, h / Math.min(w, h)) : 1;
    }

    /** The .mcmeta of a texture of the game, or null. */
    private static JsonObject gameMeta(String path) {
        IoSupplier<InputStream> sup = vanilla(path + ".mcmeta");
        if (sup == null) return null;
        try (InputStream in = sup.get()) {
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            return null;
        }
    }

    /** Items, blocks and single pictures of the menus can move, the skins of mobs and armor cannot. */
    private static boolean canMove(String path) {
        return path.startsWith("textures/item/") || path.startsWith("textures/block/") || path.startsWith("textures/gui/sprites/");
    }

    /** Repaints a texture of the game in a color style; a moving effect makes it a column of pictures. Closes img if it hands back a new one. */
    private static NativeImage paint(String path, NativeImage img, String style) {
        int w = img.getWidth(), h = img.getHeight(), old = frames(path, w, h), n = old;
        boolean grow = old == 1 && Dye.moves(style) && canMove(path);
        if (grow) n = Dye.FRAMES;
        int fh = h / old, unit = path.startsWith("textures/item/") || path.startsWith("textures/block/") ? Math.max(1, w / 16) : 1;
        NativeImage out = grow ? new NativeImage(w, fh * n, false) : img;
        int[] px = new int[w * fh];
        for (int f = 0; f < n; f++) {
            int from = grow ? 0 : f * fh;
            for (int i = 0; i < px.length; i++) px[i] = img.getPixel(i % w, from + i / w);
            Dye.paint(px, w, fh, unit, style, n == 1 ? 0.4f : f / (float) n);
            if (w >= 100 && (path.startsWith("textures/gui/sprites/widget/") || path.startsWith("textures/gui/sprites/tooltip/"))) readable(px, w, fh);
            for (int i = 0; i < px.length; i++) out.setPixel(i % w, f * fh + i / w, px[i]);
        }
        if (grow) img.close();
        return out;
    }

    /** Buttons and tooltips have white text on them: their middle never gets brighter than half. */
    private static void readable(int[] px, int w, int h) {
        for (int y = 2; y < h - 2; y++) {
            for (int x = 2; x < w - 2; x++) {
                int c = px[y * w + x], r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
                float l = (0.3f * r + 0.59f * g + 0.11f * b) / 255;
                if (l > 0.45f) px[y * w + x] = c & 0xFF000000 | (int) (r * 0.45f / l) << 16 | (int) (g * 0.45f / l) << 8 | (int) (b * 0.45f / l);
            }
        }
    }

    /**
     * The .mcmeta for a repainted texture. Files in a pack hide the ones of the game together with
     * their .mcmeta, so that has to come along (frames of fire, borders of buttons).
     */
    private static String paintedMeta(String path, String style, int w, int h) {
        JsonObject meta = gameMeta(path);
        if (Dye.moves(style) && canMove(path) && (meta == null || !meta.has("animation"))) {
            JsonObject anim = new JsonObject();
            anim.addProperty("frametime", Dye.TICKS);
            anim.addProperty("width", w);
            anim.addProperty("height", h);
            if (meta == null) meta = new JsonObject();
            meta.add("animation", anim);
        }
        return meta == null ? null : meta.toString();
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

    /** A picture for the menu; the pictures of a moving one lie below each other, h is the height of one. */
    private record Made(NativeImage img, int h) {
    }

    private static int frameHeight(String style, String path, NativeImage img) {
        int w = img.getWidth(), h = img.getHeight();
        // packs and originals: square pictures
        if (!style.equals("vanilla") && !Dye.isColor(style)) return h > w && h % w == 0 ? w : h;
        int n = frames(path, w, h);
        return h / (n == 1 && Dye.moves(style) && canMove(path) ? Dye.FRAMES : n);
    }

    /** Reads the preview image of a style, or null. For mobs only their face. */
    private static Made previewImage(Category c, String style) throws IOException {
        NativeImage img = wholeImage(c, style);
        if (img == null || c.crop() == null) return img == null ? null : new Made(img, frameHeight(style, c.preview(), img));
        int[] r = c.crop();
        float kx = img.getWidth() / (float) r[4], ky = img.getHeight() / (float) r[5];
        NativeImage face = new NativeImage(Math.max(1, Math.round(r[2] * kx)), Math.max(1, Math.round(r[3] * ky)), true);
        for (int y = 0; y < face.getHeight(); y++) {
            for (int x = 0; x < face.getWidth(); x++) {
                int px = Math.round(r[0] * kx) + x, py = Math.round(r[1] * ky) + y;
                if (px < img.getWidth() && py < img.getHeight()) face.setPixel(x, y, img.getPixel(px, py));
            }
        }
        img.close();
        return new Made(face, face.getHeight());
    }

    private static NativeImage wholeImage(Category c, String style) throws IOException {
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
        return Dye.isColor(style) ? paint(c.preview(), img, style) : img;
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

    private static Preview picture(String key, Callable<Made> make, Supplier<de.slyrex.frosch.art.Anim> anim) {
        if (PREVIEWS.containsKey(key)) return PREVIEWS.get(key);
        // a long walk through all colors: start again instead of filling the graphics card
        if (PREVIEWS.size() > 1500) clearPreviews();
        PREVIEWS.put(key, LOADING);
        int now = round;
        PAINTER.execute(() -> {
            Made img = null;
            try {
                img = make.call();
            } catch (Exception e) {
                FroschClient.LOG.debug("No preview for {}", key);
            }
            Made done = img;
            Minecraft.getInstance().execute(() -> {
                if (now == round) PREVIEWS.put(key, done == null ? null : register(key, done.img(), done.h(), anim.get()));
                else if (done != null) done.img().close();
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

    private static Made layerImage(Category c, String style, String path) throws IOException {
        NativeImage img = layerPicture(c, style, path);
        return img == null ? null : new Made(img, frameHeight(recolored(c, path) ? style : "vanilla", path, img));
    }

    private static NativeImage layerPicture(Category c, String style, String path) throws IOException {
        if (style.startsWith("orig:")) {
            Art.Design d = Art.get(style.substring(5));
            if (d != null) {
                for (Map.Entry<String, Px> e : Art.textures(d).entrySet()) if (real(e.getKey()).equals(path)) return toNative(e.getValue());
            }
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
        return Dye.isColor(style) && recolored(c, path) ? paint(path, img, style) : img;
    }

    private static Preview register(String key, NativeImage img, int h, de.slyrex.frosch.art.Anim anim) {
        int w = img.getWidth(), texH = img.getHeight();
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
        Minecraft mc = Minecraft.getInstance();
        Thread t = new Thread(() -> {
            int count = 0;

            try {
                // packs are needed for "pack:" styles: wait for a running scan
                for (int i = 0; i < 100 && scanning; i++) Thread.sleep(100);
                // while Minecraft loads it still reads the old files
                for (int i = 0; i < 600 && mc.gui.overlay() != null; i++) Thread.sleep(100);
                // something else was picked meanwhile: the next build takes it all
                if (rebuildAfter) return;
                Path dir = mc.getResourcePackDirectory().resolve(MIX_NAME);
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
                            String file = real(e.getKey());
                            Path out = assets.resolve(file);
                            Files.createDirectories(out.getParent());
                            try (NativeImage img = toNative(e.getValue())) {
                                img.writeToFile(out);
                            }
                            String meta = Art.meta(e.getKey(), e.getValue());
                            if (meta != null) Files.writeString(assets.resolve(file + ".mcmeta"), meta, StandardCharsets.UTF_8);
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
                    } else if (Dye.isColor(style)) {
                        count += recolor(c, style, assets);
                    }
                }
                for (Map.Entry<String, byte[]> e : restore.entrySet()) {
                    Path out = assets.resolve(e.getKey());
                    Files.createDirectories(out.getParent());
                    Files.write(out, e.getValue());
                }
                final int files = count;
                // when another build follows, that one loads the textures
                if (!rebuildAfter) mc.execute(() -> {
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
                    mc.execute(TextureMixer::buildAsync);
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
        IoSupplier<InputStream> in = game().getResource(PackType.CLIENT_RESOURCES, id);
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
        Map<String, PackFile> files = packMap(pack);
        return files == null ? null : files.keySet();
    }

    private static Map<String, PackFile> packMap(String pack) {
        Map<String, PackFile> files = PACK_FILES.get(pack);
        if (files != null) return files;
        try {
            files = pack.startsWith(CREW) ? crewFiles(pack) : listPack(Minecraft.getInstance().getResourcePackDirectory().resolve(pack));
        } catch (Exception e) {
            return null;
        }
        if (files.isEmpty()) return null;
        PACK_FILES.put(pack, files);
        return files;
    }

    private static Map<String, PackFile> crewFiles(String pack) {
        Map<String, PackFile> out = new TreeMap<>();
        // the pictures of the skies are big: their name in the jar is as good as a checksum
        if (crewSky().containsKey(pack)) crewSky().get(pack).forEach((f, picture) -> out.put(f, new PackFile(picture.hashCode(), f)));
        else if (crew().containsKey(pack)) crew().get(pack).forEach((f, data) -> out.put(f, new PackFile(checksum(data), f)));
        return out;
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
            if (data == null || !part && checksum(data) == gameSum(f)) continue;
            if (f.endsWith(".json")) data = linkParts(c, files, data, todo, target);
            else if (f.endsWith(".properties")) data = linkSky(files, f, data, todo, target);
            Path out = assets.resolve(target.get(f));
            Files.createDirectories(out.getParent());
            Files.write(out, data);
            count++;
        }
        return count;
    }

    /** A sky layer whose picture lies outside of optifine/sky (skybox:day.png): takes the picture along and points to the copy. */
    private static byte[] linkSky(Set<String> files, String file, byte[] data, ArrayDeque<String> todo, Map<String, String> target) {
        String text = new String(data, StandardCharsets.UTF_8);
        Matcher m = SOURCE.matcher(text);
        if (!m.find()) return data;
        String pic = CustomSky.source(m.group(1), 0);
        if (pic.startsWith("optifine/sky/") || !files.contains(pic)) return data;
        String copy = "frosch_" + pic.substring(pic.lastIndexOf('/') + 1);
        if (target.putIfAbsent(pic, file.substring(0, file.lastIndexOf('/') + 1) + copy) == null) todo.add(pic);
        return (text.substring(0, m.start(1)) + "./" + copy + text.substring(m.end(1))).getBytes(StandardCharsets.UTF_8);
    }

    private static final Pattern SOURCE = Pattern.compile("(?m)^\\s*source\\s*[=:]\\s*(\\S+)");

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

    /** Is this a file of the thing that takes the color? */
    private static boolean recolored(Category c, String path) {
        return path.endsWith(".png") && c.files().matcher(path).matches() && !MixerParts.KEEP.matcher(path).matches();
    }

    /** Writes every texture of the thing in a new color. */
    private static int recolor(Category c, String style, Path assets) {
        int count = 0;
        for (Map.Entry<String, IoSupplier<InputStream>> e : gameTextures().entrySet()) {
            String path = e.getKey();
            if (!recolored(c, path)) continue;
            try (InputStream in = e.getValue().get()) {
                NativeImage img = NativeImage.read(in);
                String meta = paintedMeta(path, style, img.getWidth(), img.getHeight());
                Path out = assets.resolve(path);
                Files.createDirectories(out.getParent());
                try (NativeImage done = paint(path, img, style)) {
                    done.writeToFile(out);
                }
                if (meta != null) Files.writeString(assets.resolve(path + ".mcmeta"), meta, StandardCharsets.UTF_8);
                count++;
            } catch (IOException ex) {
                FroschClient.LOG.debug("Could not color {}", path);
            }
        }
        return count;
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
        List<String> before = List.copyOf(mc.options.resourcePacks);
        mc.options.updateResourcePacks(repo);
        if (wasOn && nowOn && before.equals(mc.options.resourcePacks)) mc.reloadResourcePacks();
        clearPreviews();
    }

    public static void resetAll() {
        FroschConfig.get().textureMix.clear();
        FroschConfig.save();
        buildAsync();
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
