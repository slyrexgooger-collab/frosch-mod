package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.Banana;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Coin;
import de.slyrex.frosch.ui.Critter;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import net.minecraft.client.Minecraft;

import java.time.LocalTime;

/** The pictures of the apps. Some are alive: the clock shows the time, the compass points to the north, the weather is the one outside. */
final class AppIcon {
    private static final int COLORFUL = 0, DARK = 1, TINTED = 2, GLASS = 3;
    /** How the icons look right now, and the color their signs get in the dark style. */
    private static int style, sign;

    private AppIcon() {
    }

    /** Inside of an app the pictures always have their own colors. */
    static void plain(Runnable picture) {
        style = COLORFUL;
        picture.run();
    }

    static void draw(String id, float cx, float cy, float size) {
        style = Math.floorMod(Phone.settings().icons, Style.ICONS.length);
        float s = size / 2;
        switch (id) {
            case "phone" -> {
                back(cx, cy, s, 0xFF5BF675, 0xFF0CBF2B);
                Icon.PHONE.draw(cx, cy, size * 0.66f, ink(0xFFFFFFFF));
            }
            case "messages" -> {
                back(cx, cy, s, 0xFF5BF675, 0xFF0CBF2B);
                int c = ink(0xFFFFFFFF);
                Gfx.triangle(cx - s * 0.36f, cy + s * 0.2f, cx - s * 0.52f, cy + s * 0.58f, cx, cy + s * 0.4f, c);
                Gfx.ellipse(cx, cy - s * 0.04f, s * 0.64f, s * 0.52f, c);
            }
            case "frogtime" -> {
                back(cx, cy, s, 0xFF5BF675, 0xFF0CBF2B);
                int c = ink(0xFFFFFFFF);
                Gfx.round(cx - s * 0.66f, cy - s * 0.38f, cx + s * 0.24f, cy + s * 0.38f, s * 0.2f, c);
                Gfx.triangle(cx + s * 0.32f, cy, cx + s * 0.68f, cy + s * 0.32f, cx + s * 0.68f, cy - s * 0.32f, c);
            }
            case "games" -> {
                back(cx, cy, s, 0xFF8E6BFF, 0xFF4B2BD6);
                Icon.GAMEPAD.draw(cx, cy, size * 0.7f, ink(0xFFFFFFFF));
            }
            case "friends" -> {
                back(cx, cy, s, 0xFFFFB347, 0xFFFF7A1A);
                Icon.USERS.draw(cx, cy, size * 0.66f, ink(0xFFFFFFFF));
            }
            case "camera" -> {
                back(cx, cy, s, 0xFFE9EAEE, 0xFFB9BBC3);
                Icon.CAMERA.draw(cx, cy, size * 0.68f, ink(0xFF24262B));
            }
            case "photos" -> photos(cx, cy, s);
            case "clock" -> clock(cx, cy, s);
            case "calculator" -> {
                back(cx, cy, s, 0xFF3C3C40, 0xFF1C1C1F);
                for (int j = 0; j < 4; j++) for (int i = 0; i < 4; i++) {
                    float x = cx + s * (-0.48f + 0.32f * i), y = cy + s * (-0.48f + 0.32f * j);
                    Gfx.circle(x, y, s * 0.125f, ink(i == 3 ? 0xFFFF9F0A : j == 0 ? 0xFFB5B5BA : 0xFFECECF0));
                }
            }
            case "notes" -> {
                back(cx, cy, s, 0xFFFFFFFF, 0xFFEDEDF0);
                if (style == COLORFUL) Gfx.round(cx - s, cy - s, cx + s, cy - s * 0.46f, s * 0.45f, 0, 0xFFFFD84A, 0xFFF7B500);
                else Gfx.round(cx - s * 0.6f, cy - s * 0.55f, cx + s * 0.6f, cy - s * 0.3f, s * 0.08f, ink(0xFFFFD84A));
                for (int i = 0; i < 3; i++) Gfx.fill(cx - s * 0.62f, cy + s * (-0.05f + 0.28f * i), cx + s * (i == 2 ? 0.2f : 0.62f), cy + s * (0.02f + 0.28f * i), ink(0xFFB9B9C0));
            }
            case "weather" -> weather(cx, cy, s);
            case "music" -> {
                back(cx, cy, s, 0xFFFF6B81, 0xFFF7213F);
                Icon.MUSIC.draw(cx, cy, size * 0.62f, ink(0xFFFFFFFF));
            }
            case "compass" -> compass(cx, cy, s);
            case "buddy" -> {
                back(cx, cy, s, 0xFFFFC9DE, 0xFFF585B4);
                Thing buddy = Outfit.mine().thing(Wardrobe.Slot.BUDDY);
                if (buddy != null) BuddyView.tile(buddy, cx, cy, size * 0.8f, 0);
                else Icon.PAW.draw(cx, cy, size * 0.62f, ink(0xFFFFFFFF));
            }
            case "frosch" -> {
                int a = Gfx.ACCENT;
                back(cx, cy, s, Gfx.lerpColor(a, 0xFFFFFFFF, 0.15f), Gfx.lerpColor(a, 0xFF000000, 0.4f));
                if (Phone.coinLook()) Coin.draw(cx, cy, s * 0.56f, 0.35f * (float) Math.sin(Anim.time()));
                else if (Phone.bananaLook()) Banana.draw(cx, cy, s * 0.62f, 9 * (float) Math.sin(Anim.time()));
                else if (Phone.critterLook()) Critter.draw(Phone.sheepLook(), cx, cy, s * 0.6f, 5 * (float) Math.sin(Anim.time()));
                else Icon.SLIDERS.draw(cx, cy, size * 0.62f, ink(0xFFFFFFFF));
            }
            case "settings" -> gear(cx, cy, s);
            case "coin" -> {
                back(cx, cy, s, 0xFF3A3010, 0xFF0C0A05);
                Coin.draw(cx, cy, s * 0.6f, Anim.time());
            }
            default -> {
                // a game on its own page
                GameTile.draw(id, cx, cy, s);
            }
        }
    }

