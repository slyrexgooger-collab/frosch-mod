package de.slyrex.frosch.phone;

import de.slyrex.frosch.feature.Secrets;
import java.util.stream.IntStream;
import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Coin;
import de.slyrex.frosch.ui.Critter;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;

/** The body of the phone: metal, the black edge around the glass, and the cover with its ears. */
final class Case {
    private static final int NONE = 0, FROG = 1, CAT = 2, BEAR = 3, BUNNY = 4, CREEPER = 5;
    private static final int[] SKIN = {0, 0xFF55C268, 0xFFF0A04B, 0xFFA8713F, 0xFFF3EDF2, 0xFF58B04C, 0xFFE8B43A, 0xFFFFDF45, 0xFFB4252F, 0xFF8FE0F2}, DEEP = {0, 0xFF2C7F42, 0xFFB4652A, 0xFF6C431F, 0xFFC9B4C8, 0xFF2C6B2A, 0xFF9A6A14, 0xFFE0A51E, 0xFF450008, 0xFF2FA2BC};
    /** How far the cover sticks out. */
    private static final float THICK = 3.2f;

    private Case() {
    }

    static int cover(PhoneSettings s) {
        int c = Math.floorMod(s.cover, Style.COVERS.length);
        return IntStream.of(Secrets.open(Style.COVERS.length)).anyMatch(i -> i == c) ? c : NONE;
    }

