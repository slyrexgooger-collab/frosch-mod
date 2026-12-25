package de.slyrex.frosch.ui.pages;

import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HudSettings.Layout;
import de.slyrex.frosch.config.ProfileSettings;
import de.slyrex.frosch.config.ProfileSettings.Key;
import de.slyrex.frosch.config.ProfileSettings.Rule;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.feature.Hotkeys;
import de.slyrex.frosch.feature.MyLooks;
import de.slyrex.frosch.feature.ProfileCodes;
import de.slyrex.frosch.feature.ProfileParts.Area;
import de.slyrex.frosch.feature.Profiles;
import de.slyrex.frosch.feature.Profiles.Profile;
import de.slyrex.frosch.feature.Profiles.When;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.hud.Layouts;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Design;
import de.slyrex.frosch.ui.Designs;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Sample;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.SortGrid;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import de.slyrex.frosch.ui.pages.Actions.Action;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Profiles as cards that are used with one click, everything about the chosen one next to them, and the rules that switch by themselves. */
public class ProfilesPage extends Page {
    private static final String[] TABS = {"Profiles", "Automatic"};
    /** Width of the part on the right, and of the page that has room for it. */
    private static final int SIDE = 208, WIDE = 430;
    private static final int CARD = 84, IDEA = 30, RULE = 38, GAP = 6, UNDO = 66;
    private static final String[] ICONS = {"ender_chest", "netherite_sword", "diamond_sword", "bow", "mace", "shield", "end_crystal", "totem_of_undying",
            "bricks", "grass_block", "oak_log", "diamond_pickaxe", "cherry_sapling", "ender_eye", "ender_pearl", "blaze_powder",
            "snowball", "spyglass", "clock", "compass", "cake", "slime_ball", "feather", "jukebox"};
    private static int tab;

    /** What the small picture of a profile shows. values and off tell when it is outdated. */
    private record Picture(JsonObject values, List<String> off, Design design, Layout layout, Outfit outfit, ClosetDoll doll) {
    }

    private final Scroll list = new Scroll(), side = new Scroll(), page = new Scroll();
    private final TextField name = new TextField("Name", Profiles.NAME, this::rename).enter(() -> Ui.focus(null));
    private final TextField code = new TextField("Paste a profile from a friend", 20000).enter(this::take);
    private final Map<Profile, Picture> pictures = new IdentityHashMap<>();
    private final Map<Rule, TextField> places = new IdentityHashMap<>();
    private final List<Profile> ideas = Profiles.ideas();
    private final SortGrid<Rule> sort = new SortGrid<>();
    private List<Rule> order = List.copyOf(settings().rules);
    /** The one on the right: an own profile, an idea, or one out of a code. */
    private Profile shown;

    public ProfilesPage() {
        Profile now = Profiles.current();
        show(now != null || Profiles.list().isEmpty() ? now : Profiles.list().get(0));
    }

    private static ProfileSettings settings() {
        return FroschConfig.get().profiles;
    }

    private void show(Profile p) {
        shown = p;
        name.set(p == null ? "" : p.name);
        side.top();
    }

    private void rename(String to) {
        if (shown == null || to.isBlank()) return;
        shown.name = to.strip();
        Profiles.save();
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
        int below = Ui.tabs("profileTabs", x1, y, w() - UNDO - GAP, TABS, tab, i -> tab = i);
        undo(x2 - UNDO, y, below - y - Ui.GAP);
        if (tab == 1) automatic(below);
        else profiles(below);
        return bottom;
    }

    private void undo(int x, int y, int h) {
        if (Profiles.canUndo()) {
            Ui.button(x, y, UNDO, h, Icon.UNDO, "Undo", Profiles::undo);
            Ui.tip(x, y, x + UNDO, y + h, "Back to what you had before \"" + Profiles.undoes() + "\"");
            return;
        }
        Gfx.outline(x, y, x + UNDO, y + h, 6, Gfx.STROKE_SOFT);
        Gfx.textCentered("Undo", x + UNDO / 2f, y + h / 2f - 4, Gfx.DIM);
    }

    // ---------- the list ----------

