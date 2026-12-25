package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.SearchSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What was typed into the item search. All words of a wish have to fit, and a comma starts another wish of which one is enough.
 * "@name" is a mod, "#name" a tag, a name in quotes is meant exactly, and a minus in front of a word leaves things out.
 */
public final class ItemQuery {
    /** kind is '@', '#', '"' or a space for a normal word. */
    private record Word(char kind, String text, boolean not) {
        boolean fits(ItemWords item, boolean details) {
            return not != switch (kind) {
                case '@' -> item.mod().contains(text);
                case '#' -> item.tags().contains(text);
                case '"' -> item.names().contains("\n" + text + "\n");
                default -> item.names().contains(text) || details && item.details().contains(text);
            };
        }
    }

    private final List<List<Word>> wishes = new ArrayList<>();

    public ItemQuery(String typed) {
        String s = typed.toLowerCase(Locale.ROOT);
        List<Word> wish = new ArrayList<>();
        for (int i = 0; i < s.length(); ) {
            char c = s.charAt(i);
            if (c == ',') {
                close(wish);
                wish = new ArrayList<>();
            }
            boolean not = c == '-';
            if (not && ++i < s.length()) c = s.charAt(i);
            boolean sign = c == '@' || c == '#' || c == '"';
            int start = sign ? i + 1 : i, end = start;
            while (end < s.length() && (c == '"' ? s.charAt(end) != '"' : s.charAt(end) != ' ' && s.charAt(end) != ',')) end++;
            String text = start < end ? s.substring(start, end).trim() : "";
            if (!text.isEmpty()) wish.add(new Word(sign ? c : ' ', text, not));
            // the comma behind a word is looked at in the next round
            i = end < s.length() && s.charAt(end) == ',' && end > i ? end : end + 1;
        }
        close(wish);
    }

    private void close(List<Word> wish) {
        if (!wish.isEmpty()) wishes.add(wish);
    }

    public boolean isEmpty() {
        return wishes.isEmpty();
    }

    /** How many items were found in a stack: all of them, or the ones that fit inside of a box. */
    public int found(ItemWords item) {
        SearchSettings c = FroschConfig.get().search;
        for (List<Word> wish : wishes) if (wish.stream().allMatch(w -> w.fits(item, c.details))) return item.count();
        int sum = 0;
        if (c.inside) for (ItemWords i : item.inside()) sum += found(i);
        return sum * item.count();
    }
}