    /** Everything that is behind the glass. Clear = the glass is a window to the game, so nothing may be behind it. */
    static void back(PhoneSettings s, float x1, float y1, float x2, float y2, boolean clear, BuddyView buddy) {
        int cover = cover(s);
        float r = 20, t = cover == NONE ? 0 : THICK;
        if (!clear) Gfx.shadow(x1 - t, y1 + 5, x2 + t, y2 + 8, r, 16, 0xA0000000);
        if (PhoneScreen.hasBuddy()) {
            // it looks where the mouse is
            float cx = x2 - 34, turn = Math.max(-40, Math.min(40, (cx - Ui.mouseX) * 0.35f));
            buddy.draw(cx, y1 - t + 1.5f, 1.5f, Anim.to("phoneBuddy", turn, 6), 30);
        }
        if (cover == NONE) {
            // the buttons on the sides
            int[] c = Style.FRAME_COLORS[Math.floorMod(s.frame, Style.FRAME_COLORS.length)];
            float h = y2 - y1;
            Gfx.round(x1 - 1.1f, y1 + h * 0.2f, x1 + 1, y1 + h * 0.24f, 0.8f, c[2]);
            Gfx.round(x1 - 1.1f, y1 + h * 0.28f, x1 + 1, y1 + h * 0.36f, 0.8f, c[2]);
            Gfx.round(x1 - 1.1f, y1 + h * 0.38f, x1 + 1, y1 + h * 0.46f, 0.8f, c[2]);
            Gfx.round(x2 - 1, y1 + h * 0.3f, x2 + 1.1f, y1 + h * 0.42f, 0.8f, c[2]);
            return;
        }
        int skin = SKIN[cover], deep = DEEP[cover];
        float left = x1 + 27, right = x2 - 27, top = y1 - t, mid = (x1 + x2) / 2;
        switch (cover) {
            case FROG, Style.SMOKE -> {
                eye(left, top - 3, 10.5f, skin, deep);
                eye(right, top - 3, 10.5f, skin, deep);
            }
            case CAT -> {
                for (int i = -1; i <= 1; i += 2) {
                    float cx = i < 0 ? left : right;
                    Gfx.triangle(cx - 12, top + 4, cx + 12, top + 4, cx + i * 6, top - 16, skin);
                    Gfx.triangle(cx - 6.5f, top + 3, cx + 6.5f, top + 3, cx + i * 4, top - 9.5f, 0xFFF7B7B0);
                }
            }
            case BEAR -> {
                for (float cx : new float[]{left, right}) {
                    Gfx.circle(cx, top - 1, 11, deep);
                    Gfx.circle(cx, top - 1.5f, 10, skin);
                    Gfx.circle(cx, top - 1, 5.8f, 0xFFE0B589);
                }
            }
            case BUNNY -> {
                float wave = 4 * (float) Math.sin(Anim.time() * 1.3f);
                for (int i = -1; i <= 1; i += 2) {
                    float cx = i < 0 ? left : right;
                    Gfx.push();
                    Gfx.turn(i * 9 + wave, cx, top + 4);
                    Gfx.ellipse(cx, top - 16, 7.5f, 24, skin, deep);
                    Gfx.ellipse(cx, top - 15, 4, 17, 0xFFF7BFD3);
                    Gfx.pop();
                }
            }
            case Style.BANANA -> {
                // the stem, and the ends of the peel hang to both sides
                for (int i = -1; i <= 1; i += 2) {
                    Gfx.triangle(mid - 17, top + 4, mid + 17, top + 4, mid + i * 25, top - 9, i < 0 ? skin : deep);
                    Gfx.triangle(mid + i * 25, top - 9, mid + i * 19, top - 6.8f, mid + i * 21, top - 4, 0xFF6B4420);
                }
                Gfx.triangle(mid - 14, top + 3, mid + 14, top + 3, mid + 3, top - 16, skin);
                Gfx.round(mid - 1, top - 18, mid + 6, top - 8, 1.6f, 0xFFA9B83A);
                Gfx.round(mid - 1, top - 20, mid + 6, top - 16, 1.4f, 0xFF6B4420);
            }
            case Style.SHEEP -> {
                for (int i = -1; i <= 1; i += 2) {
                    float cx = i < 0 ? x1 + 13 : x2 - 13;
                    Gfx.push();
                    Gfx.turn(i * (18 + 5 * (float) Math.sin(Anim.time() * 1.7f)), cx, top + 2);
                    Gfx.round(cx - (i < 0 ? 20 : 0), top - 5, cx + (i < 0 ? 0 : 20), top + 5, 4.5f, 0xFFFFC68C);
                    Gfx.pop();
                }
                // wool on its head
                int n = Math.round((right - left) / 13);
                for (int i = 0; i <= n; i++) {
                    float cx = left + (right - left) * i / n;
                    Gfx.circle(cx, top - 1, i % 2 == 0 ? 10 : 8, i % 2 == 0 ? skin : Gfx.lerpColor(skin, 0xFFFFFFFF, 0.4f));
                }
            }
            default -> {
                // these two have no ears
            }
        }
        // only the edge: the part behind the black frame of the glass, and what sticks out
        float[][] parts = clear ? new float[][]{{x1 - t, y1 - t, x2 + t, y1 + 4}, {x1 - t, y2 - 4, x2 + t, y2 + t}, {x1 - t, y1 + 4, x1 + 4, y2 - 4}, {x2 - 4, y1 + 4, x2 + t, y2 - 4}} : new float[][]{{x1 - t, y1 - t, x2 + t, y2 + t}};
        for (float[] p : parts) {
            Ui.clip(p[0], p[1], p[2], p[3]);
            Gfx.round(x1 - t, y1 - t, x2 + t, y2 + t, r + t, r + t, skin, deep);
            Gfx.outline(x1 - t, y1 - t, x2 + t, y2 + t, r + t, 0.8f, Gfx.alpha(0xFFFFFFFF, 0.35f));
            Ui.unclip();
        }
        if (cover == CREEPER) for (int i = 0; i < 44; i++) {
            // little squares in other greens all around
            float at = i / 44f * 2 * (x2 - x1 + y2 - y1), w = x2 - x1 + t, h = y2 - y1 + t, px, py;
            if (at < w) {
                px = x1 - t + at;
                py = y1 - t;
            } else if (at < w + h) {
                px = x2;
                py = y1 - t + at - w;
            } else if (at < 2 * w + h) {
                px = x1 - t + at - w - h;
                py = y2;
            } else {
                px = x1 - t;
                py = y1 - t + at - 2 * w - h;
            }
            if (px < x1 + r && (py < y1 + r || py > y2 - r) || px > x2 - r && (py < y1 + r || py > y2 - r)) continue;
            Gfx.fill(px, py, px + t, py + t, i % 3 == 0 ? 0xFF8FDB7F : i % 3 == 1 ? 0xFF2F7A2C : 0xFFC4F0B4);
        }
        if (cover == Style.COINS) Coin.draw(mid, top - 7, 11, 0.9f * (float) Math.sin(Anim.time() * 1.2f));
        if (cover == Style.SMOKE) {
            // it holds a cigarette between its eyes and its edge
            float cx = mid + 6;
            Gfx.push();
            Gfx.turn(-14, cx, top);
            Gfx.fill(cx - 17, top - 3, cx - 7, top + 2, 0xFFE0924A);
            Gfx.fill(cx - 7, top - 3, cx + 13, top + 2, 0xFFF4F0E4);
            Gfx.fill(cx + 13, top - 3, cx + 15.5f, top + 2, Gfx.lerpColor(0xFFD8401A, 0xFFFFC04A, 0.5f + 0.5f * (float) Math.sin(Anim.time() * 3)));
            Gfx.pop();
            Critter.smoke(cx + 14, top - 8, 3);
        }
        // brown spots of a ripe one
        if (cover == Style.BANANA) for (int i = 0; i < 9; i++) {
            float y = y1 + 30 + (y2 - y1 - 60) * ((i * 0.618f) % 1), h = 3 + i % 3 * 2;
            if (i % 2 == 0) Gfx.fill(x1 - 2.4f, y, x1 - 1.2f, y + h, 0xFF8A5A1E);
            else Gfx.fill(x2 + 1.2f, y, x2 + 2.4f, y + h, 0xFF8A5A1E);
        }
    }

