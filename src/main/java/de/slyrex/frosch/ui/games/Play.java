package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.GameSettings.Round;
import de.slyrex.frosch.feature.Moments;
import de.slyrex.frosch.feature.Stats;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

/**
 * Everything around a round of a game that is the same in the menu and on the phone: it keeps the time, starts, pauses,
 * counts down, ends the round and saves the result.
 */
abstract class Play {
    /** ENDS is the short time after the end before the card with the result comes. */
    enum State {READY, COUNTS, RUNS, PAUSED, ENDS, DONE}

    /** Seconds of the countdown after a pause. */
    static final float COUNT = 1.5f;

    final Arcade kind;
    Game game;
    State state = State.READY;
    /** When the last picture was drawn, and when the state began. */
    long last, since;
    private boolean active;
    private int counted;

    /** About the round that has just ended: a new record, the best one before it (-1 = none) and the flies it brought. */
    boolean record;
    int before, paid;
    final Sparks confetti = new Sparks();

    Play(Arcade kind) {
        this.kind = kind;
    }

    /** Gives the game its size. */
    abstract void fit();

    void renew() {
        game = kind.maker.get();
        fit();
        game.start();
        confetti.clear();
    }

    /** A game waits for the player, everything else begins again the next time. */
    public void leave() {
        pause();
        if (state == State.PAUSED || state == State.READY) return;
        renew();
        go(State.READY);
    }

    void go(State s) {
        state = s;
        since = Anim.now();
        counted = 0;
    }

    /** Seconds in this state. */
    float age() {
        return (Anim.now() - since) / 1e9f;
    }

    void begin() {
        if (state != State.READY) renew();
        Key.forget();
        Beep.GO.play();
        go(State.RUNS);
    }

    public void pause() {
        if (state != State.RUNS && state != State.COUNTS) return;
        if (!kind.game) renew();
        go(kind.game ? State.PAUSED : State.READY);
    }

    void resume() {
        Key.forget();
        go(State.COUNTS);
    }

    void again() {
        renew();
        begin();
    }

    void run() {
        long now = Anim.now();
        // after a hang the game does not jump ahead
        float dt = Math.max(0, Math.min(0.05f, (now - last) / 1e9f));
        last = now;
        Key.look();
        boolean focus = Minecraft.getInstance().isWindowActive();
        if (active && !focus) pause();
        active = focus;
        if (state == State.COUNTS && age() > COUNT) go(State.RUNS);
        if (state == State.RUNS || state == State.ENDS || state == State.DONE) {
            int n = Math.max(1, (int) Math.ceil(dt / 0.01f));
            for (int i = 0; i < n; i++) game.tick(dt / n);
        }
        confetti.update(dt);
        if (state == State.RUNS && game.over) finish();
        if (state == State.ENDS && age() > game.rest()) {
            go(State.DONE);
            (record ? Beep.RECORD : Beep.GOOD).play(0.9f);
            if (record) for (int i = 0; i < 3; i++) confetti.burst(game.x + game.w * (0.3f + 0.2f * i), game.y + game.h * 0.3f, 26, 130, 1.5f, 0xFFD166, 0x7DD3FC, 0xF9A8D4, 0xFFFFFF, Gfx.ACCENT);
        }
    }

    /** The round is over: saves the result and pays the flies. */
    void finish() {
        Round old = Scores.best(kind.saved());
        before = old == null ? -1 : old.value;
        boolean counts = game.score > 0;
        record = counts && Scores.add(kind.saved(), kind.game, kind.unit.lowWins, game.score) && before >= 0;
        paid = counts ? Scores.reward(kind.game ? game.flies() : 1) : 0;
        if (counts) Stats.played();
        if (record) Moments.happened(Moments.Moment.RECORD, kind.title);
        go(State.ENDS);
    }

    public boolean key(KeyEvent e) {
        boolean fresh = Key.fresh(e);
        Key k = Key.of(e);
        if (!fresh) return true;
        if (state == State.RUNS) {
            if (k == Key.PAUSE && kind.game) pause();
            else {
                game.typed(e);
                if (k != null) game.key(k);
            }
        } else if ((k == Key.JUMP || k == Key.PAUSE && state == State.PAUSED) && age() > 0.35f) main();
        return true;
    }

    /** What the big button of the card does. */
    void main() {
        if (state == State.PAUSED) resume();
        else if (state == State.READY || state == State.DONE) begin();
    }

    /** Draws the game where it is, and takes the mouse for it. */
    void field() {
        float a = game.x, b = game.y, c = a + game.w, d = b + game.h;
        Ui.clip(a, b, c, d);
        Gfx.push();
        if (game.shake > 0.05f && FroschConfig.get().uiAnimations) {
            float t = game.time * 60, s = game.shake * game.px;
            Gfx.move(Gfx.snap(s * (float) Math.sin(t * 1.3f)), Gfx.snap(s * (float) Math.cos(t * 1.7f)));
        }
        game.draw();
        game.sparks.draw(a, b, game.px);
        Gfx.pop();
        Ui.unclip();
        Gfx.outline(a, b, c, d, 0, Gfx.STROKE);
        if (state != State.RUNS) return;
        if (game.drags()) Ui.hitDrag(a, b, c, d, (mx, my) -> {
            if (Ui.dragged()) game.drag(mx, my);
            else game.press(mx, my, false);
        });
        else Ui.hitSilent(a, b, c, d, () -> game.press(Ui.mouseX, Ui.mouseY, false));
        Ui.hitRight(a, b, c, d, () -> game.press(Ui.mouseX, Ui.mouseY, true));
    }

    /** The numbers before the game goes on. */
    void count() {
        int n = 3 - (int) (age() / COUNT * 3);
        if (n != counted) Beep.TICK.play(n == 1 ? 1.4f : 1);
        counted = n;
        float t = age() / COUNT * 3 % 1, cx = game.x + game.w / 2, cy = game.y + game.h / 2;
        Gfx.fill(game.x, game.y, game.x + game.w, game.y + game.h, 0x50000000);
        Gfx.push();
        Gfx.zoom(1.5f - 0.5f * Anim.out(Math.min(1, t * 2)), cx, cy);
        Gfx.centered(true, 40, Integer.toString(Math.max(1, n)), cx, cy - 20, Gfx.alpha(0xFFFFFFFF, Math.min(1, 2 - 2 * t)));
        Gfx.pop();
    }
}
