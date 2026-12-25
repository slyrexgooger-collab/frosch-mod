package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Boxes;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudRows;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.world.item.Items;

import java.util.ArrayDeque;
import java.util.Deque;

/** Shows the player's own keys and clicks per second. It only shows them, it never presses anything. */
final class KeysPart extends HudPart {
    private static final String[] MOTIONS = {"Fill", "Ring", "Pop", "Light up"};
    private static final int FILL = 0, RING = 1, POP = 2, LIGHT = 3;
    private static final String[] CLICKS = {"Off", "Under the name", "Instead of the name", "Own line"};
    private static final int INSTEAD = 1, OWN_LINE = 2;
    private static final int SPACE = 10, MORE = 12, LINE = 8;
    /** What the example in the menu presses, one picture after the other. Bits: W A S D left right space sneak sprint. */
    private static final int[] EXAMPLE = {1 | 256, 1 | 16 | 256, 1 | 2 | 256, 1 | 2 | 16, 1 | 64, 1 | 8 | 16, 8 | 32, 0, 4 | 128, 4 | 16 | 128, 0};

    private static final Deque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean wasLeft, wasRight;
    private final boolean[] down = new boolean[9];

    KeysPart() {
        super("keys", "Keystrokes", "Your keys and clicks per second", Group.FIGHT, Items.TRIAL_KEY, 1, 0, -5, 54);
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
    protected boolean boxed() {
        return false;
    }

    private static HudSettings.Keys keys() {
        return FroschConfig.get().hud.keys;
    }

    private static int key() {
        return Math.max(14, Math.min(26, keys().size));
    }

    private static int gap() {
        return Math.max(0, Math.min(8, keys().gap));
    }

    /** Without the mouse buttons there is no key the clicks could be written on. */
    private static boolean clicksLine() {
        return FroschConfig.get().keystrokesCps && (keys().clicks == OWN_LINE || !keys().mouse);
    }

    @Override
    public int width(boolean sample) {
        return 3 * key() + 2 * gap();
    }

    @Override
    public int height(boolean sample) {
        int k = key(), g = gap();
        return 2 * k + g + (keys().mouse ? g + k : 0) + (clicksLine() ? g + LINE : 0) + (FroschConfig.get().keystrokesSpace ? g + SPACE : 0) + (keys().more ? g + MORE : 0);
    }

    /** The player's own clicks in the last second. Has to be asked every frame, otherwise clicks are missed. */
    static int clicks(boolean right) {
        Options o = Minecraft.getInstance().options;
        if (right) wasRight = count(RIGHT, o.keyUse.isDown(), wasRight);
        else wasLeft = count(LEFT, o.keyAttack.isDown(), wasLeft);
        return (right ? RIGHT : LEFT).size();
    }

    private static boolean count(Deque<Long> clicks, boolean down, boolean was) {
        long now = System.currentTimeMillis();
        if (down && !was) clicks.addLast(now);
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.removeFirst();
        return down;
    }

    @Override
    protected void draw(boolean sample) {
        // a pressed key lies on top, because it may get bigger than its place
        keys(sample, false);
        keys(sample, true);
    }

    private void keys(boolean sample, boolean pressed) {
        Options o = Minecraft.getInstance().options;
        FroschConfig c = FroschConfig.get();
        HudSettings.Keys s = keys();
        int left = clicks(false), right = clicks(true), k = key(), g = gap(), step = k + g, w = width(sample), y = 2 * step;
        if (sample) {
            left = 7;
            right = 4;
        }
        float half = (w - g) / 2f;
        key(0, sample, pressed, step, 0, k, k, o.keyUp, name(o.keyUp), null);
        key(1, sample, pressed, 0, step, k, k, o.keyLeft, name(o.keyLeft), null);
        key(2, sample, pressed, step, step, k, k, o.keyDown, name(o.keyDown), null);
        key(3, sample, pressed, 2 * step, step, k, k, o.keyRight, name(o.keyRight), null);
        if (s.mouse) {
            boolean under = c.keystrokesCps && s.clicks != INSTEAD && s.clicks != OWN_LINE, instead = c.keystrokesCps && s.clicks == INSTEAD;
            key(4, sample, pressed, 0, y, half, k, o.keyAttack, instead ? "" + left : "LMB", under ? left + " cps" : null);
            key(5, sample, pressed, half + g, y, half, k, o.keyUse, instead ? "" + right : "RMB", under ? right + " cps" : null);
            y += step;
        }
        if (clicksLine()) {
            if (!pressed) center(true, Gfx.SMALL, left + " | " + right + " cps", w / 2f, y + 0.5f, plain());
            y += LINE + g;
        }
        if (c.keystrokesSpace) {
            key(6, sample, pressed, 0, y, w, SPACE, o.keyJump, "", null);
            y += SPACE + g;
        }
        if (s.more) {
            key(7, sample, pressed, 0, y, half, MORE, o.keyShift, "Sneak", null);
            key(8, sample, pressed, half + g, y, half, MORE, o.keySprint, "Sprint", null);
        }
    }

    private static String name(KeyMapping key) {
        String s = key.getTranslatedKeyMessage().getString();
        return s.length() > 3 ? s.substring(0, 3) : s;
    }

    /** n is the bit of the key in the example. Only draws the key when it is pressed or not, as asked. */
    private void key(int n, boolean sample, boolean pressed, float x, float y, float w, float h, KeyMapping key, String label, String below) {
        boolean on = sample ? (EXAMPLE[(int) (Anim.time() * 2.4f) % EXAMPLE.length] >> n & 1) != 0 : key.isDown();
        long id = Anim.id("hudKey", n * 8);
        float a = Anim.to(id, on ? 1 : 0, on ? 45 : 13);
        if ((on || a > 0.02f) != pressed) return;
        if (on && !down[n]) Anim.set(id + 1, 0);
        down[n] = on;
        HudSettings.Keys s = keys();
        int kind = Math.max(FILL, Math.min(LIGHT, s.motion)), color = s.pressed == HudSettings.RAINBOW ? Gfx.rainbow(n * 0.07f) : s.pressed < 0 ? accent() : 0xFF000000 | s.pressed;
        // light colors need dark letters
        int letters = s.pressed == HudSettings.THEME ? Gfx.ON_ACCENT : Gfx.luminance(color) > 0.5f ? 0xFF0A140E : 0xFFFFFFFF;
        float ring = kind == RING ? Anim.to(id + 1, 1, 7) : 1, fill = kind == FILL || kind == POP ? a : kind == RING ? a * 0.45f : 0;
        float press = kind == POP ? -2.2f * Anim.spring(id + 2, on ? 1 : 0, 700, 17) : Anim.spring(id + 2, on ? 1 : 0, 900, 34);
        float r = Math.max(0, Math.min(9, s.round));
        Gfx.push();
        Gfx.zoom(1 - 0.07f * press, x + w / 2, y + h / 2);
        if (a > 0.02f && kind != RING) Gfx.shadow(x, y, x + w, y + h, r, 5, Gfx.alpha(color, 0.4f * a));
        box(x, y, x + w, y + h, r);
        if (fill > 0.02f) Boxes.fill(x, y, x + w, y + h, r, Gfx.alpha(color, fill));
        if (a > 0.02f) Boxes.line(x, y, x + w, y + h, r, Gfx.hair() * (kind == LIGHT ? 2 : 1), Gfx.alpha(color, a));
        if (ring < 0.98f) Gfx.outline(x - 7 * ring, y - 7 * ring, x + w + 7 * ring, y + h + 7 * ring, r + 7 * ring, 1.6f, Gfx.alpha(color, 1 - ring));
        int text = Gfx.lerpColor(plain(), kind == LIGHT ? color : letters, kind == RING ? 0 : a);
        if (label.isEmpty()) Boxes.fill(x + w / 2 - 10, y + h / 2 - 0.75f, x + w / 2 + 10, y + h / 2 + 0.75f, 1, text);
        else if (h == MORE) center(false, Gfx.SMALL, label, x + w / 2, y + 3, text);
        else if (below == null) center(true, Gfx.BODY, label, x + w / 2, y + (h - 8) / 2, text);
        else {
            float top = y + (h - 18) / 2;
            center(true, Gfx.SMALL, label, x + w / 2, top + 2.5f, text);
            center(false, 6, below, x + w / 2, top + 10, Gfx.lerpColor(quiet(), kind == LIGHT ? color : letters, kind == RING ? 0 : a));
        }
        Gfx.pop();
    }

    @Override
    public int options(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        HudSettings.Keys s = keys();
        y = Ui.toggle(x, y, w, "Mouse buttons", s.mouse, v -> s.mouse = v);
        y = Ui.toggle(x, y, w, "Space bar", c.keystrokesSpace, v -> c.keystrokesSpace = v);
        y = Ui.toggle(x, y, w, "Sneak and sprint", s.more, v -> s.more = v);
        y = Ui.choice(x, y, w, "Clicks", CLICKS, c.keystrokesCps ? 1 + Math.max(0, Math.min(2, s.clicks)) : 0, i -> {
            c.keystrokesCps = i > 0;
            if (i > 0) s.clicks = i - 1;
        });
        y = Ui.choice(x, y, w, "Animation", MOTIONS, Math.max(0, Math.min(LIGHT, s.motion)), i -> s.motion = i);
        y = HudRows.paint(x, y, w, "Pressed", s.pressed, Gfx.ACCENT, true, v -> s.pressed = v);
        y = Ui.slider(x, y, w, "Key size", s.size, 14, 26, 1, " px", v -> s.size = v);
        y = Ui.slider(x, y, w, "Gap", s.gap, 0, 8, 1, " px", v -> s.gap = v);
        return Ui.slider(x, y, w, "Round corners", s.round, 0, 9, 1, " px", v -> s.round = v);
    }
}
