package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.GameSettings;
import de.slyrex.frosch.config.GameSettings.Round;
import de.slyrex.frosch.feature.BuddyCare;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

/** Remembers the rounds and pays for good ones with flies. */
final class Scores {
    /** How many rounds are kept: the best ones of a game and the last ones of an exercise. */
    private static final int TOP = 5, LAST = 30;
    /** More flies than this do not come out of the games on one day. */
    static final int A_DAY = 24;

    /** The settings that were already looked through. */
    private static GameSettings checked;

    private Scores() {
    }

    /** Nothing in the file is trusted: somebody may have changed it by hand. */
    private static GameSettings all() {
        GameSettings g = FroschConfig.get().games;
        if (g == null) g = FroschConfig.get().games = new GameSettings();
        if (g == checked) return g;
        checked = g;
        if (g.best == null) g.best = new LinkedHashMap<>();
        if (g.rounds == null) g.rounds = new LinkedHashMap<>();
        if (g.played == null) g.played = new LinkedHashMap<>();
        g.best.values().removeIf(Objects::isNull);
        g.rounds.values().removeIf(Objects::isNull);
        g.rounds.replaceAll((k, v) -> new ArrayList<>(v));
        for (List<Round> l : g.rounds.values()) l.removeIf(Objects::isNull);
        g.played.values().removeIf(Objects::isNull);
        g.volume = Math.max(0, Math.min(100, g.volume));
        g.flies = Math.max(0, g.flies);
        return g;
    }

    static Round best(String id) {
        return all().best.get(id);
    }

    static List<Round> rounds(String id) {
        List<Round> l = all().rounds.get(id);
        return l == null ? List.of() : l;
    }

    static int played() {
        int n = 0;
        for (int i : all().played.values()) n += i;
        return n;
    }

    /** Saves a round. True if it is the best one so far. */
    static boolean add(String id, boolean game, boolean lowWins, int value) {
        GameSettings g = all();
        Round r = new Round(value, System.currentTimeMillis()), best = g.best.get(id);
        boolean better = best == null || (lowWins ? value < best.value : value > best.value);
        if (better) g.best.put(id, r);
        List<Round> l = g.rounds.computeIfAbsent(id, k -> new ArrayList<>());
        l.add(r);
        if (game) l.sort((a, b) -> Integer.compare(b.value, a.value));
        while (l.size() > (game ? TOP : LAST)) l.remove(game ? l.size() - 1 : 0);
        g.played.merge(id, 1, Integer::sum);
        FroschConfig.save();
        return better;
    }

    /** The flies that were earned today. */
    static int today() {
        GameSettings g = all();
        return g.day == LocalDate.now().toEpochDay() ? g.flies : 0;
    }

    /** Gives flies to the buddy, as long as there are some left for today. Returns how many it got. */
    static int reward(int n) {
        int had = today(), paid = Math.min(n, A_DAY - had);
        if (paid <= 0) return 0;
        GameSettings g = all();
        g.day = LocalDate.now().toEpochDay();
        g.flies = had + paid;
        BuddyCare.addFlies(paid);
        FroschConfig.save();
        return paid;
    }
}
