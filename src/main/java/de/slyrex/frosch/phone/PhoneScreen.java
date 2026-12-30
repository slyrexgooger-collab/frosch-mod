package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.SecretLook;
import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.feature.Timers;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Coin;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.OwnScreen;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.List;

/** The Frog-Phone in the hand of the player: the case, the lock screen, the home screen, and the app or the call that is open. The game goes on behind it. */
public final class PhoneScreen extends OwnScreen {
    /** The bar with the clock at the top, and the room for the line at the bottom. */
    static final float BAR = 19, FOOT = 9;
    /** The glass, standing and lying, in units of the phone. */
    private static final float TALL_W = 144, TALL_H = 308, WIDE_W = 316, WIDE_H = 176, EDGE = 6, ROUND = 14;
    private static final int LOCK = 0, HOME = 1, APP = 2, NONE = 0, CONTROL = 1, NOTICES = 2;
    /** The phone locks itself after this time in the pocket. */
    private static final long LOCKS = 120_000;

    private static int place = LOCK, drawer = NONE;
    private static String app = "";
    private static long pocketed;
    /** True while the call fills the glass, and not only the island. */
    private static boolean callOpen;
    private static final CallView CALL = new CallView();
    /** The phone that was just put away and still slides down. */
    private static PhoneScreen leaving;
    private static long leftAt;
    /** The phone that stays on the screen, smaller, while the player walks around. */
    private static PhoneScreen walker;
    /** How big it is then, standing and lying. */
    private static final float WALK_TALL = 0.64f, WALK_WIDE = 0.44f;

    /** The sheet from below with a few choices. */
    private static String sheetTitle = "";
    private static List<Kit.Option> sheet;

    private final BuddyView buddy = new BuddyView();
    private final long opened = Anim.now();
    /** True if the player had it on the screen while walking, and when they began to walk with it, 0 = not at all. */
    private final boolean walked = walker != null;
    private long walks;
    /** They took it along because of a call, so it goes into the pocket when the call is over. */
    private boolean forCall;
    /** The glass in units of the phone. */
    private float x1, y1, x2, y2;
    /** 0 = stands, 1 = lies. */
    private float turn;
    private float pull;
    private boolean lineHeld;

    private PhoneScreen() {
        super("Frog-Phone");
        leaving = walker = null;
        if (!walked && System.currentTimeMillis() - pocketed > LOCKS && !Calls.active()) lock();
        drawer = NONE;
        sheet = null;
        if (place == APP) Apps.get(app).opened();
    }

    // ---------- from outside ----------

    static PhoneScreen now() {
        return Minecraft.getInstance().gui.screen() instanceof PhoneScreen p ? p : null;
    }

    public static void open() {
        if (now() == null) Minecraft.getInstance().gui.setScreen(new PhoneScreen());
        if (Calls.ring != null || Calls.active()) callOpen = true;
    }

    /** Opens the phone in an app. */
    static void app(String id) {
        if (now() == null) Minecraft.getInstance().gui.setScreen(new PhoneScreen());
        drawer = NONE;
        callOpen = false;
        if (place == APP && app.equals(id)) return;
        if (place == APP) Apps.get(app).closed();
        app = id;
        place = APP;
        Ui.focus(null);
        Apps.get(id).opened();
        Phone.clear(id, null);
    }

    static void chat(String id) {
        app("messages");
        MessagesApp.show(id);
    }

    static void person(String id) {
        app("friends");
        FriendsApp.show(id);
    }

    static void home() {
        if (place == APP) Apps.get(app).closed();
        place = HOME;
        drawer = NONE;
        sheet = null;
        Ui.focus(null);
    }

    static void lock() {
        if (place == APP) Apps.get(app).closed();
        place = LOCK;
        drawer = NONE;
        sheet = null;
    }

    static void showCall() {
        callOpen = true;
        drawer = NONE;
    }

    /** Somebody calls. In an app only a banner comes, otherwise the call fills the glass. */
    static void rings() {
        if (now() != null && place != APP) showCall();
    }

    static void hideCall() {
        callOpen = false;
        if (place == LOCK) place = HOME;
    }

    static void sheet(String title, List<Kit.Option> options) {
        sheetTitle = title;
        sheet = options;
        Ui.focus(null);
    }

