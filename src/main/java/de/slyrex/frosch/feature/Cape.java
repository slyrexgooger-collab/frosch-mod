package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.art.CapeArt;
import de.slyrex.frosch.art.Paint;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

/**
 * Animated capes, also on the elytra. There are capes painted by code, the crew capes by Slyrex and
 * friends, and capes made from the player's own pictures; those are never sent anywhere.
 */
public final class Cape {
    public static final int W = CapeArt.W, H = CapeArt.H;
    /** Folder for own pictures: png, jpg and gif. */
    public static final Path FOLDER = FabricLoader.getInstance().getConfigDir().resolve("froschmod").resolve("capes");
    private static final String OWN = "own:";

    /** Frames of a cape: fills W x H pixels for a time in seconds. */
    interface Frames {
        void at(float seconds, int[] out);

        default void close() {
        }
    }

    public record Style(String id, String title) {
    }

    private static final Map<String, CapeArt.Painter> PAINTED = new LinkedHashMap<>();
    public static final List<Style> NEW = new ArrayList<>(), SCENES = new ArrayList<>(), FROSCH = new ArrayList<>(), CREW = new ArrayList<>();
    private static final Set<String> CREW_IDS = new HashSet<>();
    /** Numbers of version 2, where a cape was only an index. */
    private static final String[] OLD = {"frog", "lily", "slyrex", "accent", "midnight", "sunset"};

    static {
        painted(NEW, "phoenix", "Phoenix", CapeArt::phoenix);
        painted(NEW, "arcade", "Frog arcade", CapeArt::arcade);
        painted(NEW, "nightcat", "Night cat", CapeArt::nightCat);
        painted(NEW, "fireworks", "Fireworks", CapeArt::fireworks);
        painted(NEW, "clockwork", "Clockwork", CapeArt::clockwork);
        painted(NEW, "kintsugi", "Golden cracks", CapeArt::kintsugi);
        painted(NEW, "rain", "Rainy city", CapeArt::rain);
        painted(NEW, "glass", "Church window", CapeArt::glass);
        painted(SCENES, "galaxy", "Galaxy", CapeArt::galaxy);
        painted(SCENES, "koi", "Koi pond", CapeArt::koi);
        painted(SCENES, "soulfire", "Soul fire", CapeArt::soulFire);
        painted(SCENES, "neon", "Neon drive", CapeArt::neon);
        painted(SCENES, "ender", "Ender eye", CapeArt::ender);
        painted(SCENES, "swamp", "Swamp night", CapeArt::swamp);
        painted(SCENES, "deepsea", "Deep sea", CapeArt::deepSea);
        painted(SCENES, "lava", "Lava", CapeArt::lava);
        painted(SCENES, "winter", "Winter cabin", CapeArt::winter);
        painted(SCENES, "matrix", "Matrix", CapeArt::matrix);
        painted(SCENES, "slime", "Slime", CapeArt::slime);
        painted(SCENES, "prism", "Prism", CapeArt::prism);
        painted(FROSCH, "frog", "Frog king", CapeArt::frog);
        painted(FROSCH, "lily", "Lily pads", CapeArt::lily);
        painted(FROSCH, "slyrex", "Slyrex", CapeArt::slyrex);
        painted(FROSCH, "accent", "Theme color", null);
        painted(FROSCH, "midnight", "Midnight", CapeArt::midnight);
        painted(FROSCH, "sunset", "Sunset", CapeArt::sunset);
        // crew/capes/<name>.png: 36 frames of 80 x 128, one below the other
        for (String s : new String[]{"aurora", "black_sun", "blood_torii", "cherry_hill", "contour", "crimson", "daydream", "dragon_eye",
                "final_cut", "great_wave", "haunted_night", "last_crossing", "last_ronin", "lighthouse", "moon_wolf", "pumpkin_king", "red_thunder",
                "silent_night", "snake_blade", "summer_sky", "the_duel", "three_cranes", "tornado_night", "vortex"}) {
            CREW.add(new Style(s, title(s)));
            CREW_IDS.add(s);
        }
    }

    private static void painted(List<Style> group, String id, String title, CapeArt.Painter painter) {
        group.add(new Style(id, title));
        PAINTED.put(id, painter);
    }