    /** The colored square behind the sign. */
    static void back(float cx, float cy, float s, int top, int bottom) {
        float r = s * 0.46f;
        // the sign of a dark icon takes the color the square would have
        sign = Gfx.luminance(top & 0xFFFFFF) > 0.8f || Gfx.luminance(top & 0xFFFFFF) < 0.06f ? 0xFFF2F2F5 : Gfx.lerpColor(top, bottom, 0.35f);
        switch (style) {
            case DARK -> {
                top = 0xFF38383C;
                bottom = 0xFF151517;
            }
            case TINTED -> {
                top = Gfx.lerpColor(Style.TINT, 0xFF000000, 0.62f);
                bottom = Gfx.lerpColor(Style.TINT, 0xFF000000, 0.84f);
            }
            case GLASS -> {
                Gfx.round(cx - s, cy - s, cx + s, cy + s, r, 0x5CFFFFFF);
                Gfx.outline(cx - s, cy - s, cx + s, cy + s, r, 0x80FFFFFF);
                return;
            }
            default -> {
                // as it is
            }
        }
        Gfx.round(cx - s, cy - s, cx + s, cy + s, r, r, top, bottom);
    }

    /** The color of a sign in the style of the player. */
    static int ink(int color) {
        return switch (style) {
            case DARK -> Gfx.luminance(color & 0xFFFFFF) > 0.7f || Gfx.luminance(color & 0xFFFFFF) < 0.06f ? sign : color;
            case TINTED -> Gfx.lerpColor(Gfx.lerpColor(Style.TINT, 0xFF000000, 0.35f), Gfx.lerpColor(Style.TINT, 0xFFFFFFFF, 0.35f), 0.35f + 0.65f * Gfx.luminance(color & 0xFFFFFF));
            case GLASS -> Gfx.alpha(0xFFFFFFFF, 0.6f + 0.4f * Gfx.luminance(color & 0xFFFFFF));
            default -> color;
        };
    }

    private static void photos(float cx, float cy, float s) {
        back(cx, cy, s, 0xFFFFFFFF, 0xFFF4F4F6);
        int[] c = {0xFFF7A531, 0xFFF9D43C, 0xFFA7D14B, 0xFF45B678, 0xFF45B2D8, 0xFF5F6FD0, 0xFFB45FC4, 0xFFEB5264};
        for (int i = 0; i < 8; i++) {
            Gfx.push();
            Gfx.turn(i * 45, cx, cy);
            Gfx.ellipse(cx, cy - s * 0.4f, s * 0.2f, s * 0.32f, Gfx.alpha(ink(c[i]), 0.86f));
            Gfx.pop();
        }
    }

    private static void clock(float cx, float cy, float s) {
        back(cx, cy, s, 0xFF1E1E20, 0xFF000000);
        int face = ink(0xFFFFFFFF), hand = style == COLORFUL ? 0xFF111114 : style == GLASS ? 0xFF30343C : 0xFF08080A;
        Gfx.circle(cx, cy, s * 0.78f, face);
        for (int i = 0; i < 12; i++) {
            float a = i * 30 * 0.0174533f, x = (float) Math.sin(a), y = -(float) Math.cos(a);
            Gfx.circle(cx + x * s * 0.64f, cy + y * s * 0.64f, s * (i % 3 == 0 ? 0.05f : 0.03f), hand);
        }
        LocalTime t = LocalTime.now();
        float sec = t.getSecond() + t.getNano() / 1e9f, min = t.getMinute() + sec / 60, hour = t.getHour() % 12 + min / 60;
        hand(cx, cy, hour * 30, s * 0.38f, s * 0.09f, hand);
        hand(cx, cy, min * 6, s * 0.58f, s * 0.07f, hand);
        hand(cx, cy, sec * 6, s * 0.62f, s * 0.035f, style == COLORFUL ? 0xFFFF9F0A : hand);
    }