    private void profiles(int y) {
        boolean wide = w() >= WIDE;
        int w = wide ? w() - SIDE - 14 : w(), start = list.begin(x1 - 2, y, x1 + w + 5, bottom), at = start + 2;
        if (!wide) at = side(x1, at, w) + 8;
        at = cards(at, w);
        at = Ui.section(x1, at + 2, w, "Ideas to start with");
        int cols = w >= 300 ? 2 : 1;
        float iw = (w - GAP * (cols - 1)) / (float) cols;
        for (int i = 0; i < ideas.size(); i++) idea(ideas.get(i), x1 + i % cols * (iw + GAP), at + i / cols * (IDEA + GAP), iw);
        at += (ideas.size() + cols - 1) / cols * (IDEA + GAP) + 2;
        code.draw(x1, at, w - 62);
        Ui.button(x1 + w - 56, at, 56, 18, "Look at it", this::take);
        list.end(start, at + 22);
        if (!wide) return;
        start = side.begin(x2 - SIDE - 2, y, x2 + 3, bottom);
        side.end(start, side(x2 - SIDE, start + 2, SIDE));
    }

    private int cards(int y, int w) {
        List<Profile> all = Profiles.list();
        int cols = Math.max(2, (w + GAP) / 126);
        float cw = (w - GAP * (cols - 1)) / (float) cols;
        // the last card makes a new one; a click can change the list while it is drawn
        for (int i = 0; i <= all.size(); i++) {
            float x = x1 + i % cols * (cw + GAP);
            int cy = y + i / cols * (CARD + GAP);
            if (!Ui.visible(cy, cy + CARD)) continue;
            if (i < all.size()) card(all.get(i), x, cy, cw);
            else fresh(x, cy, cw);
        }
        return y + (all.size() / cols + 1) * (CARD + GAP);
    }

    private void card(Profile p, float x, int y, float w) {
        boolean on = Profiles.current() == p;
        int n = Profiles.changes(p);
        float a = Ui.surface(Anim.id("profile" + p.id), x, y, x + w, y + CARD, 8, on);
        if (p == shown && !on) Gfx.outline(x, y, x + w, y + CARD, 8, Gfx.MUTED);
        picture(p, x + 4, y + 4, x + w - 4, y + CARD - 26, a);
        Gfx.item(Profiles.icon(p), x + 6, y + CARD - 21, 16);
        float room = w - 32 - (on ? 10 : 0);
        Gfx.text(Gfx.clip(p.name, room), x + 26, y + CARD - 21, on ? Gfx.ACCENT : Gfx.TEXT);
        Gfx.small(Gfx.clipSmall(on ? n == 0 ? "In use" : n + " changed" : n == 0 ? "The same as now" : n + " different", room), x + 26, y + CARD - 11, Gfx.MUTED);
        if (on) Icon.CHECK.draw(x + w - 11, y + CARD - 13, 9, Gfx.ACCENT);
        Ui.hit(x, y, x + w, y + CARD, () -> {
            // the one that is in use is only shown, so that nobody loses changes with a click too much
            if (!on) Profiles.use(p);
            show(p);
        });
        Ui.hitRight(x, y, x + w, y + CARD, () -> show(p));
        if (a < 0.02f || p == shown) return;
        float old = Gfx.fade(a);
        Gfx.round(x + w - 23, y + 6, x + w - 6, y + 23, 5, Gfx.alpha(Gfx.PANEL, 0.9f));
        Ui.iconButton(x + w - 23, y + 6, 17, Icon.EYE, "Look at it without using it", () -> show(p));
        Gfx.unfade(old);
    }

