package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;

import java.util.Random;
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
    public static final int[] COLORS = {0x3DDC84, 0x7FD8B0, 0xFFD166, 0xFF4D5E, 0x7FD8FF, 0xB57FFF, 0xFF8FD1, 0xF4F4F4};

    /** Set by the OverlayTexture mixin. */
    public static com.mojang.renderpearl.api.textures.GpuTexture overlay;

    private Looks() {
    }

    /** Rewrites the red hurt overlay rows of the entity overlay texture. */
    public static void applyHitColor() {
        if (overlay == null || overlay.isClosed()) return;
        FroschConfig c = FroschConfig.get();
        int color = c.hitColorEnabled
                ? (Math.max(0, Math.min(255, c.hitColorAlpha)) << 24) | (c.hitColor & 0xFFFFFF)
                : 0xB2FF0000;
        try (com.mojang.blaze3d.platform.NativeImage pixels = new com.mojang.blaze3d.platform.NativeImage(16, 16, false)) {
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    // lower half as vanilla: the white flash fading out
                    pixels.setPixel(x, y, y < 8 ? color : net.minecraft.util.ARGB.white((int) ((1 - x / 15f * 0.75f) * 255)));
                }
            }
            pixels.writeToGpuTexture(com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder(), overlay);
        }
    }

    /** null = keep vanilla colors */
    public static float[] totemColor() {
        int style = FroschConfig.get().totemColors;
        if (style <= 0 || style >= TOTEM_STYLES.length) return null;
        int rgb = totemColor(ThreadLocalRandom.current());
        return new float[]{((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f};
    }

    /** One color of the chosen totem style; not for the vanilla style. */
    public static int totemColor(Random r) {
        int style = FroschConfig.get().totemColors;
        if (style == 6) return java.awt.Color.HSBtoRGB(r.nextFloat(), 0.75f, 1f) & 0xFFFFFF;
        int[] colors = TOTEM_PALETTES[Math.max(1, Math.min(5, style))];
        return colors[r.nextInt(colors.length)];
    }

    /** Sky styles: name, sky color, sunset color, strength. Index 0 = your own color. */
    public static final String[] SKY_PRESETS = {"Own color", "Frog meadow", "Sunset", "Night aurora", "Cotton candy",
            "Deep ocean", "Blood moon", "Golden hour", "Toxic", "Lavender"};
    private static final int[] PRESET_SKY = {0, 0x7FD8B0, 0xFF9A6B, 0x2A3F7A, 0xFFB8E6, 0x2B6CB0, 0x8B1E2E, 0xFFC86B, 0x9CFF3D, 0xB9A3FF};
    private static final int[] PRESET_SUNSET = {-1, 0x3DDC84, 0xFF4D5E, 0x7DF0A8, 0xFF8FD1, 0x00C2FF, 0xFF2020, 0xFF8A00, 0x3DFF6B, 0xE07BFF};
    private static final int[] PRESET_STRENGTH = {0, 70, 75, 85, 70, 75, 85, 70, 70, 70};

    private static int skyRgb() {
        FroschConfig c = FroschConfig.get();
        int p = Math.floorMod(c.skyPreset, SKY_PRESETS.length);
        return p == 0 ? c.skyColor : PRESET_SKY[p];
    }

    private static float skyT() {
        FroschConfig c = FroschConfig.get();
        int p = Math.floorMod(c.skyPreset, SKY_PRESETS.length);
        return (p == 0 ? Math.max(0, Math.min(100, c.skyStrength)) : PRESET_STRENGTH[p]) / 100f;
    }

    /** Sunrise/sunset glow color of the chosen sky style (keeps vanilla alpha). */
    public static int blendSunset(int argb) {
        FroschConfig c = FroschConfig.get();
        if (!c.skyEnabled) return argb;
        int p = Math.floorMod(c.skyPreset, SKY_PRESETS.length);
        int rgb = p == 0 ? c.skyColor : PRESET_SUNSET[p];
        return (argb & 0xFF000000) | (rgb & 0xFFFFFF);
    }

    /** Blends an ARGB sky color with the chosen sky color. */
    public static int blendSky(int argb) {
        FroschConfig c = FroschConfig.get();
        if (!c.skyEnabled) return argb;
        float t = skyT();
        int sky = skyRgb();
        int a = argb >>> 24;
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        // keep day/night brightness of the original sky
        float lum = Math.max(r, Math.max(g, b)) / 255f;
        int tr = (int) (((sky >> 16) & 255) * lum), tg = (int) (((sky >> 8) & 255) * lum), tb = (int) ((sky & 255) * lum);
        r = (int) (r + (tr - r) * t);
        g = (int) (g + (tg - g) * t);
        b = (int) (b + (tb - b) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void blendFog(org.joml.Vector4f fog) {
        FroschConfig c = FroschConfig.get();
        if (!c.skyEnabled) return;
        float t = skyT() * 0.7f;
        int sky = skyRgb();
        float lum = Math.max(fog.x, Math.max(fog.y, fog.z));
        float tr = ((sky >> 16) & 255) / 255f * lum, tg = ((sky >> 8) & 255) / 255f * lum, tb = (sky & 255) / 255f * lum;
        fog.set(fog.x + (tr - fog.x) * t, fog.y + (tg - fog.y) * t, fog.z + (tb - fog.z) * t, fog.w);
    }
}
