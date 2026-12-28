package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ThemeSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Widgets of the menu. Every frame a page draws its widgets, and each one registers the area where it
 * can be clicked. A click goes to the area that was registered last, because that one is on top.
 */
public final class Ui {
    /** Height of a settings row and the space between two rows. The design can make them smaller or bigger. */
    public static int ROW = 20, GAP = 4;

    /** 0 = compact, 1 = normal, 2 = airy */
    static void rows(int kind) {
        ROW = 18 + 2 * kind;
        GAP = 2 + 2 * kind;
    }

    /** Where the mouse is dragged to. */
    public interface Drag {
        void to(float x, float y);
    }

    /** A small window on top of the page. It closes when the player clicks somewhere else. */
    public interface Popup {
        int width();

        int height();

        void draw(int x, int y);

        /** A key was pressed while the popup is open. */
        default boolean key(KeyEvent event) {
            return false;
        }
    }

    private record Hit(float x1, float y1, float x2, float y2, int button, Runnable action, boolean sound, boolean hand) {
        boolean contains(double x, double y) {
            return x >= x1 && x < x2 && y >= y1 && y < y2;
        }
    }

    private record Area(float x1, float y1, float x2, float y2, Scroll scroll) {
    }

    private record Ring(float x, float y, long time) {
    }

    private record Note(String text, float x, float y, long time) {
    }

    private static final int LEFT = 0, RIGHT = 1;

    private static final List<Hit> HITS = new ArrayList<>();
    private static final List<Area> AREAS = new ArrayList<>();
    private static final List<float[]> CLIPS = new ArrayList<>();
    private static final List<Ring> RINGS = new ArrayList<>();
    private static final List<Note> NOTES = new ArrayList<>();
    static final List<TextField> FIELDS = new ArrayList<>();

    /** Mouse position in menu units. */
    public static int mx, my;
    public static float mouseX, mouseY;
    /** Where the mouse button went down, and whether it is still down. */
    private static float downX = -1, downY = -1;
    private static boolean down;
    private static Drag drag;
    private static boolean dragged;
    private static Runnable held;
    private static long nextRepeat;
    private static TextField focus;
    private static boolean textCursor;
    private static String tip, tipText;
    private static float tipX, tipY;
    private static boolean tipOn;
    private static long tipSince;
    private static Popup popup;
    private static float popupX, popupY;
    private static boolean drawingPopup;
    private static int screenW, screenH;
    private static boolean moved, focusSet;
    /** Where the list begins that is drawn right now. */
    private static float listTop;
    private static boolean picture;
    /** A popup that was closed and fades away. */
    private static Popup leaving;

    private Ui() {
    }

    // ---------- frame ----------

    /** The mouse in menu units. Minecraft only tells screens the whole GUI unit, and then everything that follows the mouse stutters. */
    static float mouseX(float menuScale) {
        Minecraft mc = Minecraft.getInstance();
        return (float) mc.mouseHandler.getScaledXPos(mc.getWindow()) / menuScale;
    }

    static float mouseY(float menuScale) {
        Minecraft mc = Minecraft.getInstance();
        return (float) mc.mouseHandler.getScaledYPos(mc.getWindow()) / menuScale;
    }

    static void begin(float mouseX, float mouseY, int w, int h) {
        HITS.clear();
        AREAS.clear();
        CLIPS.clear();
        FIELDS.clear();
        moved = mouseX != Ui.mouseX || mouseY != Ui.mouseY;
        Ui.mouseX = mouseX;
        Ui.mouseY = mouseY;
        mx = (int) Math.floor(mouseX);
        my = (int) Math.floor(mouseY);
        screenW = w;
        screenH = h;
        tip = null;
        textCursor = false;
        listTop = 0;
        long now = Anim.millis();
        if (held != null && now >= nextRepeat) {
            nextRepeat = now + 70;
            held.run();
        }
    }

    /** Draws what lies on top of the page: popup, tooltip, water rings. */
    static void end() {
        drawPopup();
        if (focus != null && !FIELDS.contains(focus)) focus(null);
        drawNotes();
        drawTooltip();
        drawRings();
        if (textCursor) Gfx.raw().requestCursor(CursorTypes.IBEAM);
        else {
            Hit h = top(mouseX, mouseY, LEFT);
            if (h != null && h.hand) Gfx.raw().requestCursor(CursorTypes.POINTING_HAND);
        }
    }

    /** Forgets everything when a menu opens or closes. */
    static void reset() {
        focus(null);
        popup = leaving = null;
        drag = null;
        held = null;
        down = false;
        HITS.clear();
        AREAS.clear();
        NOTES.clear();
    }

    /** While this is on, everything is only a picture: nothing lights up and nothing can be clicked. Returns the old value. */
    public static boolean onlyPicture(boolean on) {
        boolean old = picture;
        picture = on;
        return old;
    }

    public static boolean onlyPicture() {
        return picture;
    }

    /** A list starts at this y. Returns the old value, which is set again when the list ends. */
    static float listTop(float y) {
        float old = listTop;
        listTop = y;
        return old;
    }

    /** Name of a button. The same button in another row is another one, and it stays the same while its list scrolls. */
    private static long id(String name, float x, float y) {
        return Anim.id(name, Math.round(x) * 4001 + Math.round(y - listTop));
    }

    // ---------- clipping ----------

    public static void clip(float x1, float y1, float x2, float y2) {
        Gfx.clip(x1, y1, x2, y2);
        if (!CLIPS.isEmpty()) {
            float[] o = CLIPS.get(CLIPS.size() - 1);
            x1 = Math.max(x1, o[0]);
            y1 = Math.max(y1, o[1]);
            x2 = Math.min(x2, o[2]);
            y2 = Math.min(y2, o[3]);
        }
        CLIPS.add(new float[]{x1, y1, x2, y2});
    }

