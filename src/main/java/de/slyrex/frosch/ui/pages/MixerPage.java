package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.art.Art;
import de.slyrex.frosch.feature.TextureMixer;
import de.slyrex.frosch.feature.TextureMixer.Category;
import de.slyrex.frosch.feature.TextureMixer.Preview;
import de.slyrex.frosch.feature.TextureMixer.Style;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Preview3D;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.util.Util;

import java.util.List;

/** Texture mixer: a style for every item, from Frosch originals, Slyrex effects, colors or the player's packs. */
public class MixerPage extends Page {
    private static final String[] FILTERS = {"All", "Original", "Slyrex", "Colors", "Crew", "Packs"};
    private static final int SET_H = 22;
    private static int category, filter;
    private static boolean scanned;
    private final Scroll list = new Scroll(), grid = new Scroll();

    public MixerPage() {
        if (scanned || TextureMixer.scanning()) return;
        scanned = true;
        TextureMixer.scanAsync();
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public boolean enter() {
        TextureMixer.buildAsync();
        return true;
    }

    @Override
    public int render(int y) {
        category = Math.max(0, Math.min(category, TextureMixer.CATEGORIES.size() - 1));
        Category cat = TextureMixer.CATEGORIES.get(category);
        // a small window has no room for the preview: the sets move into the list
        boolean narrow = w() < 440;
        int side = w() >= 560 ? 146 : 120;
        categories(y, side, narrow);
        styles(cat, x1 + side + 10, y, narrow ? x2 : x2 - side - 10, narrow);
        if (!narrow) preview(cat, x2 - side, y, side);
        return bottom;
    }

    // ---------- list of items ----------

    private void categories(int y, int w, boolean sets) {
        int right = x1 + w;
        Ui.card(x1, y, right, bottom);
        int start = list.begin(x1 + 4, y + 3, right - 6, bottom - 3), ly = start + 2;
        if (sets) {
            Gfx.smallBold("Frosch sets", x1 + 9, ly + 3, Gfx.MUTED);
            ly = sets(x1 + 5, ly + 14, w - 13, 1) + 4;
        }
        String group = "";
        for (int i = 0; i < TextureMixer.CATEGORIES.size(); i++) {
            Category c = TextureMixer.CATEGORIES.get(i);
            if (!c.group().equals(group)) {
                group = c.group();
                Gfx.smallBold(group, x1 + 9, ly + 4, Gfx.MUTED);
                ly += 15;
            }
            if (Ui.visible(ly, ly + 20)) category(i, c, x1 + 5, ly, right - 8);
            ly += 21;
        }
        list.end(start, ly + 2);
    }

    private void category(int i, Category c, int x, int y, int right) {
        boolean on = i == category;
        long id = Anim.id("mix" + c.id());
        float a = Anim.on(id, Ui.over(x, y, right, y + 20)), lit = Anim.to(id + 1, on ? 1 : 0, 16), size = Anim.spring(id + 2, a > 0.5f ? 17.5f : 15, 420, 16);
        Gfx.round(x, y, right, y + 20, 6, Gfx.lerpColor(Gfx.alpha(Gfx.CARD_HOVER, a), Gfx.ACCENT_BG, lit));
        if (lit > 0.01f) Gfx.pill(x - 1, y + 10 - 5 * lit, x + 1, y + 10 + 5 * lit, Gfx.ACCENT);
        Gfx.item(c.stack(), x + 11 - size / 2, y + 10 - size / 2, size);
        String kind = kind(TextureMixer.selected(c));
        Gfx.smallRight(kind, right - 6, y + 7, color(kind));
        Gfx.text(Gfx.clip(c.name(), right - x - 32 - Gfx.smallWidth(kind)), x + 23, y + 6, Gfx.lerpColor(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a), Gfx.TEXT, lit));
        Ui.hit(x, y, right, y + 20, () -> {
            category = i;
            grid.top();
        });
    }

    /** Where a style comes from, in one word. */
    private static String kind(String style) {
        if (style.startsWith("orig:") || style.startsWith("sun:")) return "Original";
        if (style.startsWith("fx:")) return "Slyrex";
        if (style.startsWith("tint:") || style.startsWith("grad:")) return "Color";
        return style.equals("vanilla") ? "" : style.startsWith("pack:crew:") ? "Crew" : "Pack";
    }

    private static int color(String badge) {
        return switch (badge) {
            case "Original" -> Gfx.ACCENT;
            case "Slyrex" -> 0xFFC9A8FF;
            case "Color" -> 0xFFFF9DBD;
            case "Crew" -> 0xFFFFA27A;
            case "Starter" -> 0xFF8FDBFF;
            case "Minecraft", "" -> Gfx.MUTED;
            default -> Gfx.GOLD;
        };
    }

    // ---------- styles of the chosen item ----------

    private static boolean fits(Style s) {
        return s.id().equals("vanilla") || switch (filter) {
            case 1 -> s.badge().equals("Original");
            case 2 -> s.badge().equals("Slyrex");
            case 3 -> s.badge().equals("Color");
            case 4 -> s.badge().equals("Crew");
            case 5 -> s.badge().equals("Your pack") || s.badge().equals("Starter");
            default -> true;
        };
    }

