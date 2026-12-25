package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.games.Arcade;
import de.slyrex.frosch.ui.games.Shelf;

/** Small games for waiting times. */
public class GamesPage extends Page {
    @Override
    public int render(int y) {
        return Shelf.draw(Arcade.GAMES, x1, y, x2, top, bottom, w() >= 460 ? 3 : 2);
    }

    /** The small moving picture on the card of this page. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        Arcade.HOP.picture(x1, y1, x2, y2, t, lift);
    }
}
