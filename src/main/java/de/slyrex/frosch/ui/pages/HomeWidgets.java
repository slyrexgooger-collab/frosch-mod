package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Place;
import de.slyrex.frosch.FroschConfig.Timer;
import de.slyrex.frosch.FroschConfig.Todo;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.feature.PrivateChats;
import de.slyrex.frosch.feature.PrivateChats.Conversation;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.feature.Timers;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Heads;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Model3D;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Pal;
import de.slyrex.frosch.ui.Previews;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The small parts of the start page. Each one fills its box, and a click opens the page behind it. */
final class HomeWidgets {
    /** Space to the edge of a box, height of a line in a list, and where the first line starts. */
    private static final int PAD = 10, LINE = 16, HEAD = 23;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm"), DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH);
    private static final String[] TIPS = {
            "This page is yours: click on Edit page, then move and resize its parts.",
            "The picture button at your figure changes its scene and its pose.",
            "Drag your figure to see it from all sides. After a while it looks at you again.",
            "Just start typing in this menu, and it finds every page.",
            "Right click on a look to change what is in it.",
            "The calculator knows k, m and b: 2.5m is two and a half million.",
            "Point at an item, press + and its price is in the calculator.",
            "Write :heart: in the chat, and it is sent as a heart.",
            "Hold C to zoom, and turn the mouse wheel to get closer.",
            "Point at a cosmetic, and your figure tries it on.",
            "Cosmetics come in several styles. Try them all.",
            "The place where you died is saved under Places.",
            "Places can have a beam of light, so that you find your way back.",
            "Every part of the HUD can be moved and resized with the mouse.",
            "Streamer mode hides coordinates and private messages.",
            "Paint your own crosshair and share it as a code.",
            "Timers keep running while the game is closed.",
            "The texture mixer takes single items out of different packs.",
            "Everybody with the mod sees your cape and your cosmetics.",
            "Click on a private message in the second chat to answer it.",
            "Press H, and your Frog-Phone comes out of your pocket.",
            "Hold B for the emotes, or tap it and take your time.",
            "A friend next to you waits for a high five? Press B.",
            "You can see your own name on the page Nametags, and give it a sign.",
            "Somebody told you a code? Enter it on the page General."};

    private record Worn(Thing thing, int style) {
    }

    private static final Map<Worn, Model3D> MODELS = new HashMap<>();
    /** The time as text, which only changes once a minute. */
    private static int minute = -1;
    private static String time = "", date = "";
    /** The closest places first, looked up twice a second. */
    private static List<Place> near = List.of();
    private static long nearAt;
    private static final Lines TIP = new Lines(), NEWS = new Lines(), GAMES = new Lines();

    private HomeWidgets() {
    }

    /** A text broken into lines. It remembers them, because that is slow. */
    static final class Lines {
        private String text = "";
        private float w;
        private List<String> lines = List.of();

        /** Draws as many lines as there is room for, and an end with dots when there are more. */
        void draw(String text, float x, float y, float w, int most, int color) {
            if (w != this.w || !text.equals(this.text)) {
                this.text = text;
                this.w = w;
                lines = Gfx.lines(text, w, Gfx.SMALL);
            }
            for (int i = 0; i < Math.min(most, lines.size()); i++) {
                boolean cut = i == most - 1 && lines.size() > most;
                Gfx.small(cut ? Gfx.clipSmall(lines.get(i) + " " + lines.get(i + 1), w) : lines.get(i), x, y + i * 9, color);
            }
        }

        int count() {
            return lines.size();
        }
    }

    // ---------- pieces ----------

    /** The picture of a cosmetic in one of its styles. */
    static Model3D model(Thing t, int style) {
        // whoever tries on a lot of things does not fill the memory with them
        if (MODELS.size() > 120) MODELS.clear();
        return MODELS.computeIfAbsent(new Worn(t, style), k -> new Model3D(k.thing).style(k.style));
    }

