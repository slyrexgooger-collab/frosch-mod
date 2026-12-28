package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.cosmetic.Fit;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Style;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Secrets;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Model3D;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Everything that fits one place: search, filters and pictures. Right below what is worn a panel opens with all its styles and sizes. */
final class ClosetGrid {
    /** A thing in the list; style is the one the search has found, or -1. */
    private record Found(Thing thing, int style) {
    }

    /** How the styles of a thing are laid out: in rows of the same length. */
    private record Strip(int count, int cols, float width) {
        static Strip of(int count, int w) {
            if (count == 0) return new Strip(0, 1, 0);
            int most = Math.max(2, (w + 4) / 50), rows = (count + most - 1) / most, cols = (count + rows - 1) / rows;
            return new Strip(count, cols, Math.min(96, (w - 4f * (cols - 1)) / cols));
        }

        int height() {
            return count == 0 ? 0 : (count + cols - 1) / cols * (STYLE + 4) - 4;
        }
    }

    private static final int TILE = 84, GAP = 6, STYLE = 54, PAD = 8;
    private static final int ALL = 0, FAVORITES = 1, NEW = 2, GROUPS = 3;

    private final ClosetStage stage;
    private final Scroll scroll = new Scroll();
    private final TextField search = new TextField("Name or color", 24, s -> changed()).icon(Icon.SEARCH);
    private final Map<Thing, Model3D> models = new HashMap<>();
    /** The pictures in the open panel. */
    private final List<Model3D> styles = new ArrayList<>();
    private Thing styled;
    private Model3D buddyHat;
    private Thing buddyHatThing;

    private Slot slot;
    private int filter;
    private List<Found> here = List.of(), elsewhere = List.of();
    /** The list has to be made again; the open panel has to be scrolled into view. */
    private boolean stale, reveal;
    /** A new code brings new things. */
    private int secrets;
    /** Search shows things from all places, but only the last one that was clicked is open. */
    private Thing clicked;
    private Outfit worn;
    /** Height of the list that can be seen at once. */
    private float view;

    ClosetGrid(ClosetStage stage) {
        this.stage = stage;
    }

    /** Shows the list of another place, with the worn thing in view. */
    void open(Slot slot) {
        this.slot = slot;
        filter = ALL;
        search.clear();
        models.clear();
        scroll.top();
        stale = reveal = true;
    }

    private void changed() {
        stale = true;
        clicked = null;
        scroll.top();
    }

    private void filter(int number) {
        filter = number;
        changed();
        reveal = true;
    }

    // ---------- what is in the list ----------

    private void list() {
        stale = false;
        secrets = Secrets.count();
        String text = search.trimmed().toLowerCase(Locale.ROOT);
        List<Found> mine = new ArrayList<>(), others = new ArrayList<>();
        for (Thing t : Wardrobe.all(slot)) if (passes(t)) find(t, text, mine);
        if (!text.isEmpty()) {
            for (Slot s : Slot.values()) if (s != slot) for (Thing t : Wardrobe.all(s)) find(t, text, others);
        }
        here = mine;
        elsewhere = others;
    }

    private boolean passes(Thing t) {
        return switch (filter) {
            case ALL -> true;
            case FAVORITES -> Closet.likes(t);
            case NEW -> t.isNew();
            default -> ClosetGroups.of(slot).get(filter - GROUPS).ids().contains(t.id());
        };
    }

