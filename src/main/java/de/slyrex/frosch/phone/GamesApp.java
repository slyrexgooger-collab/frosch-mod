package de.slyrex.frosch.phone;

import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.phone.duel.Chess;
import de.slyrex.frosch.phone.duel.Duel;
import de.slyrex.frosch.phone.duel.Sea;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import de.slyrex.frosch.ui.games.Arcade;
import de.slyrex.frosch.ui.games.Handheld;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;

/** All games: for two against friends or the own buddy, alone, and the leaderboards. */
final class GamesApp extends App {
    record Entry(String id, String title) {
    }

    private static final List<Entry> DUELS = List.of(new Entry("chess", "Chess"), new Entry("sea", "Sea Battle"), new Entry("four", "Four in a Row"),
            new Entry("checkers", "Checkers"), new Entry("reversi", "Reversi"), new Entry("tictac", "Tic Tac Toe"));
    private static final List<Entry> ALL = new ArrayList<>(DUELS);

    static {
        for (Arcade a : Arcade.GAMES) ALL.add(new Entry(a.id, a.title));
    }

    private static int tab;
    /** What is open: a game against a friend, one against the buddy, a small game, or the list of friends for an invitation. */
    private static String match, alone, invites;
    private static Arcade hand;
    private static String ranked = "chess";

    private final Scroll list = new Scroll(), ranks = new Scroll();
    private final Picker picker = new Picker("Add friends in the Friends app first.");
    private Table table;
    /** The card with the result was closed to look at the board. */
    private boolean looks;
    private long ended;

    static List<Entry> all() {
        return ALL;
    }

    static String title(String id) {
        for (Entry e : ALL) if (e.id.equals(id)) return e.title;
        return "Game";
    }

    private static void close() {
        if (hand != null) Handheld.of(hand).leave();
        match = alone = invites = null;
        hand = null;
    }

    /** Opens a game against a friend, from a notice. */
    static void show(String id) {
        PhoneScreen.app("games");
        close();
        if (Matches.find(id) != null) match = id;
    }

    static boolean shows(Matches.Match m) {
        return PhoneScreen.front("games") && m.id.equals(match);
    }

    /** Opens a game from its picture. */
    static void start(String id) {
        PhoneScreen.app("games");
        close();
        tab = 0;
        for (Arcade a : Arcade.GAMES) if (a.id.equals(id)) hand = a;
        for (Entry e : DUELS) if (e.id.equals(id)) choose(e);
    }

    /** Asks which game to play with a friend. */
    static void with(String friend) {
        PhoneScreen.app("games");
        close();
        List<Kit.Option> all = new ArrayList<>();
        for (Entry e : DUELS) all.add(new Kit.Option(null, e.title, () -> invite(friend, e.id)));
        PhoneScreen.sheet("Play with " + People.name(friend), all);
    }

    private static void invite(String friend, String kind) {
        Matches.invite(friend, kind);
        tab = 0;
    }

    private static String buddy() {
        return BuddyCare.pal() == null ? "your buddy" : BuddyCare.name();
    }

    /** Against whom? */
    private static void choose(Entry e) {
        List<Kit.Option> all = new ArrayList<>();
        if (Matches.alone(e.id) != null) all.add(new Kit.Option(Icon.PLAY, "Go on against " + buddy(), Style.GREEN, () -> alone = e.id));
        all.add(new Kit.Option(Icon.USERS, "Against a friend", () -> invites = e.id));
        for (int i = 0; i < 3; i++) {
            int level = i;
            all.add(new Kit.Option(Icon.PAW, "My buddy, " + Matches.LEVELS[i].toLowerCase(java.util.Locale.ROOT), () -> {
                Matches.begin(e.id, level);
                alone = e.id;
            }));
        }
        PhoneScreen.sheet(e.title, all);
    }

    // ---------- the app ----------

    @Override
    boolean wide() {
        return hand != null && Handheld.of(hand).lies();
    }

