package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Gallery;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Chats with friends and groups. */
final class MessagesApp extends App {
    private enum View {LIST, CHAT, NEW, NAME, INFO, INVITE, PHOTO, PLACE, STICKER, SHARE}

    private static View view = View.LIST;
    private static String open;

    private final Scroll list = new Scroll(), chat = new Scroll().sticky(), other = new Scroll();
    private final TextField search = new TextField("Search", 30).icon(Icon.SEARCH).bare(), title = new TextField("Name of the group", 30).bare();
    private final TextField input = new TextField("Message", 500).bare().enter(this::send).typing(c -> typing());
    private final Picker picker = new Picker("Add friends in the Friends app first.");
    private List<String> members = List.of();
    private String inputOf = "";
    private boolean fresh;
    private long typed;
    private Chats.Msg answers, menu;
    private float menuY;
    /** How many of the newest messages are shown. */
    private int most = 60, count;
    /** The picture that is shown alone. */
    private Chats.Msg big;

    static void show(String id) {
        open = id;
        view = View.CHAT;
    }

    /** Sends a photo and shows the chat. */
    static void send(String id, Path photo) {
        PhoneScreen.app("messages");
        show(id);
        Phone.say("Sending the photo…", "");
        Pictures.pack(photo, jpeg -> {
            Chats.write(Chats.with(id), "", jpeg);
            Tone.SENT.play();
        }, () -> Phone.say("That did not work", "The photo cannot be read."));
    }

    /** What another app wants to send to somebody. */
    private static String parcel = "";

    /** Lets the player pick who gets this text. */
    static void send(String text) {
        PhoneScreen.app("messages");
        parcel = text;
        view = View.SHARE;
    }

    private void share() {
        float y = Kit.bar(y1, "Cancel", () -> view = View.LIST, "Send to");
        picker.draw(x1, y, x2, y2, Chats.targets(), 1, "", who -> {
            Chats.write(Chats.with(who.getFirst()), parcel, (Chats.Msg) null);
            Tone.SENT.play();
            show(who.getFirst());
        });
    }

    static boolean shows(Chats.Chat c) {
        return view == View.CHAT && c.id.equals(open);
    }

    @Override
    boolean back() {
        if (big != null) big = null;
        else if (menu != null) menu = null;
        else if (view == View.LIST) return false;
        else if (view == View.CHAT) close();
        else view = view == View.NEW || view == View.SHARE ? View.LIST : view == View.NAME ? View.NEW : view == View.INVITE ? View.INFO : View.CHAT;
        return true;
    }

    private void close() {
        keepDraft();
        view = View.LIST;
        open = null;
        answers = menu = null;
        big = null;
    }

    @Override
    void closed() {
        keepDraft();
        menu = null;
        big = null;
    }

    private Chats.Chat chat() {
        return open == null ? null : Chats.with(open);
    }

    private void keepDraft() {
        Chats.Chat c = Store.get().chats.get(inputOf);
        if (c != null && !c.draft.equals(input.get())) {
            c.draft = input.get();
            Store.save();
        }
    }

    @Override
    void draw() {
        if (Setup.needed(this)) return;
        if (view != View.LIST && view != View.NEW && view != View.NAME && view != View.SHARE && (open == null || !Store.get().chats.containsKey(open) && open.startsWith("g"))) {
            // the group is gone
            view = View.LIST;
            open = null;
        }
        switch (view) {
            case LIST -> list();
            case CHAT -> chatView();
            case NEW -> fresh();
            case NAME -> name();
            case INFO -> info();
            case INVITE -> invite();
            case PHOTO -> photos();
            case PLACE -> places();
            case STICKER -> stickers();
            case SHARE -> share();
        }
    }

    // ---------- all chats ----------

    private void list() {
        int start = list.begin(x1, y1, x2, y2);
        float y = Kit.title("Messages", start + 3);
        Kit.icon(Icon.PENCIL, x2 - 15, start + 11, 12, Style.TINT, () -> {
            view = View.NEW;
            picker.clear();
        });
        y = Setup.state(y);
        List<Chats.Chat> all = Chats.all();
        if (all.size() > 5 || !search.isEmpty()) y = Kit.field(search, y);
        if (all.isEmpty()) y = Kit.empty(Icon.CHAT, "No messages", "Click the pencil and write to a friend.", y + 14);
        else {
            Kit.Group g = new Kit.Group("chats", y);
            String look = search.trimmed().toLowerCase(java.util.Locale.ROOT);
            for (Chats.Chat c : all) if (c.title().toLowerCase(java.util.Locale.ROOT).contains(look)) row(g, c);
            y = g.end();
        }
        list.end(start, (int) y);
    }

