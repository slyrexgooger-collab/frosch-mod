package de.slyrex.frosch.phone;

import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** The home screen: two widgets, the apps, a page with all games, and the dock. */
final class HomeView {
    private static final float ICON = 25, ROW = 36, DOCK = 35;
    private static int page;
    private static float swipe;
    private static boolean swiping;
    /** True while the icons shake and can be moved. */
    private static boolean edit;
    private static String held;
    private static float heldX, heldY;
    private static final BuddyView BUDDY = new BuddyView();

    private HomeView() {
    }

    /** Lets the player move the icons. */
    static void edit() {
        edit = true;
        page = 0;
    }

    /** Goes to another page. False when there is none. */
    static boolean turn(int by) {
        int next = Math.max(0, Math.min(1, page + by));
        if (next == page) return false;
        page = next;
        return true;
    }

    private static float gridTop(float y1) {
        return y1 + PhoneScreen.BAR + (Phone.settings().widgets ? 66 : 6);
    }

    private static float cell(float x1, float x2, int i) {
        return x1 + 6 + (x2 - x1 - 12) * (i % 4 + 0.5f) / 4;
    }

    /** Where the icon of an app is: left, top, right, bottom. Apps without an icon here come out of the middle. */
    static float[] icon(String id, float x1, float y1, float x2, float y2) {
        float cx = (x1 + x2) / 2, cy = (y1 + y2) / 2;
        List<String> dock = Apps.dock(), home = Apps.home();
        int d = dock.indexOf(id), h = home.indexOf(id);
        if (d >= 0) {
            cx = dockX(x1, x2, d, dock.size());
            cy = y2 - PhoneScreen.FOOT - DOCK / 2 + 2;
        } else if (h >= 0) {
            cx = cell(x1, x2, h);
            cy = gridTop(y1) + ICON / 2 + h / 4 * ROW;
        }
        return new float[]{cx - ICON / 2, cy - ICON / 2, cx + ICON / 2, cy + ICON / 2};
    }

    private static float dockX(float x1, float x2, int i, int n) {
        return (x1 + x2) / 2 + (i - (n - 1) / 2f) * (x2 - x1 - 12) / 4;
    }

    static void draw(float x1, float y1, float x2, float y2) {
        float w = x2 - x1, low = y2 - PhoneScreen.FOOT - DOCK + 2;
        // a swipe over the free places turns the page
        if (swiping && !Ui.dragging()) {
            swiping = false;
            if (Math.abs(swipe) > 22) turn(swipe < 0 ? 1 : -1);
            swipe = 0;
        }
        Ui.hitRight(x1, y1, x2, y2, () -> edit = !edit);
        float start = Ui.mouseX;
        Ui.hitDrag(x1, y1 + PhoneScreen.BAR, x2, low, (mx, my) -> {
            if (Ui.dragged()) swiping = true;
            else if (edit) edit = false;
            swipe = mx - start;
        });
        float at = Anim.to("phoneHomePage", page - (swiping ? Math.max(-1, Math.min(1, swipe / w)) : 0), 16);
        if (at < 0.99f) {
            Gfx.push();
            Gfx.move(-at * w, 0);
            boolean only = Ui.onlyPicture(Ui.onlyPicture() || at > 0.02f);
            apps(x1, y1, x2);
            Ui.onlyPicture(only);
            Gfx.pop();
        }
        if (at > 0.01f) {
            Gfx.push();
            Gfx.move((1 - at) * w, 0);
            boolean only = Ui.onlyPicture(Ui.onlyPicture() || at < 0.98f);
            games(x1, y1, x2);
            Ui.onlyPicture(only);
            Gfx.pop();
        }
        for (int i = 0; i < 2; i++) {
            int p = i;
            float cx = (x1 + x2) / 2 - 4 + 8 * i;
            Gfx.circle(cx, low - 7, 1.7f, Gfx.alpha(0xFFFFFFFF, 0.4f + 0.6f * Math.max(0, 1 - Math.abs(at - i))));
            Ui.hit(cx - 4, low - 12, cx + 4, low - 2, () -> page = p);
        }
        dock(x1, y1, x2, y2);
        if (edit) {
            float bx = x2 - 34;
            Kit.button(bx, y1 + PhoneScreen.BAR - 3, bx + 28, y1 + PhoneScreen.BAR + 9, "Done", 0xD0FFFFFF, 0xFF000000, () -> edit = false);
        }
    }

