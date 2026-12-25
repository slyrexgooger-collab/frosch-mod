package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ScreenSettings;
import de.slyrex.frosch.feature.ScreenEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.Random;

/** Paints the screen effects into a box: over the whole game, and in small on their page. Their pictures are made here. */
public final class ScreenArt {
    private static final int SHADE_W = 128, SHADE_H = 72, GRAIN = 128, SHEET_W = 96, SHEET_H = 16;
    /** Three sides of a petal, four sizes of flakes, two drops of water, and the trace a drop leaves. Lines are separated by a slash. */
    private static final String[] ART = {
            ".PP../PLLP./PLLPS/.PSS.", "PLLPS/.SSS.", "..PP./.PLLP/SPLLP/.SSP.",
            "W", "WW/WW", ".W./WWW/.W.", "W.W.W/.WWW./WW.WW/.WWW./W.W.W",
            "..d../.dhd./dhlld/dhlld/dllbd/.ddd.", ".d./dhd/dbd/.d.", "t"};
    private static final int FLAKE = 3, DROP = 7, TRACE = 9;
    /** Where every sprite lies in the sheet: x, width, height. */
    private static final int[][] PLACES = new int[ART.length][];
    private static final String FAR = "3344555443333445", NEAR = "2211111223332211";

    /** Darkness that grows to the corners; noise; and the sprites, with a white spot at the top left. */
    private static Identifier shade, noise, sheet;

    private ScreenArt() {
    }

    // ---------- pictures ----------

    private static int color(char c) {
        return switch (c) {
            case 'P' -> 0xFFF9B8D3;
            case 'L' -> 0xFFFFE3EE;
            case 'S' -> 0xFFE58BB0;
            case 'W' -> 0xFFFFFFFF;
            case 'd' -> 0x66101820;
            case 'h' -> 0x90FFFFFF;
            case 'b' -> 0x38FFFFFF;
            case 'l' -> 0x18FFFFFF;
            case 't' -> 0x30FFFFFF;
            default -> 0;
        };
    }

    private static void paint() {
        NativeImage dark = new NativeImage(SHADE_W, SHADE_H, false);
        for (int y = 0; y < SHADE_H; y++) {
            for (int x = 0; x < SHADE_W; x++) {
                float dx = (x + 0.5f) / SHADE_W * 2 - 1, dy = (y + 0.5f) / SHADE_H * 2 - 1, d = Anim.clamp(((float) Math.sqrt(dx * dx + dy * dy) - 0.55f) / 0.86f);
                dark.setPixel(x, y, Math.round(255 * d * d * (3 - 2 * d)) * 0x01010101);
            }
        }
        shade = ScreenEffects.smooth("shade", dark);

        Random random = new Random(3);
        NativeImage dots = new NativeImage(GRAIN, GRAIN, false);
        for (int i = 0; i < GRAIN * GRAIN; i++) {
            float n = random.nextFloat();
            dots.setPixel(i % GRAIN, i / GRAIN, Math.round(255 * n * n) << 24);
        }
        noise = sharp("noise", dots);

        NativeImage sprites = new NativeImage(SHEET_W, SHEET_H, true);
        for (int i = 0; i < 16; i++) sprites.setPixel(i % 4, i / 4, -1);
        int at = 5;
        for (int i = 0; i < ART.length; i++) {
            String[] rows = ART[i].split("/");
            for (int y = 0; y < rows.length; y++) for (int x = 0; x < rows[y].length(); x++) sprites.setPixel(at + x, y, color(rows[y].charAt(x)));
            PLACES[i] = new int[]{at, rows[0].length(), rows.length};
            at += rows[0].length() + 1;
        }
        sheet = sharp("sprites", sprites);
    }