    /** "the_duel" -> "The duel" */
    private static String title(String id) {
        String s = id.replace('_', ' ').trim();
        return s.isEmpty() ? id : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static String oldId(int number) {
        return number < 0 ? OLD[0] : number < OLD.length ? OLD[number] : number - OLD.length < CREW.size() ? CREW.get(number - OLD.length).id : OLD[0];
    }

    public static String titleOf(String id) {
        for (List<Style> group : List.of(NEW, SCENES, FROSCH, CREW)) for (Style s : group) if (s.id.equals(id)) return s.title;
        return id.startsWith(OWN) ? name(id.substring(OWN.length())) : title(id);
    }

    private static String name(String file) {
        int dot = file.lastIndexOf('.');
        return title(dot > 0 ? file.substring(0, dot) : file);
    }

    private Cape() {
    }

    // ---------- wearing ----------

    /** The own cape. */
    public static PlayerSkin apply(PlayerSkin skin) {
        if (!FroschConfig.get().capeEnabled || skin == null) return skin;
        // it only has to move while the player can see it
        Minecraft mc = Minecraft.getInstance();
        return apply(skin, FroschConfig.get().cape, FroschConfig.get().accent, mc.gui.screen() != null || !mc.options.getCameraType().isFirstPerson() ? 25 : 0);
    }

    /** The cape of somebody else. Only the ones close by move, and with fewer pictures a second. */
    public static PlayerSkin apply(PlayerSkin skin, String id, int color, boolean near) {
        return skin == null || !builtIn(id) ? skin : apply(skin, id, color, near ? 80 : 0);
    }

    /** pause: milliseconds between two pictures, 0 = it stands still. */
    private static PlayerSkin apply(PlayerSkin skin, String id, int color, int pause) {
        Shown s = shown(id, color);
        if (s == null) return skin;
        if (pause > 0) s.play(pause);
        return new PlayerSkin(skin.body(), s.asset, skin.elytra(), skin.model(), skin.secure());
    }

    private static boolean builtIn(String id) {
        return PAINTED.containsKey(id) || CREW_IDS.contains(id);
    }

    public static void wear(String id) {
        FroschConfig.get().cape = id;
        FroschConfig.get().capeEnabled = true;
        FroschConfig.save();
    }

    // ---------- textures ----------

    /** Reads and paints the capes: some take 3 ms for one frame, on the render thread the game would stutter. */
    private static final ExecutorService PAINTER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Frosch-Capes");
        t.setDaemon(true);
        return t;
    });

    /** A cape in use. It gets its texture as soon as the first frame is painted. */
    private static final class Shown {
        final Identifier id;
        final ClientAsset.Texture asset;
        private final String cape;
        private final int color;
        private final int[] pixels = new int[W * H];
        /** Belongs to the painter. */
        private Frames frames;
        private NativeImage image;
        /** The painter is busy with the pixels; there is a new frame in them; the picture cannot be read. */
        private volatile boolean painting, fresh, broken;
        private long used, started;

        Shown(String key, String cape, int color) {
            this.cape = cape;
            this.color = color;
            id = FroschClient.id("cape/" + key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_") + "_" + Integer.toHexString(key.hashCode()));
            asset = new ClientAsset.ResourceTexture(id, id);
            paint(0);
        }

        /** Takes over a new frame. False until there was one. */
        boolean ready() {
            if (!fresh || painting) return image != null;
            fresh = false;
            boolean first = image == null;
            if (first) image = new NativeImage(512, 256, true);
            put(image, pixels);
            if (first) Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "frosch-cape", image));
            else if (Minecraft.getInstance().getTextureManager().getTexture(id) instanceof DynamicTexture t) t.upload();
            return true;
        }

        /** Lets the next frame be painted if the last one is old enough. */
        void play(int pause) {
            long now = System.currentTimeMillis();
            if (painting || fresh || broken || now - started < pause) return;
            started = now;
            paint(now % 3_600_000 / 1000f);
        }

        private void paint(float seconds) {
            painting = true;
            PAINTER.execute(() -> {
                try {
                    if (frames == null) frames = open(cape, color);
                    frames.at(seconds, pixels);
                    fresh = true;
                } catch (IOException | RuntimeException e) {
                    FroschClient.LOG.warn("Cape {}: {}", cape, e.toString());
                    broken = true;
                }
                painting = false;
            });
        }

        void close() {
            PAINTER.execute(() -> {
                if (frames != null) frames.close();
            });
            if (image != null) Minecraft.getInstance().getTextureManager().release(id);
        }
    }

    private static final Map<String, Shown> SHOWN = new HashMap<>();

    /** One cape has the theme color of its owner. */
    private static String key(String id, int color) {
        return id.equals("accent") ? id + Integer.toHexString(color & 0xFFFFFF) : id;
    }

    /** Render thread only; null if there is no such cape, or not yet. */
    private static Shown shown(String id, int color) {
        if (!Minecraft.getInstance().isSameThread()) return null;
        Shown s = SHOWN.computeIfAbsent(key(id, color), k -> new Shown(k, id, color));
        s.used = System.currentTimeMillis();
        return s.ready() ? s : null;
    }

    /** True if the picture of a cape could not be read. */
    public static boolean broken(String id) {
        Shown s = SHOWN.get(key(id, FroschConfig.get().accent));
        return s != null && s.broken;
    }

    /** The whole 512 x 256 cape texture for previews in the menu; the back is at 8, 8 and W x H big. Null if it is broken or not painted yet. */
    public static Identifier texture(String id, boolean moving) {
        Shown s = shown(id, FroschConfig.get().accent);
        if (s == null) return null;
        if (moving) s.play(25);
        return s.id;
    }

    /** Called every tick: throws away the textures nobody looks at any more. */
    public static void tick() {
        long now = System.currentTimeMillis();
        SHOWN.values().removeIf(s -> {
            if (now - s.used < 60_000) return false;
            s.close();
            return true;
        });
    }

    // ---------- where the frames come from ----------

    private static Frames open(String id, int color) throws IOException {
        if (id.startsWith(OWN)) return new OwnPicture(FOLDER.resolve(id.substring(OWN.length())));
        if (PAINTED.containsKey(id)) {
            CapeArt.Painter painter = id.equals("accent") ? CapeArt.silk(color) : PAINTED.get(id);
            Paint paint = new Paint(W, H);
            return (t, out) -> {
                painter.paint(paint, t);
                paint.copyTo(out);
            };
        }
        try (InputStream in = Cape.class.getResourceAsStream("/crew/capes/" + id + ".png")) {
            if (in == null) throw new IOException("unknown cape");
            return new Strip(NativeImage.read(in));
        }
    }

    /** Crew cape: frames below each other, 10 a second. */
    private record Strip(NativeImage image) implements Frames {
        @Override
        public void at(float seconds, int[] out) {
            int top = (int) (seconds * 10) % (image.getHeight() / H) * H;
            for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) out[y * W + x] = image.getPixel(x, top + y);
        }

        @Override
        public void close() {
            image.close();
        }
    }

    // ---------- own pictures ----------

    /** Capes made from the pictures in the folder. */
    public static List<Style> own() {
        List<Style> out = new ArrayList<>();
        if (!Files.isDirectory(FOLDER)) return out;
        try (Stream<Path> files = Files.list(FOLDER)) {
            files.map(p -> p.getFileName().toString()).filter(OwnPicture::fits).sorted(String.CASE_INSENSITIVE_ORDER)
                    .forEach(f -> out.add(new Style(OWN + f, name(f))));
        } catch (IOException e) {
            FroschClient.LOG.warn("Cape folder: {}", e.toString());
        }
        return out;
    }

    /** Copies a picture into the folder and wears it. Returns an error text, or null if it worked. */
    public static String add(Path file) {
        String name = file.getFileName().toString();
        if (!OwnPicture.fits(name)) return "Only png, jpg and gif pictures work.";
        try {
            Files.createDirectories(FOLDER);
            Path to = FOLDER.resolve(name);
            if (!file.toAbsolutePath().equals(to.toAbsolutePath())) Files.copy(file, to, StandardCopyOption.REPLACE_EXISTING);
            forget(OWN + name);
            new OwnPicture(to);
            wear(OWN + name);
            return null;
        } catch (IOException | RuntimeException e) {
            FroschClient.LOG.warn("Cape from {}: {}", name, e.toString());
            return "This picture could not be read.";
        }
    }

    public static void delete(String id) {
        if (!id.startsWith(OWN)) return;
        try {
            Files.deleteIfExists(FOLDER.resolve(id.substring(OWN.length())));
        } catch (IOException e) {
            FroschClient.LOG.warn("Cape {}: {}", id, e.toString());
        }
        forget(id);
        if (FroschConfig.get().cape.equals(id)) wear("frog");
    }

    private static void forget(String id) {
        Shown old = SHOWN.remove(id);
        if (old != null) old.close();
    }

    // ---------- the cape texture ----------

    /** Puts a frame on the cape: its back, a darker inside, the edges and both wings of the elytra. */
    private static void put(NativeImage img, int[] px) {
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int p = px[y * W + x];
                img.setPixel(8 + x, 8 + y, p);
                img.setPixel(96 + x, 8 + y, 0xFF000000 | p >> 1 & 0x7F7F7F);
            }
        }
        for (int i = 0; i < 8; i++) {
            for (int x = 0; x < W; x++) {
                img.setPixel(8 + x, i, px[x]);
                img.setPixel(88 + x, i, px[(H - 1) * W + x]);
            }
            for (int y = 0; y < H; y++) {
                img.setPixel(i, 8 + y, px[y * W]);
                img.setPixel(88 + i, 8 + y, px[y * W + W - 1]);
            }
        }
        // elytra: edges in the color of the middle, then the wings at (24,2) and (36,2), 10 x 20 each
        img.fillRect(176, 0, 192, 176, 0xFF000000 | px[H / 2 * W + W / 2] >> 1 & 0x7F7F7F);
        for (int y = 0; y < 160; y++) {
            for (int x = 0; x < W; x++) {
                int p = px[y * H / 160 * W + x];
                img.setPixel(192 + x, 16 + y, p);
                img.setPixel(288 + x, 16 + y, p);
            }
        }
    }
}
