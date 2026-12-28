package de.slyrex.frosch.phone;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.phone.duel.Board;
import de.slyrex.frosch.phone.duel.Brain;
import de.slyrex.frosch.phone.duel.Duel;
import de.slyrex.frosch.phone.duel.Reversi;
import de.slyrex.frosch.phone.duel.Sea;
import de.slyrex.frosch.ui.Anim;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

/** The games for two: against friends over the server, and against the own buddy without it. */
final class Matches {
    /** Stands for the own buddy in place of an account id. */
    static final String BUDDY = "buddy";
    static final int INVITED = 0, RUNS = 1, OVER = 2;
    static final String[] LEVELS = {"Easy", "Normal", "Hard"};

    static final class Match {
        /** "" for a game against the buddy. */
        final String id, kind;
        /** The first one begins. */
        final String[] who;
        Duel duel;
        int state, level = 1;
        /** How many moves the server knows. */
        int count;
        /** The account that won, or "draw", as soon as it is certain. */
        String winner = "";
        /** Who asked for the game. */
        String by = "";
        long at;
        /** For the pictures: the board before the last move, and when the move came. */
        int[] before;
        long moved;
        /** The buddy thinks. */
        private CompletableFuture<Integer> thinks;
        private long since;

        private Match(String id, String kind, String a, String b) {
            this.id = id;
            this.kind = kind;
            who = new String[]{a, b};
            duel = Duel.of(kind);
        }

        boolean alone() {
            return id.isEmpty();
        }

        int me() {
            return who[0].equals(People.me()) ? 0 : 1;
        }

        String other() {
            return who[1 - me()];
        }

        String name() {
            return alone() ? BuddyCare.pal() == null ? "Buddy" : BuddyCare.name() : People.name(other());
        }

        /** True if the player has to do something. */
        boolean mine() {
            return state == RUNS && duel != null && duel.turn == me() && duel.result() == Duel.OPEN && !(duel instanceof Sea s && (s.asks() || s.places() && fleet(this) != null));
        }

        /** True if this account won, false if it lost or if it is a draw. */
        boolean won() {
            return winner.equals(People.me());
        }
    }

    /** A game against the buddy the way it is saved. */
    static final class Saved {
        List<String> moves = new ArrayList<>();
        int me, level;
        /** The ships of both, for sea battle. */
        String mine, other;
    }

    /** The games against friends, the newest first, and the ones against the buddy. */
    static final List<Match> ALL = new ArrayList<>();
    private static final List<Match> ALONE = new ArrayList<>();
    /** The own buddy waits a moment before it plays, otherwise it looks like a machine. */
    private static final long BREATH = 800_000_000L;
    private static final Random RANDOM = new Random();

    private Matches() {
    }

    static Match find(String id) {
        for (Match m : ALL) if (m.id.equals(id)) return m;
        return null;
    }

    /** Invitations and games where it is the player's turn. */
    static int waiting() {
        int n = 0;
        for (Match m : ALL) if (m.mine() || m.state == INVITED && !m.by.equals(People.me())) n++;
        return n;
    }

    // ---------- the server ----------

    static void welcome(JsonArray games) {
        ALL.clear();
        for (JsonElement e : games) put(e.getAsJsonObject());
        // secrets of games that are gone
        Store.get().fleets.keySet().removeIf(id -> find(id) == null);
        for (Match m : List.copyOf(ALL)) automatic(m);
    }

    private static Match put(JsonObject g) {
        String id = g.get("id").getAsString();
        Match old = find(id), m = new Match(id, g.get("k").getAsString(), g.get("a").getAsString(), g.get("b").getAsString());
        m.state = g.get("s").getAsInt();
        m.winner = g.get("w").getAsString();
        m.at = g.get("at").getAsLong();
        if (old != null) m.by = old.by;
        String moves = g.get("mv").getAsString();
        if (!moves.isEmpty()) for (String s : moves.split(" ")) enter(m, s);
        m.moved = 0;
        if (old == null) ALL.addFirst(m);
        else ALL.set(ALL.indexOf(old), m);
        return m;
    }

    /** A move from the list of the server: the letter says who made it. What the rules do not allow is left out, on both sides. */
    private static void enter(Match m, String move) {
        m.count++;
        if (m.duel == null || move.length() < 2 || (move.charAt(0) == 'a' ? 0 : 1) != m.duel.turn) return;
        play(m, move.substring(1));
    }

    private static boolean play(Match m, String move) {
        int[] before = m.duel instanceof Board b ? look(b) : null;
        if (!m.duel.play(move)) return false;
        m.before = before;
        m.moved = Anim.now();
        m.at = System.currentTimeMillis();
        return true;
    }

