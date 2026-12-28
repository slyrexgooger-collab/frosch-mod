package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.EmoteSettings;
import de.slyrex.frosch.cosmetic.Emote;
import de.slyrex.frosch.phone.Line;
import de.slyrex.frosch.phone.PhoneScreen;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.EmoteView;
import de.slyrex.frosch.ui.EmoteWheel;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Emotes: look at them, play them and put them into the wheel. The figure on the left shows the chosen one. */
public class MovesPage extends Page {
    private static final String[] TABS = {"Alone", "For two", "Wheel", "Settings"};
    private static final int WHEEL = 2;
    private static int tab;
    /** What the figure shows on the first and on the second tab. */
    private static final String[] CHOSEN = {"wave", "highfive"};
    /** The place of the wheel that gets the next emote. */
    private static int place;
    private final Scroll scroll = new Scroll();
    private final EmoteView big = new EmoteView();
    private final EmoteView[] wheel = EmoteWheel.views();
    private final Map<String, EmoteView> small = new HashMap<>();
    /** When the figure on the left began, in milliseconds, and up to where its sounds were played. */
    private long from = Anim.millis();
    private float heard;

    public MovesPage() {
        Portrait.face(200);
    }

    private static EmoteSettings settings() {
        return FroschConfig.get().moves;
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        int left = Math.max(130, Math.min(w() * 46 / 100, (bottom - y) * 12 / 10)), x = x1 + left + 10, w = x2 - x;
        if (tab == WHEEL) wheel(x1, y, x1 + left, bottom - 4);
        else stage(x1, y, x1 + left, bottom - 4);
        int top = Ui.tabs("movesTab", x, y, w, TABS, tab, i -> {
            tab = i;
            scroll.top();
            from = Anim.millis();
            heard = 0;
        });
        int start = scroll.begin(x - 3, top - 2, x2 + 1, bottom), end = switch (tab) {
            case 0, 1 -> tiles(x, start + 2, w - 5, Emote.all(tab == 1));
            case WHEEL -> fill(x, start + 2, w - 5);
            default -> rules(x, start + 2, w - 5);
        };
        scroll.end(start, end);
        return bottom;
    }

    // ---------- the left side ----------

    private void stage(float x, float y, float r, float b) {
        Emote e = Emote.get(CHOSEN[tab == 1 ? 1 : 0]);
        Scene.draw(x, y, r, b, 10, 1, false);
        float cx = (x + r) / 2, floor = b - 50, w = r - x, t = (Anim.millis() - from) / 1000f;
        Scene.pad(cx, floor, w * (e.two() ? 0.34f : 0.26f));
        Portrait.Box box = new Portrait.Box(x, y, r, b);
        Portrait.turnable(box);
        // two are seen from the side, so that both faces can be seen
        big.draw(e, t, false, cx, floor + 1, (floor - y - 8) / 1.6f, w - 16, Portrait.angle() - (e.two() ? 100 : 0), 0.06f, box);
        if (settings().sound && heard < e.seconds()) e.sounds(heard, t, h -> Ui.sound(h.sound(), h.pitch(), h.volume() * 0.5f));
        heard = t;
        Gfx.outline(x, y, r, b, 10, Gfx.STROKE);
        String more = e.two() ? "Somebody near you joins in with " + EmoteWheel.keyName() : e.endless() ? "Goes on until you move" : "";
        Gfx.centered(true, 9.5f, e.title(), cx, b - (more.isEmpty() ? 38 : 42), 0xFFFFFFFF);
        Gfx.smallCentered(Gfx.clipSmall(more, w - 10), cx, b - 31, 0xB0FFFFFF);
        if (mc().player == null) Gfx.smallCentered("Join a world to use it", cx, b - 16, 0xB0FFFFFF);
        else Ui.primary(Math.round(cx) - 45, Math.round(b) - 22, 90, 18, e.two() ? "Ask somebody" : "Play it", () -> {
            mc().gui.setScreen(null);
            EmoteWheel.play(e);
        });
    }

    private void wheel(float x, float y, float r, float b) {
        Scene.draw(x, y, r, b, 10, 1, false);
        Gfx.round(x, y, r, b, 10, 0x50000000);
        float cx = (x + r) / 2, cy = (y + b - 16) / 2, k = Math.min(r - x - 12, b - y - 28) / 2 / (EmoteWheel.OUTER + 6);
        Gfx.push();
        Gfx.zoom(k, cx, cy);
        EmoteWheel.draw(wheel, "movesWheel", cx, cy, place, 1);
        EmoteWheel.middle(cx, cy, "Place " + (place + 1), EmoteWheel.at(place) == null ? "Pick an emote" : "Pick another one");
        Gfx.pop();
        Gfx.outline(x, y, r, b, 10, Gfx.STROKE);
        Gfx.smallCentered("Hold " + EmoteWheel.keyName() + " in the game to open it", cx, b - 14, 0xB0FFFFFF);
        float size = EmoteWheel.OUTER * k;
        Ui.hit(cx - size, cy - size, cx + size, cy + size, () -> {
            int i = EmoteWheel.under((Ui.mouseX - cx) / k, (Ui.mouseY - cy) / k);
            if (i >= 0) place = i;
        });
    }

    // ---------- the right side ----------

