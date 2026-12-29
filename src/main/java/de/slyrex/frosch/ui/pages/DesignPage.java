package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ThemeSettings;
import de.slyrex.frosch.config.ThemeSettings.Own;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Backdrop;
import de.slyrex.frosch.ui.Design;
import de.slyrex.frosch.ui.Design.Part;
import de.slyrex.frosch.ui.Designs;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Mascot;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Sample;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * Colors, shapes, letters and motion of the menu. The menu itself changes at once; the sample on the right
 * also shows the design under the mouse before it is clicked.
 */
public class DesignPage extends Page {
    private static final String[] TABS = {"Designs", "Colors", "Shapes", "Text", "Motion", "Tabs"};
    /** Width of the sample, and of the page that has room for it. */
    private static final int SAMPLE = 192, WIDE = 450;
    /** Window colors: dark ones, then bright ones. */
    private static final int[] TONES = {0x111917, 0x0A0A0B, 0x0D1324, 0x1B1026, 0x220E12, 0x1E1610, 0x1B2129, 0x2C2C2C, 0xF4EFE4, 0xF0F5FA, 0xFCEBF2, 0xE8F5EC, 0xC6C6C6};
    private static final int[] WATERS = {0x3F76E4, 0x1273AA, 0x2FA6A0, 0x8CCBF2, 0x5A14A0, 0x8C4A6E, 0xD4500F, 0xA86E12, 0x333333};
    private static final int[] LEAVES = {0x3F8F2F, 0x86B86B, 0x3FC48F, 0xF2FAFF, 0xDFE3A6, 0xF29BC1, 0x7A2230, 0xD9A62E, 0x6A6A6A};
    private static int tab;

    /** Draws the picture of a choice into a box. */
    private interface Picture {
        void draw(int i, float x1, float y1, float x2, float y2);
    }

    private final Scroll[] lists = new Scroll[TABS.length];
    private final TextField code = new TextField("Paste a design from a friend", 4000).enter(this::take);
    private final String[] blocks = Designs.blockNames();
    /** The design under the mouse in this frame. */
    private Design under;

    public DesignPage() {
        for (int i = 0; i < lists.length; i++) lists[i] = new Scroll();
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        int wanted = Ui.wantedPart();
        if (wanted >= 0 && wanted < TABS.length) tab = wanted;
        Ui.part(tab);
        under = null;
        boolean wide = w() >= WIDE;
        int w = wide ? w() - SAMPLE - 14 : w();
        y = Ui.tabs("designTabs", x1, y, w, TABS, tab, i -> tab = i);
        Scroll list = lists[tab];
        int start = list.begin(x1 - 4, y - 4, x1 + w + 5, bottom + 2) + 4;
        int end = switch (tab) {
            case 1 -> colors(start, w);
            case 2 -> shapes(start, w);
            case 3 -> texts(start, w);
            case 4 -> motion(start, w);
            case 5 -> navigation(start, w);
            default -> designs(start, w);
        };
        Ui.found(list);
        list.end(start - 4, end + 6);
        if (wide) sample(x2 - SAMPLE, top);
        return bottom;
    }

    // ---------- the sample ----------

    private void sample(int x, int y) {
        Design d = under != null ? under : Design.now();
        int room = bottom - y - 28, high = Math.min(112, room * 2 / 5);
        Sample.window(d, x, y, x2, y + high);
        Sample.widgets(d, x, y + high + 8, SAMPLE, bottom - 28);
        actions(x, bottom - 20, SAMPLE);
    }

    private void actions(int x, int y, int w) {
        int bw = (w - 8) / 3;
        if (Designs.canUndo()) Ui.button(x, y, bw, 20, Icon.UNDO, "Undo", Designs::undo);
        else {
            Gfx.outline(x, y, x + bw, y + 20, 6, Gfx.STROKE_SOFT);
            Gfx.textCentered("Undo", x + bw / 2f, y + 6, Gfx.DIM);
        }
        Ui.button(x + bw + 4, y, bw, 20, Icon.DICE, "Random", Designs::random);
        Ui.button(x + 2 * bw + 8, y, w - 2 * bw - 8, 20, Icon.SHARE, "Share", () -> Ui.copy(Designs.code("", Design.now())));
        Ui.tip(x + 2 * bw + 8, y, x + w, y + 20, "Copies a code for this design. Friends paste it below their own designs");
    }

    // ---------- designs ----------