    public static void unclip() {
        Gfx.unclip();
        CLIPS.remove(CLIPS.size() - 1);
    }

    /** True when a line of the page is at least partly on the screen. */
    public static boolean visible(float y1, float y2) {
        if (CLIPS.isEmpty()) return true;
        float[] c = CLIPS.get(CLIPS.size() - 1);
        return y2 > c[1] && y1 < c[3];
    }

    public static boolean over(float x1, float y1, float x2, float y2) {
        if (mouseX < x1 || mouseX >= x2 || mouseY < y1 || mouseY >= y2) return false;
        if (popup != null && !drawingPopup || drag != null || picture) return false;
        if (CLIPS.isEmpty()) return true;
        float[] c = CLIPS.get(CLIPS.size() - 1);
        return mouseX >= c[0] && mouseX < c[2] && mouseY >= c[1] && mouseY < c[3];
    }

    /** True when the mouse moved since the last frame. */
    public static boolean moved() {
        return moved;
    }

    /** True while the mouse button is held on this box. */
    public static boolean pressed(float x1, float y1, float x2, float y2) {
        return down && downX >= x1 && downX < x2 && downY >= y1 && downY < y2 && over(x1, y1, x2, y2);
    }

    // ---------- click areas ----------

    public static void hit(float x1, float y1, float x2, float y2, Runnable action) {
        add(x1, y1, x2, y2, LEFT, action, true, true);
    }

    /** Without the click sound and the hand cursor. */
    public static void hitSilent(float x1, float y1, float x2, float y2, Runnable action) {
        add(x1, y1, x2, y2, LEFT, action, false, false);
    }

    public static void hitRight(float x1, float y1, float x2, float y2, Runnable action) {
        add(x1, y1, x2, y2, RIGHT, action, true, false);
    }

    /** Runs again and again while the button is held. */
    public static void hitHold(float x1, float y1, float x2, float y2, Runnable action) {
        hit(x1, y1, x2, y2, () -> {
            action.run();
            held = action;
            nextRepeat = Anim.millis() + 380;
        });
    }

    /** Follows the mouse until the button is released. */
    public static void hitDrag(float x1, float y1, float x2, float y2, Drag action) {
        add(x1, y1, x2, y2, LEFT, () -> {
            drag = action;
            dragged = false;
            action.to(downX, downY);
        }, false, true);
    }

    /** Used inside a click action: calls the action while the mouse moves with the button held. */
    static void follow(Drag action) {
        drag = action;
    }

    private static void add(float x1, float y1, float x2, float y2, int button, Runnable action, boolean sound, boolean hand) {
        if (picture) return;
        if (!CLIPS.isEmpty()) {
            float[] c = CLIPS.get(CLIPS.size() - 1);
            x1 = Math.max(x1, c[0]);
            y1 = Math.max(y1, c[1]);
            x2 = Math.min(x2, c[2]);
            y2 = Math.min(y2, c[3]);
        }
        if (x1 < x2 && y1 < y2) HITS.add(new Hit(x1, y1, x2, y2, button, action, sound, hand));
    }

    private static Hit top(double x, double y, int button) {
        for (int i = HITS.size() - 1; i >= 0; i--) {
            Hit h = HITS.get(i);
            if (h.button == button && h.contains(x, y)) return h;
        }
        return null;
    }

    /** Runs the click area under the mouse. A click on empty space only takes the focus away. */
    static boolean click(float x, float y, boolean right) {
        mouseX = downX = x;
        mouseY = downY = y;
        down = !right;
        if (!right) RINGS.add(new Ring(x, y, Anim.now()));
        if (popup != null && !inPopup(x, y)) {
            closePopup();
            focus(null);
            return true;
        }
        Hit h = top(x, y, right ? RIGHT : LEFT);
        if (h != null) {
            if (h.sound) sound();
            focusSet = false;
            h.action.run();
        }
        // a field keeps the focus only if the click was on it or the action asked for it
        if (focus != null && !(h != null && focusSet) && !focus.contains(x, y)) focus(null);
        return h != null;
    }

    static boolean dragTo(float x, float y) {
        if (drag == null) return false;
        dragged = true;
        drag.to(x, y);
        return true;
    }

    static void release() {
        if (drag != null || held != null) FroschConfig.save();
        drag = null;
        held = null;
        down = false;
    }

    public static boolean dragging() {
        return drag != null;
    }

    /** False while a drag action runs for the first time, right when the button goes down. */
    public static boolean dragged() {
        return dragged;
    }

    static void area(float x1, float y1, float x2, float y2, Scroll s) {
        if (!picture) AREAS.add(new Area(x1, y1, x2, y2, s));
    }

    /** Mouse wheel: goes to the innermost list under the mouse that can still move. */
    static boolean wheel(double x, double y, double amount) {
        for (int i = AREAS.size() - 1; i >= 0; i--) {
            Area a = AREAS.get(i);
            if (x >= a.x1 && x < a.x2 && y >= a.y1 && y < a.y2 && a.scroll.by((float) -amount * 32)) return true;
        }
        return false;
    }

    // ---------- keyboard focus ----------

    static TextField focus() {
        return focus;
    }

    public static void focus(TextField field) {
        focusSet = true;
        if (focus == field) return;
        focus = field;
        if (field != null) field.focused();
    }

    static void useTextCursor() {
        textCursor = true;
    }

