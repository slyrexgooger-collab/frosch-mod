package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.Window;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.phone.Phone;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.Base64;
import java.util.BitSet;

/** The player's own crosshair: many shapes, or painted pixel by pixel. */
public final class Crosshair {
    public static final String[] STYLES = {"Cross", "Dot", "Cross + dot", "Circle", "T-shape", "Circle + dot", "X", "Corners",
            "Diamond", "Arrow", "Segments", "Scope", "Frog", "Painted"};
    public static final int PAINTED = STYLES.length - 1;
    public static final int[] COLORS = {0x4ADE80, 0xFFFFFF, 0xFF5555, 0xFFE066, 0x55FFFF, 0xFF77DD, 0xB57FFF, 0x000000};
    /** Width and height of the painted crosshair. */
    public static final int GRID = 15;
    private static final String CODE = "FROG-";
    private static final int FROG = 12;
    private static final String[] FROG_PIXELS = {
            ".##...##.",
            "#..#.#..#",
            "#..###..#",
            ".#######.",
            "#.......#",
            ".#######.",
    };

    private Crosshair() {
    }

    public static HudElement replace(HudElement original) {
        return (g, delta) -> {
            if (Phone.filming()) return;
            if (!FroschConfig.get().crosshairCustom) {
                original.extractRenderState(g, delta);
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui.hud.isHidden() || !mc.options.getCameraType().isFirstPerson() || mc.player == null || mc.player.isSpectator()) return;
            Window w = mc.getWindow();
            float scale = Math.max(1, w.getGuiScale());
            Gfx.begin(g);
            draw(w.getWidth() / 2 / scale, w.getHeight() / 2 / scale, FroschConfig.get().crosshairStyle, spread(mc.player));
            cooldown(mc, w.getWidth() / 2 / scale, w.getHeight() / 2 / scale);
            Gfx.end();
        };
    }

    /** Gets wider while the player moves or hits. */
    private static float spread(LocalPlayer p) {
        if (!FroschConfig.get().crosshairDynamic) return 0;
        double speed = Math.hypot(p.getX() - p.xo, p.getZ() - p.zo);
        return Anim.spring("crosshairSpread", (float) Math.min(4, speed * 14) + (p.isSwinging() ? 2.5f : 0));
    }