    private static void apps(float x1, float y1, float x2) {
        if (Phone.settings().widgets) widgets(x1, y1 + PhoneScreen.BAR + 5, x2);
        List<String> all = Apps.home();
        float top = gridTop(y1);
        for (int i = 0; i < all.size(); i++) {
            String id = all.get(i);
            float gx = Anim.to(Anim.id("homeX" + id), cell(x1, x2, i) - x1, 18) + x1, gy = Anim.to(Anim.id("homeY" + id), top + ICON / 2 + i / 4 * ROW - y1, 18) + y1;
            if (id.equals(held)) continue;
            app(id, gx, gy, true, i);
        }
        if (held == null) return;
        if (!Ui.dragging()) {
            held = null;
            return;
        }
        app(held, heldX, heldY, true, 0);
    }

    private static void app(String id, float cx, float cy, boolean label, int i) {
        float s = ICON / 2;
        boolean over = Ui.over(cx - s - 3, cy - s - 2, cx + s + 3, cy + s + 9), down = Ui.pressed(cx - s, cy - s, cx + s, cy + s);
        float big = Anim.spring("homeIcon" + id, down ? 0.92f : over ? 1.07f : 1);
        Gfx.push();
        Gfx.zoom(big, cx, cy);
        if (edit) Gfx.turn(2.4f * (float) Math.sin(Anim.time() * 16 + i * 1.7f), cx, cy);
        AppIcon.draw(id, cx, cy, ICON);
        Gfx.pop();
        if (label) name(Apps.title(id), cx, cy + s + 2.5f);
        int badge = Phone.badge(id);
        if (badge > 0) Kit.badge(cx + s - 2, cy - s + 2, badge);
        if (!edit) Ui.hit(cx - s - 3, cy - s - 2, cx + s + 3, cy + s + 9, () -> PhoneScreen.app(id));
        else Ui.hitDrag(cx - s, cy - s, cx + s, cy + s, (mx, my) -> {
            held = id;
            heldX = mx;
            heldY = my;
            drop(id, mx, my);
        });
    }

    /** Puts a dragged icon in between the others. */
    private static void drop(String id, float mx, float my) {
        PhoneScreen s = PhoneScreen.now();
        if (s == null) return;
        List<String> all = new ArrayList<>(Apps.home());
        int best = -1;
        float near = 16;
        for (int i = 0; i < all.size(); i++) {
            float[] r = s.iconAt(all.get(i));
            float d = (float) Math.hypot((r[0] + r[2]) / 2 - mx, (r[1] + r[3]) / 2 - my);
            if (d < near) {
                near = d;
                best = i;
            }
        }
        if (best < 0 || all.indexOf(id) == best || !all.remove(id)) return;
        all.add(best, id);
        Phone.settings().order = all;
    }

    private static void name(String s, float cx, float y) {
        // a thin shadow, so that it can be read on every picture
        Gfx.centered(false, 5, s, cx + 0.35f, y + 0.35f, 0x90000000);
        Gfx.centered(false, 5, s, cx, y, 0xFFFFFFFF);
    }

    private static void dock(float x1, float y1, float x2, float y2) {
        float bottom = y2 - PhoneScreen.FOOT + 3, top = bottom - DOCK;
        Gfx.round(x1 + 5, top, x2 - 5, bottom, 11, 0x48FFFFFF);
        List<String> all = Apps.dock();
        for (int i = 0; i < all.size(); i++) app(all.get(i), dockX(x1, x2, i, all.size()), (top + bottom) / 2, false, i);
    }

