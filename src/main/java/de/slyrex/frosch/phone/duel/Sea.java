package de.slyrex.frosch.phone.duel;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Random;

/**
 * Sea battle on 10 x 10. Nobody sees the ships of the other one, so both first send a checksum of their fleet ("h").
 * After that one shoots ("s55"), and the mod of the other one answers: missed ("m"), hit ("x"), sunk ("k") or everything
 * sunk ("e" with the fleet). At the end the winner shows the fleet too ("r"), so the checksums prove that nobody cheated.
 * A fleet is one place and one direction for each ship, e.g. "05h". Ships never touch each other.
 */
public final class Sea extends Duel {
    public static final int SIZE = 10, FLEET = 15, SALT = 16;
    public static final int[] SHIPS = {5, 4, 3, 3, 2};
    public static final int UNKNOWN = 0, WATER = 1, HIT = 2, SUNK = 3;

    private final String[] lock = new String[2], shown = new String[2];
    /** What is known about the sea of each player. */
    private final int[][] sea = new int[2][SIZE * SIZE];
    /** The shot that waits for its answer, or -1. */
    private int shot = -1;
    private int winner = OPEN;
    /** The last shot and whom it was fired at. */
    public int lastShot = -1, lastAt = -1;

    // ---------- fleets ----------

    /** The places of a ship, or null if it leaves the sea. */
    public static int[] ship(String fleet, int i) {
        int at = Integer.parseInt(fleet.substring(i * 3, i * 3 + 2)), n = SHIPS[i], x = at % SIZE, y = at / SIZE;
        boolean flat = fleet.charAt(i * 3 + 2) == 'h';
        if ((flat ? x : y) + n > SIZE) return null;
        int[] out = new int[n];
        for (int k = 0; k < n; k++) out[k] = at + k * (flat ? 1 : SIZE);
        return out;
    }

    /** True if all ships are in the sea and none touches another. */
    public static boolean fits(String fleet) {
        if (fleet == null || !fleet.matches("([0-9][0-9][hv]){5}")) return false;
        int[] of = new int[SIZE * SIZE];
        for (int i = 0; i < SHIPS.length; i++) {
            int[] s = ship(fleet, i);
            if (s == null) return false;
            for (int p : s) for (int d = 0; d < 9; d++) {
                int x = p % SIZE + d % 3 - 1, y = p / SIZE + d / 3 - 1;
                if ((x | y) >= 0 && x < SIZE && y < SIZE && of[y * SIZE + x] != 0) return false;
            }
            for (int p : s) of[p] = i + 1;
        }
        return true;
    }

