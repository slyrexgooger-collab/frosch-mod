package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.hud.HudPart;
import de.slyrex.frosch.hud.HudPart.Group;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The panel at the side of the HUD editor: the library of parts, the style, the layouts, or the settings of one part. */
final class HudPanel {
    static final int WIDTH = 206;
    private static final int PAD = 8, FOOT = 48, CARD = 50, GAP = 5;
    private static final String[] TABS = {"Parts", "Style", "Layouts"};
    private static final int STYLE = 1, LAYOUTS = 2;
    private static final Map<Group, List<HudPart>> GROUPS = new EnumMap<>(Group.class);
    private static int tab;

    static {
        for (HudPart p : Hud.PARTS) GROUPS.computeIfAbsent(p.group, g -> new ArrayList<>()).add(p);
    }

    private final HudEditorScreen editor;
    private final Scroll library = new Scroll(), looks = new Scroll(), layouts = new Scroll(), settings = new Scroll();
    private final TextField search = new TextField("Search", 30).icon(Icon.SEARCH);
    /** Where the groups begin inside of the library, and which one is at its top. */
    private final Map<Group, Integer> tops = new EnumMap<>(Group.class);
    private Group first = Group.BASICS;
    /** The part whose settings are shown, or null. */
    private HudPart part;
    private boolean hidden, shown;
    private int x;

    HudPanel(HudEditorScreen editor) {
        this.editor = editor;
    }

    void open(HudPart p) {
        if (part != p) settings.top();
        part = p;
        hidden = false;
    }

    HudPart part() {
        return part;
    }

    /** Leaves the settings of a part. False when there was nothing to leave. */
    boolean back() {
        boolean was = part != null;
        part = null;
        return was;
    }

    void hide() {
        hidden = !hidden;
    }

    /** Typing without a text field looks for a part. */
    void search(int letter) {
        hidden = false;
        part = null;
        tab = 0;
        Ui.focus(search);
        search.typed(letter);
    }

    boolean covers(float px, float py) {
        return shown && px >= x - 2 && px < x + WIDTH + 2;
    }

    /** aside = something is being moved and needs the whole screen. */
    void draw(int vw, int vh, boolean aside) {
        boolean left = FroschConfig.get().hud.panelLeft;
        float away = Anim.to(Anim.id("hudPanelAway"), aside || hidden ? 1 : 0, 18) * (WIDTH + 18), side = Anim.to(Anim.id("hudPanelSide"), left ? 0 : 1, 14);
        x = Math.round(Anim.lerp(6 - away, vw - 6 - WIDTH + away, side));
        shown = away < WIDTH;
        if (hidden && !aside) handle(vw, vh, left);
        if (!shown) return;
        int bottom = vh - 6, ix = x + PAD, w = WIDTH - 2 * PAD, end = bottom - FOOT;
        Ui.panel(x, 6, x + WIDTH, bottom, 10);
        Ui.hitSilent(x, 6, x + WIDTH, bottom, () -> {
        });
        if (part != null) settings(part, ix, 6 + PAD, w, end);
        else {
            int y = Ui.tabs("hudPanelTabs", ix, 6 + PAD, w, TABS, tab, i -> tab = i);
            if (tab == STYLE) style(ix, y, w, end);
            else if (tab == LAYOUTS) {
                int start = layouts.begin(ix, y, ix + w, end);
                layouts.end(start, HudRows.layouts(ix, start, w, 2));
            } else library(ix, y, w, end);
        }
        foot(ix, end, w);
    }

