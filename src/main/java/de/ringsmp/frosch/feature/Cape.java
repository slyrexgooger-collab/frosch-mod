package de.ringsmp.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import de.ringsmp.frosch.FroschClient;
import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * The Frosch cape: drawn on your PC from code, only you can see it (F5, inventory).
 * It also colors your elytra. Nothing is sent to the server.
 */
public final class Cape {
    public static final String[] STYLES = {"Frog", "Lily pad", "Slyrex", "Theme color", "Midnight", "Sunset"};
    private static final Map<String, ClientAsset.Texture> CACHE = new HashMap<>();
    private static final Map<String, Identifier> PREVIEW = new HashMap<>();

    private Cape() {
    }

    public static PlayerSkin apply(PlayerSkin skin) {
        FroschConfig c = FroschConfig.get();
        if (!c.capeEnabled || skin == null) return skin;
        ClientAsset.Texture t = texture(Math.floorMod(c.capeStyle, STYLES.length));
        return t == null ? skin : new PlayerSkin(skin.body(), t, skin.elytra(), skin.model(), skin.secure());
    }

    private static String key(int style) {
        return style + (style == 3 ? "_" + Integer.toHexString(FroschConfig.get().accent) : "");
    }

    /** The cape texture (registered on first use, render thread only). */
    public static ClientAsset.Texture texture(int style) {
        String key = key(style);
        ClientAsset.Texture t = CACHE.get(key);
        if (t != null) return t;
        Identifier id = textureId(style);
        if (id == null) return null;
        t = new ClientAsset.ResourceTexture(id, id);
        CACHE.put(key, t);
        return t;
    }