    /** A small text button that ends at right. Returns the x for the next one. */
    static float link(String id, String text, Icon icon, float right, float y, Runnable action) {
        float x = right - Gfx.width(text) - 15, a = Anim.on(Anim.id("homeLink" + id), Ui.over(x, y, right, y + 14));
        int c = Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a);
        icon.draw(x + 5, y + 7, 8, c);
        Gfx.text(text, x + 12, y + 3, c);
        Ui.hit(x, y, right, y + 14, action);
        return x - 9;
    }

    /** A box that opens a page. Returns how much the mouse is on it. */
    private static float box(FroschScreen s, Module page, int x1, int y1, int x2, int y2) {
        float a = Ui.surface(Anim.id("homeBox", page.ordinal() * 8), x1, y1, x2, y2, 8, false);
        Ui.hit(x1, y1, x2, y2, () -> s.open(page));
        return a;
    }

    /** The same with a heading, for lists. */
    private static void list(FroschScreen s, Module page, String title, int x1, int y1, int x2, int y2) {
        float a = box(s, page, x1, y1, x2, y2);
        Gfx.bold(Gfx.clipBold(title, x2 - x1 - 2 * PAD - 12), x1 + PAD, y1 + 8, Gfx.TEXT);
        Icon.NEXT.draw(x2 - 12 + 1.5f * a, y1 + 12, 7, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
    }

    private static int lines(int y1, int y2) {
        return (y2 - y1 - HEAD) / LINE;
    }

    /** What a list shows when there is nothing in it. */
    private static void nothing(String text, int x1, int y1, int x2, int y2) {
        Gfx.small(Gfx.clipSmall(text, x2 - x1 - 2 * PAD), x1 + PAD, y1 + HEAD + 2, Gfx.MUTED);
    }

    /** A line with a small picture, a name and a value on the right. */
    private static void fact(Icon icon, String name, String value, float x1, float x2, float y) {
        value = Gfx.clip(value, (x2 - x1) * 0.6f, true, Gfx.SMALL);
        float vw = Gfx.smallBoldWidth(value);
        icon.draw(x1 + 4, y + 3.5f, 8, Gfx.DIM);
        Gfx.small(Gfx.clipSmall(name, x2 - x1 - 17 - vw), x1 + 13, y, Gfx.MUTED);
        Gfx.smallBold(value, x2 - vw, y, Gfx.TEXT);
    }

    /** A picture on the left, and a title with some words next to it. Returns where the picture ends. */
    private static float words(String title, String text, Lines lines, float x, int y1, int x2, int y2) {
        Gfx.bold(Gfx.clipBold(title, x2 - x - PAD), x, y1 + 9, Gfx.TEXT);
        int most = Math.max(1, (y2 - y1 - 26) / 9);
        lines.draw(text, x, y1 + 22, x2 - x - PAD, most, Gfx.MUTED);
        if (lines.count() > most) Ui.tip(x, y1, x2, y2, text);
        return x;
    }

    // ---------- clock and world ----------

    static void clock(FroschScreen s, int x1, int y1, int x2, int y2) {
        LocalDateTime now = LocalDateTime.now();
        if (now.getMinute() != minute) {
            minute = now.getMinute();
            time = now.format(TIME);
            date = now.format(DATE);
        }
        Ui.card(x1, y1, x2, y2);
        boolean wide = x2 - x1 >= 300, high = y2 - y1 > HomeGrid.LOW;
        int end = wide ? (x1 + x2) / 2 - 4 : x2;
        face(end - 29, y1 + 29, 17, now);
        Gfx.text(true, 20, time, x1 + PAD, y1 + 11, Gfx.TEXT);
        Gfx.small(Gfx.clipSmall(date, end - 52 - x1 - PAD), x1 + PAD, y1 + 38, Gfx.MUTED);
        if (!wide && !high) return;
        int x = wide ? end + 10 : x1 + PAD, y = wide ? y1 + 12 : y1 + 68, to = x2 - PAD;
        if (wide) Gfx.fill(end, y1 + 10, end + 0.5f, y2 - 10, Gfx.STROKE);
        else Gfx.rule(x, to, y1 + 58, Gfx.STROKE);
        if (Minecraft.getInstance().player == null) {
            Gfx.small("You are not in a world", x, y, Gfx.MUTED);
            return;
        }
        fact(Icon.CLOCK, "Here since", Session.time(), x, to, y);
        fact(Icon.CHART, "Ping", Session.ping() < 0 ? "none" : Session.ping() + " ms", x, to, y + 14);
        if (high || wide) fact(Icon.PLACE, "World", FroschConfig.get().streamerMode ? "hidden" : Session.world(), x, to, y + 28);
    }

    /** A clock with hands; the ring around it are the seconds. */
    private static void face(float cx, float cy, float r, LocalDateTime now) {
        float sec = now.getSecond() + now.getNano() / 1e9f, min = now.getMinute() + sec / 60, hour = now.getHour() % 12 + min / 60;
        Gfx.arc(cx, cy, r, 2, 0, 360, Gfx.STROKE);
        Gfx.arc(cx, cy, r, 2, 0, 6 * sec, Gfx.ACCENT);
        hand(cx, cy, r * 0.45f, 30 * hour, Gfx.TEXT);
        hand(cx, cy, r * 0.68f, 6 * min, Gfx.TEXT);
    }

    private static void hand(float cx, float cy, float len, float degrees, int color) {
        double a = Math.toRadians(degrees);
        Gfx.line(cx, cy, cx + len * (float) Math.sin(a), cy - len * (float) Math.cos(a), 1.6f, color);
    }

    /** The time of the world in ticks, or -1 without one. */
    static long worldTime() {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? -1 : level.getOverworldClockTime();
    }

    static void world(FroschScreen s, int x1, int y1, int x2, int y2) {
        long ticks = worldTime();
        if (ticks < 0) {
            Ui.card(x1, y1, x2, y2);
            Gfx.bold("Time and weather", x1 + PAD, y1 + 8, Gfx.TEXT);
            nothing("Join a world to see them", x1, y1, x2, y2);
            return;
        }
        String place = Session.dimension();
        boolean nether = place.equals("the_nether"), end = place.equals("the_end"), sky = !nether && !end;
        int t = (int) (ticks % 24000);
        boolean rain = sky && Minecraft.getInstance().level.isRaining(), storm = rain && Minecraft.getInstance().level.isThundering();
        float high = (float) Math.cos((t - 6000) / 12000.0 * Math.PI), day = Anim.clamp(high * 2.2f + 0.5f), dusk = Anim.clamp(1 - Math.abs(high) * 3.2f);
        int top = nether ? 0xFF2A0A0A : end ? 0xFF0B0714 : Gfx.lerpColor(0xFF0A1424, 0xFF3F88C8, day), low = nether ? 0xFF7A2013 : end ? 0xFF3A2358
                : Gfx.lerpColor(Gfx.lerpColor(0xFF1B2F4A, 0xFFA9D3EA, day), 0xFFE98F58, dusk * 0.75f);
        if (rain) {
            top = Gfx.lerpColor(top, 0xFF2E3742, 0.65f);
            low = Gfx.lerpColor(low, 0xFF5F6C79, 0.65f);
        }
        Gfx.round(x1, y1, x2, y2, 8, 8, top, low);
        Ui.clip(x1, y1, x2, y2);
        if (sky) heaven(t, day, rain, x1, y1, x2, y2);
        int ground = nether ? 0xFF3A0F10 : end ? 0xFFB9BC86 : Gfx.lerpColor(0xFF10302A, 0xFF4E8F55, day), light = nether ? 0xFFFF8A1E : end ? 0xFFE9EBBE : Gfx.lerpColor(0xFF1D4B40, 0xFF7CC277, day);
        for (int i = 0; x1 + i * 10 < x2; i++) {
            float gy = y2 - 8 - 4 * (int) (2.6f * ScenePainter.dice(i, 7)), gx = Math.min(x2, x1 + i * 10 + 10);
            Gfx.fill(x1 + i * 10, gy, gx, y2 - 7.5f, ground);
            Gfx.fill(x1 + i * 10, gy, gx, gy + 1.4f, light);
        }
        Gfx.round(x1, y2 - 8, x2, y2, 0, 8, ground, ground);
        Gfx.glow(x1 + 34, y1 + 24, 96, 40, 0x78000000);
        Ui.unclip();
        Gfx.outline(x1, y1, x2, y2, 8, Gfx.STROKE);

        int minutes = (t + 6000) % 24000 * 60 / 1000, x = x1 + PAD, night = 12542 - t, morning = 23460 - t;
        Gfx.text(true, 16, sky ? two(minutes / 60) + ":" + two(minutes % 60) : nether ? "Nether" : "The End", x, y1 + 8, 0xFFFFFFFF);
        Gfx.small("Day " + (ticks / 24000 + 1) + (storm ? ", thunderstorm" : rain ? ", rain" : sky ? ", clear" : ""), x, y1 + 27, 0xE6FFFFFF);
        if (sky) Gfx.small(night > 0 ? "Night in " + minutes(night) : morning > 0 ? "Morning in " + minutes(morning) : "The sun rises", x, y1 + 37, 0xC8FFFFFF);
    }

    private static String two(int v) {
        return v < 10 ? "0" + v : String.valueOf(v);
    }

    private static String minutes(int ticks) {
        return Math.max(1, Math.round(ticks / 1200f)) + " min";
    }

    /** Sun or moon on their way, stars, clouds and rain. */
    private static void heaven(int t, float day, boolean rain, float x1, float y1, float x2, float y2) {
        float w = x2 - x1, h = y2 - y1, now = Anim.time();
        for (int i = 0; i < 12 && day < 0.5f && !rain; i++) {
            float x = x1 + w * ScenePainter.dice(i, 51), y = y1 + 4 + h * 0.6f * ScenePainter.dice(i, 52);
            Gfx.fill(x, y, x + 1, y + 1, Gfx.alpha(0xFFFFFFFF, (0.55f + 0.35f * (float) Math.sin(now * 1.6f + i * 2)) * (1 - 2 * day)));
        }
        int along = (t + 800) % 24000;
        boolean sun = along < 13600;
        float p = sun ? along / 13600f : (along - 13600) / 10400f, cx = x1 + w * (0.55f + 0.4f * p), cy = y2 - 10 - (float) Math.sin(p * Math.PI) * (h - 26);
        Gfx.glow(cx, cy, 24, 24, Gfx.alpha(sun ? 0xFFFFF1B0 : 0xFFCFE9DD, rain ? 0.15f : sun ? 0.55f : 0.25f));
        Gfx.fill(cx - 5, cy - 5, cx + 5, cy + 5, Gfx.alpha(sun ? 0xFFFFE58A : 0xFFE9F3E6, rain ? 0.5f : 1));
        if (!sun) {
            Gfx.fill(cx - 3, cy - 3, cx - 1, cy - 1, 0xFFC5D6C8);
            Gfx.fill(cx + 1, cy, cx + 3, cy + 2, 0xFFC5D6C8);
        }
        if (!rain) return;
        int cloud = Gfx.lerpColor(0xFF39434E, 0xFF8E9AA6, day);
        for (int i = 0; i < 2; i++) {
            float x = x1 + w * (0.46f + 0.28f * i) + 3 * (float) Math.sin(now * 0.3f + i * 2), y = y1 + 10 + i * 5;
            Gfx.fill(x, y, x + 34, y + 6, cloud);
            Gfx.fill(x + 6, y - 5, x + 25, y, cloud);
        }
        for (int i = 0; i < 16; i++) {
            float at = (ScenePainter.dice(i, 53) + now * (1.3f + 0.4f * ScenePainter.dice(i, 54))) % 1, x = x1 + w * (0.44f + 0.54f * ScenePainter.dice(i, 55)) - 4 * at;
            Gfx.fill(x, y1 + 16 + at * (h - 24), x + 0.8f, y1 + 21 + at * (h - 24), 0xA0BFE0FF);
        }
    }

    // ---------- buddy, day, outfit ----------

    /** The buddy the player has. Its name, level and mood come from BuddyCare when the page of the buddy is there. */
    static void buddy(FroschScreen s, int x1, int y1, int x2, int y2) {
        Outfit o = Outfit.mine();
        Thing t = o.thing(Slot.BUDDY);
        int style = o.style(Slot.BUDDY);
        boolean high = y2 - y1 > HomeGrid.LOW;
        float a = Ui.surface(Anim.id("homeBuddy"), x1, y1, x2, y2, 8, false), size = high ? 82 : 46, cx = high ? (x1 + x2) / 2f : x1 + 32, cy = y1 + (high ? 46 : 29);
        Ui.hit(x1, y1, x2, y2, () -> {
            CosmeticsPage.open(Slot.BUDDY.ordinal());
            s.open(t == null ? Module.COSMETICS : Module.BUDDY);
        });
        Gfx.glow(cx, cy + size * 0.12f, size * 0.62f, size * 0.55f, Gfx.alpha(Gfx.ACCENT, 0.13f + 0.12f * a));
        if (t == null) Icon.PAW.draw(cx, cy, size * 0.5f, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        else model(t, style).draw(cx, cy, size * (1 + 0.06f * a), a);
        String name = t == null ? "No buddy yet" : t.title(), about = t == null ? "Click to pick one" : style < t.styles().size() ? t.styles().get(style).name() : "Your buddy";
        if (high) {
            Gfx.boldCentered(Gfx.clipBold(name, x2 - x1 - 12), cx, y2 - 29, Gfx.TEXT);
            Gfx.smallCentered(Gfx.clipSmall(about, x2 - x1 - 12), cx, y2 - 17, Gfx.MUTED);
        } else {
            Gfx.bold(Gfx.clipBold(name, x2 - x1 - 70), x1 + 62, y1 + 18, Gfx.TEXT);
            Gfx.small(Gfx.clipSmall(about, x2 - x1 - 70), x1 + 62, y1 + 31, Gfx.MUTED);
        }
    }

    /** The day in numbers. Tasks and statistics bring more of them when they are there. */
    static void today(FroschScreen s, int x1, int y1, int x2, int y2) {
        list(s, Module.TASKS, "Today", x1, y1, x2, y2);
        List<Todo> todos = FroschConfig.get().todos;
        int done = 0;
        for (Todo t : todos) if (t.done) done++;
        String[] names = {"played", "to-dos", "messages"};
        String[] values = {Session.time(), todos.isEmpty() ? "none" : done + " / " + todos.size(), String.valueOf(PrivateChats.unread())};
        if (y2 - y1 > HomeGrid.LOW) {
            Icon[] icons = {Icon.CLOCK, Icon.CHECK, Icon.CHAT};
            String[] full = {"In this world", "To-dos done", "New messages"};
            for (int i = 0; i < 3; i++) fact(icons[i], full[i], values[i], x1 + PAD, x2 - PAD, y1 + 28 + i * 18);
            Ui.progress(x1 + PAD, y1 + 96, x2 - x1 - 2 * PAD, todos.isEmpty() ? 0 : done / (double) todos.size());
            Gfx.small(todos.isEmpty() ? "Write down what you want to do" : done == todos.size() ? "Everything is done" : todos.size() - done + " to go", x1 + PAD, y1 + 104, Gfx.MUTED);
            return;
        }
        float step = (x2 - x1 - 2 * PAD) / 3f;
        for (int i = 0; i < 3; i++) {
            float x = x1 + PAD + i * step;
            Gfx.text(true, 10, Gfx.clip(values[i], step - 4, true, 10), x, y1 + 25, i == 2 && PrivateChats.unread() > 0 ? Gfx.ACCENT : Gfx.TEXT);
            Gfx.small(Gfx.clipSmall(names[i], step - 4), x, y1 + 39, Gfx.MUTED);
        }
    }

    static void outfit(FroschScreen s, int x1, int y1, int x2, int y2) {
        Ui.card(x1, y1, x2, y2);
        Gfx.bold("Outfit", x1 + PAD, y1 + 8, Gfx.TEXT);
        boolean wide = x2 - x1 >= 300;
        float step = Math.min(28, (x2 - x1 - 2 * PAD - (wide ? 84 : 0) + 3) / (float) Slot.values().length);
        HomeMe.worn(s, Outfit.mine(), x1 + PAD, y1 + 24, step - 3, step, 0);
        if (!wide) return;
        Ui.primary(x2 - 84, y1 + 9, 74, 18, "Dress up", () -> s.open(Module.COSMETICS));
        Ui.button(x2 - 84, y1 + 31, 74, 18, Icon.REFRESH, "Random", CosmeticsPage::random);
    }

    // ---------- lists ----------

    static void timers(FroschScreen s, int x1, int y1, int x2, int y2) {
        FroschConfig c = FroschConfig.get();
        list(s, Module.TODOS, "To-dos and timers", x1, y1, x2, y2);
        Ui.iconButton(x2 - 35, y1 + 4, 16, Icon.CLOCK, "Start a timer for 5 minutes", () -> Timers.start("5 min", 300));
        int left = lines(y1, y2), y = y1 + HEAD;
        for (int i = 0; i < c.timers.size() && left > 0; i++, left--, y += LINE) timer(c.timers.get(i), x1 + PAD, x2 - PAD, y);
        // what is still open comes first
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < c.todos.size() && left > 0; i++) {
            Todo t = c.todos.get(i);
            if (t.done != (pass == 1)) continue;
            todo(t, x1, x2, y);
            left--;
            y += LINE;
        }
        if (y == y1 + HEAD) nothing("Nothing to do. Click to add a task", x1, y1, x2, y2);
    }

    private static void timer(Timer t, float x1, float x2, float y) {
        boolean ringing = Timers.ringing(t);
        long left = Timers.left(t);
        int color = ringing ? Gfx.RED : Timers.started(t) ? Gfx.ACCENT : Gfx.MUTED;
        String text = ringing ? "Time is up" : Timers.format(left);
        float tw = Gfx.smallBoldWidth(text);
        Gfx.arc(x1 + 5, y + 5.5f, 4.5f, 1.6f, 0, 360, Gfx.STROKE);
        if (t.seconds > 0) Gfx.arc(x1 + 5, y + 5.5f, 4.5f, 1.6f, 0, ringing ? 360 : 360 * Anim.clamp(left / (t.seconds * 1000f)), color);
        Gfx.small(Gfx.clipSmall(t.name, x2 - x1 - 22 - tw), x1 + 16, y + 2.5f, Gfx.TEXT);
        Gfx.smallBold(text, x2 - tw, y + 2.5f, color);
    }

    private static void todo(Todo t, float x1, float x2, float y) {
        float x = x1 + PAD, a = Anim.on(Anim.id("homeTodo" + t.text), Ui.over(x1 + 4, y - 2, x2 - 4, y + LINE - 2));
        if (t.done) {
            Gfx.round(x, y + 1, x + 10, y + 11, 3, Gfx.ACCENT);
            Icon.CHECK.draw(x + 5, y + 6, 8, Gfx.ON_ACCENT);
        } else Gfx.outline(x, y + 1, x + 10, y + 11, 3, 1, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
        String text = Gfx.clipSmall(t.text, x2 - x - 16 - PAD);
        Gfx.small(text, x + 16, y + 2.5f, t.done ? Gfx.DIM : Gfx.TEXT);
        if (t.done) Gfx.fill(x + 16, y + 6, x + 16 + Gfx.smallWidth(text), y + 6.6f, Gfx.DIM);
        Ui.hit(x1 + 4, y - 2, x2 - 4, y + LINE - 2, () -> {
            t.done = !t.done;
            FroschConfig.save();
        });
    }

    static void places(FroschScreen s, int x1, int y1, int x2, int y2) {
        list(s, Module.PLACES, "Places near you", x1, y1, x2, y2);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            nothing("Join a world to see your places", x1, y1, x2, y2);
            return;
        }
        String here = Session.dimension();
        if (Anim.now() - nearAt > 5e8 || nearAt == 0) {
            nearAt = Anim.now();
            near = new ArrayList<>(Places.here());
            near.sort(Comparator.comparingDouble(p -> p.dimension.equals(here) ? Places.distance(p) : 1e12));
        }
        if (near.isEmpty()) nothing("Save a place and find your way back", x1, y1, x2, y2);
        int y = y1 + HEAD;
        for (int i = 0; i < Math.min(near.size(), lines(y1, y2)); i++, y += LINE) {
            Place p = near.get(i);
            boolean there = p.dimension.equals(here);
            int color = 0xFF000000 | p.color;
            float cx = x1 + PAD + 5, cy = y + 5.5f;
            if (there) {
                // up is straight ahead
                Gfx.push();
                Gfx.turn(Places.direction(p) - Places.heading(mc.player.getYRot()), cx, cy);
                Gfx.line(cx, cy + 4, cx, cy - 4, 1.4f, color);
                Gfx.line(cx - 3, cy - 1, cx, cy - 4.3f, 1.4f, color);
                Gfx.line(cx + 3, cy - 1, cx, cy - 4.3f, 1.4f, color);
                Gfx.pop();
            } else Icon.PLACE.draw(cx, cy, 9, color);
            String far = there ? Places.meters(Places.distance(p)) : p.dimension.equals("the_nether") ? "Nether" : p.dimension.equals("the_end") ? "The End" : "Overworld";
            Gfx.smallRight(far, x2 - PAD, y + 2.5f, Gfx.MUTED);
            Gfx.small(Gfx.clipSmall(p.name, x2 - x1 - 2 * PAD - 22 - Gfx.smallWidth(far)), x1 + PAD + 16, y + 2.5f, Gfx.TEXT);
        }
    }

    static void messages(FroschScreen s, int x1, int y1, int x2, int y2) {
        list(s, Module.MESSAGES, "Last messages", x1, y1, x2, y2);
        List<Conversation> all = PrivateChats.all();
        if (all.isEmpty()) nothing("Nobody has written to you yet", x1, y1, x2, y2);
        int y = y1 + HEAD;
        for (int i = 0; i < Math.min(all.size(), lines(y1, y2)); i++, y += LINE) {
            Conversation c = all.get(i);
            Heads.draw(c.name, x1 + PAD, y, 11);
            String name = Gfx.clip(c.name, (x2 - x1) * 0.4f, true, Gfx.SMALL);
            float x = x1 + PAD + 17, end = x2 - PAD;
            Gfx.smallBold(name, x, y + 2.5f, Gfx.TEXT);
            x += Gfx.smallBoldWidth(name) + 6;
            if (c.unread > 0) {
                String n = String.valueOf(c.unread);
                float nw = Gfx.smallBoldWidth(n) + 8;
                Gfx.pill(end - nw, y, end, y + 11, Gfx.ACCENT);
                Gfx.smallBold(n, end - nw + 4, y + 2.5f, Gfx.ON_ACCENT);
                end -= nw + 4;
            }
            if (c.messages.isEmpty() || end - x < 20) continue;
            PrivateChats.Msg m = c.messages.get(c.messages.size() - 1);
            Gfx.small(Gfx.clipSmall(FroschConfig.get().streamerMode ? "hidden" : (m.out ? "You: " : "") + m.text, end - x), x, y + 2.5f, Gfx.MUTED);
        }
    }

    // ---------- games, tips and news ----------

    /** A way to the small games. Their best results can stand here when there are some. */
    static void games(FroschScreen s, int x1, int y1, int x2, int y2) {
        float a = box(s, Module.GAMES, x1, y1, x2, y2), end = x1 + 6 + Math.min(72, (x2 - x1) * 0.36f);
        Previews.draw(Module.GAMES, x1 + 6, y1 + 6, end, y2 - 6, a);
        words("Games", "Something to do while you wait", GAMES, end + 8, y1, x2, y2);
    }

    static void tip(FroschScreen s, int x1, int y1, int x2, int y2) {
        Ui.card(x1, y1, x2, y2);
        int n = Math.floorMod(LocalDateTime.now().getDayOfYear() + FroschConfig.get().home.tips, TIPS.length);
        float in = Anim.out(Anim.fresh("homeTip", n, 0.5f));
        Pal.draw(x1 + PAD, (y1 + y2) / 2f - 10 - 5 * (float) Math.sin(in * Math.PI), 2);
        float old = Gfx.fade(in);
        words("Tip of the day", TIPS[n], TIP, x1 + PAD + 33, y1, x2, y2);
        Gfx.unfade(old);
        Ui.iconButton(x2 - 21, y1 + 4, 16, Icon.NEXT, "Next tip", () -> {
            FroschConfig.get().home.tips++;
            FroschConfig.save();
        });
    }

    static void news(FroschScreen s, int x1, int y1, int x2, int y2) {
        float a = box(s, Module.NEWS, x1, y1, x2, y2), end = x1 + 6 + Math.min(72, (x2 - x1) * 0.36f);
        int n = NewsPage.ALL.size(), i = (int) (Anim.time() / 7) % n;
        NewsPage.Entry e = NewsPage.ALL.get(i);
        float old = Gfx.fade(Anim.out(Anim.fresh("homeNews", i, 0.5f)));
        NewsPage.picture(e, x1 + 6, y1 + 6, end, y2 - 6, a);
        words(e.title(), e.text(), NEWS, end + 8, y1, x2 - (x2 - x1 >= 300 ? 44 : 0), y2);
        Gfx.unfade(old);
        if (x2 - x1 < 300) return;
        String label = "New";
        float lw = Gfx.smallBoldWidth(label) + 10;
        Gfx.pill(x2 - PAD - lw, y1 + 8, x2 - PAD, y1 + 19, Gfx.ACCENT_BG);
        Gfx.smallBold(label, x2 - PAD - lw + 5, y1 + 10.5f, Gfx.ACCENT);
    }
}
