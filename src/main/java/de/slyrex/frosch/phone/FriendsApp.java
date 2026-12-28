package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayList;
import java.util.List;

/** Everybody you know: add friends by their name, answer questions, and see one person alone. */
final class FriendsApp extends App {
    /** The person whose page is open, or null. */
    private static String person;

    private final Scroll list = new Scroll(), page = new Scroll();
    private final TextField name = new TextField("Minecraft name", 16).icon(Icon.USER_PLUS).bare().enter(this::add);
    private String said = "";
    private boolean bad, blocked;

    static void show(String id) {
        person = id;
    }

    @Override
    boolean back() {
        if (person == null && !blocked) return false;
        person = null;
        blocked = false;
        return true;
    }

    private void add() {
        String n = name.trimmed();
        if (n.isEmpty()) return;
        say("Looking for " + n + "…", false);
        People.find(n, id -> {
            People.Bond b = People.bond(id);
            if (id.equals(People.me())) say("That is you.", true);
            else if (b == People.Bond.FRIEND) say(People.name(id) + " is your friend already.", false);
            else if (b == People.Bond.ASKED) say("You asked " + People.name(id) + " already.", false);
            else {
                People.ask(id);
                name.clear();
                say(b == People.Bond.ASKS ? People.name(id) + " is your friend now." : "You asked " + People.name(id) + ". They need the Frosch Mod to answer.", false);
            }
        }, why -> say(why, true));
    }

    private void say(String s, boolean bad) {
        said = s;
        this.bad = bad;
    }

    @Override
    void draw() {
        if (Setup.needed(this)) return;
        if (person != null) {
            person(person);
            return;
        }
        if (blocked) {
            blocked();
            return;
        }
        int start = list.begin(x1, y1, x2, y2);
        float y = Kit.title("Friends", start + 3);
        y = Setup.state(y);
        y = Kit.field(name, y);
        if (!said.isEmpty()) {
            for (String line : Gfx.lines(said, w() - 30, Kit.SUB)) {
                Kit.sub(line, x1 + Kit.PAD + 6, y - 3, bad ? Style.RED : Style.MUTED);
                y += 8;
            }
            y += 2;
        }
        List<People.Friend> asks = People.all(People.Bond.ASKS), asked = People.all(People.Bond.ASKED), friends = People.all(People.Bond.FRIEND);
        if (!asks.isEmpty()) {
            y = Kit.heading("They ask you", y);
            Kit.Group g = new Kit.Group("asks", y);
            for (People.Friend f : asks) {
                g.person(f.id, People.name(f.id), "New friend?", false, () -> person = f.id, Icon.CHECK, Style.GREEN, (Runnable) () -> People.accept(f.id), Icon.CLOSE, Style.RED, (Runnable) () -> People.remove(f.id));
            }
            y = g.end();
        }
        if (!friends.isEmpty()) {
            y = Kit.heading(friends.size() == 1 ? "1 friend" : friends.size() + " friends", y);
            Kit.Group g = new Kit.Group("friends", y);
            for (People.Friend f : friends) {
                g.person(f.id, People.name(f.id), People.status(f.id), People.here(f.id), () -> person = f.id, Icon.CHAT, Style.TINT, (Runnable) () -> PhoneScreen.chat(f.id), Icon.PHONE, Style.GREEN, (Runnable) () -> PhoneApp.call(List.of(f.id), false));
            }
            y = g.end();
        } else if (asks.isEmpty()) y = Kit.empty(Icon.USERS, "No friends yet", "Type the Minecraft name of a friend above. They need the Frosch Mod too.", y + 2);
        if (!asked.isEmpty()) {
            y = Kit.heading("You asked", y);
            Kit.Group g = new Kit.Group("asked", y);
            for (People.Friend f : asked) g.person(f.id, People.name(f.id), "No answer yet", false, null, Icon.CLOSE, Style.FAINT, (Runnable) () -> People.remove(f.id));
            y = g.end();
        }
        Kit.Group g = new Kit.Group("friendsMore", y);
        int n = People.all(People.Bond.BLOCKED).size();
        g.link(Icon.SHIELD, Style.GRAY, "Blocked", String.valueOf(n), () -> blocked = true);
        g.link(Icon.COPY, Style.BLUE, "Copy my name", mc().getUser().getName(), () -> Ui.copy(mc().getUser().getName()));
        list.end(start, (int) g.end());
    }

