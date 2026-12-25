package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PetSettings;
import de.slyrex.frosch.config.PetSettings.Note;
import de.slyrex.frosch.config.PetSettings.Pal;
import de.slyrex.frosch.cosmetic.Acts.Trick;
import de.slyrex.frosch.cosmetic.BuddyLife;
import de.slyrex.frosch.cosmetic.Fit;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Sets;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.feature.BuddyCare.Snack;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.hud.HudPart;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Your buddy at its pond: stroke it, feed it, give it a name, let it do tricks and read what you did together. Below that the sets of things that belong together. */
public class BuddyPage extends Page {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
    private static final BuddyView VIEW = new BuddyView(), CARD = new BuddyView();
    private static final int SCENE = 172;

    /** A heart that rises, or a snack on its way to the mouth. */
    private record Bit(float x, float y, long at, Snack snack) {
        float age() {
            return (Anim.now() - at) / 1e9f;
        }
    }

    private final List<Bit> bits = new ArrayList<>();
    private final TextField name = new TextField("Give it a name", 16, BuddyCare::rename);
    /** Whose name the field shows. */
    private String named;
    /** How far the mouse has gone over the fur since the last heart. */
    private float stroked;
    private boolean touching;
    /** Where the mouse was in the last picture, and whether it has moved since then. */
    private float lastX, lastY;
    private boolean moves;
    /** The buddies in the row below the pond, and for which state of the settings it was made. */
    private List<Thing> row = List.of();
    private String rowFor = "";
    /** What the player wore before a set was put on. */
    private static Outfit before;
    private Sets.Family tried;

    @Override
    public int render(int y) {
        moves = Ui.mouseX != lastX || Ui.mouseY != lastY;
        y = draw(y);
        lastX = Ui.mouseX;
        lastY = Ui.mouseY;
        return y;
    }

    private int draw(int y) {
        Pal p = BuddyCare.pal();
        if (p == null) return sets(choose(y));
        if (moves) BuddyLife.MINE.wake();
        boolean wide = w() >= 440;
        int lw = wide ? Math.round(w() * 0.6f) : w(), x = wide ? x1 + lw + 10 : x1, w = x2 - x, first = y;
        int left = scene(p, y, lw);
        left = row(left, lw);
        left = snacks(p, left, lw);
        left = tricks(left, lw);
        int right = about(p, x, wide ? first : left, w);
        right = diary(x, right, w, wide ? Math.max(2, (left - right - 17) / 15) : 5);
        y = sets(settings(Math.max(left, right)));
        flying(first, lw);
        return y;
    }

    // ---------- the pond ----------

    private int scene(Pal p, int y, int w) {
        float cx = middle(w), feet = y + SCENE - 27, pixel = Math.min(8.6f, 108 / (VIEW.top() + 5)), half = 5.5f * pixel, head = feet - VIEW.top() * pixel;
        Scene.draw(x1, y, x1 + w, y + SCENE, 10, 1, BuddyCare.day());
        Ui.clip(x1, y, x1 + w, y + SCENE);
        Scene.pad(cx, feet + 3, 48);
        // it looks at the mouse
        VIEW.draw(cx, feet, pixel, Anim.to("buddyLooks", Math.max(-40, Math.min(40, (cx - Ui.mouseX) / w * 130)), 6), 60);
        touch(cx - half, head, cx + half, feet);
        for (Iterator<Bit> i = bits.iterator(); i.hasNext(); ) {
            Bit b = i.next();
            if (b.snack != null) continue;
            float a = b.age() / 1.2f;
            if (a >= 1) i.remove();
            else Icon.HEART_ON.draw(b.x + 5 * (float) Math.sin(a * 6 + b.x), b.y - 34 * Anim.out(a), 5 + 7 * Anim.back(Math.min(1, a * 4)), Gfx.alpha(Gfx.RED, Math.min(1, 2 - 2 * a)));
        }
        flies(y, cx, w);
        float under = label(BuddyCare.name(), x1 + 8, y + 8, true);
        label(BuddyCare.mood(), x1 + 8, under + 3, false);
        joy(p, x1 + w - 8, y + 8);
        String count = "" + FroschConfig.get().pet.flies;
        float cw = Gfx.smallBoldWidth(count) + 26, fx = x1 + w - 8 - cw, fy = y + SCENE - 23;
        shade(fx, fy, fx + cw, fy + 15);
        BuddyView.fly(fx + 11, fy + 7.5f, 1.5f);
        Gfx.smallBold(count, fx + 19, fy + 4.5f, Gfx.TEXT);
        Ui.tip(fx, fy, fx + cw, fy + 15, "Your flies. They come to the pond, while you play and for tasks");
        BuddyView.bubble(BuddyCare.says(), cx + half * 0.7f, head - 3, true, x1 + 6, x1 + w - 6, BuddyCare.saysNow());
        Ui.unclip();
        Gfx.outline(x1, y, x1 + w, y + SCENE, 10, Gfx.STROKE);
        return y + SCENE + 6;
    }