    /** True while the player looks at this app. */
    static boolean front(String id) {
        return now() != null && place == APP && !callOpen && drawer == NONE && app.equals(id);
    }

    /** The app that is open, or the phone itself. */
    static String front() {
        return now() != null && place == APP && !callOpen ? app : "phone";
    }

    static boolean looksAt(Chats.Chat c) {
        return front("messages") && MessagesApp.shows(c);
    }

    static boolean showsCall() {
        return callOpen && (now() != null || walks());
    }

    /** True while the phone stays on the screen and the player walks around. In other screens the small picture on the HUD takes over. */
    static boolean walks() {
        return walker != null && Minecraft.getInstance().gui.screen() == null;
    }

    /** Seconds since the player walks around with it. */
    static float walkedFor() {
        return walks() ? (Anim.now() - walker.walks) / 1e9f : 99;
    }

    // ---------- frame ----------

    private boolean wide() {
        return callOpen ? CALL.wide() : place == APP && drawer == NONE && Apps.get(app).wide();
    }

    private static float tallUnit(float w, float h) {
        return Math.min(h * Math.max(40, Math.min(100, Phone.settings().size)) / 100f / (TALL_H + 2 * EDGE), w * 0.9f / (TALL_W + 2 * EDGE));
    }

    private static float wideUnit(float w, float h) {
        return Math.min(Math.min(w * 0.94f / (WIDE_W + 2 * EDGE), h * 0.86f / (WIDE_H + 2 * EDGE)), tallUnit(w, h) * 1.5f);
    }

    @Override
    protected float unitNow() {
        return wide() ? wideUnit(width, height) : tallUnit(width, height);
    }

    @Override
    protected boolean light() {
        return Phone.settings().light;
    }

    @Override
    protected int accent() {
        return Style.tint();
    }

    /** HUD hook: the phone while the player walks around, and what was just put into the pocket. */
    static void after(GuiGraphicsExtractor graphics) {
        if (walker != null && walker.forCall && !(callOpen && Calls.active())) {
            leaving = walker;
            leftAt = Anim.now();
            walker = null;
        }
        if (leaving != null && (!FroschConfig.get().uiAnimations || Anim.now() - leftAt > 3.2e8f)) leaving = null;
        PhoneScreen p = walker != null ? walker : leaving;
        if (p == null) return;
        // it is not the open screen, so nobody tells it when the window gets another size
        p.width = graphics.guiWidth();
        p.height = graphics.guiHeight();
        boolean only = Ui.onlyPicture(true);
        p.draw(graphics);
        Ui.onlyPicture(only);
    }

    /** 0 = in the hand of the player, 1 = small, because they walk around. */
    private float walk() {
        if (!walked && walks == 0) return 0;
        float t = FroschConfig.get().uiAnimations ? Anim.inOut(Math.min(1, (Anim.now() - (walks == 0 ? opened : walks)) / 2.2e8f)) : 1;
        return walks == 0 ? 1 - t : t;
    }

    /** Whether this key moves the player. Then they do not want to click, but to go on playing. */
    private boolean moves(KeyEvent e) {
        var o = minecraft.options;
        for (var k : List.of(o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump)) if (k.matches(e)) return true;
        // in an app these two belong to what is typed there
        return callOpen && (o.keyShift.matches(e) || o.keySprint.matches(e));
    }

    /** The player walks on with the phone in the hand, or without it. */
    private void go(boolean keep) {
        if (keep) {
            walks = Anim.now();
            walker = this;
            forCall = callOpen;
        }
        onClose();
    }

    @Override
    public void removed() {
        super.removed();
        Calls.heldInPhone = false;
        Voice.endTrial();
        pocketed = System.currentTimeMillis();
        if (walker != this) {
            leaving = this;
            leftAt = Anim.now();
        }
        if (place == APP) Apps.get(app).closed();
        Store.write(false);
        FroschConfig.save();
    }

