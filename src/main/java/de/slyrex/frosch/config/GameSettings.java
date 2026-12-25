package de.slyrex.frosch.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Results and settings of the small games and of the training. */
public final class GameSettings {
    /** A finished round. */
    public static final class Round {
        public int value;
        public long at;

        public Round() {
        }

        public Round(int value, long at) {
            this.value = value;
            this.at = at;
        }
    }

    /** The best round of every game and exercise. */
    public Map<String, Round> best = new LinkedHashMap<>();
    /** The best rounds of every game, the best one first; the last rounds of every exercise, the newest one last. */
    public Map<String, List<Round>> rounds = new LinkedHashMap<>();
    /** How often each of them was played to the end. */
    public Map<String, Integer> played = new LinkedHashMap<>();
    /** The day (counted from 1970) on which the last flies were earned, and how many it were. */
    public long day;
    public int flies;
    /** How loud the games are, in percent. */
    public int volume = 70;
    /** The click test: which of its lengths, and the right button instead of the left one. */
    public int clickLength = 1;
    public boolean clickRight;
}
