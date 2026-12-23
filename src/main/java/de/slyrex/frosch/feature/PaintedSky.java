package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.commands.RenderPass;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.art.SkyArt;
import de.slyrex.frosch.art.SkyArt.Painter;
import de.slyrex.frosch.art.SkyArt.Sky;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/** The skies of SkyArt in the world and in the menu. They are painted in the background as soon as somebody chooses one. */
public final class PaintedSky {
    /** Sky styles from this number on are painted, see FroschConfig.skyPreset. */
    public static final int FIRST = 100;
    /** Size of one small picture of a sky; all of them are in one image, one below the other. */
    public static final int TILE_W = 192, TILE_H = 72;
    /** The wide picture shows all sides next to each other. Up and down it is stretched like a sea map, so that round things stay round. */
    public static final int WIDE_W = 2048, WIDE_H = 440;
    /** How far the wide picture goes below the horizon, in the measure of its width: the full width is 2 pi. */
    public static final float BELOW = 0.1225f;
    private static final int BACK = 768, FRONT = 512;
    private static final Identifier TILES = FroschClient.id("sky/tiles"), WIDE_BACK = FroschClient.id("sky/back"), WIDE_FRONT = FroschClient.id("sky/front");

    private static final ExecutorService PAINTER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "frosch-sky");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    /** The sky that should be in the world, and the one that is ready. */
    private static int wanted = -1, ready = -1;
    private static CustomSky.SkyTexture back, front;
    /** How much of it was visible in the last picture of the world, and when that was. */
    private static float strength;
    private static long drawn, since;

    private static boolean tilesAsked, tilesReady;
    private static int wideAsked = -1, wideReady = -1;

    private PaintedSky() {
    }

    /** The painted sky with this style, or null when the style is only a color. */
    public static Sky of(int preset) {
        int i = preset - FIRST;
        return i >= 0 && i < SkyArt.ALL.length ? SkyArt.ALL[i] : null;
    }

    // ---------- in the world ----------

    /** How much of the chosen sky is visible at this time of the day. */
    static float strength(int time, float rain) {
        strength = 0;
        FroschConfig c = FroschConfig.get();
        int want = c.skyEnabled && of(c.skyPreset) != null ? c.skyPreset - FIRST : -1;
        if (want != wanted) {
            wanted = want;
            if (want < 0) show(-1, null, null);
            else PAINTER.execute(() -> paint(want));
        }
        if (want >= 0 && ready == want) strength = (c.skyAlways ? 1 : night(time)) * (1 - 0.5f * rain) * Math.min(1, (System.nanoTime() - since) / 8e8f);
        return strength;
    }

    static void draw(RenderPass pass) {
        drawn = System.nanoTime();
        // both turn slowly against each other, so the sky is never still
        double turn = drawn / 1e9 * 0.0035 % (Math.PI * 200);
        CustomSky.draw(pass, back, 0, strength, new Matrix4f().rotationY((float) turn));
        CustomSky.draw(pass, front, SkyArt.ALL[ready].shines() ? 1 : 0, strength, new Matrix4f().rotationY((float) (-turn * 2.5)));
    }

    /** 1 at night, 0 during the day. */
    private static float night(int time) {
        return Math.max(0, Math.min(1, Math.min((time - 12600) / 1200f, (23400 - time) / 1200f)));
    }

    /** Haze far away gets the color of the horizon. Nothing happens where no sky is drawn, like in the Nether. */
    static boolean fog(org.joml.Vector4f fog) {
        if (!visible()) return false;
        int haze = SkyArt.ALL[ready].haze();
        fog.set(fog.x + ((haze >> 16 & 255) / 255f - fog.x) * strength, fog.y + ((haze >> 8 & 255) / 255f - fog.y) * strength, fog.z + ((haze & 255) / 255f - fog.z) * strength, fog.w);
        return true;
    }

    /** Clouds take a part of the color of the sky and get more see-through. */
    static int clouds(int argb) {
        if (!visible()) return argb;
        int haze = SkyArt.ALL[ready].haze(), out = Math.round((argb >>> 24) * (1 - 0.35f * strength)) << 24;
        float light = 0.6f + 0.4f * Math.max(argb >> 16 & 255, Math.max(argb >> 8 & 255, argb & 255)) / 255f;
        for (int s = 0; s <= 16; s += 8) {
            int own = argb >> s & 255, sky = Math.round(((haze >> s & 255) * 0.8f + 51) * light);
            out |= Math.round(own + (sky - own) * 0.85f * strength) << s;
        }
        return out;
    }

    /** Not in the Nether, where no sky is drawn. */
    private static boolean visible() {
        return ready >= 0 && strength > 0 && System.nanoTime() - drawn < 300_000_000L;
    }

    private static void paint(int i) {
        Sky s = SkyArt.ALL[i];
        long from = System.nanoTime();
        NativeImage b = box(s.back(), BACK, 0xFF000000 | s.haze()), f = box(s.front(), FRONT, 0);
        FroschClient.LOG.info("Painted the sky {} in {} ms", s.name(), (System.nanoTime() - from) / 1_000_000);
        Minecraft.getInstance().execute(() -> {
            if (wanted == i) show(i, new CustomSky.SkyTexture(b, BACK), new CustomSky.SkyTexture(f, FRONT));
            else {
                b.close();
                f.close();
            }
        });
    }

    private static void show(int i, CustomSky.SkyTexture newBack, CustomSky.SkyTexture newFront) {
        if (back != null) back.close();
        if (front != null) front.close();
        back = newBack;
        front = newFront;
        ready = i;
        since = System.nanoTime();
    }

    /** All six sides of the sky box in one picture; below is the color of everything under the horizon. */
    private static NativeImage box(Painter p, int size, int below) {
        Matrix4f[] sides = CustomSky.sides();
        for (Matrix4f m : sides) m.rotateLocalY((float) Math.toRadians(-90));
        return image(3 * size, 2 * size, (x, y, d) -> {
            d.set(x % size * 2f / (size - 1) - 1, -1, y % size * 2f / (size - 1) - 1);
            sides[x / size + y / size * 3].transformDirection(d).normalize();
            return d.y < -0.03f ? below : p.at(d.x, d.y, d.z);
        });
    }

    private interface Pixel {
        /** d can be used for calculating. */
        int at(int x, int y, Vector3f d);
    }

    private static NativeImage image(int w, int h, Pixel p) {
        int[] px = new int[w * h];
        IntStream.range(0, h).parallel().forEach(y -> {
            Vector3f d = new Vector3f();
            for (int x = 0; x < w; x++) px[y * w + x] = p.at(x, y, d);
        });
        NativeImage img = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) img.setPixel(x, y, px[y * w + x]);
        return img;
    }

    // ---------- in the menu ----------

    /** Small pictures of all skies in one image, or null while they are being painted. */
    public static Identifier tiles() {
        if (!tilesAsked) {
            tilesAsked = true;
            PAINTER.execute(() -> {
                float f = TILE_W / 2f / (float) Math.tan(Math.toRadians(40));
                NativeImage img = image(TILE_W, TILE_H * SkyArt.ALL.length, (x, y, d) -> {
                    Sky s = SkyArt.ALL[y / TILE_H];
                    d.set(x + 0.5f - TILE_W / 2f, TILE_H / 2f - y % TILE_H - 0.5f, -f).normalize().rotateX((float) Math.toRadians(s.look()));
                    int b = s.back().at(d.x, d.y, d.z), t = s.front().at(d.x, d.y, d.z);
                    return 0xFF000000 | over(b, t, s.shines());
                });
                Minecraft.getInstance().execute(() -> {
                    Minecraft.getInstance().getTextureManager().register(TILES, new CustomSky.SkyTexture(img, 0));
                    tilesReady = true;
                });
            });
        }
        return tilesReady ? TILES : null;
    }

    /** The wide pictures of one sky, its back and its front; null while they are being painted. */
    public static Identifier[] wide(int preset) {
        int i = preset - FIRST;
        if (i != wideAsked) {
            wideAsked = i;
            PAINTER.execute(() -> {
                if (wideAsked != i) return;
                Sky s = SkyArt.ALL[i];
                NativeImage b = image(WIDE_W, WIDE_H, (x, y, d) -> at(s.back(), x, y)), f = image(WIDE_W, WIDE_H, (x, y, d) -> s.shines() ? glass(at(s.front(), x, y)) : at(s.front(), x, y));
                Minecraft.getInstance().execute(() -> {
                    Minecraft.getInstance().getTextureManager().register(WIDE_BACK, new CustomSky.SkyTexture(b, 0));
                    Minecraft.getInstance().getTextureManager().register(WIDE_FRONT, new CustomSky.SkyTexture(f, 0));
                    wideReady = i;
                });
            });
        }
        return wideReady == i ? new Identifier[]{WIDE_BACK, WIDE_FRONT} : null;
    }

    /** One point of the wide picture. In the middle of it is the north, where the moon and the planets are. */
    private static int at(Painter p, int x, int y) {
        double side = (x + 0.5) / WIDE_W * Math.PI * 2 - Math.PI, up = 2 * Math.atan(Math.exp((WIDE_H - y - 0.5) / WIDE_W * Math.PI * 2 - BELOW)) - Math.PI / 2, flat = Math.cos(up);
        return p.at((float) (Math.sin(side) * flat), (float) Math.sin(up), (float) (-Math.cos(side) * flat));
    }

    /** Light on black as a see-through color that looks nearly the same over a dark sky. */
    private static int glass(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, a = Math.max(r, Math.max(g, b));
        return a == 0 ? 0 : a << 24 | r * 255 / a << 16 | g * 255 / a << 8 | b * 255 / a;
    }

    private static int over(int below, int c, boolean shines) {
        int out = 0;
        for (int s = 0; s <= 16; s += 8) {
            int a = below >> s & 255, b = c >> s & 255;
            out |= (shines ? Math.min(255, a + b) : Math.round(a + (b - a) * (c >>> 24) / 255f)) << s;
        }
        return out;
    }
}
