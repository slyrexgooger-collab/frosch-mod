package de.slyrex.frosch.phone;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.feature.Gallery;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.util.Util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * The two cameras of a video call. The back one shows what the player sees. The front one shows the player the way
 * F5 does: for that the world is drawn once more, some times a second. The graphics card makes the pictures small,
 * the rest happens in the background, so the game does not wait. No HUD, no chat and no menus are on them.
 */
public final class Cam {
    /** How wide the pictures of the back camera are, and how big those of the front camera, which are square. */
    private static final int[] WIDTH = {224, 320, 448}, SIDE = {224, 304, 400}, RATE = {6, 12, 20};
    private static final float[] QUALITY = {0.35f, 0.45f, 0.5f};
    /** Bytes in one second. The server takes 160 KB, so there is always room for the voice. */
    private static final double[] BUDGET = {110_000, 110_000, 140_000};
    /** At most every how many frames a picture is taken, and drawing the world for the front camera gets at most one part in so many of the time. */
    private static final double[] FRAMES = {5, 5, 2.5}, SHARE = {20, 20, 8};
    /** How far the quality may go down so that more pictures fit. */
    private static final float[] LEAST = {1, 1, 0.7f};
    private static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris");
    /** Sodium looks for the visible parts of the world in its own way. */
    public static final boolean SODIUM = FabricLoader.getInstance().isModLoaded("sodium");

    /** The picture, and the same twice as big: the screen gets smaller in two steps, so that thin lines do not flicker. */
    private static GpuTexture small, half;
    private static GpuTextureView view, halfView;
    private static GpuBuffer buffer;
    private static int width, height;
    /** True while a picture is on its way out of the graphics card or being packed. */
    private static volatile boolean busy;
    private static volatile int size;
    /** Gets higher while there is room for more bytes, so simple pictures are sharper, and lower when they are too big. */
    private static volatile float sharp = 1;
    /** How many seconds the game needs to draw the world for the front camera. */
    private static double cost;
    private static long last;
    /** When the last own picture was ready, and when the player looked at it. */
    private static volatile long taken, looked;
    /** True while the world is drawn for the front camera. */
    private static boolean front;
    private static boolean broken;
    /** The own picture, for the small box in the corner. */
    static final Pictures.Pic MINE = Pictures.empty();

    private Cam() {
    }

    // ---------- photos ----------

    /** A photo that is taken at the end of the next picture: its box in pixels (null = everything), and what happens after it is saved. */
    private static float[] box;
    private static Consumer<Path> wants;

    static void photo(float[] part, Consumer<Path> done) {
        box = part;
        wants = done;
    }

    private static void shoot(RenderTarget screen) {
        Consumer<Path> done = wants;
        float[] part = box;
        wants = null;
        Screenshot.takeScreenshot(screen, image -> Util.ioPool().execute(() -> {
            try (NativeImage all = image; NativeImage cut = part == null ? null : cut(all, part)) {
                Path folder = Minecraft.getInstance().gameDirectory.toPath().resolve(Screenshot.SCREENSHOT_DIR);
                Files.createDirectories(folder);
                String name = Util.getFilenameFormattedDateTime();
                Path file = folder.resolve(name + ".png");
                for (int i = 1; Files.exists(file); i++) file = folder.resolve(name + "_" + i + ".png");
                (cut == null ? all : cut).writeToFile(file);
                Path saved = file;
                Minecraft.getInstance().execute(() -> done.accept(saved));
            } catch (IOException | RuntimeException e) {
                FroschClient.LOG.warn("Frog-Phone: the photo could not be saved", e);
            }
        }));
    }

