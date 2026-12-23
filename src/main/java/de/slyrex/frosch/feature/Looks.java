package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.art.SkyArt;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/** Hit color, totem particle colors and sky color. Purely visual, client side. */
public final class Looks {
    /** Colors of the sparks of a totem; the first style is the normal one. */
    public record Totem(String name, int... colors) {
    }

    public static final Totem[] TOTEMS = {
            new Totem("Vanilla", 0xF5E663, 0x8BE04B), new Totem("Frog", 0x3DDC84, 0xB8F5C8, 0x1E8C4E), new Totem("Gold", 0xFFD166, 0xFFF1B8, 0xE0A100),
            new Totem("Ruby", 0xFF4D5E, 0xFFA3AD, 0xB3001B), new Totem("Ice", 0x7FD8FF, 0xE0F7FF, 0x2E9BD6), new Totem("Purple", 0xB57FFF, 0xE4D1FF, 0x7A2EE6),
            new Totem("Rainbow", 0xFF5A5A, 0xFFD34E, 0x4ADE80, 0x4EA8FF, 0xC77BFF), new Totem("Fire", 0xFF3D1F, 0xFF8A1E, 0xFFE27A), new Totem("Candy", 0xFF8FD1, 0x8FE3FF, 0xFFF0FA),
            new Totem("Ocean", 0x0E5A8A, 0x22B8C8, 0xA8FFF0), new Totem("Galaxy", 0x3A2A8C, 0xE05AD8, 0xBFD4FF), new Totem("Snow", 0xFFFFFF, 0xDCEBFF, 0xB8CCE8),
    };
    public static final int[] COLORS = {0x3DDC84, 0x7FD8B0, 0xFFD166, 0xFF4D5E, 0x7FD8FF, 0xB57FFF, 0xFF8FD1, 0xF4F4F4};

    /** Set by the OverlayTexture mixin. */
    public static com.mojang.renderpearl.api.textures.GpuTexture overlay;

    private Looks() {
    }

    /** The color of somebody who is hurt, with its strength. */
    private static int hitColor() {
        FroschConfig c = FroschConfig.get();
        if (!c.hitColorEnabled) return 0xB2FF0000;
        int rgb = c.hitRainbow ? java.awt.Color.HSBtoRGB(System.nanoTime() / 1_000_000 % 1500 / 1500f, 0.85f, 1) : c.hitColor;
        return Math.max(0, Math.min(255, c.hitColorAlpha)) << 24 | rgb & 0xFFFFFF;
    }

    /** Called every tick: the rainbow never stands still. */
    public static void tick() {
        FroschConfig c = FroschConfig.get();
        if (c.hitColorEnabled && c.hitRainbow) applyHitColor();
    }

    /** Rewrites the red hurt overlay rows of the entity overlay texture. */
    public static void applyHitColor() {
        if (overlay == null || overlay.isClosed()) return;
        int color = hitColor();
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
        if (style <= 0 || style >= TOTEMS.length) return null;
        int rgb = totemColor(style, ThreadLocalRandom.current());
        return new float[]{((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f};
    }

    /** One color of a totem style. */
    public static int totemColor(int style, Random r) {
        int[] colors = TOTEMS[Math.floorMod(style, TOTEMS.length)].colors;
        return style == 6 ? java.awt.Color.HSBtoRGB(r.nextFloat(), 0.75f, 1f) & 0xFFFFFF : colors[r.nextInt(colors.length)];
    }

    /** A color for the sky and one for the light of the sunset; strength in percent. */
    public record Tint(String name, int sky, int sunset, int strength) {
    }

    /** The first one is the color of the player. */
    public static final Tint[] TINTS = {
            new Tint("Own color", 0, 0, 0), new Tint("Frog meadow", 0x7FD8B0, 0x3DDC84, 70), new Tint("Sunset", 0xFF9A6B, 0xFF4D5E, 75), new Tint("Night aurora", 0x2A3F7A, 0x7DF0A8, 85),
            new Tint("Cotton candy", 0xFFB8E6, 0xFF8FD1, 70), new Tint("Deep ocean", 0x2B6CB0, 0x00C2FF, 75), new Tint("Blood moon", 0x8B1E2E, 0xFF2020, 85), new Tint("Golden hour", 0xFFC86B, 0xFF8A00, 70),
            new Tint("Toxic", 0x9CFF3D, 0x3DFF6B, 70), new Tint("Lavender", 0xB9A3FF, 0xE07BFF, 70), new Tint("Ice", 0xD6F1FF, 0x8FE3FF, 80), new Tint("Midnight", 0x141C46, 0x5A6CFF, 90),
            new Tint("Rose", 0xFF8FA8, 0xFF5A8A, 75),
    };

    /** The color of a sky style; own is the color of the player. */
    public static Tint tint(int preset, int own, int strength) {
        SkyArt.Sky painted = PaintedSky.of(preset);
        if (painted != null) return new Tint(painted.name(), painted.haze(), painted.haze(), 100);
        int p = Math.floorMod(preset, TINTS.length);
        return p == 0 ? new Tint("Own color", own, own, Math.max(0, Math.min(100, strength))) : TINTS[p];
    }

    public static String skyName(int preset) {
        return tint(preset, 0, 0).name;
    }

    /** What the player has chosen, or null for the normal sky. */
    private static Tint tint() {
        FroschConfig c = FroschConfig.get();
        return c.skyEnabled && PaintedSky.of(c.skyPreset) == null ? tint(c.skyPreset, c.skyColor, c.skyStrength) : null;
    }

    /** Sunrise/sunset glow color of the chosen sky style (keeps vanilla alpha). */
    public static int blendSunset(int argb) {
        Tint t = tint();
        return t == null ? argb : argb & 0xFF000000 | t.sunset & 0xFFFFFF;
    }

    /** Blends an ARGB sky color with the chosen sky color. */
    public static int blendSky(int argb) {
        Tint t = tint();
        return t == null ? argb : blend(argb, t.sky, t.strength / 100f);
    }

    public static int blendClouds(int argb) {
        Tint t = tint();
        return t == null ? PaintedSky.clouds(argb) : blend(argb, t.sky, t.strength / 200f);
    }

    /** Mixes a color into the sky and keeps how bright it was, so that night stays night. */
    public static int blend(int argb, int sky, float t) {
        int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
        float bright = Math.max(r, Math.max(g, b)) / 255f;
        r += (int) (((sky >> 16 & 255) * bright - r) * t);
        g += (int) (((sky >> 8 & 255) * bright - g) * t);
        b += (int) (((sky & 255) * bright - b) * t);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static void blendFog(org.joml.Vector4f fog) {
        if (PaintedSky.fog(fog)) return;
        Tint s = tint();
        if (s == null) return;
        float t = s.strength / 100f * 0.7f, bright = Math.max(fog.x, Math.max(fog.y, fog.z));
        fog.set(fog.x + ((s.sky >> 16 & 255) / 255f * bright - fog.x) * t, fog.y + ((s.sky >> 8 & 255) / 255f * bright - fog.y) * t, fog.z + ((s.sky & 255) / 255f * bright - fog.z) * t, fog.w);
    }
}
