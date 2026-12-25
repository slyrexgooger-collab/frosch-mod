package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.GameSettings.Round;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.feature.Moments;
import de.slyrex.frosch.feature.Stats;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The window of a game on top of the page. It keeps the time, shows the points and saves the result.
 * As a popup it gets all keys while it is open, so nothing else of the menu reacts to them. When it
 * closes in the middle of a game, the game waits there until the player comes back.
 */
final class GameWindow implements Ui.Popup {
    /** ENDS is the short time after the end before the card with the result comes. */
    private enum State {READY, COUNTS, RUNS, PAUSED, ENDS, DONE}

    private interface Body {
        void draw(int x, int y, int w);
    }

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
    private static final int EDGE = 8, BUTTON = 20;
    /** Seconds of the countdown after a pause. */
    private static final float COUNT = 1.5f;
    private static final long POP = Anim.id("gameScore");

    private static final Map<Arcade, GameWindow> WINDOWS = new EnumMap<>(Arcade.class);
    private static GameWindow open;
    private static Arcade wanted;

    private final Arcade kind;
    private Game game;
    private State state = State.READY;
    /** When the last picture was drawn, and when the state began. */
    private long last, since;
    private boolean active;
    /** The room on the page, and what the window takes of it. */
    private int x1, top, x2, bottom, width, height, side;
    private int counted;

    /** About the round that has just ended: a new record, the best one before it (-1 = none) and the flies it brought. */
    private boolean record;
    private int before, paid;
    private final Sparks confetti = new Sparks();

    /** What stands next to the field, made only when it changes. */
    private int shown = -1;
    private String number = "";
    private List<String[]> table;
    private String tableOf = "";

    private GameWindow(Arcade kind) {
        this.kind = kind;
    }

    // ---------- open and close ----------

    /** Opens a game in the next picture, because only then the room for it is known. */
    static void open(Arcade kind) {
        wanted = kind;
    }

    /** Called by the page in every picture: the window moves along when the menu changes its size. True while a window is open. */
    static boolean follow(int x1, int top, int x2, int bottom) {
        Game.pixel = Gfx.pixel();
        if (wanted != null) WINDOWS.computeIfAbsent(wanted, GameWindow::new).put(x1, top, x2, bottom);
        wanted = null;
        GameWindow g = open;
        if (g == null) return false;
        if (Anim.now() - g.last > 500_000_000L) {
            // the whole menu was closed
            open = null;
            g.leave();
            return false;
        }
        if (x1 != g.x1 || top != g.top || x2 != g.x2 || bottom != g.bottom) g.put(x1, top, x2, bottom);
        return true;
    }

    static boolean waits(Arcade kind) {
        GameWindow g = WINDOWS.get(kind);
        return g != null && g.state == State.PAUSED;
    }

    private void put(int x1, int top, int x2, int bottom) {
        this.x1 = x1;
        this.top = top;
        this.x2 = x2;
        this.bottom = bottom;
        height = bottom - top;
        side = x2 - x1 >= 460 ? 130 : 102;
        if (game == null) renew();
        else fit();
        width = (int) Math.ceil(game.w) + side + 3 * EDGE;
        last = Anim.now();
        table = null;
        open = this;
        Ui.popup(this, (x1 + x2 - width) / 2f, top);
    }

    private void fit() {
        game.fit(x2 - x1 - side - 3 * EDGE, height - 2 * EDGE);
    }

    private void renew() {
        game = kind.maker.get();
        fit();
        game.start();
        shown = -1;
        confetti.clear();
    }

