package de.slyrex.frosch.ui;

/** A banana made of pixels, and one with a face. They belong to the second secret. */
public final class Banana {
    private static final String[] LYING = {
            "..........BB..",
            "..........SS..",
            ".........HYy..",
            ".........HYy..",
            ".........HYYy.",
            "........HYYYy.",
            "........HYYYy.",
            ".......HYYYYy.",
            "......HYYYYy..",
            ".....HYYYYYy..",
            "B..HHYYYYYy...",
            "BHHYYYYYyy....",
            ".yYYYYyyy.....",
            "...yyyy.......",
    }, STANDING = {
            "......BB....",
            "......SS....",
            ".....HYYy...",
            "....HYYYYy..",
            "....HKYYKy..",
            "....HKYYKy..",
            "....HYYYYy..",
            "....HKYYKy..",
            "....HYKKYy..",
            "....HYYYYy..",
            ".....BYYB...",
            "....BB..BB..",
    };

    private Banana() {
    }

    private static int color(char k) {
        return switch (k) {
            case 'H' -> 0xFFFFF3A0;
            case 'Y' -> 0xFFFFDC32;
            case 'y' -> 0xFFE0A81C;
            case 'S' -> 0xFFA9B83A;
            case 'B' -> 0xFF6B4420;
            default -> 0xFF2A1B0C;
        };
    }

    private static void art(String[] rows, float left, float top, float px) {
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int c = 0; c < row.length(); ) {
                char k = row.charAt(c);
                int end = c + 1;
                while (end < row.length() && row.charAt(end) == k) end++;
                if (k != '.') Gfx.fill(left + c * px, top + r * px, left + end * px, top + (r + 1) * px, color(k));
                c = end;
            }
        }
    }

    /** r is half of its size, degrees how far it is turned. */
    public static void draw(float cx, float cy, float r, float degrees) {
        Gfx.push();
        Gfx.turn(degrees, cx, cy);
        art(LYING, cx - r, cy - r, 2 * r / 14);
        Gfx.pop();
    }

    /** With face and feet on a point, in the place of a small animal. It rocks from side to side. */
    static void stand(float cx, float feet, float r) {
        Gfx.push();
        Gfx.turn(7 * (float) Math.sin(Anim.time() * 2.4f), cx, feet);
        art(STANDING, cx - r * 1.08f, feet - 2 * r, r / 6);
        Gfx.pop();
    }
}
