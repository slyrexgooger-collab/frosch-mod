package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.TagSettings;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Tag;
import de.slyrex.frosch.cosmetic.TagArt;
import de.slyrex.frosch.cosmetic.TagShow;
import de.slyrex.frosch.feature.Looks;
import de.slyrex.frosch.feature.Secrets;
import de.slyrex.frosch.phone.PhoneScreen;
import de.slyrex.frosch.phone.Tags;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TagView;
import de.slyrex.frosch.ui.Ui;

import java.util.List;
import java.util.Random;

/** The name above the own head: signs, colors, small pictures and titles. The figure on the left shows it like the others see it. */
public class NametagPage extends Page {
    private record Idea(String name, String look) {
    }

    private static final String[] TABS = {"Sign", "Letters", "Settings"};
    /** The last ones belong to the secrets. */
    private static final Idea[] IDEAS = {new Idea("Pond", "lily.1.f6ffdc.b8f5c8.frog.friend.2"), new Idea("Royal", "gold.0.4a2a00.4a2a00.crown.king.0"), new Idea("Ice", "frame.2.7fd4ff.ffffff.flake..2"),
            new Idea("Magma", "lava.1.ffe58a.ff9a2e.flame.boss.2"), new Idea("Love", "hearts.0.ffffff.ffc2cd.heart..2"), new Idea("Crystal", "crystal.4.e3c8ff.c98bff.crystal.crystal.2"),
            new Idea("Starlight", "night.5.fff3c0.8fa8ff.moon.owl.2"), new Idea("Neon", "neon.2.5eead4.ff6ad5.bolt..2"), new Idea("Workshop", "wood.0.fff0d0.fff0d0..builder.2"),
            new Idea("Coins", "coins.4.ffd92e.fff7b8.coin.rich.2"), new Idea("Bananas", "bananas.0.4a2a0c.4a2a0c.banana.banana.0"),
            new Idea("Red frog", "smoke.0.f4ecd8.f4ecd8.redfrog.smoke.2"), new Idea("Blue sheep", "sheep.0.0b3c48.0b3c48.sheep.sheep.0")};
    private static int tab;
    private final Scroll scroll = new Scroll();
    private String me = "";

    public NametagPage() {
        Portrait.face(200);
    }

    private static TagSettings settings() {
        return FroschConfig.get().tag;
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        me = mc().getUser().getName();
        int left = Math.max(130, Math.min(w() * 46 / 100, (bottom - y) * 12 / 10)), x = x1 + left + 10, w = x2 - x;
        stage(x1, y, x1 + left, bottom - 4);
        int top = Ui.tabs("tagTab", x, y, w, TABS, tab, i -> {
            tab = i;
            scroll.top();
        });
        int start = scroll.begin(x - 3, top - 2, x2 + 1, bottom), end = switch (tab) {
            case 0 -> signs(x, start + 2, w - 5);
            case 1 -> letters(x, start + 2, w - 5);
            default -> rules(x, start + 2, w - 5);
        };
        scroll.end(start, end);
        return bottom;
    }

    private static void save() {
        settings().on = true;
        FroschConfig.save();
    }

    // ---------- the figure ----------

    private void stage(float x, float y, float r, float b) {
        TagSettings c = settings();
        Scene.draw(x, y, r, b, 10, 1, false);
        float cx = (x + r) / 2, floor = b - 26, w = r - x;
        Outfit worn = Outfit.mine();
        Tag look = Tag.mine();
        // the name stands half a block above the hat, and a title needs some more room
        float blocks = 2.75f + TagShow.high(worn), tall = Math.min((floor - y - 10) / blocks, (w - 10) / Math.max(1.6f, TagShow.wide())) * 2.05f;
        tall = Anim.to("tagTall", tall, 8);
        Scene.pad(cx, floor, w * 0.26f);
        Portrait.Box box = new Portrait.Box(x, y, r, b);
        Portrait.turnable(box);
        if (c.on && !c.none) Portrait.pose(s -> TagShow.dress(s, look, worn));
        if (!Portrait.draw(cx, floor + 1, tall, 0.06f, worn, box)) {
            if (c.on && !c.none) TagView.draw(look, me, cx, (y + floor) / 2, w - 16, 1.6f, Anim.time());
            Gfx.smallCentered("Join a world to see yourself here", cx, b - 14, 0xB0FFFFFF);
        } else Gfx.smallCentered(c.none ? "All names are hidden" : c.on ? "Drag to turn" : "Your name looks like always", cx, b - 14, 0xB0FFFFFF);
        Gfx.outline(x, y, r, b, 10, Gfx.STROKE);
        Ui.iconButton(r - 24, b - 24, 18, Icon.DICE, "Surprise me", this::surprise);
    }

