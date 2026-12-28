package de.slyrex.frosch.phone;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;

/** The call on the whole glass: somebody rings, you talk, or you see each other. */
final class CallView extends App {
    private final Picker more = new Picker("All your friends are in the call already.");
    private boolean adding, voices;
    /** Whether the phone lies, null = it lies while a friend shows what they see. */
    private Boolean wide;
    private long moved;
    /** When the call came to the hand of the player. */
    private long talked;

    @Override
    boolean wide() {
        return Calls.active() && Calls.video && !adding && !voices && lies();
    }

    private boolean lies() {
        if (wide != null) return wide;
        List<Calls.Member> all = Calls.others();
        return all.size() == 1 && all.getFirst().there() && all.getFirst().camera == Calls.BACK;
    }

    @Override
    boolean dark() {
        return true;
    }

    @Override
    void draw() {
        if (Calls.ring != null && !Calls.active()) {
            rings(Calls.ring);
            return;
        }
        if (!Calls.active()) {
            adding = voices = false;
            wide = null;
            PhoneScreen.hideCall();
            return;
        }
        // while the player walks, the mouse turns their head
        if (Ui.moved() && !PhoneScreen.walks()) moved = Anim.now();
        if (adding) add();
        else if (voices) voices();
        else if (Calls.video) video();
        else audio();
    }

    @Override
    boolean key(KeyEvent e) {
        if (Calls.ring != null && !Calls.active() && (e.key() == InputConstants.KEY_RETURN || e.key() == InputConstants.KEY_SPACE)) {
            Calls.accept(Calls.ring.video());
            return true;
        }
        if (Calls.active() && e.key() == InputConstants.KEY_M) {
            Calls.mute(Calls.mic());
            return true;
        }
        return false;
    }

    /** True while the player picks friends or volumes, so that they do not walk away from it by accident. */
    boolean busy() {
        return adding || voices;
    }

    // ---------- somebody rings ----------

    private void ground(String id) {
        int c = People.color(id);
        Gfx.round(x1, y1 - PhoneScreen.BAR, x2, y2 + PhoneScreen.FOOT, 14, 14, Gfx.lerpColor(c, 0xFF000000, 0.35f), Gfx.lerpColor(c, 0xFF000000, 0.84f));
        Gfx.glow(cx(), y1 + 70, w() * 0.8f, 90, Gfx.alpha(Gfx.lerpColor(c, 0xFFFFFFFF, 0.3f), 0.35f));
    }

    private void rings(Calls.Ring r) {
        ground(r.from());
        float t = Anim.time(), cy = y1 + 98;
        for (int i = 0; i < 3; i++) {
            float k = (t * 0.6f + i / 3f) % 1;
            Gfx.ellipseLine(cx(), cy, 26 + 34 * k, 26 + 34 * k, 1.4f, Gfx.alpha(0xFFFFFFFF, 0.35f * (1 - k)));
        }
        People.avatar(r.from(), cx(), cy, 26);
        Gfx.centered(true, 13, Gfx.clip(People.name(r.from()), w() - 16, true, 13), cx(), y1 + 22, 0xFFFFFFFF);
        String what = r.inside().size() > 1 ? "Group call with " + (r.inside().size() - 1) + " more" : r.video() ? "FrogTime video call" : "Frog-Phone call";
        Gfx.centered(false, 6.5f, what, cx(), y1 + 39, 0xD0FFFFFF);
        float y = y2 - 38;
        if (r.video()) {
            Kit.round(cx() - 42, y, 15, Icon.HANG_UP, Style.RED, 0xFFFFFFFF, "Decline", Calls::decline);
            Kit.round(cx(), y, 15, Icon.PHONE, 0x50FFFFFF, 0xFFFFFFFF, "Only voice", () -> Calls.accept(false));
            Kit.round(cx() + 42, y, 15, Icon.VIDEO, Style.GREEN, 0xFFFFFFFF, "Accept", () -> Calls.accept(true));
        } else {
            Kit.round(cx() - 36, y, 16, Icon.HANG_UP, Style.RED, 0xFFFFFFFF, "Decline", Calls::decline);
            Kit.round(cx() + 36, y, 16, Icon.PHONE, Style.GREEN, 0xFFFFFFFF, "Accept", () -> Calls.accept(false));
        }
        float my = y - 40;
        boolean over = Ui.over(cx() - 40, my - 8, cx() + 40, my + 8);
        Gfx.pill(cx() - 40, my - 7.5f, cx() + 40, my + 7.5f, over ? 0x50FFFFFF : 0x30FFFFFF);
        Icon.CHAT.draw(cx() - 28, my, 8, 0xFFFFFFFF);
        Gfx.text(false, 6, "Answer with a text", cx() - 20, my - 3, 0xFFFFFFFF);
        Ui.hit(cx() - 40, my - 8, cx() + 40, my + 8, () -> PhoneScreen.sheet("Answer " + People.name(r.from()), replies(r.from())));
    }