    private void styles(Category cat, int x, int y, int right, boolean narrow) {
        List<Style> all = TextureMixer.styles(cat), shown = all.stream().filter(MixerPage::fits).toList();
        int w = right - x, tools = right;
        if (narrow) {
            apply(right - 62, y, 62, 18, TextureMixer.pending() ? "Apply" : "Applied");
            tools = tools(right - 62 - 76, y) - 4;
        } else {
            tools -= Gfx.smallWidth(all.size() + " styles") + 6;
            Gfx.smallRight(all.size() + " styles", right, y + 6, Gfx.MUTED);
        }
        Gfx.text(true, 11, Gfx.clip(cat.name(), tools - x, true, 11), x, y + 3, Gfx.TEXT);
        y += 22;
        if (w >= 232) y = Ui.tabs("mixFilter", x, y, w, FILTERS, filter, this::filter);
        else y = Ui.choice(x, y, w, "", FILTERS, filter, this::filter);

        int cols = Math.max(2, (w + 6) / 62), h = 70;
        int start = grid.begin(x - 3, y - 3, right + 2, bottom), gy = start + 3;
        float tw = (w - 4 - 6 * (cols - 1)) / (float) cols;
        String chosen = TextureMixer.selected(cat);
        float t = Anim.fresh("mixList", cat.id() + filter, 0.35f);
        for (int i = 0; i < shown.size(); i++) {
            Style st = shown.get(i);
            float tx = x + i % cols * (tw + 6);
            int ty = gy + i / cols * (h + 6);
            if (Ui.visible(ty, ty + h)) style(cat, st, tx, ty, tw, h, st.id().equals(chosen), Anim.wave(t, i % cols + i / cols));
        }
        grid.end(start, gy + (shown.size() + cols - 1) / cols * (h + 6));
    }

    private void filter(int i) {
        filter = i;
        grid.top();
    }

    private void style(Category cat, Style st, float x, int y, float w, int h, boolean chosen, float in) {
        long id = Anim.id("style" + cat.id() + st.id());
        int color = color(st.badge());
        float a = Ui.surface(id, x, y, x + w, y + h, 7, chosen), grow = Anim.spring(id + 5, a > 0.5f ? 1.16f : 1, 400, 14), cx = x + w / 2, cy = y + 34;
        float old = Gfx.fade(in);
        Gfx.glow(cx, cy, 30, 24, Gfx.alpha(color, chosen ? 0.22f : 0.18f * a));
        Gfx.push();
        Gfx.zoom(grow * (0.6f + 0.4f * in), cx, cy);
        picture(cat, st.id(), cx, cy, 36, Math.min(w - 8, 48), 32);
        Gfx.pop();
        Gfx.small(st.badge(), x + 6, y + 5, Gfx.alpha(color, 0.9f));
        Gfx.small(Gfx.clipSmall(st.name(), w - 11), x + 6, y + h - 12, chosen ? Gfx.ACCENT : Gfx.TEXT);
        Gfx.unfade(old);
        if (Gfx.smallWidth(st.name()) > w - 11) Ui.tip(x, y, x + w, y + h, st.name());
        float check = Anim.spring(id + 6, chosen ? 1 : 0, 480, 15);
        if (check > 0.05f) {
            Gfx.circle(x + w - 9, y + 9, 5 * check, Gfx.ACCENT);
            Icon.CHECK.draw(x + w - 9, y + 9, 7 * check, Gfx.ON_ACCENT);
        }
        Ui.hit(x, y, x + w, y + h, () -> {
            TextureMixer.select(cat, st.id());
            Anim.kick(Anim.id("mixPreview"), 9);
        });
    }

    /** The item the way it looks in the game, or its flat texture. */
    private static void picture(Category cat, String style, float cx, float cy, int size, float maxW, float maxH) {
        if (Preview3D.draw(cat, style, cx, cy, size)) return;
        Preview p = TextureMixer.preview(cat, style);
        if (p != null) flat(p, cx, cy, maxW, maxH);
        else Gfx.item(cat.stack(), cx - size / 3f, cy - size / 3f, size / 1.5f);
    }

    /** A texture centered on a point; enlarged by whole steps, so the pixels stay sharp. */
    private static void flat(Preview p, float cx, float cy, float maxW, float maxH) {
        float k = Math.min(maxW / p.w(), maxH / p.h());
        if (k >= 1) k = (float) Math.floor(k);
        float w = p.w() * k, h = p.h() * k;
        Gfx.image(p.id(), cx - w / 2, cy - h / 2, w, h, 0, p.v(), p.w(), p.h(), p.w(), p.texH(), Gfx.alpha(0xFFFFFFFF, p.seen()));
    }

    // ---------- preview and buttons ----------

