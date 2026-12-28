package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;

/** The small moving pictures of the phone for the menu. */
public final class PhoneCard {
    private static final String[] APPS = {"friends", "camera", "photos", "clock", "weather", "compass", "music", "notes", "buddy", "phone", "messages", "games"};
    private static final String[] TILES = {"chess", "sea", "four", "checkers", "reversi", "tictac"};

    private PhoneCard() {
    }

    /** app: what is shown, or empty for the phone itself. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void draw(String app, float x1, float y1, float x2, float y2, float t, float lift) {
        float cx = (x1 + x2) / 2, cy = (y1 + y2) / 2, h = y2 - y1;
        switch (app) {
            case "messages" -> bubbles(cx, y1, h, t);
            case "games" -> {
                float cell = h * 0.42f;
                for (int i = 0; i < TILES.length; i++) {
                    String tile = TILES[i];
                    float x = cx + (i % 3 - 1) * cell, y = cy + (i / 3 - 0.5f) * cell - hop(t, i * 0.35f) * h * 0.07f;
                    AppIcon.plain(() -> GameTile.draw(tile, x, y, cell * 0.42f));
                }
            }
            case "frogtime" -> {
                // it rings: rings grow around the green button
                for (int i = 0; i < 3; i++) {
                    float p = (t * 0.55f + i / 3f) % 1;
                    Gfx.circle(cx, cy, h * (0.2f + 0.36f * p), Gfx.alpha(Style.GREEN, 0.3f * (1 - p)));
                }
                float shake = t % 2.4f < 0.8f ? (float) Math.sin(t * 42) * h * 0.012f : 0;
                Gfx.circle(cx, cy, h * 0.21f, Style.GREEN);
                Icon.PHONE.draw(cx + shake, cy, h * 0.27f, 0xFFFFFFFF);
                for (int s = -1; s < 2; s += 2) {
                    float x = cx + s * h * 0.56f, y = cy - hop(t, s * 0.4f + 1) * h * 0.05f;
                    Gfx.circle(x, y, h * 0.16f, s < 0 ? Style.BLUE : Style.ORANGE);
                    (s < 0 ? Icon.VIDEO : Icon.USERS).draw(x, y, h * 0.2f, 0xFFFFFFFF);
                }
            }
            default -> phone(cx, cy, h, t, lift);
        }
    }

    /** One hop every 2.4 seconds, 0 to 1. */
    private static float hop(float t, float late) {
        float p = Math.floorMod((int) ((t - late) * 1000), 2400) / 600f;
        return p < 1 ? (float) Math.sin(p * Math.PI) : 0;
    }

    private static void phone(float cx, float cy, float h, float t, float lift) {
        float high = h * (0.9f + 0.06f * lift), w = high * 0.52f, x1 = cx - w / 2, x2 = cx + w / 2, y1 = cy - high / 2, y2 = cy + high / 2, r = w * 0.17f;
        Gfx.round(x1 - 1.4f, y1 - 1.4f, x2 + 1.4f, y2 + 1.4f, r + 1.4f, 0xFF2A2B30);
        Wallpaper.sample(Phone.settings().wallpaper, x1, y1, x2, y2, r);
        Gfx.pill(cx - w * 0.15f, y1 + high * 0.03f, cx + w * 0.15f, y1 + high * 0.08f, 0xFF000000);
        float cell = w / 3.25f, size = cell * 0.78f;
        for (int i = 0; i < APPS.length; i++) {
            // the last row is the dock at the bottom
            float x = cx + (i % 3 - 1) * cell, y = i < 9 ? y1 + high * 0.21f + i / 3 * cell * 1.12f : y2 - cell * 0.66f;
            if (i == 9) Gfx.round(x1 + 2, y - cell * 0.5f, x2 - 2, y + cell * 0.5f, r * 0.8f, 0x50FFFFFF);
            AppIcon.draw(APPS[i], x, y - hop(t, 0.12f * i) * h * 0.03f, size);
        }
    }

    /** A little talk, one bubble after the other. */
    private static void bubbles(float cx, float y1, float h, float t) {
        float[] wide = {0.9f, 0.66f, 0.78f};
        float at = t % 6;
        for (int i = 0; i < wide.length; i++) {
            boolean mine = i % 2 == 1;
            float in = Anim.back(Anim.clamp((at - i * 1.1f) / 0.35f)) * (1 - Anim.clamp((at - 5.6f) / 0.4f));
            if (in <= 0.02f) continue;
            float w = h * wide[i], b = h * 0.2f, y = y1 + h * (0.24f + 0.26f * i), left = mine ? cx + h * 0.72f - w : cx - h * 0.72f;
            Gfx.push();
            Gfx.zoom(in, mine ? left + w : left, y);
            Gfx.round(left, y - b / 2, left + w, y + b / 2, b / 2, mine ? Style.BLUE : 0xFF3A3A3D);
            Gfx.fill(left + b * 0.5f, y - h * 0.018f, left + w - b * 0.5f, y + h * 0.018f, 0xB0FFFFFF);
            Gfx.pop();
        }
    }
}
