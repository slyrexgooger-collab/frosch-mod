package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Emojis;
import de.slyrex.frosch.feature.Emojis.Emoji;
import de.slyrex.frosch.feature.Emotes;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.EmojiGrid;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Emojis to click. Each click copies one, or adds it to a row that is copied as a whole. */
public class EmotesPage extends Page {
    /** What was copied here, in the order it was clicked. */
    private static final List<Emoji> TRAY = new ArrayList<>();
    private static boolean collect;

    private final EmojiGrid grid = new EmojiGrid("Click to copy", this::pick);
    private final Scroll column = new Scroll();
    private final TextField name = new TextField("name", 20).enter(this::add).only(c -> Character.isLetterOrDigit(c) || c == '_' || c == '-');
    private final TextField text = new TextField("emoji or text", 40).enter(this::add);

    @Override
    public boolean fixedLayout() {
        return true;
    }

    private void pick(Emoji e) {
        if (!collect) TRAY.clear();
        TRAY.add(e);
        Anim.set(Anim.id("tray", TRAY.size()), 0);
        Emotes.used(e.text());
        copy(collect ? "Added" : "Copied");
    }

    private static void copy(String note) {
        StringBuilder all = new StringBuilder();
        for (Emoji e : TRAY) all.append(e.text());
        mc().keyboardHandler.setClipboard(all.toString());
        Ui.note(note);
    }

    private void add() {
        if (name.isEmpty() || text.isEmpty()) return;
        FroschConfig.get().customEmotes.put(name.trimmed().toLowerCase(Locale.ROOT), text.trimmed());
        FroschConfig.save();
        name.clear();
        text.clear();
        Ui.focus(name);
    }

    @Override
    public int render(int y) {
        int right = Math.max(128, w() * 36 / 100);
        grid.draw(x1, y, w() - right - 10, bottom - y);
        int x = x2 - right, start = column.begin(x - 2, y - 2, x2, bottom), w = right - 4;
        FroschConfig c = FroschConfig.get();
        int ry = tray(x, start + 2, w) + 6;
        ry = Ui.toggle(x, ry, w, "Collect", "Every click adds one more, so you can copy a whole row at once", collect, v -> collect = v);
        ry = Ui.toggle(x, ry, w, "Button in the chat", "A smiley next to the chat line that opens this list", c.emojiButton, v -> c.emojiButton = v);
        ry = Ui.section(x, ry + 2, w, "Shortcuts");
        ry = Gfx.wrapSmall("Write :heart: in the chat and it turns into the emoji when you send it. Add your own ones here.", x + 1, ry - 2, w - 2, Gfx.DIM) + 4;
        int nw = (w - 22) * 2 / 5;
        name.draw(x, ry, nw);
        text.draw(x + nw + 4, ry, w - nw - 26);
        Ui.primary(x + w - 18, ry, 18, 18, Icon.PLUS, "", this::add);
        column.end(start, shortcuts(x, ry + 24, w));
        return bottom;
    }

    /** The clipboard as a tray: emojis pop in, a click takes one out again. */
    private int tray(int x, int y, int w) {
        List<float[]> at = new ArrayList<>();
        float cx = 0, cy = 0, room = w - 14;
        for (Emoji e : TRAY) {
            float ew = e.text().length() > 2 ? Math.min(room, Gfx.vanillaWidth(Component.literal(e.text()), 8) + 8) : 17;
            if (cx + ew > room && cx > 0) {
                cx = 0;
                cy += 18;
            }
            at.add(new float[]{cx, cy, ew});
            cx += ew;
        }
        float h = Anim.to("trayHeight", 42 + cy, 18);
        Gfx.round(x, y, x + w, y + h, 8, Gfx.WELL);
        Gfx.outline(x, y, x + w, y + h, 8, TRAY.isEmpty() ? Gfx.STROKE_SOFT : Gfx.alpha(Gfx.ACCENT, 0.5f));
        Icon.COPY.draw(x + 11, y + 10, 8, TRAY.isEmpty() ? Gfx.DIM : Gfx.ACCENT);
        Gfx.small("Clipboard", x + 19, y + 7, Gfx.MUTED);
        if (TRAY.isEmpty()) {
            Gfx.small(Gfx.clipSmall("Click an emoji", w - 16), x + 8, y + 25, Gfx.DIM);
            return Math.round(y + h);
        }
        for (int i = 0; i < TRAY.size(); i++) {
            Emoji e = TRAY.get(i);
            float[] p = at.get(i);
            float ex = x + 7 + p[0], ey = y + 19 + p[1], pop = Anim.spring(Anim.id("tray", i + 1), 1, 420, 17);
            boolean hover = Ui.over(ex, ey, ex + p[2], ey + 18);
            Gfx.push();
            Gfx.zoom(Math.max(0.05f, pop), ex + p[2] / 2, ey + 9);
            if (e.text().length() > 2) Gfx.vanilla(Component.literal(e.text()), ex + 4, ey + 5, 8, hover ? Gfx.RED : Gfx.TEXT);
            else Gfx.emoji(e.text(), ex + p[2] / 2, ey + 9, 12, hover ? Gfx.RED : e.color());
            Gfx.pop();
            int n = i;
            Ui.tip(ex, ey, ex + p[2], ey + 18, "Take it out");
            Ui.hit(ex, ey, ex + p[2], ey + 18, () -> {
                TRAY.remove(n);
                copy("Removed");
            });
        }
        Ui.iconButton(x + w - 18, y + 2, 16, Icon.TRASH, "Empty the clipboard", () -> {
            TRAY.clear();
            copy("Empty");
        });
        return Math.round(y + h);
    }

    private int shortcuts(int x, int y, int w) {
        Map<String, String> own = FroschConfig.get().customEmotes;
        for (String key : new ArrayList<>(own.keySet())) {
            String value = own.get(key);
            Ui.surface(Anim.id("shortcut" + key), x, y, x + w, y + 20, 6, false);
            String label = Gfx.clipSmall(":" + key + ":", w * 0.55f);
            Ui.clip(x, y, x + w - 24 - Gfx.smallWidth(label), y + 20);
            Gfx.vanilla(Component.literal(value), x + 8, y + 6, 8, Gfx.TEXT);
            Ui.unclip();
            Gfx.smallRight(label, x + w - 18, y + 7, Gfx.MUTED);
            Ui.hit(x, y, x + w, y + 20, () -> pick(Emojis.of(value)));
            Ui.remove(x + w - 9, y + 10, () -> {
                own.remove(key);
                FroschConfig.save();
            });
            y += 24;
        }
        return y;
    }
}