    @Override
    boolean wantsKeys() {
        return hand != null && Handheld.of(hand).runs();
    }

    @Override
    boolean key(KeyEvent e) {
        return hand != null && Handheld.of(hand).key(e);
    }

    @Override
    boolean back() {
        if (hand != null && Handheld.of(hand).runs()) {
            Handheld.of(hand).pause();
            return true;
        }
        if (hand == null && match == null && alone == null && invites == null) return false;
        close();
        return true;
    }

    @Override
    void closed() {
        if (hand != null) Handheld.of(hand).pause();
    }

    @Override
    void draw() {
        if (hand != null) {
            arcade();
            return;
        }
        if (invites != null) {
            if (Setup.needed(this)) return;
            float y = Kit.bar(y1, "Games", GamesApp::close, title(invites));
            picker.draw(x1, y, x2, y2, Chats.friends(), 1, "", who -> {
                invite(who.getFirst(), invites);
                close();
            });
            return;
        }
        Matches.Match m = match != null ? Matches.find(match) : alone != null ? Matches.last(alone) : null;
        if (m != null) {
            match(m);
            return;
        }
        match = alone = null;
        table = null;
        if (tab == 0) games();
        else boards();
        Kit.tabs(y2, "games", new Icon[]{Icon.GAMEPAD, Icon.TROPHY}, new String[]{"Play", "Leaderboards"}, new int[]{Matches.waiting(), 0}, tab, t -> tab = t);
    }

    // ---------- the list ----------

    /** Behind the pictures of the small games. */
    private static final int[][] SKIES = {{0xFF2A7F8C, 0xFF123E55}, {0xFF57A05B, 0xFF1C4F38}, {0xFF3F8FC4, 0xFF15405F}, {0xFF6A5A94, 0xFF2E2549}, {0xFF6F9E45, 0xFF2A4A22}};

    private void games() {
        int start = list.begin(x1, y1, x2, y2 - 22);
        float y = Kit.title("Games", start + 3);
        List<Matches.Match> all = new ArrayList<>(Matches.ALL);
        for (Entry e : DUELS) if (Matches.alone(e.id) != null) all.add(Matches.alone(e.id));
        if (!all.isEmpty()) {
            y = Kit.heading("Your games", y);
            Kit.Group g = new Kit.Group("matches", y);
            for (Matches.Match m : all) row(g, m);
            y = g.end();
        }
        y = Kit.heading("For two", y);
        float cell = (w() - 2 * Kit.PAD) / 3;
        for (int i = 0; i < DUELS.size(); i++) {
            Entry e = DUELS.get(i);
            tile(e.id, e.title, x1 + Kit.PAD + (i % 3 + 0.5f) * cell, y + 17 + i / 3 * 47, 15, () -> choose(e));
        }
        y = Kit.heading("Alone", y + 2 * 47 + 2);
        Kit.Group g = new Kit.Group("arcade", y);
        for (Arcade a : Arcade.GAMES) g.own(31, () -> hand = a, b -> {
            float k = Anim.on(Anim.id("arcade" + a.id), Ui.over(b[0], b[1], b[2], b[3])), top = b[1] + 4, end = b[0] + 46;
            int[] sky = SKIES[a.ordinal() % SKIES.length];
            Gfx.round(b[0] + 6, top, end, b[3] - 4, 5, 5, sky[0], sky[1]);
            Ui.clip(b[0] + 6, top, end, b[3] - 4);
            a.picture(b[0] + 6, top, end, b[3] - 4, Anim.time(), k);
            Ui.unclip();
            int best = Handheld.best(a);
            Gfx.text(true, Kit.TEXT, a.title, end + 6, b[1] + 7.5f, Style.TEXT);
            Kit.sub(best < 0 ? "Not played yet" : "Best " + Handheld.show(a, best), end + 6, b[1] + 17, Style.MUTED);
            pill(b[2] - 7, b[1] + 15.5f, Handheld.waits(a) ? "Go on" : "Play");
        });
        list.end(start, (int) g.end());
    }

