package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/**
 * Pixel letters for the menu. The big ones are cut out of Minecraft's own font picture, so a texture
 * pack changes them too. They would be blurred at the size of small texts, so there is a second, smaller
 * alphabet that also sits exactly on the pixels.
 */
final class PixelType {
    private static final Identifier PICTURE = Identifier.withDefaultNamespace("textures/font/ascii.png");
    private static final int LIMIT = 0x2200;
    /** Rows of a big letter; the capital letters fill the first 7. */
    private static final int BIG_ROWS = 8, BIG_CAPS = 7, SMALL_CAPS = 5;

    /** The small letters: the sign, a space, and its rows from top to bottom. Capitals are 5 pixels high, the 6th row is below the line. */
    private static final String[] SHEET = {
            "A .XX.|X..X|XXXX|X..X|X..X", "B XXX.|X..X|XXX.|X..X|XXX.", "C .XXX|X...|X...|X...|.XXX", "D XXX.|X..X|X..X|X..X|XXX.",
            "E XXX|X..|XX.|X..|XXX", "F XXX|X..|XX.|X..|X..", "G .XXX|X...|X.XX|X..X|.XXX", "H X..X|X..X|XXXX|X..X|X..X",
            "I XXX|.X.|.X.|.X.|XXX", "J ...X|...X|...X|X..X|.XX.", "K X..X|X.X.|XX..|X.X.|X..X", "L X..|X..|X..|X..|XXX",
            "M X...X|XX.XX|X.X.X|X...X|X...X", "N X..X|XX.X|X.XX|X..X|X..X", "O .XX.|X..X|X..X|X..X|.XX.", "P XXX.|X..X|XXX.|X...|X...",
            "Q .XX.|X..X|X..X|X.X.|.X.X", "R XXX.|X..X|XXX.|X.X.|X..X", "S .XXX|X...|.XX.|...X|XXX.", "T XXX|.X.|.X.|.X.|.X.",
            "U X..X|X..X|X..X|X..X|.XX.", "V X...X|X...X|X...X|.X.X.|..X..", "W X...X|X...X|X.X.X|X.X.X|.X.X.", "X X.X|X.X|.X.|X.X|X.X",
            "Y X.X|X.X|.X.|.X.|.X.", "Z XXXX|...X|.XX.|X...|XXXX",
            "a |.XXX|X..X|X..X|.XXX", "b X...|XXX.|X..X|X..X|XXX.", "c |.XX|X..|X..|.XX", "d ...X|.XXX|X..X|X..X|.XXX",
            "e |.XX.|XXXX|X...|.XXX", "f .XX|X..|XX.|X..|X..", "g |.XXX|X..X|.XXX|...X|XXX.", "h X...|XXX.|X..X|X..X|X..X",
            "i X|.|X|X|X", "j .X|..|.X|.X|.X|X.", "k X..|X.X|XX.|X.X|X.X", "l X|X|X|X|X",
            "m |XXXX.|X.X.X|X.X.X|X.X.X", "n |XXX.|X..X|X..X|X..X", "o |.XX.|X..X|X..X|.XX.", "p |XXX.|X..X|X..X|XXX.|X...",
            "q |.XXX|X..X|X..X|.XXX|...X", "r |X.X|XX.|X..|X..", "s |.XXX|XX..|..XX|XXX.", "t .X.|XXX|.X.|.X.|.XX",
            "u |X..X|X..X|X..X|.XXX", "v |X.X|X.X|X.X|.X.", "w |X...X|X.X.X|X.X.X|.X.X.", "x |X.X|.X.|.X.|X.X",
            "y |X..X|X..X|.XXX|...X|.XX.", "z |XXXX|..X.|.X..|XXXX",
            "0 .XX.|X..X|X..X|X..X|.XX.", "1 ..X.|.XX.|..X.|..X.|.XXX", "2 XXX.|...X|.XX.|X...|XXXX", "3 XXX.|...X|.XX.|...X|XXX.",
            "4 X..X|X..X|XXXX|...X|...X", "5 XXXX|X...|XXX.|...X|XXX.", "6 .XX.|X...|XXX.|X..X|.XX.", "7 XXXX|...X|..X.|.X..|.X..",
            "8 .XX.|X..X|.XX.|X..X|.XX.", "9 .XX.|X..X|.XXX|...X|.XX.",
            "! X|X|X|.|X", "\" X.X|X.X", "# .X.X.|XXXXX|.X.X.|XXXXX|.X.X.", "$ .XXX|X.X.|.XX.|.X.X|XXX.", "% X...X|...X.|..X..|.X...|X...X",
            "& .XX.|X...|.X.X|X.X.|.X.X", "' X|X", "( .X|X.|X.|X.|.X", ") X.|.X|.X|.X|X.", "* X.X|.X.|X.X", "+ |.X.|XXX|.X.",
            ", ||||.X|X.", "- ||XXX", ". ||||X", "/ ..X|..X|.X.|X..|X..", ": |X|.|.|X", "; |.X|..|..|.X|X.", "< ..X|.X.|X..|.X.|..X",
            "= |XXX|...|XXX", "> X..|.X.|..X|.X.|X..", "? XX.|..X|.X.|...|.X.", "@ .XXX.|X...X|X.XXX|X.XX.|.XX..", "[ XX|X.|X.|X.|XX",
            "\\ X..|X..|.X.|..X|..X", "] XX|.X|.X|.X|XX", "^ .X.|X.X", "_ |||||XXXX", "` X.|.X", "{ .XX|.X.|X..|.X.|.XX", "| X|X|X|X|X|X",
            "} XX.|.X.|..X|.X.|XX.", "~ |.X.X|X.X.", "\u2026 ||||X.X.X", "\u00b7 ||X", "\u2022 |XX|XX", "\u2013 ||XXXX", "\u2014 ||XXXXX", "\u00d7 |X.X|.X.|X.X",
            "\u00b0 .X.|X.X|.X.", "\u2192 ..X..|...X.|XXXXX|...X.|..X..", "\u20ac .XXX|XXX.|X...|XXX.|.XXX",
            "\u00e4 X..X|.XXX|X..X|X..X|.XXX", "\u00f6 X..X|.XX.|X..X|X..X|.XX.", "\u00fc X..X|....|X..X|X..X|.XXX", "\u00c4 X..X|.XX.|X..X|XXXX|X..X",
            "\u00d6 X..X|.XX.|X..X|X..X|.XX.", "\u00dc X..X|....|X..X|X..X|.XX.", "\u00df .XX.|X..X|X.X.|X..X|X.X."};
    /** Signs that the big font borrows from the small one, because Minecraft keeps them in other pictures. */
    private static final int[] BORROWED = {0x2026, 0xB7, 0x2022, 0x2013, 0x2014, 0xD7, 0xB0, 0x2192, 0x20AC};