    private void row(Kit.Group g, Chats.Chat c) {
        g.own(31, () -> show(c.id), b -> {
            float a = b[0], y = b[1], right = b[2];
            if (c.unread > 0) Gfx.circle(a + 5, y + 15.5f, 2.2f, c.muted ? Style.FAINT : Style.TINT);
            avatar(c, a + 20, y + 15.5f, 10);
            Chats.Msg m = c.last();
            String at = m == null ? "" : Time.list(m.at);
            float tw = Gfx.measure(false, 5.5f, at);
            Gfx.text(true, Kit.TEXT, Gfx.clip(c.title(), right - a - 46 - tw, true, Kit.TEXT), a + 35, y + 5, Style.TEXT);
            Gfx.text(false, 5.5f, at, right - 7 - tw, y + 6, Style.MUTED);
            String typist = c.typist(), text = typist != null ? People.name(typist) + " is typing…" : !c.draft.isEmpty() ? "Draft: " + c.draft : m == null ? "Say hello" : (m.mine() ? "You: " : c.group() ? People.name(m.u) + ": " : "") + Card.plain(m);
            List<String> lines = Gfx.lines(text, right - a - 48, Kit.SUB);
            for (int i = 0; i < Math.min(2, lines.size()); i++) Kit.sub(i == 1 && lines.size() > 2 ? Gfx.clip(lines.get(1) + "…", right - a - 48, false, Kit.SUB) : lines.get(i), a + 35, y + 14 + 7.5f * i, typist != null ? Style.TINT : Style.MUTED);
            if (c.muted) Icon.BELL.draw(right - 11, y + 22, 6.5f, Style.FAINT);
            Ui.hitRight(a, y, right, b[3], () -> options(c));
        });
    }

    private void options(Chats.Chat c) {
        PhoneScreen.sheet(c.title(), List.of(new Kit.Option(Icon.BELL, c.muted ? "Sound on" : "Sound off", () -> {
            c.muted = !c.muted;
            Store.save();
        }), new Kit.Option(Icon.TRASH, "Delete the messages", Style.RED, () -> Chats.delete(c))));
    }

    /** The face of a friend, or the first four of a group. */
    static void avatar(Chats.Chat c, float cx, float cy, float r) {
        if (!c.group()) {
            People.avatar(c.id, cx, cy, r);
            if (People.here(c.id)) {
                Gfx.circle(cx + r * 0.72f, cy + r * 0.72f, r * 0.34f, Style.CARD);
                Gfx.circle(cx + r * 0.72f, cy + r * 0.72f, r * 0.24f, Style.GREEN);
            }
            return;
        }
        Gfx.circle(cx, cy, r, Style.light ? 0xFFD5D5DB : 0xFF3A3A3F);
        List<String> some = new ArrayList<>(c.members);
        some.remove(People.me());
        int n = Math.min(4, some.size());
        for (int i = 0; i < n; i++) {
            float dx = n == 1 ? 0 : (i % 2 == 0 ? -1 : 1) * r * 0.4f, dy = n <= 2 ? 0 : (i < 2 ? -1 : 1) * r * 0.4f;
            People.avatar(some.get(i), cx + dx, cy + dy, r * (n == 1 ? 0.8f : 0.4f));
        }
    }

    // ---------- new chat or group ----------

    private void fresh() {
        float y = Kit.bar(y1, "Cancel", () -> view = View.LIST, "New message");
        picker.draw(x1, y, x2, y2, Chats.friends(), 15, picker.chosen.size() > 1 ? "Next" : "Write", who -> {
            if (who.size() == 1) show(who.getFirst());
            else {
                members = who;
                title.set("");
                title.enter(this::create);
                view = View.NAME;
                Ui.focus(title);
            }
        });
    }

    private void name() {
        float y = Kit.bar(y1, "Back", () -> view = View.NEW, "New group") + 10;
        y = Kit.field(title, y);
        Kit.Group g = new Kit.Group("newGroup", y);
        for (String id : members) g.person(id, People.name(id), People.status(id), People.here(id), null);
        y = g.end();
        Kit.big(y, "Create the group", this::create);
    }

    private void create() {
        Ui.focus(null);
        Chats.newGroup(title.isEmpty() ? "Group" : title.trimmed(), members);
        view = View.LIST;
    }

