package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** What the phone shows while it is in the pocket: news and calls at the top of the screen. */
public final class PhoneHud {
    private static final float WIDTH = 150, STAYS = 4.5f;

    private static Phone.Notice shown;
    private static long came;
    /** When the video of a call was drawn on the HUD the last time. */
    private static long filmed;

    private PhoneHud() {
    }

    static void banner(Phone.Notice n) {
        shown = n;
        came = Anim.now();
    }

    /** The player looks at it now. */
    static void clear(String app, String person) {
        if (shown != null && shown.app.equals(app) && (person == null || shown.person.equals(person))) shown = null;
    }

    /** Somebody calls, and the player wants to know it. */
    private static boolean rings() {
        return Calls.ring != null && !FroschConfig.get().phone.quiet;
    }

    static boolean showsVideo() {
        return Anim.now() - filmed < 1e9;
    }

    // ---------- for the part of the HUD ----------

    public static boolean calls() {
        // not twice: the phone itself may show it
        return Calls.active() && !PhoneScreen.showsCall();
    }

    public static boolean mic() {
        return Calls.mic() && Voice.problem.isEmpty();
    }

    public static String who() {
        return Calls.title();
    }

    public static String time() {
        return Calls.connected() ? Time.length(Calls.seconds()) : "calls…";
    }

    /** True if somebody shows something and the player wants to see it while playing. */
    public static boolean shows() {
        if (!calls() || !Calls.video || !FroschConfig.get().phone.callPicture) return false;
        for (Calls.Member m : Calls.members()) if (m.there() && m.camera != Calls.NO_CAMERA) return true;
        return false;
    }

    private static String talker = "";
    private static long talked;

    /** The picture of the one who talks. It does not jump between people more than every two seconds. */
    public static void film(float x1, float y1, float x2, float y2, float r) {
        Calls.Member now = null, loud = null;
        for (Calls.Member m : Calls.others()) {
            if (!m.there()) continue;
            if (m.id.equals(talker)) now = m;
            if (loud == null || m.ear.level > loud.ear.level + 0.02f || loud.camera == Calls.NO_CAMERA && m.camera != Calls.NO_CAMERA) loud = m;
        }
        if (loud == null) return;
        if (now == null || loud != now && Anim.now() - talked > 2e9 && loud.camera != Calls.NO_CAMERA) {
            now = loud;
            talker = loud.id;
            talked = Anim.now();
        }
        filmed = Anim.now();
        CallView.tile(now, x1, y1, x2, y2, r, false);
    }

    /** HUD hook while no screen is open. */
    public static void renderHud(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (Minecraft.getInstance().gui.screen() != null) return;
        PhoneScreen.after(g);
        render(g);
    }

    /** The same on top of other screens. */
    public static void render(GuiGraphicsExtractor g) {
        Tone.tick();
        if (PhoneScreen.now() != null || !FroschConfig.get().phone.started && shown == null) return;
        boolean rings = rings();
        if (!rings && shown == null) return;
        float k = Math.max(1, Math.min(1.5f, g.guiHeight() / 270f));
        Object old = Gfx.dress(false, Style.tint());
        g.pose().pushMatrix();
        g.pose().scale(k, k);
        Gfx.beginPlain(g, k);
        Style.apply();
        float cx = g.guiWidth() / k / 2;
        if (rings) ring(cx - WIDTH / 2, 6, cx + WIDTH / 2, false);
        else news(cx - WIDTH / 2, 6, cx + WIDTH / 2, false);
        Gfx.end();
        g.pose().popMatrix();
        Gfx.undress(old);
    }

    /** The same inside of the phone, below its clock. */
    static void inPhone(float x1, float y1, float x2) {
        Tone.tick();
        float mid = (x1 + x2) / 2, w = Math.min(WIDTH, x2 - x1 - 8) / 2;
        if (rings() && !PhoneScreen.showsCall()) ring(mid - w, y1 + 18, mid + w, true);
        else news(mid - w, y1 + 18, mid + w, true);
    }