    /** Texture id of the full 64x32 cape image (for the menu preview). */
    public static Identifier textureId(int style) {
        String key = key(style);
        Identifier id = PREVIEW.get(key);
        if (id != null) return id;
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isSameThread()) return null;
        id = FroschClient.id("cape/" + key.toLowerCase(java.util.Locale.ROOT));
        mc.getTextureManager().register(id, new DynamicTexture(() -> "frosch-cape", paint(style)));
        PREVIEW.put(key, id);
        return id;
    }

    // ---------- drawing ----------

    private static int[] colors(int style) {
        int accent = FroschConfig.get().accent & 0xFFFFFF;
        return switch (style) {
            case 1 -> new int[]{0x0E3B3A, 0x1F6E5E};
            case 2 -> new int[]{0x2A0E4A, 0x2BBF7A};
            case 3 -> new int[]{mul(accent, 0.35f), accent};
            case 4 -> new int[]{0x05060F, 0x1B2550};
            case 5 -> new int[]{0x5A1A5E, 0xFF9A4D};
            default -> new int[]{0x145C34, 0x3DDC84};
        };
    }

    private static int mul(int rgb, float f) {
        return ((int) (((rgb >> 16) & 255) * f) << 16) | ((int) (((rgb >> 8) & 255) * f) << 8) | (int) ((rgb & 255) * f);
    }

    private static int lerp(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int g = (int) (((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int bl = (int) ((a & 255) + (((b & 255) - (a & 255)) * t));
        return (r << 16) | (g << 8) | bl;
    }

    private static void px(NativeImage img, int x, int y, int rgb) {
        if (x >= 0 && x < 64 && y >= 0 && y < 32) img.setPixel(x, y, 0xFF000000 | rgb);
    }

    static NativeImage paint(int style) {
        NativeImage img = new NativeImage(64, 32, true);
        int[] c = colors(style);
        // cape box (0,0)-(22,17): gradient from bottom (dark) to top (light)
        for (int y = 0; y < 17; y++) {
            for (int x = 0; x < 22; x++) {
                boolean inBox = (y == 0 && x >= 1 && x < 21) || y >= 1;
                if (inBox) px(img, x, y, lerp(c[1], c[0], y / 16f));
            }
        }
        // elytra (22,0)-(46,22)
        for (int y = 0; y < 22; y++) {
            for (int x = 22; x < 46; x++) px(img, x, y, lerp(c[1], c[0], y / 21f));
        }
        // the motif goes on both big faces of the cape
        motif(img, 1, style, c);
        motif(img, 12, style, c);
        // a light edge at the bottom of the cape
        for (int x = 1; x < 22; x++) px(img, x, 16, lerp(c[1], 0xFFFFFF, 0.25f));
        return img;
    }

    private static final String[] FROG = {
            ".GG..GG.",
            "GWBGGWBG",
            "GGGGGGGG",
            "GDGGGGDG",
            "GGDDDDGG",
            ".GGGGGG.",
    };

    private static void motif(NativeImage img, int fx, int style, int[] c) {
        switch (style) {
            case 1 -> { // lily pads with a pink flower
                pad(img, fx + 2, 5, 3, 0x3DDC84);
                pad(img, fx + 7, 11, 2, 0x2BBF6E);
                pad(img, fx + 3, 12, 2, 0x34C97A);
                px(img, fx + 2, 4, 0xFF8FD1);
                px(img, fx + 1, 5, 0xFF8FD1);
                px(img, fx + 3, 5, 0xFF8FD1);
                px(img, fx + 2, 5, 0xFFF1B8);
            }
            case 2 -> { // Slyrex diamond
                for (int i = 0; i < 4; i++) {
                    for (int j = -i; j <= i; j++) {
                        px(img, fx + 4 + j, 4 + i, lerp(0xB57FFF, 0x7DF0A8, i / 3f));
                        px(img, fx + 4 + j, 10 - i, lerp(0xB57FFF, 0x7DF0A8, i / 3f));
                    }
                }
                px(img, fx + 4, 7, 0xFFFFFF);
            }
            case 4 -> { // stars and a moon
                Random r = new Random(fx * 31L + 5);
                for (int i = 0; i < 9; i++) px(img, fx + r.nextInt(10), 1 + r.nextInt(15), r.nextBoolean() ? 0xFFFFFF : 0xAFC6FF);
                for (int y = 0; y < 4; y++) {
                    for (int x = 0; x < 4; x++) {
                        if ((x - 1.5f) * (x - 1.5f) + (y - 1.5f) * (y - 1.5f) < 4.2f) px(img, fx + 5 + x, 3 + y, 0xF4F1D0);
                    }
                }
                px(img, fx + 6, 4, 0x1B2550);
                px(img, fx + 7, 4, 0x1B2550);
                px(img, fx + 7, 5, 0x1B2550);
            }
            case 5 -> { // sun
                for (int y = 0; y < 6; y++) {
                    for (int x = 0; x < 6; x++) {
                        float d = (x - 2.5f) * (x - 2.5f) + (y - 2.5f) * (y - 2.5f);
                        if (d < 7.5f) px(img, fx + 2 + x, 4 + y, d < 3f ? 0xFFF1B8 : 0xFFD166);
                    }
                }
                for (int x = 0; x < 10; x++) px(img, fx + x, 12, 0xFF7A59);
            }
            default -> { // frog (style 0 and theme color)
                int light = style == 3 ? lerp(c[1], 0xFFFFFF, 0.2f) : 0x3DDC84;
                int dark = style == 3 ? c[0] : 0x1E8C4E;
                for (int y = 0; y < FROG.length; y++) {
                    for (int x = 0; x < 8; x++) {
                        int col = switch (FROG[y].charAt(x)) {
                            case 'G' -> light;
                            case 'D' -> dark;
                            case 'W' -> 0xFFFFFF;
                            case 'B' -> 0x0B1A10;
                            default -> -1;
                        };
                        if (col >= 0) px(img, fx + 1 + x, 4 + y, col);
                    }
                }
            }
        }
    }

    private static void pad(NativeImage img, int cx, int cy, int r, int rgb) {
        for (int y = -r; y <= r; y++) {
            for (int x = -r; x <= r; x++) {
                if (x * x + y * y <= r * r + 1 && !(x > 0 && y == 0)) px(img, cx + x, cy + y, rgb);
            }
        }
    }
}