    private void preview(Category cat, int x, int y, int w) {
        String style = TextureMixer.selected(cat);
        int h = Math.max(84, Math.min(120, bottom - y - 158));
        float cx = x + w / 2f, cy = y + (h - 14) / 2f + 1;
        Gfx.round(x, y, x + w, y + h, 8, Gfx.WELL);
        Gfx.outline(x, y, x + w, y + h, 8, Gfx.STROKE_SOFT);
        Gfx.glow(cx, cy, w * 0.48f, h * 0.45f, Gfx.alpha(color(kind(style)), 0.2f));
        Gfx.push();
        Gfx.zoom(Anim.spring("mixPreview", 1), cx, cy);
        picture(cat, style, cx, cy, h - 28, w - 16, h - 24);
        Gfx.pop();
        String name = "Vanilla";
        for (Style s : TextureMixer.styles(cat)) if (s.id().equals(style)) name = s.name();
        Gfx.textCentered(Gfx.clip(name, w - 10), cx, y + h - 13, Gfx.TEXT);
        y += h + 6;
        apply(x, y, w, 20, TextureMixer.pending() ? "Apply changes" : "Applied");
        tools(x + (w - 76) / 2, y + 23);
        y += 45;
        Gfx.smallBold("Frosch sets", x + 1, y, Gfx.MUTED);
        y = sets(x, y + 11, w, 2) + 2;
        Ui.clip(x, y, x + w, bottom);
        Gfx.wrapSmall(TextureMixer.status(), x + 1, y, w - 2, Gfx.ACCENT);
        Ui.unclip();
    }

    private static void apply(int x, int y, int w, int h, String label) {
        if (TextureMixer.building()) Ui.busyButton(x, y, w, h, "Applying", -1);
        else if (TextureMixer.pending()) Ui.primary(x, y, w, h, label, TextureMixer::buildAsync);
        else Ui.button(x, y, w, h, Icon.CHECK, label, TextureMixer::buildAsync);
        Ui.tip(x, y, x + w, y + h, TextureMixer.pending() ? "Also happens when you close the menu" : "Click to build the pack again");
    }

    /** Four small buttons in a row, 76 wide. Returns x. */
    private static int tools(int x, int y) {
        Ui.iconButton(x, y, 18, Icon.UNDO, "Everything back to vanilla", TextureMixer::resetAll);
        Ui.iconButton(x + 19, y, 18, Icon.FOLDER, "Open the resource pack folder", () -> Util.getPlatform().openPath(mc().getResourcePackDirectory()));
        Ui.iconButton(x + 38, y, 18, Icon.REFRESH, "Look for new packs", TextureMixer::scanAsync);
        Ui.iconButton(x + 57, y, 18, Icon.TRASH, "Delete packs that are there twice", TextureMixer::removeDuplicatePacksAsync);
        return x;
    }

    /** One button per Frosch set; a click gives every item the style of the set. Returns the y below them. */
    private static int sets(int x, int y, int w, int cols) {
        int n = Art.THEMES.size();
        float bw = (w - 4 * (cols - 1)) / (float) cols;
        for (int i = 0; i < n; i++) {
            Art.Theme t = Art.THEMES.get(i);
            float bx = x + i % cols * (bw + 4);
            int by = y + i / cols * (SET_H + 4), color = 0xFF000000 | t.color();
            boolean on = TextureMixer.themeActive(t.id());
            long id = Anim.id("set" + t.id());
            float a = Anim.on(id, Ui.over(bx, by, bx + bw, by + SET_H)), grow = Anim.spring(id + 1, a > 0.5f ? 1.2f : 1, 420, 15);
            Gfx.round(bx, by, bx + bw, by + SET_H, 6, on ? Gfx.alpha(color, 0.25f) : Gfx.lerpColor(Gfx.CARD, Gfx.alpha(color, 0.16f), a));
            Gfx.outline(bx, by, bx + bw, by + SET_H, 6, Gfx.lerpColor(Gfx.STROKE_SOFT, color, on ? 1 : 0.8f * a));
            Preview icon = icon(t);
            Gfx.push();
            Gfx.zoom(grow, bx + 12, by + SET_H / 2f);
            if (icon != null) flat(icon, bx + 12, by + SET_H / 2f, 16, 16);
            else Gfx.circle(bx + 12, by + SET_H / 2f, 4, color);
            Gfx.pop();
            Gfx.small(Gfx.clipSmall(t.name(), bw - 26), bx + 22, by + SET_H / 2f - 3, on ? color : Gfx.TEXT);
            Ui.tip(bx, by, bx + bw, by + SET_H, t.name() + ": " + t.about() + ". Click to give every item this style.");
            Ui.hit(bx, by, bx + bw, by + SET_H, () -> {
                TextureMixer.applyTheme(t.id());
                Anim.kick(Anim.id("mixPreview"), 9);
            });
        }
        return y + (n + cols - 1) / cols * (SET_H + 4);
    }

    /** The totem of a set is its picture. */
    private static Preview icon(Art.Theme theme) {
        for (Art.Design d : Art.inTheme(theme.id())) {
            if (!d.category().equals("totem")) continue;
            for (Category c : TextureMixer.CATEGORIES) if (c.id().equals("totem")) return TextureMixer.preview(c, "orig:" + d.id());
        }
        return null;
    }
}
