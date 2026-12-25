package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.ChatFeatures;
import de.slyrex.frosch.feature.ChatFeatures.SecondLine;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Heads;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Second chat window for private messages and the player's own words. While the chat is open it scrolls and can be clicked. */
public final class ChatPart extends HudPart {
    private static final int LINE = 9, HEAD = 14;
    private static final String[] TABS = {"All", "Private", "Words"};

    /** What a click in the window does. */
    public interface Actions {
        void line(SecondLine line);

        void style(Style style);

        void messages();

        void settings();
    }

    private record Row(SecondLine of, int index, float alpha) {
    }

    private int tab;
    /** How far the window is scrolled up, and how far it can. */
    private float scroll, most;
    private int known;
    /** What a click would do on the message under the mouse. */
    private String hint = "";

    ChatPart() {
        super("chat", "Second chat", "Private messages and lines with your words", Group.TOOLS, Items.OAK_SIGN, 1, 1, -4, -48);
    }

    @Override
    public boolean on() {
        return FroschConfig.get().secondChat;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().secondChat = on;
    }

    /** With the chat open the window belongs to the chat screen. */
    @Override
    protected boolean filled() {
        return !ChatFeatures.SECOND_CHAT.isEmpty() && !(Minecraft.getInstance().screen instanceof ChatScreen);
    }

    @Override
    public int width(boolean sample) {
        return Math.max(140, Math.min(360, FroschConfig.get().secondChatWidth));
    }

    private static int lines() {
        return Math.max(3, Math.min(24, FroschConfig.get().secondChatLines));
    }

    @Override
    public int height(boolean sample) {
        return lines() * LINE + HEAD + 4;
    }

    private static int left(SecondLine l) {
        return l.who != null ? 18 : 6;
    }

    private List<FormattedCharSequence> text(SecondLine l) {
        return l.rows(width(false) - left(l) - 6);
    }

    private boolean shown(SecondLine l) {
        return tab == 0 || tab == 1 == (l.who != null);
    }

    /** Newest row first; all = also the ones that have faded away. */
    private List<Row> rows(boolean all, int max) {
        List<Row> out = new ArrayList<>();
        long now = System.currentTimeMillis(), stay = Math.max(3, FroschConfig.get().secondChatSeconds) * 1000L;
        for (int i = ChatFeatures.SECOND_CHAT.size() - 1; i >= 0 && out.size() < max; i--) {
            SecondLine l = ChatFeatures.SECOND_CHAT.get(i);
            if (all && !shown(l)) continue;
            float a = all ? 1 : Anim.clamp((stay - (now - l.time)) / 1500f);
            if (a < 0.05f) break;
            for (int k = text(l).size() - 1; k >= 0 && out.size() < max; k--) out.add(new Row(l, k, a));
        }
        return out;
    }

    @Override
    protected void draw(boolean sample) {
        List<Row> rows = rows(false, lines());
        int bottom = height(sample), w = width(sample);
        if (rows.isEmpty()) {
            if (!sample) return;
            int top = bottom - 2 * LINE - HEAD - 4;
            box(0, top, w, bottom);
            write(true, Gfx.SMALL, "Second chat", 7, top + 4, accent());
            for (int i = 0; i < 2; i++) {
                Gfx.raw().drawString(Minecraft.getInstance().font, Component.literal(i == 0 ? "Private messages show up here" : "Lines with your words too"), 7, top + HEAD + i * LINE, 0xFFFFFFFF, true);
            }
            return;
        }
        // the window grows upwards from its lower edge
        int top = bottom - rows.size() * LINE - HEAD - 4;
        float old = Gfx.fade(rows.get(0).alpha);
        box(0, top, w, bottom);
        write(true, Gfx.SMALL, "Second chat", 7, top + 4, accent());
        Gfx.unfade(old);
        int y = bottom - LINE - 3;
        for (Row r : rows) {
            row(r, y);
            y -= LINE;
        }
    }

    private void row(Row r, float y) {
        SecondLine l = r.of;
        if (l.who != null) {
            // green = somebody wrote to the player, gray = the player wrote
            Gfx.fill(3, y, 4.3f, y + LINE, Gfx.alpha(l.out ? Gfx.MUTED : Gfx.ACCENT, r.alpha));
            if (r.index == 0 && r.alpha > 0.4f) Heads.draw(l.who, 7, y, 8);
        }
        Gfx.push();
        Gfx.move(0, y);
        Gfx.raw().drawString(Minecraft.getInstance().font, text(l).get(r.index), left(l), 0, Gfx.alpha(0xFFFFFFFF, r.alpha), true);
        Gfx.pop();
    }

    @Override
    public int options(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.slider(x, y, w, "Width", c.secondChatWidth, 140, 360, 10, " px", v -> c.secondChatWidth = v);
        y = Ui.slider(x, y, w, "Lines", c.secondChatLines, 3, 24, 1, "", v -> c.secondChatLines = v);
        return Ui.slider(x, y, w, "Stays", c.secondChatSeconds, 5, 60, 5, " s", v -> c.secondChatSeconds = v);
    }

    // ---------- while the chat is open ----------

    /** Forgets how far the window was scrolled. */
    public void closed() {
        scroll = 0;
        Anim.set(Anim.id("secondScroll"), 0);
    }

    public void wheel(double amount) {
        scroll = Math.max(0, Math.min(most, scroll + (float) amount * 3 * LINE));
    }

