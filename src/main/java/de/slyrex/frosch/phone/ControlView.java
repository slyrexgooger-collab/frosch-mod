package de.slyrex.frosch.phone;

import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;

import java.util.function.IntConsumer;

/** The switches that come down from the right side of the top. */
final class ControlView {
    private static final int GLASS = 0x40FFFFFF;

    private ControlView() {
    }

    static void draw(float x1, float y1, float x2, float y2) {
        PhoneSettings s = Phone.settings();
        float a = x1 + 8, b = x2 - 8, gap = 6, w = (b - a - gap) / 2, y = y1 + PhoneScreen.BAR + 8;
        // connection, four round switches in one box
        Gfx.round(a, y, a + w, y + w, 12, GLASS);
        float q = w / 4, r = w * 0.19f;
        knob(a + q, y + q, r, Icon.PLANE, !s.online, Style.ORANGE, "Airplane mode", () -> s.online = !s.online);
        knob(a + 3 * q, y + q, r, Icon.EYE, !s.hideOnline, Style.BLUE, "Friends see that you are online", () -> SettingsApp.hide(!s.hideOnline));
        knob(a + q, y + 3 * q, r, Icon.CHECK, s.receipts, Style.GREEN, "Friends see that you read their messages", () -> s.receipts = !s.receipts);
        knob(a + 3 * q, y + 3 * q, r, Icon.MIC, !s.pushToTalk, Style.TEAL, s.pushToTalk ? "You talk while you hold a key" : "The microphone is open in calls", () -> s.pushToTalk = !s.pushToTalk);
        // connection in words
        float x = a + w + gap;
        Gfx.round(x, y, b, y + w, 12, GLASS);
        boolean on = Line.on();
        String state = !s.started ? "Not set up" : !s.online ? "Airplane mode" : on ? "Connected" : Line.state() == Line.State.CONNECTS ? "Connecting" : "No connection";
        Gfx.circle(x + 11, y + 12, 3, on ? Style.GREEN : s.online && s.started ? Style.ORANGE : Style.GRAY);
        Gfx.text(true, 6, state, x + 17, y + 9, 0xFFFFFFFF);
        float ly = y + 19;
        long here = People.all(People.Bond.FRIEND).stream().filter(f -> f.on).count();
        String info = on ? here == 1 ? "1 friend online" : here + " friends online" : s.started && s.online ? Line.problem() : "Friends cannot reach you.";
        for (String line : Gfx.lines(info, w - 14, 5.5f)) {
            if (ly > y + w - 22) break;
            Gfx.text(false, 5.5f, line, x + 8, ly, 0xC8FFFFFF);
            ly += 7.5f;
        }
        if (!on && s.online) Kit.button(x + 7, y + w - 19, b - 7, y + w - 6, s.started ? "Try again" : "Set up", 0x50FFFFFF, 0xFFFFFFFF, () -> {
            if (s.started) Line.retry();
            else PhoneScreen.app("friends");
        });
        y += w + gap;
        // do not disturb
        boolean over = Ui.over(a, y, b, y + 24);
        Gfx.round(a, y, b, y + 24, 12, s.quiet ? 0xE0FFFFFF : over ? 0x58FFFFFF : GLASS);
        Gfx.circle(a + 14, y + 12, 8, s.quiet ? Style.INDIGO : 0x40FFFFFF);
        Icon.MOON.draw(a + 14, y + 12, 9, 0xFFFFFFFF);
        Gfx.text(true, 6.5f, "Do not disturb", a + 27, y + 4.8f, s.quiet ? 0xFF1C1C1E : 0xFFFFFFFF);
        Gfx.text(false, 5.5f, s.quiet ? "Nothing rings and nothing pops up" : "Off", a + 27, y + 13.5f, s.quiet ? 0xA01C1C1E : 0xB8FFFFFF);
        Ui.hit(a, y, b, y + 24, () -> {
            s.quiet = !s.quiet;
        });
        y += 24 + gap;
        // two tall sliders and four buttons
        float tall = 78, sw = (w - gap) / 2;
        bar(a, y, a + sw, y + tall, Icon.BELL, s.volume, 0, 100, v -> s.volume = v, "Ringtones and sounds");
        bar(a + sw + gap, y, a + w, y + tall, Icon.PHONE, s.callVolume, 0, 200, v -> s.callVolume = v, "Voices in calls");
        float bw = (w - gap) / 2, bh = (tall - gap) / 2;
        square(x, y, bw, bh, Icon.CLOCK, "Timer", () -> PhoneScreen.app("clock"));
        square(x + bw + gap, y, bw, bh, Icon.CALC, "Calculator", () -> PhoneScreen.app("calculator"));
        square(x, y + bh + gap, bw, bh, Icon.CAMERA, "Camera", () -> PhoneScreen.app("camera"));
        square(x + bw + gap, y + bh + gap, bw, bh, s.light ? Icon.SUN : Icon.MOON, s.light ? "Light design" : "Dark design", () -> s.light = !s.light);
        y += tall + gap;
        square(a, y, b - a, 20, Icon.LOCK, null, PhoneScreen::lock);
        Gfx.centered(true, 6.5f, "Lock", (a + b) / 2 + 8, y + 6.4f, 0xFFFFFFFF);
    }

    private static void knob(float cx, float cy, float r, Icon icon, boolean on, int color, String hint, Runnable action) {
        float k = Anim.to(Anim.id("control" + icon), on ? 1 : 0, 16);
        boolean over = Ui.over(cx - r, cy - r, cx + r, cy + r);
        Gfx.circle(cx, cy, r + (over ? 0.6f : 0), Gfx.lerpColor(0x48FFFFFF, color, k));
        icon.draw(cx, cy, r * 1.15f, 0xFFFFFFFF);
        Ui.tip(cx - r, cy - r, cx + r, cy + r, hint);
        Ui.hit(cx - r, cy - r, cx + r, cy + r, action);
    }

    private static void square(float x, float y, float w, float h, Icon icon, String hint, Runnable action) {
        boolean over = Ui.over(x, y, x + w, y + h);
        Gfx.round(x, y, x + w, y + h, 10, over ? 0x60FFFFFF : GLASS);
        icon.draw(hint == null ? x + w / 2 - 10 : x + w / 2, y + h / 2, 11, 0xFFFFFFFF);
        if (hint != null) Ui.tip(x, y, x + w, y + h, hint);
        Ui.hit(x, y, x + w, y + h, action);
    }

    private static void bar(float x1, float y1, float x2, float y2, Icon icon, int value, int min, int max, IntConsumer set, String hint) {
        float v = Anim.to(Anim.id("controlBar" + icon), (value - min) / (float) (max - min), 20), top = y2 - (y2 - y1) * v;
        Gfx.round(x1, y1, x2, y2, 10, GLASS);
        Ui.clip(x1, top, x2, y2);
        Gfx.round(x1, y1, x2, y2, 10, 0xF0FFFFFF);
        Ui.unclip();
        icon.draw((x1 + x2) / 2, y2 - 12, 11, v > 0.22f ? 0xFF55585F : 0xFFFFFFFF);
        Ui.tip(x1, y1, x2, y2, hint + ": " + value + "%");
        Ui.hitDrag(x1, y1, x2, y2, (mx, my) -> set.accept(min + Math.round(Anim.clamp((y2 - my) / (y2 - y1)) * (max - min))));
    }
}
