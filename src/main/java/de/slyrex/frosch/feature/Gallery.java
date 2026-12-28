package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.GalleryPopup;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

/**
 * The screenshots of the player: finds them, makes small pictures of them in the background and tells everybody when
 * there is a new one. It only knows the folder of the screenshots and its own folder with the small pictures.
 */
public final class Gallery {
    /** The lists of {@link #list}. */
    public static final int ALL = 0, FAVORITES = 1, DELETED = 2;
    private static final Path FOLDER = FabricLoader.getInstance().getGameDir().resolve("screenshots");
    /** Deleted pictures only move in here: the mod never destroys one. */
    private static final Path BIN = FOLDER.resolve("deleted");
    private static final Path THUMBS = FabricLoader.getInstance().getConfigDir().resolve("froschmod").resolve("thumbs");
    /** Longest side of a small picture, and of a big one on the graphics card. */
    private static final int SMALL = 480, BIG = 8192;
    /** A texture nobody looked at for so many milliseconds is thrown away. */
    private static final int KEEP = 2000;

    /** One picture. The key stays the same when the file moves to another folder. */
    public record Shot(String name, boolean deleted, LocalDateTime time, long size, long key) {
        public Path file() {
            return folder(deleted).resolve(name);
        }
    }

    private static final ExecutorService READER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Frosch-Gallery");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    // game thread
    private static final Map<Long, Pic> PICS = new HashMap<>();
    private static List<Shot> all = List.of(), bin = List.of(), favorites;
    private static boolean loaded;
    private static int ticks, room;
    /** The names with a star, and the list of the settings they come from. */
    private static final Set<String> STARS = new HashSet<>();
    private static List<String> starsFrom;
    private static int starsCount;
    /** The picture that was open last; the wall scrolls to it. */
    public static Shot last;

    // reader thread
    private static Set<String> known;
    /** When the folders changed the last time we looked; -1 = look again. */
    private static long seen = -1;
    private static volatile boolean looking;

    private Gallery() {
    }

