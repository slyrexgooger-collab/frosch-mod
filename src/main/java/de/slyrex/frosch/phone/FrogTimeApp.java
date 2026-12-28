package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;

import java.util.ArrayList;
import java.util.List;

/** Video calls, alone or in a group. */
final class FrogTimeApp extends App {
    private final Scroll list = new Scroll();
    private final Picker picker = new Picker("Add friends in the Friends app first.");
    private boolean fresh;

    @Override
    boolean back() {
        if (!fresh) return false;
        fresh = false;
        return true;
    }

    @Override
    void draw() {
        if (Setup.needed(this)) return;
        if (fresh) {
            float y = Kit.bar(y1, "Back", () -> fresh = false, "New FrogTime");
            picker.draw(x1, y, x2, y2, Chats.friends(), 7, "FrogTime", who -> {
                fresh = false;
                picker.clear();
                PhoneApp.call(who, true);
            });
            return;
        }
        int start = list.begin(x1, y1, x2, y2);
        float y = Kit.title("FrogTime", start + 3);
        y = Setup.state(y);
        // this is what the others see of the player
        Gfx.round(x1 + Kit.PAD, y, x2 - Kit.PAD, y + 78, 10, 0xFF14161D);
        Cam.mine(x1 + Kit.PAD, y, x2 - Kit.PAD, y + 78, 10);
        Gfx.pill(x1 + Kit.PAD + 5, y + 66, x1 + Kit.PAD + 5 + Gfx.measure(false, 5.3f, "This is what your friends see") + 8, y + 75, 0x90000000);
        Gfx.text(false, 5.3f, "This is what your friends see", x1 + Kit.PAD + 9, y + 67.8f, 0xFFFFFFFF);
        y = Kit.big(y + 86, "New FrogTime", () -> {
            fresh = true;
            picker.clear();
        });
        List<Calls.Past> video = new ArrayList<>(Store.get().calls);
        video.removeIf(p -> !p.video);
        if (video.isEmpty()) y = Kit.note("In a video call your friends see you from the front, or what you see in the game. Click the small picture to turn the camera.", y + 2);
        else {
            y = Kit.heading("Recent", y + 2);
            Kit.Group g = new Kit.Group("frogtime", y);
            for (Calls.Past p : video) PhoneApp.row(g, p);
            y = g.end();
        }
        list.end(start, (int) y);
    }
}