    /** A round word at the right end of a row. */
    private static void pill(float right, float cy, String s) {
        float w = Gfx.measure(true, 5.8f, s) + 11;
        Gfx.pill(right - w, cy - 6, right, cy + 6, Style.OTHER);
        Gfx.centered(true, 5.8f, s, right - w / 2, cy - 3, Style.TINT);
    }

    private static void tile(String id, String name, float cx, float cy, float s, Runnable click) {
        boolean over = Ui.over(cx - s - 3, cy - s, cx + s + 3, cy + s + 10);
        Gfx.push();
        Gfx.zoom(Anim.spring("gameTile" + id, over ? 1.07f : 1), cx, cy);
        AppIcon.plain(() -> GameTile.draw(id, cx, cy, s));
        Gfx.pop();
        Gfx.centered(false, 5.4f, name, cx, cy + s + 3.5f, Style.TEXT);
        if (click != null) Ui.hit(cx - s - 3, cy - s, cx + s + 3, cy + s + 10, click);
    }

    private static String state(Matches.Match m) {
        if (m.duel == null) return "Needs a newer version of the mod";
        if (m.state == Matches.INVITED) return (m.by.equals(People.me()) ? "Asked " : "From ") + m.name();
        return (m.alone() ? "Buddy" : m.name()) + (m.state == Matches.OVER ? m.won() ? ", you won" : m.winner.equals("draw") ? ", a draw" : ", you lost" : m.mine() ? ", your turn" : ", waiting");
    }

    private void row(Kit.Group g, Matches.Match m) {
        boolean asks = m.state == Matches.INVITED && !m.by.equals(People.me());
        g.own(27, m.state == Matches.INVITED ? null : () -> {
            if (m.alone()) alone = m.kind;
            else match = m.id;
        }, b -> {
            float cy = b[1] + 13.5f, right = b[2] - 8;
            AppIcon.plain(() -> GameTile.draw(m.kind, b[0] + 16, cy, 9.5f));
            if (m.state == Matches.RUNS) {
                face(m, 1 - m.me(), right - 8, cy, 8);
                right -= 21;
            } else {
                Kit.icon(Icon.CLOSE, right - 5, cy, 11, asks ? Style.RED : Style.MUTED, () -> Matches.remove(m));
                right -= 16;
                if (asks) {
                    Kit.icon(Icon.CHECK, right - 5, cy, 12, Style.GREEN, () -> Matches.answer(m, true));
                    right -= 16;
                }
            }
            Gfx.text(true, Kit.TEXT, title(m.kind), b[0] + 31, b[1] + 5.5f, Style.TEXT);
            Kit.sub(Gfx.clip(state(m), right - b[0] - 32, false, Kit.SUB), b[0] + 31, b[1] + 15, m.mine() || asks ? Style.TINT : Style.MUTED);
        });
    }

    /** The face of a player, or the buddy. */
    private static void face(Matches.Match m, int who, float cx, float cy, float r) {
        if (!m.who[who].equals(Matches.BUDDY)) {
            People.avatar(m.who[who], cx, cy, r);
            return;
        }
        Gfx.circle(cx, cy, r, Style.light ? 0xFFDDEFE2 : 0xFF2B3B32);
        Thing buddy = Outfit.mine().thing(Wardrobe.Slot.BUDDY);
        if (buddy != null) BuddyView.tile(buddy, cx, cy, r * 2.1f, 0);
        else Icon.PAW.draw(cx, cy, r * 1.2f, Style.GREEN);
    }

    // ---------- a game for two ----------