    /** Called once when the game starts. */
    public static void init() {
        HudElementRegistry.addLast(FroschClient.id("picture"), GalleryPopup::renderHud);
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            ScreenEvents.afterExtract(screen).register((s, g, mx, my, delta) -> GalleryPopup.render(g));
            ScreenMouseEvents.allowMouseClick(screen).register((s, e) -> !GalleryPopup.click(s, e.x(), e.y()));
        });
    }

    /** Called every tick, also in the main menu (then mc.player is null). */
    public static void tick(Minecraft mc) {
        room = 4;
        ticks++;
        if (ticks % 10 == 0 && !looking) {
            looking = true;
            READER.execute(() -> look(false));
        }
        if (ticks % 20 == 0) {
            long now = System.currentTimeMillis();
            PICS.values().removeIf(p -> {
                if (now - p.used < KEEP) return false;
                p.close();
                return true;
            });
        }
    }

    // ---------- the lists ----------

    /** Newest first. It is the same object until something changes. */
    public static List<Shot> list(int what) {
        if (what == DELETED) return bin;
        if (what == ALL) return all;
        stars();
        if (favorites == null) favorites = all.stream().filter(Gallery::favorite).toList();
        return favorites;
    }

    /** False until the folder was read for the first time. */
    public static boolean loaded() {
        return loaded;
    }

    /** The picture to show somebody: the newest one with a star, or simply the newest; null if there is none. */
    public static Shot best() {
        return !list(FAVORITES).isEmpty() ? favorites.getFirst() : all.isEmpty() ? null : all.getFirst();
    }

    private static Path folder(boolean deleted) {
        return deleted ? BIN : FOLDER;
    }

    /** The folder to open for the player; it is made if there is none yet. */
    public static Path openable(boolean deleted) {
        try {
            Files.createDirectories(folder(deleted));
        } catch (IOException e) {
            FroschClient.LOG.warn("No folder for screenshots: {}", e.toString());
        }
        return folder(deleted);
    }

    private static Set<String> stars() {
        List<String> names = FroschConfig.get().gallery.favorites;
        // another profile brings its own list
        if (names != starsFrom || names.size() != starsCount) {
            STARS.clear();
            STARS.addAll(names);
            starsFrom = names;
            starsCount = names.size();
            favorites = null;
        }
        return STARS;
    }

    public static boolean favorite(Shot s) {
        return stars().contains(s.name());
    }

    public static void favorite(Shot s, boolean on) {
        List<String> names = FroschConfig.get().gallery.favorites;
        names.removeIf(s.name()::equals);
        if (on) names.add(s.name());
        starsFrom = null;
        FroschConfig.save();
    }

    /** Moves a picture into the folder of the deleted ones, or out of it again. */
    public static void move(Shot s) {
        boolean back = s.deleted();
        if (back) bin = without(bin, s);
        else all = without(all, s);
        favorites = null;
        READER.execute(() -> {
            try {
                Files.createDirectories(folder(!back));
                Files.move(s.file(), free(folder(!back), s.name()));
            } catch (IOException e) {
                FroschClient.LOG.warn("Could not move a screenshot: {}", e.toString());
                Toasts.show("The picture is still there", "It could not be moved", Icons.of(Items.ITEM_FRAME));
            }
            look(true);
        });
    }

    private static List<Shot> without(List<Shot> list, Shot s) {
        return list.stream().filter(o -> !o.equals(s)).toList();
    }

    /** A place for a file where no other one is lost. */
    private static Path free(Path folder, String name) {
        int dot = name.lastIndexOf('.');
        Path p = folder.resolve(name);
        for (int i = 2; Files.exists(p); i++) p = folder.resolve(name.substring(0, dot) + " (" + i + ")" + name.substring(dot));
        return p;
    }

    // ---------- looking into the folder (reader thread) ----------

    private static void look(boolean always) {
        try {
            long changed = changed(FOLDER) * 31 + changed(BIN);
            if (!always && changed == seen) return;
            List<Shot> now = files(false), old = files(true), fresh = new ArrayList<>();
            // a new file is left out until it is complete
            boolean writing = now.removeIf(s -> isNew(s) && !complete(s));
            LocalDateTime young = LocalDateTime.now().minusMinutes(1);
            // copied files are no new screenshots
            if (known != null) for (Shot s : now) if (isNew(s) && s.time().isAfter(young)) fresh.addFirst(s);
            boolean first = known == null;
            Set<String> names = new HashSet<>();
            for (Shot s : now) names.add(s.name());
            for (Shot s : old) names.add(s.name());
            known = names;
            seen = writing ? -1 : changed;
            Minecraft.getInstance().execute(() -> {
                all = List.copyOf(now);
                bin = List.copyOf(old);
                favorites = null;
                loaded = true;
                for (Shot s : fresh) {
                    if (FroschConfig.get().gallery.popup) GalleryPopup.show(s);
                    Moments.happened(Moments.Moment.SCREENSHOT, s.name());
                }
            });
            if (first && !now.isEmpty()) clean(now, old);
        } catch (IOException | RuntimeException e) {
            FroschClient.LOG.warn("Could not read the screenshots: {}", e.toString());
        } finally {
            looking = false;
        }
    }

    private static boolean isNew(Shot s) {
        return known == null || !known.contains(s.name());
    }

    private static long changed(Path folder) {
        try {
            return Files.getLastModifiedTime(folder).toMillis();
        } catch (IOException e) {
            return 0;
        }
    }

    private static List<Shot> files(boolean deleted) throws IOException {
        List<Shot> out = new ArrayList<>();
        // this way the size and the time come with the list of files, without asking for every single one
        Files.walkFileTree(folder(deleted), Set.of(), 1, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes a) {
                String name = file.getFileName().toString(), low = name.toLowerCase(Locale.ROOT);
                if (a.isRegularFile() && (low.endsWith(".png") || low.endsWith(".jpg") || low.endsWith(".jpeg"))) {
                    long key = name.hashCode() * 0x9E3779B97F4A7C15L ^ a.size() * 0xC2B2AE3D27D4EB4FL ^ a.lastModifiedTime().toMillis() * 0x165667B19E3779F9L;
                    out.add(new Shot(name, deleted, time(name, a), a.size(), key));
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException e) {
                return FileVisitResult.CONTINUE;
            }
        });
        // pictures of the same second end with _1, _2 ...
        out.sort(Comparator.comparing(Shot::time).thenComparing(s -> s.name().length()).thenComparing(Shot::name).reversed());
        return out;
    }

    /** Minecraft writes the time into the name. For other files it is the time of the last change. */
    private static LocalDateTime time(String name, BasicFileAttributes a) {
        if (name.length() > 19 && name.charAt(4) == '-' && name.charAt(10) == '_') {
            try {
                return LocalDateTime.of(Integer.parseInt(name, 0, 4, 10), Integer.parseInt(name, 5, 7, 10), Integer.parseInt(name, 8, 10, 10),
                        Integer.parseInt(name, 11, 13, 10), Integer.parseInt(name, 14, 16, 10), Integer.parseInt(name, 17, 19, 10));
            } catch (RuntimeException e) {
                // it only looked like a date
            }
        }
        return LocalDateTime.ofInstant(a.lastModifiedTime().toInstant(), ZoneId.systemDefault()).withNano(0);
    }

    /** False while Minecraft still writes the file: a complete PNG always ends with the same eight bytes. */
    private static boolean complete(Shot s) {
        if (!s.name().toLowerCase(Locale.ROOT).endsWith(".png") || s.time().isBefore(LocalDateTime.now().minusSeconds(20))) return true;
        try (SeekableByteChannel in = Files.newByteChannel(s.file())) {
            if (in.size() < 60) return false;
            ByteBuffer end = ByteBuffer.allocate(8);
            in.position(in.size() - 8);
            while (end.hasRemaining()) if (in.read(end) < 0) return false;
            return end.getLong(0) == 0x49454E44AE426082L;
        } catch (IOException e) {
            return false;
        }
    }

    /** Throws away the small pictures of files that are gone. */
    private static void clean(List<Shot> now, List<Shot> old) throws IOException {
        if (!Files.isDirectory(THUMBS)) return;
        Set<String> used = new HashSet<>();
        for (Shot s : now) used.add(thumb(s));
        for (Shot s : old) used.add(thumb(s));
        List<Path> gone;
        try (Stream<Path> files = Files.list(THUMBS)) {
            gone = files.filter(f -> f.getFileName().toString().matches("[0-9a-f]{16}\\.jpg") && !used.contains(f.getFileName().toString())).toList();
        }
        for (Path f : gone) Files.deleteIfExists(f);
    }

    // ---------- pictures ----------

    /** A picture on its way to the graphics card, or already there. */
    public static final class Pic {
        public final Identifier id;
        private final Shot shot;
        private final boolean big;
        /** Waits here until the game thread takes it. */
        private volatile NativeImage image;
        private volatile boolean dropped, broken;
        private volatile long used = System.currentTimeMillis();
        /** Size of the file in pixels (0 = not known), and how wide the picture is compared with its height. */
        private volatile int width, height;
        private volatile float ratio = 16 / 9f;
        private boolean ready, gone;

        private Pic(Shot shot, boolean big) {
            this.shot = shot;
            this.big = big;
            id = FroschClient.id("gallery/" + (big ? "big_" : "") + HexFormat.of().toHexDigits(shot.key()));
        }

        /** True when it can be drawn. */
        public boolean ready() {
            return ready;
        }

        /** True when the file cannot be read. */
        public boolean broken() {
            return broken;
        }

        public int width() {
            return width;
        }

        public int height() {
            return height;
        }

        public float ratio() {
            return ratio;
        }

        private void load() {
            READER.execute(() -> {
                // the player scrolled past it in the meantime
                if (System.currentTimeMillis() - used > 500) {
                    dropped = true;
                    return;
                }
                NativeImage img = null;
                try {
                    img = big ? whole() : small();
                    ratio = img.getWidth() / (float) img.getHeight();
                } catch (IOException | RuntimeException | OutOfMemoryError e) {
                    FroschClient.LOG.debug("Screenshot {}: {}", shot.name(), e.toString());
                    broken = true;
                }
                synchronized (this) {
                    if (gone && img != null) img.close();
                    else image = img;
                }
            });
        }

        private NativeImage whole() throws IOException {
            NativeImage img = read(shot.file());
            width = img.getWidth();
            height = img.getHeight();
            return shrink(img, BIG);
        }

        /** The small picture from the disk. The first time it is made out of the big one. */
        private NativeImage small() throws IOException {
            Path file = THUMBS.resolve(thumb(shot));
            if (Files.exists(file)) {
                try {
                    return decode(Files.readAllBytes(file));
                } catch (IOException e) {
                    // broken, so it is made again
                }
            }
            NativeImage img = shrink(read(shot.file()), SMALL);
            try {
                save(img, file);
            } catch (IOException e) {
                FroschClient.LOG.debug("Small picture: {}", e.toString());
            }
            return img;
        }

        /** Hands a finished picture over to the graphics card, only a few in every tick. */
        private void take() {
            if (image == null || room <= 0) return;
            room--;
            Minecraft.getInstance().getTextureManager().register(id, new CustomSky.SkyTexture(image, 0));
            image = null;
            ready = true;
        }

        private synchronized void close() {
            gone = true;
            if (image != null) image.close();
            image = null;
            if (ready) Minecraft.getInstance().getTextureManager().release(id);
            ready = false;
        }
    }

    /** The small picture for the wall. Ask for it in every frame it is on the screen: it is loaded then, and thrown away some seconds after the last time. */
    public static Pic small(Shot s) {
        return pic(s, false);
    }

    /** The whole picture in its full size. Without "load" only when it is there already, otherwise null. */
    public static Pic big(Shot s, boolean load) {
        Pic p = PICS.get(~s.key());
        return load || p != null && p.ready ? pic(s, true) : null;
    }

    private static Pic pic(Shot s, boolean big) {
        long key = big ? ~s.key() : s.key();
        Pic p = PICS.get(key);
        if (p == null) {
            PICS.put(key, p = new Pic(s, big));
            p.load();
        }
        p.used = System.currentTimeMillis();
        if (p.dropped) {
            p.dropped = false;
            p.load();
        }
        if (!p.ready) p.take();
        return p;
    }

    private static String thumb(Shot s) {
        return HexFormat.of().toHexDigits(s.key()) + ".jpg";
    }

    /** Reads a screenshot. Minecraft saves PNG, other programs also JPEG. */
    public static NativeImage read(Path file) throws IOException {
        byte[] d = Files.readAllBytes(file);
        if (d.length < 24 || (d[0] & 0xFF) != 0x89 || d[1] != 'P') return decode(d);
        ByteBuffer head = ByteBuffer.wrap(d);
        if ((long) head.getInt(16) * head.getInt(20) > 120_000_000) throw new IOException("too big");
        return NativeImage.read(d);
    }

    /** Reads a JPEG or PNG. */
    public static NativeImage decode(byte[] data) throws IOException {
        BufferedImage b = ImageIO.read(new ByteArrayInputStream(data));
        if (b == null) throw new IOException("not a picture");
        int w = b.getWidth(), h = b.getHeight();
        return image(b.getRGB(0, 0, w, h, null, 0, w), w, h);
    }

    private static NativeImage image(int[] pixels, int w, int h) {
        NativeImage img = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) img.setPixel(x, y, pixels[y * w + x] | 0xFF000000);
        return img;
    }

    /** Packs a picture as JPEG. quality goes from 0 to 1. */
    public static byte[] jpeg(NativeImage img, float quality) throws IOException {
        return jpeg(img.getPixels(), img.getWidth(), img.getHeight(), quality);
    }

    /** The same with rows of colors. */
    public static byte[] jpeg(int[] pixels, int w, int h, float quality) throws IOException {
        BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        b.setRGB(0, 0, w, h, pixels, 0, w);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        try (MemoryCacheImageOutputStream out = new MemoryCacheImageOutputStream(bytes)) {
            ImageWriteParam how = writer.getDefaultWriteParam();
            how.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            how.setCompressionQuality(quality);
            // the same picture in fewer bytes
            how.setProgressiveMode(ImageWriteParam.MODE_DEFAULT);
            writer.setOutput(out);
            writer.write(null, new IIOImage(b, null, null), how);
        } finally {
            writer.dispose();
        }
        return bytes.toByteArray();
    }

    private static void save(NativeImage img, Path file) throws IOException {
        byte[] bytes = jpeg(img, 0.75f);
        Files.createDirectories(THUMBS);
        // under another name first, so there is never half a picture
        Path fresh = THUMBS.resolve("new.tmp");
        Files.write(fresh, bytes);
        Files.move(fresh, file, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Makes a picture so small that no side is longer than max: every new pixel is the average of the old ones below it. */
    public static NativeImage shrink(NativeImage img, int max) {
        int w = img.getWidth(), h = img.getHeight(), side = Math.max(w, h);
        if (side <= max) return img;
        int nw = Math.max(1, Math.round(w * max / (float) side)), nh = Math.max(1, Math.round(h * max / (float) side));
        int[] from = img.getPixels(), out = new int[nw * nh];
        img.close();
        float kx = w / (float) nw, ky = h / (float) nh;
        float[] sum = new float[nw * 3];
        for (int y = 0; y < nh; y++) {
            Arrays.fill(sum, 0);
            float top = y * ky, bottom = Math.min(h, top + ky);
            for (int sy = (int) top; sy < bottom; sy++) {
                float wy = (Math.min(bottom, sy + 1) - Math.max(top, sy)) / (kx * ky);
                for (int x = 0; x < nw; x++) {
                    float left = x * kx, right = Math.min(w, left + kx), r = 0, g = 0, b = 0;
                    for (int sx = (int) left; sx < right; sx++) {
                        float wx = Math.min(right, sx + 1) - Math.max(left, sx);
                        int p = from[sy * w + sx];
                        r += wx * (p >> 16 & 255);
                        g += wx * (p >> 8 & 255);
                        b += wx * (p & 255);
                    }
                    sum[x * 3] += r * wy;
                    sum[x * 3 + 1] += g * wy;
                    sum[x * 3 + 2] += b * wy;
                }
            }
            for (int x = 0; x < nw; x++) out[y * nw + x] = part(sum[x * 3]) << 16 | part(sum[x * 3 + 1]) << 8 | part(sum[x * 3 + 2]);
        }
        return image(out, nw, nh);
    }

    private static int part(float v) {
        return Math.max(0, Math.min(255, Math.round(v)));
    }
}
