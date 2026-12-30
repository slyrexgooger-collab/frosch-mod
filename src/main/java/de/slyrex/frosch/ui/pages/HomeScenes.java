package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.ui.Banana;
import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Secrets;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Coin;
import de.slyrex.frosch.ui.Critter;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * The pictures behind the figure on the start page, out of big pixels. What stands still is painted once into a
 * texture and costs nothing; only clouds, snow, sparks and the like are drawn again in every frame.
 */
public final class HomeScenes {
    public enum Kind {
        NIGHT("Pond at night"), DAY("Pond by day"), CHERRY("Cherry garden"), NETHER("Nether"), END("The End"), SNOW("Snow"), CAVE("Crystal cave"), DESERT("Desert"),
        /** The last ones belong to the secrets. */
        COINS("Treasure"), BANANAS("Banana bay"), SMOKE("Red night"), SHEEP("Blue meadow");

        public final String id = name().toLowerCase(Locale.ROOT), title;

        Kind(String title) {
            this.title = title;
        }
    }

    /** In the settings instead of a scene: one like the place where the player is. */
    static final String WORLD = "world";
    /** Where white texts lie on the picture, so that it is darker there: nowhere, on the left, or on the left and at the top. */
    public static final int NONE = 0, LEFT = 1, CORNER = 2;

    /** Two pictures in turn, because the last one may still wait to be drawn in this frame. */
    private final Identifier one, two;
    private Identifier texture;
    /** What the texture shows right now. */
    private int painted;
    private ScenePainter shown;
    private int round;
    /** The box of this frame, and the menu units per pixel. */
    private float x, y, w, h, px;

    public HomeScenes(String name) {
        one = Identifier.fromNamespaceAndPath(FroschClient.MOD_ID, "home/" + name);
        two = Identifier.fromNamespaceAndPath(FroschClient.MOD_ID, "home/" + name + "_2");
    }

    /** All scenes the player can pick. */
    public static List<Kind> kinds() {
        return Secrets.open(List.of(Kind.values()));
    }

    /** The scene the player picked. */
    static Kind mine() {
        String id = FroschConfig.get().home.scene;
        if (WORLD.equals(id)) return around();
        for (Kind k : kinds()) if (k.id.equals(id)) return k;
        return Kind.NIGHT;
    }

    private static Kind around() {
        long time = HomeWidgets.worldTime();
        if (time < 0) return Kind.NIGHT;
        return switch (Session.dimension()) {
            case "the_nether" -> Kind.NETHER;
            case "the_end" -> Kind.END;
            default -> time % 24000 < 12600 || time % 24000 > 23300 ? Kind.DAY : Kind.NIGHT;
        };
    }

    /** Draws a scene into a box with round corners. The figure stands at fx, fy; px are the menu units per pixel. */
    public void draw(Kind kind, float x1, float y1, float x2, float y2, float r, float fx, float fy, float px, int text) {
        x = x1;
        y = y1;
        w = x2 - x1;
        h = y2 - y1;
        this.px = px;
        int pw = Math.max(24, (int) Math.ceil(w / px)), ph = Math.max(16, (int) Math.ceil(h / px)), sx = (int) ((fx - x1) / px), sy = (int) ((fy - y1) / px);
        int key = Objects.hash(kind.id, pw, ph, sx, sy, text, Gfx.ACCENT);
        if (shown == null || key != painted) {
            painted = key;
            round = Math.min(ph / 2, (int) (r / px) + 4);
            shown = new ScenePainter(pw, ph, sx, sy).paint(kind);
            shown.dim(text);
            upload();
        }
        // the picture leaves its corners free, there the box is drawn: how round it is belongs to the design
        float cw = 2 * round * px, ch = (round + 1) * px;
        Gfx.round(x1, y1, x1 + cw, y1 + ch, r, 0, shown.color(0, 0), shown.color(0, round));
        Gfx.round(x2 - cw, y1, x2, y1 + ch, r, 0, shown.color(pw - 1, 0), shown.color(pw - 1, round));
        Gfx.round(x1, y2 - ch, x1 + cw, y2, 0, r, shown.color(0, ph - 1 - round), shown.color(0, ph - 1));
        Gfx.round(x2 - cw, y2 - ch, x2, y2, 0, r, shown.color(pw - 1, ph - 1 - round), shown.color(pw - 1, ph - 1));
        Gfx.picture(texture, x1, y1, x2, y2, 0, 0, w / px / pw, h / px / ph, 0xFFFFFFFF);
        Ui.clip(x1 + 1, y1 + 1, x2 - 1, y2 - 1);
        moving(kind);
        Ui.unclip();
    }

