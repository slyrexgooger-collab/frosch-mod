package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.art.Art;
import de.slyrex.frosch.art.Dye;
import de.slyrex.frosch.feature.StarterPacks;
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
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Texture mixer: a style for every thing of the game, from Frosch originals, effects, colors or packs. */
public class MixerPage extends Page {
    private static final String[] FILTERS = {"All", "Crew", "Original", "Effects", "Colors", "Packs"};
    private static final int SET_H = 22, ROW = 21;
    private static final TextField SEARCH = new TextField("Search", 24).icon(Icon.SEARCH);
    /** The chosen thing and the group that is open in the list. */
    private static String thing = "end_crystal", open = "Crystal PvP";
    private static int filter;
    private static boolean scanned;
    /** The palette the effects are painted in. It follows the own colors with a little delay, so that dragging the color picker stays smooth. */
    private static int dark, light, nextDark, nextLight;
    private static long changed;
    private final Scroll list = new Scroll(), grid = new Scroll();
    private List<Style> shown = List.of();
    private String shownFor = "";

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
        settle();
        Category cat = TextureMixer.category(thing);
        // a small window has no room for the preview: the sets move into the list
        boolean narrow = w() < 440;
        int side = w() >= 560 ? 146 : 120;
        things(y, side, narrow);
        styles(cat, x1 + side + 10, y, narrow ? x2 : x2 - side - 10, narrow);
        if (!narrow) preview(cat, x2 - side, y, side);
        return bottom;
    }

    private static void settle() {
        FroschConfig c = FroschConfig.get();
        if (c.mixDark != nextDark || c.mixLight != nextLight) {
            nextDark = c.mixDark;
            nextLight = c.mixLight;
            // the very first time and a click on a palette count at once
            changed = dark == light ? 0 : Anim.millis();
        }
        if (Anim.millis() - changed > 250) {
            dark = nextDark;
            light = nextLight;
        }
    }

    // ---------- list of things ----------

    private void things(int y, int w, boolean sets) {
        int right = x1 + w;
        Ui.card(x1, y, right, bottom);
        SEARCH.draw(x1 + 5, y + 5, w - 10);
        int start = list.begin(x1 + 4, y + 27, right - 6, bottom - 3), ly = start + 2;
        String find = SEARCH.trimmed().toLowerCase(Locale.ROOT);
        if (sets && find.isEmpty()) {
            Gfx.smallBold("Frosch sets", x1 + 9, ly + 3, Gfx.MUTED);
            ly = sets(x1 + 5, ly + 14, w - 13, 1) + 4;
        }
        List<Category> all = TextureMixer.CATEGORIES;
        if (!find.isEmpty()) {
            int from = ly;
            // names with a word that starts with the typed letters come first
            for (boolean first : new boolean[]{true, false}) {
                for (Category c : all) {
                    String name = (" " + c.name() + " " + c.group() + " " + c.id()).toLowerCase(Locale.ROOT);
                    if (!name.contains(find) || name.contains(" " + find) != first) continue;
                    thing(c, x1 + 5, ly, right - 8);
                    ly += ROW;
                }
            }
            if (ly == from) Gfx.small("Nothing found", x1 + 10, ly + 5, Gfx.DIM);
        } else for (int i = 0; i < all.size(); ) {
            int end = i, changes = 0;
            String group = all.get(i).group();
            while (end < all.size() && all.get(end).group().equals(group)) if (!TextureMixer.selected(all.get(end++)).equals("vanilla")) changes++;
            boolean on = group.equals(open);
            group(group, end - i, changes, on, x1 + 5, ly, right - 8);
            ly += ROW;
            float out = Anim.to(Anim.id("mixGroup" + group), on ? 1 : 0, 16);
            int h = Math.round((end - i) * ROW * out);
            if (h > 0) {
                Ui.clip(x1, ly, right, ly + h);
                for (int k = i, cy = ly + h - (end - i) * ROW; k < end; k++, cy += ROW) thing(all.get(k), x1 + 5, cy, right - 8);
                Ui.unclip();
            }
            ly += h;
            i = end;
        }
        list.end(start, ly + 2);
    }

    /** A group; a click opens it and closes the one that was open. */
    private void group(String name, int size, int changes, boolean on, int x, int y, int right) {
        if (!Ui.visible(y, y + ROW)) return;
        long id = Anim.id("mixHead" + name);
        float a = Anim.on(id, Ui.over(x, y, right, y + 20)), turn = Anim.spring(id + 1, on ? 90 : 0, 300, 24);
        if (a > 0.01f) Gfx.round(x, y, right, y + 20, 6, Gfx.alpha(Gfx.CARD_HOVER, a));
        Gfx.push();
        Gfx.turn(turn, x + 9, y + 10);
        Icon.NEXT.draw(x + 9, y + 10, 7, on ? Gfx.ACCENT : Gfx.MUTED);
        Gfx.pop();
        Gfx.text(true, Gfx.SMALL, name, x + 18, y + 7, on ? Gfx.TEXT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        if (changes > 0) {
            float w = Gfx.smallWidth(changes + "") + 8;
            Gfx.pill(right - 5 - w, y + 5, right - 5, y + 15, Gfx.ACCENT_BG);
            Gfx.smallCentered(changes + "", right - 5 - w / 2, y + 7, Gfx.ACCENT);
        } else Gfx.smallRight(size + "", right - 7, y + 7, Gfx.DIM);
        Ui.hit(x, y, right, y + 20, () -> open = on ? "" : name);
    }

    private void thing(Category c, int x, int y, int right) {
        if (!Ui.visible(y, y + 20)) return;
        boolean on = c.id().equals(thing);
        long id = Anim.id("mix" + c.id());
        float a = Anim.on(id, Ui.over(x, y, right, y + 20)), lit = Anim.to(id + 1, on ? 1 : 0, 16), size = Anim.spring(id + 2, a > 0.5f ? 17.5f : 15, 420, 16);
        Gfx.round(x, y, right, y + 20, 6, Gfx.lerpColor(Gfx.alpha(Gfx.CARD_HOVER, a), Gfx.ACCENT_BG, lit));
        if (lit > 0.01f) Gfx.pill(x - 1, y + 10 - 5 * lit, x + 1, y + 10 + 5 * lit, Gfx.ACCENT);
        Gfx.item(c.stack(), x + 11 - size / 2, y + 10 - size / 2, size);
        String kind = kind(TextureMixer.selected(c));
        Gfx.smallRight(kind, right - 6, y + 7, color(kind));
        Gfx.text(Gfx.clip(c.name(), right - x - 32 - Gfx.smallWidth(kind)), x + 23, y + 6, Gfx.lerpColor(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a), Gfx.TEXT, lit));
        Ui.hit(x, y, right, y + 20, () -> {
            thing = c.id();
            open = c.group();
            grid.top();
        });
    }

    /** Where a style comes from, in one word. */
    private static String kind(String style) {
        if (style.startsWith("orig:") || style.startsWith("sun:")) return "Original";
        if (style.startsWith("fx:")) return Dye.moves(style) ? "Moving" : "Effect";
        if (style.startsWith("tint:") || style.startsWith("grad:")) return "Color";
        return style.equals("vanilla") ? "" : style.startsWith("pack:crew:") ? "Crew" : "Pack";
    }

    private static int color(String badge) {
        return switch (badge) {
            case "Original" -> Gfx.ACCENT;
            case "Effect" -> 0xFFC9A8FF;
            case "Moving" -> 0xFF7FE6F0;
            case "Color" -> 0xFFFF9DBD;
            case "Crew" -> 0xFFFFA27A;
            case "Modrinth" -> 0xFF8FDBFF;
            case "Minecraft", "" -> Gfx.MUTED;
            default -> Gfx.GOLD;
        };
    }

    // ---------- styles of the chosen thing ----------

    private static boolean fits(Style s) {
        return s.id().equals("vanilla") || switch (filter) {
            case 1 -> s.badge().equals("Crew");
            case 2 -> s.badge().equals("Original");
            case 3 -> s.id().startsWith("fx:");
            case 4 -> s.badge().equals("Color");
            case 5 -> s.badge().equals("Your pack") || s.badge().equals("Modrinth");
            default -> true;
        };
    }

    /** The crew first, then originals, the effects in the chosen palette, colors and packs. */
    private List<Style> shown(Category cat) {
        List<Style> all = TextureMixer.styles(cat);
        String key = cat.id() + filter + "|" + dark + "|" + light + "|" + System.identityHashCode(all);
        if (key.equals(shownFor)) return shown;
        List<Style> out = new ArrayList<>(), effects = new ArrayList<>(TextureMixer.effects(cat, dark, light));
        if (!effects.isEmpty() && own()) {
            effects.add(new Style("tint:" + Integer.toHexString(light), "Own color", "Color"));
            effects.add(new Style(Dye.style("grad", dark, light), "Own fade", "Color"));
        }
        for (Style s : all) {
            if (!s.badge().equals("Minecraft") && !s.badge().equals("Crew") && !s.badge().equals("Original")) {
                out.addAll(effects);
                effects.clear();
            }
            out.add(s);
        }
        out.addAll(effects);
        out.removeIf(s -> !fits(s));
        shownFor = key;
        return shown = out;
    }

    private static boolean own() {
        for (int[] p : Dye.PALETTES.values()) if (p[0] == dark && p[1] == light) return false;
        return true;
    }

    private void styles(Category cat, int x, int y, int right, boolean narrow) {
        List<Style> shown = shown(cat);
        List<StarterPacks.Pack> offers = filter == 0 || filter == 5 ? offers(cat) : List.of();
        int w = right - x, tools = right;
        if (narrow) {
            apply(right - 62, y, 62, 18, TextureMixer.pending() ? "Apply" : "Applied");
            tools = tools(right - 62 - 76, y) - 4;
        } else {
            String count = shown.size() + offers.size() + " styles";
            tools -= Gfx.smallWidth(count) + 6;
            Gfx.smallRight(count, right, y + 6, Gfx.MUTED);
        }
        Gfx.text(true, 11, Gfx.clip(cat.name(), tools - x, true, 11), x, y + 3, Gfx.TEXT);
        y += 22;
        if (w >= 232) y = Ui.tabs("mixFilter", x, y, w, FILTERS, filter, this::filter);
        else y = Ui.choice(x, y, w, "", FILTERS, filter, this::filter);
        if (cat.colors() && (filter == 0 || filter == 3 || filter == 4)) y = palettes(cat, x, y - 2, w);

        int cols = Math.max(2, (w + 6) / 62), h = 70, n = shown.size() + offers.size();
        int start = grid.begin(x - 3, y - 3, right + 2, bottom), gy = start + 3;
        float tw = (w - 4 - 6 * (cols - 1)) / (float) cols;
        String chosen = TextureMixer.selected(cat);
        float t = Anim.fresh("mixList", cat.id() + filter, 0.35f);
        for (int i = 0; i < n; i++) {
            float tx = x + i % cols * (tw + 6), in = Anim.wave(t, i % cols + i / cols);
            int ty = gy + i / cols * (h + 6);
            if (!Ui.visible(ty, ty + h)) continue;
            if (i < shown.size()) style(cat, shown.get(i), tx, ty, tw, h, shown.get(i).id().equals(chosen), in);
            else offer(cat, offers.get(i - shown.size()), tx, ty, tw, h, in);
        }
        if (n == 1 && filter > 0) Ui.empty(x + 70, gy + 10, w - 80, Icon.IMAGE, filter == 1 ? "The crew has not changed this yet" : filter == 5 ? "No pack changes this" : "Nothing here yet");
        grid.end(start, gy + (n + cols - 1) / cols * (h + 6));
    }

    private void filter(int i) {
        filter = i;
        grid.top();
    }

    /** One dot per palette, light on top of dark, and the two own colors at the end. */
    private int palettes(Category cat, int x, int y, int w) {
        float cy = y + 8, step = Math.min(16, (w - 50) / (float) Dye.PALETTES.size()), cx = x + 7;
        for (Map.Entry<String, int[]> e : Dye.PALETTES.entrySet()) {
            int[] p = e.getValue();
            boolean on = p[0] == nextDark && p[1] == nextLight, over = Ui.over(cx - step / 2, y, cx + step / 2, y + 16);
            long id = Anim.id("pal" + e.getKey());
            float r = Anim.spring(id, on ? 5.2f : over ? 6.2f : 4.8f, 500, 22), ring = Anim.to(id + 1, on ? 1 : 0, 20);
            Gfx.ellipse(cx, cy, r, r, 0xFF000000 | p[1], 0xFF000000 | p[0]);
            if (ring > 0.01f) Gfx.ellipseLine(cx, cy, 7.4f, 7.4f, 1, Gfx.alpha(0xFFFFFFFF, ring));
            Ui.tip(cx - step / 2, y, cx + step / 2, y + 16, e.getKey());
            Ui.hit(cx - step / 2, y, cx + step / 2, y + 16, () -> palette(cat, p[0], p[1], true));
            cx += step;
        }
        cx = x + w - 27;
        well(cat, cx, cy, nextLight, "Own light color", v -> palette(cat, nextDark, v, false));
        well(cat, cx + 18, cy, nextDark, "Own dark color", v -> palette(cat, v, nextLight, false));
        return y + 23;
    }

    private void well(Category cat, float cx, float cy, int rgb, String hint, java.util.function.IntConsumer set) {
        float a = Anim.on(Anim.id("well" + hint), Ui.over(cx - 8, cy - 8, cx + 8, cy + 8));
        Gfx.circle(cx, cy, 7, Gfx.lerpColor(0x40FFFFFF, 0xFFFFFFFF, own() ? 1 : a));
        Gfx.circle(cx, cy, 5.8f, 0xFF000000 | rgb);
        Icon.PENCIL.draw(cx, cy, 7, Gfx.luminance(rgb) > 0.5f ? 0xC0000000 : 0xE0FFFFFF);
        Ui.tip(cx - 8, cy - 8, cx + 8, cy + 8, hint);
        Ui.hit(cx - 8, cy - 8, cx + 8, cy + 8, () -> Ui.pick(rgb, cx - 124, cy + 11, set));
    }

    /** Chooses a palette; an effect or fade that is in use changes with it. */
    private static void palette(Category cat, int d, int l, boolean now) {
        FroschConfig c = FroschConfig.get();
        String style = TextureMixer.selected(cat);
        c.mixDark = d & 0xFFFFFF;
        c.mixLight = l & 0xFFFFFF;
        if (now) {
            dark = nextDark = c.mixDark;
            light = nextLight = c.mixLight;
        }
        FroschConfig.save();
        if (style.startsWith("fx:")) TextureMixer.select(cat, Dye.style(style.substring(0, style.indexOf(':', 3)), c.mixDark, c.mixLight));
        else if (style.startsWith("grad:") && filter == 4) TextureMixer.select(cat, Dye.style("grad", c.mixDark, c.mixLight));
    }

    private void style(Category cat, Style st, float x, int y, float w, int h, boolean chosen, float in) {
        int color = color(st.badge());
        float cx = x + w / 2, cy = y + 34;
        float a = Ui.surface(Anim.id("style" + cat.id() + st.id()), x, y, x + w, y + h, 7, chosen);
        float grow = Anim.spring(Anim.id("style" + cat.id() + st.id()) + 5, a > 0.5f ? 1.16f : 1, 400, 14), old = Gfx.fade(in);
        Gfx.glow(cx, cy, 30, 24, Gfx.alpha(color, chosen ? 0.22f : 0.18f * a));
        Gfx.push();
        Gfx.zoom(grow * (0.6f + 0.4f * in), cx, cy);
        picture(cat, st.id(), cx, cy, 36, Math.min(w - 8, 48), 32);
        Gfx.pop();
        Gfx.small(st.badge(), x + 6, y + 5, Gfx.alpha(color, 0.9f));
        Gfx.small(Gfx.clipSmall(st.name(), w - 11), x + 6, y + h - 12, chosen ? Gfx.ACCENT : Gfx.TEXT);
        Gfx.unfade(old);
        if (Gfx.smallWidth(st.name()) > w - 11) Ui.tip(x, y, x + w, y + h, st.name());
        float check = Anim.spring(Anim.id("style" + cat.id() + st.id()) + 6, chosen ? 1 : 0, 480, 15);
        if (check > 0.05f) {
            Gfx.circle(x + w - 9, y + 9, 5 * check, Gfx.ACCENT);
            Icon.CHECK.draw(x + w - 9, y + 9, 7 * check, Gfx.ON_ACCENT);
        }
        Ui.hit(x, y, x + w, y + h, () -> {
            TextureMixer.select(cat, st.id());
            Anim.kick(Anim.id("mixPreview"), 9);
        });
    }

    // ---------- packs that are not downloaded yet ----------

    private static List<StarterPacks.Pack> offers(Category cat) {
        List<StarterPacks.Pack> out = new ArrayList<>();
        for (StarterPacks.Pack p : StarterPacks.PACKS) if (StarterPacks.has(p, cat.id()) && !StarterPacks.installed(p)) out.add(p);
        return out;
    }

    private void offer(Category cat, StarterPacks.Pack p, float x, int y, float w, int h, float in) {
        StarterPacks.Status st = StarterPacks.status(p);
        float a = Ui.surface(Anim.id("offer" + p.id()), x, y, x + w, y + h, 7, false), cx = x + w / 2, old = Gfx.fade(in * (0.72f + 0.28f * a));
        Identifier icon = StarterPacks.icon(p);
        if (icon != null) Gfx.image(icon, cx - 14, y + 20, 28, 28, 0, 0, 1, 1, 1, 1, 0xFFFFFFFF);
        else Gfx.item(PacksPage.stack(p), cx - 10, y + 24, 20);
        Gfx.small(st.busy ? "Loading" : st.failed ? "Failed" : "Get it", x + 6, y + 5, st.failed ? Gfx.RED : color("Modrinth"));
        Icon.DOWNLOAD.draw(x + w - 9, y + 9, 8, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        if (st.busy) Ui.progress(x + 6, y + h - 12, w - 12, st.progress);
        else Gfx.small(Gfx.clipSmall(p.title(), w - 11), x + 6, y + h - 12, Gfx.TEXT);
        Gfx.unfade(old);
        Ui.tip(x, y, x + w, y + h, p.title() + " by " + p.author() + ". A click downloads it from Modrinth and uses it here.");
        if (!st.busy) Ui.hit(x, y, x + w, y + h, () -> TextureMixer.want(cat, p));
    }

    // ---------- pictures ----------

    /** The thing the way it looks in the game, or its flat texture. */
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
        int sets = (Art.THEMES.size() + 1) / 2 * (SET_H + 4), h = Math.max(70, Math.min(120, bottom - y - 116 - sets));
        float cx = x + w / 2f, cy = y + (h - 14) / 2f + 1;
        Gfx.round(x, y, x + w, y + h, 8, Gfx.WELL);
        Gfx.outline(x, y, x + w, y + h, 8, Gfx.STROKE_SOFT);
        Gfx.glow(cx, cy, w * 0.48f, h * 0.45f, Gfx.alpha(color(kind(style)), 0.2f));
        Gfx.push();
        Gfx.zoom(Anim.spring("mixPreview", 1), cx, cy);
        picture(cat, style, cx, cy, h - 28, w - 16, h - 24);
        Gfx.pop();
        Gfx.textCentered(Gfx.clip(TextureMixer.name(cat, style), w - 10), cx, y + h - 13, Gfx.TEXT);
        y += h + 6;
        apply(x, y, w, 20, TextureMixer.pending() ? "Apply changes" : "Applied");
        y += 24;
        int half = (w - 4) / 2;
        Ui.button(x, y, half, 18, Icon.GRID, "Group", () -> {
            int n = TextureMixer.spread(cat);
            Ui.note(n == 0 ? "Nothing to change" : n + (n == 1 ? " thing" : " things") + " changed");
        });
        Ui.tip(x, y, x + half, y + 18, "Use this style for everything in " + cat.group());
        Ui.button(x + w - half, y, half, 18, Icon.STAR, "Surprise", () -> {
            TextureMixer.surprise();
            Anim.kick(Anim.id("mixPreview"), 9);
        });
        Ui.tip(x + w - half, y, x + w, y + 18, "A random mix for weapons, armor, items and crystals");
        tools(x + (w - 76) / 2, y + 21);
        y += 43;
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