    /** Dots of a letter: wide x high, with some dots per pixel of the font (more than 1 only in packs with finer letters). */
    private record Letter(int wide, int high, int fine, boolean[] dots) {
    }

    private static final Letter[] SMALL = new Letter[LIMIT], BIG = new Letter[LIMIT];
    /** The pack the big letters come from. */
    private static String source;
    private static int version;

    private PixelType() {
    }

    /** True for text sizes that use the small alphabet. */
    private static boolean small(float size) {
        return size < 7.5f;
    }

    /** Size of a pixel of the font in menu units. Whole and half steps, because only those are sharp. */
    static float scale(float size) {
        if (small(size)) return size < 5.8f ? size / 6.5f : 1;
        return Math.max(1, Math.round(size / 4)) / 2f;
    }

    /** Half the height of the capital letters in pixels of the font. */
    static float halfCaps(float size) {
        return (small(size) ? SMALL_CAPS : BIG_CAPS) / 2f;
    }

    private static Letter letter(float size, int cp) {
        if (source == null) check();
        return cp < LIMIT ? (small(size) ? SMALL : BIG)[cp] : null;
    }

    /** Width of a letter with the space after it in pixels of the font, or NaN when there is none. */
    static float advance(float size, int cp) {
        Letter l = letter(size, cp);
        return l == null ? Float.NaN : l.wide + 1;
    }

    /** The picture of a letter; px = real pixels for one pixel of the font. */
    static Atlas.Cell glyph(float size, int cp, int px) {
        long key = 3L << 44 | (long) (version & 0xFF) << 34 | (small(size) ? 1L << 33 : 0) | (long) px << 24 | cp;
        Atlas.Cell cell = Atlas.get(key);
        if (cell != null) return cell;
        Letter l = letter(size, cp);
        int row = l.wide * l.fine;
        return Atlas.add(key, l.wide * px, l.high * px, 0, 0, (x, y) -> l.dots[y * l.fine / px * row + x * l.fine / px] ? 255 : 0);
    }

    /** Reads the big letters again when another texture pack brings them. Called when the menu opens. */
    static void check() {
        String now = Minecraft.getInstance().getResourceManager().getResource(PICTURE).map(Resource::sourcePackId).orElse("");
        if (now.equals(source)) return;
        source = now;
        version++;
        if (SMALL['A'] == null) for (String s : SHEET) SMALL[s.charAt(0)] = drawn(s.substring(2), 0);
        SMALL[' '] = new Letter(2, 1, 1, new boolean[2]);
        Arrays.fill(BIG, null);
        BIG[' '] = new Letter(3, 1, 1, new boolean[3]);
        for (String s : SHEET) for (int cp : BORROWED) if (s.charAt(0) == cp) BIG[cp] = drawn(s.substring(2), BIG_CAPS - SMALL_CAPS);
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(PICTURE); NativeImage picture = NativeImage.read(in)) {
            int cell = picture.getWidth() / 16;
            for (int cp = '!'; cp <= '~'; cp++) BIG[cp] = cut(picture, cp % 16 * cell, cp / 16 * cell, cell);
        } catch (IOException | RuntimeException e) {
            FroschClient.LOG.warn("Pixel letters: {}", e.toString());
        }
    }

    /** A letter from the sheet, moved down by some rows. */
    private static Letter drawn(String art, int down) {
        String[] rows = art.split("\\|", -1);
        int wide = 0, high = rows.length + down;
        for (String r : rows) wide = Math.max(wide, r.length());
        boolean[] dots = new boolean[wide * high];
        for (int y = 0; y < rows.length; y++) for (int x = 0; x < rows[y].length(); x++) dots[(y + down) * wide + x] = rows[y].charAt(x) == 'X';
        return new Letter(wide, high, 1, dots);
    }

    /** A letter out of the picture. Its width is how far its last dot reaches, like in the game. */
    private static Letter cut(NativeImage picture, int left, int top, int cell) {
        int last = -1, fine = Math.max(1, cell / 8);
        for (int x = 0; x < cell; x++) for (int y = 0; y < cell; y++) if (picture.getPixel(left + x, top + y) >>> 24 > 100) last = x;
        int wide = Math.max(1, (int) Math.ceil((last + 1) * 8f / cell)), row = wide * fine;
        boolean[] dots = new boolean[row * BIG_ROWS * fine];
        for (int i = 0; i < dots.length; i++) {
            int x = (2 * (i % row) + 1) * cell / (16 * fine), y = (2 * (i / row) + 1) * cell / (16 * fine);
            dots[i] = picture.getPixel(left + x, top + y) >>> 24 > 100;
        }
        return new Letter(wide, BIG_ROWS, fine, dots);
    }
}