    @Override
    protected void paint(GuiGraphicsExtractor graphics) {
        Style.apply();
        PhoneSettings s = Phone.settings();
        boolean wide = wide();
        turn = Anim.to("phoneTurn", wide ? 1 : 0, 13);
        float tu = tallUnit(width, height), wu = wideUnit(width, height);
        float ow = Anim.lerp((TALL_W + 2 * EDGE) * tu, (WIDE_W + 2 * EDGE) * wu, turn) / unit, oh = Anim.lerp((TALL_H + 2 * EDGE) * tu, (WIDE_H + 2 * EDGE) * wu, turn) / unit;
        // it comes up from the pocket
        float walk = walk(), up = leaving == this ? 1 - ease(Math.min(1, (Anim.now() - leftAt) / 3.2e8f)) : FroschConfig.get().uiAnimations && !walked && walk == 0 ? Anim.back(Math.min(1, (Anim.now() - opened) / 4e8f)) : 1;
        float room = Math.max(8, (vw - ow) * 0.03f), left = s.side == 1 ? (vw - ow) / 2 : s.side == 2 ? room : vw - ow - room;
        // a photo shows what is in the middle, and the player on a selfie stands there
        left = Anim.lerp(left, (vw - ow) / 2, Anim.to("phoneMiddle", front("camera") ? 1 : 0, 11));
        // nothing may be in the middle while the player walks
        if (s.side == 1) left = Anim.lerp(left, vw - ow - room, walk);
        float top = (vh - oh) / 2 + (1 - up) * (vh / 2f + oh / 2 + 30);
        x1 = left + EDGE;
        y1 = top + EDGE;
        x2 = left + ow - EDGE;
        y2 = top + oh - EDGE;
        boolean still = Math.abs(turn - (wide ? 1 : 0)) < 0.03f;
        App now = place == APP ? Apps.get(app) : null;
        float openApp = appear("phoneApp", place == APP), openCall = appear("phoneCall", callOpen);
        boolean clear = now != null && now.clear() && openApp > 0.98f && openCall < 0.02f && still;

        Gfx.push();
        if (walk > 0) Gfx.zoom(Anim.lerp(1, wide ? WALK_WIDE : WALK_TALL, walk), s.side == 2 ? left : left + ow, top + oh);
        // a small swing while it turns
        if (!still) Gfx.turn((wide ? 1 : -1) * 6 * (float) Math.sin(Math.PI * turn), (x1 + x2) / 2, (y1 + y2) / 2);
        Case.back(s, left, top, left + ow, top + oh, clear, buddy);
        if (!clear) Gfx.round(x1 - 1, y1 - 1, x2 + 1, y2 + 1, ROUND, 0xFF000000);
        if (still) {
            Kit.x1 = x1;
            Kit.x2 = x2;
            boolean only = Ui.onlyPicture(Ui.onlyPicture() || walk > 0.02f);
            Ui.clip(x1, y1, x2, y2);
            content(now, openApp, openCall);
            if (!callOpen) hint();
            Ui.unclip();
            Ui.onlyPicture(only);
        }
        Case.front(s, left, top, left + ow, top + oh, x1, y1, x2, y2, ROUND, EDGE);
        Gfx.pop();
        SecretLook.party(0, 0, vw, vh);
    }

    /** Says in the first seconds how the phone gets big again. */
    private void hint() {
        float age = walkedFor(), k = Anim.clamp(Math.min(age * 4, (5 - age) * 2));
        if (k <= 0) return;
        String s = Phone.key.getTranslatedKeyMessage().getString().toUpperCase(java.util.Locale.ROOT) + " = big again";
        float half = Gfx.measure(false, 8, s) / 2 + 7, cx = (x1 + x2) / 2, y = y2 - 60, old = Gfx.fade(k);
        Gfx.pill(cx - half, y - 8, cx + half, y + 8, 0xD0101216);
        Gfx.centered(false, 8, s, cx, y - 4, 0xFFFFFFFF);
        Gfx.unfade(old);
    }

    private static float ease(float t) {
        return t * t;
    }

    /** 0 to 1 while something opens, quick at first and soft at the end. */
    private static float appear(String id, boolean on) {
        float v = Anim.to(Anim.id(id), on ? 1 : 0, 15);
        return v > 0.995f ? 1 : v < 0.005f ? 0 : v;
    }