    private void blocked() {
        float y = Kit.bar(y1, "Friends", () -> blocked = false, "Blocked") + 8;
        List<People.Friend> all = People.all(People.Bond.BLOCKED);
        if (all.isEmpty()) {
            Kit.empty(Icon.SHIELD, "Nobody", "People you block cannot call you, write to you or ask you to be friends.", y);
            return;
        }
        Kit.Group g = new Kit.Group("blocked", y);
        for (People.Friend f : all) g.person(f.id, People.name(f.id), "Cannot reach you", false, null, Icon.CLOSE, Style.RED, (Runnable) () -> People.unblock(f.id));
        g.end();
    }

    private void person(String id) {
        float top = Kit.bar(y1, "Friends", () -> person = null, null);
        int start = page.begin(x1, top, x2, y2);
        float y = start + 10;
        People.avatar(id, cx(), y + 25, 25);
        y += 57;
        Gfx.centered(true, 12, Gfx.clip(People.name(id), w() - 14, true, 12), cx(), y, Style.TEXT);
        People.Bond bond = People.bond(id);
        String state = bond == People.Bond.FRIEND ? People.status(id) : bond == People.Bond.ASKS ? "Wants to be your friend" : bond == People.Bond.ASKED ? "Has not answered yet" : bond == People.Bond.BLOCKED ? "Blocked" : "Not your friend";
        Gfx.centered(false, 6, state, cx(), y + 15, People.here(id) ? Style.GREEN : Style.MUTED);
        y += 29;
        if (bond == People.Bond.FRIEND) {
            Object[][] all = {{Icon.CHAT, "Message", (Runnable) () -> PhoneScreen.chat(id)}, {Icon.PHONE, "Call", (Runnable) () -> PhoneApp.call(List.of(id), false)},
                    {Icon.VIDEO, "FrogTime", (Runnable) () -> PhoneApp.call(List.of(id), true)}, {Icon.GAMEPAD, "Play", (Runnable) () -> GamesApp.with(id)}};
            float gap = 4, bw = (w() - 2 * Kit.PAD - 3 * gap) / 4;
            for (int i = 0; i < 4; i++) {
                float bx = x1 + Kit.PAD + i * (bw + gap);
                boolean over = Ui.over(bx, y, bx + bw, y + 27);
                Gfx.round(bx, y, bx + bw, y + 27, 7, over ? Style.PRESSED : Style.CARD);
                ((Icon) all[i][0]).draw(bx + bw / 2, y + 10, 11, Style.TINT);
                Gfx.centered(false, 5, (String) all[i][1], bx + bw / 2, y + 18.5f, Style.TINT);
                Ui.hit(bx, y, bx + bw, y + 27, (Runnable) all[i][2]);
            }
            y += 36;
        }
        Kit.Group g = new Kit.Group("person", y);
        List<String> favorites = Store.get().favorites;
        switch (bond) {
            case FRIEND -> {
                boolean on = favorites.contains(id);
                g.toggle(Icon.STAR_ON, Style.YELLOW, "Favorite", on, v -> {
                    if (v) favorites.add(id);
                    else favorites.remove(id);
                    Store.save();
                });
                Chats.Chat c = Chats.with(id);
                g.toggle(Icon.BELL, Style.RED, "Notifications", !c.muted, v -> {
                    c.muted = !v;
                    Store.save();
                });
                Integer loud = FroschConfig.get().phone.loudness.get(id);
                g.slider(Icon.SPEAKER, "Volume in calls", loud == null ? 100 : loud, 0, 200, "%", v -> {
                    if (v == 100) FroschConfig.get().phone.loudness.remove(id);
                    else FroschConfig.get().phone.loudness.put(id, v);
                });
                y = g.end();
                g = new Kit.Group("personEnd", y);
                g.action("Remove friend", Style.RED, () -> PhoneScreen.sheet("Remove " + People.name(id) + "?", Kit.sure("Remove friend", () -> People.remove(id))));
                g.action("Block", Style.RED, () -> PhoneScreen.sheet("They cannot reach you anymore.", Kit.sure("Block " + People.name(id), () -> People.block(id))));
            }
            case ASKS -> {
                g.action("Accept", Style.GREEN, () -> People.accept(id));
                g.action("No, thanks", Style.RED, () -> People.remove(id));
                g.action("Block", Style.RED, () -> People.block(id));
            }
            case ASKED -> g.action("Take the question back", Style.RED, () -> People.remove(id));
            case BLOCKED -> g.action("Unblock", Style.TINT, () -> People.unblock(id));
            default -> g.action("Ask to be friends", Style.TINT, () -> People.ask(id));
        }
        page.end(start, (int) g.end());
    }

    static List<String> favorites() {
        List<String> out = new ArrayList<>(Store.get().favorites);
        out.removeIf(id -> People.bond(id) != People.Bond.FRIEND);
        return out;
    }
}
