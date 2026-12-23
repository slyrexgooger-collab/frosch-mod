package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.art.SkyArt;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.feature.Looks;
import de.slyrex.frosch.feature.PaintedSky;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Random;

/** Sky, hit color and totem pop. The picture on the left always shows what is chosen, and the player can look around in it. */
public class LooksPage extends Page {
    private static final String[] TABS = {"Sky", "Hit color", "Totem pop"}, TIMES = {"Day", "Evening", "Night"};
    /** Colors of the normal sky at these times: above and at the horizon. */
    private static final int[] HIGH = {0xFF78A7FF, 0xFF3A4A86, 0xFF04060E}, LOW = {0xFFC0D8FF, 0xFFE79A5E, 0xFF0B0F1E};
    /** How many degrees of the sky fit into the picture. */
    private static final float VIEW = 78;
    private static int tab, time;
    private final Scroll scroll = new Scroll();
    private final ItemStack totem = Icons.of(Items.TOTEM_OF_UNDYING), sword = Icons.of(Items.NETHERITE_SWORD);
    /** Where the player looks in the picture, in degrees; 0 is the north. */
    private float side, from;
    private long last;

    public LooksPage() {
        turn();
    }

    /** The figure looks at the sky, or at the player who hits it. */
    private static void turn() {
        Portrait.face(tab == 0 ? 14 : 200);
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        int left = Math.max(130, Math.min(w() * 48 / 100, (bottom - y) * 12 / 10)), x = x1 + left + 10, w = x2 - x;
        stage(x1, y, x1 + left, bottom - 4);
        int top = Ui.tabs("looksTab", x, y, w, TABS, tab, i -> {
            tab = i;
            turn();
        });
        int start = scroll.begin(x - 3, top - 2, x2 + 1, bottom), end = switch (tab) {
            case 0 -> sky(x, start + 2, w - 5);
            case 1 -> hit(x, start + 2, w - 5);
            default -> totems(x, start + 2, w - 5);
        };
        scroll.end(start, end);
        return bottom;
    }

    // ---------- the settings ----------

    private int sky(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        int cols = w >= 300 ? 4 : w >= 200 ? 3 : 2, h = 46, gap = 5;
        float tw = (w - gap * (cols - 1)) / (float) cols;
        y = Ui.section(x, y, w, "Painted skies");
        for (int i = 0; i < SkyArt.ALL.length; i++) sky(PaintedSky.FIRST + i, x + i % cols * (tw + gap), y + i / cols * (h + gap), tw, h);
        y += (SkyArt.ALL.length + cols - 1) / cols * (h + gap);
        if (c.skyEnabled && PaintedSky.of(c.skyPreset) != null) y = Ui.toggle(x, y, w, "Also during the day", "Off: this sky only comes out at night", c.skyAlways, on -> c.skyAlways = on);
        y = Ui.section(x, y + 4, w, "Colors");
        // -1 is the normal sky, 0 the color of the player
        for (int i = 0; i <= Looks.TINTS.length; i++) sky(i - 1, x + i % cols * (tw + gap), y + i / cols * (h + gap), tw, h);
        y += (Looks.TINTS.length + cols) / cols * (h + gap);
        if (c.skyEnabled && Math.floorMod(c.skyPreset, Looks.TINTS.length) == 0 && PaintedSky.of(c.skyPreset) == null) {
            y = Ui.color(x, y, w, "Color", c.skyColor, Looks.COLORS, v -> c.skyColor = v);
            y = Ui.slider(x, y, w, "Strength", c.skyStrength, 5, 100, 5, " %", v -> c.skyStrength = v);
        }
        return Ui.section(x, y + 4, w, "Sun, moon and clouds", "Texture mixer", () -> s.open(Module.MIXER));
    }