    static void hand(float cx, float cy, float degrees, float length, float width, int color) {
        float a = degrees * 0.0174533f;
        Gfx.line(cx, cy, cx + length * (float) Math.sin(a), cy - length * (float) Math.cos(a), width, color);
    }

    private static void weather(float cx, float cy, float s) {
        var level = Minecraft.getInstance().level;
        long time = level == null ? 6000 : level.getOverworldClockTime() % 24000;
        boolean night = time > 13000 && time < 23000, rain = level != null && level.isRaining();
        back(cx, cy, s, night ? 0xFF1B2A55 : rain ? 0xFF6F8296 : 0xFF3E9BF4, night ? 0xFF3B4F86 : rain ? 0xFFA3B2C0 : 0xFF7CC5F8);
        int sun = ink(night ? 0xFFF3F1DA : 0xFFFFD43C), cloud = ink(0xFFFFFFFF);
        Gfx.circle(cx - s * 0.2f, cy - s * 0.2f, s * 0.36f, sun);
        if (night && style == COLORFUL) Gfx.circle(cx - s * 0.04f, cy - s * 0.3f, s * 0.3f, 0xFF223362);
        Gfx.circle(cx - s * 0.12f, cy + s * 0.24f, s * 0.24f, cloud);
        Gfx.circle(cx + s * 0.18f, cy + s * 0.08f, s * 0.32f, cloud);
        Gfx.circle(cx + s * 0.44f, cy + s * 0.26f, s * 0.22f, cloud);
        Gfx.fill(cx - s * 0.12f, cy + s * 0.2f, cx + s * 0.44f, cy + s * 0.48f, cloud);
        if (rain) for (int i = 0; i < 3; i++) Gfx.line(cx + s * (-0.05f + 0.22f * i), cy + s * 0.56f, cx + s * (-0.11f + 0.22f * i), cy + s * 0.76f, s * 0.06f, cloud);
    }

    private static void compass(float cx, float cy, float s) {
        back(cx, cy, s, 0xFF232326, 0xFF08080A);
        var p = Minecraft.getInstance().player;
        float north = p == null ? 0 : -Places.heading(p.getYRot());
        int dial = ink(0xFFECECF0);
        for (int i = 0; i < 24; i++) {
            float a = (i * 15 + north) * 0.0174533f, x = (float) Math.sin(a), y = -(float) Math.cos(a), in = i % 6 == 0 ? 0.58f : 0.66f;
            Gfx.line(cx + x * s * in, cy + y * s * in, cx + x * s * 0.76f, cy + y * s * 0.76f, s * 0.045f, i == 0 ? ink(0xFFFF453A) : Gfx.alpha(dial, i % 6 == 0 ? 1 : 0.5f));
        }
        float a = north * 0.0174533f, x = (float) Math.sin(a), y = -(float) Math.cos(a), w = s * 0.13f;
        Gfx.triangle(cx + x * s * 0.5f, cy + y * s * 0.5f, cx + y * w, cy - x * w, cx - y * w, cy + x * w, ink(0xFFFF453A));
        Gfx.triangle(cx - x * s * 0.5f, cy - y * s * 0.5f, cx - y * w, cy + x * w, cx + y * w, cy - x * w, dial);
    }

    private static void gear(float cx, float cy, float s) {
        back(cx, cy, s, 0xFFD6D7DC, 0xFF8B8D95);
        int c = ink(0xFF45474F);
        for (int i = 0; i < 12; i++) hand(cx, cy, i * 30 + 15, s * 0.76f, s * 0.13f, c);
        Gfx.circle(cx, cy, s * 0.64f, c);
        Gfx.circle(cx, cy, s * 0.5f, style == COLORFUL ? 0xFFC3C5CC : Gfx.lerpColor(c, 0xFF000000, 0.65f));
        for (int i = 0; i < 3; i++) hand(cx, cy, i * 120, s * 0.55f, s * 0.12f, c);
        Gfx.circle(cx, cy, s * 0.2f, c);
        Gfx.circle(cx, cy, s * 0.09f, style == COLORFUL ? 0xFFC3C5CC : Gfx.lerpColor(c, 0xFF000000, 0.65f));
    }
}
