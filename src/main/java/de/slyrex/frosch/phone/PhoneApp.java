package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;

import java.util.List;

/** Calls: favorites, the last calls, and everybody you can call. */
final class PhoneApp extends App {
    private static final Icon[] ICONS = {Icon.STAR_ON, Icon.CLOCK, Icon.USER};
    private static final String[] TABS = {"Favorites", "Recents", "Contacts"};

    private final Scroll list = new Scroll();
    private int tab = 1;

    /** Starts a call and shows it. */
    static void call(List<String> who, boolean video) {
        Calls.start(who, video);
        if (Calls.active()) PhoneScreen.showCall();
    }

    @Override
    void draw() {
        if (Setup.needed(this)) return;
        // whoever looks at the list knows who called
        if (tab == 1) Phone.clear("phone", null);
        float bottom = y2 - 22;
        int start = list.begin(x1, y1, x2, bottom);
        float y = Kit.title(TABS[tab], start + 3);
        y = Setup.state(y);
        y = tab == 1 ? recents(y) : people(tab == 0 ? FriendsApp.favorites() : Chats.friends(), y);
        list.end(start, (int) y);
        Kit.tabs(y2, "phone", ICONS, TABS, new int[]{0, Phone.badge("phone"), 0}, tab, i -> {
            tab = i;
            list.top();
        });
    }

    private float people(List<String> all, float y) {
        if (all.isEmpty()) {
            return tab == 0 ? Kit.empty(Icon.STAR, "No favorites", "Open a friend and turn on Favorite.", y + 14) : Kit.empty(Icon.USERS, "No friends yet", "Add them in the Friends app.", y + 14);
        }
        Kit.Group g = new Kit.Group("contacts" + tab, y);
        for (String id : all) {
            g.person(id, People.name(id), People.status(id), People.here(id), () -> PhoneScreen.person(id), Icon.VIDEO, Style.GREEN, (Runnable) () -> call(List.of(id), true), Icon.PHONE, Style.GREEN, (Runnable) () -> call(List.of(id), false));
        }
        return g.end();
    }

    private float recents(float y) {
        List<Calls.Past> all = Store.get().calls;
        if (all.isEmpty()) return Kit.empty(Icon.PHONE, "No calls yet", "Your calls show up here.", y + 14);
        Kit.Group g = new Kit.Group("recents", y);
        for (Calls.Past p : List.copyOf(all)) row(g, p);
        y = g.end();
        Kit.Group end = new Kit.Group("recentsEnd", y);
        end.action("Clear the list", Style.RED, () -> PhoneScreen.sheet("Only this list is deleted.", Kit.sure("Clear the list", () -> {
            all.clear();
            Store.save();
        })));
        return end.end();
    }

    /** One call of the list; a click calls back. */
    static void row(Kit.Group g, Calls.Past p) {
        g.own(25, () -> call(p.with.isEmpty() ? List.of(p.u) : p.with, p.video), b -> {
            float a = b[0], y = b[1], right = b[2];
            People.avatar(p.u, a + 16, y + 12.5f, 8.5f);
            String at = Time.list(p.at), name = People.name(p.u) + (p.with.size() > 1 ? " +" + (p.with.size() - 1) : "");
            float tw = Gfx.measure(false, 5.5f, at);
            Gfx.text(true, Kit.TEXT, Gfx.clip(name, right - a - 42 - tw, true, Kit.TEXT), a + 30, y + 4.5f, p.missed ? Style.RED : Style.TEXT);
            (p.video ? Icon.VIDEO : Icon.PHONE).draw(a + 33.5f, y + 17, 6.5f, Style.MUTED);
            String what = p.missed ? "Missed" : p.seconds == 0 ? p.mine ? "No answer" : "Declined" : (p.mine ? "You called, " : "Called you, ") + Time.length(p.seconds);
            Kit.sub(Gfx.clip(what, right - a - 48, false, Kit.SUB), a + 39, y + 14, Style.MUTED);
            Gfx.text(false, 5.5f, at, right - 7 - tw, y + 5.5f, Style.MUTED);
        });
    }
}