    /** Replaces Minecraft's attack bar, which belongs to its own crosshair. */
    private static void cooldown(Minecraft mc, float cx, float cy) {
        FroschConfig c = FroschConfig.get();
        float t = mc.player.getAttackStrengthScale(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        if (!c.crosshairCooldown || t >= 1 || mc.options.attackIndicator().get() != AttackIndicatorStatus.CROSSHAIR) return;
        float y = cy + 12;
        Gfx.pill(cx - 8, y, cx + 8, y + 2, 0x80000000);
        Gfx.pill(cx - 8, y, cx - 8 + Math.max(2, 16 * t), y + 2, color());
    }

    private static int color() {
        FroschConfig c = FroschConfig.get();
        int rgb = c.crosshairRainbow ? Gfx.rainbow(0) : c.crosshairColor;
        return Math.round(Math.max(10, Math.min(100, c.crosshairOpacity)) * 2.55f) << 24 | rgb & 0xFFFFFF;
    }

    /** Draws a crosshair around a point, also for the previews in the menu. */
    public static void draw(float cx, float cy, int style, float spread) {
        FroschConfig c = FroschConfig.get();
        style = Math.floorMod(style, STYLES.length);
        float unit = c.crosshairFine ? 0.5f : 1;
        int color = color(), dark = Math.round((color >>> 24) * 0.75f) << 24;
        if (c.crosshairOutline) shape(cx, cy, style, unit, spread, unit, dark);
        shape(cx, cy, style, unit, spread, 0, color);
    }

    /** The little frog; unit is the size of its pixels. */
    public static void frog(float cx, float cy, float unit, float grow, int color) {
        pixels(cx, cy, unit, grow, color, FROG_PIXELS[0].length(), FROG_PIXELS.length, (x, y) -> FROG_PIXELS[y].charAt(x) == '#');
    }

    /** One pass; grow makes everything bigger for the dark outline. */
    private static void shape(float cx, float cy, int style, float unit, float spread, float grow, int color) {
        FroschConfig c = FroschConfig.get();
        float t = Math.max(1, c.crosshairThickness) * unit, s = Math.max(1, c.crosshairSize) * unit;
        float gap = Math.max(0, c.crosshairGap) * unit + spread, h = t / 2, r = gap + s;
        switch (style) {
            case 0, 2, 4 -> {
                bar(cx - r, cy - h, cx - gap, cy + h, grow, color);
                bar(cx + gap, cy - h, cx + r, cy + h, grow, color);
                bar(cx - h, cy + gap, cx + h, cy + r, grow, color);
                if (style != 4) bar(cx - h, cy - r, cx + h, cy - gap, grow, color);
                if (style == 2) bar(cx - h, cy - h, cx + h, cy + h, grow, color);
            }
            case 1 -> bar(cx - h - unit / 2, cy - h - unit / 2, cx + h + unit / 2, cy + h + unit / 2, grow, color);
            case 3, 5 -> {
                Gfx.ellipseLine(cx, cy, r + grow, r + grow, t + 2 * grow, color);
                if (style == 5) Gfx.circle(cx, cy, h + 0.3f + grow, color);
            }
            case 6 -> {
                for (int i = 0; i < 4; i++) {
                    float dx = (i & 1) == 0 ? -0.7071f : 0.7071f, dy = i < 2 ? -0.7071f : 0.7071f;
                    Gfx.line(cx + dx * (gap - grow), cy + dy * (gap - grow), cx + dx * (r + grow), cy + dy * (r + grow), t + 2 * grow, color);
                }
            }
            case 7 -> {
                float l = Math.max(t, s * 0.6f);
                for (int i = 0; i < 4; i++) {
                    float sx = (i & 1) == 0 ? -1 : 1, sy = i < 2 ? -1 : 1, x = cx + sx * r, y = cy + sy * r;
                    bar(Math.min(x, x - sx * l), Math.min(y, y - sy * t), Math.max(x, x - sx * l), Math.max(y, y - sy * t), grow, color);
                    bar(Math.min(x, x - sx * t), Math.min(y, y - sy * l), Math.max(x, x - sx * t), Math.max(y, y - sy * l), grow, color);
                }
            }
            case 8 -> {
                for (int i = 0; i < 4; i++) {
                    double a = Math.PI / 2 * i, b = a + Math.PI / 2;
                    float k = grow * 0.5f / Math.max(0.1f, r);
                    float x1 = cx + r * (float) Math.sin(a - k), y1 = cy - r * (float) Math.cos(a - k), x2 = cx + r * (float) Math.sin(b + k), y2 = cy - r * (float) Math.cos(b + k);
                    Gfx.line(x1, y1, x2, y2, t + 2 * grow, color);
                }
                Gfx.circle(cx, cy, h + grow, color);
            }
            case 9 -> {
                float w = s + gap;
                Gfx.line(cx + grow * 0.7f, cy - grow, cx - w - grow * 0.7f, cy + w + grow * 0.7f, t + 2 * grow, color);
                Gfx.line(cx - grow * 0.7f, cy - grow, cx + w + grow * 0.7f, cy + w + grow * 0.7f, t + 2 * grow, color);
            }
            case 10 -> {
                float extra = (float) Math.toDegrees(grow / Math.max(1, r));
                for (int i = 0; i < 4; i++) {
                    Gfx.arc(cx, cy, r + grow, t + 2 * grow, 90 * i + 18 - extra, 90 * i + 72 + extra, color);
                }
                Gfx.circle(cx, cy, h + 0.2f + grow, color);
            }
            case 11 -> {
                float in = Math.max(1, r * 0.45f);
                Gfx.ellipseLine(cx, cy, r + grow, r + grow, t + 2 * grow, color);
                bar(cx - r - in * 0.6f, cy - h, cx - in, cy + h, grow, color);
                bar(cx + in, cy - h, cx + r + in * 0.6f, cy + h, grow, color);
                bar(cx - h, cy - r - in * 0.6f, cx + h, cy - in, grow, color);
                bar(cx - h, cy + in, cx + h, cy + r + in * 0.6f, grow, color);
            }
            case FROG -> frog(cx, cy, unit, grow, color);
            default -> {
                BitSet set = painted();
                pixels(cx, cy, unit, grow, color, GRID, GRID, (x, y) -> set.get(y * GRID + x));
            }
        }
    }

    /** Straight edges on whole screen pixels, so thin lines stay sharp. */
    private static void bar(float x1, float y1, float x2, float y2, float grow, int color) {
        x1 = snap(x1);
        y1 = snap(y1);
        Gfx.fill(x1 - grow, y1 - grow, Math.max(x1 + 0.1f, snap(x2)) + grow, Math.max(y1 + 0.1f, snap(y2)) + grow, color);
    }

    private static float snap(float v) {
        float scale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
        return (float) Math.floor(v * scale + 0.5f) / scale;
    }

    private interface Pixel {
        boolean at(int x, int y);
    }

    private static void pixels(float cx, float cy, float unit, float grow, int color, int w, int h, Pixel p) {
        float left = snap(cx - w * unit / 2), top = snap(cy - h * unit / 2);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (!p.at(x, y)) continue;
                float px = left + x * unit, py = top + y * unit;
                if (grow == 0) {
                    Gfx.fill(px, py, px + unit, py + unit, color);
                    continue;
                }
                // the outline only where no other pixel is, so see-through colors do not add up
                for (int i = 0; i < 4; i++) {
                    int nx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), ny = y + (i == 2 ? 1 : i == 3 ? -1 : 0);
                    if (nx >= 0 && ny >= 0 && nx < w && ny < h && p.at(nx, ny)) continue;
                    float ox = left + nx * unit, oy = top + ny * unit;
                    Gfx.fill(ox, oy, ox + unit, oy + unit, color);
                }
            }
        }
    }

    // ---------- painted crosshair ----------

    private static String shownCode;
    private static BitSet shown = new BitSet();

    /** The painted pixels, row by row. */
    public static BitSet painted() {
        String code = FroschConfig.get().crosshairPixels;
        if (!code.equals(shownCode)) {
            BitSet read = decode(code);
            shown = read == null ? start() : read;
            shownCode = code;
        }
        return shown;
    }

    public static void paint(int x, int y, boolean on) {
        if (x < 0 || y < 0 || x >= GRID || y >= GRID) return;
        BitSet set = painted();
        if (set.get(y * GRID + x) == on) return;
        set.set(y * GRID + x, on);
        shownCode = FroschConfig.get().crosshairPixels = encode(set);
    }

    public static void clear() {
        FroschConfig.get().crosshairPixels = encode(new BitSet());
        FroschConfig.save();
    }

    /** Takes a code from another player. False if it is not a crosshair code. */
    public static boolean use(String code) {
        if (decode(code) == null) return false;
        FroschConfig.get().crosshairPixels = code.trim();
        FroschConfig.save();
        return true;
    }

    public static String code() {
        return encode(painted());
    }

    private static String encode(BitSet set) {
        byte[] b = new byte[(GRID * GRID + 7) / 8];
        for (int i = set.nextSetBit(0); i >= 0; i = set.nextSetBit(i + 1)) b[i / 8] |= (byte) (1 << i % 8);
        return CODE + Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private static BitSet decode(String code) {
        code = code == null ? "" : code.trim();
        if (!code.startsWith(CODE)) return null;
        try {
            byte[] b = Base64.getUrlDecoder().decode(code.substring(CODE.length()));
            if (b.length != (GRID * GRID + 7) / 8) return null;
            BitSet set = BitSet.valueOf(b);
            set.clear(GRID * GRID, Math.max(GRID * GRID + 1, set.length() + 1));
            return set;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** A small cross to start with. */
    private static BitSet start() {
        BitSet set = new BitSet();
        int m = GRID / 2;
        for (int i = 2; i <= 4; i++) {
            set.set(m * GRID + m - i);
            set.set(m * GRID + m + i);
            set.set((m - i) * GRID + m);
            set.set((m + i) * GRID + m);
        }
        set.set(m * GRID + m);
        return set;
    }
}