    private int designs(int y, int w) {
        if (w() < WIDE) {
            actions(x1, y, w);
            y += 28;
        }
        List<Designs.Preset> all = Designs.presets();
        int cols = Math.max(2, (w + 8) / 106), h = 72;
        float cw = (w - 8f * (cols - 1)) / cols;
        for (int i = 0; i < all.size(); i++) {
            float x = x1 + i % cols * (cw + 8);
            int cy = y + i / cols * (h + 8);
            if (Ui.visible(cy, cy + h)) preset(all.get(i), x, cy, cw, h);
        }
        y += (all.size() + cols - 1) / cols * (h + 8) + 4;

        List<Own> own = Designs.own();
        y = Ui.section(x1, y, w, "Your designs", "Save this one", () -> rename(Designs.save(), x1 + w - 160, top + 40));
        if (own.isEmpty()) y = Ui.empty(x1, y, w, Icon.SAVE, "Save the design you like, then you can always come back to it");
        int columns = w >= 400 ? 2 : 1, ow = (w - 8 * (columns - 1)) / columns;
        for (int i = 0; i < own.size(); i++) {
            int cy = y + i / columns * 44;
            if (Ui.visible(cy, cy + 40)) own(own.get(i), x1 + i % columns * (ow + 8), cy, ow);
        }
        y += (own.size() + columns - 1) / columns * 44 + 2;
        code.draw(x1, y, w - 56);
        Ui.primary(x1 + w - 50, y, 50, 18, "Add", this::take);
        return y + 20;
    }

    private void preset(Designs.Preset p, float x, int y, float w, int h) {
        boolean on = Designs.active(p.design());
        if (Ui.over(x, y, x + w, y + h)) under = p.design();
        Ui.surface(Anim.id("preset" + p.name()), x, y, x + w, y + h, 8, on);
        Sample.window(p.design(), x + 3, y + 3, x + w - 3, y + h - 15);
        Gfx.centered(on, Gfx.SMALL, p.name(), x + w / 2, y + h - 11.5f, on ? Gfx.ACCENT : Gfx.TEXT);
        Ui.hit(x, y, x + w, y + h, () -> Designs.use(p.design()));
    }

    private void own(Own o, int x, int y, int w) {
        Design d = Designs.of(o);
        if (Ui.over(x, y, x + w, y + 40)) under = d;
        Ui.surface(Anim.id("own" + o.name, y), x, y, x + w, y + 40, 8, Designs.active(d));
        Sample.window(d, x + 3, y + 3, x + 63, y + 37);
        Ui.hit(x, y, x + w, y + 40, () -> Designs.use(o));
        Gfx.text(Gfx.clip(o.name, w - 78), x + 70, y + 7, Gfx.TEXT);
        Ui.iconButton(x + 67, y + 20, 18, Icon.PENCIL, "Rename", () -> rename(o, x + 67, y + 40));
        Ui.iconButton(x + 87, y + 20, 18, Icon.SHARE, "Copy a code for friends", () -> Ui.copy(Designs.code(o.name, d)));
        Ui.deleteButton(x + 107, y + 20, o, "Delete", () -> Designs.delete(o));
    }

    private void rename(Own o, int x, int y) {
        TextField field = new TextField("Name", 24, s -> {
            if (!s.isBlank()) o.name = s.strip();
        }).enter(Ui::closePopup).set(o.name);
        Ui.popup(new Ui.Popup() {
            @Override
            public int width() {
                return 160;
            }

            @Override
            public int height() {
                return 32;
            }

            @Override
            public void draw(int px, int py) {
                field.draw(px + 7, py + 7, 146);
            }
        }, x, y);
        Ui.focus(field);
        field.selectAll();
    }

    private void take() {
        if (code.isEmpty()) return;
        boolean fine = Designs.take(code.get());
        Ui.note(fine ? "Added" : "This is no design code");
        if (fine) code.clear();
    }

    // ---------- settings ----------

