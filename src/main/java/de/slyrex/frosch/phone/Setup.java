package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;

/** The first page of every app that needs the server: says what goes over it. Before the player agrees, nothing is sent. */
final class Setup {
    private static final Scroll LIST = new Scroll();
    private static final Object[][] POINTS = {
            {Icon.USERS, Style.ORANGE, "Friends, messages, calls and online games go over the server of this mod. It knows your Minecraft account, your friends and who is online."},
            {Icon.CHAT, Style.GREEN, "A message is deleted on the server as soon as it was delivered. Your chats are only on this computer."},
            {Icon.MIC, Style.RED, "Your microphone is only on in a call that you started or accepted. You always see it at the top of the phone."},
            {Icon.VIDEO, Style.BLUE, "Video shows your figure or what you see in the game. The mod never uses a webcam."}};

    private Setup() {
    }

    /** Draws the page and says true as long as the player has not agreed. */
    static boolean needed(App a) {
        if (Phone.settings().started) return false;
        float x1 = a.x1, x2 = a.x2, cx = (x1 + x2) / 2, w = x2 - x1;
        int start = LIST.begin(x1, a.y1, x2, a.y2 - 34);
        float y = start + 10, wave = (float) Math.sin(Anim.time() * 1.6f);
        AppIcon.draw("phone", cx - 24, y + 14 + wave, 22);
        AppIcon.draw("messages", cx + 24, y + 14 - wave, 22);
        AppIcon.draw("frogtime", cx, y + 12, 30);
        y += 36;
        Gfx.centered(true, 15, "Hello", cx, y, Style.TEXT);
        y = Kit.centered("Call, write and play with your friends, on every server.", y + 21, w - 26, 6.5f, Style.MUTED) + 7;
        for (Object[] p : POINTS) {
            Gfx.round(x1 + 11, y, x1 + 27, y + 16, 4.5f, (Integer) p[1]);
            ((Icon) p[0]).draw(x1 + 19, y + 8, 10, 0xFFFFFFFF);
            float ly = y;
            for (String line : Gfx.lines((String) p[2], w - 45, 5.8f)) {
                Gfx.text(false, 5.8f, line, x1 + 34, ly, Style.TEXT);
                ly += 7.6f;
            }
            y = Math.max(y + 18, ly) + 6;
        }
        y = Kit.centered("You can turn it off at any time in the settings of the phone.", y + 1, w - 26, 5.5f, Style.FAINT);
        LIST.end(start, (int) y + 4);
        Kit.button(x1 + 14, a.y2 - 28, x2 - 14, a.y2 - 7, "Turn on", Style.TINT, Style.on(Style.TINT), () -> {
            Phone.settings().started = true;
            Phone.settings().online = true;
            FroschConfig.save();
        });
        return true;
    }

    /** One line at the top of an app while there is no connection. Returns the y below it. */
    static float state(float y) {
        if (Line.on()) return y;
        boolean waits = Line.state() == Line.State.CONNECTS;
        String s = !Phone.settings().online ? "Airplane mode is on" : waits ? "Connecting…" : Line.problem().isEmpty() ? "No connection" : Line.problem();
        for (String line : Gfx.lines(s, Kit.x2 - Kit.x1 - 20, 5.8f)) {
            Gfx.centered(false, 5.8f, line, (Kit.x1 + Kit.x2) / 2, y, waits ? Style.MUTED : Style.ORANGE);
            y += 7.5f;
        }
        return y + 3;
    }
}
