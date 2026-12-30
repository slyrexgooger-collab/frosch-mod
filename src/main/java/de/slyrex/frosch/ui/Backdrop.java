package de.slyrex.frosch.ui;

import de.slyrex.frosch.feature.Secrets;

/** Small things that float through the dark around the window. */
public final class Backdrop {
    /** Designs save the place in this list, so it stays the same. The last ones belong to the secrets. */
    static final String[] NAMES = {"None", "Fireflies", "Snow", "Bubbles", "Petals", "Stars", "Pixels", "Embers", "Coins", "Bananas", "Smoke", "Sheep"};
    private static final int FIREFLIES = 1, SNOW = 2, BUBBLES = 3, PETALS = 4, STARS = 5, PIXELS = 6, EMBERS = 7;
    public static final int COINS = 8, BANANAS = 9, SMOKE = 10, SHEEP = 11;

    private Backdrop() {
    }

    public static String name(int kind) {
        return NAMES[kind];
    }

    /** All that can be picked. */
    public static int[] choices() {
        return Secrets.open(NAMES.length);
    }

    /** Fills a box. size is 1 on the screen and less in small pictures; nothing is drawn inside of the hole (left, top, right, bottom; may be null). */
    static void draw(int kind, int count, float x1, float y1, float x2, float y2, float size, float show, float[] hole) {
        if (kind == 0 || show <= 0) return;
        float t = Anim.time(), w = x2 - x1, h = y2 - y1;
        for (int i = 0; i < count; i++) {
            float a = noise(i, 1), b = noise(i, 2), c = noise(i, 3), phase = a * 6.28f + i;
            float x = x1 + a * w, y = y1 + b * h, speed = kind == SNOW ? 10 + 16 * c : kind == PETALS ? 9 + 12 * c : kind == EMBERS ? -18 - 26 * c : kind == BUBBLES ? -12 - 18 * c : kind == COINS || kind == BANANAS ? 14 + 22 * c : kind == SMOKE ? -9 - 14 * c : kind == SHEEP ? 7 + 9 * c : -4 - 8 * c;
            float seen = show;
            if (kind != FIREFLIES && kind != STARS) {
                // falls or rises, and starts again where it cannot be seen
                float way = floorMod(b * h + t * speed * size, h);
                y = y1 + way;
                seen *= Anim.clamp(Math.min(way, h - way) / (14 * size));
                x += size * (kind == PETALS || kind == SHEEP ? 16 : kind == SNOW ? 9 : 4) * (float) Math.sin(t * (0.5f + c) + phase);
            }
            if (hole != null && x > hole[0] && x < hole[2] && y > hole[1] && y < hole[3]) continue;
            switch (kind) {
                case FIREFLIES -> {
                    float pace = 0.25f + c * 0.5f;
                    x += size * (22 * (float) Math.sin(t * pace + phase) + 9 * (float) Math.sin(t * pace * 2.3f + phase * 2));
                    y += size * 16 * (float) Math.cos(t * pace * 0.8f + phase * 3);
                    float light = Math.max(0, (float) Math.sin(t * (0.7f + pace) + phase * 5)) * seen;
                    Gfx.glow(x, y, 9 * size, 9 * size, Gfx.alpha(i % 3 == 0 ? 0xFFFFD166 : Gfx.ACCENT, 0.45f * light));
                    dot(x, y, 0.9f * size, Gfx.alpha(0xFFFFFFFF, 0.8f * light));
                }
                case SNOW -> dot(x, y, (0.8f + 1.1f * c) * size, Gfx.alpha(0xFFF4FAFF, (0.35f + 0.5f * b) * seen));
                case BUBBLES -> {
                    float r = (1.6f + 3.2f * c) * size;
                    Gfx.ellipseLine(x, y, r, r, 0.6f * size, Gfx.alpha(Gfx.lerpColor(0xFFDDF6FF, Gfx.ACCENT, 0.35f), 0.6f * seen));
                    dot(x - r * 0.35f, y - r * 0.4f, r * 0.18f, Gfx.alpha(0xFFFFFFFF, 0.75f * seen));
                }
                case PETALS -> {
                    int color = Gfx.lerpColor(i % 3 == 0 ? 0xFFFFD9E8 : 0xFFFFA9CC, Gfx.ACCENT, 0.2f);
                    Gfx.push();
                    Gfx.turn((float) Math.sin(t * (0.6f + c) + phase) * 70 + i * 40, x, y);
                    Gfx.ellipse(x, y, (2.2f + c) * size, (1.2f + 0.5f * c) * size, Gfx.alpha(color, 0.75f * seen));
                    Gfx.pop();
                }
                case STARS -> {
                    float light = (0.35f + 0.65f * Math.abs((float) Math.sin(t * (0.3f + c) + phase))) * seen, r = (0.5f + 0.6f * c * c) * size;
                    int color = Gfx.alpha(i % 4 == 0 ? Gfx.lerpColor(0xFFFFFFFF, Gfx.ACCENT, 0.6f) : 0xFFFFFFFF, 0.8f * light);
                    Gfx.fill(x - r, y - r, x + r, y + r, color);
                    // some of them have rays
                    if (i % 6 == 0) {
                        Gfx.fill(x - 3 * r, y - r / 2, x + 3 * r, y + r / 2, Gfx.alpha(color, 0.5f));
                        Gfx.fill(x - r / 2, y - 3 * r, x + r / 2, y + 3 * r, Gfx.alpha(color, 0.5f));
                    }
                }
                case PIXELS -> {
                    float r = (1 + 2.6f * c) * size;
                    Gfx.fill(x - r, y - r, x + r, y + r, Gfx.alpha(i % 2 == 0 ? Gfx.ACCENT : Gfx.theme().second, (0.16f + 0.4f * b) * seen));
                }
                case EMBERS -> {
                    float r = (0.6f + 0.9f * c) * size, glow = 0.55f + 0.45f * (float) Math.sin(t * 7 + phase);
                    Gfx.glow(x, y, 6 * size, 6 * size, Gfx.alpha(0xFFFF7A2C, 0.3f * glow * seen));
                    Gfx.fill(x - r, y - r, x + r, y + r, Gfx.alpha(Gfx.lerpColor(0xFFFF5A1F, 0xFFFFD27A, glow), 0.9f * seen));
                }
                case COINS -> {
                    float old = Gfx.fade(0.85f * seen);
                    Coin.draw(x, y, (2.6f + 3.6f * c) * size, t * (1 + 1.4f * b) + phase);
                    Gfx.unfade(old);
                }
                case BANANAS -> {
                    float old = Gfx.fade(0.85f * seen);
                    Banana.draw(x, y, (3.6f + 4.6f * c) * size, (t * (0.4f + 0.7f * b) + phase) * (i % 2 == 0 ? 57 : -57));
                    Gfx.unfade(old);
                }
                case SMOKE -> {
                    // two puffs, then a spark
                    float r = (i % 3 == 2 ? 0.7f + 0.8f * c : 2 + 4.5f * c * (1.4f - b)) * size;
                    Gfx.fill(x - r, y - r, x + r, y + r, i % 3 == 2 ? Gfx.alpha(0xFFFF7A3C, 0.8f * seen) : Gfx.alpha(0xFFE6DCD2, 0.16f * seen));
                }
                case SHEEP -> {
                    float old = Gfx.fade(0.9f * seen);
                    Critter.draw(true, x, y, (4 + 4.5f * c) * size, 14 * (float) Math.sin(t * (0.5f + b) + phase));
                    Gfx.unfade(old);
                }
                default -> {
                }
            }
        }
    }

    /** Round, or a pixel in a design with square corners. */
    private static void dot(float x, float y, float r, int color) {
        if (Gfx.theme().round == 0) Gfx.fill(x - r, y - r, x + r, y + r, color);
        else Gfx.circle(x, y, r, color);
    }

    private static float floorMod(float v, float n) {
        return v - n * (float) Math.floor(v / n);
    }

    /** Always the same chance number (0 to 1) for a thing, without keeping a list. */
    private static float noise(int i, int k) {
        int n = i * 374761393 + k * 668265263;
        n = (n ^ n >>> 13) * 1274126177;
        return ((n ^ n >>> 16) & 0xFFFF) / 65536f;
    }
}