    private void surprise() {
        Random rnd = new Random();
        TagSettings c = settings();
        List<TagArt.Plate> plates = TagArt.plates();
        List<TagArt.Picture> pictures = TagArt.pictures();
        List<String[]> titles = TagArt.titles();
        c.plate = plates.get(rnd.nextInt(plates.size())).id();
        c.icon = rnd.nextInt(5) == 0 ? "" : pictures.get(rnd.nextInt(pictures.size())).id();
        c.title = rnd.nextInt(3) == 0 ? "" : titles.get(rnd.nextInt(titles.size()))[0];
        c.mode = rnd.nextInt(Tag.MODES.length);
        c.first = Looks.COLORS[rnd.nextInt(Looks.COLORS.length)];
        c.second = Looks.COLORS[rnd.nextInt(Looks.COLORS.length)];
        c.shadow = true;
        save();
    }

    // ---------- signs ----------

    private int signs(int x, int y, int w) {
        TagSettings c = settings();
        y = Ui.section(x, y, w, "Ready-made");
        List<Idea> ideas = Secrets.open(List.of(IDEAS));
        int cols = w >= 330 ? 3 : 2, gap = 5, h = 34, n = ideas.size();
        float tw = (w - gap * (cols - 1)) / (float) cols;
        String now = Tag.mine().code();
        for (int i = 0; i < n; i++) {
            Idea idea = ideas.get(i);
            tile("tagIdea", i, x + i % cols * (tw + gap), y + i / cols * (h + gap), tw, h, idea.look.equals(now) && c.on, idea.name, Tag.read(idea.look), () -> take(Tag.read(idea.look)));
        }
        y += (n + cols - 1) / cols * (h + gap);
        y = Ui.section(x, y + 4, w, "All signs");
        List<TagArt.Plate> plates = TagArt.plates();
        Tag mine = Tag.mine();
        for (int i = 0; i < plates.size(); i++) {
            TagArt.Plate p = plates.get(i);
            tile("tagPlate", i, x + i % cols * (tw + gap), y + i / cols * (h + gap), tw, h, c.on && p.id().equals(mine.plate()), p.title(),
                    new Tag(p.id(), mine.mode(), mine.first(), mine.second(), mine.icon(), "", mine.flags()), () -> {
                        c.plate = p.id();
                        save();
                    });
        }
        return y + (plates.size() + cols - 1) / cols * (h + gap);
    }

    private static void take(Tag look) {
        TagSettings c = settings();
        c.plate = look.plate();
        c.mode = look.mode();
        c.first = look.first();
        c.second = look.second();
        c.icon = look.icon();
        c.title = look.title();
        c.bold = (look.flags() & Tag.BOLD) != 0;
        c.shadow = (look.flags() & Tag.SHADOW) != 0;
        save();
    }