    public static String random(Random r) {
        while (true) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < SHIPS.length; i++) s.append(String.format("%02d", r.nextInt(100))).append(r.nextBoolean() ? 'h' : 'v');
            if (fits(s.toString())) return s.toString();
        }
    }

    /** The checksum the other player gets before the game. */
    public static String lock(String secret) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d, 0, 16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------- what happens ----------

    /** True while the player who is next still has to place the ships. */
    public boolean places() {
        return lock[turn] == null;
    }

    /** True if the mod has to answer a shot for the player who is next. */
    public boolean asks() {
        return shot >= 0;
    }

    /** True if the winner still has to show the fleet. */
    public boolean shows() {
        return winner != OPEN && shown[winner] == null;
    }

    /** What is known about a place in the sea of a player. */
    public int at(int who, int place) {
        return sea[who][place];
    }

    /** The fleet of a player, as soon as it was shown. */
    public String fleet(int who) {
        return shown[who] == null ? null : shown[who].substring(0, FLEET);
    }

    /** The true answer to the shot that waits. secret is the fleet and the salt of the player who is next. */
    public String answer(String secret) {
        String fleet = secret.substring(0, FLEET);
        boolean all = true;
        String out = "m";
        for (int i = 0; i < SHIPS.length; i++) {
            boolean here = false, sunk = true;
            for (int p : ship(fleet, i)) {
                if (p == shot) here = true;
                else if (sea[turn][p] < HIT) sunk = false;
            }
            if (here) out = sunk ? "k" : "x";
            all &= sunk;
        }
        return all && out.equals("k") ? "e" + secret : out;
    }

    @Override
    public boolean play(String m) {
        if (m.isEmpty()) return false;
        char c = m.charAt(0);
        if (lock[turn] == null) {
            if (!m.matches("h[0-9a-f]{32}")) return false;
            lock[turn] = m.substring(1);
            turn = 1 - turn;
            return true;
        }
        if (winner != OPEN) {
            if (c != 'r' || turn != winner || shown[turn] != null || !secret(m)) return false;
            shown[turn] = m.substring(1);
            return true;
        }
        if (shot < 0) {
            if (!m.matches("s[0-9][0-9]")) return false;
            int at = Integer.parseInt(m.substring(1));
            if (sea[1 - turn][at] != UNKNOWN) return false;
            shot = lastShot = at;
            lastAt = turn = 1 - turn;
            return true;
        }
        if (c == 'm' && m.length() == 1) sea[turn][shot] = WATER;
        else if (c == 'x' && m.length() == 1) sea[turn][shot] = HIT;
        else if (c == 'k' && m.length() == 1 || c == 'e' && secret(m)) {
            sea[turn][shot] = HIT;
            sink(sea[turn], shot);
        } else return false;
        shot = -1;
        if (c == 'e') {
            shown[turn] = m.substring(1);
            winner = turn = 1 - turn;
        }
        return true;
    }

    private static boolean secret(String m) {
        return m.length() == 1 + FLEET + SALT && fits(m.substring(1, 1 + FLEET)) && m.substring(1 + FLEET).matches("[0-9a-f]+");
    }

    /** All places of the ship on this place, as far as it was hit. */
    private static List<Integer> whole(int[] sea, int at) {
        List<Integer> out = new ArrayList<>(List.of(at));
        for (int d : new int[]{1, -1, SIZE, -SIZE}) {
            int p = at;
            while (true) {
                int n = p + d;
                if (n < 0 || n >= SIZE * SIZE || Math.abs(d) == 1 && n / SIZE != p / SIZE || sea[n] < HIT) break;
                out.add(n);
                p = n;
            }
        }
        return out;
    }

    /** Ships never touch, so there is only water around one that sank. */
    private static void sink(int[] sea, int at) {
        List<Integer> ship = whole(sea, at);
        for (int p : ship) sea[p] = SUNK;
        for (int p : ship) for (int d = 0; d < 9; d++) {
            int x = p % SIZE + d % 3 - 1, y = p / SIZE + d / 3 - 1;
            if ((x | y) >= 0 && x < SIZE && y < SIZE && sea[y * SIZE + x] == UNKNOWN) sea[y * SIZE + x] = WATER;
        }
    }

    @Override
    public int result() {
        return winner;
    }

    /** False if the fleet that was shown does not fit to the checksum or to the answers of this player. */
    public boolean honest(int who) {
        if (shown[who] == null || !lock(shown[who]).equals(lock[who])) return false;
        boolean[] ships = new boolean[SIZE * SIZE];
        for (int i = 0; i < SHIPS.length; i++) for (int p : ship(shown[who], i)) ships[p] = true;
        for (int i = 0; i < ships.length; i++) if (sea[who][i] == WATER && ships[i] || sea[who][i] >= HIT && !ships[i]) return false;
        return true;
    }

    /** The ships of a player that still swim, as far as the other one knows. */
    public List<Integer> left(int who) {
        List<Integer> left = new ArrayList<>();
        for (int n : SHIPS) left.add(n);
        boolean[] done = new boolean[SIZE * SIZE];
        for (int i = 0; i < done.length; i++) {
            if (sea[who][i] != SUNK || done[i]) continue;
            List<Integer> ship = whole(sea[who], i);
            for (int p : ship) done[p] = true;
            left.remove((Integer) ship.size());
        }
        return left;
    }

    // ---------- for the buddy ----------

    /** Where the buddy shoots. It only knows what the player knows too: it counts in how many ways the ships could lie. level 0 is easy, 2 is hard. */
    public int aim(int level, Random r) {
        int[] s = sea[1 - turn];
        if (r.nextInt(100) < (level == 0 ? 55 : level == 1 ? 18 : 0)) {
            int p;
            do p = r.nextInt(s.length);
            while (s[p] != UNKNOWN);
            return p;
        }
        int[] ways = new int[s.length];
        boolean wounded = false;
        for (int v : s) wounded |= v == HIT;
        for (int n : left(1 - turn)) for (int at = 0; at < s.length; at++) for (int d : new int[]{1, SIZE}) {
            if ((d == 1 ? at % SIZE : at / SIZE) + n > SIZE) continue;
            int hits = 0;
            boolean free = true;
            for (int k = 0; k < n; k++) {
                int v = s[at + k * d];
                if (v == HIT) hits++;
                else if (v != UNKNOWN) free = false;
            }
            // while a ship is wounded only its own places count
            if (!free || wounded && hits == 0) continue;
            for (int k = 0; k < n; k++) if (s[at + k * d] == UNKNOWN) ways[at + k * d] += 1 + 60 * hits * hits;
        }
        int best = -1, n = 0;
        for (int i = 0; i < s.length; i++) {
            if (s[i] != UNKNOWN) continue;
            if (best < 0 || ways[i] > ways[best]) {
                best = i;
                n = 1;
            } else if (ways[i] == ways[best] && r.nextInt(++n) == 0) best = i;
        }
        return best;
    }
}
