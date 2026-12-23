package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.PrivateChats;
import de.slyrex.frosch.feature.PrivateChats.Conversation;
import de.slyrex.frosch.feature.PrivateChats.Msg;
import de.slyrex.frosch.feature.Reputation;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Heads;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Private messages as their own chats. An answer is only sent with Enter or the send button. */
public class MessagesPage extends Page {
    private static final ZoneId HERE = ZoneId.systemDefault();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(HERE);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH);
    private static String selected = "";
    private final TextField write = new TextField("Write a message", 200).enter(this::send);
    private final TextField name = new TextField("New chat", 16).enter(this::start).only(c -> c < 128 && (Character.isLetterOrDigit(c) || c == '_'));
    private final Scroll people = new Scroll(), lines = new Scroll();
    private final TeachMessage teach = new TeachMessage();
    private int count = -1;
    private boolean teaching;

    /** The page opens with the chat that got the last message. */
    public static void newest() {
        selected = "";
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    private void send() {
        Conversation conv = PrivateChats.get(selected);
        if (conv == null || write.isEmpty()) return;
        PrivateChats.send(conv.name, write.get());
        write.clear();
        Ui.focus(write);
    }

    private void start() {
        List<String> online = name.isEmpty() ? List.of() : Heads.matching(name.trimmed(), 1);
        String who = online.isEmpty() ? name.trimmed() : online.get(0);
        if (!Reputation.validName(who)) return;
        PrivateChats.start(who);
        open(who);
    }

    private void open(String who) {
        selected = who.toLowerCase(Locale.ROOT);
        name.clear();
        count = -1;
        teaching = false;
        Ui.focus(write);
    }

    @Override
    public int render(int y) {
        int listW = w() >= 480 ? 144 : 112;
        List<Conversation> all = PrivateChats.all();
        if (PrivateChats.get(selected) == null) selected = all.isEmpty() ? "" : all.get(0).name.toLowerCase(Locale.ROOT);

        Ui.card(x1, y, x1 + listW, bottom);
        name.draw(x1 + 5, y + 5, listW - 10);
        int start = people.begin(x1 + 4, y + 28, x1 + listW - 6, bottom - 22), py = start;
        List<String> found = name.isEmpty() ? List.of() : Heads.matching(name.trimmed(), 12);
        for (String n : found) py = person(n, null, py, listW);
        if (found.isEmpty()) for (Conversation c : all) py = person(c.name, c, py, listW);
        people.end(start, py);
        missing(x1 + 5, bottom - 19, listW - 10);

        int x = x1 + listW + 8;
        if (teaching) {
            teach.draw(x, y, x2, bottom, () -> teaching = false);
            return bottom;
        }
        Conversation conv = PrivateChats.get(selected);
        if (conv == null) {
            Ui.card(x, y, x2, bottom);
            float cx = (x + x2) / 2f, cy = (y + bottom) / 2f;
            Icon.CHAT.draw(cx, cy - 16, 20, Gfx.DIM);
            Gfx.boldCentered("No messages yet", cx, cy, Gfx.TEXT);
            Gfx.smallCentered("What you send with /msg and what others write to you shows up here", cx, cy + 13, Gfx.MUTED);
            return bottom;
        }
        PrivateChats.read(conv);
        chat(conv, x, y);
        write.draw(x, bottom - 18, x2 - x - 24);
        Ui.primary(x2 - 20, bottom - 18, 20, 18, Icon.SEND, "", this::send);
        return bottom;
    }

    /** Some servers write private messages in a way nobody can guess. Then the player shows it once. */
    private void missing(int x, int y, int w) {
        float a = Anim.on(Anim.id("missing"), Ui.over(x, y, x + w, y + 14) || teaching);
        Gfx.smallCentered("Message missing?", x + w / 2f, y + 4, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        Ui.tip(x, y, x + w, y + 14, "If this server writes private messages in its own way, show the mod once how they look");
        Ui.hit(x, y, x + w, y + 14, () -> {
            teaching = !teaching;
            teach.start();
        });
    }

    private int person(String n, Conversation conv, int y, int listW) {
        boolean on = conv != null && !teaching && n.equalsIgnoreCase(selected);
        float r = x1 + listW - 8, a = Anim.on(Anim.id("person" + n), Ui.over(x1 + 4, y, r, y + 26)), lit = Anim.to(Anim.id("personOn" + n), on ? 1 : 0, 16);
        Gfx.round(x1 + 4, y, r, y + 26, 6, Gfx.lerpColor(Gfx.alpha(Gfx.CARD_HOVER, a), Gfx.ACCENT_BG, lit));
        Heads.draw(n, x1 + 9, y + 5, 16);
        if (Heads.online(n)) {
            Gfx.circle(x1 + 24.5f, y + 20.5f, 3, Gfx.PANEL);
            Gfx.circle(x1 + 24.5f, y + 20.5f, 2, 0xFF4ADE80);
        }
        float tx = x1 + 31, room = r - tx - (conv != null && conv.unread > 0 ? 20 : 4);
        Gfx.text(on, Gfx.BODY, Gfx.clip(n, room, on, Gfx.BODY), tx, y + 4, Gfx.TEXT);
        Msg newest = conv == null || conv.messages.isEmpty() ? null : conv.messages.get(conv.messages.size() - 1);
        String last = conv == null ? "Write a message" : newest == null ? "" : FroschConfig.get().streamerMode ? "hidden" : (newest.out ? "You: " : "") + newest.text;
        Gfx.small(Gfx.clipSmall(last, room), tx, y + 15, newest != null && newest.refused != null ? Gfx.RED : Gfx.DIM);
        if (conv != null && conv.unread > 0) {
            String c = String.valueOf(conv.unread);
            float w = Gfx.smallBoldWidth(c) + 7;
            Gfx.pill(r - w - 4, y + 7, r - 4, y + 18, Gfx.ACCENT);
            Gfx.centered(true, Gfx.SMALL, c, r - 4 - w / 2, y + 9.5f, Gfx.ON_ACCENT);
        }
        Ui.hit(x1 + 4, y, r, y + 26, () -> {
            if (conv == null) PrivateChats.start(n);
            open(n);
        });
        return y + 28;
    }

    private void delete(Conversation conv) {
        PrivateChats.delete(conv);
        selected = "";
        count = -1;
    }

    private void chat(Conversation conv, int x, int y) {
        int b = bottom - 24;
        Ui.card(x, y, x2, b);
        Heads.draw(conv.name, x + 7, y + 5, 14);
        Gfx.bold(conv.name, x + 27, y + 8, Gfx.TEXT);
        Ui.iconButton(x2 - 22, y + 3, 18, Icon.SHIELD, "Votes for this player", () -> s.open(ScamPage.look(conv.name)));
        Ui.deleteButton(x2 - 42, y + 3, conv, "Delete this chat", () -> delete(conv));
        Ui.iconButton(x2 - 62, y + 3, 18, Icon.SLIDERS, "Sound, second window and more", () -> s.open(Module.CHAT));
        Gfx.rule(x + 1, x2 - 1, y + 24, Gfx.STROKE_SOFT);

        int start = lines.begin(x + 4, y + 25, x2 - 6, b - 2), ly = start + 4;
        float in = Anim.out(Anim.fresh("chatWith", conv.name, 0.22f)), old = Gfx.fade(in);
        Gfx.push();
        Gfx.move(0, (1 - in) * 8);
        float max = (x2 - x) * 0.68f;
        boolean hide = FroschConfig.get().streamerMode;
        LocalDate day = null, today = LocalDate.now();
        for (Msg m : conv.messages) {
            LocalDate d = Instant.ofEpochMilli(m.time).atZone(HERE).toLocalDate();
            if (!d.equals(day)) {
                day = d;
                String title = d.equals(today) ? "Today" : d.equals(today.minusDays(1)) ? "Yesterday" : DAY.format(d);
                Gfx.smallCentered(title, (x + x2) / 2f, ly + 1, Gfx.DIM);
                ly += 13;
            }
            List<String> text = Gfx.lines(hide ? "hidden" : m.text, max - 14, Gfx.BODY);
            float bw = 0;
            for (String l : text) bw = Math.max(bw, Gfx.width(l));
            bw += 14;
            int bh = text.size() * 11 + 6;
            float bx = m.out ? x2 - 12 - bw : x + 8;
            boolean failed = m.refused != null;
            if (Ui.visible(ly, ly + bh)) {
                Gfx.round(bx, ly, bx + bw, ly + bh, 7, failed ? Gfx.alpha(Gfx.RED, 0.22f) : m.out ? Gfx.ACCENT : 0x2EFFFFFF);
                for (int i = 0; i < text.size(); i++) Gfx.text(text.get(i), bx + 7, ly + 4 + i * 11, m.out && !failed ? Gfx.ON_ACCENT : Gfx.TEXT);
                String t = failed ? "Not sent" : TIME.format(Instant.ofEpochMilli(m.time));
                if (m.out) Gfx.smallRight(t, bx - 5, ly + bh - 9, failed ? Gfx.RED : Gfx.DIM);
                else Gfx.small(t, bx + bw + 5, ly + bh - 9, Gfx.DIM);
                if (failed) Ui.tip(bx - 45, ly, bx + bw, ly + bh, "The server says: " + m.refused);
                Ui.hitRight(bx, ly, bx + bw, ly + bh, () -> Ui.copy(m.text));
            }
            ly += bh + 4;
        }
        if (conv.messages.isEmpty()) Gfx.smallCentered("Say hello to " + conv.name, (x + x2) / 2f, y + 46, Gfx.DIM);
        Gfx.pop();
        Gfx.unfade(old);
        lines.end(start, ly);
        // new messages move the chat to its end
        if (count != conv.messages.size()) {
            count = conv.messages.size();
            lines.bottom();
        }
    }
}