    /** A tile with a name in a look and a word below it. */
    private void tile(String id, int i, float x, float y, float w, float h, boolean on, String name, Tag look, Runnable action) {
        if (!Ui.visible((int) y, (int) (y + h))) return;
        float a = Ui.surface(Anim.id(id, i), x, y, x + w, y + h, 7, on);
        TagView.draw(look, me, x + w / 2, y + 12.5f, w - 8, 0.9f + 0.05f * a, Anim.time());
        Gfx.smallCentered(Gfx.clipSmall(name, w - 6), x + w / 2, y + h - 10.5f, on ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Ui.hit(x, y, x + w, y + h, action);
    }

    // ---------- letters ----------

    private int letters(int x, int y, int w) {
        TagSettings c = settings();
        Tag mine = Tag.mine();
        y = Ui.section(x, y, w, "Colors");
        int cols = w >= 240 ? 3 : 2, gap = 5, h = 34;
        float tw = (w - gap * (cols - 1)) / (float) cols;
        for (int i = 0; i < Tag.MODES.length; i++) {
            int n = i;
            tile("tagMode", i, x + i % cols * (tw + gap), y + i / cols * (h + gap), tw, h, c.on && mine.mode() == i, Tag.MODES[i], new Tag(mine.plate(), i, mine.first(), mine.second(), "", "", mine.flags()), () -> {
                c.mode = n;
                save();
            });
        }
        y += (Tag.MODES.length + cols - 1) / cols * (h + gap);
        if (c.mode != Tag.RAINBOW) y = Ui.color(x, y, w, "First color", c.first, Looks.COLORS, v -> {
            c.first = v;
            save();
        });
        // the frame and the neon light show the second color too
        y = Ui.color(x, y, w, "Second color", c.second, Looks.COLORS, v -> {
            c.second = v;
            save();
        });
        y = Ui.toggle(x, y, w, "Bold", c.bold, v -> c.bold = v);
        y = Ui.toggle(x, y, w, "Shadow", "A dark edge below the letters", c.shadow, v -> c.shadow = v);

        y = Ui.section(x, y + 4, w, "Small picture");
        List<TagArt.Picture> all = TagArt.pictures();
        float size = 24, step = size + 4;
        int fit = Math.max(1, (int) ((w + 4) / step));
        for (int i = -1; i < all.size(); i++) {
            TagArt.Picture p = i < 0 ? null : all.get(i);
            String id = p == null ? "" : p.id();
            float px = x + (i + 1) % fit * step, py = y + (i + 1) / fit * step;
            if (!Ui.visible((int) py, (int) (py + size))) continue;
            float a = Ui.surface(Anim.id("tagIcon", i), px, py, px + size, py + size, 6, c.icon.equals(id));
            if (p == null) Icon.CLOSE.draw(px + size / 2, py + size / 2, 9, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
            else TagView.picture(p, px + size / 2, py + size / 2 - a, 1.7f + 0.2f * a);
            Ui.tip(px, py, px + size, py + size, p == null ? "No picture" : p.title());
            Ui.hit(px, py, px + size, py + size, () -> {
                c.icon = id;
                save();
            });
        }
        y += (int) ((all.size() + fit) / fit * step) + 2;

        y = Ui.section(x, y + 4, w, "Title above the name");
        int cx = x;
        cx = Ui.chip(cx, y, "None", c.title.isEmpty(), () -> {
            c.title = "";
            save();
        }) + 4;
        for (String[] t : TagArt.titles()) {
            if (cx + Gfx.width(t[1]) + 16 > x + w) {
                cx = x;
                y += 20;
            }
            cx = Ui.chip(cx, y, t[1], c.title.equals(t[0]), () -> {
                c.title = t[0];
                save();
            }) + 4;
        }
        return y + 22;
    }

    // ---------- settings ----------

    private int rules(int x, int y, int w) {
        FroschConfig all = FroschConfig.get();
        TagSettings c = all.tag;
        y = Ui.section(x, y, w, "Your name");
        y = Ui.toggle(x, y, w, "Use my look", "Off: your name looks like in the normal game", c.on, v -> c.on = v);
        y = Ui.toggle(x, y, w, "See my own name", "In the view from outside, with F5", c.own, v -> c.own = v);
        y = Ui.toggle(x, y, w, "Show it to others", "Everybody with the mod and a Frog-Phone sees your look", c.share, v -> c.share = v);
        String news = !c.on || !c.share ? "Only you see your look." : Tags.shared() ? "The others with a Frog-Phone see your look now."
                : !all.phone.started ? "The others see it as soon as your Frog-Phone is set up." : "Your Frog-Phone has no connection right now, so only you see your look.";
        y = Gfx.wrapSmall(news, x + 2, y + 2, w - 4, Gfx.MUTED) + 5;
        if (c.on && c.share && !all.phone.started) {
            Ui.button(x, y, Math.min(w, 130), 18, Icon.PHONE, "Set up the phone", PhoneScreen::open);
            y += 24;
        }
        y = Ui.section(x, y + 4, w, "All names");
        y = Ui.toggle(x, y, w, "Looks of the others", "Signs and colors of the others with the mod", c.others, v -> c.others = v);
        y = Ui.slider(x, y, w, "Size", c.size, 50, 100, 5, " %", v -> c.size = v);
        y = Ui.toggle(x, y, w, "Hide all names", "For pictures and films", c.none, v -> c.none = v);
        return Gfx.wrapSmall("Who sneaks or is invisible has no sign. A name is seen from as far away as in the normal game.", x + 2, y + 2, w - 4, Gfx.DIM) + 6;
    }
}
