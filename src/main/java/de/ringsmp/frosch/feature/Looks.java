package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.util.concurrent.ThreadLocalRandom;

/** Hit color, totem particle colors and sky color. Purely visual, client side. */
public final class Looks {
    public static final String[] TOTEM_STYLES = {"Vanilla", "Frog", "Gold", "Ruby", "Ice", "Purple", "Rainbow"};
    private static final int[][] TOTEM_PALETTES = {
            {},
            {0x3DDC84, 0xB8F5C8, 0x1E8C4E},
            {0xFFD166, 0xFFF1B8, 0xE0A100},
            {0xFF4D5E, 0xFFA3AD, 0xB3001B},
            {0x7FD8FF, 0xE0F7FF, 0x2E9BD6},
            {0xB57FFF, 0xE4D1FF, 0x7A2EE6},
            {},
    };
    public static final String[] COLOR_NAMES = {"Frog green", "Mint", "Gold", "Ruby", "Ice", "Purple", "Pink", "White"};
    public static final int[] COLORS = {0x3DDC84, 0x7FD8B0, 0xFFD166, 0xFF4D5E, 0x7FD8FF, 0xB57FFF, 0xFF8FD1, 0xF4F4F4};

    /** Set by the OverlayTexture mixin. */
    public static DynamicTexture overlay;

    private Looks() {
    }

    /** Rewrites the red hurt overlay rows of the entity overlay texture. */
    public static void applyHitColor() {
        if (overlay == null || overlay.getPixels() == null) return;
        FroschConfig c = FroschConfig.get();
        int color = c.hitColorEnabled
                ? (Math.max(0, Math.min(255, c.hitColorAlpha)) << 24) | (c.hitColor & 0xFFFFFF)
                : 0xB2FF0000;
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) overlay.getPixels().setPixel(x, y, color);
        }
        overlay.upload();
    }

    /** null = keep vanilla colors */
    public static float[] totemColor() {
        int style = FroschConfig.get().totemColors;
        if (style <= 0 || style >= TOTEM_STYLES.length) return null;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        int rgb;
        if (style == 6) {
            rgb = java.awt.Color.HSBtoRGB(r.nextFloat(), 0.75f, 1f) & 0xFFFFFF;
        } else {
            int[] pal = TOTEM_PALETTES[style];
            rgb = pal[r.nextInt(pal.length)];
        }
        return new float[]{((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f};
    }

    /** Blends an ARGB sky color with the chosen sky color. */
    public static int blendSky(int argb) {
        FroschConfig c = FroschConfig.get();
        if (!c.skyEnabled) return argb;
        float t = Math.max(0, Math.min(100, c.skyStrength)) / 100f;
        int a = argb >>> 24;
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        // keep day/night brightness of the original sky
        float lum = Math.max(r, Math.max(g, b)) / 255f;
        int tr = (int) (((c.skyColor >> 16) & 255) * lum), tg = (int) (((c.skyColor >> 8) & 255) * lum), tb = (int) ((c.skyColor & 255) * lum);
        r = (int) (r + (tr - r) * t);
        g = (int) (g + (tg - g) * t);
        b = (int) (b + (tb - b) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void blendFog(org.joml.Vector4f fog) {
        FroschConfig c = FroschConfig.get();
        if (!c.skyEnabled) return;
        float t = Math.max(0, Math.min(100, c.skyStrength)) / 100f * 0.7f;
        float lum = Math.max(fog.x, Math.max(fog.y, fog.z));
        float tr = ((c.skyColor >> 16) & 255) / 255f * lum, tg = ((c.skyColor >> 8) & 255) / 255f * lum, tb = (c.skyColor & 255) / 255f * lum;
        fog.set(fog.x + (tr - fog.x) * t, fog.y + (tg - fog.y) * t, fog.z + (tb - fog.z) * t, fog.w);
    }
}