    private static void news(float a, float y, float b, boolean click) {
        Phone.Notice n = shown;
        if (n == null) return;
        float age = (Anim.now() - came) / 1e9f, in = Anim.back(Anim.clamp(age / 0.35f)), out = Anim.inOut(Anim.clamp((age - STAYS) / 0.3f));
        if (age > STAYS + 0.3f) {
            shown = null;
            return;
        }
        var lines = Gfx.lines(n.text, b - a - 34, Kit.SUB);
        int count = Math.min(2, lines.size());
        float h = n.text.isEmpty() ? 20 : 17 + 8 * count, at = y - (1 - in + out) * (h + 34);
        float old = Gfx.fade(1 - out);
        box(a, at, b, at + h);
        AppIcon.draw(n.app.isEmpty() ? "phone" : n.app, a + 14, at + h / 2, 17);
        Gfx.text(true, 6.8f, Gfx.clip(n.title, b - a - 34, true, 6.8f), a + 27, at + (n.text.isEmpty() ? 6.5f : 5), 0xFFFFFFFF);
        for (int i = 0; i < count; i++) Gfx.text(false, Kit.SUB, i == count - 1 && lines.size() > count ? lines.get(i) + "…" : lines.get(i), a + 27, at + 14.5f + 8 * i, 0xDCFFFFFF);
        Gfx.unfade(old);
        if (click) Ui.hit(a, at, b, at + h, () -> {
            shown = null;
            Phone.NOTICES.remove(n);
            if (n.open != null) n.open.run();
        });
    }

    private static void box(float a, float y, float b, float bottom) {
        Gfx.shadow(a, y + 2, b, bottom + 3, 10, 9, 0x90000000);
        Gfx.round(a, y, b, bottom, 10, 0xF2202228);
        Gfx.outline(a, y, b, bottom, 10, 0x26FFFFFF);
    }

    /** Somebody calls. */
    private static void ring(float a, float y, float b, boolean click) {
        Calls.Ring r = Calls.ring;
        float in = Anim.back(Anim.clamp((System.currentTimeMillis() - r.since()) / 350f)), h = 30, at = y - (1 - in) * (h + 34), t = Anim.time();
        box(a, at, b, at + h);
        float shake = Math.max(0, (float) Math.sin(t * 2.4f)) * 1.3f * (float) Math.sin(t * 42);
        People.avatar(r.from(), a + 17 + shake, at + h / 2, 10.5f);
        Gfx.text(true, 7.2f, Gfx.clip(People.name(r.from()), b - a - 88, true, 7.2f), a + 33, at + 6.5f, 0xFFFFFFFF);
        Gfx.text(false, Kit.SUB, r.video() ? "FrogTime video call" : "Frog-Phone call", a + 33, at + 17, 0xB8FFFFFF);
        if (click) {
            Kit.round(b - 40, at + h / 2, 10, Icon.HANG_UP, Style.RED, 0xFFFFFFFF, null, Calls::decline);
            Kit.round(b - 16, at + h / 2, 10, r.video() ? Icon.VIDEO : Icon.PHONE, Style.GREEN, 0xFFFFFFFF, null, () -> {
                Calls.accept(r.video());
                PhoneScreen.showCall();
            });
            Ui.hit(a, at, b - 54, at + h, PhoneScreen::showCall);
        } else {
            String key = Phone.key.getTranslatedKeyMessage().getString().toUpperCase(java.util.Locale.ROOT);
            float w = Math.max(14, Gfx.measure(true, 6.5f, key) + 8);
            Gfx.round(b - 10 - w, at + 8, b - 10, at + 22, 4, 0xFFFFFFFF);
            Gfx.centered(true, 6.5f, key, b - 10 - w / 2, at + 11.6f, 0xFF1C1C1E);
        }
    }
}
