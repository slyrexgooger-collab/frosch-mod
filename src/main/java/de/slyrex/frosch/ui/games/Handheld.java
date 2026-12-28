package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.config.GameSettings.Round;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** A small game on the Frog-Phone: the same rules and results as in the menu, but it fills the glass. */
public final class Handheld extends Play {
    private static final Map<Arcade, Handheld> ALL = new EnumMap<>(Arcade.class);
    private static final float SIDE = 36, HEAD = 25;

    private float x1, y1, x2, y2;
    private boolean wide;
    /** What the button "Send" does at the end, or null. */
    private Runnable share;

    private Handheld(Arcade kind) {
        super(kind);
    }

    public static Handheld of(Arcade a) {
        return ALL.computeIfAbsent(a, Handheld::new);
    }

    /** True if a round waits here. */
    public static boolean waits(Arcade a) {
        return ALL.containsKey(a) && ALL.get(a).state == State.PAUSED;
    }

    /** The best result so far, or -1. */
    public static int best(Arcade a) {
        Round r = Scores.best(a.saved());
        return r == null ? -1 : r.value;
    }

    public static String show(Arcade a, int value) {
        return a.unit.show(value);
    }

    /** True for games that need a lying phone. */
    public boolean lies() {
        return kind == Arcade.CATCHER || kind == Arcade.TADPOLE || kind == Arcade.CREEPERS;
    }

    public boolean runs() {
        return state == State.RUNS || state == State.COUNTS || state == State.ENDS;
    }

    public String result() {
        return kind.unit.show(game.score);
    }

    @Override
    void fit() {
        game.fit(x2 - x1 - (wide ? 2 * SIDE : 0), y2 - y1 - (wide ? 0 : HEAD));
    }

    /** Runs and draws the game between these edges. */
    public void draw(float x1, float y1, float x2, float y2, Runnable share) {
        Game.pixel = Gfx.pixel();
        this.share = share;
        boolean lies = x2 - x1 > y2 - y1, fresh = game == null || lies != wide || Math.abs(x2 - x1 - this.x2 + this.x1) > 0.5f || Math.abs(y2 - y1 - this.y2 + this.y1) > 0.5f;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        wide = lies;
        if (game == null) renew();
        else if (fresh) fit();
        if (Ui.onlyPicture()) pause();
        else run();
        float top = y1 + (wide ? 0 : HEAD);
        game.x = Gfx.snap((x1 + x2 - game.w) / 2);
        game.y = Gfx.snap((top + y2 - game.h) / 2);
        field();
        if (wide) sides();
        else head();
        if (state == State.READY) ready();
        else if (state == State.PAUSED) paused();
        else if (state == State.DONE) done();
        else if (state == State.COUNTS) count();
        confetti.draw(0, 0, 1);
    }

    private String record() {
        int best = best(kind);
        return best < 0 ? "" : game.score > best ? "New best" : "Best " + kind.unit.show(best);
    }

    private void head() {
        float cx = (x1 + x2) / 2;
        Gfx.centered(true, 13, kind.unit.show(game.score), cx, y1 + 2, Gfx.TEXT);
        Gfx.centered(false, 5.5f, record(), cx, y1 + 16.5f, Gfx.MUTED);
        button(x2 - 14, y1 + 11);
    }

    private void sides() {
        float cx = x1 + SIDE / 2 - 1, y = y1 + 10;
        String s = kind.unit.show(game.score);
        Gfx.centered(true, s.length() > 5 ? 9 : 12, s, cx, y, Gfx.TEXT);
        Gfx.centered(false, 5, record(), cx, y + 15, Gfx.MUTED);
        button(x2 - SIDE / 2, y1 + 16);
    }

    private void button(float cx, float cy) {
        boolean plays = state == State.RUNS || state == State.COUNTS, waits = state == State.PAUSED;
        if (!plays && !waits) return;
        boolean over = Ui.over(cx - 10, cy - 10, cx + 10, cy + 10);
        Gfx.circle(cx, cy, 9, over ? Gfx.CARD_HOVER : Gfx.CARD);
        (plays ? Icon.PAUSE : Icon.PLAY).draw(cx, cy, 9, Gfx.TEXT);
        Ui.hit(cx - 10, cy - 10, cx + 10, cy + 10, plays ? this::pause : this::resume);
    }

    // ---------- cards on the field ----------

    private interface Body {
        void draw(float x, float y, float w);
    }

    private float sheetWidth() {
        return Math.min(wide ? 178 : 130, x2 - x1 - 10);
    }