    // ---------- one chat ----------

    private void send() {
        Chats.Chat c = chat();
        if (c == null || input.trimmed().isEmpty() || !c.open()) return;
        Chats.write(c, input.get(), answers);
        input.set("");
        answers = null;
        typed = 0;
        Tone.SENT.play();
        chat.bottom();
    }

    private void typing() {
        Chats.Chat c = chat();
        long now = System.currentTimeMillis();
        if (c == null || now - typed < 3500 || !c.open()) return;
        typed = now;
        Chats.typing(c);
    }

    private void chatView() {
        Chats.Chat c = chat();
        if (!c.id.equals(inputOf)) {
            keepDraft();
            inputOf = c.id;
            input.set(c.draft);
            most = 60;
            count = -1;
            answers = menu = null;
            fresh = true;
        }
        // whoever opens a chat can write at once
        if (fresh && c.open()) Ui.focus(input);
        fresh = false;
        if (c.unread > 0 || c.last() != null && !c.last().id.equals(c.told)) Chats.seen(c);
        Phone.clear("messages", c.group() ? null : c.id);

        float bottom = y2 - 1, low = bottom - 22 - (answers != null ? 14 : 0);
        messages(c, y1 + 32, low);
        head(c);
        foot(c, low, bottom);
        if (menu != null) menu(c);
        if (big != null) big();
    }

    private void head(Chats.Chat c) {
        Gfx.fill(x1, y1 - PhoneScreen.BAR, x2, y1 + 32, Style.BAR);
        Gfx.fill(x1, y1 + 32 - Gfx.pixel(), x2, y1 + 32, Style.LINE);
        Kit.icon(Icon.BACK, x1 + 11, y1 + 12, 12, Style.TINT, this::close);
        int n = Chats.unread();
        if (n > 0) Kit.badge(x1 + 22, y1 + 12, n);
        avatar(c, cx(), y1 + 9.5f, 9.5f);
        String name = Gfx.clip(c.title(), w() - 60, false, 5.8f);
        Gfx.centered(false, 5.8f, name, cx() - 3, y1 + 21.5f, Style.TEXT);
        Icon.NEXT.draw(cx() + Gfx.measure(false, 5.8f, name) / 2 + 1, y1 + 24.7f, 5, Style.FAINT);
        Ui.hit(cx() - 34, y1 - 2, cx() + 34, y1 + 31, () -> {
            view = View.INFO;
            title.set(c.name == null ? "" : c.name);
        });
        if (!c.open()) return;
        List<String> who = new ArrayList<>(c.group() ? c.members : List.of(c.id));
        who.remove(People.me());
        if (who.size() > 7) return;
        Kit.icon(Icon.PHONE, x2 - 32, y1 + 12, 11, Style.TINT, () -> PhoneApp.call(who, false));
        Kit.icon(Icon.VIDEO, x2 - 13, y1 + 12, 12, Style.TINT, () -> PhoneApp.call(who, true));
    }

    private void foot(Chats.Chat c, float low, float bottom) {
        Gfx.fill(x1, low, x2, y2 + PhoneScreen.FOOT, Style.BAR);
        Gfx.fill(x1, low, x2, low + Gfx.pixel(), Style.LINE);
        if (!c.open()) {
            Gfx.centered(false, Kit.SUB, c.group() ? "You are not in this group anymore." : "You can write again when you are friends.", cx(), bottom - 13, Style.MUTED);
            return;
        }
        if (answers != null) {
            Icon.REPLY.draw(x1 + 13, low + 9, 8, Style.TINT);
            Kit.sub(Gfx.clip(answers.mine() ? "You: " + Card.plain(answers) : People.name(answers.u) + ": " + Card.plain(answers), w() - 44, false, Kit.SUB), x1 + 22, low + 6, Style.MUTED);
            Kit.icon(Icon.CLOSE, x2 - 13, low + 9, 7, Style.MUTED, () -> answers = null);
        }
        float y = bottom - 19.5f;
        Kit.icon(Icon.PLUS, x1 + 13, y + 8.5f, 11, Style.MUTED, () -> PhoneScreen.sheet("Send", List.of(new Kit.Option(Icon.IMAGE, "Photo", () -> view = View.PHOTO), new Kit.Option(Icon.CAMERA, "Take a photo", () -> CameraApp.photoFor(open)),
                new Kit.Option(Icon.PAW, "Sticker", () -> view = View.STICKER), new Kit.Option(Icon.PLACE, "Place", () -> view = View.PLACE))));
        boolean ready = !input.trimmed().isEmpty();
        float right = x2 - (ready ? 24 : 7);
        Gfx.round(x1 + 24, y, right, y + 17, 8.5f, Style.light ? 0xFFFFFFFF : 0xFF1C1C1E);
        Gfx.outline(x1 + 24, y, right, y + 17, 8.5f, Style.light ? 0xFFD0D0D6 : 0xFF3A3A3D);
        input.draw(x1 + 30, y - 0.5f, right - x1 - 32);
        if (ready) {
            Gfx.circle(x2 - 13, y + 8.5f, 8, Style.TINT);
            Icon.UP.draw(x2 - 13, y + 8.5f, 10, Style.on(Style.TINT));
            Ui.hit(x2 - 22, y, x2 - 4, y + 17, this::send);
        }
    }