    private void fresh(float x, int y, float w) {
        float a = Ui.surface(Anim.id("profileNew"), x, y, x + w, y + CARD, 8, false), cx = x + w / 2;
        Icon.PLUS.draw(cx, y + 28, 14 + 2 * a, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
        Gfx.textCentered("New profile", cx, y + 45, Gfx.TEXT);
        Gfx.smallCentered(Gfx.clipSmall("Everything as it is now", w - 8), cx, y + 57, Gfx.MUTED);
        Ui.hit(x, y, x + w, y + CARD, this::create);
    }

    private void create() {
        Profile p = Profiles.create();
        if (p == null) {
            Ui.note("There is no room for more profiles");
            return;
        }
        show(p);
        Ui.focus(name);
        name.selectAll();
    }

    private void idea(Profile p, float x, int y, float w) {
        Ui.surface(Anim.id("idea" + p.name), x, y, x + w, y + IDEA, 7, p == shown);
        Gfx.item(Profiles.icon(p), x + 7, y + 7, 16);
        Gfx.text(Gfx.clip(p.name, w - 34), x + 29, y + 6, p == shown ? Gfx.ACCENT : Gfx.TEXT);
        Gfx.small(Gfx.clipSmall(p.about, w - 34), x + 29, y + 17, Gfx.MUTED);
        Ui.hit(x, y, x + w, y + IDEA, () -> show(p));
    }

    private void take() {
        if (code.isEmpty()) return;
        Profile p = ProfileCodes.read(code.get());
        if (p == null) {
            Ui.note("This is no profile");
            return;
        }
        code.clear();
        Ui.focus(null);
        show(p);
        list.top();
    }

    /** The HUD, the menu and the outfit of a profile in small. Areas it does not bring are not in the picture. */
    private void picture(Profile p, float x1, float y1, float x2, float y2, float lit) {
        Picture k = pictures.get(p);
        if (k == null || k.values != p.values || !k.off.equals(p.off)) {
            k = new Picture(p.values, List.copyOf(p.off), Profiles.design(p), Profiles.layout(p), Profiles.outfit(p), new ClosetDoll());
            pictures.put(p, k);
        }
        float w = x2 - x1, h = y2 - y1;
        int top = Gfx.WELL, low = Gfx.WELL;
        if (k.design != null) {
            int base = k.design.get(Design.Part.BASE), accent = k.design.get(Design.Part.ACCENT);
            top = 0xFF000000 | Gfx.mix(base, accent, 0.34f);
            low = 0xFF000000 | Gfx.mix(base, accent, 0.1f);
        }
        Gfx.round(x1, y1, x2, y2, 5, 5, top, low);
        if (k.layout != null) {
            // the picture is flatter than the screen, so the screen is pressed together
            float high = w * mc().getWindow().getGuiScaledHeight() / mc().getWindow().getGuiScaledWidth();
            Gfx.push();
            Gfx.zoom(1, h / high, x1, y1);
            Layouts.draw(k.layout, x1, y1, w, high, lit);
            Gfx.pop();
        }
        boolean doll = k.outfit != null && !k.outfit.isEmpty();
        if (k.design != null) {
            float ww = Math.min(w * 0.5f, h * 1.15f), wh = ww * 0.64f, cx = doll ? x1 + w * 0.42f : (x1 + x2) / 2;
            Sample.window(k.design, cx - ww / 2, (y1 + y2 - wh) / 2, cx + ww / 2, (y1 + y2 + wh) / 2);
        }
        if (!doll) return;
        Ui.clip(x1, y1, x2, y2);
        float cx = k.design == null ? (x1 + x2) / 2 : x2 - w * 0.17f;
        Gfx.ellipse(cx, y2 - h * 0.08f, h * 0.2f, h * 0.04f, 0x50000000);
        k.doll.draw(k.outfit, cx, y2 - h * 0.08f, h * 0.62f, 24, false);
        Ui.unclip();
    }

    // ---------- one profile ----------

    /** Everything about the chosen profile. Returns the y below it. */
    private int side(int x, int y, int w) {
        Profile p = shown;
        if (p == null || p.id.isEmpty() ? p == null : !Profiles.list().contains(p)) return help(x, y, w);
        boolean own = !p.id.isEmpty();
        int high = Math.min(80, w * 2 / 5), iconY = y + high + 5;
        picture(p, x, y, x + w, y + high, 1);
        if (own) {
            Ui.tile("profileIcon", x, iconY, 19, Profiles.icon(p), false, () -> Ui.popup(new Icons(p), x, iconY + 22));
            Ui.tip(x, iconY, x + 19, iconY + 19, "Another picture");
            name.draw(x + 23, iconY, w - 23);
        } else {
            Gfx.item(Profiles.icon(p), x + 1, iconY + 1, 16);
            Gfx.bold(Gfx.clipBold(p.name, w - 24), x + 23, iconY + 5, Gfx.TEXT);
        }
        int n = Profiles.changes(p);
        y = iconY + 24;
        Gfx.small(Gfx.clipSmall(n == 0 ? "Everything is like this right now" : n == 1 ? "1 setting is different right now" : n + " settings are different right now", w), x + 1, y, Gfx.MUTED);
        y = areas(p, own, x, y + 11, w);
        y = main(p, n, x, y + 3, w);
        return own ? tools(p, x, y, w) : save(p, x, y, w);
    }

    private int help(int x, int y, int w) {
        Ui.card(x, y, x + w, y + 128);
        int at = Gfx.wrapSmall("A profile holds everything you have set. One click brings it all back: the menu, the HUD, what you wear and all switches.", x + 10, y + 10, w - 20, Gfx.TEXT);
        at = Gfx.wrapSmall("What you collected always stays: places, messages, to-dos, saved outfits and looks.", x + 10, at + 6, w - 20, Gfx.MUTED);
        float step = (w - 20) / 10f;
        for (Area a : Area.values()) Gfx.item(a.icon(), x + 10 + a.ordinal() * step + (step - 14) / 2, at + 8, 14);
        Ui.primary(x + 10, y + 100, w - 20, 20, Icon.SAVE, "Save my first profile", this::create);
        return y + 132;
    }

    private int areas(Profile p, boolean own, int x, int y, int w) {
        int h = 17, cols = w >= 170 ? 2 : 1;
        float cw = (w - 4 * (cols - 1)) / (float) cols;
        for (Area a : Area.values()) {
            float ax = x + a.ordinal() % cols * (cw + 4);
            int ay = y + a.ordinal() / cols * (h + 3);
            boolean on = Profiles.has(p, a), can = own || Profiles.holds(p, a);
            int n = Profiles.changes(p, a);
            if (can) Ui.surface(Anim.id("area", a.ordinal()), ax, ay, ax + cw, ay + h, 5, false);
            else Gfx.outline(ax, ay, ax + cw, ay + h, 5, Gfx.STROKE_SOFT);
            Gfx.item(a.icon(), ax + 4, ay + 2.5f, 12);
            String many = n > 0 ? String.valueOf(n) : "";
            Gfx.small(Gfx.clipSmall(a.title, cw - 36 - Gfx.smallWidth(many)), ax + 20, ay + 5, on ? Gfx.TEXT : Gfx.DIM);
            Gfx.smallRight(many, ax + cw - 14, ay + 5, Gfx.ACCENT);
            if (on) Icon.CHECK.draw(ax + cw - 8, ay + h / 2f, 7, Gfx.MUTED);
            if (Ui.over(ax, ay, ax + cw, ay + h)) {
                Ui.tooltip(!can ? "This profile has nothing about it" : a.about + (n > 0 ? ". Different now: " + Profiles.changed(p, a) : "") + (on ? "" : ". Left out"));
            }
            if (can) Ui.hit(ax, ay, ax + cw, ay + h, () -> Profiles.area(p, a, !on));
        }
        return y + (Area.values().length + cols - 1) / cols * (h + 3);
    }

    /** The important button. */
    private int main(Profile p, int n, int x, int y, int w) {
        int half = (w - 4) / 2;
        if (n == 0) {
            Gfx.outline(x, y, x + w, y + 20, 6, Gfx.STROKE_SOFT);
            Gfx.textCentered("In use", x + w / 2f + 6, y + 6, Gfx.MUTED);
            Icon.CHECK.draw(x + w / 2f - Gfx.width("In use") / 2 - 2, y + 10, 9, Gfx.ACCENT);
        } else if (Profiles.current() == p) {
            Ui.primary(x, y, half, 20, "Save changes", () -> Profiles.update(p));
            Ui.button(x + half + 4, y, w - half - 4, 20, "Take them back", () -> Profiles.use(p));
        } else Ui.primary(x, y, w, 20, Icon.CHECK, "Use this profile", () -> Profiles.use(p));
        return y + 24;
    }

    private int save(Profile p, int x, int y, int w) {
        Ui.button(x, y, w, 20, Icon.SAVE, "Save it to my profiles", () -> {
            Profile mine = Profiles.copy(p);
            if (mine == null) Ui.note("There is no room for more profiles");
            else show(mine);
        });
        return y + 24;
    }

    private int tools(Profile p, int x, int y, int w) {
        String id = "profile:" + p.id, here = Session.world();
        Key k = Hotkeys.keyOf(id);
        int half = (w - 4) / 2;
        Ui.button(x, y, here.isEmpty() ? w : half, 18, Icon.KEYBOARD, Gfx.clip(k == null ? "Own key" : Hotkeys.text(k), half - 26), () -> {
            Ui.focus(null);
            Ui.popup(new HotkeysPage.KeyPopup((key, held) -> Hotkeys.give(id, key, held)), x, y + 22);
        });
        if (!here.isEmpty()) {
            Rule rule = null;
            for (Rule r : settings().rules) if (r.use.equals(id) && When.of(r) == When.PLACE && Profiles.here(r.place)) rule = r;
            boolean always = rule != null;
            Ui.button(x + half + 4, y, w - half - 4, 18, always ? Icon.CHECK : Icon.PIN, always ? "Always here" : "Use it here", () -> here(p, always));
            Ui.tip(x + half + 4, y, x + w, y + 18, always ? "It comes by itself in this place. Click to stop that" : "From now on it comes by itself in this world or on this server");
        }
        int iy = y + 21;
        Ui.iconButton(x, iy, 18, Icon.SHARE, "Copy a code for friends. Places, names and servers are never in it", () -> Ui.copy(ProfileCodes.write(p)));
        Ui.iconButton(x + 21, iy, 18, Icon.COPY, "Make a copy", () -> {
            Profile twin = Profiles.copy(p);
            if (twin != null) show(twin);
        });
        Ui.iconButton(x + 42, iy, 18, Icon.SAVE, "Put everything as it is now into this profile", () -> {
            Profiles.update(p);
            Ui.note("Saved");
        });
        if (p.older.size() > 0) Ui.iconButton(x + 63, iy, 18, Icon.UNDO, "The version from before you saved over it", () -> Profiles.older(p));
        Ui.deleteButton(x + w - 18, iy, p, "Delete", () -> {
            Profiles.delete(p);
            show(Profiles.current());
        });
        return iy + 20;
    }

    private static void here(Profile p, boolean always) {
        if (always) {
            settings().rules.removeIf(r -> r.use.equals("profile:" + p.id) && When.of(r) == When.PLACE && Profiles.here(r.place));
            FroschConfig.save();
        } else Profiles.addRule(When.PLACE, Session.world(), "profile:" + p.id);
    }

    // ---------- automatic ----------

    private void automatic(int y) {
        ProfileSettings s = settings();
        int w = w(), half = half(), start = page.begin(x1 - 2, y, x2 + 5, bottom), at = start + 2;
        Ui.toggle(x1, at, half, "Switch by itself", "When a rule ends, everything goes back to how it was before", s.automatic, v -> s.automatic = v);
        at = Ui.toggle(x2 - half, at, half, "Keep what I change", "What you change while a rule is on goes into its profile", s.keepChanges, v -> s.keepChanges = v);
        Rule on = Profiles.ruleOn();
        at = on == null ? Ui.section(x1, at + 2, w, "Your rules") : Ui.section(x1, at + 2, w, "Your rules", "Stop the one that is on", Profiles::release);
        if (s.rules.isEmpty()) at = Ui.empty(x1, at, w, Icon.REFRESH, "Pick below when something should change by itself");
        int end = sort.begin(s.rules.size(), x1, at, w, 1, RULE, GAP);
        // the one that hangs on the mouse is drawn last, above the others
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < s.rules.size(); i++) {
                Rule r = s.rules.get(i);
                if (sort.held(r) != (pass == 1)) continue;
                float[] spot = sort.at(r, i, "rule" + r.id);
                sort.drag(s.rules, r, spot[0], spot[1]);
                if (pass == 1) sort.lift(spot[0], spot[1], 8);
                rule(r, spot[0], spot[1], w, r == on);
            }
        }
        if (!Ui.dragging() && !order.equals(s.rules)) {
            order = List.copyOf(s.rules);
            FroschConfig.save();
        }
        if (s.rules.size() > 1) {
            Gfx.small(Gfx.clipSmall("The first rule that fits counts. Drag them to change the order.", w), x1 + 1, end, Gfx.DIM);
            end += 12;
        }
        page.end(start, add(end + 2, w));
    }

    /** One tile for every kind of rule. */
    private int add(int y, int w) {
        y = Ui.section(x1, y, w, "Add a rule");
        When[] all = When.values();
        int cols = w >= 480 ? all.length : 3;
        float tw = (w - GAP * (cols - 1)) / (float) cols;
        for (int i = 0; i < all.length; i++) {
            When when = all[i];
            float x = x1 + i % cols * (tw + GAP);
            int ty = y + i / cols * (42 + GAP);
            float a = Ui.surface(Anim.id("when", i), x, ty, x + tw, ty + 42, 8, false), size = 16 + 2 * a;
            Gfx.item(when.icon(), x + tw / 2 - size / 2, ty + 14 - size / 2, size);
            Gfx.smallCentered(Gfx.clipSmall(when.title, tw - 6), x + tw / 2, ty + 28, Gfx.TEXT);
            Ui.hit(x, ty, x + tw, ty + 42, () -> {
                Rule r = Profiles.addRule(when, when == When.PLACE ? Session.world() : "", "");
                page.top();
                choose(r, x2 - 200, top + 90);
            });
        }
        return y + (all.length + cols - 1) / cols * (42 + GAP);
    }

    private void choose(Rule r, float x, float y) {
        Ui.focus(null);
        Ui.popup(new Pick(id -> {
            r.use = id;
            FroschConfig.save();
        }), x, y);
    }

    private void rule(Rule r, float x, float y, float w, boolean on) {
        When when = When.of(r);
        if (when == null || !Ui.visible(y, y + RULE)) return;
        Ui.surface(Anim.id("rule" + r.id), x, y, x + w, y + RULE, 8, on);
        Gfx.item(when.icon(), x + 9, y + 11, 16);
        float right = 72, col = (w - 34 - right - 18) / 2, tx = x + 34 + col + 18;
        if (when == When.PLACE) places.computeIfAbsent(r, k -> new TextField("Address or name of the world", 80, to -> {
            k.place = to.strip();
            FroschConfig.save();
        }).set(k.place)).draw(x + 34, y + 10, col);
        else {
            Gfx.text(Gfx.clip(when.title, col), x + 34, y + 9, on ? Gfx.ACCENT : Gfx.TEXT);
            Gfx.small(Gfx.clipSmall(when.about, col), x + 34, y + 21, Gfx.MUTED);
        }
        Icon.NEXT.draw(x + 34 + col + 9, y + RULE / 2f, 9, on ? Gfx.ACCENT : Gfx.DIM);
        Action a = Actions.get(r.use);
        Ui.surface(Anim.id("ruleUse" + r.id), tx, y + 9, tx + col, y + 29, 6, false);
        if (a == null) Gfx.text(Gfx.clip(r.use.isEmpty() ? "Pick something" : "This is gone", col - 12), tx + 7, y + 15, Gfx.GOLD);
        else {
            Gfx.item(a.icon(), tx + 5, y + 12, 14);
            Gfx.text(Gfx.clip(a.title(), col - 30), tx + 24, y + 15, Gfx.TEXT);
        }
        Ui.hit(tx, y + 9, tx + col, y + 29, () -> choose(r, tx, y + 32));
        float rx = x + w - right;
        Ui.iconButton(rx + 3, y + 10, 18, Icon.IMAGE, r.textures ? Gfx.ACCENT : Gfx.DIM, r.textures ? "Changes the textures too" : "Leaves your textures alone, because loading them takes a moment", () -> {
            r.textures = !r.textures;
            FroschConfig.save();
        });
        Ui.switchAt(Anim.id("ruleOn" + r.id), rx + 25, y + 13, r.on);
        Ui.hit(rx + 23, y + 8, rx + 49, y + 30, () -> {
            r.on = !r.on;
            FroschConfig.save();
        });
        Ui.deleteButton(rx + 51, y + 10, r, "Delete", () -> {
            settings().rules.remove(r);
            FroschConfig.save();
        });
    }

    // ---------- popups ----------

    /** A list to pick a profile, a look or an outfit from. */
    private static final class Pick implements Ui.Popup {
        private static final int WIDE = 180, LINE = 19;
        private final List<Action> all = new ArrayList<>(Actions.forRules());
        private final Scroll list = new Scroll();
        private final Consumer<String> set;

        Pick(Consumer<String> set) {
            this.set = set;
        }

        @Override
        public int width() {
            return WIDE;
        }

        @Override
        public int height() {
            return 10 + LINE * Math.max(1, Math.min(9, all.size()));
        }

        @Override
        public void draw(int x, int y) {
            if (all.isEmpty()) Gfx.smallCentered("Save a profile first", x + WIDE / 2f, y + 11, Gfx.MUTED);
            int start = list.begin(x + 4, y + 5, x + WIDE - 2, y + height() - 5), at = start;
            for (Action a : all) {
                if (Ui.visible(at, at + LINE)) line(a, x + 4, at);
                at += LINE;
            }
            list.end(start, at);
        }

        private void line(Action a, int x, int y) {
            int w = WIDE - 10;
            if (Ui.over(x, y, x + w, y + LINE)) Gfx.round(x, y, x + w, y + LINE - 1, 5, Gfx.CARD_HOVER);
            String kind = a.group().title;
            Gfx.item(a.icon(), x + 4, y + 2, 14);
            Gfx.text(Gfx.clip(a.title(), w - 34 - Gfx.smallWidth(kind)), x + 23, y + 5, Gfx.TEXT);
            Gfx.smallRight(kind, x + w - 6, y + 6, Gfx.DIM);
            Ui.hit(x, y, x + w, y + LINE, () -> {
                Ui.closePopup();
                set.accept(a.id());
            });
        }
    }

    /** Pictures for a profile. */
    private record Icons(Profile p) implements Ui.Popup {
        private static final int COLS = 8, TILE = 22;

        @Override
        public int width() {
            return COLS * TILE + 10;
        }

        @Override
        public int height() {
            return (ICONS.length + COLS - 1) / COLS * TILE + 10;
        }

        @Override
        public void draw(int x, int y) {
            for (int i = 0; i < ICONS.length; i++) {
                String id = ICONS[i];
                Ui.tile("profileIcon" + i, x + 6 + i % COLS * TILE, y + 6 + i / COLS * TILE, TILE - 2, MyLooks.icon(id), id.equals(p.icon), () -> {
                    p.icon = id;
                    Profiles.save();
                    Ui.closePopup();
                });
            }
        }
    }

    // ---------- card ----------

    /** The small moving picture on the card of this page: menus in different designs that go to the front one after the other. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        int[] designs = {0, 7, 5, 3, 9};
        float w = Math.min((x2 - x1) * 0.44f, (y2 - y1) * 0.92f), h = w * 0.64f, cx = (x1 + x2) / 2, cy = (y1 + y2) / 2;
        float turn = t * 0.45f, step = Anim.inOut(Anim.clamp((turn % 1 - 0.68f) / 0.32f));
        for (int i = 3; i >= 0; i--) {
            float place = i - step, seen = place < 0 ? 1 + place : place > 2 ? 3 - place : 1;
            if (seen <= 0.02f) continue;
            float k = 1 - 0.14f * Math.max(0, place), x = cx + (place - 0.9f) * w * (0.36f + 0.05f * lift), y = cy - Math.max(0, place) * h * 0.05f;
            float old = Gfx.fade(seen);
            Sample.window(Designs.PRESETS.get(designs[Math.floorMod((int) turn + i, designs.length)]).design(), x - w / 2 * k, y - h / 2 * k, x + w / 2 * k, y + h / 2 * k);
            Gfx.unfade(old);
        }
    }
}
