package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.Window;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.hud.HudPart;
import de.slyrex.frosch.hud.Layouts;
import de.slyrex.frosch.hud.Rules;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Rows and cards about the HUD that its editor and its page share. */
public final class HudRows {
    private static final String[] FONTS = {"Menu", "Minecraft"};
    private static final String[] DIMENSIONS = {"overworld", "the_nether", "the_end"}, DIMENSION_NAMES = {"Overworld", "Nether", "End"};
    private static final HudSettings.Style EXAMPLE = new HudSettings.Style();
    /** Height of a line in the list of parts. */
    public static final int LINE = 22;
    private static final TextField NAME = new TextField("Name of your layout", 24).enter(HudRows::save);

    private HudRows() {
    }

    private static HudSettings hud() {
        return FroschConfig.get().hud;
    }

    // ---------- style ----------

    /** The settings of a style: the one of all parts, or the own one of a part. */
    public static int style(int x, int y, int w, HudSettings.Style s) {
        y = boxes(x, y, w, s);
        if (s.box != HudPart.NO_BOX) {
            if (s.box < HudPart.COINS) y = paint(x, y, w, "Box color", s.boxColor, s.box == HudPart.OUTLINE ? Gfx.ACCENT : 0xFF000000 | Gfx.WINDOW_TOP, false, v -> s.boxColor = v);
            y = Ui.slider(x, y, w, "Opacity", s.opacity, 0, 100, 2, " %", v -> s.opacity = v);
            if (s.box < HudPart.NO_BOX) y = Ui.slider(x, y, w, "Round corners", s.round, 0, 10, 1, " px", v -> s.round = v);
            y = Ui.slider(x, y, w, "Space inside", s.padding, 0, 8, 1, " px", v -> s.padding = v);
        }
        y = paint(x, y, w, "Names", s.names, Gfx.MUTED, true, v -> s.names = v);
        y = paint(x, y, w, "Values", s.values, Gfx.TEXT, true, v -> s.values = v);
        y = paint(x, y, w, "Highlights", s.marks, Gfx.ACCENT, true, v -> s.marks = v);
        y = Ui.choice(x, y, w, "Font", FONTS, s.pixelFont ? 1 : 0, i -> s.pixelFont = i == 1);
        y = Ui.toggle(x, y, w, "Text shadow", s.shadow, v -> s.shadow = v);
        return Ui.toggle(x, y, w, "Small pictures", "The items in front of the lines", s.icons, v -> s.icons = v);
    }

    /** One card for every kind of box, with an example in front of a bit of sky and grass. */
    private static int boxes(int x, int y, int w, HudSettings.Style s) {
        int[] all = HudPart.kinds();
        int kinds = all.length, columns = w >= 300 ? Math.min(7, kinds) : 3, gap = 4, h = 38;
        float cw = (w - (columns - 1) * gap) / (float) columns;
        for (int i = 0; i < kinds; i++) {
            float cx = x + i % columns * (cw + gap), cy = y + i / columns * (h + gap), mid = cx + cw / 2;
            int kind = all[i];
            boolean on = s.box == kind;
            Ui.surface(Anim.id("hudBox", i), cx, cy, cx + cw, cy + h, 6, on);
            Gfx.round(cx + 3, cy + 3, cx + cw - 3, cy + 25, 4, 4, 0xFF6F9FCB, 0xFF7FA35E);
            EXAMPLE.box = kind;
            EXAMPLE.boxColor = s.boxColor;
            EXAMPLE.opacity = on ? s.opacity : HudPart.OPACITY[kind];
            EXAMPLE.round = s.round;
            EXAMPLE.values = s.values;
            EXAMPLE.pixelFont = s.pixelFont;
            EXAMPLE.shadow = s.shadow || kind == HudPart.NO_BOX;
            HudPart.example(EXAMPLE, "144", mid - 16, cy + 6, mid + 16, cy + 22);
            Gfx.smallCentered(HudPart.BOXES[kind], mid, cy + 28.5f, on ? Gfx.ACCENT : Gfx.MUTED);
            Ui.hit(cx, cy, cx + cw, cy + h, () -> {
                s.box = kind;
                s.opacity = HudPart.OPACITY[kind];
                FroschConfig.save();
            });
        }
        return y + (kinds + columns - 1) / columns * (h + gap) + 2;
    }