    private static final class Look {
        String text;
        List<String> lines;
        float w;
    }

    private final Map<String, Look> looks = new HashMap<>();

    /** The lines of a message. Working them out again in every picture would be slow. */
    private Look look(Chats.Msg m, float room) {
        Look l = looks.get(m.id);
        if (l != null && l.text.equals(m.x)) return l;
        if (looks.size() > 500) looks.clear();
        l = new Look();
        l.text = m.x;
        l.lines = m.x.isEmpty() ? List.of() : Gfx.lines(m.x, room - 14, Kit.TEXT);
        for (String s : l.lines) l.w = Math.max(l.w, Gfx.measure(false, Kit.TEXT, s));
        looks.put(m.id, l);
        return l;
    }

    private void messages(Chats.Chat c, float top, float bottom) {
        int start = chat.begin(x1, top, x2, bottom);
        float y = start + 5, room = w() * 0.74f;
        int size = c.list.size(), from = Math.max(0, size - most);
        if (size != count) {
            // something new: jump there at the start, glide later
            if (count >= 0) chat.to(1e6f);
            else chat.jump();
            count = size;
        }
        if (from > 0) {
            Gfx.centered(false, Kit.SUB, "Show older messages", cx(), y + 1, Style.TINT);
            Ui.hit(cx() - 40, y - 3, cx() + 40, y + 10, () -> most += 60);
            y += 14;
        }
        if (size == 0) {
            avatar(c, cx(), y + 34, 18);
            Kit.centered(c.group() ? "This is the start of the group." : "Say hello to " + c.title() + ".", y + 60, w() - 40, Kit.SUB, Style.MUTED);
        }
        Chats.Msg lastMine = null;
        for (int i = size - 1; i >= 0 && lastMine == null; i--) if (c.list.get(i).mine()) lastMine = c.list.get(i);
        for (int i = from; i < size; i++) {
            Chats.Msg m = c.list.get(i), before = i > 0 ? c.list.get(i - 1) : null, next = i + 1 < size ? c.list.get(i + 1) : null;
            if (before == null || m.at - before.at > 3_600_000 || i == from) {
                Gfx.centered(false, 5.3f, Time.full(m.at), cx(), y + 3, Style.MUTED);
                y += 14;
            }
            boolean first = before == null || !before.u.equals(m.u) || m.at - before.at > 3_600_000, last = next == null || !next.u.equals(m.u) || next.at - m.at > 3_600_000;
            if (first && c.group() && !m.mine()) {
                Gfx.text(false, 5.3f, People.name(m.u), x1 + 25, y + 1, Style.MUTED);
                y += 8.5f;
            }
            y = message(c, m, y, room, last);
            if (m == lastMine && last || m.s == Chats.FAILED) {
                String s = switch (m.s) {
                    case Chats.FAILED -> "Not sent. Click to try again.";
                    case Chats.WAITS -> Line.on() ? "Sending…" : "Waits for the connection";
                    case Chats.SENT -> "Sent";
                    case Chats.THERE -> "Delivered";
                    default -> "Read";
                };
                Kit.right(false, 5.3f, s, x2 - 9, y, m.s == Chats.FAILED ? Style.RED : Style.MUTED);
                if (m.s == Chats.FAILED) Ui.hit(x2 - 90, y - 2, x2, y + 8, () -> Chats.again(c, m));
                y += 8;
            }
            y += last ? 5 : 1.5f;
        }
        String typist = c.typist();
        if (typist != null) {
            float a = x1 + (c.group() ? 24 : 8);
            if (c.group()) People.avatar(typist, x1 + 14, y + 8, 6);
            Gfx.round(a, y, a + 28, y + 15, 7.5f, Style.OTHER);
            for (int i = 0; i < 3; i++) Gfx.circle(a + 8 + 6 * i, y + 7.5f, 1.8f, Gfx.alpha(Style.MUTED, 0.45f + 0.55f * Math.max(0, (float) Math.sin(Anim.time() * 6 - i * 0.9f))));
            y += 20;
        }
        chat.end(start, (int) y + 3);
    }