    /** Whoever types "sulfur" wants the slime, and right in this style. */
    private static void find(Thing t, String text, List<Found> into) {
        if (t.title().toLowerCase(Locale.ROOT).contains(text)) {
            into.add(new Found(t, -1));
            return;
        }
        List<Style> all = t.styles();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).name().toLowerCase(Locale.ROOT).contains(text)) {
                into.add(new Found(t, i));
                return;
            }
        }
    }

    // ---------- the page ----------

    void draw(int x, int y, int w, int bottom) {
        worn = Outfit.mine();
        y = filters(x, y, w);
        if (stale || secrets != Secrets.count()) list();
        view = bottom - y + 3;
        int start = scroll.begin(x - 3, y - 3, x + w + 1, bottom), at = start + 3, wide = w - 5;
        at = tiles("here", here, x, at, wide, start);
        if (!elsewhere.isEmpty()) {
            at = Ui.section(x, at + 4, wide, "In other places");
            at = tiles("elsewhere", elsewhere, x, at, wide, start);
        }
        if (here.isEmpty() && elsewhere.isEmpty()) {
            if (!search.isEmpty()) at = Ui.empty(x, at, wide, Icon.SEARCH, "Nothing has this name or this color");
            else if (filter == FAVORITES) at = Ui.empty(x, at, wide, Icon.STAR, "Right click a picture to keep it here");
            else at = Ui.empty(x, at, wide, Icon.CHECK, "Nothing here");
        }
        scroll.end(start, at);
    }

    /** One row when there is room for it, else the search has its own row above the filters. */
    private int filters(int x, int y, int w) {
        List<ClosetGroups.Group> groups = ClosetGroups.of(slot);
        int chips = 26 + chip("All") + chip("New");
        for (ClosetGroups.Group g : groups) chips += chip(g.name());
        boolean one = chips + 74 <= w;
        int field = one ? Math.min(130, w - chips - 4) : w, cy = one ? y + 1 : y + 23, left = x;
        search.draw(x + w - field, y, field);
        left = Ui.chip(left, cy, "All", filter == ALL, () -> filter(ALL));
        left = star(left, cy);
        left = Ui.chip(left, cy, "New", filter == NEW, () -> filter(NEW));
        for (int i = 0; i < groups.size(); i++) {
            int number = GROUPS + i;
            if (left + chip(groups.get(i).name()) - 4 > x + w) {
                left = x;
                cy += 20;
            }
            left = Ui.chip(left, cy, groups.get(i).name(), filter == number, () -> filter(number));
        }
        return cy + 25;
    }

    /** How much room Ui.chip needs, with the gap behind it. */
    private static int chip(String label) {
        return Gfx.width(label) + 20;
    }

    private int star(int x, int y) {
        boolean on = filter == FAVORITES;
        long id = Anim.id("closetStar");
        float a = Anim.on(id, Ui.over(x, y, x + 22, y + 16)), active = Anim.to(id + 1, on ? 1 : 0, 18);
        Gfx.pill(x, y, x + 22, y + 16, Gfx.lerpColor(Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a), Gfx.ACCENT, active));
        (on ? Icon.STAR_ON : Icon.STAR).draw(x + 11, y + 8, 10, Gfx.lerpColor(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a), Gfx.ON_ACCENT, active));
        Ui.tip(x, y, x + 22, y + 16, "Favorites");
        Ui.hit(x, y, x + 22, y + 16, () -> filter(FAVORITES));
        return x + 26;
    }

    // ---------- the pictures ----------

    /** Draws a list and returns the y below it. The rows under the worn thing glide down to make room for its panel. */
    private int tiles(String name, List<Found> list, int x, int y, int w, int start) {
        int cols = Math.max(2, (w + GAP) / 80), rows = (list.size() + cols - 1) / cols, open = -1;
        float tw = (w - GAP * (cols - 1)) / (float) cols;
        for (int i = 0; i < list.size() && open < 0; i++) if (isOpen(list.get(i).thing)) open = i;
        int row = open < 0 ? rows : open / cols, panel = open < 0 ? 0 : panelHeight(list.get(open).thing, w);
        if (panel > 0) panel += GAP;
        float in = Anim.fresh("closetList" + name, slot.ordinal() * 100 + filter, 0.4f), room = 0;
        for (int r = 0; r <= rows; r++) {
            // the last number is only for the panel below the last row
            float down = Anim.to(Anim.id("closetRow" + name + slot + filter, r), r > row ? panel : 0, 17);
            float ty = y + r * (TILE + GAP) + down;
            if (r == row + 1 && down - room > 2) {
                panel(list.get(open).thing, x, ty - (down - room), w, down - room - GAP, x + open % cols * (tw + GAP) + tw / 2);
            }
            room = down;
            if (r == rows || !Ui.visible(ty, ty + TILE)) continue;
            for (int i = r * cols; i < Math.min(list.size(), (r + 1) * cols); i++) {
                tile(list.get(i), x + i % cols * (tw + GAP), Gfx.snap(ty), tw, Anim.wave(in, i % cols + Math.min(3, r)));
            }
        }
        if (reveal && open >= 0) {
            float top = y - start + row * (TILE + GAP) - 3, high = TILE + GAP + panel + 3;
            // when it is too high for the window, its picture is more important than its end
            if (high > view) scroll.to(top);
            else scroll.show(top, top + high);
            reveal = false;
        }
        return y + rows * (TILE + GAP) + panel;
    }

    private boolean isOpen(Thing t) {
        return worn.thing(t.slot()) == t && (search.isEmpty() || t == clicked);
    }

    private void wear(Thing thing, int style) {
        clicked = thing;
        reveal = true;
        Closet.wear(thing, style);
        if (thing.slot() == Slot.KILL) stage.play(thing, style, true);
    }

    private void tile(Found f, float x, float y, float w, float in) {
        Thing thing = f.thing;
        Slot place = thing.slot();
        int n = thing.styles().size();
        boolean on = worn.thing(place) == thing, over = Ui.over(x, y, x + w, y + TILE);
        int own = on ? worn.style(place) : f.style >= 0 ? f.style : Closet.style(thing);
        long id = Anim.id("closet" + place + thing.id());
        float a = Ui.surface(id, x, y, x + w, y + TILE, 8, on), lift = Anim.spring(id + 5, a > 0.5f ? 1 : 0, 300, 14), cx = x + w / 2;
        float step = Math.min(7, (w - 10) / Math.max(1, n)), dotsY = y + TILE - 21, first = cx - step * (n - 1) / 2;
        int dot = -1;
        if (n > 1 && over && Math.abs(Ui.mouseY - dotsY) < 5) {
            int i = Math.round((Ui.mouseX - first) / step);
            if (i >= 0 && i < n) dot = i;
        }
        int shown = dot >= 0 ? dot : own;
        if (over) stage.tryOn(thing, shown);

        float old = Gfx.fade(in);
        Ui.clip(x + 1, y + 1, x + w - 1, y + TILE - 1);
        float room = n > 1 ? TILE - 24 : TILE - 14;
        models.computeIfAbsent(thing, Model3D::new).style(shown).draw(cx, y + room / 2 + 1, Math.min(room, w) * (0.7f + 0.3f * in) * (1 + 0.07f * lift), a);
        // finishers and trails reach down to the name
        if (place == Slot.KILL || place == Slot.TRAIL) Gfx.round(x + 1, y + TILE - 34, x + w - 1, y + TILE - 1, 0, 7, 0x000A1410, 0xD80A1410);
        Ui.unclip();
        for (int i = 0; i < n && n > 1; i++) {
            float r = Math.min(step * 0.42f, 1 + 1.5f * a) * (i == dot ? 1.3f : 1);
            swatch(first + i * step, dotsY, r, thing, i, i == shown);
        }
        String title = dot >= 0 ? Closet.styleName(thing, dot) : thing.title();
        float text = w - (on ? 18 : 8);
        Gfx.smallCentered(Gfx.clipSmall(title, text), cx + (on ? 5 : 0), y + TILE - 13, on ? Gfx.ACCENT : Gfx.TEXT);
        if (on) Icon.CHECK.draw(cx - Math.min(text, Gfx.smallWidth(title)) / 2 - 2, y + TILE - 10, 7, Gfx.ACCENT);
        if (Closet.isNew(thing)) badge(x + w - 4, y + 4);
        Ui.hit(x, y, x + w, y + TILE, () -> {
            if (on) Closet.takeOff(place);
            else wear(thing, own);
        });
        Ui.hitRight(x, y, x + w, y + TILE, () -> like(thing));
        if (dot >= 0) {
            int pick = dot;
            Ui.hit(first + (dot - 0.5f) * step, dotsY - 5, first + (dot + 0.5f) * step, dotsY + 5, () -> wear(thing, pick));
        }
        likes(thing, id + 8, x + 2, y + 2, over);
        Gfx.unfade(old);
    }

    /** A small square in the two colors of a style, with a light edge when it is the one that is shown. */
    private static void swatch(float x, float y, float r, Thing thing, int style, boolean on) {
        Style s = thing.styles().get(style);
        float left = Gfx.snap(x - r), top = Gfx.snap(y - r), right = left + Gfx.snap(2 * r), bottom = top + Gfx.snap(2 * r), edge = Gfx.pixel() * 1.5f;
        if (on) Gfx.fill(left - edge, top - edge, right + edge, bottom + edge, Gfx.TEXT);
        Gfx.fill(left, top, right, bottom, Closet.color(thing, style));
        if (s.second() != s.color()) Gfx.fill((left + right) / 2, top, right, bottom, 0xFF000000 | s.second());
    }

    private void like(Thing thing) {
        Closet.like(thing);
        Ui.note(Closet.likes(thing) ? "Favorite" : "No favorite any more");
        if (filter == FAVORITES) stale = true;
    }

    /** The star of a favorite; on the others it only comes up under the mouse. */
    private void likes(Thing thing, long id, float x, float y, boolean over) {
        boolean liked = Closet.likes(thing), hot = Ui.over(x, y, x + 16, y + 16);
        float a = Anim.on(id, liked || over);
        if (a < 0.02f) return;
        (liked ? Icon.STAR_ON : Icon.STAR).draw(x + 8, y + 8, 9 + Anim.on(id + 1, hot), Gfx.alpha(liked ? Gfx.GOLD : hot ? Gfx.TEXT : Gfx.MUTED, a));
        if (hot) Ui.tooltip(liked ? "No favorite any more" : "Favorite, also with a right click");
        Ui.hit(x, y, x + 16, y + 16, () -> like(thing));
    }

    private static void badge(float right, float y) {
        float w = Gfx.smallWidth("New") + 8;
        Gfx.pill(right - w, y, right, y + 10, Gfx.ACCENT);
        Gfx.small("New", right - w + 4, y + 1.5f, Gfx.ON_ACCENT);
    }

    // ---------- the panel of what is worn ----------

    /** Hats, wings and buddies have sizes. */
    private static int size(Slot slot) {
        return slot == Slot.HAT ? Fit.HAT_SIZE : slot == Slot.WINGS ? Fit.WINGS_SIZE : slot == Slot.BUDDY ? Fit.BUDDY_SIZE : -1;
    }

    /** The place and the hat of the buddy need a second row in a small window. */
    private static boolean narrow(int w) {
        return w < 340;
    }

    private static int panelHeight(Thing thing, int w) {
        int strip = Strip.of(thing.styles().size(), w - 2 * PAD).height();
        int tuning = size(thing.slot()) < 0 ? 0 : thing.slot() == Slot.BUDDY && narrow(w) ? 44 : 20;
        return strip + tuning == 0 ? 0 : strip + tuning + 2 * PAD + (strip > 0 && tuning > 0 ? 6 : 0);
    }

    /** All styles of a thing as pictures, then its size. h is less than it needs while it opens; arrow is the middle of the picture it belongs to. */
    private void panel(Thing thing, int x, float top, int w, float h, float arrow) {
        if (!Ui.visible(top, top + h)) return;
        int y = Math.round(top);
        Gfx.round(x, y, x + w, y + h, 8, Gfx.WELL);
        Gfx.outline(x, y, x + w, y + h, 8, Gfx.alpha(Gfx.ACCENT, 0.45f));
        // it points at the picture it belongs to
        for (int i = 0; i < 5; i++) Gfx.fill(arrow - 5 + i, y - i - 1, arrow + 5 - i, y - i, Gfx.ACCENT);
        Ui.clip(x + 1, y + 1, x + w - 1, y + h - 1);
        if (styled != thing) {
            styled = thing;
            styles.clear();
            for (int i = 0; i < thing.styles().size(); i++) styles.add(new Model3D(thing).style(i));
        }
        Strip strip = Strip.of(styles.size(), w - 2 * PAD);
        float in = Anim.fresh("closetStyles", thing, 0.35f);
        for (int i = 0; i < styles.size(); i++) {
            float tx = x + PAD + i % strip.cols * (strip.width + 4), ty = y + PAD + i / strip.cols * (STYLE + 4);
            if (Ui.visible(ty, ty + STYLE)) style(thing, i, tx, ty, strip.width, Anim.wave(in, i % strip.cols + i / strip.cols));
        }
        int ty = y + PAD + strip.height() + (strip.count > 0 ? 6 : 0);
        if (size(thing.slot()) >= 0) tuning(thing.slot(), x + PAD, ty, w - 2 * PAD, narrow(w));
        Ui.unclip();
    }

    private void style(Thing thing, int i, float x, float y, float w, float in) {
        boolean on = worn.style(thing.slot()) == i;
        long id = Anim.id("closetStyle" + thing.id(), i);
        float a = Ui.surface(id, x, y, x + w, y + STYLE, 6, on), lift = Anim.spring(id + 5, a > 0.5f ? 1 : 0, 300, 14), cx = x + w / 2, old = Gfx.fade(in);
        Ui.clip(x + 1, y + 1, x + w - 1, y + STYLE - 1);
        styles.get(i).draw(cx, y + (STYLE - 11) / 2f, Math.min(STYLE - 10, w) * (0.7f + 0.3f * in) * (1 + 0.08f * lift), a);
        if (thing.slot() == Slot.KILL || thing.slot() == Slot.TRAIL) Gfx.round(x + 1, y + STYLE - 22, x + w - 1, y + STYLE - 1, 0, 5, 0x000A1410, 0xD80A1410);
        Ui.unclip();
        String name = Closet.styleName(thing, i);
        Gfx.smallCentered(Gfx.clipSmall(name, w - 4), cx, y + STYLE - 11, on ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Gfx.unfade(old);
        if (Ui.over(x, y, x + w, y + STYLE)) stage.tryOn(thing, i);
        Ui.hit(x, y, x + w, y + STYLE, () -> {
            if (!on) wear(thing, i);
            else if (thing.slot() == Slot.KILL) stage.play(thing, i, true);
        });
    }

    /** The size, and for the buddy also its place and its hat. */
    private void tuning(Slot place, int x, int y, int w, boolean narrow) {
        int what = size(place), number = worn.fit().get(what);
        boolean buddy = place == Slot.BUDDY;
        int slider = !buddy || narrow ? w : w * 9 / 20;
        Ui.slider(x, y, slider, "Size", Math.round(worn.fit().size(what) * 100), 60, 150, 10, "%", v -> {
            if (Fit.sizeNumber(v) != number) Closet.fit(what, Fit.sizeNumber(v));
        });
        if (!buddy) return;
        float px = narrow ? x : x + slider + 8, py = narrow ? y + 24 : y;
        for (int i = 0; i < Fit.PLACES.length; i++, px += 25) place(i, px, py);
        hat(px + 3, py, x + w - px - 3);
    }

    private void place(int i, float x, float y) {
        boolean on = worn.fit().buddyPlace() == i;
        float a = Ui.surface(Anim.id("closetPlace", i), x, y, x + 22, y + 20, 5, on);
        ClosetFigures.buddy(i, x + 11, y + 3, on ? Gfx.TEXT : Gfx.lerpColor(Gfx.DIM, Gfx.MUTED, a), Gfx.ACCENT);
        Ui.tip(x, y, x + 22, y + 20, Fit.PLACES[i]);
        if (Ui.over(x, y, x + 22, y + 20)) stage.tryOn(worn.with(worn.fit().with(Fit.BUDDY_PLACE, i)), Fit.PLACES[i], on ? "Your buddy is there" : "Click to send your buddy there");
        Ui.hit(x, y, x + 22, y + 20, () -> {
            Closet.fit(Fit.BUDDY_PLACE, i);
            ClosetStage.puff(Slot.BUDDY, Gfx.ACCENT);
        });
    }

    private void hat(float x, float y, float w) {
        if (w < 20) return;
        float a = Ui.surface(Anim.id("closetBuddyHat"), x, y, x + w, y + 20, 5, false);
        Thing hat = worn.fit().buddyHat(worn.thing(Slot.HAT));
        if (hat != buddyHatThing) buddyHat = hat == null ? null : new Model3D(hat);
        buddyHatThing = hat;
        boolean label = w > 44;
        float cx = label ? x + 13 : x + w / 2;
        if (buddyHat != null) {
            Ui.clip(x + 1, y + 1, x + w - 1, y + 19);
            buddyHat.draw(cx, y + 11, 22, a);
            Ui.unclip();
        } else Icon.PLUS.draw(cx, y + 10, 9, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        if (label) Gfx.small("Hat", x + 25, y + 7, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Ui.tip(x, y, x + w, y + 20, hat == null ? "Give your buddy a hat" : "Your buddy wears: " + hat.title());
        Ui.hit(x, y, x + w, y + 20, () -> Ui.popup(new ClosetHats(stage), x + w - 284, y + 24));
    }
}