    /** A color that follows the theme, runs through the rainbow, or is one of its own. theme is the color it has in the theme. */
    public static int paint(int x, int y, int w, String label, int value, int theme, boolean rainbow, IntConsumer set) {
        int next = y + Ui.ROW + Ui.GAP;
        if (!Ui.visible(y, y + Ui.ROW)) return next;
        Ui.row("paint" + label, x, y, w);
        Gfx.text(label, x + 9, y + 6, Gfx.TEXT);
        int step = 15, special = rainbow ? 2 : 1;
        int fit = (int) ((w - Gfx.measure(false, Gfx.BODY, label) - 34) / step) - special, n = Math.max(0, Math.min(Gfx.ACCENTS.length, fit));
        float px = x + w - 12, cx = px - (special + n) * step, cy = y + 10;
        float r = dot(label, 0, cx, cy, value == HudSettings.THEME, "Like the theme", set, HudSettings.THEME);
        Gfx.circle(cx, cy, r, theme);
        Gfx.ellipseLine(cx, cy, r, r, 1, Gfx.alpha(Gfx.TEXT, 0.6f));
        if (rainbow) {
            cx += step;
            r = dot(label, 1, cx, cy, value == HudSettings.RAINBOW, "Rainbow", set, HudSettings.RAINBOW);
            for (int i = 0; i < 6; i++) Gfx.arc(cx, cy, r / 2, r, i * 60, i * 60 + 60, 0xFF000000 | Gfx.hsv(i / 6f, 0.65f, 1));
        }
        boolean known = value < 0;
        for (int i = 0; i < n; i++) {
            cx += step;
            known |= value == Gfx.ACCENTS[i];
            r = dot(label, 2 + i, cx, cy, value == Gfx.ACCENTS[i], null, set, Gfx.ACCENTS[i]);
            Gfx.circle(cx, cy, r, 0xFF000000 | Gfx.ACCENTS[i]);
        }
        float a = Anim.on(Anim.id("paintOwn" + label), Ui.over(px - 7, y + 2, px + 7, y + 18));
        if (known) {
            Gfx.circle(px, cy, 5.2f, Gfx.lerpColor(0x30FFFFFF, 0x60FFFFFF, a));
            Icon.PLUS.draw(px, cy, 8, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
        } else {
            Gfx.circle(px, cy, 5, 0xFF000000 | value);
            Gfx.ellipseLine(px, cy, 6.8f, 6.8f, 1, 0xFFFFFFFF);
        }
        Ui.tip(px - 7, y + 2, px + 7, y + 18, "Pick your own color");
        Ui.hit(px - 7, y + 2, px + 7, y + 18, () -> Ui.pick(value < 0 ? theme & 0xFFFFFF : value, px - 110, y + Ui.ROW + 2, set));
        return next;
    }

    /** One of the colors to pick. Returns how big its circle is right now. */
    private static float dot(String label, int i, float cx, float cy, boolean picked, String tip, IntConsumer set, int value) {
        boolean over = Ui.over(cx - 7, cy - 8, cx + 7, cy + 8);
        long id = Anim.id("paint" + label, i * 2);
        float ring = Anim.to(id + 1, picked ? 1 : 0, 20);
        if (ring > 0.01f) Gfx.ellipseLine(cx, cy, 6.8f, 6.8f, 1, Gfx.alpha(0xFFFFFFFF, ring));
        if (tip != null) Ui.tip(cx - 7, cy - 8, cx + 7, cy + 8, tip);
        Ui.hit(cx - 7, cy - 8, cx + 7, cy + 8, () -> {
            set.accept(value);
            FroschConfig.save();
        });
        return Anim.spring(id, picked ? 4.8f : over ? 5.4f : 4.3f, 500, 24);
    }

    // ---------- when a part is shown ----------

    public static int when(int x, int y, int w, HudPart p) {
        HudSettings.When r = hud().when.getOrDefault(p.id, new HudSettings.When());
        y = Ui.choice(x, y, w, "Shown", Rules.TIMES, r.time, i -> change(p, c -> c.time = i));
        y = Ui.toggle(x, y, w, "Not in the tab list", r.noTab, v -> change(p, c -> c.noTab = v));
        y = Ui.toggle(x, y, w, "Not with F3", r.noDebug, v -> change(p, c -> c.noDebug = v));
        y = dimensions(x, y, w, p, r);
        String here = Session.world();
        if (!here.isEmpty() && (r.worlds.isEmpty() || r.worlds.contains(here))) {
            y = Ui.toggle(x, y, w, "Only on this server", "Now: " + here, r.worlds.contains(here), v -> change(p, c -> {
                if (v) c.worlds.add(here);
                else c.worlds.clear();
            }));
        } else if (!r.worlds.isEmpty()) {
            y = Ui.toggle(x, y, w, "Only on " + String.join(", ", r.worlds), "Turn it off to see the part everywhere", true, v -> change(p, c -> c.worlds.clear()));
            if (!here.isEmpty()) y = Ui.toggle(x, y, w, "On this server too", "Now: " + here, false, v -> change(p, c -> c.worlds.add(here)));
        }
        return y;
    }

    /** Three small switches; all of them on means everywhere. */
    private static int dimensions(int x, int y, int w, HudPart p, HudSettings.When r) {
        Ui.row("hudWhere", x, y, w);
        Gfx.text("In", x + 9, y + 6, Gfx.TEXT);
        float right = x + w - 4;
        for (int i = DIMENSIONS.length - 1; i >= 0; i--) {
            String id = DIMENSIONS[i];
            boolean on = r.dimensions.isEmpty() || r.dimensions.contains(id);
            float bw = Gfx.smallWidth(DIMENSION_NAMES[i]) + 12, left = right - bw;
            float a = Anim.to(Anim.id("hudWhere", i), on ? 1 : 0, 18), over = Anim.on(Anim.id("hudWhereOver", i), Ui.over(left, y + 3, right, y + 17));
            Gfx.pill(left, y + 3, right, y + 17, Gfx.lerpColor(Gfx.lerpColor(Gfx.WELL, Gfx.CARD_HOVER, over), Gfx.ACCENT, a));
            Gfx.smallCentered(DIMENSION_NAMES[i], left + bw / 2, y + 7, Gfx.lerpColor(Gfx.MUTED, Gfx.ON_ACCENT, a));
            Ui.hit(left, y + 3, right, y + 17, () -> change(p, c -> {
                List<String> all = c.dimensions.isEmpty() ? new ArrayList<>(List.of(DIMENSIONS)) : c.dimensions;
                if (!all.remove(id)) all.add(id);
                c.dimensions = all.size() == DIMENSIONS.length ? new ArrayList<>() : all;
            }));
            right = left - 3;
        }
        return y + Ui.ROW + Ui.GAP;
    }

    /** Changes the rule of a part. One that says "always and everywhere" is not kept. */
    private static void change(HudPart p, Consumer<HudSettings.When> change) {
        HudSettings.When r = hud().when.computeIfAbsent(p.id, k -> new HudSettings.When());
        change.accept(r);
        if (r.time == 0 && !r.noTab && !r.noDebug && r.dimensions.isEmpty() && r.worlds.isEmpty()) hud().when.remove(p.id);
        FroschConfig.save();
    }

    // ---------- layouts ----------

    /** The cards of all layouts, and the ways to get new ones. */
    public static int layouts(int x, int y, int w, int columns) {
        List<HudSettings.Layout> own = hud().layouts;
        y = Ui.section(x, y, w, "Ready-made");
        y = cards(x, y, w, columns, Layouts.READY, false) + 2;
        y = Ui.section(x, y, w, "Your layouts");
        if (own.isEmpty()) y = Gfx.wrapSmall("Give the HUD you have right now a name to come back to it later.", x + 1, y + 1, w - 2, Gfx.DIM) + 6;
        else y = cards(x, y, w, columns, own, true);
        NAME.draw(x, y, w - 54);
        Ui.button(x + w - 50, y, 50, 18, "Save", HudRows::save);
        y += 22;
        int half = (w - 4) / 2;
        Ui.button(x, y, half, 18, Icon.SHARE, "Copy code", () -> Ui.copy(Layouts.code(Layouts.now())));
        Ui.button(x + half + 4, y, w - half - 4, 18, Icon.DOWNLOAD, "Use a code", HudRows::paste);
        Ui.tip(x, y, x + half, y + 18, "Your HUD as a text for a friend");
        Ui.tip(x + half + 4, y, x + w, y + 18, "Takes the code you copied");
        return y + 22;
    }

    private static int cards(int x, int y, int w, int columns, List<HudSettings.Layout> all, boolean own) {
        Window window = Minecraft.getInstance().getWindow();
        int gap = 6, cw = (w - (columns - 1) * gap) / columns, ph = Math.round((cw - 8) * window.getGuiScaledHeight() / (float) window.getGuiScaledWidth()), h = ph + 21;
        for (int i = 0; i < all.size(); i++) {
            HudSettings.Layout l = all.get(i);
            int cx = x + i % columns * (cw + gap), cy = y + i / columns * (h + gap);
            if (!Ui.visible(cy, cy + h)) continue;
            boolean on = l.name.equals(hud().layout);
            float a = Ui.surface(Anim.id("hudLayout" + l.name), cx, cy, cx + cw, cy + h, 7, on);
            Layouts.draw(l, cx + 4, cy + 4, cw - 8, ph, on ? 1 : a * 0.5f);
            Gfx.textCentered(Gfx.clip(l.name, cw - 8), cx + cw / 2f, cy + ph + 8, on ? Gfx.ACCENT : Gfx.TEXT);
            if (!l.about.isEmpty()) Ui.tip(cx, cy, cx + cw, cy + h, l.about);
            Ui.hit(cx, cy, cx + cw, cy + h, () -> Layouts.use(l));
            if (!own || !Ui.over(cx, cy, cx + cw, cy + h)) continue;
            Boxes.fill(cx + cw - 40, cy + 5, cx + cw - 5, cy + 22, 6, Gfx.PANEL);
            Ui.iconButton(cx + cw - 39, cy + 5.5f, 16, Icon.SHARE, "Copy it as a text for a friend", () -> Ui.copy(Layouts.code(l)));
            Ui.deleteButton(cx + cw - 23, cy + 4.5f, l, "Delete", () -> {
                hud().layouts.remove(l);
                FroschConfig.save();
            });
        }
        return y + (all.size() + columns - 1) / columns * (h + gap);
    }

    private static void save() {
        Layouts.save(NAME.trimmed());
        NAME.clear();
        Ui.note("Saved as " + hud().layout);
    }

    private static void paste() {
        HudSettings.Layout l = Layouts.read(Minecraft.getInstance().keyboardHandler.getClipboard());
        if (l == null) {
            Ui.note("Copy the code of a HUD first");
            return;
        }
        Layouts.add(l);
        Ui.note("Added " + l.name);
    }

    // ---------- list of parts ----------

    /** One line of the list: picture, name, what it is, a button for its settings and a switch. */
    public static void part(int x, int y, int w, HudPart p, Runnable settings) {
        if (!Ui.visible(y, y + LINE)) return;
        boolean on = p.on();
        float a = Ui.surface(Anim.id("hudLine" + p.id), x, y, x + w, y + LINE - 2, 6, false);
        Gfx.item(p.icon(), x + 5, y + 4, 12);
        Gfx.text(p.title, x + 23, y + 6, on ? Gfx.TEXT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        float at = x + 23 + Gfx.measure(false, Gfx.BODY, p.title) + 8, room = x + w - 54 - at;
        if (room > 40) Gfx.small(Gfx.clipSmall(p.about, room), at, y + 7.3f, Gfx.DIM);
        else if (!p.about.isEmpty()) Ui.tip(x, y, x + w - 50, y + LINE - 2, p.about);
        Ui.switchAt(Anim.id("hudSwitch" + p.id), x + w - 28, y + 4, on);
        Ui.hit(x, y, x + w, y + LINE - 2, () -> {
            p.set(!on);
            hud().layout = "";
            FroschConfig.save();
        });
        Ui.iconButton(x + w - 48, y + 2, 16, Icon.SLIDERS, "Settings and style of this part", settings);
    }
}