    /** Where the buddy sits: a little to the left, because the moon is on the right. */
    private float middle(int w) {
        return x1 + w * 0.46f;
    }

    /** Going over the fur with the mouse strokes it, a click too. */
    private void touch(float ax, float ay, float bx, float by) {
        boolean on = Ui.over(ax, ay, bx, by);
        if (on) {
            if (touching) stroked += (float) Math.hypot(Ui.mouseX - lastX, Ui.mouseY - lastY);
            if (stroked > 42) stroke();
        }
        touching = on;
        Ui.hit(ax, ay, bx, by, this::stroke);
    }

    private void stroke() {
        stroked = 0;
        if (bits.size() < 24) bits.add(new Bit(Ui.mouseX, Ui.mouseY - 4, Anim.now(), null));
        BuddyCare.stroke();
    }

    /** The flies that wait at the pond. A click catches one. */
    private void flies(int y, float cx, int w) {
        float t = Anim.time();
        for (int i = 0; i < BuddyCare.waiting(); i++) {
            float fx = cx + w * (0.3f * (float) Math.sin(t * 0.55f + i * 2.1f + 1) + 0.04f), fy = y + 62 + 20 * (float) Math.sin(t * 0.93f + i * 1.7f);
            boolean on = Ui.over(fx - 10, fy - 9, fx + 10, fy + 9);
            Gfx.glow(fx, fy, 13, 13, Gfx.alpha(Gfx.GOLD, on ? 0.5f : 0.22f));
            BuddyView.fly(fx, fy, on ? 2.2f : 1.8f);
            Ui.tip(fx - 10, fy - 9, fx + 10, fy + 9, "Catch it");
            Ui.hit(fx - 10, fy - 9, fx + 10, fy + 9, () -> {
                BuddyCare.catchFly();
                Ui.note("+1 fly");
            });
        }
    }

    /** Five hearts that show how happy it is. */
    private void joy(Pal p, float right, float y) {
        shade(right - 59, y, right, y + 15);
        for (int i = 0; i < 5; i++) {
            float x = right - 49 + i * 10, full = Anim.clamp(Anim.to("buddyJoy", p.joy, 5) / 20 - i);
            Icon.HEART.draw(x, y + 7.5f, 9, Gfx.DIM);
            if (full > 0) Icon.HEART_ON.draw(x, y + 7.5f, 9 * (0.55f + 0.45f * full), Gfx.alpha(Gfx.RED, 0.35f + 0.65f * full));
        }
        Ui.tip(right - 59, y, right, y + 15, "How happy it is. It likes to be stroked and fed, and never gets really sad");
    }

    /** A word on the picture. Returns the y below it. */
    private static float label(String text, float x, float y, boolean big) {
        String s = big ? Gfx.clipBold(text, 150) : Gfx.clipSmall(text, 150);
        float w = (big ? Gfx.widthBold(s) : Gfx.smallWidth(s)) + 14, h = big ? 17 : 14;
        shade(x, y, x + w, y + h);
        if (big) Gfx.bold(s, x + 7, y + 4.5f, Gfx.TEXT);
        else Gfx.small(s, x + 7, y + 4, Gfx.MUTED);
        return y + h;
    }

    /** What makes a text readable on the bright sky too. */
    private static void shade(float ax, float ay, float bx, float by) {
        Gfx.pill(ax, ay, bx, by, 0xB4000000 | Gfx.WINDOW_TOP & 0xFFFFFF);
    }

    /** Snacks fly in a bow from their tile to the mouth. They are eaten when they arrive. */
    private void flying(int y, int w) {
        float cx = middle(w), mouth = y + SCENE - 27 - 32;
        for (int i = bits.size() - 1; i >= 0; i--) {
            Bit b = bits.get(i);
            if (b.snack == null) continue;
            float a = Math.min(1, b.age() / 0.5f), x = Anim.lerp(b.x, cx, a), at = Anim.lerp(b.y, mouth, a) - 46 * a * (1 - a) * 4 * 0.6f;
            if (a >= 1) {
                bits.remove(i);
                BuddyCare.feed(b.snack);
            } else if (b.snack.stack().isEmpty()) BuddyView.fly(x, at, 2.4f);
            else Gfx.item(b.snack.stack(), x - 9, at - 9, 18);
        }
    }

