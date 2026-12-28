package de.slyrex.frosch.phone;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.feature.Gallery;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.CameraType;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

/** The glass becomes a window to the game. The button takes a photo of exactly what is in it, without the HUD. */
final class CameraApp extends App {
    private static final String[] MODES = {"PHOTO", "WIDE", "SELFIE"};
    private int mode;
    private long flash;
    /** How the game was seen before the selfie. */
    private CameraType before;
    /** The chat that waits for a photo, or null. */
    private static String chat;

    /** Takes a photo for a friend or a group. */
    static void photoFor(String id) {
        PhoneScreen.app("camera");
        chat = id;
    }

    @Override
    boolean clear() {
        return true;
    }

    @Override
    boolean dark() {
        return true;
    }

    @Override
    void opened() {
        view();
    }

    @Override
    void closed() {
        turnBack();
        chat = null;
    }

    private void turnBack() {
        if (before != null) mc().options.setCameraType(before);
        before = null;
    }

    /** The selfie looks at the player from the front, the same way F5 does. */
    private void view() {
        boolean self = mode == 2;
        if (self && before == null) {
            before = mc().options.getCameraType();
            mc().options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        } else if (!self) turnBack();
    }

    private void set(int m) {
        mode = m;
        view();
    }

    @Override
    boolean key(KeyEvent e) {
        if (e.key() != InputConstants.KEY_SPACE && e.key() != InputConstants.KEY_RETURN) return false;
        shoot();
        return true;
    }

    private void shoot() {
        PhoneScreen s = PhoneScreen.now();
        if (s == null || mc().level == null) return;
        flash = Anim.now();
        Tone.click(SoundEvents.UI_LOOM_SELECT_PATTERN.value(), 1.7f);
        // the whole screen, or only what can be seen between the two bars
        float[] box = mode == 1 ? null : s.pixels(x1, y1 - PhoneScreen.BAR + 16, x2, y2 - 62);
        String to = chat;
        Cam.photo(box, file -> {
            if (to == null || !to.equals(chat)) Phone.say("Photo saved", "It is in your screenshots.");
            else PhoneScreen.sheet("Send it to " + Chats.name(to) + "?", List.of(new Kit.Option(Icon.SEND, "Send", () -> MessagesApp.send(to, file)), new Kit.Option(Icon.CAMERA, "Take another one", () -> {
            })));
        });
    }

    @Override
    void draw() {
        float top = y1 - PhoneScreen.BAR, bottom = y2 + PhoneScreen.FOOT, low = y2 - 62;
        Gfx.fill(x1, top, x2, top + 16, 0xFF000000);
        Gfx.fill(x1, low, x2, bottom, 0xFF000000);
        if (mc().level == null) {
            Gfx.fill(x1, top + 16, x2, low, 0xFF101114);
            Gfx.centered(false, Kit.SUB, "Join a world to take photos.", cx(), (top + low) / 2, 0xB0FFFFFF);
        }
        // thirds, like on a real phone
        float h = low - top - 16;
        for (int i = 1; i < 3; i++) {
            Gfx.fill(x1 + w() * i / 3, top + 16, x1 + w() * i / 3 + Gfx.pixel(), low, 0x50FFFFFF);
            Gfx.fill(x1, top + 16 + h * i / 3, x2, top + 16 + h * i / 3 + Gfx.pixel(), 0x50FFFFFF);
        }
        float at = Anim.to("cameraMode", mode, 14);
        for (int i = 0; i < MODES.length; i++) {
            int m = i;
            float mx = cx() + (i - at) * 34;
            Gfx.centered(true, 5.6f, MODES[i], mx, low + 6, i == mode ? Style.YELLOW : 0xB0FFFFFF);
            Ui.hit(mx - 16, low + 2, mx + 16, low + 15, () -> set(m));
        }
        float cy = low + 36, press = Ui.pressed(cx() - 15, cy - 15, cx() + 15, cy + 15) ? 0.86f : 1;
        Gfx.arc(cx(), cy, 15, 1.8f, 0, 360, 0xFFFFFFFF);
        Gfx.circle(cx(), cy, 12 * Anim.to("shutter", press, 25), 0xFFFFFFFF);
        Ui.hitSilent(cx() - 15, cy - 15, cx() + 15, cy + 15, this::shoot);
        Kit.round(x2 - 24, cy, 11, Icon.REFRESH, 0xFF2A2A2D, 0xFFFFFFFF, null, () -> set(mode == 2 ? 0 : 2));
        Ui.tip(x2 - 35, cy - 11, x2 - 13, cy + 11, "Turn the camera");
        List<Gallery.Shot> all = Gallery.list(0);
        float px = x1 + 13;
        Gfx.round(px, cy - 11, px + 22, cy + 11, 5, 0xFF2A2A2D);
        if (!all.isEmpty()) {
            PhotosApp.photo(Gallery.small(all.getFirst()), px, cy - 11, px + 22, cy + 11, 5);
            Ui.hit(px, cy - 11, px + 22, cy + 11, () -> PhoneScreen.app("photos"));
        }
        float white = 1 - (Anim.now() - flash) / 2.6e8f;
        if (white > 0) Gfx.fill(x1, top + 16, x2, low, Gfx.alpha(0xFFFFFFFF, white));
    }
}