    private static List<Kit.Option> replies(String to) {
        List<Kit.Option> out = new ArrayList<>();
        for (String s : new String[]{"Can't talk now. What's up?", "I'll call you back.", "I'm in a fight!", "Give me 5 minutes."}) {
            out.add(new Kit.Option(null, s, () -> {
                Calls.decline();
                Chats.write(Chats.with(to), s, (Chats.Msg) null);
            }));
        }
        return out;
    }

    // ---------- only voices ----------

    private String state() {
        return Calls.connected() ? Time.length(Calls.seconds()) : "Calling" + ".".repeat(1 + (int) (Anim.time() * 2) % 3);
    }

    private void audio() {
        List<Calls.Member> all = Calls.others();
        String first = all.isEmpty() ? People.me() : all.getFirst().id;
        ground(first);
        small();
        Gfx.centered(true, 12, Gfx.clip(Calls.title(), w() - 16, true, 12), cx(), y1 + 20, 0xFFFFFFFF);
        Gfx.centered(false, 6.5f, state(), cx(), y1 + 35, 0xD0FFFFFF);
        problem(y1 + 46);
        float top = y1 + 56, bottom = y2 - 98;
        int n = all.size(), cols = n <= 1 ? 1 : n <= 4 ? 2 : 3, rows = Math.max(1, (n + cols - 1) / cols);
        float cw = w() / cols, ch = (bottom - top) / rows, r = Math.min(30, Math.min(cw * 0.3f, ch * 0.32f));
        for (int i = 0; i < n; i++) {
            Calls.Member m = all.get(i);
            int row = i / cols, inRow = Math.min(cols, n - row * cols);
            float cx = cx() + (i % cols - (inRow - 1) / 2f) * cw, cy = top + ch * (row + 0.5f) - (n > 1 ? 5 : 0);
            face(m, cx, cy, r);
            if (n > 1) Gfx.centered(false, 6, Gfx.clip(People.name(m.id), cw - 6, false, 6), cx, cy + r + 5, 0xE0FFFFFF);
        }
        float y = y2 - 78, gap = 42;
        mute(cx() - gap, y, 15);
        Kit.round(cx(), y, 15, Icon.VIDEO, 0x38FFFFFF, 0xFFFFFFFF, "Video", () -> Calls.camera(Calls.FRONT));
        Kit.round(cx() + gap, y, 15, Icon.USER_PLUS, 0x38FFFFFF, 0xFFFFFFFF, "Add", () -> adding = true);
        y += 40;
        Kit.round(cx() - gap, y, 15, Icon.SPEAKER, 0x38FFFFFF, 0xFFFFFFFF, "Volume", () -> voices = true);
        Kit.round(cx(), y, 15, Icon.HANG_UP, Style.RED, 0xFFFFFFFF, "End", Calls::leave);
        Kit.round(cx() + gap, y, 15, Icon.CHAT, 0x38FFFFFF, 0xFFFFFFFF, "Message", () -> {
            if (all.size() == 1) PhoneScreen.chat(all.getFirst().id);
            else PhoneScreen.app("messages");
        });
    }

