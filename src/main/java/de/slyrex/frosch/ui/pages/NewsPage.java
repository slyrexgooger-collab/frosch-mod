package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Previews;
import de.slyrex.frosch.ui.Tab;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What is new in this version, with links to the pages. */
public class NewsPage extends Page {
    private static final String VERSION = "4.0";

    /** page: what a click opens, null = the start page. slot: shows cosmetics of this kind instead of the picture of the page. */
    record Entry(Module page, Slot slot, String title, String text) {
        Entry(Module page, String title, String text) {
            this(page, null, title, text);
        }
    }

    private record Group(String title, Entry... entries) {
    }

    private static final Group[] NEW = {
            new Group("Cosmetics and looks",
                    new Entry(Module.COSMETICS, Slot.HAT, "All cosmetics, made new", "Everything is rebuilt in Minecraft style, and every single thing comes in 4 to 17 styles."),
                    new Entry(Module.BUDDY, Slot.BUDDY, "48 buddies with moods", "They jump when they are happy, fall asleep, get scared and get angry."),
                    new Entry(Module.COSMETICS, Slot.AURA, "New things to wear", "More hats, faces, auras, trails and finishers to pick from."),
                    new Entry(Module.MIXER, "Crew packs first", "The texture mixer starts with the packs of the crew.")),
            new Group("Your screen, your way",
                    new Entry(null, "A start page out of parts", "Move, resize and add what you need, and pick a scene and a pose for your figure."),
                    new Entry(Module.HUD, "More than fifty HUD parts", "Put them where you want them in the new HUD editor."),
                    new Entry(Module.DESIGN, "Themes and your own design", "Change the colors, shapes and fonts of the whole menu."),
                    new Entry(Module.PROFILES, "Profiles", "Save all your settings, share them, and switch with one click."),
                    new Entry(Module.HOTKEYS, "Hotkeys and a wheel", "Put switches, looks, profiles and pages on your own keys."),
                    new Entry(Module.SCREEN, "Screen effects", "Film bars, color looks, frames, and petals or snow that fall.")),
            new Group("Play",
                    new Entry(Module.BUDDY, "Your buddy", "It has a page of its own now, with its name, level and tricks."),
                    new Entry(Module.TASKS, "Tasks", "Something new to do every day, and long goals."),
                    new Entry(Module.STATS, "Statistics", "See what you did today and over time."),
                    new Entry(Module.GAMES, "Five small games", "Hop, catch flies, merge ores and find the creepers. High scores count, and your buddy gets flies.")),
            new Group("Tools",
                    new Entry(Module.SEARCH, "Item search", "Type what you look for, and chests show where it is."),
                    new Entry(Module.BUILDER, "Builder", "Plans for circles, spheres and domes, block colors, portals and amounts."),
                    new Entry(Module.GALLERY, "Gallery", "All your screenshots as a wall, with favorites and a big view.")),
            new Group("Under the hood",
                    new Entry(Module.PERFORMANCE, "Faster", "The mod needs less time per frame, and you decide how much it may cost."))};

    private record Old(String version, String text) {
    }

    private static final Old[] BEFORE = {
            new Old("3.2", "Faces and trails, private messages as their own chat, quick switches and your own looks, painted skies, hit marker and kill banner, places with a beam of light, and map art with several levels."),
            new Old("3.1", "Hats sit close to the head and move up over a helmet, the Royal set has a new crown, and a crowd of players with cosmetics needs less time per frame.")};

    /** Every entry one after the other, for the start page. */
    static final List<Entry> ALL = new ArrayList<>();

    static {
        for (Group g : NEW) ALL.addAll(List.of(g.entries));
    }

    private static final int H = 60, GAP = 8;
    private static final HomeScenes BANNER = new HomeScenes("news"), SMALL = new HomeScenes("news_small");
    /** The texts in lines for each entry. */
    private final Map<Object, HomeWidgets.Lines> lines = new HashMap<>();

    @Override
    public int render(int y) {
        y = banner(y) + 12;
        int cols = w() >= 440 ? 2 : 1, cw = (w() - GAP * (cols - 1)) / cols;
        for (Group g : NEW) {
            y = Ui.section(x1, y, w(), g.title);
            for (int i = 0; i < g.entries.length; i++) {
                int cy = y + i / cols * (H + GAP);
                if (Ui.visible(cy, cy + H)) card(g.entries[i], x1 + i % cols * (cw + GAP), cy, cw);
            }
            y += (g.entries.length + cols - 1) / cols * (H + GAP) + 4;
        }
        y = Ui.section(x1, y, w(), "Versions before");
        for (Old o : BEFORE) y = old(o, y);
        return y;
    }

    private int banner(int y) {
        int b = y + 76;
        float fx = x2 - Math.min(90, w() * 0.2f), fy = b - 12;
        BANNER.draw(HomeScenes.mine(), x1, y, x2, b, 12, fx, fy, 2, HomeScenes.LEFT);
        float hop = Math.max(0, (float) Math.sin(Anim.time() * 2.2f));
        Frog.draw(fx - 24, fy - 36 - 7 * hop, 4);
        Gfx.text(true, 22, "Frosch " + VERSION, x1 + 18, y + 18, 0xFFFFFFFF);
        Gfx.text(Gfx.clip("Everything that is new. A click opens the page.", w() * 0.62f), x1 + 18, y + 47, 0xDCFFFFFF);
        Gfx.outline(x1, y, x2, b, 12, Gfx.STROKE);
        return b;
    }