    private static Identifier sharp(String name, NativeImage picture) {
        Identifier id = FroschClient.id("screen/" + name);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "frosch-screen", picture));
        return id;
    }

    // ---------- effects ----------

    /** wet: how much rain is on the glass, danger: how strong the red edge is, both from 0 to 1. */
    public static void draw(ScreenSettings s, float x1, float y1, float x2, float y2, float wet, float danger) {
        if (sheet == null) paint();
        float h = y2 - y1, pixel = Gfx.pixel();
        // the size of one dot in the pixel art: the picture is about 270 of them high
        float dot = Math.max(1, Math.round(h / 270 / pixel)) * pixel;
        double t = FroschConfig.get().uiAnimations ? Anim.millis() % 36_000_000 / 1000.0 : 4;

        tint(ScreenEffects.takes(s), x1, y1, x2, y2);
        if (s.grain > 0) {
            int step = (int) (t * 14);
            float u = random(step, 1), v = random(step, 2), size = GRAIN * Math.max(pixel, dot / 2);
            Gfx.picture(noise, x1, y1, x2, y2, u, v, u + (x2 - x1) / size, v + h / size, Gfx.alpha(0xFF000000, 0.36f * part(s.grain)));
        }
        if (s.vignette > 0) Gfx.picture(shade, x1, y1, x2, y2, 0, 0, 1, 1, Gfx.alpha(0xFF000000, 0.9f * part(s.vignette)));
        if (s.falling > 0) falling(s.falling == ScreenEffects.SNOW, part(s.amount), x1, y1, x2, y2, dot, t);
        if (wet > 0) drops(wet, x1, y1, x2, y2, dot, t);
        if (danger > 0) {
            // two quick beats, then a pause
            float beat = (float) (t * (1 + 0.4f * danger) % 1), k = Math.max(bump(beat - 0.12f), 0.7f * bump(beat - 0.36f));
            Gfx.picture(shade, x1, y1, x2, y2, 0, 0, 1, 1, Gfx.alpha(0xFFC00818, danger * (0.55f + 0.4f * k)));
        }
        float bar = Gfx.snap(h * Math.max(0, Math.min(ScreenEffects.MAX_BARS, s.bars)) / 100);
        if (bar > 0) {
            Gfx.fill(x1, y1, x2, y1 + bar, 0xFF000000);
            Gfx.fill(x1, y2 - bar, x2, y2, 0xFF000000);
        }
        if (s.frame == 1) pixels(s.frameColor & 0xFFFFFF, x1, y1 + bar, x2, y2 - bar, Math.max(pixel, dot / 2));
        else if (s.frame == 2) {
            // a ring that starts outside of the picture, so that it also covers the corners
            float r = h * 0.05f;
            Gfx.outline(x1 - r, y1 + bar - r, x2 + r, y2 - bar + r, 2 * r, r + dot, 0xFF000000 | s.frameColor);
        }
    }

    private static float part(int percent) {
        return Math.max(0, Math.min(100, percent)) / 100f;
    }

    /** Always the same number between 0 and 1 for the same thing. */
    private static float random(int i, int k) {
        int n = i * 374761393 + k * 668265263;
        n = (n ^ n >>> 13) * 1274126177;
        return ((n ^ n >>> 16) & 0xFFFF) / 65536f;
    }

    private static float bump(float x) {
        return Math.max(0, 1 - x * x * 90);
    }

    /** Takes some light away, like Minecraft's own dark corners do it: black stays black. */
    private static void tint(int takes, float x1, float y1, float x2, float y2) {
        if (takes == 0) return;
        float now = Gfx.fade(1);
        int part = Gfx.mix(0, takes, now);
        GuiGraphicsExtractor g = Gfx.raw();
        g.pose().pushMatrix();
        g.pose().translate(x1, y1);
        g.pose().scale((x2 - x1) / 2, (y2 - y1) / 2);
        g.blit(RenderPipelines.VIGNETTE, sheet, 0, 0, 1, 1, 2, 2, 2, 2, SHEET_W, SHEET_H, 0xFF000000 | part);
        g.pose().popMatrix();
    }

    private static void sprite(int i, float x, float y, float w, float h, float alpha) {
        int[] p = PLACES[i];
        float u1 = p[0] / (float) SHEET_W, u2 = (p[0] + p[1]) / (float) SHEET_W, v2 = p[2] / (float) SHEET_H;
        int c = Gfx.alpha(0xFFFFFFFF, alpha);
        Gfx.corner(x, y, u1, 0, c);
        Gfx.corner(x, y + h, u1, v2, c);
        Gfx.corner(x + w, y + h, u2, v2, c);
        Gfx.corner(x + w, y, u2, 0, c);
    }

    private static void sprite(int i, float x, float y, float dot, float alpha) {
        sprite(i, x, y, PLACES[i][1] * dot, PLACES[i][2] * dot, alpha);
    }

    /** Petals or snow at the left and right edge; the middle of the screen stays free. */
    private static void falling(boolean snow, float amount, float x1, float y1, float x2, float y2, float dot, double t) {
        float h = y2 - y1, zone = (x2 - x1) * 0.18f, way = h + 12 * dot;
        // a small preview has only room for a part of them
        int n = 4 + Math.round(50 * amount * Math.min(1, h / 250));
        Gfx.picture(sheet);
        for (int i = 0; i < n; i++) {
            double at = random(i, 2) + t * (snow ? 0.05 + 0.05 * random(i, 1) : 0.07 + 0.05 * random(i, 1));
            int round = (int) at;
            float down = (float) (at - round), d = random(i + round * 61, 3);
            d = d * d * zone + (snow ? 3 : 7) * dot * (float) Math.sin(t * (snow ? 0.8 : 1.3) + i * 2.1);
            float a = Anim.clamp(1.15f * (1 - d / zone)) * Math.min(1, (1 - down) * 5) * (snow ? 0.85f : 1);
            int kind = snow ? FLAKE + i * 7 % 4 : (int) (t * 2.2 + i * 0.7) % 3;
            float y = y1 - 6 * dot + down * way;
            sprite(kind, i % 2 == 0 ? x1 + d : x2 - d - PLACES[kind][1] * dot, y, dot, a);
        }
        Gfx.picture(null);
    }

    /** Drops of rain: they sit on the glass for a while and then run down. */
    private static void drops(float wet, float x1, float y1, float x2, float y2, float small, double t) {
        int n = (int) Math.ceil(wet * 36);
        float w = x2 - x1, h = y2 - y1, big = Gfx.snap(small * 1.5f);
        Gfx.picture(sheet);
        for (int i = 0; i < n; i++) {
            double at = t / (3 + 4 * random(i, 5)) + random(i, 6);
            int round = (int) at, seed = i + round * 97;
            float p = (float) (at - round), u = random(seed, 7), v = random(seed, 8);
            // nothing at the crosshair
            if (Math.abs(u - 0.5f) < 0.2f && Math.abs(v - 0.5f) < 0.3f) u += u < 0.5f ? -0.22f : 0.22f;
            float run = Anim.clamp(p * 2 - 1), a = Math.min(1, p * 14) * Math.min(1, (1 - p) * 7);
            int kind = i % 3 == 0 ? DROP : DROP + 1;
            float dot = kind == DROP ? big : small;
            float x = x1 + u * w, from = y1 + v * h * 0.9f, y = from + run * run * h * (0.12f + 0.18f * random(i, 9)), half = PLACES[kind][1] * dot / 2;
            if (y - from > dot) sprite(TRACE, x + half - dot / 2, from, dot, y - from + dot, a * (1 - run * 0.5f));
            sprite(kind, x, y, dot, a);
        }
        Gfx.picture(null);
    }

    /** A frame like the ones around the windows of the game: light from the top left, and a square in every corner. */
    private static void pixels(int rgb, float x1, float y1, float x2, float y2, float d) {
        int light = 0xFF000000 | Gfx.mix(rgb, 0xFFFFFF, 0.4f), dark = 0xFF000000 | Gfx.mix(rgb, 0, 0.45f), base = 0xFF000000 | rgb;
        ring(x1, y1, x2, y2, d, light, dark);
        ring(x1 + d, y1 + d, x2 - d, y2 - d, d, base, base);
        ring(x1 + 2 * d, y1 + 2 * d, x2 - 2 * d, y2 - 2 * d, d, dark, light);
        for (int i = 0; i < 4; i++) {
            float x = i % 2 == 0 ? x1 : x2 - 8 * d, y = i < 2 ? y1 : y2 - 8 * d;
            Gfx.fill(x, y, x + 8 * d, y + 8 * d, base);
            ring(x, y, x + 8 * d, y + 8 * d, d, light, dark);
            Gfx.fill(x + 3 * d, y + 3 * d, x + 5 * d, y + 5 * d, dark);
        }
    }

    private static void ring(float x1, float y1, float x2, float y2, float d, int topLeft, int bottomRight) {
        Gfx.fill(x1, y2 - d, x2, y2, bottomRight);
        Gfx.fill(x2 - d, y1, x2, y2 - d, bottomRight);
        Gfx.fill(x1, y1, x2 - d, y1 + d, topLeft);
        Gfx.fill(x1, y1 + d, x1 + d, y2 - d, topLeft);
    }

    /** A small landscape out of blocks, for previews without a picture of the player. */
    public static void landscape(float x1, float y1, float x2, float y2) {
        float b = (x2 - x1) / 16, h = y2 - y1;
        Gfx.fill(x1, y1, x2, y2, 0xFF6FB4F2, 0xFFCDE9F8);
        Gfx.fill(x1 + 11.5f * b, y1 + h * 0.12f, x1 + 13.5f * b, y1 + h * 0.12f + 2 * b, 0xFFFFF3B0);
        Gfx.fill(x1 + 2 * b, y1 + h * 0.2f, x1 + 6 * b, y1 + h * 0.2f + 0.8f * b, 0xFFF6FBFF);
        Gfx.fill(x1 + 3 * b, y1 + h * 0.2f - 0.6f * b, x1 + 5 * b, y1 + h * 0.2f, 0xFFF6FBFF);
        for (int i = 0; i < 16; i++) {
            float x = x1 + i * b, far = y2 - (FAR.charAt(i) - '0') * h * 0.095f, near = y2 - (NEAR.charAt(i) - '0') * h * 0.095f;
            Gfx.fill(x, far, x + b, y2, 0xFF77A98C);
            Gfx.fill(x, near, x + b, y2, 0xFF7A5638);
            Gfx.fill(x, near, x + b, Math.min(y2, near + h * 0.05f), 0xFF69A33F);
        }
        float tree = y2 - 3 * h * 0.095f;
        Gfx.fill(x1 + 10.7f * b, tree - 2 * b, x1 + 11.3f * b, tree, 0xFF5D4326);
        Gfx.fill(x1 + 9.5f * b, tree - 4 * b, x1 + 12.5f * b, tree - 1.7f * b, 0xFF3F7D35);
        Gfx.fill(x1 + 10.2f * b, tree - 4.8f * b, x1 + 11.8f * b, tree - 4 * b, 0xFF4B8F3E);
    }
}