    /** An eye of the frog that follows the mouse and blinks. */
    private static void eye(float cx, float cy, float r, int skin, int deep) {
        Gfx.ellipse(cx, cy, r, r, skin, deep);
        float dx = Ui.mouseX - cx, dy = Ui.mouseY - cy, d = Math.max(1, (float) Math.hypot(dx, dy)), far = Math.min(1, d / 60) * r * 0.24f, t = Anim.time() % 4.3f;
        float open = t < 0.16f ? Math.abs(t - 0.08f) / 0.08f : 1;
        Gfx.ellipse(cx, cy, r * 0.66f, r * 0.66f * open, 0xFFFFFFFF);
        if (open > 0.4f) {
            float ex = cx + dx / d * far, ey = cy + dy / d * far;
            Gfx.ellipse(ex, ey, r * 0.34f, r * 0.34f * open, 0xFF12161C);
            Gfx.circle(ex - r * 0.1f, ey - r * 0.12f, r * 0.1f, 0xFFFFFFFF);
        }
    }

    /** What covers the edge of the glass, so that nothing looks out of its round corners. */
    static void front(PhoneSettings s, float x1, float y1, float x2, float y2, float gx1, float gy1, float gx2, float gy2, float round, float edge) {
        int[] c = Style.FRAME_COLORS[Math.floorMod(s.frame, Style.FRAME_COLORS.length)];
        ring(x1, y1, x2, y2, round + edge, edge, 0xFF000000);
        corner(gx1, gy1, 1, 1, round);
        corner(gx2, gy1, -1, 1, round);
        corner(gx1, gy2, 1, -1, round);
        corner(gx2, gy2, -1, -1, round);
        ring(x1, y1, x2, y2, round + edge, 1.7f, c[0]);
        ring(x1, y1, x2, y2, round + edge, 0.6f, c[1]);
        ring(x1 + 1.5f, y1 + 1.5f, x2 - 1.5f, y2 - 1.5f, round + edge - 1.5f, 0.5f, c[2]);
    }

    private static void ring(float x1, float y1, float x2, float y2, float r, float w, int color) {
        Gfx.fill(x1 + r, y1, x2 - r, y1 + w, color);
        Gfx.fill(x1 + r, y2 - w, x2 - r, y2, color);
        Gfx.fill(x1, y1 + r, x1 + w, y2 - r, color);
        Gfx.fill(x2 - w, y1 + r, x2, y2 - r, color);
        Gfx.arc(x1 + r, y1 + r, r, w, 270, 360, color);
        Gfx.arc(x2 - r, y1 + r, r, w, 0, 90, color);
        Gfx.arc(x2 - r, y2 - r, r, w, 90, 180, color);
        Gfx.arc(x1 + r, y2 - r, r, w, 180, 270, color);
    }

    /** The black piece between a corner of the clip box and its round corner. sx and sy point to the middle of the glass. */
    private static void corner(float px, float py, int sx, int sy, float r) {
        float cx = px + sx * r, cy = py + sy * r, lx = px, ly = cy;
        for (int i = 1; i <= 10; i++) {
            double a = Math.PI / 2 * i / 10;
            float nx = cx - sx * r * (float) Math.cos(a), ny = cy - sy * r * (float) Math.sin(a);
            Gfx.triangle(px, py, lx, ly, nx, ny, 0xFF000000);
            lx = nx;
            ly = ny;
        }
        float from = sx > 0 ? sy > 0 ? 270 : 180 : sy > 0 ? 0 : 90;
        Gfx.arc(cx, cy, r + 0.7f, 0.9f, from, from + 90, 0xFF000000);
    }
}