    /** One bubble. Returns the y below it. */
    private float message(Chats.Chat c, Chats.Msg m, float y, float room, boolean last) {
        boolean mine = m.mine();
        Card.Info card = m.p ? null : Card.read(m.x);
        Look look = card != null ? null : look(m, room);
        float w, h;
        if (card != null && card.kind().equals("sticker")) {
            w = 46;
            h = 46;
        } else if (card != null) {
            w = room;
            h = card.kind().equals("place") ? 48 : 34;
        } else {
            float pw = m.p ? Math.min(room, 104) : 0;
            w = Math.max(pw, look.w + 14);
            h = (m.p ? pw / picture(m).ratio() : 0) + (look.lines.isEmpty() ? 0 : look.lines.size() * 9 + 7);
        }
        boolean faces = m.e != null && !m.e.isEmpty();
        if (faces) y += 6;
        Chats.Msg to = m.re == null ? null : c.find(m.re);
        float side = c.group() && !mine ? 24 : 8, a = mine ? x2 - 8 - w : x1 + side, b = a + w;
        if (to != null) {
            // the message it answers, small above it
            String s = Gfx.clip((to.mine() ? "You: " : People.name(to.u) + ": ") + Card.plain(to), room - 12, false, 5.5f);
            float sw = Gfx.measure(false, 5.5f, s) + 10, sa = mine ? b - sw : a;
            Gfx.outline(sa, y, sa + sw, y + 11, 5.5f, Style.FAINT);
            Gfx.text(false, 5.5f, s, sa + 5, y + 2.6f, Style.MUTED);
            y += 13;
        }
        float bottom = y + h;
        if (Ui.visible(y - 8, bottom)) {
            // a new message pops up
            float in = Anim.fresh("bubble" + m.id, m.id, 0.28f), k = System.currentTimeMillis() - m.at < 1500 ? Anim.back(in) : 1;
            Gfx.push();
            Gfx.zoom(0.6f + 0.4f * k, mine ? b : a, bottom);
            if (card != null) card(card, a, y, b, bottom, mine);
            else {
                int color = mine ? Style.TINT : Style.OTHER, ink = mine ? Style.on(Style.TINT) : Style.TEXT;
                if (!look.lines.isEmpty()) {
                    Gfx.round(a, y, b, bottom, 7.5f, color);
                    // the little tail of the last bubble
                    if (last) {
                        float e = mine ? b : a, d = mine ? 1 : -1;
                        Gfx.triangle(e - d * 7, bottom - 5, e - d * 7, bottom, e + d * 2.6f, bottom + 0.4f, color);
                    }
                }
                float ty = y;
                if (m.p) {
                    float ph = w / picture(m).ratio();
                    if (!picture(m).ready()) Gfx.round(a, y, b, y + ph, 7.5f, Style.OTHER);
                    picture(m).draw(a, y, b, y + ph, 7.5f, 0xFFFFFFFF);
                    if (picture(m).broken()) Icon.IMAGE.draw((a + b) / 2, y + ph / 2, 14, Style.FAINT);
                    Ui.hit(a, y, b, y + ph, () -> big = m);
                    ty += ph;
                }
                for (String line : look.lines) {
                    Kit.text(line, a + 7, ty + 4.2f, ink);
                    ty += 9;
                }
            }
            Gfx.pop();
            if (c.group() && !mine && last) People.avatar(m.u, x1 + 14, bottom - 7, 7);
            if (faces) reactions(m, mine ? a + 2 : b - 2, y - 2);
            float my = y;
            Ui.hitRight(a, y, b, bottom, () -> {
                menu = m;
                menuY = my;
            });
            if (!m.p && (card == null || card.kind().equals("sticker"))) Ui.hitSilent(a, y, b, bottom, () -> {
                menu = m;
                menuY = my;
            });
        }
        return bottom;
    }

    private static Pictures.Pic picture(Chats.Msg m) {
        return Pictures.file(m.picture());
    }

