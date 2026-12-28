package de.slyrex.frosch.phone;

import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.biome.Biome;

import java.util.Locale;

/** The weather of the place where the player stands: the biome, the sky, and when the sun goes down. */
final class WeatherApp extends App {
    private static final String[] MOONS = {"Full moon", "Waning gibbous", "Last quarter", "Waning crescent", "New moon", "Waxing crescent", "First quarter", "Waxing gibbous"};
    private final Scroll list = new Scroll();

    @Override
    boolean dark() {
        return true;
    }

    private static long day() {
        var level = Minecraft.getInstance().level;
        return level == null ? 6000 : Math.floorMod(level.getOverworldClockTime(), 24000L);
    }

    static boolean night() {
        long t = day();
        return t > 13000 && t < 23000;
    }

    private static boolean outside() {
        return Session.dimension().equals("overworld");
    }

    /** The clock of the game. */
    static String clock() {
        long t = (day() + 6000) % 24000;
        return String.format(Locale.ROOT, "%02d:%02d", t / 1000, t % 1000 * 60 / 1000);
    }

    /** Real minutes until the night or the morning. */
    static String until() {
        long t = day(), to = night() ? 23000 : t >= 23000 ? 24000 + 13000 : 13000;
        return Time.length((to - t) / 20);
    }

    static String next() {
        return Minecraft.getInstance().level == null ? "" : !outside() ? "No sun here" : (night() ? "Morning in " : "Night in ") + until();
    }