    private int colors(int y, int w) {
        FroschConfig c = FroschConfig.get();
        ThemeSettings t = c.theme;
        y = accents(y, w);
        y = Ui.choice(x1, y, w, "Second color", new String[]{"Off", "Right", "Down", "Corner"}, t.blend, v -> t.blend = v);
        if (t.blend > 0) y = Ui.color(x1, y, w, "Runs into", t.second, Gfx.ACCENTS, v -> t.second = v);
        y = Ui.section(x1, y + 4, w, "Window");
        y = Ui.color(x1, y, w, "Color of the window", t.base, TONES, v -> t.base = v);
        y = blocks(y, w);
        if (t.pattern > 0) y = Ui.slider(x1, y, w, "Strength of the block", t.grain, 5, 60, 5, " %", v -> t.grain = v);
        y = Ui.slider(x1, y, w, "Solid window", t.opacity, 40, 100, 5, " %", v -> t.opacity = v);
        y = Ui.slider(x1, y, w, "Darkness behind it", t.darkness, v -> t.darkness = v);
        return Ui.toggle(x1, y, w, "Blur behind it", "How much is in Minecraft's accessibility settings", t.blur, v -> t.blur = v);
    }

    /** The accent colors as big drops, and one for an own color. */
    private int accents(int y, int w) {
        FroschConfig c = FroschConfig.get();
        int n = Gfx.ACCENTS.length + 1, h = 44;
        Ui.card(x1, y, x1 + w, y + h);
        Ui.known("Accent color", x1, y, w, h);
        float step = (w - 12) / (float) n;
        boolean known = false;
        for (int color : Gfx.ACCENTS) known |= color == (c.accent & 0xFFFFFF);
        for (int i = 0; i < n; i++) {
            boolean own = i == n - 1, on = own ? !known : Gfx.ACCENTS[i] == (c.accent & 0xFFFFFF);
            int color = own ? known ? Gfx.PANEL & 0xFFFFFF : c.accent & 0xFFFFFF : Gfx.ACCENTS[i];
            float cx = x1 + 6 + step * (i + 0.5f), cy = y + 17;
            boolean hover = Ui.over(cx - step / 2, y, cx + step / 2, y + h);
            float r = Anim.spring(Anim.id("theme", i), on ? 10 : hover ? 9.5f : 7.5f, 420, 14);
            Gfx.glow(cx, cy, 22, 22, Gfx.alpha(0xFF000000 | color, 0.45f * Anim.on(Anim.id("themeGlow", i), hover || on)));
            Gfx.round(cx - r, cy - r, cx + r, cy + r, r, r, 0xFF000000 | Gfx.mix(color, 0xFFFFFF, own && known ? 0 : 0.25f), 0xFF000000 | Gfx.mix(color, 0x000000, own && known ? 0 : 0.12f));
            if (own && known) {
                Gfx.outline(cx - r, cy - r, cx + r, cy + r, r, 0.8f, Gfx.MUTED);
                Icon.PLUS.draw(cx, cy, 9, Gfx.MUTED);
            }
            float check = Anim.spring(Anim.id("themeCheck", i), on ? 1 : 0, 480, 15);
            if (check > 0.05f) Icon.CHECK.draw(cx, cy, 11 * check, Gfx.luminance(color) > 0.35f ? 0xFF08140D : 0xFFFFFFFF);
            Gfx.smallCentered(Gfx.clipSmall(own ? "Own" : Gfx.ACCENT_NAMES[i], step - 1), cx, y + 32, on ? Gfx.TEXT : Gfx.MUTED);
            Ui.hit(cx - step / 2, y, cx + step / 2, y + h, () -> {
                if (own) Ui.pick(c.accent, cx - 110, y + h + 2, v -> c.accent = Math.max(1, v));
                else c.accent = color;
                FroschConfig.save();
            });
        }
        return y + h + 6;
    }

    /** Small pictures of the blocks that can shine through the window. */
    private int blocks(int y, int w) {
        ThemeSettings t = FroschConfig.get().theme;
        int n = blocks.length, cols = Math.min(n, (w - 10) / 24), rows = (n + cols - 1) / cols, h = 14 + rows * 24;
        Ui.card(x1, y, x1 + w, y + h);
        Ui.known("Block behind the window", x1, y, w, h);
        Gfx.small("Block behind the window: " + blocks[Math.floorMod(t.pattern, n)].toLowerCase(java.util.Locale.ROOT), x1 + 9, y + 5, Gfx.MUTED);
        float step = (w - 10) / (float) cols;
        for (int i = 0; i < n; i++) {
            float cx = x1 + 5 + step * (i % cols + 0.5f), cy = y + 24 + i / cols * 24;
            boolean on = i == t.pattern, over = Ui.over(cx - step / 2, cy - 12, cx + step / 2, cy + 12);
            float r = Anim.spring(Anim.id("block", i), over ? 9.5f : 8, 420, 16);
            Sample.block(i, cx - r, cy - r, cx + r, cy + r);
            if (on || over) Gfx.outline(cx - r - 2, cy - r - 2, cx + r + 2, cy + r + 2, 4, 1.2f, on ? Gfx.ACCENT : Gfx.STROKE);
            if (over) Ui.tooltip(blocks[i]);
            int pick = i;
            Ui.hit(cx - step / 2, cy - 12, cx + step / 2, cy + 12, () -> set(() -> t.pattern = pick));
        }
        return y + h + Ui.GAP;
    }