    /** The arrow at the top left makes the call small. */
    private void small() {
        Kit.icon(Icon.BACK, x1 + 13, y1 + 8, 12, 0xFFFFFFFF, PhoneScreen::hideCall);
    }

    private void mute(float cx, float cy, float r) {
        boolean on = Calls.mic();
        if (on && Voice.speaks) Gfx.circle(cx, cy, r + 1 + 4 * Math.min(1, Voice.level), 0x4030D158);
        String name = on ? FroschConfig.get().phone.pushToTalk ? "Hold key" : "Mute" : "Muted";
        Kit.round(cx, cy, r, on ? Icon.MIC : Icon.MIC_OFF, on ? 0x38FFFFFF : 0xFFFFFFFF, on ? 0xFFFFFFFF : 0xFF1C1C1E, r > 12 ? name : null, () -> Calls.mute(on));
        Ui.tip(cx - r, cy - r, cx + r, cy + r, on ? "Turn your microphone off (M)" : "Turn your microphone on (M)");
    }

    /** Somebody in the call as a circle; rings show how loud they speak. */
    private void face(Calls.Member m, float cx, float cy, float r) {
        float loud = Anim.to(Anim.id("loud" + m.id), m.there() ? Math.min(1, m.ear.level) : 0, 14);
        if (loud > 0.02f) {
            Gfx.circle(cx, cy, r + 2 + r * 0.34f * loud, Gfx.alpha(0xFFFFFFFF, 0.16f));
            Gfx.circle(cx, cy, r + 1 + r * 0.17f * loud, Gfx.alpha(0xFFFFFFFF, 0.22f));
        }
        float old = Gfx.fade(m.there() ? 1 : 0.55f + 0.2f * (float) Math.sin(Anim.time() * 4));
        People.avatar(m.id, cx, cy, r);
        Gfx.unfade(old);
        if (m.there() && !m.mic) small(Icon.MIC_OFF, cx + r * 0.72f, cy + r * 0.72f);
    }

    private static void small(Icon icon, float cx, float cy) {
        Gfx.circle(cx, cy, 5.5f, 0xE0101216);
        icon.draw(cx, cy, 7, 0xFFFFFFFF);
    }

    /** Says why nothing can be heard. */
    private void problem(float y) {
        String s = Voice.problem.isEmpty() ? Line.on() ? "" : "The connection was lost" : Voice.problem;
        if (!s.isEmpty()) for (String line : Gfx.lines(s, w() - 20, 5.5f)) {
            Gfx.centered(false, 5.5f, line, cx(), y, 0xFFFFD60A);
            y += 7;
        }
    }

    // ---------- video ----------