    private void content(App now, float openApp, float openCall) {
        boolean only = Ui.onlyPicture(), covered = openCall > 0.98f, over = drawer != NONE || sheet != null || callOpen;
        PhoneSettings s = Phone.settings();
        float unlock = appear("phoneUnlock", place != LOCK);
        App last = now != null ? now : openApp > 0 && !app.isEmpty() ? Apps.get(app) : null;
        if (!covered && openApp < 1) {
            Wallpaper.draw(s.wallpaper, x1, y1, x2, y2, ROUND);
            if (place != LOCK || unlock > 0) {
                // the names of the apps have to be readable on every picture
                Gfx.round(x1, y1, x2, y2, ROUND, Gfx.alpha(0x38000000, unlock));
                Ui.onlyPicture(only || over || place != HOME || openApp > 0.02f);
                float old = Gfx.fade(unlock);
                Gfx.push();
                // the icons come closer when an app closes
                float k = (0.86f + 0.14f * unlock) * (1 + 0.12f * openApp);
                Gfx.zoom(k, (x1 + x2) / 2, (y1 + y2) / 2);
                HomeView.draw(x1, y1, x2, y2);
                Gfx.pop();
                Gfx.unfade(old);
            }
            if (unlock < 1) {
                Ui.onlyPicture(only || over || place != LOCK);
                float old = Gfx.fade(1 - unlock);
                Gfx.push();
                Gfx.move(0, -unlock * 70);
                LockView.draw(x1, y1, x2, y2);
                Gfx.pop();
                Gfx.unfade(old);
            }
            Ui.onlyPicture(only);
        }
        if (last != null && openApp > 0 && !covered) app(last, openApp, only || over || place != APP);
        Ui.onlyPicture(only);
        if (openCall > 0) call(openCall, only || !callOpen || drawer != NONE || sheet != null);
        Ui.onlyPicture(only);
        drawers(only);
        Ui.onlyPicture(only);
        sheet();
        boolean light = drawer == NONE && !(callOpen && openCall > 0.5f) && place == APP && openApp > 0.6f && !last.dark();
        status(light ? 0xFF000000 : 0xFFFFFFFF);
        line(light ? 0xFF000000 : 0xFFFFFFFF);
        // while the player walks, the news come at the top of the screen
        if (walks == 0) PhoneHud.inPhone(x1, y1, x2);
    }

    /** The app grows out of its icon. */
    private void app(App a, float k, boolean picture) {
        a.x1 = x1;
        a.x2 = x2;
        a.y1 = y1 + BAR;
        a.y2 = y2 - FOOT;
        float shrink = Anim.clamp(pull / 160);
        if (k >= 1 && shrink <= 0) {
            if (!a.clear()) Gfx.round(x1, y1, x2, y2, ROUND, Style.BACK);
            Ui.onlyPicture(picture);
            a.draw();
            return;
        }
        float[] from = HomeView.icon(app, x1, y1, x2, y2);
        float b1 = Anim.lerp(from[0], x1, k), b2 = Anim.lerp(from[1], y1, k), b3 = Anim.lerp(from[2], x2, k), b4 = Anim.lerp(from[3], y2, k);
        if (shrink > 0) {
            float w = (b3 - b1) * 0.32f * shrink, up = 60 * shrink;
            b1 += w / 2;
            b3 -= w / 2;
            b2 += (b4 - b2) * 0.32f * shrink - up / 2;
            b4 -= up;
        }
        float r = Anim.lerp(6, ROUND, k), z = (b3 - b1) / (x2 - x1), old = Gfx.fade(Anim.clamp(k * 1.6f));
        Gfx.round(b1, b2, b3, b4, r, Style.BACK);
        Ui.onlyPicture(true);
        Ui.clip(b1, b2, b3, b4);
        float inner = Gfx.fade(Anim.clamp(k * 2 - 0.7f));
        Gfx.push();
        Gfx.move(b1 - x1 * z, b2 - y1 * z);
        Gfx.zoom(z, 0, 0);
        a.draw();
        Gfx.pop();
        Gfx.unfade(inner);
        if (k < 0.7f) {
            float icon = Gfx.fade(1 - k / 0.7f);
            AppIcon.draw(app, (b1 + b3) / 2, b2 + (b3 - b1) / 2, b3 - b1);
            Gfx.unfade(icon);
        }
        Ui.unclip();
        Gfx.unfade(old);
    }