    private void match(Matches.Match m) {
        if (table == null || table.m != m) {
            table = m.duel == null ? null : Table.of(m);
            looks = false;
            ended = 0;
        }
        float y = Kit.bar(y1, "Games", GamesApp::close, title(m.kind), Icon.MORE, (Runnable) () -> options(m));
        if (table == null) {
            Kit.empty(Icon.HELP, "Unknown game", "This game needs a newer version of the mod.", y + 20);
            return;
        }
        Matches.live(m);
        boolean over = m.state == Matches.OVER || m.duel.result() != Duel.OPEN && !(m.duel instanceof Sea s && s.shows());
        float row = 25, foot = 17, room = y2 - y - 2 * row - foot, bw = w() - 9;
        while (table.height(bw) > room) bw -= 1;
        float bh = table.height(bw), top = y + (y2 - foot - y - bh - 2 * row) / 2;
        int me = m.me();
        player(m, 1 - me, top + row / 2, over);
        table.draw(cx() - bw / 2, top + row, cx() + bw / 2, top + row + bh);
        player(m, me, top + row + bh + row / 2 + 1, over);
        String hint = table.hint();
        String text = over ? "" : hint != null ? hint : m.mine() ? "Your turn" : m.alone() ? m.name() + " thinks…" : "Waiting for " + m.name();
        Gfx.centered(m.mine(), 6.5f, Gfx.clip(text, w() - 10, m.mine(), 6.5f), cx(), y2 - foot + 4, m.mine() ? Style.TINT : Style.MUTED);
        if (!over) {
            ended = 0;
            return;
        }
        if (ended == 0) ended = m.moved == 0 ? 1 : Anim.now();
        float in = ended == 1 ? 1 : Anim.clamp((Anim.now() - ended) / 1e9f / 0.3f - 3);
        if (in > 0 && !looks) result(m, in);
        else if (looks) Kit.button(cx() - 32, y2 - foot, cx() + 32, y2 - 1, "Result", Style.OTHER, Style.TEXT, () -> looks = false);
    }

    private void player(Matches.Match m, int who, float cy, boolean over) {
        boolean me = who == m.me(), next = !over && m.duel.turn == who;
        float a = x1 + 15;
        if (next) Gfx.circle(a, cy, 9.3f + 0.5f * (float) Math.sin(Anim.time() * 4), Style.TINT);
        face(m, who, a, cy, 8);
        String name = me ? People.name(People.me()) : m.name(), sub = me ? "" : m.alone() ? Matches.LEVELS[m.level] : People.status(m.who[who]);
        Gfx.text(true, Kit.TEXT, Gfx.clip(name, w() / 2, true, Kit.TEXT), a + 13, cy - (sub.isEmpty() ? 3.6f : 7.2f), Style.TEXT);
        if (!sub.isEmpty()) Gfx.text(false, 5.2f, sub, a + 13, cy + 1.6f, !me && !m.alone() && People.here(m.who[who]) ? Style.GREEN : Style.MUTED);
        table.side(who, x2 - 9, cy);
    }