    private static void reactions(Chats.Msg m, float cx, float cy) {
        int n = m.e.size(), i = 0;
        for (Map.Entry<String, Integer> e : m.e.entrySet()) {
            if (i >= 4) break;
            float x = cx + (i - (Math.min(4, n) - 1) / 2f) * 8;
            boolean mine = e.getKey().equals(People.me());
            Gfx.circle(x, cy, 6, Style.BACK);
            Gfx.circle(x, cy, 5.2f, mine ? Style.TINT : Style.OTHER);
            Gfx.emoji(Chats.REACTIONS[Math.floorMod(e.getValue(), Chats.REACTIONS.length)], x, cy, 6, mine ? Style.on(Style.TINT) : Style.TEXT);
            i++;
        }
    }

    /** A place, a result or a sticker inside of a chat. */
    private void card(Card.Info i, float a, float y, float b, float bottom, boolean mine) {
        String[] p = i.parts();
        if (i.kind().equals("sticker")) {
            Thing buddy = Wardrobe.get(Wardrobe.Slot.BUDDY, p[1]);
            if (buddy != null) BuddyView.tile(buddy, (a + b) / 2, (y + bottom) / 2, 44, Ui.over(a, y, b, bottom) ? 1 : 0);
            else Icon.HELP.draw((a + b) / 2, (y + bottom) / 2, 20, Style.FAINT);
            return;
        }
        Gfx.round(a, y, b, bottom, 7.5f, mine ? Gfx.lerpColor(Style.TINT, 0xFF000000, 0.25f) : Style.OTHER);
        int ink = mine ? Style.on(Style.TINT) : Style.TEXT, soft = Gfx.alpha(ink, 0.7f);
        if (i.kind().equals("game")) {
            AppIcon.draw(p[1], a + 17, (y + bottom) / 2, 23);
            Kit.bold(Gfx.clip(p[2], b - a - 38, true, Kit.TEXT), a + 34, y + 8, ink);
            Kit.sub(Gfx.clip(p[3], b - a - 38, false, Kit.SUB), a + 34, y + 18, soft);
            Ui.hit(a, y, b, bottom, () -> GamesApp.start(p[1]));
            return;
        }
        FroschConfig.Place at = Card.place(i);
        if (at == null) return;
        Gfx.circle(a + 14, y + 13, 7.5f, 0xFF000000 | at.color);
        Icon.PLACE.draw(a + 14, y + 13, 9, 0xFFFFFFFF);
        Kit.bold(Gfx.clip(at.name, b - a - 32, true, Kit.TEXT), a + 26, y + 6, ink);
        Kit.sub(at.x + " " + at.y + " " + at.z, a + 26, y + 15, soft);
        float by = bottom - 19;
        Gfx.round(a + 5, by, b - 5, bottom - 5, 5, Gfx.alpha(ink, Ui.over(a + 5, by, b - 5, bottom - 5) ? 0.25f : 0.14f));
        Gfx.centered(true, Kit.SUB, "Save in my places", (a + b) / 2, by + 3.8f, ink);
        Ui.hit(a + 5, by, b - 5, bottom - 5, () -> {
            at.world = Session.world();
            at.time = System.currentTimeMillis();
            FroschConfig.get().places.add(at);
            FroschConfig.save();
            Phone.say("Saved", at.name + " is in your places.");
        });
    }

    // ---------- what can be done with a message ----------