    static String place() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return "No world";
        String id = mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(k -> k.identifier().getPath()).orElse("");
        return id.isEmpty() ? "Somewhere" : words(id);
    }

    private static String words(String id) {
        String s = id.substring(id.lastIndexOf('/') + 1).replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String sky(Minecraft mc) {
        if (mc.level == null) return "";
        String dim = Session.dimension();
        if (dim.equals("the_nether")) return "Hot and dry";
        if (dim.equals("the_end")) return "Dark and still";
        boolean rain = mc.level.isRaining(), wet = mc.player != null && biome(mc).hasPrecipitation(), snow = wet && biome(mc).getBaseTemperature() < 0.15f;
        if (mc.level.isThundering()) return wet ? "Thunderstorm" : "Dry thunderstorm";
        if (rain) return snow ? "Snow" : wet ? "Rain" : "Cloudy";
        return night() ? "Clear night" : "Sunny";
    }

    static String sky() {
        return sky(Minecraft.getInstance());
    }

    private static Biome biome(Minecraft mc) {
        return mc.level.getBiome(mc.player.blockPosition()).value();
    }

    /** Made up out of the temperature of the biome and the height, so that snow is below zero. */
    private static int degrees(Minecraft mc) {
        if (mc.level == null || mc.player == null) return 20;
        String dim = Session.dimension();
        if (dim.equals("the_nether")) return 66;
        if (dim.equals("the_end")) return -12;
        float t = biome(mc).getBaseTemperature() * 27 - 4, high = Math.max(0, mc.player.getBlockY() - 80) * 0.05f;
        return Math.round(t - high - (night() ? 6 : 0) - (mc.level.isRaining() ? 3 : 0));
    }

    @Override
    void draw() {
        Minecraft mc = mc();
        boolean rain = mc.level != null && mc.level.isRaining() && outside(), night = night();
        String dim = mc.level == null ? "overworld" : Session.dimension();
        int up = dim.equals("the_nether") ? 0xFF4A0F0A : dim.equals("the_end") ? 0xFF0D0818 : night ? 0xFF0B1433 : rain ? 0xFF4B5E70 : 0xFF2B7FDE, low = dim.equals("the_nether") ? 0xFFB4441C : dim.equals("the_end") ? 0xFF4A3A66 : night ? 0xFF2C3F70 : rain ? 0xFF8EA1B2 : 0xFF7FC4F6;
        float top = y1 - PhoneScreen.BAR, bottom = y2 + PhoneScreen.FOOT, t = Anim.time();
        Gfx.round(x1, top, x2, bottom, 14, 14, up, low);
        if (night && !rain) for (int i = 0; i < 30; i++) Gfx.fill(x1 + w() * part(i * 0.618f), top + (bottom - top) * 0.6f * part(i * 0.377f), x1 + w() * part(i * 0.618f) + 0.9f, top + (bottom - top) * 0.6f * part(i * 0.377f) + 0.9f, Gfx.alpha(0xFFFFFFFF, 0.4f + 0.5f * Math.abs((float) Math.sin(t + i))));
        if (!night && !rain && outside()) Gfx.glow(x2 - 24, top + 40, 80, 80, 0x80FFF2B0);
        if (rain) for (int i = 0; i < 40; i++) {
            float x = x1 + w() * part(i * 0.381f + 0.02f * t), y = top + (bottom - top) * part(i * 0.137f + t * (0.9f + i % 5 * 0.08f));
            Gfx.fill(x, y, x + 0.6f, y + 7, 0x60FFFFFF);
        }
        int start = list.begin(x1, y1, x2, y2);
        float y = start + 12;
        Gfx.centered(false, 11, Gfx.clip(place(), w() - 16, false, 11), cx(), y, 0xFFFFFFFF);
        String d = degrees(mc) + "°";
        Gfx.centered(false, 40, d, cx() + 5, y + 12, 0xFFFFFFFF);
        Gfx.centered(false, 7.5f, sky(mc), cx(), y + 57, 0xE0FFFFFF);
        y += 78;
        if (mc.level == null || mc.player == null) {
            y = Kit.centered("Join a world to see its weather.", y, w() - 30, Kit.SUB, 0xC0FFFFFF);
            list.end(start, (int) y);
            return;
        }
        if (outside()) {
            y = box(y, 56, "Sun", Icon.SUN, b -> sun(b));
            long moon = Math.floorMod(mc.level.getOverworldClockTime() / 24000, 8L);
            y = box(y, 40, "Moon tonight", Icon.MOON, b -> {
                moon(b[0] + 22, b[1] + 26, 9, (int) moon);
                Gfx.text(true, 7.5f, MOONS[(int) moon], b[0] + 40, b[1] + 17, 0xFFFFFFFF);
                Gfx.text(false, 5.8f, moon == 0 ? "Many slimes in the swamp" : moon == 4 ? "No slimes in the swamp" : (8 - moon) % 8 + " days until full moon", b[0] + 40, b[1] + 27, 0xC0FFFFFF);
            });
        }
        float half = (w() - 2 * Kit.PAD - 5) / 2, bx = x1 + Kit.PAD;
        var at = mc.player.blockPosition();
        String[][] all = {{"Height", at.getY() + " m"}, {"Light here", mc.level.getMaxLocalRawBrightness(at) + " of 15"}, {"Falls here", !biome(mc).hasPrecipitation() ? "Nothing" : biome(mc).getBaseTemperature() < 0.15f ? "Snow" : "Rain"}, {"Day", String.valueOf(mc.level.getOverworldClockTime() / 24000)}};
        for (int i = 0; i < all.length; i++) {
            float a = bx + i % 2 * (half + 5), ty = y + i / 2 * 37;
            Gfx.round(a, ty, a + half, ty + 32, 9, 0x30FFFFFF);
            Gfx.text(true, 5.4f, all[i][0], a + 7, ty + 6, 0xB0FFFFFF);
            Gfx.text(false, 11, all[i][1], a + 7, ty + 14, 0xFFFFFFFF);
        }
        list.end(start, (int) y + 80);
    }

    private float box(float y, float h, String title, Icon icon, java.util.function.Consumer<float[]> paint) {
        float a = x1 + Kit.PAD, b = x2 - Kit.PAD;
        Gfx.round(a, y, b, y + h, 9, 0x30FFFFFF);
        icon.draw(a + 11, y + 8.5f, 7, 0xB0FFFFFF);
        Gfx.text(true, 5.4f, title, a + 17, y + 6, 0xB0FFFFFF);
        paint.accept(new float[]{a, y, b, y + h});
        return y + h + 5;
    }

    /** The way of the sun over the day, and where it is now. */
    private void sun(float[] b) {
        float a = b[0] + 8, right = b[2] - 8, mid = b[1] + 34, high = 15;
        float lx = a, ly = mid + high;
        for (int i = 1; i <= 40; i++) {
            float k = i / 40f, x = a + (right - a) * k, y = mid + high * (float) Math.cos(k * 2 * Math.PI);
            Gfx.line(lx, ly, x, y, 1.6f, y < mid ? 0xB0FFFFFF : 0x40FFFFFF);
            lx = x;
            ly = y;
        }
        Gfx.fill(a, mid, right, mid + 0.6f, 0x60FFFFFF);
        // midnight is on both edges
        float k = ((day() + 6000) % 24000) / 24000f, x = a + (right - a) * k, y = mid + high * (float) Math.cos(k * 2 * Math.PI);
        Gfx.glow(x, y, 9, 9, 0x90FFF0B0);
        Gfx.circle(x, y, 3.2f, 0xFFFFE07A);
        Kit.right(false, 5.5f, next(), right, b[1] + 6, 0xE0FFFFFF);
    }

    /** phase 0 is full, 4 is new. */
    private static void moon(float cx, float cy, float r, int phase) {
        Gfx.circle(cx, cy, r, 0xFFECEAD8);
        Gfx.circle(cx - r * 0.3f, cy - r * 0.2f, r * 0.2f, 0xFFD3D0BB);
        Gfx.circle(cx + r * 0.25f, cy + r * 0.35f, r * 0.26f, 0xFFD3D0BB);
        if (phase == 0) return;
        if (phase == 4) {
            Gfx.circle(cx, cy, r, 0xF0202A48);
            return;
        }
        boolean gone = phase < 4;
        float k = phase < 4 ? phase / 4f : (8 - phase) / 4f;
        // stripes, because the shadow of a moon is no plain circle
        for (int i = 0; i < 24; i++) {
            float y = -1 + (i + 0.5f) / 12, half = (float) Math.sqrt(Math.max(0, 1 - y * y)) * r, edge = half * (1 - 2 * k);
            float a = gone ? edge : -half, b = gone ? half : -edge;
            Gfx.fill(cx + a, cy + (y - 0.043f) * r, cx + b, cy + (y + 0.043f) * r, 0xE8202A48);
        }
    }

    private static float part(float v) {
        return v - (float) Math.floor(v);
    }
}
