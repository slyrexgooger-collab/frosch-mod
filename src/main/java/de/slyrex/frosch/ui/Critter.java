package de.slyrex.frosch.ui;

import java.util.function.IntUnaryOperator;

/** The animals of the third and the fourth secret made of pixels: a red frog that smokes, and a light blue sheep. */
public final class Critter {
    private static final String[] FROG = {
            "..GG....GG.....",
            ".GEBG..GEBG....",
            ".GGGGGGGGGG....",
            "GGGGGGGGGGGG...",
            "GDGGGGGGGGDG...",
            "GGDDDDDDDOCCCF.",
            "GGGGGGGGGGGG...",
            ".GLLLLLLLLG....",
            "GG.LLLLLL.GG...",
            "GGG......GGG...",
    }, SHEEP = {
            "...WWWWWW...",
            "..WHHWWWWW..",
            ".WHWWWWWWWW.",
            "PWWPPPPPPWWP",
            "PWPPPPPPPPWP",
            ".WPKPPPPKPW.",
            ".WPPPPPPPPW.",
            ".wWPPOOPPWw.",
            "..wwPPPPww..",
            "..wwwwwwww..",
            "...OO..OO...",
            "...OO..OO...",
    };

    private Critter() {
    }

    private static int red(int k) {
        return switch (k) {
            case 'G' -> 0xFFC4303A;
            case 'D' -> 0xFF6A0C16;
            case 'E' -> 0xFFFFA79E;
            case 'B' -> 0xFF4A0208;
            case 'O' -> 0xFFE0924A;
            // the tip glows
            case 'F' -> Gfx.lerpColor(0xFFD8401A, 0xFFFFC04A, 0.5f + 0.5f * (float) Math.sin(Anim.time() * 3));
            default -> 0xFFE6E6CC;
        };
    }

    private static int blue(int k) {
        return switch (k) {
            case 'W' -> 0xFF8FE0F2;
            case 'H' -> 0xFFE2FAFF;
            case 'w' -> 0xFF3FB4CE;
            case 'P' -> 0xFFFFC68C;
            case 'O' -> 0xFFE0703F;
            default -> 0xFF14323A;
        };
    }

    private static void art(String[] rows, float left, float top, float px, IntUnaryOperator color) {
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int c = 0; c < row.length(); ) {
                char k = row.charAt(c);
                int end = c + 1;
                while (end < row.length() && row.charAt(end) == k) end++;
                if (k != '.') Gfx.fill(left + c * px, top + r * px, left + end * px, top + (r + 1) * px, color.applyAsInt(k));
                c = end;
            }
        }
    }

    /** One that flies through a picture. r is half of its size, degrees how far it is turned. */
    public static void draw(boolean sheep, float cx, float cy, float r, float degrees) {
        float px = r / 6;
        Gfx.push();
        Gfx.turn(degrees, cx, cy);
        if (sheep) art(SHEEP, cx - r, cy - r, px, Critter::blue);
        else art(FROG, cx - r, cy - 5 * px, px, Critter::red);
        Gfx.pop();
    }

    /** On a point, in the place of a small animal. The frog smokes, the sheep hops a little. */
    public static void stand(boolean sheep, float cx, float feet, float r) {
        float px = r / 6, t = Anim.time();
        if (sheep) {
            art(SHEEP, cx - r, feet - 2 * r - px * Math.max(0, (float) Math.sin(t * 2.6f)), px, Critter::blue);
            return;
        }
        art(FROG, cx - r, feet - 10 * px, px, Critter::red);
        smoke(cx + 7.6f * px, feet - 5.4f * px, px);
    }

    /** Puffs that rise from a point, get bigger and vanish. */
    public static void smoke(float x, float y, float px) {
        for (int i = 0; i < 4; i++) {
            float p = (Anim.time() * 0.32f + i / 4f) % 1, half = px * (0.4f + 0.7f * p), sx = x + px * 1.3f * (float) Math.sin(p * 5 + i), sy = y - 7 * px * p;
            Gfx.fill(sx - half, sy - half, sx + half, sy + half, Gfx.alpha(0xFFDCD6D0, 0.75f * (1 - p)));
        }
    }

    /** What the sheep says, in a bubble above a point. */
    static void says(float cx, float y, float show) {
        if (show <= 0) return;
        String word = "SASE";
        float half = Gfx.smallWidth(word) / 2f + 4, old = Gfx.fade(Math.min(1, show));
        Gfx.fill(cx - half + 1, y - 12, cx + half - 1, y, 0xFFFFFFFF);
        Gfx.fill(cx - half, y - 11, cx + half, y - 1, 0xFFFFFFFF);
        Gfx.fill(cx - 1.5f, y, cx + 1.5f, y + 1.5f, 0xFFFFFFFF);
        Gfx.smallBold(word, cx - half + 4, y - 10, 0xFF0E6478);
        Gfx.unfade(old);
    }
}