    /** Moves the focus to the next text field on the page. */
    static void nextField(boolean back) {
        if (FIELDS.isEmpty()) return;
        int i = FIELDS.indexOf(focus);
        i = i < 0 ? 0 : Math.floorMod(i + (back ? -1 : 1), FIELDS.size());
        focus(FIELDS.get(i));
        focus.selectAll();
    }

    // ---------- feedback ----------

    private record Click(SoundEvent sound, float pitch, float volume) {
    }

    public static final String[] CLICK_NAMES = {"Click", "Wood", "Bubble", "Pop", "Crystal", "Frog"};
    /** The volumes make all of them equally loud. */
    private static final Click[] CLICKS = {
            new Click(SoundEvents.UI_BUTTON_CLICK.value(), 1, 0.44f), new Click(SoundEvents.WOODEN_BUTTON_CLICK_ON, 1.3f, 0.7f), new Click(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 1.4f, 1),
            new Click(SoundEvents.ITEM_PICKUP, 1.5f, 0.5f), new Click(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4f, 1), new Click(SoundEvents.FROG_STEP, 1.4f, 1)};

    /** The click sound the player picked. */
    public static void sound() {
        ThemeSettings t = FroschConfig.get().theme;
        Click c = CLICKS[Math.floorMod(t.clickSound, CLICKS.length)];
        sound(c.sound, c.pitch, c.volume * Anim.clamp(t.clickVolume / 100f));
    }

