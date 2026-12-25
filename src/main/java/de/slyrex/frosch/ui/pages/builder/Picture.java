package de.slyrex.frosch.ui.pages.builder;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.Arrays;

/** A picture made of single pixels. It is painted when something changes, and after that it is only shown. */
final class Picture {
    /** Two pictures in turn, because the last one may still wait to be drawn in this frame. */
    private final Identifier one, two;
    private Identifier id;
    private boolean ready;
    int w, h;
    /** The colors, row by row. */
    int[] pixels = {};

    Picture(String name) {
        one = Identifier.fromNamespaceAndPath(FroschClient.MOD_ID, "builder_" + name);
        two = Identifier.fromNamespaceAndPath(FroschClient.MOD_ID, "builder_" + name + "_2");
    }

    /** Starts with an empty picture of this size. */
    void start(int w, int h) {
        if (this.w == w && this.h == h) {
            Arrays.fill(pixels, 0);
            return;
        }
        this.w = w;
        this.h = h;
        pixels = new int[w * h];
        ready = false;
    }

    /** Gives the finished picture to the graphics card. */
    void done() {
        NativeImage image = new NativeImage(w, h, false);
        for (int i = 0; i < pixels.length; i++) image.setPixel(i % w, i / w, pixels[i]);
        id = id == one ? two : one;
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "frosch-builder", image));
        ready = true;
    }

    void show(float x1, float y1, float x2, float y2) {
        show(x1, y1, x2, y2, 0, 0, 1, 1);
    }

    /** Shows a part of the picture; u and v go from 0 to 1. */
    void show(float x1, float y1, float x2, float y2, float u1, float v1, float u2, float v2) {
        if (ready) Gfx.picture(id, x1, y1, x2, y2, u1, v1, u2, v2, 0xFFFFFFFF);
    }
}