    // ---------- below the pond ----------

    /** The buddies the player knows, then others, and the way to all of them. */
    private int row(int y, int w) {
        FroschConfig c = FroschConfig.get();
        int n = Math.max(4, (w + 4) / 36);
        float size = (w - (n - 1) * 4) / (float) n;
        String key = n + " " + c.pet.pals.size() + (row.stream().anyMatch(t -> t.id().equals(c.buddy)) ? "" : c.buddy);
        if (!key.equals(rowFor)) {
            rowFor = key;
            row = known(n - 1);
        }
        for (int i = 0; i < row.size(); i++) {
            Thing t = row.get(i);
            float x = x1 + i * (size + 4);
            buddy(t, x, y, size, 30);
        }
        float x = x1 + (n - 1) * (size + 4), a = Ui.surface(Anim.id("buddyAll"), x, y, x + size, y + 30, 6, false);
        Icon.SHIRT.draw(x + size / 2, y + 15, 11, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Ui.tip(x, y, x + size, y + 30, "All buddies and their styles");
        Ui.hit(x, y, x + size, y + 30, () -> s.open(Module.COSMETICS));
        return y + 36;
    }

    private static List<Thing> known(int n) {
        FroschConfig c = FroschConfig.get();
        List<Thing> list = new ArrayList<>();
        for (String id : c.pet.pals.keySet()) if (Wardrobe.get(Slot.BUDDY, id) != null) list.add(Wardrobe.get(Slot.BUDDY, id));
        // the longest friends first
        list.sort((a, b) -> c.pet.pals.get(b.id()).xp - c.pet.pals.get(a.id()).xp);
        Thing worn = Wardrobe.get(Slot.BUDDY, c.buddy);
        if (worn != null && list.indexOf(worn) >= n) list.add(0, worn);
        for (Thing t : Wardrobe.all(Slot.BUDDY)) if (list.size() < n && !list.contains(t)) list.add(t);
        return new ArrayList<>(list.subList(0, Math.min(n, list.size())));
    }

    /** A tile that calls a buddy. */
    private void buddy(Thing t, float x, float y, float w, float h) {
        if (!Ui.visible(y, y + h)) return;
        Pal p = FroschConfig.get().pet.pals.get(t.id());
        boolean mine = t.id().equals(FroschConfig.get().buddy);
        float a = Ui.surface(Anim.id("buddyTile" + t.id()), x, y, x + w, y + h, 6, mine);
        BuddyView.tile(t, x + w / 2, y + h / 2 + 1, Math.min(w, h) * (1 + 0.12f * a), a);
        Ui.tip(x, y, x + w, y + h, p == null ? "Meet: " + t.title() : BuddyCare.name(t.id(), p) + ", level " + BuddyCare.level(p));
        Ui.hit(x, y, x + w, y + h, () -> Outfit.wear(Slot.BUDDY, t.id()));
    }

    private int snacks(Pal p, int y, int w) {
        int tw = (w - 16) / 3, on = 0;
        for (Bit b : bits) if (b.snack != null) on += b.snack.flies();
        int left = FroschConfig.get().pet.flies - on;
        for (int i = 0; i < 3; i++) {
            Snack s = BuddyCare.snack(i);
            int x = x1 + i * (tw + 8);
            boolean enough = left >= s.flies();
            float old = enough ? 1 : Gfx.fade(0.5f), a = Ui.surface(Anim.id("snack", i), x, y, x + tw, y + 32, 6, false), size = 17 * (1 + 0.15f * a);
            if (i == 0) BuddyView.fly(x + 16, y + 16, 2.6f);
            else Gfx.item(s.stack(), x + 16 - size / 2, y + 16 - size / 2, size);
            Gfx.smallBold(Gfx.clipSmall(s.title(), tw - 36), x + 31, y + 7, Gfx.TEXT);
            Gfx.small(Gfx.clipSmall(s.flies() == 1 ? "1 fly" : s.flies() + " flies", tw - 36), x + 31, y + 18, Gfx.MUTED);
            if (!enough) Gfx.unfade(old);
            Ui.tip(x, y, x + tw, y + 32, !enough ? "You need " + s.flies() + " flies. They come to the pond, while you play and for tasks" : i == 2 ? "What it likes best" : "Feed it");
            float fromX = x + 16, fromY = y + 16;
            if (enough) Ui.hit(x, y, x + tw, y + 32, () -> bits.add(new Bit(fromX, fromY, Anim.now(), s)));
        }
        return y + 38;
    }

    private int tricks(int y, int w) {
        y = Ui.section(x1, y, w, "Tricks");
        Trick[] all = Trick.values();
        int cols = w >= 300 ? 4 : 2, tw = (w - (cols - 1) * 4) / cols, best = BuddyCare.best();
        for (int i = 0; i < all.length; i++) {
            Trick t = all[i];
            int x = x1 + i % cols * (tw + 4), ty = y + i / cols * 24, n = i;
            if (best >= t.level) {
                float a = Ui.surface(Anim.id("trick", i), x, ty, x + tw, ty + 20, 6, BuddyLife.MINE.trick() == t);
                Gfx.textCentered(t.title, x + tw / 2f, ty + 6, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, 0.5f + a));
                Ui.hit(x, ty, x + tw, ty + 20, () -> BuddyCare.trick(n));
                continue;
            }
            Gfx.outline(x, ty, x + tw, ty + 20, 6, Gfx.STROKE_SOFT);
            float at = x + (tw - Gfx.width(t.title) - 11) / 2f;
            Icon.LOCK.draw(at + 3, ty + 10, 8, Gfx.DIM);
            Gfx.text(t.title, at + 11, ty + 6, Gfx.DIM);
            Ui.tip(x, ty, x + tw, ty + 20, "It learns this at level " + t.level);
        }
        return y + (all.length + cols - 1) / cols * 24 + 2;
    }

