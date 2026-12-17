package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.FroschScreen;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.HudEditorScreen;
import de.ringsmp.frosch.ui.HudLayout;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayDeque;
import java.util.Deque;

/** Shows your own movement keys, mouse buttons and clicks per second. Display only. */
public final class Keystrokes {
    private static final int KEY = 18, GAP = 2;
    private static final Deque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean wasLeft, wasRight;

    private Keystrokes() {
    }

    public static int width() {
        return 3 * KEY + 2 * GAP;
    }

    public static int height() {
        return 3 * KEY + 2 * GAP + (FroschConfig.get().keystrokesSpace ? GAP + 10 : 0);
    }

    /** Counts presses of attack/use (called every frame). */
    private static void poll(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean l = mc.options.keyAttack.isDown(), r = mc.options.keyUse.isDown();
        if (l && !wasLeft) LEFT.addLast(now);
        if (r && !wasRight) RIGHT.addLast(now);
        wasLeft = l;
        wasRight = r;
        while (!LEFT.isEmpty() && now - LEFT.peekFirst() > 1000) LEFT.removeFirst();
        while (!RIGHT.isEmpty() && now - RIGHT.peekFirst() > 1000) RIGHT.removeFirst();
    }

    public static int[] position(int sw, int sh) {
        FroschConfig c = FroschConfig.get();
        return HudLayout.place(c.keysX, c.keysY, width(), height(), sw, sh, sw - width() - 5, 54);
    }

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!FroschConfig.get().keystrokes || mc.gui.hud.isHidden() || mc.player == null) return;
        if (mc.gui.screen() instanceof FroschScreen || mc.gui.screen() instanceof HudEditorScreen) return;
        int[] p = position(g.guiWidth(), g.guiHeight());
        draw(g, p[0], p[1]);
    }

    public static void draw(GuiGraphicsExtractor g, int x, int y) {
        Minecraft mc = Minecraft.getInstance();
        poll(mc);
        FroschConfig c = FroschConfig.get();
        key(g, x + KEY + GAP, y, KEY, KEY, mc.options.keyUp, "w");
        int y2 = y + KEY + GAP;
        key(g, x, y2, KEY, KEY, mc.options.keyLeft, "a");
        key(g, x + KEY + GAP, y2, KEY, KEY, mc.options.keyDown, "s");
        key(g, x + 2 * (KEY + GAP), y2, KEY, KEY, mc.options.keyRight, "d");
        int y3 = y2 + KEY + GAP;
        int mw = (width() - GAP) / 2;
        mouse(g, x, y3, mw, "LMB", LEFT.size(), mc.options.keyAttack.isDown(), c.keystrokesCps, "lmb");
        mouse(g, x + mw + GAP, y3, width() - mw - GAP, "RMB", RIGHT.size(), mc.options.keyUse.isDown(), c.keystrokesCps, "rmb");
        if (c.keystrokesSpace) {
            int y4 = y3 + KEY + GAP;
            boolean down = mc.options.keyJump.isDown();
            float a = Gfx.anim("ks:space", down ? 1f : 0f, 22f);
            Gfx.round(g, x, y4, x + width(), y4 + 10, 4, Gfx.lerpColor(0x9A0A1410, Gfx.ACCENT, a));
            Gfx.outline(g, x, y4, x + width(), y4 + 10, 4, Gfx.lerpColor(0x26FFFFFF, Gfx.ACCENT, a));
            g.fill(x + width() / 2 - 10, y4 + 4, x + width() / 2 + 10, y4 + 5, Gfx.lerpColor(Gfx.TEXT, Gfx.ON_ACCENT, a));
        }
    }

    private static void key(GuiGraphicsExtractor g, int x, int y, int w, int h, KeyMapping mapping, String anim) {
        boolean down = mapping.isDown();
        float a = Gfx.anim("ks:" + anim, down ? 1f : 0f, 22f);
        Gfx.round(g, x, y, x + w, y + h, 4, Gfx.lerpColor(0x9A0A1410, Gfx.ACCENT, a));
        Gfx.outline(g, x, y, x + w, y + h, 4, Gfx.lerpColor(0x26FFFFFF, Gfx.ACCENT, a));
        String label = mapping.getTranslatedKeyMessage().getString();
        if (label.length() > 3) label = label.substring(0, 3);
        Gfx.bold(g, label, x + w / 2 - Gfx.widthBold(label) / 2, y + (h - 8) / 2 + 1, Gfx.lerpColor(Gfx.TEXT, Gfx.ON_ACCENT, a));
    }

    private static void mouse(GuiGraphicsExtractor g, int x, int y, int w, String label, int cps, boolean down, boolean showCps, String anim) {
        float a = Gfx.anim("ks:" + anim, down ? 1f : 0f, 22f);
        Gfx.round(g, x, y, x + w, y + KEY, 4, Gfx.lerpColor(0x9A0A1410, Gfx.ACCENT, a));
        Gfx.outline(g, x, y, x + w, y + KEY, 4, Gfx.lerpColor(0x26FFFFFF, Gfx.ACCENT, a));
        int col = Gfx.lerpColor(Gfx.TEXT, Gfx.ON_ACCENT, a);
        if (showCps) {
            Gfx.smallBold(g, label, x + w / 2 - Gfx.smallBoldWidth(label) / 2, y + 2, col);
            String v = cps + " CPS";
            Gfx.small(g, v, x + w / 2 - Gfx.smallWidth(v) / 2, y + 10, Gfx.lerpColor(Gfx.MUTED, Gfx.ON_ACCENT, a));
        } else {
            Gfx.bold(g, label, x + w / 2 - Gfx.widthBold(label) / 2, y + 6, col);
        }
    }
}