    private static NativeImage cut(NativeImage all, float[] part) {
        int x = Math.max(0, Math.round(part[0])), y = Math.max(0, Math.round(part[1]));
        int w = Math.max(1, Math.min(all.getWidth(), Math.round(part[2])) - x), h = Math.max(1, Math.min(all.getHeight(), Math.round(part[3])) - y);
        NativeImage out = new NativeImage(w, h, false);
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) out.setPixel(i, j, all.getPixel(x + i, y + j));
        return out;
    }

    // ---------- video ----------

    /** The game slows down when no key was pressed for a minute. Who stands and talks is still there. */
    public static boolean keepsAwake() {
        return Calls.active();
    }

    /** True while the world is drawn for the front camera, and not for the player. */
    public static boolean drawsFront() {
        return front;
    }

    /** True when the front camera shows real pictures. Otherwise the others see the figure, the same as in older versions. */
    static boolean films() {
        return System.nanoTime() - taken < 2_000_000_000L;
    }

    /** The camera that is on. The app FrogTime shows the front camera without a call, and nobody else gets those pictures. */
    private static int camera() {
        return Calls.active() ? Calls.camera() : System.nanoTime() - looked < 300_000_000L ? Calls.FRONT : Calls.NO_CAMERA;
    }

    /** Draws what the own camera shows. */
    static void mine(float x1, float y1, float x2, float y2, float r) {
        looked = System.nanoTime();
        if (camera() != Calls.BACK && !films()) Selfie.mine(x1, y1, x2, y2, r);
        else {
            Gfx.round(x1, y1, x2, y2, r, 0xFF1A1C22);
            MINE.draw(x1, y1, x2, y2, r, 0xFFFFFFFF);
        }
    }

    /** Whether somebody looks at the pictures and it is time for the next one. */
    private static boolean due() {
        if (busy || Line.full() || Calls.active() && !Calls.watched() && !Phone.showsVideo()) return false;
        int q = quality();
        double frame = 1.0 / Math.max(10, Minecraft.getInstance().getFps());
        // half a frame earlier, or 20 pictures at 60 frames would often miss their frame and become 15
        double rate = 1.0 / RATE[q] - (q == 2 ? frame / 2 : 0);
        double wait = Math.max(Math.max(rate, FRAMES[q] * frame), Math.max(size / BUDGET[q], camera() == Calls.FRONT ? cost * SHARE[q] : 0));
        return System.nanoTime() - last >= wait * 1e9;
    }

    private static int quality() {
        return Line.slow() ? 0 : Math.max(0, Math.min(2, FroschConfig.get().phone.quality));
    }

    /** Called before the normal picture. Draws the world for the front camera first; the normal picture goes over it. True when it did. */
    public static boolean before(Runnable world) {
        Minecraft mc = Minecraft.getInstance();
        CameraType now = mc.options.getCameraType();
        // in this view the normal picture is the right one already
        if (broken || camera() != Calls.FRONT || now == CameraType.THIRD_PERSON_FRONT || mc.getCameraEntity() != mc.player || !due() || shaders()) return false;
        front = true;
        long began = System.nanoTime();
        mc.gameRenderer.setRenderBlockOutline(false);
        try {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            world.run();
        } catch (RuntimeException e) {
            FroschClient.LOG.error("Frog-Phone: the front camera does not work", e);
            broken = true;
        } finally {
            mc.options.setCameraType(now);
            mc.gameRenderer.setRenderBlockOutline(true);
            front = false;
        }
        // one slow picture alone does not count much
        cost += (Math.min(0.05, (System.nanoTime() - began) / 1e9) - cost) * 0.2;
        return true;
    }

    /** Shaders remember the last picture for their light and shadows. Another one in between would make them flicker. */
    private static boolean shaders() {
        if (!IRIS) return false;
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            return (boolean) api.getMethod("isShaderPackInUse").invoke(api.getMethod("getInstance").invoke(null));
        } catch (ReflectiveOperationException | LinkageError e) {
            return true;
        }
    }

    /** Called when the world is drawn and nothing lies on top of it yet. */
    public static void frame() {
        Minecraft mc = Minecraft.getInstance();
        if (wants != null && !front) shoot(mc.gameRenderer.mainRenderTarget());
        int camera = camera();
        if (!front && (camera == Calls.NO_CAMERA || camera == Calls.FRONT && (broken || mc.options.getCameraType() != CameraType.THIRD_PERSON_FRONT) || !due())) return;
        last = System.nanoTime();
        try {
            take(mc.gameRenderer.mainRenderTarget(), camera, quality());
        } catch (RuntimeException e) {
            FroschClient.LOG.error("Frog-Phone: the camera does not work", e);
            busy = false;
            if (camera == Calls.BACK) Calls.camera(Calls.NO_CAMERA);
            else broken = true;
        }
    }

    private static void take(RenderTarget screen, int camera, int q) {
        if (screen.getColorTextureView() == null) return;
        // the whole picture gets w and h, and this part of it is sent
        int w, h, cw, ch, x = 0, y = 0;
        if (camera == Calls.BACK) {
            w = cw = WIDTH[q];
            h = ch = Math.max(64, Math.min(w * 2, Math.round(w * screen.height / (float) screen.width))) / 4 * 4;
        } else {
            // a square around the player. They are equally big in it with every field of view
            double part = Math.min(Math.min(1, screen.width / (double) screen.height), 0.49 / Math.tan(Math.toRadians(Minecraft.getInstance().options.fov().get()) / 2));
            h = (int) Math.min(screen.height, Math.round(SIDE[q] / part));
            w = Math.round(h * screen.width / (float) screen.height);
            cw = ch = Math.max(64, (int) Math.round(h * part)) / 4 * 4;
            x = Math.max(0, (w - cw) / 2);
            // the eyes are in the middle of the screen: a little lower the whole body can be seen. The lowest line is number 0
            y = Math.max(0, Math.round((h - ch) / 2f - 0.13f * ch));
        }
        GpuDevice device = RenderSystem.getDevice();
        if (small == null || width != w || height != h) {
            free();
            width = w;
            height = h;
            small = device.createTexture("Frog-Phone camera", GpuTexture.USAGE_COPY_SRC | GpuTexture.USAGE_RENDER_ATTACHMENT, GpuFormat.RGBA8_UNORM, w, h, 1, 1);
            view = device.createTextureView(small);
            half = device.createTexture("Frog-Phone camera, first step", GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_RENDER_ATTACHMENT, GpuFormat.RGBA8_UNORM, 2 * w, 2 * h, 1, 1);
            halfView = device.createTextureView(half);
            // the game wants room for the whole picture, even when only a part of it is copied
            buffer = device.createBuffer(() -> "Frog-Phone camera", GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST, w * h * 4L);
        }
        busy = true;
        CommandEncoder encoder = device.createCommandEncoder();
        copy(encoder, screen.getColorTextureView(), halfView);
        copy(encoder, halfView, view);
        GpuBuffer from = buffer;
        encoder.copyTextureToBuffer(small, from, 0, 0, x, y, cw, ch);
        RenderSystem.queueFencedTask(() -> read(from, cw, ch, q, camera));
    }

    private static void copy(CommandEncoder encoder, GpuTextureView from, GpuTextureView to) {
        try (RenderPass pass = encoder.createRenderPass(() -> "Frog-Phone camera", RenderPassLayouts.COLOR_ONLY, to)) {
            RenderSystem.bindDefaultUniforms(pass);
            pass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.TRACY_BLIT, pass.activeSubpass()));
            pass.setUniform("InSampler", from, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            pass.draw(3, 1, 0, 0);
        }
    }

    /** The picture has arrived in the memory of the computer. */
    private static void read(GpuBuffer from, int w, int h, int q, int camera) {
        if (from.isClosed()) {
            busy = false;
            return;
        }
        byte[] b = new byte[w * h * 4];
        try (GpuBufferSlice.MappedView data = from.map(true, false)) {
            data.data().get(0, b);
        }
        Util.backgroundExecutor().execute(() -> {
            try {
                int[] pixels = new int[w * h];
                // the lowest line comes first
                for (int y = 0; y < h; y++) for (int x = 0, at = (h - 1 - y) * w * 4; x < w; x++, at += 4) pixels[y * w + x] = (b[at] & 255) << 16 | (b[at + 1] & 255) << 8 | b[at + 2] & 255;
                byte[] jpeg = Gallery.jpeg(pixels, w, h, QUALITY[q] * sharp);
                double fits = BUDGET[q] / RATE[q];
                float next = jpeg.length > fits ? sharp * 0.92f : jpeg.length < fits * 0.85 ? sharp * 1.03f : sharp;
                sharp = q == 0 ? 1 : Math.clamp(next, LEAST[q], 1.6f);
                byte[] piece = new byte[jpeg.length + 1];
                piece[0] = Calls.PICTURE;
                System.arraycopy(jpeg, 0, piece, 1, jpeg.length);
                size = piece.length;
                if (camera() == camera) {
                    if (Calls.active() && Calls.watched()) Line.media(piece);
                    if (!Calls.active() || Phone.showsVideo()) MINE.set(Gallery.decode(jpeg));
                    taken = System.nanoTime();
                }
            } catch (IOException | RuntimeException e) {
                FroschClient.LOG.debug("Frog-Phone: camera {}", e.toString());
            } finally {
                busy = false;
            }
        });
    }

    /** A picture of somebody else: the bytes after their number and the kind. */
    static void show(Pictures.Pic film, byte[] b) {
        byte[] jpeg = Arrays.copyOfRange(b, 2, b.length);
        Util.backgroundExecutor().execute(() -> {
            try {
                // looks at the size first, so that nobody can send a tiny file with a giant picture
                try (var in = javax.imageio.ImageIO.createImageInputStream(new ByteArrayInputStream(jpeg))) {
                    var readers = javax.imageio.ImageIO.getImageReaders(in);
                    if (!readers.hasNext()) return;
                    var reader = readers.next();
                    reader.setInput(in);
                    boolean big = reader.getWidth(0) > 1024 || reader.getHeight(0) > 1024;
                    reader.dispose();
                    if (big) return;
                }
                film.set(Gallery.decode(jpeg));
            } catch (IOException | RuntimeException e) {
                FroschClient.LOG.debug("Frog-Phone: picture {}", e.toString());
            }
        });
    }

    static void stop() {
        MINE.close();
        free();
    }

    private static void free() {
        if (small == null) return;
        view.close();
        small.close();
        halfView.close();
        half.close();
        buffer.close();
        small = null;
    }
}