    /** Draws the window for the open chat. Returns its box in units of the menu, or null if there is nothing to show. */
    public float[] live(int screenW, int screenH, float scale, Actions actions) {
        if (!on() || ChatFeatures.SECOND_CHAT.isEmpty()) return null;
        float[] at = place(screenW, screenH, false);
        float k = size() / scale, ox = at[0] / scale, oy = at[1] / scale;
        int w = width(false), h = height(false), view = lines() * LINE;
        boolean mixed = ChatFeatures.SECOND_CHAT.stream().anyMatch(l -> l.who != null) && ChatFeatures.SECOND_CHAT.stream().anyMatch(l -> l.who == null);
        if (!mixed) tab = 0;
        List<Row> rows = rows(true, Integer.MAX_VALUE);
        // what the player reads stays where it is when new lines come in
        if (scroll > 0 && rows.size() > known) scroll += (rows.size() - known) * LINE;
        known = rows.size();
        most = Math.max(0, rows.size() * LINE - view);
        scroll = Math.min(scroll, most);
        float moved = Anim.to(Anim.id("secondScroll"), scroll, 20);

        float unit = begin(ox, oy, k);
        Gfx.round(0, 0, w, h, 6, 0xD4000000 | Gfx.WINDOW_TOP & 0xFFFFFF);
        Gfx.outline(0, 0, w, h, 6, Gfx.STROKE);
        Gfx.rule(1, w - 1, HEAD - 1, Gfx.STROKE_SOFT);
        float x = 7;
        for (int i = 0; i < (mixed ? TABS.length : 1); i++) {
            String name = mixed ? TABS[i] : "Second chat";
            float tw = Gfx.smallBoldWidth(name);
            int n = i;
            boolean over = Ui.over(ox + (x - 3) * k, oy, ox + (x + tw + 3) * k, oy + (HEAD - 1) * k);
            Gfx.smallBold(name, x, 4, i == tab ? Gfx.ACCENT : over && mixed ? Gfx.TEXT : Gfx.MUTED);
            if (mixed) Ui.hit(ox + (x - 3) * k, oy, ox + (x + tw + 3) * k, oy + (HEAD - 1) * k, () -> {
                tab = n;
                closed();
            });
            x += tw + 9;
        }
        if (!hint.isEmpty()) Gfx.smallRight(Gfx.clipSmall(hint, w - 40 - x), w - 32, 4, Gfx.DIM);
        hint = "";
        icon(Icon.SLIDERS, w - 10, ox, oy, k, "Settings of this window", actions::settings);
        icon(Icon.CHAT, w - 23, ox, oy, k, "All private messages", actions::messages);
        end(unit);

        Ui.clip(ox, oy + HEAD * k, ox + w * k, oy + (h - 2) * k);
        unit = begin(ox, oy, k);
        float y = h - 3 - LINE + moved, mx = (Ui.mouseX - ox) / k, my = (Ui.mouseY - oy) / k;
        for (int i = 0; i < rows.size(); i++, y -= LINE) {
            if (y > h || y + LINE < HEAD) continue;
            Row r = rows.get(i);
            // the whole message lights up, not only one of its rows
            float top = y - r.index * LINE, bottom = top + text(r.of).size() * LINE;
            boolean over = my >= Math.max(top, HEAD) && my < Math.min(bottom, h - 2) && Ui.over(ox, oy + HEAD * k, ox + w * k, oy + (h - 2) * k);
            if (over) Gfx.fill(1, y, w - 1, y + LINE, 0x16FFFFFF);
            row(r, y);
            if (over && my >= y && my < y + LINE) under(r, mx, actions);
        }
        if (most > 0) {
            float bar = Math.max(12, view * view / (view + most)), by = HEAD + 1 + (view - bar) * (1 - moved / most);
            Gfx.pill(w - 3.2f, by, w - 1.6f, by + bar, Gfx.alpha(0xFFFFFFFF, 0.35f));
        }
        end(unit);
        Ui.unclip();
        return new float[]{ox, oy, ox + w * k, oy + h * k};
    }

    /** The row under the mouse: links and commands of the server work like in the normal chat. */
    private void under(Row r, float mx, Actions actions) {
        SecondLine l = r.of;
        ActiveTextCollector.ClickableStyleFinder finder = new ActiveTextCollector.ClickableStyleFinder(Minecraft.getInstance().font, (int) mx, 4);
        finder.accept(TextAlignment.LEFT, left(l), 0, finder.defaultParameters(), text(l).get(r.index));
        Style style = finder.result();
        float x = Ui.mouseX, y = Ui.mouseY;
        Ui.hitRight(x - 1, y - 1, x + 1, y + 1, () -> Ui.copy(l.text.getString()));
        if (style != null) Ui.hit(x - 1, y - 1, x + 1, y + 1, () -> actions.style(style));
        else if (l.who != null) {
            Ui.hit(x - 1, y - 1, x + 1, y + 1, () -> actions.line(l));
            hint = "Click to answer " + l.who;
        }
    }

    private static void icon(Icon icon, float x, float ox, float oy, float k, String tip, Runnable action) {
        float x1 = ox + (x - 6) * k, x2 = ox + (x + 6) * k, y2 = oy + (HEAD - 1) * k;
        icon.draw(x, HEAD / 2f - 0.5f, 8, Ui.over(x1, oy, x2, y2) ? Gfx.TEXT : Gfx.MUTED);
        Ui.tip(x1, oy, x2, y2, tip);
        Ui.hit(x1, oy, x2, y2, action);
    }

    private static float begin(float ox, float oy, float k) {
        Gfx.push();
        Gfx.move(ox, oy);
        Gfx.zoom(k, 0, 0);
        return Gfx.unit(k);
    }

    private static void end(float unit) {
        Gfx.unitBack(unit);
        Gfx.pop();
    }
}