    private int shapes(int y, int w) {
        ThemeSettings t = FroschConfig.get().theme;
        Design now = Design.now();
        y = pictures(y, w, "Corners", new String[]{"Square", "Slight", "Soft", "Round"}, t.roundness, 48, (i, a, b, c, d) -> Sample.shape(now.with(Part.ROUNDNESS, i), a + 8, b + 4, c - 8, d - 2), v -> t.roundness = v);
        y = pictures(y, w, "Edges", new String[]{"None", "Thin line", "Pixel"}, t.edges, 48, (i, a, b, c, d) -> Sample.shape(now.with(Part.EDGES, i), a + 8, b + 4, c - 8, d - 2), v -> t.edges = v);
        y = Ui.section(x1, y, w, "Sizes");
        y = Ui.choice(x1, y, w, "Window size", new String[]{"Small", "Normal", "Big", "Full"}, t.window, v -> t.window = v);
        y = Ui.choice(x1, y, w, "Rows", new String[]{"Compact", "Normal", "Airy"}, t.rows, v -> t.rows = v);
        return Ui.toggle(x1, y, w, "Shadows", t.shadows, v -> t.shadows = v);
    }

    private int texts(int y, int w) {
        ThemeSettings t = FroschConfig.get().theme;
        String[] kinds = {"Smooth", "Pixel"};
        Picture letters = (i, a, b, c, d) -> Sample.letters(i == 1, (a + c) / 2, (b + d) / 2);
        y = pictures(y, w, "Headings", kinds, t.pixelHeadings ? 1 : 0, 48, letters, v -> t.pixelHeadings = v == 1);
        y = pictures(y, w, "Texts", kinds, t.pixelTexts ? 1 : 0, 48, letters, v -> t.pixelTexts = v == 1);
        y = Ui.slider(x1, y, w, "Text size", t.textSize, 90, 115, 5, " %", v -> t.textSize = v);
        y = Ui.toggle(x1, y, w, "Shadow below texts", "Like in Minecraft. Bright windows do not need it", t.textShadow, v -> t.textShadow = v);
        return Gfx.wrapSmall("The text size is for the smooth letters. Pixel letters are only sharp in their own size.", x1 + 2, y + 2, w - 4, Gfx.MUTED);
    }

    private int motion(int y, int w) {
        FroschConfig c = FroschConfig.get();
        ThemeSettings t = c.theme;
        y = Ui.toggle(x1, y, w, "Animations", c.uiAnimations, v -> c.uiAnimations = v);
        if (c.uiAnimations) {
            y = Ui.slider(x1, y, w, "Speed", t.speed, 50, 200, 10, " %", v -> t.speed = v);
            y = Ui.choice(x1, y, w, "New page", new String[]{"Slides", "Fades", "Grows", "At once"}, t.change, v -> t.change = v);
            y = Ui.toggle(x1, y, w, "Water waves", "Rings from clicks, and waves in the pond", t.waves, v -> t.waves = v);
        }
        y = Ui.toggle(x1, y, w, "Light at the mouse", t.spot, v -> t.spot = v);
        int[] all = Backdrop.choices();
        String[] names = new String[all.length];
        int picked = 0;
        for (int i = 0; i < all.length; i++) {
            names[i] = Backdrop.name(all[i]);
            if (all[i] == t.backdrop) picked = i;
        }
        y = pictures(y + 2, w, "Around the window", names, picked, 48, (i, a, b, e, f) -> Sample.backdrop(all[i], a, b, e, f), v -> t.backdrop = all[v]);
        if (t.backdrop > 0) y = Ui.slider(x1, y, w, "How many", t.amount, 5, 100, 5, " %", v -> t.amount = v);
        y = Ui.section(x1, y + 2, w, "Sound");
        y = Ui.toggle(x1, y, w, "Click sounds", c.uiSounds, v -> c.uiSounds = v);
        if (!c.uiSounds) return y;
        y = Ui.choice(x1, y, w, "Sound", Ui.CLICK_NAMES, t.clickSound, v -> {
            t.clickSound = v;
            Ui.sound();
        });
        return Ui.slider(x1, y, w, "Volume", t.clickVolume, v -> t.clickVolume = v);
    }