    private int tiles(int x, int y, int w, List<Emote> all) {
        int cols = Math.max(2, w / 78), gap = 5, h = 76;
        float tw = (w - gap * (cols - 1)) / (float) cols;
        for (int i = 0; i < all.size(); i++) {
            Emote e = all.get(i);
            tile(e, x + i % cols * (tw + gap), y + i / cols * (h + gap), tw, h, e.id().equals(CHOSEN[tab]), () -> {
                CHOSEN[tab] = e.id();
                from = Anim.millis();
                heard = 0;
            });
        }
        return y + (all.size() + cols - 1) / cols * (h + gap);
    }

    /** A tile with somebody who makes the emote as long as the mouse is on it. */
    private void tile(Emote e, float x, float y, float w, float h, boolean on, Runnable action) {
        if (!Ui.visible((int) y, (int) (y + h))) return;
        float a = Ui.surface(Anim.id("moveTile" + e.id(), 0), x, y, x + w, y + h, 7, on), t = -1;
        String clock = "moveTime" + e.id();
        if (Ui.over(x, y, x + w, y + h)) t = Anim.seconds(clock, 1);
        else Anim.set(clock, 0);
        Portrait.Box box = new Portrait.Box(x + 2, y + 2, x + w - 2, y + h - 12);
        small.computeIfAbsent(e.id(), k -> new EmoteView()).draw(e, t, true, x + w / 2, y + h - 16, 42, w - 10, e.two() ? 100 : 196, 0.08f, box);
        Gfx.smallCentered(Gfx.clipSmall(e.title(), w - 6), x + w / 2, y + h - 11, on ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Ui.hit(x, y, x + w, y + h, action);
    }

    private int fill(int x, int y, int w) {
        EmoteSettings c = settings();
        Emote now = EmoteWheel.at(place);
        y = Gfx.wrapSmall("Click a place in the wheel, then the emote that belongs there. In the game the keys 1 to 8 play them too.", x + 2, y, w - 4, Gfx.MUTED) + 6;
        Ui.button(x, y, (w - 5) / 2, 18, "Leave it empty", () -> put(""));
        Ui.button(x + (w - 5) / 2 + 5, y, (w - 5) / 2, 18, "Like at the start", () -> {
            c.wheel = new EmoteSettings().wheel;
            FroschConfig.save();
        });
        y += 24;
        List<Emote> all = new ArrayList<>(Emote.all(false));
        all.addAll(Emote.all(true));
        int cols = Math.max(2, w / 78), gap = 5, h = 76;
        float tw = (w - gap * (cols - 1)) / (float) cols;
        for (int i = 0; i < all.size(); i++) {
            Emote e = all.get(i);
            float tx = x + i % cols * (tw + gap), ty = y + i / cols * (h + gap);
            tile(e, tx, ty, tw, h, e == now, () -> put(e.id()));
            for (int n = 0; n < EmoteWheel.PLACES; n++) {
                if (EmoteWheel.at(n) != e || !Ui.visible((int) ty, (int) (ty + h))) continue;
                Gfx.circle(tx + 9, ty + 9, 5, Gfx.ACCENT);
                Gfx.smallCentered(String.valueOf(n + 1), tx + 9, ty + 6, Gfx.ON_ACCENT);
                break;
            }
        }
        return y + (all.size() + cols - 1) / cols * (h + gap);
    }

    private static void put(String id) {
        EmoteSettings c = settings();
        String[] all = Arrays.copyOf(c.wheel, EmoteWheel.PLACES);
        for (int i = 0; i < all.length; i++) if (all[i] == null || i != place && !id.isEmpty() && all[i].equals(id)) all[i] = "";
        all[place] = id;
        c.wheel = all;
        place = (place + 1) % EmoteWheel.PLACES;
        FroschConfig.save();
    }

    private int rules(int x, int y, int w) {
        FroschConfig all = FroschConfig.get();
        EmoteSettings c = all.moves;
        y = Ui.section(x, y, w, "Your emotes");
        y = Ui.toggle(x, y, w, "See yourself", "The camera goes outside while you make one, like with F5", c.camera, v -> c.camera = v);
        y = Ui.toggle(x, y, w, "Show them to others", "Everybody with the mod and a Frog-Phone sees them", c.share, v -> c.share = v);
        String news = !c.share ? "Only you see your emotes, and the ones for two do not work." : Line.on() ? "The others with a Frog-Phone see them."
                : !all.phone.started ? "The others see them as soon as your Frog-Phone is set up." : "Your Frog-Phone has no connection right now, so only you see them.";
        y = Gfx.wrapSmall(news, x + 2, y + 2, w - 4, Gfx.MUTED) + 5;
        if (c.share && !all.phone.started) {
            Ui.button(x, y, Math.min(w, 130), 18, Icon.PHONE, "Set up the phone", PhoneScreen::open);
            y += 24;
        }
        Ui.button(x, y, Math.min(w, 130), 18, Icon.KEYBOARD, "Key: " + EmoteWheel.keyName(), () -> mc().gui.setScreen(new KeyBindsScreen(s, mc().options)));
        y += 24;
        y = Ui.section(x, y + 4, w, "All emotes");
        y = Ui.toggle(x, y, w, "Emotes of the others", c.others, v -> c.others = v);
        y = Ui.toggle(x, y, w, "Sounds", "Claps, guitars and frogs, also from others near you", c.sound, v -> c.sound = v);
        return Gfx.wrapSmall("An emote ends when you move, sneak, fight or get hit. It is only a picture: you stay where you are.", x + 2, y + 2, w - 4, Gfx.DIM) + 6;
    }
}