    private void sky(int preset, float x, float y, float w, float h) {
        if (!Ui.visible((int) y, (int) (y + h))) return;
        FroschConfig c = FroschConfig.get();
        boolean on = preset < 0 ? !c.skyEnabled : c.skyEnabled && c.skyPreset == preset;
        long id = Anim.id("skyTile", preset);
        float a = Ui.surface(id, x, y, x + w, y + h, 7, on);
        picture(preset, x + 3, y + 3, w - 6, h - 17, a);
        String name = preset < 0 ? "Normal" : Looks.skyName(preset);
        Gfx.smallCentered(Gfx.clipSmall(name, w - 6), x + w / 2, y + h - 10.5f, on ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Ui.hit(x, y, x + w, y + h, () -> {
            c.skyEnabled = preset >= 0;
            if (preset >= 0) c.skyPreset = preset;
            FroschConfig.save();
        });
    }

    /** A small picture of a sky style; hover from 0 to 1 looks a bit closer. */
    static void picture(int preset, float x, float y, float w, float h, float hover) {
        SkyArt.Sky painted = PaintedSky.of(preset);
        if (painted == null) {
            FroschConfig c = FroschConfig.get();
            int high = HIGH[0], low = LOW[0];
            if (preset >= 0) {
                Looks.Tint t = Looks.tint(preset, c.skyColor, c.skyStrength);
                high = Looks.blend(high, t.sky(), t.strength() / 100f);
                low = Gfx.lerpColor(Looks.blend(low, t.sky(), t.strength() / 100f), 0xFF000000 | t.sunset(), 0.45f);
            }
            Gfx.round(x, y, x + w, y + h, 4, 4, high, low);
            float size = h * (0.30f + 0.06f * hover), sx = x + w * 0.70f, sy = y + h * 0.38f;
            Gfx.glow(sx, sy, size * 2.2f, size * 2.2f, 0x60FFFFFF);
            Gfx.fill(sx - size / 2, sy - size / 2, sx + size / 2, sy + size / 2, 0xFFFFFCE0);
            Gfx.fill(x + w * 0.12f, y + h * 0.56f, x + w * 0.44f, y + h * 0.68f, 0x90FFFFFF);
            Gfx.fill(x + w * 0.22f, y + h * 0.46f, x + w * 0.38f, y + h * 0.56f, 0x90FFFFFF);
            return;
        }
        Identifier all = PaintedSky.tiles();
        if (all == null) {
            Gfx.round(x, y, x + w, y + h, 4, 0xFF000000 | painted.haze());
            Ui.spinner(x + w / 2, y + h / 2, 4);
            return;
        }
        // as much of the picture as fits
        float part = Math.min(1, w / h * PaintedSky.TILE_H / PaintedSky.TILE_W) * (1 - 0.10f * hover), tall = Math.min(1, h / w * PaintedSky.TILE_W / PaintedSky.TILE_H) * (1 - 0.10f * hover);
        int pw = Math.round(PaintedSky.TILE_W * part), ph = Math.round(PaintedSky.TILE_H * tall);
        Gfx.image(all, x, y, w, h, (PaintedSky.TILE_W - pw) / 2f, (preset - PaintedSky.FIRST) * PaintedSky.TILE_H + (PaintedSky.TILE_H - ph) * 0.5f, pw, ph, PaintedSky.TILE_W, PaintedSky.TILE_H * SkyArt.ALL.length, 0xFFFFFFFF);
    }

    private int hit(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.toggle(x, y, w, "Own hit color", "Mobs and players light up in this color instead of red", c.hitColorEnabled, v -> {
            c.hitColorEnabled = v;
            Looks.applyHitColor();
        });
        y = Ui.toggle(x, y, w, "Rainbow", "The color changes all the time", c.hitColorEnabled && c.hitRainbow, v -> {
            c.hitRainbow = v;
            if (v) c.hitColorEnabled = true;
            Looks.applyHitColor();
        });
        if (!c.hitRainbow) y = Ui.color(x, y, w, "Color", c.hitColor, Looks.COLORS, v -> {
            c.hitColor = v;
            c.hitColorEnabled = true;
            Looks.applyHitColor();
        });
        y = Ui.slider(x, y, w, "Strength", Math.round(c.hitColorAlpha / 2.55f), 10, 100, 5, " %", v -> {
            c.hitColorAlpha = Math.round(v * 2.55f);
            Looks.applyHitColor();
        });
        y = Ui.section(x, y + 4, w, "Goes well with it");
        y = more(x, y, w, Module.CROSSHAIR);
        return more(x, y, w, Module.OUTLINE);
    }

    private int more(int x, int y, int w, Module m) {
        float a = Ui.surface(Anim.id("looksMore" + m), x, y, x + w, y + 28, 7, false);
        Gfx.item(m.stack(), x + 8, y + 6, 16);
        Gfx.bold(m.title, x + 31, y + 5, Gfx.TEXT);
        Gfx.small(Gfx.clipSmall(m.sub, w - 56), x + 31, y + 17, Gfx.MUTED);
        Icon.NEXT.draw(x + w - 12 + 2 * a, y + 14, 9, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
        Ui.hit(x, y, x + w, y + 28, () -> s.open(m));
        return y + 32;
    }

    private int totems(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        int cols = w >= 240 ? 3 : 2, h = 40, gap = 5;
        float tw = (w - gap * (cols - 1)) / (float) cols;
        for (int i = 0; i < Looks.TOTEMS.length; i++) {
            int n = i;
            Looks.Totem t = Looks.TOTEMS[i];
            float tx = x + i % cols * (tw + gap), ty = y + i / cols * (h + gap), a = Ui.surface(Anim.id("totemTile", i), tx, ty, tx + tw, ty + h, 7, c.totemColors == i);
            int k = t.colors().length;
            for (int j = 0; j < k; j++) {
                float jump = 2.5f * a * Math.max(0, (float) Math.sin(Anim.time() * 7 - j * 0.9f)), r = 4.6f, step = Math.min(13, (tw - 14) / k);
                Gfx.circle(tx + tw / 2 + (j - (k - 1) / 2f) * step, ty + 14 - jump, r, 0xFF000000 | t.colors()[j]);
            }
            Gfx.smallCentered(t.name(), tx + tw / 2, ty + h - 13, c.totemColors == i ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
            Ui.hit(tx, ty, tx + tw, ty + h, () -> {
                c.totemColors = n;
                FroschConfig.save();
            });
        }
        y += (Looks.TOTEMS.length + cols - 1) / cols * (h + gap);
        Gfx.wrapSmall("These are the sparks when somebody pops a totem. Only you see them.", x + 1, y + 4, w - 4, Gfx.MUTED);
        return y + 30;
    }

    // ---------- the picture ----------

    private void stage(float x, float y, float r, float b) {
        FroschConfig c = FroschConfig.get();
        float w = r - x, h = b - y, close = Anim.to("looksClose", tab == 0 ? 0 : 1, 7);
        Portrait.Box box = new Portrait.Box(x, y, r, b);
        if (tab == 0) {
            Ui.hitDrag(x, y, r, b, (mx, my) -> {
                if (Ui.dragged()) side += (from - mx) * VIEW / w;
                from = mx;
            });
        } else Portrait.turnable(box);
        long now = Anim.now();
        // without a hand on it the view goes slowly from side to side
        if (tab == 0 && Ui.dragging()) last = now;
        float drift = 9 * (float) Math.sin(Anim.time() * 0.12f), looks = side + drift * Anim.to("looksDrift", now - last < 2_000_000_000L ? 0 : 1, 2);

        // units per radian, and where the horizon is
        float scale = Math.max(w / (float) Math.toRadians(VIEW), h * 0.86f / 1.22f), ground = b - h * 0.14f;
        Ui.clip(x, y, r, b);
        int haze = sky(x, y, r, b, ground, scale, looks);
        hills(x, r, ground, b, scale, looks, haze);
        float cx = x + w * Anim.lerp(0.5f, tab == 2 ? 0.5f : 0.42f, close), tall = h * Anim.lerp(0.30f, 0.60f, close), floor = b - h * 0.055f;
        Gfx.ellipse(cx, floor, tall * 0.24f, tall * 0.05f, 0x60000000);
        float period = tab == 2 ? 2600 : 1300, t = FroschConfig.get().uiAnimations ? Anim.millis() % (long) period / period : 0.2f;
        // the sword comes down, and the figure lights up and is pushed a bit
        boolean hurt = tab == 1 && t > 0.14f && t < 0.52f;
        float knock = tab == 1 ? Anim.clamp((t - 0.14f) * 14) * (1 - Anim.clamp((t - 0.2f) * 2.4f)) : 0;
        Portrait.hurt(hurt);
        Outfit worn = Outfit.mine();
        if (!Portrait.draw(cx - 7 * knock, floor + 1, tall, 0.06f + 0.10f * knock, worn, box)) Frog.draw(cx - 24 - 7 * knock, floor - 50, 4);
        if (tab == 1) {
            float swing = t < 0.14f ? Anim.lerp(38, -62, Anim.out(t / 0.14f)) : Anim.lerp(-62, 38, Anim.inOut(Anim.clamp((t - 0.24f) / 0.4f))), size = tall * 0.42f, sx = cx + tall * 0.34f, sy = floor - tall * 0.42f;
            Gfx.push();
            Gfx.turn(swing, sx, sy);
            Gfx.item(sword, sx - size * 0.16f, sy - size * 0.86f, size);
            Gfx.pop();
        } else if (tab == 2) pop(cx, floor - tall * 0.56f, w, h, t, tall);
        Ui.unclip();

        Gfx.round(x, y, r, y + 34, 9, 0, 0x9005100E, 0x0005100E);
        String title = tab == 0 ? c.skyEnabled ? Looks.skyName(c.skyPreset) : "Normal sky" : tab == 1 ? !c.hitColorEnabled ? "Red, like always" : c.hitRainbow ? "Rainbow hits" : "Your hit color" : Looks.TOTEMS[Math.floorMod(c.totemColors, Looks.TOTEMS.length)].name() + " sparks";
        Gfx.bold(Gfx.clipBold(title, w - 20), x + 10, y + 9, 0xFFFFFFFF);
        if (tab == 0) {
            float px = x + 8;
            for (int i = 0; i < 3; i++) {
                int n = i;
                float pw = Gfx.width(TIMES[i]) + 16, a = Anim.on(Anim.id("skyTime", i), Ui.over(px, b - 24, px + pw, b - 8)), on = Anim.to(Anim.id("skyTimeOn", i), time == i ? 1 : 0, 14);
                Gfx.pill(px, b - 24, px + pw, b - 8, Gfx.lerpColor(Gfx.lerpColor(0x90081412, 0xC0183028, a), Gfx.ACCENT, on));
                Gfx.text(TIMES[i], px + 8, b - 20, Gfx.lerpColor(0xFFE8F5EE, Gfx.ON_ACCENT, on));
                Ui.hit(px, b - 24, px + pw, b - 8, () -> time = n);
                px += pw + 4;
            }
            Gfx.smallRight("Drag to look around", r - 10, b - 19, 0xB0FFFFFF);
        } else Gfx.smallRight("Drag to turn", r - 10, b - 14, 0xB0FFFFFF);
        corners(x, y, r, b);
        Gfx.outline(x, y, r, b, 10, Gfx.STROKE);
    }

    /** Covers the four corners of a box with the color of the window, so that everything inside of it looks round. */
    private void corners(float x, float y, float r, float b) {
        float step = Gfx.pixel(), size = 10, from = top - 44, tall = bottom + 56 - from;
        for (float i = 0; i < size; i += step) {
            float k = size - i - step / 2, in = size - (float) Math.sqrt(size * size - k * k);
            for (int end = 0; end < 2; end++) {
                float py = end == 0 ? y + i : b - i - step;
                int c = 0xFF000000 | Gfx.lerpColor(Gfx.WINDOW_TOP, Gfx.WINDOW_BOTTOM, (py - from) / tall);
                Gfx.fill(x, py, x + in, py + step, c);
                Gfx.fill(r - in, py, r, py + step, c);
            }
        }
    }

    /** Draws the sky and returns the color at the horizon. */
    private int sky(float x, float y, float r, float b, float ground, float scale, float looks) {
        FroschConfig c = FroschConfig.get();
        float w = r - x, dark = Anim.to("looksNight", time == 2 ? 1 : 0, 5), late = Anim.to("looksEvening", time == 1 ? 1 : 0, 5), day = Math.max(0, 1 - dark - late);
        int high = Looks.blendSky(mixed(HIGH, day, late, dark)), low = mixed(LOW, day, late, dark);
        if (c.skyEnabled && PaintedSky.of(c.skyPreset) == null) {
            Looks.Tint t = Looks.tint(c.skyPreset, c.skyColor, c.skyStrength);
            low = Gfx.lerpColor(Looks.blend(low, t.sky(), t.strength() / 100f * 0.7f), Looks.blend(low, t.sunset(), 0.9f), 0.25f + 0.65f * late);
        }
        Gfx.round(x, y, r, ground + 1, 0, 0, high, low);
        SkyArt.Sky painted = c.skyEnabled ? PaintedSky.of(c.skyPreset) : null;
        float shown = 0;
        if (painted != null) {
            Identifier[] wide = PaintedSky.wide(c.skyPreset);
            shown = Anim.to("looksPainted" + c.skyPreset, wide == null ? 0 : 1, 6) * (c.skyAlways ? 1 : dark + 0.4f * late);
            if (wide == null) Ui.spinner(x + w / 2, (y + ground) / 2, 8);
            else {
                float drift = (float) (Anim.now() / 1e9 * 0.35 % 360);
                wide(wide[0], x, y, w, b, ground, scale, looks, Gfx.alpha(0xFFFFFFFF, shown));
                wide(wide[1], x, y, w, b, ground, scale, looks + drift, Gfx.alpha(0xFFFFFFFF, shown));
            }
            low = Gfx.lerpColor(low, 0xFF000000 | painted.haze(), shown);
        }
        // stars of the normal night
        Random rnd = new Random(7);
        for (int i = 0; i < 70 && dark > 0.02f && shown < 0.98f; i++) {
            float sx = around(rnd.nextFloat() * 360 - looks) * (float) Math.PI / 180 * scale + x + w / 2, sy = ground - rnd.nextFloat() * (ground - y), a = rnd.nextFloat() * 6.28f;
            Gfx.circle(sx, sy, 0.5f + 0.4f * rnd.nextFloat(), Gfx.alpha(0xFFFFFFFF, dark * (1 - shown) * (0.45f + 0.35f * (float) Math.sin(Anim.time() * 1.7f + a))));
        }
        // the sun goes down on one side and the moon comes up on the other
        float size = 0.13f * scale, sunUp = Anim.lerp(0.80f, 0.04f, late) - 1.3f * dark, moonUp = -0.5f + 1.25f * dark, sx = x + w / 2 + around(24 - looks) * (float) Math.PI / 180 * scale, mx = x + w / 2 + around(-22 - looks) * (float) Math.PI / 180 * scale;
        if (sunUp > -0.2f) {
            float sy = ground - sunUp * scale;
            Gfx.glow(sx, sy, size * 2.6f, size * 2.6f, Gfx.lerpColor(0x70FFF6C8, 0x80FFA050, late));
            Gfx.fill(sx - size / 2, sy - size / 2, sx + size / 2, sy + size / 2, Gfx.lerpColor(0xFFFFFEE8, 0xFFFFE0A0, late));
        }
        if (moonUp > -0.2f) {
            float my = ground - moonUp * scale;
            size *= 0.72f;
            Gfx.glow(mx, my, size * 2.4f, size * 2.4f, 0x38CFE0FF);
            Gfx.fill(mx - size / 2, my - size / 2, mx + size / 2, my + size / 2, 0xFFE6EBF2);
            Gfx.fill(mx - size * 0.28f, my - size * 0.22f, mx - size * 0.02f, my + size * 0.04f, 0xFFC4CCD8);
            Gfx.fill(mx + size * 0.10f, my + size * 0.08f, mx + size * 0.34f, my + size * 0.30f, 0xFFCDD4DF);
        }
        return low;
    }

    private static int mixed(int[] colors, float day, float late, float dark) {
        int c = Gfx.lerpColor(colors[0], colors[1], late);
        return Gfx.lerpColor(c, colors[2], dark);
    }

    /** Degrees from -180 to 180. */
    private static float around(float a) {
        return a - 360 * Math.round(a / 360);
    }

    /** Draws the part of a wide picture that the player looks at. It has no end: the left side fits to the right one. */
    private static void wide(Identifier tex, float x, float y, float w, float b, float ground, float scale, float looks, int color) {
        // pixels of the picture per unit of the menu
        float px = PaintedSky.WIDE_W / (2 * (float) Math.PI) / scale, u = PaintedSky.WIDE_W / 2f + looks / 360 * PaintedSky.WIDE_W - w / 2 * px;
        float line = PaintedSky.WIDE_H - PaintedSky.BELOW * scale * px, top = (line - (ground - y) * px) / PaintedSky.WIDE_H, end = (line + (b - ground) * px) / PaintedSky.WIDE_H;
        u /= PaintedSky.WIDE_W;
        u -= (float) Math.floor(u);
        float right = u + w * px / PaintedSky.WIDE_W, first = Math.min(w, (1 - u) * PaintedSky.WIDE_W / px);
        Gfx.picture(tex, x, y, x + first, b, u, top, Math.min(1, right), end, color);
        if (right > 1) Gfx.picture(tex, x + first, y, x + w, b, 0, top, right - 1, end, color);
    }

    /** Hills of blocks; the ones far away are as pale as the horizon. */
    private void hills(float x, float r, float ground, float b, float scale, float looks, int haze) {
        float dark = Anim.to("looksNight", time == 2 ? 1 : 0, 5), light = 1 - 0.72f * dark - 0.25f * Anim.to("looksEvening", time == 1 ? 1 : 0, 5), mid = (x + r) / 2;
        for (int k = 0; k < 3; k++) {
            int color = Gfx.lerpColor(haze, Gfx.lerpColor(0xFF000000, k == 2 ? 0xFF5E9A48 : 0xFF6FA35C, light), k == 0 ? 0.22f : k == 1 ? 0.52f : 1);
            float block = (k == 0 ? 0.022f : k == 1 ? 0.034f : 0.06f) * scale, step = block / scale * 180 / (float) Math.PI;
            int first = (int) Math.floor((looks - (mid - x) / scale * 180 / Math.PI) / step);
            for (int i = first; ; i++) {
                float px = mid + (i * step - looks) * (float) Math.PI / 180 * scale;
                if (px > r) break;
                double a = Math.toRadians(i * step);
                float up = (float) (k == 2 ? 0.4 + 0.5 * Math.sin(a * 5 + 1) + 0.3 * Math.sin(a * 11) : 1.8 + 1.6 * Math.sin(a * (3 + k * 2) + k * 2) + 1.1 * Math.sin(a * (9 + k * 4) + 1));
                float top = ground - Math.max(k == 2 ? -1 : 0, Math.round(up)) * block * (k == 2 ? 0.5f : 1);
                Gfx.fill(px, top, px + block + 0.3f, b, color);
                if (k == 2) Gfx.fill(px, top, px + block + 0.3f, top + 1.5f, Gfx.lerpColor(0xFF000000, 0xFF86C462, light));
            }
        }
    }

    /** Sparks that fly out of a totem in the chosen colors. */
    private void pop(float cx, float cy, float w, float h, float t, float tall) {
        boolean still = !FroschConfig.get().uiAnimations;
        Random rnd = new Random(still ? 1 : Anim.millis() / 2600);
        float p = Anim.clamp(t * 1.5f);
        for (int i = 0; i < 110; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            float far = (0.15f + 0.85f * rnd.nextFloat()) * w * 0.42f * (1 - (1 - p) * (1 - p)), size = 1.2f + rnd.nextFloat() * 1.8f, fall = h * 0.26f * p * p;
            int rgb = Looks.totemColor(FroschConfig.get().totemColors, rnd);
            float px = cx + far * (float) Math.cos(a), py = cy + far * 0.7f * (float) Math.sin(a) + fall;
            if (p > 0.01f) Gfx.fill(px - size, py - size, px + size, py + size, Gfx.alpha(0xFF000000 | rgb, 1 - p * p));
        }
        float grow = Anim.out(Anim.clamp(t * 6)) * (1 - Anim.clamp((t - 0.45f) * 5)), size = tall * 0.46f * grow;
        if (size < 1) return;
        Gfx.push();
        Gfx.turn(12 * (float) Math.sin(t * 22), cx, cy);
        Gfx.item(totem, cx - size / 2, cy - size / 2, size);
        Gfx.pop();
    }
}