    private void upload() {
        NativeImage image = new NativeImage(shown.w, shown.h, true);
        for (int j = 0; j < shown.h; j++) for (int i = 0; i < shown.w; i++) {
            int a = Math.min(i, shown.w - 1 - i), b = Math.min(j, shown.h - 1 - j);
            boolean free = a < round && b < round && Math.hypot(round - a - 0.5, round - b - 0.5) > round;
            image.setPixel(i, j, free ? 0 : shown.color(i, j));
        }
        texture = texture == one ? two : one;
        Minecraft.getInstance().getTextureManager().register(texture, new DynamicTexture(() -> "frosch-home", image));
    }

    // ---------- what moves ----------

    private void moving(Kind kind) {
        float t = Anim.time();
        switch (kind) {
            case NIGHT -> {
                twinkle(12, 0xFFFFFFFF);
                shine(0xFFE9F3E6);
                for (int i = 0; i < 6; i++) {
                    float a = Math.max(0, (float) Math.sin(t * 1.1f + i * 1.9f));
                    float fx = x + w * (0.1f + 0.15f * i) + 9 * (float) Math.sin(t * 0.5f + i * 2), fy = y + h * (0.55f + 0.1f * (i % 3)) + 6 * (float) Math.cos(t * 0.7f + i);
                    Gfx.glow(fx, fy, 8, 8, Gfx.alpha(Gfx.GOLD, 0.4f * a));
                    dot(fx, fy, 1.6f, 0xFFFFF3C4, a);
                }
            }
            case DAY -> {
                clouds(3, 0xFFFFFFFF, 0.85f);
                shine(0xFFFFF6CF);
            }
            case CHERRY -> {
                clouds(2, 0xFFFFF2F7, 0.7f);
                fall(22, 11, 7, 2, 0xFFF9B4D0, 0xFFFFDDE9);
            }
            case NETHER -> {
                lava(t);
                fall(18, -13, 3, 1.6f, 0xFFFF9A3D, 0xFFFFD27A);
            }
            case END -> {
                float pulse = 0.5f + 0.5f * (float) Math.sin(t * 1.6f);
                Gfx.glow(light(), y + shown.ly * px, 20, 20, Gfx.alpha(0xFFF6B8F0, 0.25f + 0.25f * pulse));
                twinkle(8, 0xFFD9C2F5);
                fall(16, -4, 2, 1.6f, 0xFFB57BEE, 0xFFE2B8FF);
            }
            case SNOW -> fall(36, 13, 5, 2, 0xFFFFFFFF, 0xFFE4F0FA);
            case CAVE -> {
                for (int i = 0; i < shown.gems.size(); i++) {
                    int[] g = shown.gems.get(i);
                    Gfx.glow(x + g[0] * px, y + g[1] * px, 24, 24, Gfx.alpha(0xFF000000 | g[2], 0.14f + 0.12f * (float) Math.sin(t * 1.1f + i * 1.7f)));
                }
                sparkles(9);
                fall(3, 46, 0, 1.4f, 0xFF9FE6F2, 0xFF9FE6F2);
            }
            case COINS -> {
                float r = 9 * px, up = 2 * px * (float) Math.sin(t * 0.9f);
                Gfx.glow(light(), y + shown.ly * px + up, 34, 34, 0x38FFE61F);
                Coin.draw(light(), y + shown.ly * px + up, r, t * 0.9f - 0.4f * (float) Math.sin(1.8f * t));
                // none of them falls over the texts on the left
                float from = w > 1.4f * h ? 0.45f : 0;
                for (int i = 0; i < 9; i++) {
                    float way = h * 0.9f, at = part(ScenePainter.dice(i, 1) + t * (0.05f + 0.05f * ScenePainter.dice(i, 2))) * way;
                    float old = Gfx.fade(edge(at, way));
                    Coin.draw(x + w * (from + (1 - from) * ScenePainter.dice(i, 3)), y + at, (1.6f + 1.2f * (i % 3)) * px, t * (1.5f + i % 3) + i);
                    Gfx.unfade(old);
                }
                sparkles(12);
            }
            case BANANAS -> {
                clouds(2, 0xFFFFFFFF, 0.8f);
                shine(0xFFFFF6CF);
                // they drop from the sky on the side without texts
                float from = w > 1.4f * h ? 0.45f : 0;
                for (int i = 0; i < 6; i++) {
                    float way = h * 0.92f, at = part(ScenePainter.dice(i, 5) + t * (0.05f + 0.04f * ScenePainter.dice(i, 6))) * way;
                    float old = Gfx.fade(edge(at, way));
                    Banana.draw(x + w * (from + (1 - from) * ScenePainter.dice(i, 7)), y + at, (3 + 1.3f * (i % 3)) * px, (t * (50 + 25 * (i % 3)) + i * 70) * (i % 2 == 0 ? 1 : -1));
                    Gfx.unfade(old);
                }
            }
            case SMOKE -> {
                twinkle(10, 0xFFFFD8CC);
                shine(0xFFF0D8C4);
                fall(14, -11, 3, 1.6f, 0xFFFF6A3C, 0xFFFFC08A);
                // smoke comes out of the reeds
                Critter.smoke(x + w * 0.93f, y + shown.g * px + 2, 5);
            }
            case SHEEP -> {
                clouds(3, 0xFFFFFFFF, 0.8f);
                // they hop over the meadow, but not behind the texts
                float from = w > 1.4f * h ? 0.42f : 0, room = w * (1 - from);
                for (int i = 0; i < 4; i++) {
                    float at = part(ScenePainter.dice(i, 61) + (i % 2 == 0 ? 1 : -1) * t * (0.012f + 0.006f * i)) * room, r = (3.4f + i) * px, old = Gfx.fade(edge(at, room));
                    Critter.stand(true, x + w * from + at, y + (shown.g + 2 + 2.5f * i) * px - 3 * px * Math.abs((float) Math.sin(t * 2.4f + i * 1.3f)), r);
                    Gfx.unfade(old);
                }
            }
            case DESERT -> {
                clouds(1, 0xFFFFFFFF, 0.55f);
                for (int i = 0; i < 12; i++) {
                    float at = part(ScenePainter.dice(i, 1) + t * (0.03f + 0.03f * ScenePainter.dice(i, 2))), dy = y + shown.g * px - 5 + (h - shown.g * px) * ScenePainter.dice(i, 3);
                    float dx = x + at * w;
                    Gfx.fill(dx, dy, dx + 7, dy + 0.9f, Gfx.alpha(0xFFFFF3D0, 0.5f * edge(at * w, w)));
                }
            }
        }
    }

