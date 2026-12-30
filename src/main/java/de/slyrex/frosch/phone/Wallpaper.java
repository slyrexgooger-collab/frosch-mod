package de.slyrex.frosch.phone;

import de.slyrex.frosch.feature.Gallery;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;
import de.slyrex.frosch.ui.pages.HomeScenes;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** What is behind the icons: the painted scenes of the menu, some colorful grounds, or a screenshot of the player ("photo:name"). */
final class Wallpaper {
    static final String PHOTO = "photo:";
    private static final String[][] MORE = {{"aurora", "Aurora"}, {"sunrise", "Sunrise"}, {"ocean", "Ocean"}, {"candy", "Candy"}, {"blocks", "Blocks"}, {"leaves", "Leaves"}, {"space", "Space"},
            {"tint", "Your color"}, {"black", "Black"}};

    private static final HomeScenes BIG = new HomeScenes("phone"), SMALL = new HomeScenes("phone_small");

    private Wallpaper() {
    }

    /** Every wallpaper that comes with the phone. */
    static List<String> all() {
        List<String> out = new ArrayList<>();
        for (HomeScenes.Kind k : HomeScenes.kinds()) out.add(k.id);
        for (String[] m : MORE) out.add(m[0]);
        return out;
    }

    static String title(String id) {
        for (HomeScenes.Kind k : HomeScenes.Kind.values()) if (k.id.equals(id)) return k.title;
        for (String[] m : MORE) if (m[0].equals(id)) return m[1];
        return "Photo";
    }

    static void draw(String id, float x1, float y1, float x2, float y2, float r) {
        paint(id, x1, y1, x2, y2, r, BIG, 2);
    }

    /** A small picture of it for the settings. */
    static void sample(String id, float x1, float y1, float x2, float y2, float r) {
        paint(id, x1, y1, x2, y2, r, null, 1);
    }

