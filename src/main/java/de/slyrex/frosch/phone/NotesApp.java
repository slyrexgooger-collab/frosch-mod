package de.slyrex.frosch.phone;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;

/** Notes with as many lines as the player likes. The first line is the title. */
final class NotesApp extends App {
    private static final int MOST = 8000;
    private static final float LINE = 10.5f;

    private final Scroll list = new Scroll(), page = new Scroll();
    private Store.Note open;
    private int cursor;
    private boolean follow;
    /** Where each line on the glass starts in the text. */
    private final List<int[]> lines = new ArrayList<>();
    private String laid;
    private float laidWidth;

    @Override
    boolean back() {
        if (open == null) return false;
        leave();
        return true;
    }

    @Override
    void closed() {
        leave();
    }

    private void leave() {
        if (open != null && open.text.isBlank()) Store.get().notes.remove(open);
        if (open != null) Store.save();
        open = null;
    }

    @Override
    boolean wantsKeys() {
        return open != null;
    }

    private void open(Store.Note n) {
        open = n;
        cursor = n.text.length();
        laid = null;
        follow = true;
        page.top();
    }

    @Override
    void draw() {
        if (open != null) {
            note();
            return;
        }
        List<Store.Note> all = Store.get().notes;
        int start = list.begin(x1, y1, x2, y2);
        float y = Kit.title("Notes", start + 3);
        Kit.icon(Icon.PENCIL, x2 - 15, start + 11, 12, Style.YELLOW, () -> {
            Store.Note n = new Store.Note();
            n.at = System.currentTimeMillis();
            all.addFirst(n);
            open(n);
        });
        if (all.isEmpty()) y = Kit.empty(Icon.NOTE, "No notes", "Click the pencil and write something down.", y + 14);
        else {
            Kit.Group g = new Kit.Group("notes", y);
            for (Store.Note n : List.copyOf(all)) g.own(26, () -> open(n), b -> {
                String[] t = n.text.strip().split("\n", 2);
                String more = t.length > 1 ? t[1].strip().replace('\n', ' ') : "No more text";
                Kit.bold(Gfx.clip(t[0].isEmpty() ? "New note" : t[0], b[2] - b[0] - 16, true, Kit.TEXT), b[0] + 8, b[1] + 4.5f, Style.TEXT);
                Kit.sub(Gfx.clip(Time.list(n.at) + "  " + more, b[2] - b[0] - 16, false, Kit.SUB), b[0] + 8, b[1] + 14.5f, Style.MUTED);
                Ui.hitRight(b[0], b[1], b[2], b[3], () -> PhoneScreen.sheet(t[0], Kit.sure("Delete the note", () -> {
                    all.remove(n);
                    Store.save();
                })));
            });
            y = g.end();
        }
        list.end(start, (int) y);
    }

    // ---------- one note ----------

    private void lay(float w) {
        if (open.text.equals(laid) && w == laidWidth) return;
        laid = open.text;
        laidWidth = w;
        lines.clear();
        int from = 0, space = -1;
        for (int i = 0; i <= laid.length(); i++) {
            if (i == laid.length() || laid.charAt(i) == '\n') {
                lines.add(new int[]{from, i});
                from = i + 1;
                space = -1;
                continue;
            }
            if (laid.charAt(i) == ' ') space = i;
            if (i <= from || Gfx.measure(lines.isEmpty(), Kit.TEXT, laid.substring(from, i + 1)) <= w) continue;
            // the line is full: goes on after the last space, or in the middle of a long word
            int cut = space > from ? space + 1 : i;
            lines.add(new int[]{from, cut});
            from = cut;
            space = -1;
        }
    }

    private int line(int at) {
        for (int i = lines.size() - 1; i >= 0; i--) if (at >= lines.get(i)[0]) return i;
        return 0;
    }

    private String text(int line) {
        return laid.substring(lines.get(line)[0], lines.get(line)[1]);
    }

    private float left(int line, int at) {
        return Gfx.measure(line == 0, Kit.TEXT, laid.substring(lines.get(line)[0], Math.min(at, lines.get(line)[1])));
    }

    /** The place in a line that is nearest to a point. */
    private int near(int line, float x) {
        int from = lines.get(line)[0], to = lines.get(line)[1], best = from;
        for (int i = from; i <= to; i++) if (Math.abs(left(line, i) - x) <= Math.abs(left(line, best) - x)) best = i;
        // the end of a full line belongs to the next one
        return best == to && line + 1 < lines.size() && lines.get(line + 1)[0] == to && best > from ? to - 1 : best;
    }