    private void video() {
        List<Calls.Member> all = Calls.others();
        float a = x1, top = y1 - PhoneScreen.BAR, b = x2, bottom = y2 + PhoneScreen.FOOT;
        Gfx.round(a, top, b, bottom, 14, 0xFF0B0C10);
        boolean lies = w() > y2 - y1;
        int n = Math.max(1, all.size()), cols = lies ? n <= 1 ? 1 : n <= 2 ? 2 : n <= 4 ? 2 : n <= 6 ? 3 : 4 : n <= 2 ? 1 : 2, rows = (n + cols - 1) / cols;
        float cw = (b - a) / cols, ch = (bottom - top) / rows;
        for (int i = 0; i < all.size(); i++) {
            int row = i / cols, inRow = Math.min(cols, n - row * cols);
            float wide = (b - a) / inRow, tx = a + i % cols * wide, ty = top + row * ch;
            tile(all.get(i), tx, ty, tx + wide - (inRow > 1 && i % cols < inRow - 1 ? 1 : 0), ty + ch - (row < rows - 1 ? 1 : 0), n == 1 ? 14 : 2, n > 1);
        }
        float show = Anim.to("callButtons", Anim.now() - moved < 3e9 || !Calls.connected() ? 1 : 0, 10);
        // the own picture in the corner
        if (Calls.camera() != Calls.NO_CAMERA) {
            float mw = lies ? 58 : 40, mh = lies ? 36 : 58, mx = b - mw - 7, my = bottom - mh - 12 - 34 * show;
            Gfx.shadow(mx, my + 1, mx + mw, my + mh + 1, 7, 6, 0x90000000);
            Cam.mine(mx, my, mx + mw, my + mh, 7);
            Gfx.outline(mx, my, mx + mw, my + mh, 7, Voice.speaks ? 0xC030D158 : 0x40FFFFFF);
            Ui.tip(mx, my, mx + mw, my + mh, "Click to turn the camera");
            Ui.hit(mx, my, mx + mw, my + mh, this::flip);
        }
        hint(bottom - 21);
        if (show < 0.02f) return;
        float old = Gfx.fade(show);
        Gfx.round(a, top, b, top + 46, 14, 0, 0x90000000, 0x00000000);
        small();
        Gfx.centered(true, 7.5f, Gfx.clip(Calls.title(), w() - 60, true, 7.5f), cx(), y1 + 2, 0xFFFFFFFF);
        Gfx.centered(false, 6, state(), cx(), y1 + 12, 0xD0FFFFFF);
        problem(y1 + 22);
        Kit.icon(Icon.EXPAND, x2 - 13, y1 + 8, 11, 0xFFFFFFFF, () -> wide = !lies());
        float cy = bottom - 21, gap = lies ? 30 : 26.5f, r = 11.5f;
        Gfx.pill(cx() - 2 * gap - 16, cy - 15.5f, cx() + 2 * gap + 16, cy + 15.5f, 0xA0202228);
        boolean cam = Calls.camera() != Calls.NO_CAMERA;
        Kit.round(cx() - 2 * gap, cy, r, cam ? Icon.VIDEO : Icon.VIDEO_OFF, cam ? 0x38FFFFFF : 0xFFFFFFFF, cam ? 0xFFFFFFFF : 0xFF1C1C1E, null, () -> Calls.camera(cam ? Calls.NO_CAMERA : Calls.FRONT));
        Ui.tip(cx() - 2 * gap - r, cy - r, cx() - 2 * gap + r, cy + r, cam ? "Turn your camera off" : "Turn your camera on");
        mute(cx() - gap, cy, r);
        Kit.round(cx(), cy, r, Icon.REFRESH, cam ? 0x38FFFFFF : 0x18FFFFFF, cam ? 0xFFFFFFFF : 0x70FFFFFF, null, cam ? this::flip : null);
        Ui.tip(cx() - r, cy - r, cx() + r, cy + r, Calls.camera() == Calls.BACK ? "Show yourself" : "Show what you see");
        Kit.round(cx() + gap, cy, r, Icon.USER_PLUS, 0x38FFFFFF, 0xFFFFFFFF, null, () -> adding = true);
        Ui.tip(cx() + gap - r, cy - r, cx() + gap + r, cy + r, "Add friends");
        Kit.round(cx() + 2 * gap, cy, r, Icon.HANG_UP, Style.RED, 0xFFFFFFFF, null, Calls::leave);
        Ui.tip(cx() + 2 * gap - r, cy - r, cx() + 2 * gap + r, cy + r, "End");
        Gfx.unfade(old);
    }

    /** Says in the first seconds how the buttons come back, or that the player can just walk. */
    private void hint(float cy) {
        boolean walks = PhoneScreen.walks();
        if (!Calls.connected()) talked = Anim.now();
        float age = walks ? PhoneScreen.walkedFor() : (Anim.now() - talked) / 1e9f - 0.6f, k = Anim.clamp(Math.min(age * 4, (6 - age) * 2));
        if (k <= 0 || !Calls.connected()) return;
        String key = Phone.key.getTranslatedKeyMessage().getString().toUpperCase(java.util.Locale.ROOT), s = walks ? key + " = back to the buttons" : "Just walk, the call goes on";
        float y = walks ? cy + 6 : cy - 26, size = walks ? 8 : 6, half = Gfx.measure(false, size, s) / 2 + 6, old = Gfx.fade(k);
        Gfx.pill(cx() - half, y - size, cx() + half, y + size, 0xB0101216);
        Gfx.centered(false, size, s, cx(), y - size / 2, 0xFFFFFFFF);
        Gfx.unfade(old);
    }