    private void menu(Chats.Chat c) {
        Chats.Msg m = menu;
        if (!c.list.contains(m)) {
            menu = null;
            return;
        }
        float in = Anim.out(Anim.fresh("messageMenu", m, 0.16f));
        Gfx.round(x1, y1 - PhoneScreen.BAR, x2, y2 + PhoneScreen.FOOT, 14, Gfx.alpha(0xFF000000, 0.55f * in));
        Ui.hitSilent(x1, y1 - PhoneScreen.BAR, x2, y2 + PhoneScreen.FOOT, () -> menu = null);
        List<Kit.Option> all = new ArrayList<>();
        if (c.open()) all.add(new Kit.Option(Icon.REPLY, "Reply", () -> {
            answers = m;
            Ui.focus(input);
        }));
        if (!m.x.isEmpty() && Card.read(m.x) == null) all.add(new Kit.Option(Icon.COPY, "Copy", () -> Ui.copy(m.x)));
        if (m.mine() && m.s <= Chats.WAITS) all.add(new Kit.Option(Icon.REFRESH, "Send again", () -> Chats.again(c, m)));
        all.add(new Kit.Option(Icon.TRASH, "Delete here", Style.RED, () -> {
            c.list.remove(m);
            if (m.p) m.picture().toFile().delete();
            Store.save();
        }));
        float h = 20 + all.size() * 18, y = Math.max(y1 + 40, Math.min(y2 - h - 30, menuY - 10)), bw = 96, a = m.mine() ? x2 - 8 - bw : x1 + 8;
        if (c.open()) {
            float rw = Chats.REACTIONS.length * 17 + 6, ra = m.mine() ? x2 - 8 - rw : x1 + 8;
            Gfx.pill(ra, y, ra + rw, y + 18, Style.light ? 0xFFFFFFFF : 0xFF2C2C30);
            for (int i = 0; i < Chats.REACTIONS.length; i++) {
                int face = i;
                float cx = ra + 11.5f + i * 17, pop = Anim.back(Anim.wave(in, i));
                boolean over = Ui.over(cx - 8, y, cx + 8, y + 18), on = m.e != null && Integer.valueOf(i).equals(m.e.get(People.me()));
                if (on) Gfx.circle(cx, y + 9, 7.5f, Style.TINT);
                Gfx.push();
                Gfx.zoom(pop * (over ? 1.25f : 1), cx, y + 9);
                Gfx.emoji(Chats.REACTIONS[i], cx, y + 9, 9, on ? Style.on(Style.TINT) : Style.TEXT);
                Gfx.pop();
                Ui.hit(cx - 8, y, cx + 8, y + 18, () -> {
                    menu = null;
                    Chats.react(c, m, face);
                });
            }
        }
        y += 22;
        Gfx.round(a, y, a + bw, y + all.size() * 18, 8, Style.light ? 0xFFF7F7F9 : 0xFF2C2C30);
        for (Kit.Option o : all) {
            boolean over = Ui.over(a, y, a + bw, y + 18);
            if (over) Gfx.fill(a + 1, y + 1, a + bw - 1, y + 17, Gfx.alpha(Style.PRESSED, 0.5f));
            int color = o.color() == 0 ? Style.TEXT : o.color();
            Kit.text(o.label(), a + 9, y + 5.4f, color);
            o.icon().draw(a + bw - 13, y + 9, 9, color);
            Ui.hit(a, y, a + bw, y + 18, () -> {
                menu = null;
                o.action().run();
            });
            y += 18;
        }
    }

    private void big() {
        Chats.Msg m = big;
        Gfx.round(x1, y1 - PhoneScreen.BAR, x2, y2 + PhoneScreen.FOOT, 14, 0xFF000000);
        Pictures.Pic p = picture(m);
        float w = w(), h = Math.min(y2 - y1 - 40, w / p.ratio());
        w = Math.min(w, h * p.ratio());
        p.draw(cx() - w / 2, (y1 + y2 - h) / 2, cx() + w / 2, (y1 + y2 + h) / 2, 0, 0xFFFFFFFF);
        Ui.hitSilent(x1, y1, x2, y2, () -> big = null);
        Kit.icon(Icon.CLOSE, x2 - 13, y1 + 9, 11, 0xFFFFFFFF, () -> big = null);
        Gfx.centered(false, Kit.SUB, (m.mine() ? "You" : People.name(m.u)) + ", " + Time.full(m.at), cx(), y2 - 10, 0xB0FFFFFF);
    }

    // ---------- about a chat ----------

    private void info() {
        Chats.Chat c = chat();
        float top = Kit.bar(y1, "Back", () -> view = View.CHAT, "Info");
        if (!c.group()) {
            PhoneScreen.person(c.id);
            view = View.CHAT;
            return;
        }
        int start = other.begin(x1, top, x2, y2);
        float y = start + 10;
        avatar(c, cx(), y + 20, 20);
        y += 47;
        Kit.Group g = new Kit.Group("groupName", y);
        title.enter(() -> {
            if (!title.isEmpty()) Chats.rename(c, title.trimmed());
            Ui.focus(null);
        });
        g.field(title);
        if (!title.trimmed().equals(c.name == null ? "" : c.name) && !title.isEmpty()) g.action("Save the name", Style.TINT, () -> Chats.rename(c, title.trimmed()));
        y = g.end();
        y = Kit.heading(c.members.size() + " people", y);
        g = new Kit.Group("groupPeople", y);
        for (String id : c.members) g.person(id, People.name(id), id.equals(People.me()) ? "You" : People.status(id), People.here(id), id.equals(People.me()) ? null : () -> PhoneScreen.person(id));
        if (c.open() && c.members.size() < 16) g.action("Add friends", Style.TINT, () -> {
            view = View.INVITE;
            picker.clear();
        });
        y = g.end();
        g = new Kit.Group("groupEnd", y);
        g.toggle(Icon.BELL, Style.RED, "Notifications", !c.muted, v -> {
            c.muted = !v;
            Store.save();
        });
        g.action(c.open() ? "Leave the group" : "Delete the group", Style.RED, () -> PhoneScreen.sheet(c.title(), Kit.sure(c.open() ? "Leave the group" : "Delete the group", () -> {
            Chats.leave(c);
            close();
        })));
        other.end(start, (int) g.end());
    }