    /** Where the sun, the moon or the crystal is. */
    private float light() {
        return x + shown.lx * px;
    }

    private static float part(float v) {
        return v - (float) Math.floor(v);
    }

    /** 0 at both ends of a way, 1 in between: nothing comes out of nowhere. */
    private static float edge(float at, float room) {
        return Anim.clamp(Math.min(at, room - at) / 14);
    }

    private static void dot(float cx, float cy, float size, int color, float a) {
        Gfx.fill(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2, Gfx.alpha(color, a));
    }

    private void twinkle(int n, int color) {
        for (int i = 0; i < n; i++) {
            float a = 0.5f + 0.5f * (float) Math.sin(Anim.time() * (1.2f + ScenePainter.dice(i, 3)) + i * 2.1f);
            dot(x + 8 + (w - 16) * ScenePainter.dice(i, 1), y + 6 + shown.g * px * 0.7f * ScenePainter.dice(i, 2), 1.6f, color, a);
        }
    }

    /** Small stars with four points, for crystals. */
    private void sparkles(int n) {
        for (int i = 0; i < n; i++) {
            float a = Math.max(0, (float) Math.sin(Anim.time() * 1.4f + i * 2.4f)), sx = x + 10 + (w - 20) * ScenePainter.dice(i, 4), sy = y + h * (0.2f + 0.6f * ScenePainter.dice(i, 5));
            dot(sx, sy, 1.4f, 0xFFFFFFFF, a);
            Gfx.fill(sx - 3 * a, sy - 0.4f, sx + 3 * a, sy + 0.4f, Gfx.alpha(0xFFE9D8FF, 0.8f * a));
            Gfx.fill(sx - 0.4f, sy - 3 * a, sx + 0.4f, sy + 3 * a, Gfx.alpha(0xFFE9D8FF, 0.8f * a));
        }
    }