    /** The call grows out of the island. */
    private void call(float k, boolean picture) {
        CALL.x1 = x1;
        CALL.x2 = x2;
        CALL.y1 = y1 + BAR;
        CALL.y2 = y2 - FOOT;
        float cx = (x1 + x2) / 2, b1 = Anim.lerp(cx - 30, x1, k), b2 = Anim.lerp(y1 + 4, y1, k), b3 = Anim.lerp(cx + 30, x2, k), b4 = Anim.lerp(y1 + 15, y2, k);
        Gfx.round(b1, b2, b3, b4, Anim.lerp(6, ROUND, k), 0xFF101216);
        Ui.onlyPicture(picture || k < 0.98f);
        if (k > 0.35f) {
            Ui.clip(b1, b2, b3, b4);
            float old = Gfx.fade(Anim.clamp((k - 0.35f) / 0.5f));
            CALL.draw();
            Gfx.unfade(old);
            Ui.unclip();
        }
    }

    // ---------- the top and the bottom ----------

    private void status(int color) {
        float y = y1 + 6.5f;
        Gfx.text(true, 6.3f, Time.clock(), x1 + 13, y, color);
        float x = x2 - 12;
        // the battery is the health of the player
        float full = Phone.battery();
        int fill = full <= 0.2f ? Style.RED : full <= 0.4f ? Style.YELLOW : color;
        Gfx.pill(x - 13.5f, y + 0.4f, x, y + 6.6f, Gfx.alpha(color, 0.35f));
        Gfx.pill(x - 13.5f, y + 0.4f, x - 13.5f + Math.max(6.2f, 13.5f * full), y + 6.6f, fill);
        Gfx.round(x + 0.7f, y + 2.3f, x + 1.9f, y + 4.7f, 0.6f, Gfx.alpha(color, 0.5f));
        String percent = String.valueOf(Math.round(full * 100));
        Gfx.centered(true, 4.6f, percent, x - 6.75f, y + 1.2f, Style.on(fill));
        x -= 18;
        if (!Phone.settings().online) {
            Icon.PLANE.draw(x - 3, y + 3.5f, 8, color);
        } else {
            boolean on = Line.on();
            int bars = on ? 4 : Line.state() == Line.State.CONNECTS ? 1 + (int) (Anim.time() * 3) % 4 : 0;
            for (int i = 0; i < 4; i++) {
                float h = 1.8f + 1.4f * i, bx = x - 8.5f + i * 2.3f;
                Gfx.round(bx, y + 6.6f - h, bx + 1.6f, y + 6.6f, 0.4f, i < bars ? color : Gfx.alpha(color, 0.3f));
            }
        }
        if (Phone.settings().quiet) Icon.MOON.draw(x1 + 13 + Gfx.measure(true, 6.3f, Time.clock()) + 5.5f, y + 3.4f, 6.5f, color);
        // left: what is new; right: the switches
        Ui.hit(x1, y1, x1 + (x2 - x1) * 0.3f, y1 + BAR - 1, () -> drawer = drawer == NOTICES ? NONE : NOTICES);
        Ui.hit(x2 - (x2 - x1) * 0.3f, y1, x2, y1 + BAR - 1, () -> drawer = drawer == CONTROL ? NONE : CONTROL);
        island();
    }

    /** The black pill at the top: shows a call, a timer or music while the player does something else. */
    private void island() {
        float cx = (x1 + x2) / 2, y = y1 + 4;
        Icon icon = null;
        int color = Style.GREEN;
        String text = "";
        Runnable click = null;
        if (Calls.active() && !callOpen) {
            icon = Calls.video ? Icon.VIDEO : Icon.PHONE;
            text = Calls.connected() ? Time.length(Calls.seconds()) : "Calling";
            click = PhoneScreen::showCall;
        } else if (Calls.ring == null && !callOpen) {
            FroschConfig.Timer next = null;
            for (FroschConfig.Timer t : FroschConfig.get().timers) if (Timers.started(t) && t.left == 0 && (next == null || t.endsAt < next.endsAt)) next = t;
            String song = MusicApp.playing();
            if (next != null) {
                icon = Icon.CLOCK;
                color = Style.ORANGE;
                text = Timers.format(Timers.left(next));
                click = () -> app("clock");
            } else if (song != null) {
                icon = Icon.MUSIC;
                color = Style.PINK;
                text = song;
                click = () -> app("music");
            }
        }
        boolean camera = Calls.active() && Calls.camera() != Calls.NO_CAMERA, mic = Calls.active() && Calls.mic() || Voice.trial() == 1;
        float tw = icon == null ? 0 : Math.min(38, Gfx.measure(true, 5.5f, text)), want = icon == null ? 36 : 36 + 13 + tw;
        float w = Anim.spring("island", want) / 2, h = 11;
        Gfx.pill(cx - w, y, cx + w, y + h, 0xFF000000);
        if (icon != null) {
            float old = Gfx.fade(Anim.clamp(1 - Math.abs(w * 2 - want) / 14));
            icon.draw(cx - w + 7, y + h / 2, 7, color);
            Gfx.text(true, 5.5f, Gfx.clip(text, 38, true, 5.5f), cx + w - 6 - tw, y + 2.8f, color);
            Gfx.unfade(old);
            Ui.hit(cx - w, y, cx + w, y + h, click);
        }
        // like on a real phone: a small light shows that the microphone or the camera is on
        if (camera || mic) Gfx.circle(cx + (icon == null ? w - 6 : 0), y + h / 2, 1.5f, camera ? Style.GREEN : Style.ORANGE);
        else Gfx.circle(cx + (icon == null ? w - 6 : 0), y + h / 2, 1.8f, 0xFF10131E);
    }