    // ---------- beside the pond ----------

    private int about(Pal p, int x, int y, int w) {
        String id = FroschConfig.get().buddy;
        if (!id.equals(named)) {
            named = id;
            name.set(p.name);
        }
        name.draw(x, y, w - 23);
        Ui.iconButton(x2 - 19, y, 18, Icon.DICE, "Another name", () -> {
            String s = BuddyCare.randomName();
            name.set(s);
            BuddyCare.rename(s);
        });
        y += 26;
        int level = BuddyCare.level(p), from = BuddyCare.needed(level), to = BuddyCare.needed(level + 1);
        Gfx.bold("Level " + level, x + 1, y, Gfx.TEXT);
        Gfx.smallRight(p.xp - from + " of " + (to - from), x2 - 1, y + 1.5f, Gfx.MUTED);
        Ui.progress(x, y + 12, w, Anim.to("buddyXp" + id + level, (p.xp - from) / (float) (to - from), 5));
        Gfx.small(Gfx.clipSmall(next(), w - 2), x + 1, y + 19, Gfx.DIM);
        y += 32;
        String[] values = {days(p), p.minutes < 60 ? p.minutes + " min" : p.minutes / 60 + " h", "" + p.meals, "" + p.strokes}, names = {"together", "played", "meals", "strokes"};
        float cw = (w - 12) / 4f;
        for (int i = 0; i < 4; i++) {
            float cx = x + i * (cw + 4);
            Ui.card(cx, y, cx + cw, y + 28);
            Gfx.smallCentered(Gfx.clipSmall(values[i], cw - 6), cx + cw / 2, y + 6, Gfx.TEXT);
            Gfx.smallCentered(Gfx.clipSmall(names[i], cw - 4), cx + cw / 2, y + 16, Gfx.DIM);
        }
        return y + 34;
    }

    /** What comes with one of the next levels. */
    private static String next() {
        for (Trick t : Trick.values()) if (t.level > BuddyCare.best()) return t.title + " comes with level " + t.level;
        return FroschConfig.get().pet.grows ? "It knows every trick and still grows" : "It knows every trick";
    }

    private static String days(Pal p) {
        long days = p.met == 0 ? 0 : (System.currentTimeMillis() - p.met) / 86_400_000L;
        return days < 1 ? "new" : days == 1 ? "1 day" : days + " days";
    }

    private static final Map<String, Icon> ICONS = new HashMap<>();

    /** The icon of a line in the diary. Settings from another version can have others. */
    private static Icon icon(String name) {
        return ICONS.computeIfAbsent(name == null ? "" : name, k -> {
            for (Icon i : Icon.values()) if (i.name().equals(k)) return i;
            return Icon.PAW;
        });
    }