    private void flip() {
        Calls.camera(Calls.camera() == Calls.FRONT ? Calls.BACK : Calls.FRONT);
    }

    /** One person of a video call: what their camera shows, or their face when it is off. */
    static void tile(Calls.Member m, float a, float top, float b, float bottom, float r, boolean name) {
        boolean film = m.there() && m.films();
        if (!film && m.there() && m.camera == Calls.FRONT && m.selfie.ready()) m.selfie.draw(m.id, a, top, b, bottom, r, Math.min(1, m.ear.level));
        else {
            int c = People.color(m.id);
            Gfx.round(a, top, b, bottom, r, r, Gfx.lerpColor(c, 0xFF000000, 0.6f), Gfx.lerpColor(c, 0xFF000000, 0.86f));
            // the picture gets ready while it is drawn the first time
            if (m.there() && m.camera != Calls.NO_CAMERA) m.film.draw(a, top, b, bottom, r, 0xFFFFFFFF);
            if (!film) {
                float size = Math.min(b - a, bottom - top) * 0.2f;
                float old = Gfx.fade(m.there() ? 1 : 0.55f + 0.2f * (float) Math.sin(Anim.time() * 4));
                People.avatar(m.id, (a + b) / 2, (top + bottom) / 2, size);
                Gfx.unfade(old);
            }
        }
        float loud = Anim.to(Anim.id("tile" + m.id), m.there() && m.ear.level > 0.05f ? 1 : 0, 10);
        if (loud > 0.02f && name) Gfx.outline(a + 1, top + 1, b - 1, bottom - 1, Math.max(3, r - 1), 1.4f, Gfx.alpha(Style.GREEN, loud));
        if (name) {
            String s = Gfx.clip(People.name(m.id), b - a - 24, false, 5.5f);
            Gfx.pill(a + 5, bottom - 14, a + 11 + Gfx.measure(false, 5.5f, s), bottom - 5, 0x90000000);
            Gfx.text(false, 5.5f, s, a + 8, bottom - 12.2f, 0xFFFFFFFF);
        }
        if (m.there() && !m.mic) small(Icon.MIC_OFF, b - 11, name || bottom - top < 90 ? bottom - 10 : top + 44);
    }

    // ---------- add friends, volumes ----------

    private void add() {
        Gfx.round(x1, y1 - PhoneScreen.BAR, x2, y2 + PhoneScreen.FOOT, 14, Style.BACK);
        float y = Kit.bar(y1, "Call", () -> adding = false, "Add friends");
        List<String> from = Chats.friends();
        for (Calls.Member m : Calls.members()) from.remove(m.id);
        more.draw(x1, y, x2, y2, from, Math.max(1, 7 - Calls.members().size()), "Call", ids -> {
            Calls.invite(ids);
            more.clear();
            adding = false;
        });
    }

    private void voices() {
        Gfx.round(x1, y1 - PhoneScreen.BAR, x2, y2 + PhoneScreen.FOOT, 14, Style.BACK);
        float y = Kit.bar(y1, "Call", () -> voices = false, "Volume") + 8;
        y = SettingsApp.sound(y);
        List<Calls.Member> all = Calls.others();
        if (all.isEmpty()) return;
        y = Kit.heading("Everybody alone", y);
        Kit.Group g = new Kit.Group("voices", y);
        for (Calls.Member m : all) g.slider(null, People.name(m.id), Math.round(m.ear.loudness * 100), 0, 200, "%", v -> loudness(m, v));
        g.end();
    }

    private static void loudness(Calls.Member m, int percent) {
        m.ear.loudness = percent / 100f;
        if (percent == 100) FroschConfig.get().phone.loudness.remove(m.id);
        else FroschConfig.get().phone.loudness.put(m.id, percent);
    }
}
