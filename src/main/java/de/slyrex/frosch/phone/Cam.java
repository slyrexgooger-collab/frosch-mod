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
import de.slyrex.frosch.feature.Gallery;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.util.Util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * The back camera of a video call: some times a second a small picture of what the player sees. The graphics card
 * makes it small, the rest happens in the background, so the game does not wait. No HUD, no chat and no menus are on it.
 */
public final class Cam {
    private static final int[] WIDTH = {224, 320, 448}, RATE = {5, 8, 10};
    private static final float[] QUALITY = {0.35f, 0.45f, 0.55f};

    private static GpuTexture small;
    private static GpuTextureView view;
    private static GpuBuffer buffer;
    private static int width, height;
    /** True while a picture is on its way out of the graphics card or being packed. */
    private static volatile boolean busy;
    private static long last;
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

    /** Called when the world is drawn and nothing lies on top of it yet. */
    public static void frame() {
        if (wants != null) shoot(Minecraft.getInstance().gameRenderer.mainRenderTarget());
        if (Calls.camera() != Calls.BACK || !Calls.active() || busy) return;
        int q = Math.max(0, Math.min(2, FroschConfig.get().phone.quality));
        long now = System.nanoTime();
        if (now - last < 1_000_000_000L / RATE[q] || !Calls.watched() && !Phone.showsVideo()) return;
        last = now;
        try {
            take(Minecraft.getInstance().gameRenderer.mainRenderTarget(), WIDTH[q], QUALITY[q]);
        } catch (RuntimeException e) {
            FroschClient.LOG.error("Frog-Phone: the camera does not work", e);
            busy = false;
            Calls.camera(Calls.NO_CAMERA);
        }
    }

    private static void take(RenderTarget screen, int w, float quality) {
        if (screen.getColorTextureView() == null) return;
        int h = Math.max(64, Math.min(w * 2, Math.round(w * screen.height / (float) screen.width))) / 4 * 4;
        GpuDevice device = RenderSystem.getDevice();
        if (small == null || width != w || height != h) {
            free();
            width = w;
            height = h;
            small = device.createTexture("Frog-Phone camera", GpuTexture.USAGE_COPY_SRC | GpuTexture.USAGE_RENDER_ATTACHMENT, GpuFormat.RGBA8_UNORM, w, h, 1, 1);
            view = device.createTextureView(small);
            buffer = device.createBuffer(() -> "Frog-Phone camera", GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST, w * h * 4L);
        }
        busy = true;
        CommandEncoder encoder = device.createCommandEncoder();
        try (RenderPass pass = encoder.createRenderPass(() -> "Frog-Phone camera", RenderPassLayouts.COLOR_ONLY, view)) {
            RenderSystem.bindDefaultUniforms(pass);
            pass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.TRACY_BLIT, pass.activeSubpass()));
            pass.setUniform("InSampler", screen.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            pass.draw(3, 1, 0, 0);
        }
        GpuBuffer from = buffer;
        encoder.copyTextureToBuffer(small, from, 0, 0);
        RenderSystem.queueFencedTask(() -> read(from, w, h, quality));
    }

    /** The picture has arrived in the memory of the computer. */
    private static void read(GpuBuffer from, int w, int h, float quality) {
        if (from.isClosed()) {
            busy = false;
            return;
        }
        int[] pixels = new int[w * h];
        try (GpuBufferSlice.MappedView data = from.map(true, false)) {
            ByteBuffer b = data.data();
            // the lowest line comes first
            for (int y = 0; y < h; y++) for (int x = 0, at = (h - 1 - y) * w * 4; x < w; x++, at += 4) pixels[y * w + x] = (b.get(at) & 255) << 16 | (b.get(at + 1) & 255) << 8 | b.get(at + 2) & 255;
        }
        Util.backgroundExecutor().execute(() -> {
            try {
                byte[] jpeg = Gallery.jpeg(pixels, w, h, quality);
                byte[] piece = new byte[jpeg.length + 1];
                piece[0] = Calls.PICTURE;
                System.arraycopy(jpeg, 0, piece, 1, jpeg.length);
                if (Calls.camera() == Calls.BACK) {
                    if (Calls.watched()) Line.media(piece);
                    if (Phone.showsVideo()) MINE.set(Gallery.decode(jpeg));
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
        buffer.close();
        small = null;
    }
}