    private int navigation(int y, int w) {
        ThemeSettings t = FroschConfig.get().theme;
        Design now = Design.now();
        y = pictures(y, w, "Place of the tabs", new String[]{"Pond", "Left side", "On top"}, t.navigation, 82, (i, a, b, c, d) -> Sample.window(now.with(Part.NAVIGATION, i), a, b, c, d), v -> t.navigation = v);
        int[] who = Mascot.choices();
        String[] names = new String[who.length];
        int picked = 0;
        for (int i = 0; i < who.length; i++) {
            names[i] = Mascot.NAMES[who[i]];
            if (who[i] == t.mascot) picked = i;
        }
        y = pictures(y, w, "Who sits on the open tab", names, picked, 44, (i, a, b, c, d) -> {
            if (who[i] == Mascot.NONE) Icon.CLOSE.draw((a + c) / 2, (b + d) / 2, 9, Gfx.DIM);
            else Mascot.picture(who[i], (a + c) / 2, d - 1, 2);
        }, v -> t.mascot = who[v]);
        if (t.navigation != 0) return y;
        y = Ui.section(x1, y, w, "Pond");
        y = auto(y, w, "Water", t.water, 0x1D5348, WATERS, v -> t.water = v);
        return auto(y, w, "Lily pads", t.pads, 0x3F9F66, LEAVES, v -> t.pads = v);
    }

    /** A color that can also be left to the theme (-1). */
    private int auto(int y, int w, String label, int value, int usual, int[] colors, IntConsumer set) {
        int bw = 46;
        Ui.color(x1, y, w - bw - 4, label, value < 0 ? usual : value, colors, set);
        int x = x1 + w - bw;
        long id = Anim.id("auto" + label);
        float a = Ui.surface(id, x, y, x + bw, y + Ui.ROW, 6, value < 0);
        Gfx.textCentered("Auto", x + bw / 2f, y + (Ui.ROW - 8) / 2f, value < 0 ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Ui.tip(x, y, x + bw, y + Ui.ROW, "Takes a color that fits to the accent color");
        Ui.hit(x, y, x + bw, y + Ui.ROW, () -> set(() -> set.accept(-1)));
        return y + Ui.ROW + Ui.GAP;
    }

    // ---------- big buttons with pictures ----------

    /** A heading and one button per choice, each with a small picture. */
    private int pictures(int y, int w, String label, String[] names, int index, int h, Picture picture, IntConsumer set) {
        int head = y;
        y = Ui.section(x1, y, w, label);
        int n = names.length, fit = Math.max(2, (w + 6) / 60), rows = (n + fit - 1) / fit, cols = (n + rows - 1) / rows;
        float cw = (w - 6f * (cols - 1)) / cols;
        for (int i = 0; i < n; i++) {
            float x = x1 + i % cols * (cw + 6);
            int cy = y + i / cols * (h + 6), pick = i;
            if (!Ui.visible(cy, cy + h)) continue;
            boolean on = i == index;
            Ui.surface(Anim.id("picture" + label, i), x, cy, x + cw, cy + h, 7, on);
            picture.draw(i, x + 4, cy + 4, x + cw - 4, cy + h - 13);
            Gfx.smallCentered(Gfx.clipSmall(names[i], cw - 4), x + cw / 2, cy + h - 10.5f, on ? Gfx.ACCENT : Gfx.MUTED);
            Ui.hit(x, cy, x + cw, cy + h, () -> set(() -> set.accept(pick)));
        }
        y += rows * (h + 6);
        Ui.known(label, x1, head, w, y - head - 6);
        return y + 2;
    }

    private static void set(Runnable change) {
        change.run();
        FroschConfig.save();
    }

    // ---------- card ----------

    /** The small moving picture on the card of this page: all designs go by like on a belt. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float h = (y2 - y1) * 0.74f, w = h * 1.75f, step = w + 6, at = t * 9;
        List<Designs.Preset> all = Designs.presets();
        int first = (int) Math.floor(at / step);
        float x = x1 + 8 - at + first * step, y = (y1 + y2 - h) / 2;
        for (int i = first; x < x2; i++, x += step) Sample.window(all.get(Math.floorMod(i, all.size())).design(), x, y, x + w, y + h);
    }
}