    /** The line at the bottom: a click or a pull goes to the home screen. */
    private void line(int color) {
        float cx = (x1 + x2) / 2, w = (x2 - x1) * 0.17f, y = y2 - 4.4f;
        boolean over = Ui.over(cx - w - 14, y2 - 10, cx + w + 14, y2 + EDGE);
        if (place == HOME && drawer == NONE && !callOpen) return;
        Gfx.pill(cx - w, y - 0.9f, cx + w, y + 0.9f, Gfx.alpha(color, over || lineHeld ? 1 : 0.75f));
        if (lineHeld && !Ui.dragging()) {
            lineHeld = false;
            boolean go = pull < 3 || pull > 26;
            pull = 0;
            if (go) up();
        }
        float from = y2;
        Ui.hitDrag(cx - w - 14, y2 - 10, cx + w + 14, y2 + EDGE, (mx, my) -> {
            lineHeld = true;
            pull = Math.max(0, from - my - 10);
        });
    }

    private void up() {
        if (sheet != null) sheet = null;
        else if (drawer != NONE) drawer = NONE;
        else if (callOpen) hideCall();
        else home();
    }

    // ---------- what comes from the edges ----------

    private void drawers(boolean only) {
        float k = Anim.to("phoneDrawer", drawer != NONE ? 1 : 0, 16);
        if (k < 0.01f) return;
        Gfx.round(x1, y1, x2, y2, ROUND, Gfx.alpha(0xFF14171F, 0.95f * k));
        Ui.onlyPicture(only || drawer == NONE || sheet != null);
        Ui.hitSilent(x1, y1, x2, y2, () -> drawer = NONE);
        float old = Gfx.fade(k);
        Gfx.push();
        Gfx.move(0, -14 * (1 - k));
        if (drawer == NOTICES || drawer == NONE && LockView.notices) LockView.drawer(x1, y1, x2, y2);
        else ControlView.draw(x1, y1, x2, y2);
        Gfx.pop();
        Gfx.unfade(old);
        if (drawer != NONE) LockView.notices = drawer == NOTICES;
    }

    static void closeDrawer() {
        drawer = NONE;
    }