    private int diary(int x, int y, int w, int lines) {
        y = Ui.section(x, y, w, "Diary");
        List<Note> all = FroschConfig.get().pet.diary;
        if (all.isEmpty()) return Gfx.wrapSmall("Nothing has happened yet. Play with your buddy next to you.", x + 1, y + 2, w - 2, Gfx.DIM);
        for (int i = 0; i < Math.min(lines, all.size()); i++) {
            Note n = all.get(i);
            String when = when(n.at), text = n.times > 1 ? n.text + ", " + n.times + " times" : n.text;
            float ww = Gfx.smallWidth(when);
            icon(n.icon).draw(x + 6, y + 6, 9, i == 0 ? Gfx.ACCENT : Gfx.DIM);
            Gfx.small(Gfx.clipSmall(text, w - 26 - ww), x + 16, y + 3, i == 0 ? Gfx.TEXT : Gfx.MUTED);
            Gfx.smallRight(when, x2 - 1, y + 3, Gfx.DIM);
            Pal p = FroschConfig.get().pet.pals.get(n.pal);
            if (p != null) Ui.tip(x, y, x2, y + 13, "With " + BuddyCare.name(n.pal, p));
            y += 15;
        }
        return y;
    }

    private static String when(long at) {
        long min = (System.currentTimeMillis() - at) / 60_000;
        if (min < 1) return "now";
        if (min < 60) return min + " min";
        LocalDate day = LocalDate.ofInstant(Instant.ofEpochMilli(at), ZoneId.systemDefault()), today = LocalDate.now();
        return day.equals(today) ? min / 60 + " h" : day.equals(today.minusDays(1)) ? "yesterday" : day.format(DATE);
    }

    // ---------- settings and sets ----------

    private int settings(int y) {
        PetSettings pet = FroschConfig.get().pet;
        y = Ui.section(x1, y + 4, w(), "Settings");
        int cols = w() >= 440 ? 2 : 1, cw = cols == 2 ? half() : w(), x = cols == 2 ? x2 - cw : x1;
        int left = Ui.toggle(x1, y, cw, "Shows what it feels", "Moods, signs and the umbrella, also for the buddies of others", pet.feels, v -> pet.feels = v);
        left = Ui.toggle(x1, left, cw, "Grows with its level", "Only you see it bigger, up to a quarter", pet.grows, v -> pet.grows = v);
        int right = cols == 2 ? y : left;
        HudPart part = part();
        if (part != null) right = Ui.toggle(x, right, cw, "Sits on the screen", "Move and resize it in the HUD editor", part.on(), part::set);
        return Math.max(left, Ui.toggle(x, right, cw, "Talks on the screen", "Timers, messages, your own armor, bags and food", pet.hudTalks, v -> pet.hudTalks = v));
    }

    private static HudPart part() {
        for (HudPart p : Hud.PARTS) if (p.id.equals("buddy")) return p;
        return null;
    }

    private int sets(int y) {
        Outfit worn = Outfit.mine();
        Sets.Found now = Sets.closest(worn::id);
        y = Ui.section(x1, y + 6, w(), "Sets");
        y = Gfx.wrapSmall("Things that belong together. Three of a set light up around you, five make it shine. A click puts on the whole set.", x1 + 1, y, w() - 2, Gfx.DIM) + 4;
        boolean wide = w() >= 440;
        int pw = wide ? 136 : 0, x = x1 + (wide ? pw + 8 : 0), w = x2 - x, cols = Math.max(2, (w + 4) / 122), end = y;
        float tw = (w - (cols - 1) * 4) / (float) cols;
        Sets.Family over = null;
        List<Sets.Family> all = Sets.all();
        for (int i = 0; i < all.size(); i++) {
            Sets.Family f = all.get(i);
            float tx = x + i % cols * (tw + 4);
            int ty = y + i / cols * 28, parts = f.parts(worn::id);
            end = ty + 28;
            if (!Ui.visible(ty, ty + 24)) continue;
            if (Ui.over(tx, ty, tx + tw, ty + 24)) over = f;
            Ui.surface(Anim.id("set", i), tx, ty, tx + tw, ty + 24, 6, now != null && now.set() == f && parts >= Sets.SMALL);
            BuddyView.icon(f, tx + 13, ty + 12, 12);
            String count = parts + "/" + f.slots();
            Gfx.small(Gfx.clipSmall(f.title(), tw - 32 - Gfx.smallWidth(count)), tx + 24, ty + 9, parts >= Sets.SMALL ? Gfx.TEXT : Gfx.MUTED);
            Gfx.smallRight(count, tx + tw - 6, ty + 9, parts >= Sets.SMALL ? Gfx.ACCENT : Gfx.DIM);
            Ui.hit(tx, ty, tx + tw, ty + 24, () -> wear(f));
        }
        if (over != null) tried = over;
        else if (moves) tried = null;
        int below = wide ? figure(y, pw, worn, now) : end;
        boolean shows = worn.fit().get(Fit.NO_BONUS) == 0;
        end = Ui.toggle(x, end + 2, w, "Show the light of my set", "Others with the mod see it too", shows, v -> Outfit.fit(Fit.NO_BONUS, v ? 0 : 1));
        if (before != null) {
            Ui.button(x, end, Math.min(w, 170), 20, Icon.UNDO, "Back to what I wore", BuddyPage::undo);
            end += 24;
        }
        return Math.max(below, end);
    }

