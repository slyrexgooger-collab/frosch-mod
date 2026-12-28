package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** A list of friends to pick some of them: for a call, a group, or to send them something. */
final class Picker {
    final List<String> chosen = new ArrayList<>();
    private final TextField search = new TextField("Search", 16).icon(Icon.SEARCH).bare();
    private final Scroll list = new Scroll();
    private final String empty;

    Picker(String empty) {
        this.empty = empty;
    }

    void clear() {
        chosen.clear();
        search.clear();
    }

    /** Draws it from top to bottom. With most = 1 a click is enough, otherwise the button at the bottom does it. */
    void draw(float x1, float top, float x2, float bottom, List<String> from, int most, String label, Consumer<List<String>> done) {
        float y = top + 6;
        if (from.size() > 6 || !search.isEmpty()) y = Kit.field(search, y);
        chosen.removeIf(id -> !from.contains(id));
        float low = most > 1 && !chosen.isEmpty() ? bottom - 28 : bottom;
        if (from.isEmpty()) {
            Kit.empty(Icon.USERS, "Nobody here", empty, y + 14);
            return;
        }
        int start = list.begin(x1, y, x2, low);
        String look = search.trimmed().toLowerCase(Locale.ROOT);
        Kit.Group g = new Kit.Group("picker" + hashCode(), start);
        for (String id : from) {
            String name = Chats.name(id);
            if (!name.toLowerCase(Locale.ROOT).contains(look)) continue;
            boolean on = chosen.contains(id);
            Runnable click = () -> {
                if (most == 1) done.accept(List.of(id));
                else if (on) chosen.remove(id);
                else if (chosen.size() < most) chosen.add(id);
            };
            if (most == 1) g.person(id, name, Chats.about(id), People.here(id), click);
            else g.person(id, name, Chats.about(id), People.here(id), click, on ? Icon.CHECK : Icon.PLUS, on ? Style.GREEN : Style.FAINT, click);
        }
        list.end(start, (int) g.end());
        if (most > 1 && !chosen.isEmpty()) {
            Kit.button(x1 + Kit.PAD, bottom - 25, x2 - Kit.PAD, bottom - 4, label + (chosen.size() > 1 ? " (" + chosen.size() + ")" : ""), Style.TINT, Style.on(Style.TINT), () -> done.accept(List.copyOf(chosen)));
        }
    }
}
