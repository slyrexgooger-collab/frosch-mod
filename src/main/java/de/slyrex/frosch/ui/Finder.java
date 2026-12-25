package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Knows on which page a setting is, so that the search finds it. Every row tells its name when it is drawn for the first time. */
final class Finder {
    /** A page can have parts, for example tabs. */
    record Found(Module page, int part, String label) {
    }

    /** Seconds a row blinks after it was looked for. */
    private static final float BLINK = 1.8f;

    private static Module page;
    private static int part;
    private static Found wanted;
    private static boolean partTaken;
    private static long since;
    /** Where the wanted row is in its list, -1 = not drawn yet. */
    private static float at = -1;

    private Finder() {
    }

    /** From now on rows belong to this page; null = to none. */
    static void page(Module m) {
        page = m;
        part = 0;
    }

    static void part(int i) {
        part = i;
    }

    /** A row is drawn. Returns how much it lights up: more than 0 only for the one that was looked for. */
    static float saw(String label, float y) {
        if (page == null || label.isEmpty()) return 0;
        Map<String, String> known = FroschConfig.get().theme.known;
        if (!known.containsKey(label) && label.length() < 40 && known.size() < 600) known.put(label, page.name() + "/" + part);
        if (wanted == null || wanted.page != page || !wanted.label.equals(label)) return 0;
        if (at < 0) since = Anim.now();
        at = Math.max(0, y);
        float t = (Anim.now() - since) / 1e9f / BLINK;
        if (t >= 1) wanted = null;
        return t >= 1 ? 0 : (1 - t) * (0.6f + 0.4f * (float) Math.cos(t * 19));
    }

    static void want(Found f) {
        wanted = f;
        partTaken = false;
        at = -1;
    }

    /** The part of the page the search wants to open, or -1. */
    static int wantedPart() {
        if (wanted == null || partTaken || wanted.page != page) return -1;
        partTaken = true;
        return wanted.part;
    }

    /** Where the wanted row is in its list, or -1. */
    static float place() {
        return wanted == null ? -1 : at;
    }

    /** Settings with these letters; those that start with them come first. */
    static List<Found> search(String query, int max) {
        List<Found> out = new ArrayList<>();
        String q = query.toLowerCase(Locale.ROOT);
        if (q.length() < 2) return out;
        int first = 0;
        for (Map.Entry<String, String> e : FroschConfig.get().theme.known.entrySet()) {
            String label = e.getKey().toLowerCase(Locale.ROOT);
            Found f = label.contains(q) ? found(e.getKey(), e.getValue()) : null;
            if (f == null) continue;
            if (label.startsWith(q)) out.add(first++, f);
            else out.add(f);
        }
        return out.size() > max ? out.subList(0, max) : out;
    }

    private static Found found(String label, String place) {
        int cut = place == null ? -1 : place.indexOf('/');
        if (cut < 0) return null;
        for (Module m : Module.values()) {
            if (m.name().equals(place.substring(0, cut))) return new Found(m, place.charAt(place.length() - 1) - '0', label);
        }
        return null;
    }
}
