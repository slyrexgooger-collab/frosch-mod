package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayList;
import java.util.List;

/** The own buddy: stroke it, feed it, and see how it is doing. */
final class BuddyApp extends App {
    private record Heart(float x, float y, long at) {
    }

    private final BuddyView view = new BuddyView();
    private final Scroll list = new Scroll();
    private final List<Heart> hearts = new ArrayList<>();
    private float stroked;

    @Override
    void draw() {
        var pal = BuddyCare.pal();
        if (pal == null) {
            float y = Kit.empty(Icon.PAW, "No buddy yet", "Pick one in the wardrobe of the menu. It walks next to you and lives in your phone.", y1 + 60);
            Kit.big(y + 6, "Open the wardrobe", () -> mc().gui.setScreen(FroschScreen.at(Module.COSMETICS, null)));
            return;
        }
        int start = list.begin(x1, y1, x2, y2);
        float y = start + 4;
        Gfx.centered(true, 14, Gfx.clip(BuddyCare.name(), w() - 16, true, 14), cx(), y, Style.TEXT);
        Gfx.centered(false, 6.3f, BuddyCare.mood(), cx(), y + 17, Style.MUTED);
        y += 29;
        float a = x1 + Kit.PAD, b = x2 - Kit.PAD, h = 104, floor = y + h - 20;
        Gfx.round(a, y, b, y + h, 11, 11, Gfx.lerpColor(Style.TINT, 0xFFFFFFFF, Style.light ? 0.7f : 0.25f), Gfx.lerpColor(Style.TINT, Style.light ? 0xFFFFFFFF : 0xFF000000, 0.55f));
        Gfx.ellipse(cx(), floor + 1, 30, 6, 0x30000000);
        float turn = Math.max(-45, Math.min(45, (cx() - Ui.mouseX) * 0.6f));
        view.draw(cx(), floor, 3.1f, Anim.to("buddyApp", turn, 6), 60);
        // moving the mouse over it strokes it
        if (Ui.over(cx() - 34, y + 10, cx() + 34, floor + 4) && Ui.moved()) {
            stroked += 0.03f;
            if (stroked > 1) {
                stroked = 0;
                BuddyCare.stroke();
                hearts.add(new Heart(Ui.mouseX, Ui.mouseY, Anim.now()));
            }
        }
        hearts.removeIf(o -> Anim.now() - o.at > 1.2e9);
        for (Heart o : hearts) {
            float k = (Anim.now() - o.at) / 1.2e9f;
            Icon.HEART_ON.draw(o.x + 5 * (float) Math.sin(k * 8), o.y - 34 * k, 10, Gfx.alpha(Style.PINK, 1 - k));
        }
        String says = BuddyCare.says();
        if (!says.isEmpty() && BuddyCare.saysNow() > 0) BuddyView.bubble(says, cx(), y + 30, true, a + 4, b - 4, Math.min(1, BuddyCare.saysNow()));
        y += h + 8;
        int level = BuddyCare.level(pal), from = BuddyCare.needed(level), to = BuddyCare.needed(level + 1);
        Kit.Group g = new Kit.Group("buddy", y);
        g.own(26, null, r -> {
            Kit.bold("Level " + level, r[0] + 8, r[1] + 5, Style.TEXT);
            Kit.right(false, Kit.SUB, to <= from ? "Highest level" : pal.xp - from + " of " + (to - from), r[2] - 8, r[1] + 5.5f, Style.MUTED);
            bar(r[0] + 8, r[1] + 17, r[2] - 8, to <= from ? 1 : (pal.xp - from) / (float) (to - from), Style.TINT);
        });
        g.own(26, null, r -> {
            Kit.bold("Happiness", r[0] + 8, r[1] + 5, Style.TEXT);
            Kit.right(false, Kit.SUB, Math.round(pal.joy) + "%", r[2] - 8, r[1] + 5.5f, Style.MUTED);
            bar(r[0] + 8, r[1] + 17, r[2] - 8, pal.joy / 100, Style.PINK);
        });
        y = Kit.heading("Food, you have " + FroschConfig.get().pet.flies + " flies", g.end());
        float gap = 5, bw = (b - a - 2 * gap) / 3;
        for (int i = 0; i < 3; i++) {
            BuddyCare.Snack s = BuddyCare.snack(i);
            boolean enough = FroschConfig.get().pet.flies >= s.flies();
            float bx = a + i * (bw + gap), old = Gfx.fade(enough ? 1 : 0.45f);
            boolean over = enough && Ui.over(bx, y, bx + bw, y + 40);
            Gfx.round(bx, y, bx + bw, y + 40, 8, over ? Style.PRESSED : Style.CARD);
            if (s.stack().isEmpty()) BuddyView.fly(bx + bw / 2, y + 13, 1.9f);
            else Gfx.item(s.stack(), bx + bw / 2 - 8, y + 4, 16);
            Gfx.centered(true, 5.6f, Gfx.clip(s.title(), bw - 4, true, 5.6f), bx + bw / 2, y + 22.5f, Style.TEXT);
            Gfx.centered(false, 5.2f, s.flies() == 1 ? "1 fly" : s.flies() + " flies", bx + bw / 2, y + 31, Style.MUTED);
            Gfx.unfade(old);
            if (enough) Ui.hit(bx, y, bx + bw, y + 40, () -> BuddyCare.feed(s));
        }
        y += 48;
        g = new Kit.Group("buddyEnd", y);
        g.link(Icon.GAMEPAD, Style.PURPLE, "Play against it", null, () -> PhoneScreen.app("games"));
        g.link(Icon.SHIRT, Style.ORANGE, "Pick another buddy", null, () -> mc().gui.setScreen(FroschScreen.at(Module.COSMETICS, null)));
        g.toggle(Icon.UP, Style.GREEN, "Sits on top of the phone", Phone.settings().buddyOnTop, v -> Phone.settings().buddyOnTop = v);
        list.end(start, (int) g.end());
    }

    private static void bar(float a, float y, float b, float v, int color) {
        Gfx.pill(a, y, b, y + 3, Style.light ? 0xFFE3E3E8 : 0xFF3A3A3D);
        Gfx.pill(a, y, a + Math.max(3, (b - a) * Anim.to("buddyBar" + color, Anim.clamp(v), 6)), y + 3, color);
    }
}