    /** The player with the set under the mouse, or with what they wear. */
    private int figure(int y, int w, Outfit worn, Sets.Found now) {
        int h = 190;
        Ui.card(x1, y, x1 + w, y + h);
        Portrait.Box box = new Portrait.Box(x1 + 2, y + 2, x1 + w - 2, y + h - 22);
        Sets.Family f = tried != null ? tried : now != null ? now.set() : null;
        Outfit shown = tried != null ? all(tried, worn) : worn;
        Portrait.turnable(box);
        float cx = x1 + w / 2f, floor = y + h - 36;
        if (!Portrait.draw(cx, floor, Portrait.under(h - 62, 104, shown), 0.16f, shown, box)) {
            BuddyView.doll(tried != null || now != null && now.parts() >= Sets.SMALL ? f : null, cx, floor, 3.2f);
        }
        String text = f == null ? "No set yet" : f.title() + (tried != null ? "" : " " + now.parts() + " of " + f.slots());
        Gfx.smallCentered(Gfx.clipSmall(text, w - 10), cx, y + h - 15, f == null ? Gfx.DIM : Gfx.TEXT);
        return y + h + 6;
    }

    /** An outfit with one thing of the set in every slot. What already belongs to it stays. */
    private static Outfit all(Sets.Family f, Outfit worn) {
        for (Slot s : Slot.values()) if (!f.things(s).isEmpty() && !f.things(s).contains(worn.id(s))) worn = worn.with(s, f.things(s).get(0));
        return worn;
    }

    private static void wear(Sets.Family f) {
        Outfit worn = Outfit.mine();
        if (before == null) before = worn;
        for (Slot s : Slot.values()) if (!f.things(s).isEmpty() && !f.things(s).contains(worn.id(s))) Outfit.wear(s, f.things(s).get(0));
        Ui.note(f.title());
    }

    private static void undo() {
        for (Slot s : Slot.values()) Outfit.wear(s, before.id(s), before.style(s));
        before = null;
    }

    // ---------- without a buddy ----------

    private int choose(int y) {
        Scene.draw(x1, y, x2, y + 96, 10, 1, BuddyCare.day());
        Scene.pad(x1 + w() * 0.46f, y + 78, 34);
        Gfx.outline(x1, y, x2, y + 96, 10, Gfx.STROKE);
        label("Who comes with you?", x1 + 8, y + 8, true);
        y += 104;
        List<Thing> all = Wardrobe.all(Slot.BUDDY);
        int cols = Math.max(6, (w() + 4) / 46);
        float size = (w() - (cols - 1) * 4) / (float) cols;
        for (int i = 0; i < all.size(); i++) buddy(all.get(i), x1 + i % cols * (size + 4), y + i / cols * (size + 4), size, size);
        return y + (int) ((all.size() + cols - 1) / cols * (size + 4)) + 4;
    }

    /** The small moving picture on the card of this page. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float cx = (x1 + x2) / 2, h = y2 - y1, feet = y2 - h * 0.2f, pixel = h * 0.58f / Math.max(7, CARD.top());
        Scene.pad(cx, feet + pixel * 0.4f, h * 0.42f);
        CARD.draw(cx, feet - lift * h * 0.09f * Math.abs((float) Math.sin(t * 5)), pixel, 18 * (float) Math.sin(t * 0.7f), 30);
        for (int i = 0; i < 3 && lift > 0.02f; i++) {
            float a = (t * 0.6f + i / 3f) % 1;
            Icon.HEART_ON.draw(cx + (i - 1) * h * 0.34f, feet - h * (0.35f + 0.4f * a), h * 0.13f, Gfx.alpha(Gfx.RED, lift * (1 - a)));
        }
    }
}