    /** A game waits for the player, everything else begins again the next time. */
    private void leave() {
        pause();
        if (state == State.PAUSED || state == State.READY) return;
        renew();
        go(State.READY);
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    // ---------- the round ----------

    private void go(State s) {
        state = s;
        since = Anim.now();
        counted = 0;
    }

    /** Seconds in this state. */
    private float age() {
        return (Anim.now() - since) / 1e9f;
    }

    private void begin() {
        if (state != State.READY) renew();
        Key.forget();
        Beep.GO.play();
        go(State.RUNS);
    }

    private void pause() {
        if (state != State.RUNS && state != State.COUNTS) return;
        if (!kind.game) renew();
        go(kind.game ? State.PAUSED : State.READY);
    }

    private void resume() {
        Key.forget();
        go(State.COUNTS);
    }

    private void again() {
        renew();
        begin();
    }

    private void run() {
        long now = Anim.now();
        // after a hang the game does not jump ahead
        float dt = Math.max(0, Math.min(0.05f, (now - last) / 1e9f));
        last = now;
        open = this;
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
    private void finish() {
        Round old = Scores.best(kind.saved());
        before = old == null ? -1 : old.value;
        boolean counts = game.score > 0;
        record = counts && Scores.add(kind.saved(), kind.game, kind.unit.lowWins, game.score) && before >= 0;
        paid = counts ? Scores.reward(kind.game ? game.flies() : 1) : 0;
        if (counts) Stats.played();
        if (record) Moments.happened(Moments.Moment.RECORD, kind.title);
        table = null;
        go(State.ENDS);
    }

    @Override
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
    private void main() {
        if (state == State.PAUSED) resume();
        else if (state == State.READY || state == State.DONE) begin();
    }

    // ---------- drawing ----------

    @Override
    public void draw(int x, int y) {
        boolean leaves = Ui.onlyPicture(true);
        Ui.onlyPicture(leaves);
        if (!leaves) run();
        else if (open == this) {
            open = null;
            leave();
        }
        game.x = x + EDGE;
        game.y = Gfx.snap(y + (height - game.h) / 2);
        field();
        side(x + width - side - EDGE, y + EDGE + 1, side, y + height - EDGE);
        if (state == State.READY) ready(x);
        else if (state == State.PAUSED) paused(x);
        else if (state == State.DONE) done(x);
        else if (state == State.COUNTS) count();
        confetti.draw(0, 0, 1);
    }

    private void field() {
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

    private void side(int x, int y, int w, int end) {
        Gfx.item(kind.icon(), x, y, 14);
        Gfx.bold(Gfx.clipBold(kind.title, w - 19), x + 19, y + 3.5f, Gfx.TEXT);
        y += 24;
        if (game.score != shown) {
            if (shown >= 0) Anim.kick(POP, 3);
            shown = game.score;
            number = kind.unit.show(shown);
        }
        Round best = Scores.best(kind.saved());
        boolean leads = kind.game && best != null && shown > best.value;
        Gfx.push();
        Gfx.zoom(Anim.spring(POP, 1, 380, 16), x, y + 14);
        Gfx.text(true, 20, Gfx.clip(number, w, true, 20), x, y, leads ? Gfx.ACCENT : Gfx.TEXT);
        Gfx.pop();
        Gfx.small(kind.unit.title, x + 1, y + 22, Gfx.MUTED);
        y += 35;
        Icon.TROPHY.draw(x + 5, y + 3.5f, 9, Gfx.GOLD);
        Gfx.small(best == null ? "No round yet" : leads ? "You are ahead" : "Best " + kind.unit.show(best.value), x + 14, y, Gfx.MUTED);
        y = game.side(x, y + 15, w);

        int foot = end - BUTTON;
        boolean plays = state == State.RUNS || state == State.COUNTS;
        if (kind.game) Ui.iconButton(x - 2, foot + 2, 18, plays ? Icon.PAUSE : Icon.PLAY, plays ? "Pause (P)" : "Play (Space)", plays ? this::pause : this::main);
        Ui.iconButton(x + (kind.game ? 20 : -2), foot + 2, 18, Icon.REFRESH, "Start again", this::again);
        Ui.iconButton(x + w - 17, foot + 2, 18, Icon.GRID, kind.game ? "All games (Esc)" : "All exercises (Esc)", Ui::closePopup);
        Gfx.rule(x, x + w, foot - 3, Gfx.STROKE_SOFT);
        y = Math.max(y + 6, foot - 118);
        if (foot - y > 44) results(x, y, w, foot - 8);
    }

    /** The best rounds of a game, or how an exercise went lately. */
    private void results(int x, int y, int w, int end) {
        if (table == null || !tableOf.equals(kind.saved())) {
            tableOf = kind.saved();
            table = new ArrayList<>();
            for (Round r : Scores.rounds(kind.saved())) table.add(new String[]{kind.unit.show(r.value), day(r.at)});
        }
        Gfx.smallBold(kind.game ? "Best rounds" : "Last rounds", x, y, Gfx.TEXT);
        y += 12;
        if (table.isEmpty()) {
            Gfx.wrapSmall("Your results will stand here.", x, y, w, Gfx.DIM);
            return;
        }
        if (!kind.game) {
            chart(x, y, w, Math.min(end, y + 66));
            return;
        }
        for (int i = 0; i < table.size() && y + 9 <= end; i++) {
            String[] row = table.get(i);
            Gfx.small(i + 1 + "", x, y, Gfx.DIM);
            Gfx.small(row[0], x + 11, y, i == 0 ? Gfx.TEXT : Gfx.MUTED);
            Gfx.smallRight(row[1], x + w, y, Gfx.DIM);
            y += 12;
        }
    }

    /** A bar for every round, the newest one on the right. The best one is golden. */
    private void chart(int x, int y, int w, int end) {
        List<Round> all = Scores.rounds(kind.saved());
        Round best = Scores.best(kind.saved());
        int n = Math.min(all.size(), 20), from = all.size() - n, most = 1;
        for (int i = from; i < all.size(); i++) most = Math.max(most, all.get(i).value);
        float step = w / 20f, base = end - 11, high = base - y;
        Gfx.rule(x, x + w, base, Gfx.STROKE);
        for (int i = 0; i < n; i++) {
            Round r = all.get(from + i);
            float bx = x + i * step, by = base - Math.max(1.5f, high * r.value / most);
            boolean on = Ui.over(bx, y, bx + step, end);
            Gfx.fill(bx + 0.5f, by, bx + step - 1, base, best != null && r.value == best.value ? Gfx.GOLD : on || i == n - 1 ? Gfx.ACCENT : Gfx.alpha(Gfx.ACCENT, 0.45f));
            if (on) Ui.tooltip(table.get(from + i)[0] + ", " + table.get(from + i)[1]);
        }
        String[] now = table.get(table.size() - 1);
        Gfx.small("Last " + now[0], x, end - 7, Gfx.MUTED);
        Gfx.smallRight(now[1], x + w, end - 7, Gfx.DIM);
    }

    private static String day(long at) {
        LocalDate day = LocalDate.ofInstant(Instant.ofEpochMilli(at), ZoneId.systemDefault()), today = LocalDate.now();
        return day.equals(today) ? "today" : day.equals(today.minusDays(1)) ? "yesterday" : day.format(DATE);
    }

    // ---------- cards on the field ----------

    /** A card in the middle of the field, which gets darker behind it. */
    private void sheet(int left, int w, int h, Body body) {
        float in = FroschConfig.get().uiAnimations ? Anim.clamp(age() / 0.22f) : 1, cx = game.x + game.w / 2;
        int x = Math.round(Math.max(left + 4, Math.min(left + width - w - 4, cx - w / 2f))), y = Math.round(game.y + Math.max(2, (game.h - h) / 2));
        Gfx.fill(game.x, game.y, game.x + game.w, game.y + game.h, Gfx.alpha(0x80000000, in));
        float old = Gfx.fade(in);
        Gfx.push();
        Gfx.zoom(0.88f + 0.12f * Anim.back(in), x + w / 2f, y + h / 2f);
        Ui.panel(x, y, x + w, y + h, 10);
        body.draw(x + 12, y + 12, w - 24);
        Gfx.pop();
        Gfx.unfade(old);
    }

    private void ready(int left) {
        int w = Math.min(212, width - 8), rows = kind.keys.length / 2, text = Gfx.wrapSmallHeight(kind.about, w - 24);
        sheet(left, w, 24 + 17 + text + 6 + rows * 15 + game.optionsHeight() + 7 + BUTTON, (x, y, room) -> {
            Gfx.text(true, 11, Gfx.clip(kind.title, room, true, 11), x, y - 1, Gfx.TEXT);
            y = Gfx.wrapSmall(kind.about, x, y + 17, room, Gfx.MUTED) + 6;
            float caps = 0;
            for (int i = 0; i < rows; i++) caps = Math.max(caps, Gfx.smallBoldWidth(kind.keys[i * 2]) + 10);
            for (int i = 0; i < rows; i++, y += 15) {
                Gfx.round(x, y, x + caps, y + 12, 4, Gfx.WELL);
                Gfx.outline(x, y, x + caps, y + 12, 4, Gfx.STROKE_SOFT);
                Gfx.centered(true, Gfx.SMALL, kind.keys[i * 2], x + caps / 2, y + 3, Gfx.ACCENT);
                Gfx.small(Gfx.clipSmall(kind.keys[i * 2 + 1], room - caps - 7), x + caps + 7, y + 3, Gfx.TEXT);
            }
            y = game.options(x, y, room) + 7;
            Ui.primary(x, y, room, BUTTON, Icon.PLAY, "Start", this::begin);
        });
    }

    private void paused(int left) {
        int w = Math.min(176, width - 8);
        sheet(left, w, 24 + 28 + BUTTON, (x, y, room) -> {
            Gfx.text(true, 11, "Paused", x, y - 1, Gfx.TEXT);
            Gfx.small("Space goes on", x, y + 14, Gfx.MUTED);
            int half = (room - 6) / 2;
            Ui.primary(x, y + 28, half, BUTTON, "Go on", this::resume);
            Ui.button(x + half + 6, y + 28, half, BUTTON, "New game", this::again);
        });
    }

    private void count() {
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

    private void done(int left) {
        List<String> facts = game.facts();
        boolean full = kind.game && paid == 0 && game.flies() > 0;
        int w = Math.min(196, width - 8), flies = paid > 0 || full ? 19 : 0;
        sheet(left, w, 24 + 56 + facts.size() / 2 * 12 + flies + 6 + BUTTON, (x, y, room) -> {
            float cx = x + room / 2f, grow = FroschConfig.get().uiAnimations && kind.game ? Anim.out(Anim.clamp(age() / 0.8f)) : 1;
            Gfx.boldCentered(Gfx.clipBold(game.end(), room), cx, y, Gfx.TEXT);
            Gfx.centered(true, 24, kind.unit.show(Math.round(game.score * grow)), cx, y + 13, record ? Gfx.GOLD : Gfx.ACCENT);
            if (record) {
                String s = "New record, before " + kind.unit.show(before);
                float rw = Gfx.smallBoldWidth(s) + 14;
                Gfx.pill(cx - rw / 2, y + 40, cx + rw / 2, y + 52, Gfx.alpha(Gfx.GOLD, 0.2f));
                Gfx.centered(true, Gfx.SMALL, s, cx, y + 43, Gfx.GOLD);
            } else Gfx.smallCentered(game.score == 0 ? "That was only a try" : before < 0 ? "Your first round" : "Best " + kind.unit.show(before), cx, y + 43, Gfx.MUTED);
            y += 56;
            for (int i = 0; i + 1 < facts.size(); i += 2, y += 12) {
                Gfx.small(facts.get(i), x, y + 1, Gfx.MUTED);
                Gfx.smallRight(facts.get(i + 1), x + room, y + 1, Gfx.TEXT);
            }
            if (flies > 0) flies(cx, y + 9, room, full);
            y += flies + 6;
            int back = 52;
            Ui.primary(x, y, room - back - 6, BUTTON, Icon.REFRESH, "Again", this::begin);
            Ui.button(x + room - back, y, back, BUTTON, "Back", Ui::closePopup);
        });
    }

    /** The flies come one after the other. */
    private void flies(float cx, float cy, int room, boolean full) {
        if (full) {
            Gfx.smallCentered("Enough flies for today", cx, cy - 3, Gfx.DIM);
            return;
        }
        String text = Gfx.clipSmall("for " + (BuddyCare.pal() == null ? "your buddy" : BuddyCare.name()), room - paid * 15 - 8);
        float x = cx - (paid * 15 + 3 + Gfx.smallWidth(text)) / 2;
        for (int i = 0; i < paid; i++, x += 15) {
            float a = Anim.clamp((age() - 0.35f - i * 0.12f) / 0.2f);
            if (a > 0) BuddyView.fly(x + 6, cy, 2 * Anim.back(a));
        }
        Gfx.small(text, x + 3, cy - 3, Gfx.MUTED);
    }
}