    private static void paint(String id, float x1, float y1, float x2, float y2, float r, HomeScenes scenes, float px) {
        float w = x2 - x1, h = y2 - y1, t = Anim.time();
        if (id.startsWith(PHOTO)) {
            Gfx.round(x1, y1, x2, y2, r, 0xFF15161A);
            Path file = photo(id.substring(PHOTO.length()));
            if (file != null) Pictures.file(file).draw(x1, y1, x2, y2, r, 0xFFFFFFFF);
            return;
        }
        for (HomeScenes.Kind k : HomeScenes.Kind.values()) {
            if (!k.id.equals(id)) continue;
            // one picture for all small ones would be painted again and again
            if (scenes == null) sampleScene(k, x1, y1, x2, y2, r);
            else scenes.draw(k, x1, y1, x2, y2, r, x1 + w * 0.5f, y1 + h * 0.8f, px, HomeScenes.NONE);
            return;
        }
        switch (id) {
            case "sunrise" -> {
                Gfx.round(x1, y1, x2, y2, r, r, 0xFF3B2667, 0xFFFF8E5E);
                Ui.clip(x1, y1, x2, y2);
                Gfx.glow(x1 + w / 2, y1 + h * 0.82f, w * 0.9f, w * 0.9f, 0xA0FFD27A);
                Gfx.circle(x1 + w / 2, y1 + h * 0.84f, w * 0.2f, 0xFFFFE7B0);
                for (int i = 0; i < 4; i++) hills(x1, y1 + h * (0.8f + 0.055f * i), x2, y2, w, i, Gfx.lerpColor(0xFFB0466B, 0xFF2A1440, i / 3f));
                Ui.unclip();
            }
            case "ocean" -> {
                Gfx.round(x1, y1, x2, y2, r, r, 0xFF0B4F8A, 0xFF062338);
                Ui.clip(x1, y1, x2, y2);
                for (int i = 0; i < 5; i++) hills(x1, y1 + h * (0.35f + 0.14f * i) + 2 * (float) Math.sin(t * 0.6f + i), x2, y2, w * 0.7f, i + 3, Gfx.alpha(0xFF2FA6D8, 0.16f));
                for (int i = 0; i < 9; i++) {
                    float at = part(i * 0.13f + t * 0.03f * (1 + i % 3));
                    Gfx.ellipseLine(x1 + w * part(i * 0.37f + 0.1f), y2 - at * h, w * 0.012f * (1 + i % 3), w * 0.012f * (1 + i % 3), w * 0.006f, 0x80CFF1FF);
                }
                Ui.unclip();
            }
            case "candy" -> {
                Gfx.round(x1, y1, x2, y2, r, r, 0xFFFFB1D4, 0xFFB8C5FF);
                Ui.clip(x1, y1, x2, y2);
                int[] c = {0x70FFFFFF, 0x66FFE28A, 0x66A6F0D6, 0x66FF8FB8};
                for (int i = 0; i < 11; i++) Gfx.circle(x1 + w * part(i * 0.618f), y1 + h * part(i * 0.273f + 0.05f + 0.01f * (float) Math.sin(t * 0.4f + i)), w * (0.09f + 0.05f * (i % 3)), c[i % 4]);
                Ui.unclip();
            }
            case "blocks" -> {
                Gfx.round(x1, y1, x2, y2, r, r, 0xFF22262E, 0xFF12141A);
                Ui.clip(x1, y1, x2, y2);
                float s = w / 6;
                for (int j = 0; j * s < h; j++) for (int i = 0; i < 6; i++) {
                    float n = noise(i, j), glow = Math.max(0, (float) Math.sin(t * 0.5f + n * 40)) * 0.35f;
                    int c = Gfx.lerpColor(Gfx.lerpColor(0xFF1B2230, 0xFF2D3A4F, n), Style.TINT, glow * n);
                    Gfx.fill(x1 + i * s, y1 + j * s, x1 + (i + 1) * s, y1 + (j + 1) * s, c);
                    Gfx.fill(x1 + i * s, y1 + j * s, x1 + (i + 1) * s, y1 + j * s + s * 0.08f, 0x22FFFFFF);
                    Gfx.fill(x1 + i * s, y1 + (j + 0.92f) * s, x1 + (i + 1) * s, y1 + (j + 1) * s, 0x33000000);
                }
                Ui.unclip();
            }
            case "leaves" -> {
                Gfx.round(x1, y1, x2, y2, r, r, 0xFF2F6B4A, 0xFF10291D);
                Ui.clip(x1, y1, x2, y2);
                for (int i = 0; i < 12; i++) {
                    float cx = x1 + w * part(i * 0.618f), cy = y1 + h * part(i * 0.377f), rx = w * (0.11f + 0.05f * (i % 3));
                    int c = Gfx.lerpColor(0xFF4FAE72, 0xFF1F6B3C, noise(i, 3));
                    Gfx.ellipse(cx, cy + rx * 0.16f, rx, rx * 0.8f, 0x40000000);
                    Gfx.ellipse(cx, cy, rx, rx * 0.8f, c, Gfx.lerpColor(c, 0xFF000000, 0.25f));
                    float a = i * 57;
                    Gfx.triangle(cx, cy, cx + rx * 1.05f * (float) Math.cos(a), cy + rx * 0.84f * (float) Math.sin(a), cx + rx * 1.05f * (float) Math.cos(a + 0.45f), cy + rx * 0.84f * (float) Math.sin(a + 0.45f), 0xFF20503A);
                }
                Ui.unclip();
            }
            case "space" -> {
                Gfx.round(x1, y1, x2, y2, r, r, 0xFF05060F, 0xFF1A1036);
                Ui.clip(x1, y1, x2, y2);
                Gfx.glow(x1 + w * 0.25f, y1 + h * 0.3f, w * 0.7f, h * 0.25f, 0x505B3FD0);
                Gfx.glow(x1 + w * 0.8f, y1 + h * 0.62f, w * 0.6f, h * 0.2f, 0x40D04A9A);
                for (int i = 0; i < 46; i++) {
                    float a = 0.35f + 0.65f * Math.abs((float) Math.sin(t * 0.7f + i * 1.7f)), s = w * (i % 7 == 0 ? 0.011f : 0.006f), sx = x1 + w * noise(i, 1), sy = y1 + h * noise(i, 2);
                    Gfx.fill(sx, sy, sx + s, sy + s, Gfx.alpha(0xFFFFFFFF, a));
                }
                Gfx.ellipse(x1 + w * 0.7f, y1 + h * 0.36f, w * 0.17f, w * 0.17f, 0xFFF2B26B, 0xFF9A4B52);
                Gfx.push();
                Gfx.turn(-18, x1 + w * 0.7f, y1 + h * 0.36f);
                Gfx.ellipseLine(x1 + w * 0.7f, y1 + h * 0.36f, w * 0.3f, w * 0.06f, w * 0.018f, 0xB0FFE0B8);
                Gfx.pop();
                Ui.unclip();
            }
            case "tint" -> {
                int c = Style.TINT;
                Gfx.round(x1, y1, x2, y2, r, r, Gfx.lerpColor(c, 0xFFFFFFFF, 0.12f), Gfx.lerpColor(c, 0xFF000000, 0.62f));
                Ui.clip(x1, y1, x2, y2);
                Gfx.glow(x1 + w * 0.2f, y1 + h * 0.18f, w, w, 0x40FFFFFF);
                Ui.unclip();
            }
            case "black" -> Gfx.round(x1, y1, x2, y2, r, 0xFF000000);
            default -> {
                // aurora
                Gfx.round(x1, y1, x2, y2, r, r, 0xFF081225, 0xFF0B2B2C);
                Ui.clip(x1, y1, x2, y2);
                int[] c = {0xFF34E0A1, 0xFF3FA9F5, 0xFFB05CF0};
                for (int i = 0; i < 3; i++) for (int k = 0; k < 14; k++) {
                    float cx = x1 + w * (k / 13f), wave = (float) Math.sin(k * 0.55f + t * 0.35f + i * 2) * 0.05f, top = y1 + h * (0.14f + 0.13f * i + wave);
                    Gfx.fill(cx - w / 20, top, cx + w / 20, top + h * 0.3f, Gfx.alpha(c[i], 0.05f), Gfx.alpha(c[i], 0));
                    Gfx.glow(cx, top + h * 0.06f, w * 0.14f, h * 0.12f, Gfx.alpha(c[i], 0.13f));
                }
                for (int i = 0; i < 24; i++) Gfx.fill(x1 + w * noise(i, 1), y1 + h * 0.5f * noise(i, 2), x1 + w * noise(i, 1) + w * 0.006f, y1 + h * 0.5f * noise(i, 2) + w * 0.006f, 0x90FFFFFF);
                for (int i = 0; i < 3; i++) hills(x1, y1 + h * (0.84f + 0.05f * i), x2, y2, w, i, Gfx.lerpColor(0xFF0D2A2E, 0xFF050E12, i / 2f));
                Ui.unclip();
            }
        }
    }

