package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.TextureResources;

import java.util.function.IntBinaryOperator;

/**
 * One picture that holds every letter and icon of the menu. They are drawn once at the exact pixel
 * size they are shown in, so text stays sharp at every GUI scale and a whole page is one draw call.
 */
final class Atlas {
    static final int SIZE = 1024;
    /** Middle of a white spot: plain shapes use it as their "texture". */
    static final float WHITE = 2f / SIZE;
    private static final int GLOW = 64;

    /** Place in the picture plus the offset from the pen position (letters only), all in pixels. */
    record Cell(int x, int y, int w, int h, int left, int top) {
    }

    private static final Long2ObjectOpenHashMap<Cell> CELLS = new Long2ObjectOpenHashMap<>();
    /** Open shelf per height class (4 pixels each): x and y of the next free spot. */
    private static final int[] SHELF_X = new int[SIZE / 4 + 1], SHELF_Y = new int[SIZE / 4 + 1];
    private static final Cell EMPTY = new Cell(0, 0, 0, 0, 0, 0);
    private static int nextY;
    private static boolean dirty;
    private static Cell glow;

    private static NativeImage image;
    private static TextureResources texture;
    private static TextureSetup setup;

    private Atlas() {
    }

    static TextureSetup setup() {
        return setup;
    }

    /**
     * Called before something is drawn. Only a new frame may start over, because everything that was
     * already drawn in this one still looks for its letters at the old places.
     */
    static void begin(boolean newFrame) {
        if (texture == null) {
            image = new NativeImage(SIZE, SIZE, true);
            texture = TextureResources.from2dImage(() -> "Frosch menu", image, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            setup = TextureSetup.singleTexture(texture.textureView(), texture.sampler());
            reset();
        } else if (newFrame && nextY > SIZE * 0.85f) reset();
    }

    private static NativeImage pixels() {
        return image;
    }

    static void upload() {
        if (!dirty) return;
        dirty = false;
        image.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), texture.texture());
    }

    /** Starts over with an empty picture (first use, or no room left). */
    private static void reset() {
        CELLS.clear();
        java.util.Arrays.fill(SHELF_X, SIZE);
        pixels().fillRect(0, 0, SIZE, SIZE, 0x00FFFFFF);
        pixels().fillRect(0, 0, 4, 4, 0xFFFFFFFF);
        nextY = 5;
        glow = add(-1, GLOW, GLOW, 0, 0, (x, y) -> {
            float d = (float) Math.hypot(x + 0.5f - GLOW / 2f, y + 0.5f - GLOW / 2f) / (GLOW / 2f);
            float a = Math.max(0, 1 - d);
            return Math.round(255 * a * a * (3 - 2 * a));
        });
        dirty = true;
    }

    static Cell glow() {
        return glow;
    }

    static Cell get(long key) {
        return CELLS.get(key);
    }

    /** Copies a picture of coverage values (0-255) into the atlas. */
    static Cell add(long key, int w, int h, int left, int top, IntBinaryOperator coverage) {
        Cell c = w <= 0 || h <= 0 ? EMPTY : place(w, h, left, top);
        if (c == null) return EMPTY; // no room: the atlas starts over in the next frame, see begin
        NativeImage img = pixels();
        for (int y = 0; y < c.h; y++) {
            for (int x = 0; x < c.w; x++) {
                int a = Math.max(0, Math.min(255, coverage.applyAsInt(x, y)));
                if (a > 0) img.setPixel(c.x + x, c.y + y, a << 24 | 0xFFFFFF);
            }
        }
        dirty = true;
        CELLS.put(key, c);
        return c;
    }

    private static Cell place(int w, int h, int left, int top) {
        int shelf = (h + 1 + 3) / 4;
        if (shelf >= SHELF_X.length || w + 1 > SIZE) return null;
        if (SHELF_X[shelf] + w + 1 > SIZE) {
            if (nextY + shelf * 4 > SIZE) return null;
            SHELF_X[shelf] = 0;
            SHELF_Y[shelf] = nextY;
            nextY += shelf * 4;
        }
        Cell c = new Cell(SHELF_X[shelf], SHELF_Y[shelf], w, h, left, top);
        SHELF_X[shelf] += w + 1;
        return c;
    }
}
