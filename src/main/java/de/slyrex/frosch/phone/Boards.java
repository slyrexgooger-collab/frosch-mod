package de.slyrex.frosch.phone;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.ui.games.Arcade;
import de.slyrex.frosch.ui.games.Handheld;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The leaderboards: the player and all friends. */
final class Boards {
    /** value is the best result of a small game, or how many games for two were won. */
    record Score(String who, int value, int lost, int drawn) {
    }

    private static final Map<String, List<Score>> ALL = new HashMap<>();
    private static long asked;

    private Boards() {
    }

    static void got(JsonObject o) {
        ALL.clear();
        for (String list : new String[]{"scores", "records"}) for (Map.Entry<String, JsonElement> e : o.getAsJsonObject(list).entrySet()) {
            List<Score> all = new ArrayList<>();
            for (JsonElement s : e.getValue().getAsJsonArray()) {
                JsonArray a = s.getAsJsonArray();
                all.add(new Score(a.get(0).getAsString(), a.get(1).getAsInt(), a.size() > 2 ? a.get(2).getAsInt() : 0, a.size() > 3 ? a.get(3).getAsInt() : 0));
            }
            ALL.put(e.getKey(), all);
        }
    }

    /** The best ones first. The own result is always the one on this computer, if it is better. */
    static List<Score> of(String kind) {
        List<Score> out = new ArrayList<>(ALL.getOrDefault(kind, List.of()));
        for (Arcade a : Arcade.GAMES) {
            int best = Handheld.best(a);
            if (!a.id.equals(kind) || best < 0) continue;
            for (Score s : out) if (s.who.equals(People.me())) best = Math.max(best, s.value);
            out.removeIf(s -> s.who.equals(People.me()));
            out.add(new Score(People.me(), best, 0, 0));
        }
        out.sort(Comparator.comparingInt((Score s) -> -s.value).thenComparingInt(Score::lost));
        return out;
    }

    /** Called while the player looks at them. */
    static void look() {
        long now = System.currentTimeMillis();
        if (now - asked < 15_000 || !Line.on()) return;
        asked = now;
        JsonObject o = new JsonObject();
        o.addProperty("t", "boards");
        Line.send(o);
    }

    /** Called once a second: tells the server about a new best result. */
    static void tick() {
        if (!Line.on()) return;
        Map<String, Integer> sent = Store.get().sent;
        for (Arcade a : Arcade.GAMES) {
            int best = Handheld.best(a);
            if (best <= 0 || best <= sent.getOrDefault(a.id, 0)) continue;
            JsonObject o = new JsonObject();
            o.addProperty("t", "score");
            o.addProperty("g", a.id);
            o.addProperty("v", best);
            if (!Line.send(o)) return;
            sent.put(a.id, best);
            Store.save();
            asked = 0;
        }
    }

    static void forget() {
        ALL.clear();
        asked = 0;
    }
}
