package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;

/** The locked phone: date, a big clock, and what is new. The same list also comes down from the top. */
final class LockView {
    private static final Scroll LIST = new Scroll();
    /** What the drawer at the top showed the last time, for the moment it closes. */
    static boolean notices;
    private static float lift;
    private static boolean lifting;

    private LockView() {
    }

    static void draw(float x1, float y1, float x2, float y2) {
        float cx = (x1 + x2) / 2;
        // a click or a pull upwards unlocks it
        if (lifting && !Ui.dragging()) {
            lifting = false;
            if (lift < 4 || lift > 30) PhoneScreen.home();
            lift = 0;
        }
        float from = Ui.mouseY;
        Ui.hitDrag(x1, y1 + PhoneScreen.BAR, x2, y2, (mx, my) -> {
            lifting = true;
            lift = Math.max(0, from - my);
        });
        Gfx.push();
        Gfx.move(0, -Math.min(60, lift * 0.6f));
        Icon.LOCK.draw(cx, y1 + 26, 9, 0xF0FFFFFF);
        shadowed(false, 7, Time.date(), cx, y1 + 38);
        shadowed(true, 34, Time.clock(), cx, y1 + 47);
        list(x1, y1 + 92, x2, y2 - 52);
        round(x1 + 22, y2 - 30, Icon.USERS, () -> PhoneScreen.app("friends"));
        round(x2 - 22, y2 - 30, Icon.CAMERA, () -> PhoneScreen.app("camera"));
        float t = Anim.time() % 3 / 3, up = 3 * Anim.clamp(1 - Math.abs(t - 0.3f) * 5);
        Gfx.centered(false, 5.5f, "Swipe up or click to open", cx, y2 - 17 - up, 0xC0FFFFFF);
        Gfx.pop();
    }

    private static void shadowed(boolean bold, float size, String s, float cx, float y) {
        Gfx.centered(bold, size, s, cx + 0.4f, y + 0.5f, 0x60000000);
        Gfx.centered(bold, size, s, cx, y, 0xFFFFFFFF);
    }

    private static void round(float cx, float cy, Icon icon, Runnable action) {
        boolean over = Ui.over(cx - 11, cy - 11, cx + 11, cy + 11);
        Gfx.circle(cx, cy, 11, over ? 0x90000000 : 0x5C000000);
        icon.draw(cx, cy, 11, 0xFFFFFFFF);
        Ui.hit(cx - 11, cy - 11, cx + 11, cy + 11, action);
    }

    /** What comes down when the clock is clicked. */
    static void drawer(float x1, float y1, float x2, float y2) {
        float cx = (x1 + x2) / 2;
        shadowed(false, 6.5f, Time.date(), cx, y1 + 27);
        shadowed(true, 24, Time.clock(), cx, y1 + 34);
        if (Phone.NOTICES.isEmpty()) {
            Gfx.centered(false, 6.5f, "Nothing new", cx, y1 + 84, 0xB0FFFFFF);
            return;
        }
        Gfx.text(true, 8, "Notifications", x1 + 11, y1 + 68, 0xFFFFFFFF);
        float bx = x2 - 38;
        boolean over = Ui.over(bx, y1 + 65, bx + 28, y1 + 77);
        Gfx.pill(bx, y1 + 66, bx + 28, y1 + 77, over ? 0x60FFFFFF : 0x38FFFFFF);
        Gfx.centered(false, 5.5f, "Clear", bx + 14, y1 + 68.6f, 0xFFFFFFFF);
        Ui.hit(bx, y1 + 65, bx + 28, y1 + 78, Phone.NOTICES::clear);
        list(x1, y1 + 82, x2, y2 - 14);
    }

    private static void list(float x1, float y1, float x2, float y2) {
        if (Phone.NOTICES.isEmpty()) return;
        int start = LIST.begin(x1, y1, x2, y2);
        float y = start;
        for (Phone.Notice n : java.util.List.copyOf(Phone.NOTICES)) {
            y = notice(n, x1 + 7, y, x2 - 7) + 4;
        }
        LIST.end(start, (int) y);
    }

    /** One box of the list. Returns the y below it. */
    private static float notice(Phone.Notice n, float a, float y, float b) {
        var lines = Gfx.lines(n.text, b - a - 36, Kit.SUB);
        int count = Math.min(3, lines.size());
        float h = Math.max(24, 15 + count * 8);
        if (!Ui.visible(y, y + h)) return y + h;
        boolean over = Ui.over(a, y, b, y + h);
        Gfx.round(a, y, b, y + h, 9, over ? 0xE84A4E5A : 0xD033363F);
        AppIcon.draw(n.app.isEmpty() ? "settings" : n.app, a + 13, y + 12, 16);
        Gfx.text(true, 6.3f, Gfx.clip(n.title, b - a - 62, true, 6.3f), a + 26, y + 5, 0xFFFFFFFF);
        String at = Time.list(n.at);
        Gfx.text(false, 5, at, b - 7 - Gfx.measure(false, 5, at), y + 6, 0xA0FFFFFF);
        for (int i = 0; i < count; i++) Gfx.text(false, Kit.SUB, lines.get(i), a + 26, y + 14 + i * 8, 0xDCFFFFFF);
        Ui.hit(a, y, b, y + h, () -> {
            Phone.NOTICES.remove(n);
            if (n.open != null) n.open.run();
        });
        if (over) {
            Icon.CLOSE.draw(b - 8, y + h - 8, 7, 0xC0FFFFFF);
            Ui.hit(b - 14, y + h - 14, b, y + h, () -> Phone.NOTICES.remove(n));
        }
        return y + h;
    }
}