    private void card(Entry e, int x, int y, int w) {
        float a = Ui.surface(Anim.id("news" + e.title), x, y, x + w, y + H, 10, false), lift = Anim.spring("newsLift" + e.title, a > 0.5f ? 1 : 0);
        picture(e, x + 5, y + 5, x + 85, y + H - 5, lift);
        float tx = x + 95, room = x + w - tx - 22;
        Gfx.bold(Gfx.clipBold(e.title, room), tx, y + 10, Gfx.TEXT);
        lines.computeIfAbsent(e, k -> new HomeWidgets.Lines()).draw(e.text, tx, y + 23, room, 3, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, 0.4f * a));
        Icon.NEXT.draw(x + w - 13 + 2 * a, y + H / 2f, 9, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        Ui.hit(x, y, x + w, y + H, () -> {
            if (e.page == null) s.open(Tab.HOME);
            else s.open(e.page);
        });
    }

    /** The picture of an entry: its page, or cosmetics one after the other. */
    static void picture(Entry e, float x1, float y1, float x2, float y2, float lift) {
        if (e.slot == null && e.page != null) {
            Previews.draw(e.page, x1, y1, x2, y2, lift);
            return;
        }
        int step = (int) (Anim.time() / 1.7f);
        if (e.slot == null) {
            HomeScenes.Kind[] kinds = HomeScenes.Kind.values();
            SMALL.draw(kinds[step / 2 % kinds.length], x1, y1, x2, y2, 7, x1 + (x2 - x1) * 0.66f, y2 - 7, 1, HomeScenes.NONE);
            Frog.draw(x1 + (x2 - x1) * 0.66f - 12, y2 - 25, 2);
            return;
        }
        List<Thing> all = Wardrobe.all(e.slot);
        // hats show their styles, everything else one thing after the other
        Thing thing = all.get((e.slot == Slot.HAT ? step / 5 : step) * 7 % all.size());
        int style = thing.styles().isEmpty() ? 0 : step % thing.styles().size();
        float h = y2 - y1, pop = 0.82f + 0.18f * Anim.out(Anim.fresh("newsThing" + e.title, step, 0.3f));
        Gfx.round(x1, y1, x2, y2, 7, 7, 0x40000000, Gfx.alpha(Gfx.ACCENT, 0.05f + 0.06f * lift));
        Ui.clip(x1, y1, x2, y2);
        HomeWidgets.model(thing, style).draw((x1 + x2) / 2, (y1 + y2) / 2 + (e.slot == Slot.HAT ? h * 0.08f : 0), h * 0.92f * pop, lift);
        Ui.unclip();
    }

    private int old(Old o, int y) {
        HomeWidgets.Lines text = lines.computeIfAbsent(o, k -> new HomeWidgets.Lines());
        float tx = x1 + 48, room = w() - 60;
        int h = 16 + Math.max(1, text.count()) * 9;
        Ui.card(x1, y, x2, y + h);
        float vw = Gfx.smallBoldWidth(o.version) + 12;
        Gfx.pill(x1 + 10, y + 6, x1 + 10 + vw, y + 18, Gfx.ACCENT_BG);
        Gfx.smallBold(o.version, x1 + 16, y + 9, Gfx.ACCENT);
        text.draw(o.text, tx, y + 9, room, 9, Gfx.MUTED);
        return y + h + 6;
    }

    /** The small moving picture on the card of this page. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float cx = (x1 + x2) / 2, h = y2 - y1, start = y2 - h * 0.12f;
        // rockets go up one after the other and burst into sparks
        for (int i = 0; i < 3; i++) {
            float p = (t * 0.42f + i / 3f) % 1, x = cx + (i - 1) * Math.min(h * 0.85f, (x2 - x1) * 0.3f), top = y1 + h * (0.3f + 0.1f * (i % 2));
            int color = i == 0 ? Gfx.ACCENT : i == 1 ? Gfx.GOLD : Gfx.TEXT;
            if (p < 0.45f) {
                float y = Anim.lerp(start, top, Anim.out(p / 0.45f)), size = h * 0.24f;
                Gfx.item(Module.NEWS.stack(), x - size / 2, y - size / 2, size);
                continue;
            }
            float open = Anim.out((p - 0.45f) / 0.55f), fade = 1 - Anim.clamp((p - 0.7f) / 0.3f);
            Gfx.glow(x, top, h * 0.4f, h * 0.4f, Gfx.alpha(color, 0.3f * fade));
            for (int k = 0; k < 12; k++) {
                double a = Math.PI * 2 * k / 12;
                float r = h * (k % 2 == 0 ? 0.3f : 0.18f) * open, px = x + r * (float) Math.cos(a), py = top + r * (float) Math.sin(a) + h * 0.12f * open * open, d = h * 0.018f + 0.5f;
                Gfx.fill(px - d, py - d, px + d, py + d, Gfx.alpha(color, fade));
            }
        }
    }
}
