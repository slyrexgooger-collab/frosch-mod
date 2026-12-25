package de.slyrex.frosch.ui.pages.builder;

import de.slyrex.frosch.feature.BlockTones;
import de.slyrex.frosch.feature.BlockTones.Tone;

import java.util.List;

/** The sides of all blocks on one sheet, so that a block can be shown flat, as it looks in a wall. */
final class Faces {
    private static final int COLS = 32, SIZE = BlockTones.SIZE;
    private static final Picture SHEET = new Picture("faces");
    private static List<Tone> made;

    private Faces() {
    }

    static void draw(Tone t, float x1, float y1, float x2, float y2) {
        if (t == null) return;
        if (made != BlockTones.all()) make(BlockTones.all());
        float u = t.place % COLS / (float) COLS, v = t.place / COLS * SIZE / (float) SHEET.h;
        SHEET.show(x1, y1, x2, y2, u, v, u + 1f / COLS, v + SIZE / (float) SHEET.h);
    }

    private static void make(List<Tone> all) {
        made = all;
        SHEET.start(COLS * SIZE, (all.size() + COLS - 1) / COLS * SIZE);
        for (Tone t : all) paint(SHEET, t, t.place % COLS * SIZE, t.place / COLS * SIZE);
        SHEET.done();
    }

    /** Copies the side of a block into a picture. */
    static void paint(Picture to, Tone t, int x, int y) {
        for (int row = 0; row < SIZE; row++) System.arraycopy(t.pixels, row * SIZE, to.pixels, (y + row) * to.w + x, SIZE);
    }
}
