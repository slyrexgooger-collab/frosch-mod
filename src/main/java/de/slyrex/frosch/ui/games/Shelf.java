package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.GameSettings.Round;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;

import java.util.List;

/** The overview of the games and of the exercises: a card with a moving picture for each of them, and one more with what they bring. */
public final class Shelf {
    private static final int SPACE = 8, TEXT = 30;

    private Shelf() {
    }

    /** Draws the cards between x1 and x2 and returns the y below them. top and bottom are the visible part of the page, where the games open. */
    public static int draw(List<Arcade> all, int x1, int y, int x2, int top, int bottom, int cols) {
        int rows = all.size() / cols + 1, h = Math.max(94, Math.min(176, (bottom - top - 6 - SPACE * (rows - 1)) / rows)), w = x2 - x1, end = y + rows * (h + SPACE) - SPACE;
        float show = Anim.to("arcadeShelf", GameWindow.follow(x1 - 5, top - 2, x2 + 5, bottom + 2) ? 0 : 1, 16);
        if (show < 0.02f) return end;
        float old = Gfx.fade(show);
        for (int i = 0; i <= all.size(); i++) {
            int cx = x1 + i % cols * (w + SPACE) / cols, cy = y + i / cols * (h + SPACE);
            // the last card takes what is left of its row
            int right = i == all.size() ? x2 : x1 + (i % cols + 1) * (w + SPACE) / cols - SPACE;
            if (!Ui.visible(cy, cy + h)) continue;
            if (i == all.size()) last(all.get(0).game, cx, cy, right - cx, h);
            else {
                Arcade a = all.get(i);
                card(a, cx, cy, right - cx, h);
                Ui.hit(cx, cy, right, cy + h, () -> GameWindow.open(a));
            }
        }
        Gfx.unfade(old);
        return end;
    }

    private static void card(Arcade k, int x, int y, int w, int h) {
        long id = Anim.id("arcade" + k.id);
        float a = Ui.surface(id, x, y, x + w, y + h, 10, false), lift = Anim.spring(id + 7, a > 0.5f ? 1 : 0, 220, 18);
        float left = x + 4, up = y + 4, right = x + w - 4, low = y + h - TEXT;
        Gfx.round(left, up, right, low, 7, 7, Gfx.WATER, Gfx.DEEP);
        Ui.clip(left, up, right, low);
        k.card.draw(left, up, right, low, Anim.time(), lift);
        Ui.unclip();
        boolean waits = GameWindow.waits(k);
        Round best = Scores.best(k.saved());
        Gfx.bold(Gfx.clipBold(k.title, w - 34), x + 10, y + h - 24, Gfx.TEXT);
        Gfx.small(Gfx.clipSmall(waits ? "Waits for you" : best == null ? "Not played yet" : "Best " + k.unit.show(best.value), w - 34), x + 10, y + h - 12.5f, waits ? Gfx.ACCENT : Gfx.MUTED);
        Icon.PLAY.draw(x + w - 15 + lift, y + h - 15, 11 + 1.5f * lift, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
    }

    /** What the games bring for the buddy, or how much was practiced. The volume is for both. */
    private static void last(boolean games, int x, int y, int w, int h) {
        Ui.card(x, y, x + w, y + h);
        int room = w - 20, at = y + 11, foot = y + h - Ui.ROW - 8;
        x += 10;
        if (games) {
            int today = Scores.today();
            BuddyView.fly(x + 7, at + 4, 2);
            Gfx.bold(Gfx.clipBold("Flies for " + (BuddyCare.pal() == null ? "your buddy" : BuddyCare.name()), room - 18), x + 18, at, Gfx.TEXT);
            Ui.progress(x, at + 17, room, Anim.to("arcadeFlies", today / (float) Scores.A_DAY, 6));
            Gfx.small(Gfx.clipSmall(today >= Scores.A_DAY ? "That was all for today" : today + " of " + Scores.A_DAY + " today", room), x, at + 25, Gfx.MUTED);
        } else {
            int n = Scores.played();
            Icon.TARGET.draw(x + 6, at + 4, 11, Gfx.ACCENT);
            Gfx.bold(Gfx.clipBold("Practice", room - 18), x + 18, at, Gfx.TEXT);
            Gfx.small(Gfx.clipSmall(n == 0 ? "No round yet" : n == 1 ? "1 round so far" : Game.number(n) + " rounds so far", room), x, at + 17, Gfx.MUTED);
            at -= 8;
        }
        String text = games ? "Good rounds bring flies. Your buddy eats them, and every day there are new ones." : "Everything here only happens in this window, nothing in your world is touched.";
        if (at + 38 + Gfx.wrapSmallHeight(text, room) < foot) Gfx.wrapSmall(text, x, at + 38, room, Gfx.DIM);
        Ui.slider(x - 4, foot, room + 8, "Volume", FroschConfig.get().games.volume, v -> FroschConfig.get().games.volume = v);
    }
}