    private void sheet() {
        float k = Anim.to("phoneSheet", sheet != null ? 1 : 0, 18);
        if (k < 0.01f && sheet == null) return;
        List<Kit.Option> all = sheet == null ? List.of() : sheet;
        Gfx.round(x1, y1, x2, y2, ROUND, Gfx.alpha(0xFF000000, 0.45f * k));
        if (sheet == null) return;
        Ui.hitSilent(x1, y1, x2, y2, () -> sheet = null);
        float w = Math.min(x2 - x1 - 12, 150), a = (x1 + x2) / 2 - w / 2, b = a + w, row = 20;
        List<String> title = sheetTitle.isEmpty() ? List.of() : Gfx.lines(sheetTitle, w - 16, Kit.SUB);
        float top = title.isEmpty() ? 0 : 7 + 8 * title.size(), h = all.size() * row + top, y = y2 - FOOT - 26 - h + (1 - k) * (h + 60);
        Gfx.round(a, y, b, y + h, 9, Style.light ? 0xFFF7F7F9 : 0xFF2A2A2D);
        for (int i = 0; i < title.size(); i++) Gfx.centered(false, Kit.SUB, title.get(i), (a + b) / 2, y + 5 + 8 * i, Style.MUTED);
        y += top;
        for (Kit.Option o : all) {
            Gfx.fill(a, y, b, y + Gfx.pixel(), Style.light ? 0xFFE0E0E4 : 0xFF3C3C40);
            boolean over = Ui.over(a, y, b, y + row);
            if (over) Gfx.fill(a + 2, y + 1, b - 2, y + row - 1, Gfx.alpha(Style.PRESSED, 0.5f));
            int c = o.color() == 0 ? Style.TINT : o.color();
            if (o.icon() != null) o.icon().draw(b - 14, y + row / 2, 10, c);
            Kit.text(Gfx.clip(o.label(), w - 34, false, Kit.TEXT), a + 10, y + 6.3f, c);
            Ui.hit(a, y, b, y + row, () -> {
                sheet = null;
                o.action().run();
            });
            y += row;
        }
        Kit.button(a, y + 5, b, y + 23, "Cancel", Style.light ? 0xFFFFFFFF : 0xFF38383C, Style.TINT, () -> sheet = null);
    }

    // ---------- keys ----------

    @Override
    protected boolean back() {
        if (sheet != null) {
            sheet = null;
            return true;
        }
        if (drawer != NONE) {
            drawer = NONE;
            return true;
        }
        if (callOpen) {
            // Escape never hangs up, it only makes the call small
            if (Calls.ring != null && !Calls.active()) return false;
            hideCall();
            return true;
        }
        if (place != APP) return false;
        if (!Apps.get(app).back()) home();
        return true;
    }

    @Override
    protected boolean key(KeyEvent e) {
        if (Phone.key.matches(e) && !(place == APP && Apps.get(app).wantsKeys())) {
            onClose();
            return true;
        }
        if (Calls.active() && Calls.talkKey.matches(e)) return Calls.heldInPhone = true;
        if (callOpen) {
            if (CALL.key(e)) return true;
            if (!Calls.active() || CALL.busy() || !moves(e)) return false;
            go(Calls.video || Phone.settings().walk);
            return true;
        }
        if (drawer != NONE || sheet != null) return false;
        if (place == APP && (Apps.get(app).key(e) || Apps.get(app).wantsKeys())) return true;
        if (place == LOCK && (e.key() == InputConstants.KEY_SPACE || e.key() == InputConstants.KEY_RETURN)) {
            home();
            return true;
        }
        if (!Phone.settings().walk || minecraft.level == null || !moves(e)) return false;
        go(true);
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent e) {
        if (Calls.talkKey.matches(e)) Calls.heldInPhone = false;
        return super.keyReleased(e);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        // the third button and the ones at the side can be the key for talking too
        if (e.button() > 1 && Calls.active() && Calls.talkKey.matchesMouse(e)) return Calls.heldInPhone = true;
        return super.mouseClicked(e, twice);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (Calls.talkKey.matchesMouse(e)) Calls.heldInPhone = false;
        return super.mouseReleased(e);
    }

    @Override
    protected boolean letters() {
        return place == APP && !callOpen;
    }

    @Override
    protected boolean letter(int codepoint) {
        return place == APP && !callOpen && Apps.get(app).letter(codepoint);
    }

    @Override
    protected boolean wheel(float x, float y, double amount) {
        if (super.wheel(x, y, amount)) return true;
        return place == HOME && drawer == NONE && !callOpen && HomeView.turn(amount < 0 ? 1 : -1);
    }

    /** A box of the phone in pixels of the screen. */
    float[] pixels(float a, float b, float c, float d) {
        float k = unit * (float) minecraft.getWindow().getGuiScale();
        return new float[]{a * k, b * k, c * k, d * k};
    }

    float[] iconAt(String id) {
        return HomeView.icon(id, x1, y1, x2, y2);
    }

    /** The own buddy sits on top of the phone, when the player has one and nothing else is there. */
    static boolean hasBuddy() {
        PhoneSettings s = Phone.settings();
        return s.buddyOnTop && BuddyCare.pal() != null && Case.cover(s) < Style.COINS;
    }
}
