package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

import java.util.ArrayDeque;
import java.util.Deque;

/** Shows the player's own keys and clicks per second. It only shows them, it never presses anything. */
final class KeysPart extends HudPart {
    private static final int KEY = 18, GAP = 2, WIDTH = 3 * KEY + 2 * GAP, SPACE = 10;

    private final Deque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private boolean wasLeft, wasRight;

    KeysPart() {
        super("keys", "Keystrokes", 1, 0, -5, 54);
    }

    @Override
    public boolean on() {
        return FroschConfig.get().keystrokes;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().keystrokes = on;
    }

    @Override
    public int width(boolean sample) {
        return WIDTH;
    }

    @Override
    public int height(boolean sample) {
        return 3 * KEY + 2 * GAP + (FroschConfig.get().keystrokesSpace ? GAP + SPACE : 0);
    }

    private static boolean count(Deque<Long> clicks, boolean down, boolean was) {
        long now = System.currentTimeMillis();
        if (down && !was) clicks.addLast(now);
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.removeFirst();
        return down;
    }

    @Override
    protected void draw(boolean sample) {
        Options o = Minecraft.getInstance().options;
        FroschConfig c = FroschConfig.get();
        wasLeft = count(left, o.keyAttack.isDown(), wasLeft);
        wasRight = count(right, o.keyUse.isDown(), wasRight);
        int step = KEY + GAP, half = (WIDTH - GAP) / 2, y = 2 * step;
        key(step, 0, KEY, KEY, o.keyUp, name(o.keyUp), null);
        key(0, step, KEY, KEY, o.keyLeft, name(o.keyLeft), null);
        key(step, step, KEY, KEY, o.keyDown, name(o.keyDown), null);
        key(2 * step, step, KEY, KEY, o.keyRight, name(o.keyRight), null);
        key(0, y, half, KEY, o.keyAttack, "LMB", c.keystrokesCps ? left.size() + " cps" : null);
        key(half + GAP, y, half, KEY, o.keyUse, "RMB", c.keystrokesCps ? right.size() + " cps" : null);
        if (c.keystrokesSpace) key(0, y + step, WIDTH, SPACE, o.keyJump, "", null);
    }

    private static String name(KeyMapping key) {
        String s = key.getTranslatedKeyMessage().getString();
        return s.length() > 3 ? s.substring(0, 3) : s;
    }

    private static void key(float x, float y, float w, float h, KeyMapping key, String label, String below) {
        boolean down = key.isDown();
        long id = Anim.id("hud" + key.getName());
        float a = Anim.to(id, down ? 1 : 0, down ? 45 : 13), press = Anim.spring(id + 1, down ? 1 : 0, 900, 34);
        Gfx.push();
        Gfx.zoom(1 - 0.07f * press, x + w / 2, y + h / 2);
        if (a > 0.02f) Gfx.shadow(x, y, x + w, y + h, 5, 5, Gfx.alpha(Gfx.ACCENT, 0.4f * a));
        Gfx.round(x, y, x + w, y + h, 5, Gfx.lerpColor(0xA8000000 | Gfx.WINDOW_TOP & 0xFFFFFF, Gfx.ACCENT, a));
        Gfx.outline(x, y, x + w, y + h, 5, Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.ACCENT, a));
        int color = Gfx.lerpColor(Gfx.TEXT, Gfx.ON_ACCENT, a);
        if (label.isEmpty()) Gfx.pill(x + w / 2 - 10, y + h / 2 - 0.75f, x + w / 2 + 10, y + h / 2 + 0.75f, color);
        else if (below == null) Gfx.boldCentered(label, x + w / 2, y + (h - 8) / 2, color);
        else {
            Gfx.centered(true, Gfx.SMALL, label, x + w / 2, y + 2.5f, color);
            Gfx.centered(false, 6, below, x + w / 2, y + 10, Gfx.lerpColor(Gfx.MUTED, Gfx.ON_ACCENT, a));
        }
        Gfx.pop();
    }
}