    public static void sound(SoundEvent sound, float pitch, float volume) {
        if (!FroschConfig.get().uiSounds) return;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), pitch, volume));
    }

    /** A short word that rises from the mouse, e.g. "Copied". */
    public static void note(String text) {
        NOTES.add(new Note(text, mouseX, mouseY, Anim.now()));
        if (NOTES.size() > 4) NOTES.remove(0);
    }

    /** What the next click on its trash button really deletes, and until when. */
    private static Object doomed;
    private static long doomedUntil;

    /** A trash button for something that is gone for good: only the second click within three seconds deletes it. */
    public static void deleteButton(float x, float y, Object what, String hint, Runnable delete) {
        boolean sure = doomed == what && Anim.millis() < doomedUntil;
        iconButton(x, y, 18, Icon.TRASH, sure ? Gfx.RED : Gfx.MUTED, hint, () -> {
            if (sure) {
                doomed = null;
                delete.run();
                return;
            }
            doomed = what;
            doomedUntil = Anim.millis() + 3000;
            note("Click again to delete");
        });
    }

    /** Copies a text to the clipboard and says so. */
    public static void copy(String text) {
        Minecraft.getInstance().keyboardHandler.setClipboard(text);
        note("Copied");
    }

    public static void tooltip(String text) {
        tip = text;
    }

    /** Shows a tooltip while the mouse is on the box. */
    public static void tip(float x1, float y1, float x2, float y2, String text) {
        if (over(x1, y1, x2, y2)) tip = text;
    }

    private static void drawTooltip() {
        long now = Anim.millis();
        boolean on = tip != null && !tip.isEmpty() && !down;
        if (on) {
            if (!tipOn) tipSince = now;
            tipText = tip;
            tipX = mouseX;
            tipY = mouseY;
        }
        tipOn = on;
        // waits a moment before it comes, and fades away where it was
        float a = Anim.to("tooltip", on && now - tipSince > 220 ? 1 : 0, on ? 20 : 30);
        if (a < 0.02f) return;
        int w = Math.min(210, (int) Math.ceil(longest(tipText)) + 14);
        int h = Gfx.wrapSmallHeight(tipText, w - 13) + 9;
        // on whole pixels, so the letters do not shake in their box while it follows the mouse
        float x = Gfx.snap(Math.max(4, Math.min(tipX + 9, screenW - w - 4)));
        float y = Gfx.snap((tipY + 14 + h > screenH ? tipY - h - 6 : tipY + 14) + (1 - a) * 4);
        float old = Gfx.fade(a);
        panel(x, y, x + w, y + h, 6);
        for (String line : Gfx.lines(tipText, w - 13, Gfx.SMALL)) {
            Gfx.small(line, x + 7, y + 6, Gfx.TEXT);
            y += Gfx.smallLine();
        }
        Gfx.unfade(old);
    }

    private static float longest(String s) {
        float w = 0;
        for (String line : s.split("\n")) w = Math.max(w, Gfx.measure(false, Gfx.SMALL, line));
        return w;
    }

    private static void drawNotes() {
        long now = Anim.now();
        NOTES.removeIf(n -> now - n.time > 1.1e9);
        for (Note n : NOTES) {
            float t = (now - n.time) / 1.1e9f, a = Math.min(1, t * 8) * Anim.clamp((1 - t) * 3);
            float w = Gfx.measure(true, Gfx.SMALL, n.text) + 14, y = n.y - 16 - 12 * Anim.out(t);
            float x = Math.max(w / 2 + 4, Math.min(screenW - w / 2 - 4, n.x));
            float old = Gfx.fade(a);
            Gfx.pill(x - w / 2, y - 7, x + w / 2, y + 7, Gfx.ACCENT);
            Gfx.centered(true, Gfx.SMALL, n.text, x, y - 3, Gfx.ON_ACCENT);
            Gfx.unfade(old);
        }
    }

    /** Every click makes rings, like a stone in a pond. */
    private static void drawRings() {
        long now = Anim.now();
        RINGS.removeIf(r -> now - r.time > 7e8);
        if (!FroschConfig.get().uiAnimations || !Gfx.theme().waves) RINGS.clear();
        for (Ring r : RINGS) {
            for (int i = 0; i < 2; i++) {
                float t = ((now - r.time) / 1e6f - i * 110) / 480f;
                if (t <= 0 || t >= 1) continue;
                float size = 3 + 19 * Anim.out(t);
                Gfx.ellipseLine(r.x, r.y, size, size, 1.6f * (1 - t) + 0.3f, Gfx.alpha(Gfx.ACCENT, (0.7f - i * 0.25f) * (1 - t)));
            }
        }
    }

    // ---------- popups ----------

    /** Opens a popup below a point (or above it when there is no room). */
    public static void popup(Popup p, float x, float y) {
        popup = p;
        leaving = null;
        popupX = Math.max(4, Math.min(x, screenW - p.width() - 4));
        popupY = y + p.height() + 4 > screenH ? Math.max(4, y - p.height() - ROW - 4) : y;
        Anim.set("popup", 0);
        Anim.set("popupHeight", p.height());
    }

    /** Opens the color picker. */
    public static void pick(int rgb, float x, float y, IntConsumer set) {
        popup(new ColorPicker(rgb, set), x, y);
    }

    public static void closePopup() {
        if (popup != null) leaving = popup;
        popup = null;
    }

    static boolean popupKey(KeyEvent event) {
        return popup != null && popup.key(event);
    }

    static boolean popupOpen() {
        return popup != null;
    }

    private static boolean inPopup(float x, float y) {
        return x >= popupX && x < popupX + popup.width() && y >= popupY && y < popupY + popup.height();
    }

    private static void drawPopup() {
        Popup p = popup != null ? popup : leaving;
        if (p == null) return;
        float a = Anim.to("popup", popup != null ? 1 : 0, popup != null ? 20 : 32);
        if (popup == null && a < 0.03f) {
            leaving = null;
            return;
        }
        drawingPopup = true;
        boolean only = onlyPicture(popup == null);
        float x = Math.round(popupX), y = Math.round(popupY), h = Anim.to("popupHeight", p.height(), 26);
        int w = p.width();
        float old = Gfx.fade(a);
        Gfx.push();
        Gfx.zoom(0.94f + 0.06f * a, x + w / 2f, y);
        panel(x, y, x + w, y + h, 8);
        hitSilent(x, y, x + w, y + h, () -> {
        });
        // a list that gets longer comes out from under the edge
        Gfx.clip(x - 4, y - 4, x + w + 4, y + h);
        p.draw((int) x, (int) y);
        Gfx.unclip();
        Gfx.pop();
        Gfx.unfade(old);
        onlyPicture(only);
        drawingPopup = false;
    }

    // ---------- surfaces ----------

    /** Solid box with a shadow, for things that lie above the page. */
    public static void panel(float x1, float y1, float x2, float y2, float r) {
        Gfx.shadow(x1, y1 + 2, x2, y2 + 2, r, 12, 0x70000000);
        Gfx.round(x1, y1, x2, y2, r, Gfx.PANEL);
        Gfx.outline(x1, y1, x2, y2, r, Gfx.STROKE);
    }

    public static void card(float x1, float y1, float x2, float y2) {
        Gfx.round(x1, y1, x2, y2, 8, Gfx.CARD);
        Gfx.outline(x1, y1, x2, y2, 8, Gfx.STROKE_SOFT);
    }

    /** Surface that can be clicked: gets lighter and shows a spot of light under the mouse. Returns the hover value 0 to 1. */
    public static float surface(long id, float x1, float y1, float x2, float y2, float r, boolean active) {
        boolean hover = over(x1, y1, x2, y2);
        float a = Anim.on(id, hover), on = Anim.to(id + 1, active ? 1 : 0, 14);
        Gfx.round(x1, y1, x2, y2, r, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
        if (Gfx.theme().blend > 0) Gfx.accent(x1, y1, x2, y2, r, 0.18f * on, 0);
        if (a > 0.01f) {
            float s = Math.min(70, (x2 - x1) / 2);
            Gfx.light(x1, y1, x2, y2, r, mouseX, mouseY, s, Gfx.alpha(Gfx.ACCENT, 0.22f * a));
        }
        Gfx.outline(x1, y1, x2, y2, r, Gfx.lerpColor(Gfx.border(a), Gfx.ACCENT, on));
        return a;
    }

    /** Heading of a group of rows. Returns the y below it. */
    public static int section(int x, int y, int w, String title) {
        Gfx.bold(Gfx.clipBold(title, w), x + 1, y + 3, Gfx.TEXT);
        return y + 17;
    }

    /** Heading with a link on the right. */
    public static int section(int x, int y, int w, String title, String link, Runnable action) {
        float lw = Gfx.measure(false, Gfx.BODY, link) + 12;
        section(x, y, (int) (w - lw - 4), title);
        boolean hover = over(x + w - lw, y, x + w, y + 14);
        float a = Anim.on(Anim.id("link" + title), hover);
        int c = Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a);
        Gfx.text(link, x + w - lw, y + 3, c);
        Icon.NEXT.draw(x + w - 5 + a, y + 7, 7, c);
        hit(x + w - lw, y, x + w, y + 14, action);
        return y + 17;
    }

    /** Background of a settings row. */
    public static float row(String name, int x, int y, int w) {
        return surface(Anim.id("row" + name, x), x, y, x + w, y + ROW, 6, false);
    }

    /** Where a text starts so that it is in the middle of a row. */
    private static float line(int y) {
        return y + (ROW - 8) / 2f;
    }

    /** Friendly text for an empty list. */
    public static int empty(int x, int y, int w, Icon icon, String text) {
        card(x, y, x + w, y + 44);
        icon.draw(x + w / 2f, y + 15, 14, Gfx.DIM);
        Gfx.smallCentered(Gfx.clipSmall(text, w - 12), x + w / 2f, y + 28, Gfx.MUTED);
        return y + 44 + GAP;
    }

    // ---------- search ----------

    /** Tells the search about a setting; all rows here do that by themselves. The one that was looked for lights up. */
    public static void known(String label, float x, float y, float w, float h) {
        if (picture || drawingPopup) return;
        float light = Finder.saw(label, y - listTop);
        if (light > 0) Gfx.outline(x - 1, y - 1, x + w + 1, y + h + 1, 7, 1.6f, Gfx.alpha(Gfx.ACCENT, light));
    }

    /** For pages with tabs: the settings that follow are in this tab. */
    public static void part(int tab) {
        Finder.part(tab);
    }

    /** The tab that has the setting the search looks for, or -1. Tells it only once. */
    public static int wantedPart() {
        return Finder.wantedPart();
    }

    /** Scrolls to the setting the search looks for. Called after the rows of the list were drawn. */
    public static void found(Scroll list) {
        float at = Finder.place();
        if (at >= 0) list.show(at - 24, at + ROW + 24);
    }

    // ---------- switches ----------

    /** The part of a switch or slider that is moved: round, or a small block. */
    private static void knob(float cx, float cy, float rx, float ry, int color) {
        float r = Math.min(rx, ry);
        Gfx.round(cx - rx, cy - ry, cx + rx, cy + ry, r, color);
        Gfx.bevel(cx - rx, cy - ry, cx + rx, cy + ry, r);
    }

    /** Animated on/off switch, 22 x 12. The knob stretches while it moves. */
    public static void switchAt(long id, float x, float y, boolean on) {
        float a = Anim.spring(id, on ? 1 : 0, 420, 30), c = Anim.clamp(a);
        Gfx.pill(x, y, x + 22, y + 12, Gfx.TRACK);
        Gfx.accent(x, y, x + 22, y + 12, 6, c, 0);
        Gfx.bevel(x, y, x + 22, y + 12, 6);
        float stretch = 4 * (1 - Math.abs(2 * c - 1)), kx = x + 6 + 10 * a, left = Math.max(x + 1, kx - 4 - stretch / 2), right = Math.min(x + 21, kx + 4 + stretch / 2);
        Gfx.pill(left, y + 2, right, y + 10, Gfx.lerpColor(Gfx.light() ? 0xFFFCFEFD : 0xFFDDE5E1, Gfx.ON_ACCENT, c));
    }

    public static int toggle(int x, int y, int w, String label, boolean value, Consumer<Boolean> set) {
        return toggle(x, y, w, label, null, value, set);
    }

    /** Row with a switch; the hint is shown as a tooltip. */
    public static int toggle(int x, int y, int w, String label, String hint, boolean value, Consumer<Boolean> set) {
        if (visible(y, y + ROW)) {
            row(label, x, y, w);
            Gfx.text(Gfx.clip(label, w - 44), x + 9, line(y), Gfx.TEXT);
            switchAt(Anim.id("sw" + label, x), x + w - 29, y + (ROW - 12) / 2f, value);
            if (hint != null) tip(x, y, x + w, y + ROW, hint);
            hit(x, y, x + w, y + ROW, () -> {
                set.accept(!value);
                FroschConfig.save();
            });
        }
        known(label, x, y, w, ROW);
        return y + ROW + GAP;
    }

    /** Pick one of a few names: all next to each other if they fit, else with arrows. */
    public static int choice(int x, int y, int w, String label, String[] names, int index, IntConsumer set) {
        index = Math.floorMod(index, names.length);
        float lw = label.isEmpty() ? 0 : Gfx.measure(false, Gfx.BODY, label) + 18, total = 0;
        for (String n : names) total += Gfx.measure(false, Gfx.BODY, n) + 14;
        row("choice" + label, x, y, w);
        if (!label.isEmpty()) Gfx.text(Gfx.clip(label, w - 60), x + 9, line(y), Gfx.TEXT);
        known(label, x, y, w, ROW);
        if (total <= w - lw - 6) {
            segments(Anim.id("choice" + label, x), x + w - total - 3, y + 3, total, ROW - 6, names, index, set);
            return y + ROW + GAP;
        }
        int i = index;
        float bw = 0;
        for (String n : names) bw = Math.max(bw, Gfx.measure(false, Gfx.BODY, n));
        bw = Math.min(bw + 34, w - lw - 6);
        float bx = x + w - bw - 3;
        Gfx.pill(bx, y + 3, bx + bw, y + ROW - 3, Gfx.WELL);
        // the names are on a wheel: one leaves on one side while the next one comes in on the other
        long id = Anim.id("chosen" + label, x);
        float at = Anim.around(id, i, names.length, 14);
        Ui.clip(bx + 14, y + 3, bx + bw - 14, y + ROW - 3);
        for (int k = (int) Math.floor(at); k <= Math.floor(at) + 1; k++) {
            float off = k - at;
            Gfx.textCentered(Gfx.clip(names[Math.floorMod(k, names.length)], bw - 30), bx + bw / 2 + off * (bw - 30), line(y), Gfx.alpha(Gfx.TEXT, 1 - Math.abs(off)));
        }
        Ui.unclip();
        for (int side = 0; side < 2; side++) {
            float ax = side == 0 ? bx : bx + bw - 15;
            float a = Anim.on(id + 1 + side, over(ax, y, ax + 15, y + ROW));
            (side == 0 ? Icon.BACK : Icon.NEXT).draw(ax + 7.5f, y + ROW / 2f, 8, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
            int next = Math.floorMod(i + (side == 0 ? -1 : 1), names.length);
            hit(side == 0 ? x : bx + bw / 2, y, side == 0 ? bx + bw / 2 : x + w, y + ROW, () -> {
                set.accept(next);
                FroschConfig.save();
            });
        }
        return y + ROW + GAP;
    }

    /** Buttons next to each other with a highlight that slides to the chosen one. */
    private static void segments(long id, float x, float y, float w, float h, String[] names, int index, IntConsumer set) {
        Gfx.pill(x, y, x + w, y + h, Gfx.WELL);
        float sum = 0, cut = 0;
        for (String n : names) sum += Gfx.measure(false, Gfx.BODY, n) + 14;
        float extra = (w - sum) / names.length;
        // wide letters in a small window: the names get shorter
        if (extra < 0) cut = 14 + extra - 4;
        float sx = x, from = x, to = x;
        for (int i = 0; i < names.length; i++) {
            float sw = Gfx.measure(false, Gfx.BODY, names[i]) + 14 + extra;
            if (i == index) {
                from = sx;
                to = sx + sw;
            }
            sx += sw;
        }
        from = x + Anim.to(id + 11, from - x, 18);
        to = x + Anim.to(id + 12, to - x, 18);
        Gfx.accent(from + 1, y + 1, to - 1, y + h - 1, h / 2 - 1, 1, 0);
        Gfx.bevel(from + 1, y + 1, to - 1, y + h - 1, h / 2 - 1);
        sx = x;
        for (int i = 0; i < names.length; i++) {
            float tw = Gfx.measure(false, Gfx.BODY, names[i]), sw = tw + 14 + extra;
            float on = Anim.to(id + 20 + i, i == index ? 1 : 0, 18), a = Anim.on(id + 40 + i, over(sx, y, sx + sw, y + h));
            String name = cut < 0 ? Gfx.clip(names[i], sw - 4) : names[i];
            Gfx.textCentered(name, sx + sw / 2, y + (h - 8) / 2, Gfx.lerpColor(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a), Gfx.ON_ACCENT, on));
            int pick = i;
            hit(sx, y, sx + sw, y + h, () -> {
                set.accept(pick);
                FroschConfig.save();
            });
            sx += sw;
        }
    }

    /** Tabs over the full width. */
    public static int tabs(String id, int x, int y, int w, String[] names, int index, IntConsumer set) {
        segments(Anim.id(id), x, y, w, 18, names, index, set);
        return y + 18 + 8;
    }

    public static int stepper(int x, int y, int w, String label, int value, int min, int max, IntConsumer set) {
        row("step" + label, x, y, w);
        known(label, x, y, w, ROW);
        Gfx.text(Gfx.clip(label, w - 84), x + 9, line(y), Gfx.TEXT);
        int bx = x + w - 66;
        float cy = y + ROW / 2f;
        for (int side = 0; side < 2; side++) {
            int ax = side == 0 ? bx : bx + 46, next = value + (side == 0 ? -1 : 1);
            boolean can = next >= min && next <= max;
            float a = Anim.on(Anim.id("stepper" + label, ax), can && over(ax, y + 2, ax + 16, y + ROW - 2));
            knob(ax + 8, cy, 7, 7, Gfx.lerpColor(Gfx.WELL, Gfx.ACCENT_BG, a));
            (side == 0 ? Icon.MINUS : Icon.PLUS).draw(ax + 8, cy, 8, can ? Gfx.lerpColor(Gfx.TEXT, Gfx.ACCENT, a) : Gfx.alpha(Gfx.DIM, 0.5f));
        }
        int[] now = {value};
        hitHold(bx - 2, y, bx + 20, y + ROW, () -> set.accept(now[0] = Math.max(min, now[0] - 1)));
        hitHold(bx + 42, y, bx + 66, y + ROW, () -> set.accept(now[0] = Math.min(max, now[0] + 1)));
        Gfx.boldCentered(String.valueOf(value), bx + 31, line(y), Gfx.TEXT);
        return y + ROW + GAP;
    }

    /** Slider from 0 to 100 percent. */
    public static int slider(int x, int y, int w, String label, int value, IntConsumer set) {
        return slider(x, y, w, label, value, 0, 100, 5, " %", set);
    }

    public static int slider(int x, int y, int w, String label, int value, int min, int max, int step, String unit, IntConsumer set) {
        known(label, x, y, w, ROW);
        if (!visible(y, y + ROW)) return y + ROW + GAP;
        long id = Anim.id("slider" + label, x);
        row("slider" + label, x, y, w);
        int lw = Math.min(124, w * 2 / 5), bx = x + lw + 4, bw = w - lw - 50;
        Gfx.text(Gfx.clip(label, lw - 12), x + 9, line(y), Gfx.TEXT);
        float a = Anim.to(id, (value - min) / (float) Math.max(1, max - min), 24), cy = y + ROW / 2f;
        boolean on = pressedDrag(bx - 6, y, bx + bw + 6, y + ROW), hover = on || over(bx - 6, y, bx + bw + 6, y + ROW);
        float grow = Anim.spring(id + 1, on ? 1.35f : hover ? 1.15f : 1, 500, 26), kx = bx + bw * a;
        Gfx.pill(bx, cy - 1.5f, bx + bw, cy + 1.5f, Gfx.TRACK);
        if (a > 0.01f) Gfx.accent(bx, cy - 1.5f, Math.max(bx + 3, kx), cy + 1.5f, 1.5f, 1, 0);
        Gfx.glow(kx, cy, 16, 16, Gfx.alpha(Gfx.ACCENT, 0.4f * Anim.on(id + 2, hover)));
        // on a bright window a white knob needs a line around it
        if (Gfx.light()) Gfx.round(kx - 5 * grow, cy - 5 * grow, kx + 5 * grow, cy + 5 * grow, 5 * grow, Gfx.ACCENT);
        boolean block = Gfx.theme().edges == Theme.PIXEL;
        knob(kx, cy, (block ? 4 : 4.2f) * grow, (block ? 6 : 4.2f) * grow, block ? Gfx.theme().buttonHover : 0xFFFFFFFF);
        Gfx.textRight(value + unit, x + w - 9, line(y), on ? Gfx.ACCENT : Gfx.MUTED);
        hitDrag(bx - 6, y, bx + bw + 6, y + ROW, (px, py) -> {
            float f = Anim.clamp((px - bx) / bw);
            int v = Math.round((min + f * (max - min)) / step) * step;
            set.accept(Math.max(min, Math.min(max, v)));
        });
        return y + ROW + GAP;
    }

    private static boolean pressedDrag(float x1, float y1, float x2, float y2) {
        return drag != null && down && downX >= x1 && downX < x2 && downY >= y1 && downY < y2;
    }

    /** Color dots plus a button that opens the color picker. */
    public static int color(int x, int y, int w, String label, int selected, int[] colors, IntConsumer set) {
        row("color" + label, x, y, w);
        known(label, x, y, w, ROW);
        float lw = Gfx.measure(false, Gfx.BODY, label) + 16, cy = y + ROW / 2f;
        int step = 15, fit = (int) ((w - lw - 24) / step), n = Math.max(0, Math.min(colors.length, fit));
        Gfx.text(Gfx.clip(label, w - 40), x + 9, line(y), Gfx.TEXT);
        float px = x + w - 13;
        boolean known = false;
        for (int i = 0; i < n; i++) known |= (colors[i] & 0xFFFFFF) == (selected & 0xFFFFFF);
        float a = Anim.on(Anim.id("pick" + label, x), over(px - 8, y + 2, px + 8, y + ROW - 2));
        // the last dot shows the own color and opens the picker
        dot(px, cy, 6.5f, known ? Gfx.lerpColor(Gfx.TRACK, Gfx.MUTED, a) : Gfx.TEXT);
        if (known) {
            dot(px, cy, 5, 0xFF000000 | Gfx.PANEL);
            Icon.PLUS.draw(px, cy, 8, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
        } else dot(px, cy, 5, 0xFF000000 | selected);
        tip(px - 8, y + 2, px + 8, y + ROW - 2, "Pick your own color");
        hit(px - 8, y + 2, px + 8, y + ROW - 2, () -> popup(new ColorPicker(selected, set), px - ColorPicker.WIDTH + 12, y + ROW + 2));
        for (int i = 0; i < n; i++) {
            int col = colors[i];
            float cx = px - 1 - (n - i) * step;
            boolean sel = (col & 0xFFFFFF) == (selected & 0xFFFFFF), over = over(cx - 7, y + 2, cx + 7, y + ROW - 2);
            long id = Anim.id("dot" + label, x + i);
            float r = Anim.spring(id, sel ? 5 : over ? 5.6f : 4.4f, 500, 24), ring = Anim.to(id ^ 1, sel ? 1 : 0, 20);
            dot(cx, cy, r, 0xFF000000 | col);
            if (ring > 0.01f) Gfx.outline(cx - 6.8f, cy - 6.8f, cx + 6.8f, cy + 6.8f, 6.8f, 1, Gfx.alpha(Gfx.TEXT, ring));
            hit(cx - 7, y + 2, cx + 7, y + ROW - 2, () -> {
                set.accept(col & 0xFFFFFF);
                FroschConfig.save();
            });
        }
        return y + ROW + GAP;
    }

    private static void dot(float cx, float cy, float r, int color) {
        Gfx.round(cx - r, cy - r, cx + r, cy + r, r, color);
    }

    // ---------- buttons ----------

    /** Small rounded filter button. Returns the x after it. */
    public static int chip(int x, int y, String label, boolean active, Runnable action) {
        int w = Gfx.width(label) + 16;
        boolean hover = over(x, y, x + w, y + 16);
        long id = Anim.id("chip" + label, x);
        float a = Anim.to(id, active ? 1 : 0, 18), h = Anim.on(id + 1, hover);
        Gfx.pill(x, y, x + w, y + 16, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, h));
        Gfx.accent(x, y, x + w, y + 16, 8, a, 0);
        Gfx.bevel(x, y, x + w, y + 16, 8);
        Gfx.textCentered(label, x + w / 2f, y + 4, Gfx.lerpColor(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, h), Gfx.ON_ACCENT, a));
        hit(x, y, x + w, y + 16, action);
        return x + w + 4;
    }

    public static void button(int x, int y, int w, int h, String label, Runnable action) {
        button(x, y, w, h, null, label, false, action);
    }

    public static void button(int x, int y, int w, int h, Icon icon, String label, Runnable action) {
        button(x, y, w, h, icon, label, false, action);
    }

    /** The one important button of a page. */
    public static void primary(int x, int y, int w, int h, String label, Runnable action) {
        button(x, y, w, h, null, label, true, action);
    }

    public static void primary(int x, int y, int w, int h, Icon icon, String label, Runnable action) {
        button(x, y, w, h, icon, label, true, action);
    }

    private static void button(int x, int y, int w, int h, Icon icon, String label, boolean primary, Runnable action) {
        if (!visible(y, y + h)) return;
        long id = id(label, x, y);
        float a = Anim.on(id, over(x, y, x + w, y + h));
        float press = Anim.spring(id + 1, pressed(x, y, x + w, y + h) ? 1 : 0, 700, 28);
        Gfx.push();
        Gfx.zoom(1 - 0.05f * press, x + w / 2f, y + h / 2f);
        int text;
        if (primary) {
            if (a > 0.01f) Gfx.shadow(x, y + 1, x + w, y + h, 6, 9, Gfx.alpha(Gfx.ACCENT, 0.35f * a));
            Gfx.accent(x, y, x + w, y + h, 6, 1, 0.12f + 0.15f * a);
            Gfx.bevel(x, y, x + w, y + h, 6);
            text = Gfx.ON_ACCENT;
        } else {
            Gfx.round(x, y, x + w, y + h, 6, Gfx.lerpColor(Gfx.theme().button, Gfx.theme().buttonHover, a));
            Gfx.outline(x, y, x + w, y + h, 6, Gfx.theme().edges == Theme.PIXEL ? Gfx.border(a) : Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.alpha(Gfx.ACCENT, 0.6f), a));
            text = Gfx.TEXT;
        }
        // wide letters may need the room of the icon
        boolean icons = icon != null && (w < 34 || Gfx.measure(primary, Gfx.BODY, label) + 19 <= w);
        String l = icon != null && w < 34 ? "" : Gfx.clip(label, w - 6 - (icons ? 13 : 0), primary, Gfx.BODY);
        float tw = Gfx.measure(primary, Gfx.BODY, l), tx = x + (w - tw + (icons ? 13 : 0)) / 2;
        if (icons) icon.draw(l.isEmpty() ? x + w / 2f : tx - 8, y + h / 2f, 9, text);
        Gfx.text(primary, Gfx.BODY, l, tx, y + (h - 8) / 2f, text);
        Gfx.pop();
        hit(x, y, x + w, y + h, action);
    }

    /** A button that is working: shows the progress and ignores clicks. */
    public static void busyButton(int x, int y, int w, int h, String label, double progress) {
        Gfx.round(x, y, x + w, y + h, 6, Gfx.theme().button);
        if (progress >= 0) Gfx.round(x, y, x + Math.max(8, (float) (w * Math.min(1, progress))), y + h, 6, Gfx.alpha(Gfx.ACCENT, 0.5f));
        else spinner(x + 10, y + h / 2f, 4);
        Gfx.textCentered(Gfx.clip(label, w - 26), x + w / 2f, y + (h - 8) / 2f, Gfx.TEXT);
    }

    /** Round button with only an icon. */
    public static void iconButton(float x, float y, float size, Icon icon, String hint, Runnable action) {
        iconButton(x, y, size, icon, Gfx.MUTED, hint, action);
    }

    public static void iconButton(float x, float y, float size, Icon icon, int color, String hint, Runnable action) {
        boolean hover = over(x, y, x + size, y + size);
        long id = id("icon", x, y);
        float a = Anim.on(id, hover), press = Anim.spring(id + 1, pressed(x, y, x + size, y + size) ? 1 : 0, 700, 26);
        if (a > 0.01f) Gfx.round(x, y, x + size, y + size, size / 2, Gfx.alpha(0x26FFFFFF, a));
        icon.draw(x + size / 2, y + size / 2, Math.round(size * 1.24f) / 2f * (1 - 0.15f * press), Gfx.lerpColor(color, icon == Icon.TRASH || icon == Icon.CLOSE ? Gfx.RED : Gfx.TEXT, a));
        if (hint != null) tip(x, y, x + size, y + size, hint);
        hit(x, y, x + size, y + size, action);
    }

    /** Small x that removes something, centered on a point. */
    public static void remove(float cx, float cy, Runnable action) {
        float a = Anim.on(id("remove", cx, cy), over(cx - 7, cy - 7, cx + 7, cy + 7));
        dot(cx, cy, 6, Gfx.alpha(Gfx.RED, 0.2f * a));
        Icon.CLOSE.draw(cx, cy, 7, Gfx.lerpColor(Gfx.DIM, Gfx.RED, a));
        hit(cx - 7, cy - 7, cx + 7, cy + 7, action);
    }

    /** Tile with an item that grows under the mouse. */
    public static void tile(String id, float x, float y, float size, ItemStack stack, boolean selected, Runnable action) {
        long key = Anim.id(id);
        float a = surface(key, x, y, x + size, y + size, 6, selected);
        float grow = Anim.spring(key + 5, a > 0.5f ? 1.18f : 1, 420, 18), s = (size - 8) * grow;
        Gfx.item(stack, x + (size - s) / 2, y + (size - s) / 2, s);
        hit(x, y, x + size, y + size, action);
    }

    // ---------- progress ----------

    public static void progress(float x, float y, float w, double value) {
        Gfx.pill(x, y, x + w, y + 3, Gfx.TRACK);
        if (value > 0) Gfx.accent(x, y, x + Math.max(3, (float) (w * Math.min(1, value))), y + 3, 1.5f, 1, 0);
    }

    /** Turning ring for "please wait". */
    public static void spinner(float cx, float cy, float r) {
        float t = Anim.millis() % 900 / 900f * 360;
        Gfx.arc(cx, cy, r, 1.4f, 0, 360, Gfx.TRACK);
        Gfx.arc(cx, cy, r, 1.4f, t, t + 100, Gfx.ACCENT);
    }
}