    private void invite() {
        Chats.Chat c = chat();
        float y = Kit.bar(y1, "Back", () -> view = View.INFO, "Add friends");
        List<String> from = Chats.friends();
        from.removeAll(c.members);
        picker.draw(x1, y, x2, y2, from, Math.max(1, 16 - c.members.size()), "Add", who -> {
            for (String id : who) Chats.invite(c, id);
            view = View.INFO;
        });
    }

    // ---------- what can be sent ----------

    private void photos() {
        float top = Kit.bar(y1, "Back", () -> view = View.CHAT, "Photos");
        List<Gallery.Shot> all = Gallery.list(0);
        if (all.isEmpty()) {
            Kit.empty(Icon.IMAGE, "No screenshots", "Take one with F2 or with the Camera app.", top + 14);
            return;
        }
        int start = other.begin(x1, top, x2, y2);
        float y = PhotosApp.grid(all, x1 + 3, start + 3, x2 - 3, s -> send(open, s.file()));
        other.end(start, (int) y);
    }

    private void places() {
        float top = Kit.bar(y1, "Back", () -> view = View.CHAT, "Send a place");
        int start = other.begin(x1, top, x2, y2);
        float y = start + 8;
        Kit.Group g = new Kit.Group("sendHere", y);
        var p = mc().player;
        if (p != null) g.link(Icon.PLACE, Style.BLUE, "Where I am now", p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ(), () -> {
            FroschConfig.Place here = new FroschConfig.Place();
            here.name = mc().getUser().getName();
            here.x = p.getBlockX();
            here.y = p.getBlockY();
            here.z = p.getBlockZ();
            here.dimension = Session.dimension();
            here.color = Style.BLUE & 0xFFFFFF;
            place(here);
        });
        y = g.end();
        List<FroschConfig.Place> all = Places.here();
        if (!all.isEmpty()) {
            y = Kit.heading("My places", y);
            g = new Kit.Group("sendPlaces", y);
            for (FroschConfig.Place at : all) g.link(Icon.PLACE, 0xFF000000 | at.color, at.name, at.x + " " + at.z, () -> place(at));
            y = g.end();
        }
        other.end(start, (int) y);
    }

    private void place(FroschConfig.Place at) {
        view = View.CHAT;
        Chats.write(chat(), Card.place(at), (Chats.Msg) null);
        Tone.SENT.play();
    }

    private void stickers() {
        float top = Kit.bar(y1, "Back", () -> view = View.CHAT, "Stickers");
        List<Thing> all = Wardrobe.all(Wardrobe.Slot.BUDDY);
        int start = other.begin(x1, top, x2, y2);
        float cell = (w() - 12) / 4, y = start + 6;
        for (int i = 0; i < all.size(); i++) {
            Thing t = all.get(i);
            float cx = x1 + 6 + cell * (i % 4 + 0.5f), cy = y + cell * (i / 4 + 0.5f), r = cell / 2 - 1.5f;
            if (!Ui.visible(cy - r, cy + r)) continue;
            boolean over = Ui.over(cx - r, cy - r, cx + r, cy + r);
            if (over) Gfx.round(cx - r, cy - r, cx + r, cy + r, 7, Style.PRESSED);
            BuddyView.tile(t, cx, cy, cell * 0.86f, over ? 1 : 0);
            Ui.hit(cx - r, cy - r, cx + r, cy + r, () -> {
                view = View.CHAT;
                Chats.write(chat(), "[[sticker;" + t.id() + "]]", (Chats.Msg) null);
                Tone.SENT.play();
            });
        }
        other.end(start, (int) (y + (all.size() + 3) / 4 * cell + 6));
    }
}