    private static final int[][] SCENE_COLORS = {{0xFF0E1B33, 0xFF1E3B44}, {0xFF6FB7F2, 0xFF8FCB7A}, {0xFFBFDDF7, 0xFFF3A9C6}, {0xFF3A0D0D, 0xFFB2401A}, {0xFF0D0818, 0xFFD9DCA4}, {0xFFB9CCDC, 0xFFF4F8FB}, {0xFF17131F, 0xFF7B4FB5},
            {0xFFF4C77D, 0xFFE0B26A}, {0xFF0B0A07, 0xFFFFCB1F}, {0xFF46AEE0, 0xFFF0D27A}, {0xFF2A0206, 0xFFA01C28}, {0xFF35BFE0, 0xFF8FE0F2}};

    /** The colors and the ground of a scene, enough to recognize it. */
    private static void sampleScene(HomeScenes.Kind k, float x1, float y1, float x2, float y2, float r) {
        int[] c = SCENE_COLORS[k.ordinal()];
        float w = x2 - x1, h = y2 - y1;
        Gfx.round(x1, y1, x2, y2, r, r, c[0], Gfx.lerpColor(c[0], c[1], 0.5f));
        Ui.clip(x1, y1, x2, y2);
        boolean dark = Gfx.luminance(c[0] & 0xFFFFFF) < 0.2f;
        if (k != HomeScenes.Kind.CAVE && k != HomeScenes.Kind.NETHER) Gfx.fill(x1 + w * 0.6f, y1 + h * 0.16f, x1 + w * 0.8f, y1 + h * 0.16f + w * 0.2f, dark ? 0xFFE8ECF2 : 0xFFFFF3C0);
        float s = w / 8;
        for (int i = 0; i < 8; i++) {
            float up = (1 + (i * 5 + k.ordinal() * 3) % 3) * s * 0.6f;
            Gfx.fill(x1 + i * s, y1 + h * 0.74f - up, x1 + (i + 1) * s + 0.3f, y2 - r * 0.6f, Gfx.lerpColor(c[1], 0xFF000000, 0.12f * (i % 2)), Gfx.lerpColor(c[1], 0xFF000000, 0.35f));
        }
        Ui.unclip();
    }

    /** Soft hills over the whole width. */
    private static void hills(float x1, float top, float x2, float y2, float w, int seed, int color) {
        int n = 16;
        for (int i = 0; i < n; i++) {
            float a = i / (float) n, b = (i + 1) / (float) n;
            Gfx.strip(x1 + (x2 - x1) * a, top - hill(a, seed) * w * 0.09f, x1 + (x2 - x1) * b, top - hill(b, seed) * w * 0.09f, y2, y2, color, color);
        }
    }

    private static float hill(float at, int seed) {
        return (float) (Math.sin(at * 5 + seed * 1.9f) + 0.5 * Math.sin(at * 11 + seed));
    }

    private static float part(float v) {
        return v - (float) Math.floor(v);
    }

    private static float noise(int i, int k) {
        return part((float) Math.abs(Math.sin(i * 12.9898 + k * 78.233) * 43758.547));
    }

    /** The file of a screenshot, or null when the player deleted it. */
    static Path photo(String name) {
        for (Gallery.Shot s : Gallery.list(0)) if (s.name().equals(name)) return s.file();
        Path file = FabricLoader.getInstance().getGameDir().resolve("screenshots").resolve(name).normalize();
        return file.startsWith(FabricLoader.getInstance().getGameDir().resolve("screenshots")) && Files.isRegularFile(file) ? file : null;
    }
}