    /** The light lies on the water in shaking lines, and small waves pass by. */
    private void shine(int color) {
        float t = Anim.time(), top = y + shown.g * px;
        for (int i = 0; top + 3 + i * 4 < y + h - 3 && i < 12; i++) {
            float half = (6 + 2.2f * i) * (0.75f + 0.25f * (float) Math.sin(t * 2.1f + i * 1.7f)), cx = light() + 3 * (float) Math.sin(t * 1.4f + i);
            Gfx.fill(cx - half, top + 3 + i * 4, cx + half, top + 4.4f + i * 4, Gfx.alpha(color, 0.45f - 0.03f * i));
        }
        for (int i = 0; i < 8; i++) {
            float at = (i * 83 + t * (3 + i % 3)) % (w - 20), wy = top + 4 + i * 37 % Math.max(1, y + h - top - 9);
            Gfx.fill(x + 10 + at, wy, x + 10 + at + 6 + i % 3 * 4, wy + 1, Gfx.alpha(0xFFFFFFFF, 0.2f * edge(at, w - 20) * (0.5f + 0.5f * (float) Math.sin(t + i * 2))));
        }
    }

    private void clouds(int n, int color, float a) {
        for (int i = 0; i < n; i++) {
            float size = 1 + 0.4f * ScenePainter.dice(i, 1), wide = 38 * size, cx = x - wide + part(0.17f + i * 0.37f + Anim.time() * (0.006f + 0.002f * i)) * (w + wide), cy = y + 16 + i * h * 0.13f;
            int c = Gfx.alpha(color, a);
            // side by side, never over each other, because they are see-through
            Gfx.fill(cx, cy, cx + wide, cy + 5 * size, c);
            Gfx.fill(cx + 6 * size, cy - 4 * size, cx + 28 * size, cy, c);
            Gfx.fill(cx + 12 * size, cy - 7 * size, cx + 22 * size, cy - 4 * size, c);
        }
    }

    /** Small things that fall through the picture, or rise when their speed is below 0. Speeds in units per second. */
    private void fall(int n, float speed, float drift, float size, int color, int second) {
        float t = Anim.time();
        for (int i = 0; i < n; i++) {
            float fy = part(ScenePainter.dice(i, 1) + t * speed * (0.7f + 0.6f * ScenePainter.dice(i, 2)) / h) * h;
            float fx = part(ScenePainter.dice(i, 3) + (t * drift + 5 * (float) Math.sin(t * 1.3f + i)) / w) * w;
            dot(x + fx, y + fy, size * (0.8f + 0.4f * ScenePainter.dice(i, 4)), i % 3 == 0 ? second : color, 0.9f * edge(fx, w) * edge(fy, h));
        }
    }

    /** Bright spots run down the lava fall and shine on the lake. */
    private void lava(float t) {
        float lake = y + shown.g * px, fx = x + shown.fall * px;
        for (int i = 0; i < 4; i++) {
            float at = part(i * 0.25f + t * 0.16f) * (lake - y);
            Gfx.fill(fx + i % 3 * 3, y + at, fx + 3 + i % 3 * 3, Math.min(lake, y + at + 9), Gfx.alpha(0xFFFFE08A, 0.8f * edge(at, lake - y)));
        }
        for (int i = 0; i < 9; i++) {
            float at = (i * 61 + t * (2 + i % 3)) % (w - 16);
            Gfx.fill(x + 8 + at, lake - 5 + i % 3 * 2, x + 8 + at + 8, lake - 3.6f + i % 3 * 2, Gfx.alpha(0xFFFFE9A8, 0.7f * edge(at, w - 16)));
        }
        Gfx.glow(fx + 5, lake - 4, 40, 18, Gfx.alpha(0xFFFF8A1E, 0.28f + 0.06f * (float) Math.sin(t * 2.3f)));
    }
}
