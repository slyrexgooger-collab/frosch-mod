package de.slyrex.frosch.phone;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.feature.Gallery;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;

/** Pictures from messages and calls as textures. */
final class Pictures {
    /** A message may carry this much; as text it gets a third longer. */
    private static final int MOST = 64_000;

    static final class Pic {
        final Identifier id;
        private NativeImage fresh;
        private boolean ready, broken;
        private long used = System.currentTimeMillis();
        private float ratio = 16 / 9f;

        private Pic(String name) {
            id = FroschClient.id("phone/" + name);
        }

        /** True as soon as there is something to draw. */
        boolean ready() {
            return ready || fresh != null;
        }

        boolean broken() {
            return broken;
        }

        float ratio() {
            return ratio;
        }

        /** Shows other pixels from now on. Can be called from any thread. */
        void set(NativeImage image) {
            Minecraft.getInstance().execute(() -> {
                if (fresh != null) fresh.close();
                fresh = image;
            });
        }

        /** Called in the frame it is drawn in: hands new pixels to the graphics card. */
        private void take() {
            used = System.currentTimeMillis();
            if (fresh == null) return;
            NativeImage image = fresh;
            fresh = null;
            ratio = image.getWidth() / (float) image.getHeight();
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "frosch-phone", image));
            ready = true;
        }

        void close() {
            if (fresh != null) fresh.close();
            fresh = null;
            if (ready) Minecraft.getInstance().getTextureManager().release(id);
            ready = false;
        }

        /** Fills a box with round corners; what does not fit is cut off. */
        void draw(float x1, float y1, float x2, float y2, float r, int color) {
            take();
            if (!ready) return;
            float box = (x2 - x1) / (y2 - y1), u = 0, v = 0;
            if (ratio > box) u = (1 - box / ratio) / 2;
            else v = (1 - ratio / box) / 2;
            round(id, x1, y1, x2, y2, r, u, v, 1 - u, 1 - v, color);
        }
    }

    private static final Map<Path, Pic> FILES = new HashMap<>();
    private static int count;

    private Pictures() {
    }

    static Pic empty() {
        return new Pic("live" + count++);
    }

    /** A picture on the disk. It is loaded in the background and forgotten when nobody looks at it anymore. */
    static Pic file(Path file) {
        Pic p = FILES.get(file);
        if (p != null) {
            p.used = System.currentTimeMillis();
            return p;
        }
        Pic pic = new Pic("file" + count++);
        FILES.put(file, pic);
        Util.ioPool().execute(() -> {
            try {
                pic.set(Gallery.shrink(Gallery.read(file), 800));
            } catch (IOException | RuntimeException e) {
                pic.broken = true;
            }
        });
        return pic;
    }

    /** A picture whose file is still being written. */
    static void put(Path file, byte[] jpeg) {
        Pic pic = new Pic("file" + count++);
        Pic old = FILES.put(file, pic);
        if (old != null) old.close();
        Util.backgroundExecutor().execute(() -> {
            try {
                pic.set(Gallery.decode(jpeg));
            } catch (IOException | RuntimeException e) {
                pic.broken = true;
            }
        });
    }

    static void bytes(Path file, Consumer<byte[]> then) {
        Util.ioPool().execute(() -> {
            try {
                byte[] b = Files.readAllBytes(file);
                Minecraft.getInstance().execute(() -> then.accept(b));
            } catch (IOException e) {
                FroschClient.LOG.debug("Frog-Phone: picture {}", e.toString());
            }
        });
    }

    /** Makes a screenshot small enough for a message. */
    static void pack(Path file, Consumer<byte[]> then, Runnable problem) {
        Util.ioPool().execute(() -> {
            try (NativeImage img = Gallery.shrink(Gallery.read(file), 560)) {
                byte[] jpeg = null;
                for (float q = 0.72f; q > 0.1f && (jpeg == null || jpeg.length > MOST); q -= 0.12f) jpeg = Gallery.jpeg(img, q);
                byte[] done = jpeg;
                Minecraft.getInstance().execute(() -> then.accept(done));
            } catch (IOException | RuntimeException e) {
                Minecraft.getInstance().execute(problem);
            }
        });
    }

    /** Throws away what was not looked at for some seconds. */
    static void tick() {
        long now = System.currentTimeMillis();
        for (Iterator<Pic> i = FILES.values().iterator(); i.hasNext(); ) {
            Pic p = i.next();
            if (now - p.used < 20_000) continue;
            p.close();
            i.remove();
        }
    }

    /** A part of a picture in a box with round corners, made of thin stripes at the top and at the bottom. */
    static void round(Identifier id, float x1, float y1, float x2, float y2, float r, float u1, float v1, float u2, float v2, int color) {
        r = Math.min(r, Math.min(x2 - x1, y2 - y1) / 2);
        int n = r < 0.5f ? 0 : 10;
        float w = x2 - x1, h = y2 - y1, ku = (u2 - u1) / w, kv = (v2 - v1) / h;
        Gfx.picture(id);
        for (int i = 0; i < n; i++) {
            float a = r * i / n, b = r * (i + 1) / n, ia = r - (float) Math.sqrt(r * r - (r - a) * (r - a)), ib = r - (float) Math.sqrt(Math.max(0, r * r - (r - b) * (r - b)));
            stripe(x1, y1, u1, v1, ku, kv, w, a, b, ia, ib, color);
            stripe(x1, y1, u1, v1, ku, kv, w, h - b, h - a, ib, ia, color);
        }
        stripe(x1, y1, u1, v1, ku, kv, w, n == 0 ? 0 : r, n == 0 ? h : h - r, 0, 0, color);
        Gfx.picture(null);
    }

    /** One stripe from height a to b; its sides start ia and ib further inside. */
    private static void stripe(float x, float y, float u, float v, float ku, float kv, float w, float a, float b, float ia, float ib, int color) {
        Gfx.corner(x + ia, y + a, u + ia * ku, v + a * kv, color);
        Gfx.corner(x + ib, y + b, u + ib * ku, v + b * kv, color);
        Gfx.corner(x + w - ib, y + b, u + (w - ib) * ku, v + b * kv, color);
        Gfx.corner(x + w - ia, y + a, u + (w - ia) * ku, v + a * kv, color);
    }
}