    /** The small piece that stays when the panel is hidden. */
    private void handle(int vw, int vh, boolean left) {
        float hx = left ? -6 : vw - 12, hy = vh / 2f - 22;
        float a = Ui.surface(Anim.id("hudHandle"), hx, hy, hx + 18, hy + 44, 6, false);
        (left ? Icon.NEXT : Icon.BACK).draw(hx + (left ? 11 : 7), hy + 22, 9, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
        Ui.tip(hx, hy, hx + 18, hy + 44, "Show the parts (Tab)");
        Ui.hit(hx, hy, hx + 18, hy + 44, this::hide);
    }

    // ---------- library ----------

    private void library(int x, int y, int w, int bottom) {
        search.draw(x, y, w);
        y += 23;
        String wish = search.trimmed().toLowerCase(Locale.ROOT);
        if (wish.isEmpty()) y = groups(x, y, w);
        int start = library.begin(x, y, x + w, bottom), at = start;
        for (Map.Entry<Group, List<HudPart>> e : GROUPS.entrySet()) {
            List<HudPart> found = wish.isEmpty() ? e.getValue() : e.getValue().stream().filter(p -> fits(p, wish)).toList();
            if (found.isEmpty()) continue;
            tops.put(e.getKey(), at - start);
            if (at <= y + 20) first = e.getKey();
            at = Ui.section(x, at, w, e.getKey().title);
            int cw = (w - GAP) / 2;
            for (int i = 0; i < found.size(); i++) card(found.get(i), x + i % 2 * (cw + GAP), at + i / 2 * (CARD + GAP), cw);
            at += (found.size() + 1) / 2 * (CARD + GAP) + 3;
        }
        if (at == start) at = Ui.empty(x, at + 10, w, Icon.SEARCH, "No part with this name");
        library.end(start, at);
    }

    private static boolean fits(HudPart p, String wish) {
        return p.title.toLowerCase(Locale.ROOT).contains(wish) || p.about.toLowerCase(Locale.ROOT).contains(wish) || p.group.title.toLowerCase(Locale.ROOT).contains(wish);
    }

    /** A picture for every group; a click jumps there. */
    private int groups(int x, int y, int w) {
        float gw = w / (float) GROUPS.size(), gx = x;
        for (Map.Entry<Group, List<HudPart>> e : GROUPS.entrySet()) {
            Group g = e.getKey();
            boolean here = g == first;
            float a = Anim.on(Anim.id("hudGroup" + g), Ui.over(gx, y, gx + gw, y + 18)), lit = Anim.on(Anim.id("hudGroupHere" + g), here);
            Gfx.round(gx + 1, y, gx + gw - 1, y + 18, 5, Gfx.lerpColor(Gfx.lerpColor(Gfx.CARD & 0xFFFFFF, Gfx.CARD_HOVER, a), Gfx.ACCENT_BG, lit));
            Gfx.item(e.getValue().get(0).icon(), gx + gw / 2 - 6, y + 3, 12);
            Ui.tip(gx, y, gx + gw, y + 18, g.title);
            Ui.hit(gx, y, gx + gw, y + 18, () -> library.to(tops.getOrDefault(g, 0)));
            gx += gw;
        }
        return y + 23;
    }

    /** A part with a live sample. A click puts it on the screen or takes it away, dragging puts it where the mouse goes. */
    private void card(HudPart p, int x, int y, int w) {
        if (!Ui.visible(y, y + CARD)) return;
        boolean on = p.on();
        float a = Ui.surface(Anim.id("hudCard" + p.id), x, y, x + w, y + CARD, 7, on);
        float[] size = p.extent(true);
        float k = Math.min(1, Math.min((w - 10) / size[0], 28 / size[1]));
        p.showAt(x + (w - size[0] * k) / 2, y + 4 + (28 - size[1] * k) / 2, k, true);
        Gfx.smallCentered(Gfx.clipSmall(p.title, w - 8), x + w / 2f, y + CARD - 13, on ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Ui.tip(x, y, x + w, y + CARD, p.about);
        Ui.hitSilent(x, y, x + w, y + CARD, () -> editor.take(p));
        Ui.hitRight(x, y, x + w, y + CARD, () -> editor.settings(p));
    }

    // ---------- style ----------

    private void style(int x, int y, int w, int bottom) {
        HudSettings h = FroschConfig.get().hud;
        int start = looks.begin(x, y, x + w, bottom), at = Ui.section(x, start, w, "Style of all parts");
        at = HudRows.style(x, at, w, h.style);
        if (!h.styles.isEmpty()) {
            Ui.button(x, at, w, 18, Icon.UNDO, h.styles.size() == 1 ? "One part has an own style" : h.styles.size() + " parts have an own style", h.styles::clear);
            Ui.tip(x, at, x + w, at + 18, "Gives them the style of all parts again");
            at += 22;
        }
        looks.end(start, at);
    }

    // ---------- settings of one part ----------

    private void settings(HudPart p, int x, int y, int w, int bottom) {
        HudSettings h = FroschConfig.get().hud;
        Ui.iconButton(x - 3, y, 18, Icon.BACK, "All parts", this::back);
        Gfx.item(p.icon(), x + 18, y + 3, 12);
        Gfx.bold(Gfx.clipBold(p.title, w - 64), x + 35, y + 5, Gfx.TEXT);
        Ui.switchAt(Anim.id("hudPartOn"), x + w - 23, y + 3, p.on());
        Ui.tip(x + w - 26, y, x + w, y + 18, p.on() ? "On the screen" : "Not on the screen");
        Ui.hit(x + w - 26, y, x + w, y + 18, () -> editor.show(p, !p.on()));
        y += 23;
        int start = settings.begin(x, y, x + w, bottom), at = start;
        if (!p.about.isEmpty()) at = Gfx.wrapSmall(p.about, x + 1, at, w - 2, Gfx.MUTED) + 5;
        int end = p.options(x, at + 17, w);
        if (end > at + 17) {
            Ui.section(x, at, w, "Settings");
            at = end + 3;
        }
        at = Ui.section(x, at, w, "Style");
        HudSettings.Style own = h.styles.get(p.id);
        at = Ui.toggle(x, at, w, "Own style", "Only this part looks like that", own != null, v -> {
            if (v) h.styles.put(p.id, h.style.copy());
            else h.styles.remove(p.id);
        });
        if (own != null) at = HudRows.style(x, at, w, own);
        at = Ui.section(x, at + 3, w, "When it is shown");
        at = HudRows.when(x, at, w, p) + 3;
        at = Ui.section(x, at, w, "Place");
        at = Ui.slider(x, at, w, "Size", Math.round(p.size() * 100), 50, 300, 5, " %", v -> editor.resize(p, v / 100f));
        int half = (w - 4) / 2;
        Ui.button(x, at, half, 18, "To the front", () -> Hud.layer(p, true));
        Ui.button(x + half + 4, at, w - half - 4, 18, "To the back", () -> Hud.layer(p, false));
        at = Ui.toggle(x, at + 22, w, "Locked", "It stays where it is until you unlock it", editor.locked(p), v -> editor.lock(p, v));
        at = Ui.toggle(x, at, w, "Hide the others", "Only while you edit", editor.solo() == p, v -> editor.solo(v ? p : null));
        Ui.button(x, at, w, 18, Icon.UNDO, "Back to its first place", p::reset);
        settings.end(start, at + 22);
    }

    // ---------- below ----------

    private void foot(int x, int y, int w) {
        HudSettings h = FroschConfig.get().hud;
        Gfx.rule(x, x + w, y + 2, Gfx.STROKE_SOFT);
        float step = (w - 18) / 5f;
        y += 5;
        HudEditorScreen.button(x, y, 18, editor.canUndo(), false, "Undo (Ctrl+Z)", (cx, cy, c) -> bend(cx, cy, -1, c), editor::undo);
        HudEditorScreen.button(x + step, y, 18, editor.canRedo(), false, "Do it again (Ctrl+Y)", (cx, cy, c) -> bend(cx, cy, 1, c), editor::redo);
        HudEditorScreen.button(x + 2 * step, y, 18, true, h.snap && !h.grid, "Stick to edges and other parts (hold Alt to move freely)", (cx, cy, c) -> Icon.TARGET.draw(cx, cy, 11, c), () -> {
            h.snap = h.grid || !h.snap;
            h.grid = false;
        });
        HudEditorScreen.button(x + 3 * step, y, 18, true, h.grid, "Stick to a grid", (cx, cy, c) -> Icon.GRID.draw(cx, cy, 11, c), () -> h.grid = !h.grid);
        HudEditorScreen.button(x + 4 * step, y, 18, true, false, "This panel to the other side", (cx, cy, c) -> dock(cx, cy, !h.panelLeft, c), () -> h.panelLeft = !h.panelLeft);
        HudEditorScreen.button(x + 5 * step, y, 18, true, false, "Hide this panel (Tab)", (cx, cy, c) -> (h.panelLeft ? Icon.BACK : Icon.NEXT).draw(cx, cy, 10, c), this::hide);
        Ui.primary(x, y + 20, w, 18, "Done", editor::onClose);
    }

    /** A bent arrow to the left (-1) or right (1). */
    private static void bend(float cx, float cy, int side, int color) {
        cy += 1;
        Gfx.arc(cx, cy, 3.6f, 1.3f, side > 0 ? -120 : -50, side > 0 ? 50 : 120, color);
        float ex = cx + side * 2.9f, ey = cy - 2.4f;
        if (side > 0) Gfx.triangle(ex - 2.6f, ey + 1.6f, ex + 1.8f, ey + 2, ex + 1.6f, ey - 2.4f, color);
        else Gfx.triangle(ex + 2.6f, ey + 1.6f, ex - 1.8f, ey + 2, ex - 1.6f, ey - 2.4f, color);
    }

    /** A window with a bar at the side the panel would go to. */
    private static void dock(float cx, float cy, boolean left, int color) {
        Gfx.outline(cx - 5, cy - 4, cx + 5, cy + 4, 1.5f, 1, color);
        Gfx.fill(left ? cx - 4 : cx + 1, cy - 3, left ? cx - 1 : cx + 4, cy + 3, color);
    }
}