    private static int[] look(Board b) {
        int[] out = new int[64];
        int n = switch (b) {
            case de.slyrex.frosch.phone.duel.FourRow f -> 42;
            case de.slyrex.frosch.phone.duel.TicTac t -> 9;
            default -> 64;
        };
        for (int i = 0; i < n; i++) out[i] = b.at(i);
        return out;
    }

    /** An invitation, an answer to one, or the end of a game. */
    static void game(JsonObject o) {
        JsonObject g = o.getAsJsonObject("g");
        Match old = find(g.get("id").getAsString());
        int before = old == null ? -1 : old.state;
        Match m = put(g);
        if (o.has("by")) m.by = o.get("by").getAsString();
        String title = GamesApp.title(m.kind), who = m.name();
        if (m.state == INVITED && !m.by.equals(People.me())) Phone.notice(new Phone.Notice("games", m.other(), who, "wants to play " + title + " with you.", () -> GamesApp.show(m.id)));
        else if (m.state == RUNS && before == INVITED && m.by.equals(People.me())) Phone.notice(new Phone.Notice("games", m.other(), who, "plays " + title + " with you. " + (m.mine() ? "You begin." : ""), () -> GamesApp.show(m.id)));
        else if (m.state == OVER && before == RUNS && !GamesApp.shows(m)) {
            String how = m.won() ? "You won!" : m.winner.equals("draw") ? "A draw." : who + " won.";
            Phone.notice(new Phone.Notice("games", m.other(), title, how, () -> GamesApp.show(m.id)));
        }
        automatic(m);
    }

    static void gone(JsonObject o) {
        Match m = find(o.get("id").getAsString());
        if (m == null) return;
        ALL.remove(m);
        String by = o.get("by").getAsString();
        if (m.state == INVITED && !by.equals(People.me()) && m.by.equals(People.me())) Phone.say(m.name(), "does not want to play right now.");
    }

    static void move(JsonObject o) {
        Match m = find(o.get("id").getAsString());
        // the own moves are on the board already
        if (m == null || o.get("c").getAsInt() < m.count) return;
        if (o.get("c").getAsInt() > m.count) {
            Line.again();
            return;
        }
        boolean waited = !m.mine();
        enter(m, o.get("m").getAsString());
        automatic(m);
        if (waited && m.mine() && !GamesApp.shows(m)) Phone.notice(new Phone.Notice("games", m.other(), GamesApp.title(m.kind), "Your turn against " + m.name() + ".", () -> GamesApp.show(m.id)));
    }

    // ---------- what the player does ----------

    static boolean invite(String friend, String kind) {
        JsonObject o = message("game.new");
        o.addProperty("u", friend);
        o.addProperty("k", kind);
        o.addProperty("o", "");
        return sent(o);
    }

    static void answer(Match m, boolean yes) {
        JsonObject o = message(yes ? "game.yes" : "game.no");
        o.addProperty("id", m.id);
        sent(o);
    }

    /** Takes a finished game off the list. */
    static void remove(Match m) {
        if (m.alone()) ALONE.remove(m);
        else answer(m, false);
    }

    /** A move of the player. False when it is not allowed or cannot be sent. */
    static boolean make(Match m, String move) {
        if (m.state != RUNS || m.duel.turn != m.me()) return false;
        if (!m.alone() && !Line.on()) {
            Phone.say("No connection", "Try again when the phone is online.");
            return false;
        }
        if (!play(m, move)) return false;
        if (m.alone()) {
            Store.get().matches.get(m.kind).moves.add(move);
            Store.save();
        } else {
            JsonObject o = message("game.move");
            o.addProperty("id", m.id);
            o.addProperty("c", m.count++);
            o.addProperty("m", move);
            Line.send(o);
        }
        automatic(m);
        return true;
    }

    /** The other one wins. */
    static void giveUp(Match m) {
        if (m.state != RUNS) return;
        if (m.alone()) over(m, 1 - m.me());
        else end(m, m.other());
    }

    /** What the mod does without asking: it answers shots, shows the fleet at the end, passes, and says who won. */
    private static void automatic(Match m) {
        if (m.state != RUNS || m.duel == null) return;
        int me = m.me();
        if (m.duel instanceof Sea s) {
            String secret = m.alone() ? Store.get().matches.get(m.kind).mine : Store.get().fleets.get(m.id);
            if (secret != null && s.turn == me && (s.places() || s.asks() || s.shows())) {
                make(m, s.places() ? "h" + Sea.lock(secret) : s.asks() ? s.answer(secret) : "r" + secret);
                return;
            }
        }
        if (m.duel instanceof Reversi r && r.turn == me && r.moves().length == 1 && r.moves()[0] == Reversi.PASS) {
            Phone.say("Reversi", "You cannot move, so " + m.name() + " goes on.");
            make(m, "pass");
            return;
        }
        int result = m.duel.result();
        if (result == Duel.OPEN || m.duel instanceof Sea s && s.shows()) return;
        if (m.alone()) over(m, result);
        else if (result == Duel.DRAW) end(m, "draw");
        // only the loser can say who won, and only when the winner played by the rules
        else if (result != me && !(m.duel instanceof Sea s && !s.honest(result))) end(m, m.other());
    }