    private void sheet(float h, Body body) {
        float in = Anim.clamp(age() / 0.22f), w = sheetWidth(), cx = (x1 + x2) / 2, y = Math.max(y1, (y1 + y2 - h) / 2), x = cx - w / 2;
        Gfx.fill(game.x, game.y, game.x + game.w, game.y + game.h, Gfx.alpha(0x90000000, in));
        float old = Gfx.fade(in);
        Gfx.push();
        Gfx.zoom(0.88f + 0.12f * Anim.back(in), cx, y + h / 2);
        Gfx.round(x, y, x + w, y + h, 11, Gfx.light() ? 0xFFFFFFFF : 0xFF242428);
        body.draw(x + 9, y + 9, w - 18);
        Gfx.pop();
        Gfx.unfade(old);
    }

    private static void press(float x, float y, float w, String label, boolean main, Runnable action) {
        boolean over = Ui.over(x, y, x + w, y + 18);
        int c = main ? Gfx.ACCENT : Gfx.light() ? 0xFFE6E6EB : 0xFF3A3A3F;
        Gfx.round(x, y, x + w, y + 18, 7, over ? Gfx.lerpColor(c, 0xFFFFFFFF, 0.14f) : c);
        Gfx.centered(true, 6.5f, label, x + w / 2, y + 5.6f, main ? Gfx.ON_ACCENT : Gfx.TEXT);
        Ui.hit(x, y, x + w, y + 18, action);
    }

    private void ready() {
        int rows = kind.keys.length / 2;
        List<String> about = Gfx.lines(kind.about, sheetWidth() - 18, 6);
        // there is less room on a lying phone, the keys count more than the words
        int lines = wide ? Math.min(2, about.size()) : about.size();
        sheet(18 + 14 + lines * 8 + 5 + rows * 13 + 4 + 18, (x, y, w) -> {
            Gfx.text(true, 9, kind.title, x, y - 1, Gfx.TEXT);
            y += 14;
            for (int i = 0; i < lines; i++, y += 8) Gfx.text(false, 6, about.get(i), x, y, Gfx.MUTED);
            y += 5;
            float caps = 0;
            for (int i = 0; i < rows; i++) caps = Math.max(caps, Gfx.measure(true, 5.5f, kind.keys[i * 2]) + 8);
            for (int i = 0; i < rows; i++, y += 13) {
                Gfx.round(x, y, x + caps, y + 11, 3.5f, Gfx.WELL);
                Gfx.centered(true, 5.5f, kind.keys[i * 2], x + caps / 2, y + 2.8f, Gfx.ACCENT);
                Gfx.text(false, 5.5f, Gfx.clip(kind.keys[i * 2 + 1], w - caps - 5, false, 5.5f), x + caps + 5, y + 2.8f, Gfx.TEXT);
            }
            press(x, y + 4, w, "Start", true, this::begin);
        });
    }

    private void paused() {
        sheet(18 + 27 + 18, (x, y, w) -> {
            Gfx.text(true, 9, "Paused", x, y - 1, Gfx.TEXT);
            Gfx.text(false, 6, "Space goes on", x, y + 12, Gfx.MUTED);
            press(x, y + 27, (w - 5) / 2, "Go on", true, this::resume);
            press(x + (w + 5) / 2, y + 27, (w - 5) / 2, "New game", false, this::again);
        });
    }

    private void done() {
        List<String> facts = game.facts();
        boolean sends = share != null && game.score > 0;
        sheet(18 + 47 + facts.size() / 2 * 9 + (paid > 0 ? 11 : 0) + 4 + 18, (x, y, w) -> {
            float cx = x + w / 2, grow = Anim.out(Anim.clamp(age() / 0.8f));
            Gfx.centered(true, 7, Gfx.clip(game.end(), w, true, 7), cx, y, Gfx.TEXT);
            Gfx.centered(true, 21, kind.unit.show(Math.round(game.score * grow)), cx, y + 10, record ? Gfx.GOLD : Gfx.ACCENT);
            Gfx.centered(record, 6, record ? "New record, before " + kind.unit.show(before) : game.score == 0 ? "That was only a try" : before < 0 ? "Your first round" : "Best " + kind.unit.show(before), cx, y + 35, record ? Gfx.GOLD : Gfx.MUTED);
            y += 47;
            for (int i = 0; i + 1 < facts.size(); i += 2, y += 9) {
                Gfx.text(false, 6, facts.get(i), x, y, Gfx.MUTED);
                Gfx.text(false, 6, facts.get(i + 1), x + w - Gfx.measure(false, 6, facts.get(i + 1)), y, Gfx.TEXT);
            }
            if (paid > 0) {
                String s = (paid == 1 ? "1 fly for " : paid + " flies for ") + (BuddyCare.pal() == null ? "your buddy" : BuddyCare.name());
                Gfx.centered(false, 6, Gfx.clip(s, w, false, 6), cx, y + 2, Gfx.GOLD);
                y += 11;
            }
            press(x, y + 4, sends ? (w - 5) / 2 : w, "Again", true, this::begin);
            if (sends) press(x + (w + 5) / 2, y + 4, (w - 5) / 2, "Send", false, share);
        });
    }
}