    private void result(Matches.Match m, float in) {
        int result = m.duel.result();
        boolean draw = m.state == Matches.OVER ? m.winner.equals("draw") : result == Duel.DRAW, won = !draw && (m.state == Matches.OVER ? m.won() : result == m.me());
        Gfx.fill(x1, y1 + Kit.NAV, x2, y2 + PhoneScreen.FOOT, Gfx.alpha(0xFF000000, 0.5f * in));
        Ui.hitSilent(x1, y1 + Kit.NAV, x2, y2, () -> looks = true);
        float w = 122, h = 92, a = cx() - w / 2, y = (y1 + Kit.NAV + y2 - h) / 2;
        float old = Gfx.fade(in);
        Gfx.push();
        Gfx.zoom(0.85f + 0.15f * Anim.back(in), cx(), y + h / 2);
        Gfx.shadow(a, y, a + w, y + h, 12, 14, 0x70000000);
        Gfx.round(a, y, a + w, y + h, 12, Style.light ? 0xFFFFFFFF : 0xFF242428);
        Ui.hitSilent(a, y, a + w, y + h, () -> {
        });
        int c = won ? 0xFFF7C948 : draw ? Style.TEAL : Style.MUTED;
        (won ? Icon.TROPHY : draw ? Icon.USERS : Icon.FLAG).draw(cx(), y + 17, 20, c);
        Gfx.centered(true, 13, won ? "You won!" : draw ? "A draw" : m.name().length() > 9 ? "You lost" : m.name() + " won", cx(), y + 31, Style.TEXT);
        String why = m.duel instanceof Chess chess && result != Duel.OPEN ? chess.why() : result == Duel.OPEN ? won ? m.name() + " gave up" : "You gave up" : record(m);
        Gfx.centered(false, 6, Gfx.clip(why, w - 12, false, 6), cx(), y + 48, Style.MUTED);
        float half = (w - 20) / 2;
        Kit.button(a + 7, y + h - 27, a + 7 + half, y + h - 7, "Again", Style.TINT, Style.on(Style.TINT), () -> {
            if (m.alone()) Matches.begin(m.kind, m.level);
            else {
                invite(m.other(), m.kind);
                looks = true;
            }
        });
        Kit.button(a + w - 7 - half, y + h - 27, a + w - 7, y + h - 7, "Done", Style.OTHER, Style.TEXT, () -> {
            if (m.state == Matches.OVER) Matches.remove(m);
            close();
        });
        Gfx.pop();
        Gfx.unfade(old);
    }

    private static String record(Matches.Match m) {
        if (!m.alone()) return title(m.kind);
        int[] r = Store.get().buddy.getOrDefault(m.kind, new int[3]);
        return r[0] + " won, " + r[1] + " lost" + (r[2] > 0 ? ", " + r[2] + " drawn" : "");
    }

    private void options(Matches.Match m) {
        List<Kit.Option> all = new ArrayList<>();
        if (!m.alone()) all.add(new Kit.Option(Icon.CHAT, "Write to " + m.name(), () -> PhoneScreen.chat(m.other())));
        if (m.state == Matches.RUNS && m.duel != null) all.add(new Kit.Option(Icon.FLAG, "Give up", Style.RED, () -> Matches.giveUp(m)));
        if (m.alone()) for (int i = 0; i < 3; i++) {
            int level = i;
            all.add(new Kit.Option(Icon.REFRESH, "New game, " + Matches.LEVELS[i].toLowerCase(java.util.Locale.ROOT), () -> Matches.begin(m.kind, level)));
        }
        PhoneScreen.sheet(title(m.kind), all);
    }

    // ---------- a small game ----------

    private void arcade() {
        Handheld h = Handheld.of(hand);
        Arcade a = hand;
        h.draw(x1 + (wide() ? 0 : 4), y1, x2 - (wide() ? 0 : 4), y2, Phone.settings().started && !Chats.friends().isEmpty() ? () -> {
            String text = Card.result(a.id, a.title, h.result());
            close();
            MessagesApp.send(text);
        } : null);
        if (wide()) Kit.icon(Icon.BACK, x1 + 14, y2 - 10, 11, Style.TINT, GamesApp::close);
        else Kit.icon(Icon.BACK, x1 + 13, y1 + 11, 11, Style.TINT, GamesApp::close);
    }

    // ---------- leaderboards ----------

