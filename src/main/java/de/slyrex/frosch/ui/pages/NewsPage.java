package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.phone.Phone;
import de.slyrex.frosch.phone.PhoneCard;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Pal;
import de.slyrex.frosch.ui.Previews;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What is new in this version, with links to the pages. */
public class NewsPage extends Page {
    private static final String VERSION = "5.0.4";

    /** page: what a click opens. slot: shows the new cosmetics of this kind instead of the picture of the page. app: the app of the phone that is opened and shown, or null. */
    record Entry(Module page, Slot slot, String app, String title, String text) {
        Entry(Module page, String title, String text) {
            this(page, null, null, title, text);
        }

        Entry(Slot slot, String title, String text) {
            this(Module.COSMETICS, slot, null, title, text);
        }

        Entry(String app, String title, String text) {
            this(Module.PHONE, null, app, title, text);
        }
    }

    private record Group(String title, Entry... entries) {
    }

    private static final Group[] NEW = {
            new Group("Since 5.0.1",
                    new Entry("phone", "Your phone stays in your hand", "Just walk while the phone is open. It gets smaller and stays on the screen, and H makes it big again."),
                    new Entry("settings", "Two more secrets", "Two new codes bring a dark red and a light blue design, each with its own buddy. Enter them in the phone under Settings."),
                    new Entry("frogtime", "Smooth calls", "The game no longer slows down when you stand still and talk. With Video on Sharp your friends get up to 20 pictures a second."),
                    new Entry("settings", "A second secret", "Somewhere there is a new code. It opens a design, 9 cosmetics and an emote. Enter it in the phone under Settings."),
                    new Entry("frogtime", "You in the real world", "In a video call your friends see you from the front with the world around you, like with F5."),
                    new Entry("phone", "Walk while you talk", "Just walk in a video call. The phone stays small in the corner, and H brings the buttons back."),
                    new Entry("settings", "A better microphone", "A quiet microphone gets louder by itself. You can test yours in the settings of the phone, under Calls.")),
            new Group("The Frog-Phone",
                    new Entry("", "A phone for your pocket", "Press H. It has a home screen, 16 apps, and a case, a wallpaper and sounds of your choice."),
                    new Entry("frogtime", "Calls and video calls", "Add your friends and call them, alone or as a group. Show your player, or turn the camera around."),
                    new Entry("messages", "Messages", "Write to friends and groups, and send photos, stickers and places."),
                    new Entry("games", "Games for two", "Chess, Sea Battle, Four in a Row and more against friends or your buddy, with leaderboards.")),
            new Group("You",
                    new Entry(Module.NAMETAGS, "Nametags", "Give your name a sign, colors, a picture and a title. You can see your own name too."),
                    new Entry(Module.MOVES, "Emotes", "Hold B and pick one: wave, dance, hop like a frog, or high five somebody next to you."),
                    new Entry(Slot.HAT, "New hats", "Pancakes, a beehive, a lighthouse and more, and new things for your face, your back and your feet."),
                    new Entry(Slot.BUDDY, "New buddies", "A strider, a mooshroom, a mountain goat and a hamster in its ball."),
                    new Entry(Slot.KILL, "New finishers", "An express train, a chicken and a strike."),
                    new Entry(Module.BUDDY, "Your buddy is everywhere", "It sits in the menu, on the HUD and on your phone, where the frog was before.")),
            new Group("More",
                    new Entry(Module.GENERAL, "Enter a code", "Some codes open secret things. The field is on the page General."),
                    new Entry(Slot.AURA, "Better glass and light", "See-through parts of cosmetics no longer hide each other."))};

    private record Old(String version, String text) {
    }

    private static final Old[] BEFORE = {
            new Old("4.0", "All cosmetics made new, with 4 to 17 styles each, buddies with moods, a start page out of parts, the HUD editor, themes, profiles, hotkeys, statistics, tasks, small games, item search, the builder and the gallery."),
            new Old("3.2", "Faces and trails, private messages as their own chat, quick switches and your own looks, painted skies, hit marker and kill banner, places with a beam of light, and map art with several levels."),
            new Old("3.1", "Hats sit close to the head and move up over a helmet, the Royal set has a new crown, and a crowd of players with cosmetics needs less time per frame.")};

    /** Every entry one after the other, for the start page. */
    static final List<Entry> ALL = new ArrayList<>();

    static {
        for (Group g : NEW) ALL.addAll(List.of(g.entries));
    }

    private static final int H = 60, GAP = 8;
    private static final HomeScenes BANNER = new HomeScenes("news");
    /** The new things of every kind. */
    private static final Map<Slot, List<Thing>> NOW = new EnumMap<>(Slot.class);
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
        Pal.draw(fx - 24, fy - 36 - 7 * hop, 4);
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
            if (e.app == null) s.open(e.page);
            else Phone.open(e.app);
        });
    }

    /** The picture of an entry: its page, or cosmetics one after the other. */
    static void picture(Entry e, float x1, float y1, float x2, float y2, float lift) {
        if (e.app == null && e.slot == null) {
            Previews.draw(e.page, x1, y1, x2, y2, lift);
            return;
        }
        Gfx.round(x1, y1, x2, y2, 7, 7, 0x40000000, Gfx.alpha(Gfx.ACCENT, 0.05f + 0.06f * lift));
        if (e.app != null) {
            Ui.clip(x1, y1, x2, y2);
            PhoneCard.draw(e.app, x1, y1, x2, y2, Anim.time(), lift);
            Ui.unclip();
            return;
        }
        List<Thing> all = NOW.computeIfAbsent(e.slot, k -> Wardrobe.all(k).stream().filter(Thing::isNew).toList());
        int step = (int) (Anim.time() / 1.7f);
        // every thing shows two of its styles
        Thing thing = all.get(step / 2 % all.size());
        int style = thing.styles().isEmpty() ? 0 : step % thing.styles().size();
        float h = y2 - y1, pop = 0.82f + 0.18f * Anim.out(Anim.fresh("newsThing" + e.title, step, 0.3f));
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