    // ---------- games ----------

    private static void games(float x1, float y1, float x2) {
        float y = y1 + PhoneScreen.BAR + 8;
        List<GamesApp.Entry> all = GamesApp.all();
        for (int i = 0; i < all.size(); i++) {
            GamesApp.Entry e = all.get(i);
            float cx = cell(x1, x2, i), cy = y + ICON / 2 + i / 4 * ROW, s = ICON / 2;
            boolean over = Ui.over(cx - s - 3, cy - s - 2, cx + s + 3, cy + s + 9);
            Gfx.push();
            Gfx.zoom(Anim.spring("homeGame" + e.id(), over ? 1.07f : 1), cx, cy);
            AppIcon.draw(e.id(), cx, cy, ICON);
            Gfx.pop();
            name(e.title(), cx, cy + s + 2.5f);
            Ui.hit(cx - s - 3, cy - s - 2, cx + s + 3, cy + s + 9, () -> GamesApp.start(e.id()));
        }
    }

    // ---------- widgets ----------

    private static void widgets(float x1, float y, float x2) {
        float w = (x2 - x1 - 12 - 6) / 2, h = 50;
        weather(x1 + 6, y, x1 + 6 + w, y + h);
        buddy(x2 - 6 - w, y, x2 - 6, y + h);
    }

    private static void weather(float a, float y, float b, float bottom) {
        var level = Minecraft.getInstance().level;
        long time = level == null ? 6000 : level.getOverworldClockTime() % 24000;
        boolean night = time > 13000 && time < 23000, rain = level != null && level.isRaining();
        Gfx.round(a, y, b, bottom, 10, 10, night ? 0xF0182650 : rain ? 0xF0667A8E : 0xF03A93EE, night ? 0xF035497E : rain ? 0xF097A8B8 : 0xF07BC2F7);
        Gfx.text(true, 6, Gfx.clip(WeatherApp.place(), b - a - 14, true, 6), a + 7, y + 6, 0xFFFFFFFF);
        Gfx.text(false, 15, WeatherApp.clock(), a + 6.5f, y + 14, 0xFFFFFFFF);
        Gfx.text(false, 5.2f, WeatherApp.sky(), a + 7, y + 33, 0xF0FFFFFF);
        Gfx.text(false, 5.2f, WeatherApp.next(), a + 7, y + 40.5f, 0xB8FFFFFF);
        Ui.hit(a, y, b, bottom, () -> PhoneScreen.app("weather"));
    }

    private static void buddy(float a, float y, float b, float bottom) {
        var pal = BuddyCare.pal();
        int accent = Style.TINT;
        Gfx.round(a, y, b, bottom, 10, 10, Gfx.lerpColor(0xF0FFFFFF, accent, 0.25f), Gfx.lerpColor(0xF0E4EEF0, accent, 0.5f));
        if (pal == null) {
            Gfx.centered(true, 6, "No buddy yet", (a + b) / 2, y + 17, 0xFF20242A);
            Gfx.centered(false, 5.2f, "Pick one in the menu", (a + b) / 2, y + 26, 0xB020242A);
        } else {
            Gfx.ellipse((a + b) / 2, bottom - 9, 13, 3, 0x26000000);
            float t = Anim.time();
            BUDDY.draw((a + b) / 2, bottom - 9, 1.35f, 22 * (float) Math.sin(t * 0.6f), 30);
            Gfx.text(true, 6, Gfx.clip(BuddyCare.name(), b - a - 30, true, 6), a + 7, y + 6, 0xFF20242A);
            String level = "Lv " + BuddyCare.level(pal);
            Gfx.text(false, 5.2f, level, b - 7 - Gfx.measure(false, 5.2f, level), y + 6.5f, 0xB020242A);
        }
        Ui.hit(a, y, b, bottom, () -> {
            if (BuddyCare.pal() != null) PhoneScreen.app("buddy");
            else PhoneScreen.app("frosch");
        });
    }
}