    private void boards() {
        Boards.look();
        int start = ranks.begin(x1, y1, x2, y2 - 22);
        float y = Kit.title("Leaderboards", start + 3), cell = (w() - 2 * Kit.PAD) / 6;
        for (int i = 0; i < ALL.size(); i++) {
            Entry e = ALL.get(i);
            float cx = x1 + Kit.PAD + (i % 6 + 0.5f) * cell, cy = y + 9 + i / 6 * 21, k = Anim.to("ranked" + e.id, e.id.equals(ranked) ? 1 : 0, 18);
            if (k > 0.01f) Gfx.round(cx - 10.2f, cy - 10.2f, cx + 10.2f, cy + 10.2f, 6, Gfx.alpha(Style.TINT, k));
            AppIcon.plain(() -> GameTile.draw(e.id, cx, cy, 8.4f));
            Ui.hit(cx - cell / 2, cy - 10, cx + cell / 2, cy + 10.5f, () -> ranked = e.id);
        }
        y += 44;
        boolean duel = DUELS.stream().anyMatch(e -> e.id.equals(ranked));
        Gfx.text(true, 9, title(ranked), x1 + Kit.PAD + 2, y, Style.TEXT);
        Kit.right(false, 5.5f, duel ? "games won" : "best result", x2 - Kit.PAD - 2, y + 3, Style.MUTED);
        y += 14;
        if (duel) y = buddyRecord(y);
        List<Boards.Score> all = Boards.of(ranked);
        if (!Phone.settings().started) y = Kit.note("Turn on the phone in the Friends app to see your friends here.", y) + 5;
        else y = Setup.state(y);
        if (all.isEmpty()) y = Kit.empty(Icon.TROPHY, "Nobody yet", duel ? "Win against a friend to be the first one here." : "Play a round to be the first one here.", y);
        else {
            Kit.Group g = new Kit.Group("ranks", y);
            for (int i = 0; i < all.size(); i++) rank(g, i, all.get(i), duel);
            y = g.end();
        }
        ranks.end(start, (int) y);
    }

    private float buddyRecord(float y) {
        int[] r = Store.get().buddy.get(ranked);
        if (r == null) return y;
        Kit.Group g = new Kit.Group("buddyRecord", y);
        g.link(Icon.PAW, Style.GREEN, "Against " + buddy(), r[0] + " : " + r[1] + (r[2] > 0 ? " : " + r[2] : ""), null);
        return g.end() - 3;
    }

    private static void rank(Kit.Group g, int i, Boards.Score s, boolean duel) {
        boolean me = s.who().equals(People.me());
        g.own(24, me ? null : () -> PhoneScreen.person(s.who()), b -> {
            float cy = b[1] + 12;
            if (me) Gfx.round(b[0] + 2, b[1] + 2, b[2] - 2, b[3] - 2, 7, Gfx.alpha(Style.TINT, 0.2f));
            int c = i == 0 ? 0xFFF4C23C : i == 1 ? 0xFFB9C2CC : i == 2 ? 0xFFCF8B50 : 0;
            if (c != 0) Gfx.circle(b[0] + 12, cy, 6.5f, c);
            Gfx.centered(true, 6.5f, String.valueOf(i + 1), b[0] + 12, cy - 3.4f, c != 0 ? 0xFF2A2410 : Style.MUTED);
            People.avatar(s.who(), b[0] + 30, cy, 7.5f);
            String value = duel ? String.valueOf(s.value()) : show(s.value());
            float vw = Gfx.measure(true, 7.5f, value);
            Kit.right(true, 7.5f, value, b[2] - 9, cy - (duel ? 7.4f : 3.9f), Style.TEXT);
            if (duel) {
                String more = s.lost() + " lost" + (s.drawn() > 0 ? ", " + s.drawn() + " drawn" : "");
                Kit.right(false, 5, more, b[2] - 9, cy + 1.6f, Style.MUTED);
                vw = Math.max(vw, Gfx.measure(false, 5, more));
            }
            Gfx.text(me, Kit.TEXT, Gfx.clip(People.name(s.who()), b[2] - b[0] - 55 - vw, me, Kit.TEXT), b[0] + 42, cy - 3.6f, Style.TEXT);
        });
    }

    private static String show(int value) {
        for (Arcade a : Arcade.GAMES) if (a.id.equals(ranked)) return Handheld.show(a, value);
        return String.valueOf(value);
    }
}