    private void note() {
        Store.Note n = open;
        float top = Kit.bar(y1, "Notes", this::leave, null, Icon.TRASH, (Runnable) () -> PhoneScreen.sheet("", Kit.sure("Delete the note", () -> {
            Store.get().notes.remove(n);
            Store.save();
            open = null;
        })), Icon.SEND, (Runnable) () -> {
            if (!n.text.isBlank()) MessagesApp.send(n.text.length() > 500 ? n.text.substring(0, 500) : n.text);
        });
        float a = x1 + 11, w = w() - 22;
        lay(w);
        int start = page.begin(x1, top, x2, y2);
        float y = start + 6;
        Gfx.centered(false, 5.3f, Time.full(n.at), cx(), y, Style.MUTED);
        y += 12;
        if (n.text.isEmpty()) Kit.text("Write something", a, y + 1, Style.FAINT);
        int at = line(cursor);
        for (int i = 0; i < lines.size(); i++) {
            float ly = y + i * LINE;
            if (!Ui.visible(ly, ly + LINE)) continue;
            Gfx.text(i == 0, Kit.TEXT, text(i), a, ly + 1, Style.TEXT);
        }
        float cy = y + at * LINE, px = a + left(at, cursor);
        if ((Anim.millis() / 530 & 1) == 0 || follow) Gfx.fill(px, cy, px + 0.9f, cy + 9, Style.YELLOW);
        float first = y;
        Ui.hitSilent(x1, top, x2, y2, () -> {
            int l = Math.max(0, Math.min(lines.size() - 1, (int) ((Ui.mouseY - first) / LINE)));
            cursor = near(l, Ui.mouseX - a);
        });
        page.end(start, (int) (y + lines.size() * LINE + 30));
        if (follow) page.show(cy - start - 14, cy - start + 24);
        follow = false;
    }

    private void put(String s) {
        s = s.replace("\r", "").replace('\t', ' ');
        if (open.text.length() + s.length() > MOST) return;
        change(open.text.substring(0, cursor) + s + open.text.substring(cursor), cursor + s.length());
    }

    private void change(String text, int to) {
        open.text = text;
        open.at = System.currentTimeMillis();
        cursor = Math.max(0, Math.min(text.length(), to));
        // the newest note is at the top
        List<Store.Note> all = Store.get().notes;
        if (all.getFirst() != open && all.remove(open)) all.addFirst(open);
        follow = true;
        lay(laidWidth);
        Store.save();
    }

    @Override
    boolean letter(int cp) {
        if (open == null || cp < 32) return false;
        put(new String(Character.toChars(cp)));
        return true;
    }

    @Override
    boolean key(KeyEvent e) {
        if (open == null) return false;
        String t = open.text;
        lay(laidWidth);
        int at = line(cursor), k = e.key();
        follow = true;
        if (e.isPaste()) put(mc().keyboardHandler.getClipboard());
        else if (e.isCopy()) Ui.copy(t);
        else if (k == InputConstants.KEY_RETURN || k == InputConstants.KEY_NUMPADENTER) put("\n");
        else if (k == InputConstants.KEY_BACKSPACE) {
            if (cursor > 0) {
                int from = e.hasControlDown() ? word(-1) : t.offsetByCodePoints(cursor, -1);
                change(t.substring(0, from) + t.substring(cursor), from);
            }
        } else if (k == InputConstants.KEY_DELETE) {
            if (cursor < t.length()) change(t.substring(0, cursor) + t.substring(t.offsetByCodePoints(cursor, 1)), cursor);
        } else if (k == InputConstants.KEY_LEFT) cursor = e.hasControlDown() ? word(-1) : cursor > 0 ? t.offsetByCodePoints(cursor, -1) : 0;
        else if (k == InputConstants.KEY_RIGHT) cursor = e.hasControlDown() ? word(1) : cursor < t.length() ? t.offsetByCodePoints(cursor, 1) : cursor;
        else if (k == InputConstants.KEY_UP) cursor = at == 0 ? 0 : near(at - 1, left(at, cursor));
        else if (k == InputConstants.KEY_DOWN) cursor = at == lines.size() - 1 ? t.length() : near(at + 1, left(at, cursor));
        else if (k == InputConstants.KEY_HOME) cursor = lines.get(at)[0];
        else if (k == InputConstants.KEY_END) cursor = near(at, 1e6f);
        // everything else is a letter, it comes a moment later
        return true;
    }

    /** The start of the word before, or the end of the word after the cursor. */
    private int word(int way) {
        int i = cursor;
        String t = open.text;
        while (way < 0 ? i > 0 && Character.isWhitespace(t.charAt(i - 1)) : i < t.length() && Character.isWhitespace(t.charAt(i))) i += way;
        while (way < 0 ? i > 0 && !Character.isWhitespace(t.charAt(i - 1)) : i < t.length() && !Character.isWhitespace(t.charAt(i))) i += way;
        return i;
    }
}