    private static void end(Match m, String winner) {
        JsonObject o = message("game.end");
        o.addProperty("id", m.id);
        o.addProperty("w", winner);
        sent(o);
    }

    private static JsonObject message(String type) {
        JsonObject o = new JsonObject();
        o.addProperty("t", type);
        return o;
    }

    private static boolean sent(JsonObject o) {
        if (Line.send(o)) return true;
        Phone.say("No connection", "Try again when the phone is online.");
        return false;
    }

    // ---------- the buddy ----------

    /** The last game against the buddy, also when it is over. */
    static Match last(String kind) {
        Match m = alone(kind);
        if (m != null) return m;
        for (Match o : ALONE) if (o.kind.equals(kind)) return o;
        return null;
    }

    /** The game against the buddy that was not finished, or null. */
    static Match alone(String kind) {
        for (Match m : ALONE) if (m.kind.equals(kind)) return m.state == RUNS ? m : null;
        Saved s = Store.get().matches.get(kind);
        if (s == null || Duel.of(kind) == null) return null;
        Match m = fresh(kind, s);
        for (String move : s.moves) if (!m.duel.play(move)) {
            // changed by hand
            Store.get().matches.remove(kind);
            return null;
        }
        ALONE.add(m);
        return m;
    }

    private static Match fresh(String kind, Saved s) {
        Match m = new Match("", kind, s.me == 0 ? People.me() : BUDDY, s.me == 0 ? BUDDY : People.me());
        m.state = RUNS;
        m.level = Math.max(0, Math.min(2, s.level));
        m.since = Anim.now();
        return m;
    }

    static Match begin(String kind, int level) {
        ALONE.removeIf(m -> m.kind.equals(kind));
        Saved s = new Saved();
        s.level = level;
        s.me = RANDOM.nextInt(2);
        if (kind.equals("sea")) s.other = Sea.random(RANDOM) + salt();
        Store.get().matches.put(kind, s);
        Store.save();
        Match m = fresh(kind, s);
        ALONE.add(m);
        return m;
    }

    static String salt() {
        return String.format("%016x", new java.security.SecureRandom().nextLong());
    }

    /** The player has placed the ships. If it is not their turn yet, the other one hears about it later. */
    static void ships(Match m, String fleet) {
        String secret = fleet + salt();
        if (m.alone()) Store.get().matches.get(m.kind).mine = secret;
        else Store.get().fleets.put(m.id, secret);
        Store.save();
        automatic(m);
    }

    /** The own ships in a game, or null. */
    static String fleet(Match m) {
        Saved s = m.alone() ? Store.get().matches.get(m.kind) : null;
        String secret = m.alone() ? s == null ? null : s.mine : Store.get().fleets.get(m.id);
        return secret == null ? null : secret.substring(0, Sea.FLEET);
    }

    private static void over(Match m, int result) {
        m.state = OVER;
        m.winner = result == Duel.DRAW ? "draw" : m.who[result];
        int[] all = Store.get().buddy.computeIfAbsent(m.kind, k -> new int[3]);
        all[result == Duel.DRAW ? 2 : m.won() ? 0 : 1]++;
        Store.get().matches.remove(m.kind);
        Store.save();
    }

    /** Lets the buddy think and play. Only while the player looks at the game. */
    static void live(Match m) {
        if (!m.alone() || m.state != RUNS || m.duel.turn == m.me()) return;
        Saved s = Store.get().matches.get(m.kind);
        if (s == null) return;
        if (m.duel instanceof Sea sea) {
            if (sea.places()) reply(m, s, "h" + Sea.lock(s.other));
            else if (sea.shows()) reply(m, s, "r" + s.other);
            else if (Anim.now() - m.moved < BREATH) return;
            else if (sea.asks()) reply(m, s, sea.answer(s.other));
            else reply(m, s, String.format("s%02d", sea.aim(m.level, RANDOM)));
            return;
        }
        Board b = (Board) m.duel;
        if (b.moves().length == 0) return;
        if (m.thinks == null) {
            m.since = Anim.now();
            m.thinks = Brain.ask(b, m.level);
        } else if (m.thinks.isDone() && Anim.now() - m.since > BREATH) {
            Integer move = m.thinks.isCompletedExceptionally() ? null : m.thinks.join();
            m.thinks = null;
            reply(m, s, b.name(move == null ? b.moves()[0] : move));
        }
    }

    static boolean thinks(Match m) {
        return m.thinks != null;
    }

    private static void reply(Match m, Saved s, String move) {
        if (!play(m, move)) throw new IllegalStateException(m.kind + ": " + move);
        s.moves.add(move);
        Store.save();
        automatic(m);
    }
}
