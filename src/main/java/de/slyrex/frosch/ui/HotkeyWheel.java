package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Hotkeys;
import de.slyrex.frosch.ui.pages.Actions;
import de.slyrex.frosch.ui.pages.Actions.Action;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Eight places around the mouse, as long as the key is held. Letting go does what the mouse points at. */
public final class HotkeyWheel extends Screen {
    private static final float RADIUS = 66, TILE = 38;
    private final InputConstants.Key key;
    private final long opened = Anim.millis();
    /** The place the mouse points at, -1 = none. */
    private int lit = -1;

    public HotkeyWheel(InputConstants.Key key) {
        super(Component.literal("Frosch wheel"));
        this.key = key;
    }

    /** What is on one of the places, "" = nothing. */
    public static String slice(int i) {
        List<String> all = FroschConfig.get().profiles.slices;
        return i < all.size() ? all.get(i) : "";
    }

    public static void put(int i, String action) {
        List<String> all = FroschConfig.get().profiles.slices;
        while (all.size() <= i) all.add("");
        all.set(i, action);
        FroschConfig.save();
    }

    /** The middle of a place. The first one is at the top, the others follow like on a clock. */
    public static float[] at(int i, float cx, float cy, float r) {
        double a = Math.PI * 2 * i / Hotkeys.SLICES;
        return new float[]{cx + r * (float) Math.sin(a), cy - r * (float) Math.cos(a)};
    }

    /** Draws all places around a point. in goes from 0 to 1 while they come out of the middle. */
    public static void draw(String id, float cx, float cy, float r, float tile, int lit, float in) {
        for (int i = 0; i < Hotkeys.SLICES; i++) {
            Action a = Actions.get(slice(i));
            float on = Anim.spring(Anim.id(id, i), i == lit ? 1 : 0, 480, 24), half = tile / 2 * (1 + 0.1f * on);
            float[] at = at(i, cx, cy, r * in + 3 * on);
            float x1 = at[0] - half, y1 = at[1] - half, x2 = at[0] + half, y2 = at[1] + half;
            Gfx.glass(x1, y1, x2, y2, 8, Gfx.alpha(Gfx.PANEL, 0.94f), Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, Anim.clamp(on)));
            if (on > 0.01f) Gfx.round(x1, y1, x2, y2, 8, Gfx.alpha(Gfx.ACCENT, 0.2f * Anim.clamp(on)));
            if (a == null) {
                Icon.PLUS.draw(at[0], at[1], 9, Gfx.DIM);
                continue;
            }
            float size = tile * 0.54f * (1 + 0.12f * on);
            Gfx.item(a.icon(), at[0] - size / 2, at[1] - size / 2, size);
            // a dot for everything that is on
            if (a.isOn()) Gfx.circle(x2 - 6, y1 + 6, 2.2f, Gfx.ACCENT);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** The game stays as clear as it is. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        Gfx.begin(graphics);
        float cx = width / 2f, cy = height / 2f, dx = Ui.mouseX(1) - cx, dy = Ui.mouseY(1) - cy;
        lit = dx * dx + dy * dy < 14 * 14 ? -1 : Math.floorMod(Math.round((float) Math.toDegrees(Math.atan2(dx, -dy)) * Hotkeys.SLICES / 360), Hotkeys.SLICES);
        float in = FroschConfig.get().uiAnimations ? Anim.out(Anim.clamp((Anim.millis() - opened) / 140f)) : 1, old = Gfx.fade(in);
        Gfx.glow(cx, cy, 150, 130, 0x90000000);
        draw("wheel", cx, cy, RADIUS, TILE, lit, 0.6f + 0.4f * in);
        Action a = lit < 0 ? null : Actions.get(slice(lit));
        String title = a != null ? a.title() : lit < 0 ? "Move the mouse" : "Nothing here", more = a == null ? "" : a.on() == null ? a.group().title : a.isOn() ? "is on" : "is off";
        Gfx.glass(cx - 41, cy - 14, cx + 41, cy + 14, 8, Gfx.alpha(Gfx.PANEL, 0.94f), Gfx.STROKE);
        Gfx.centered(a != null, Gfx.SMALL + 0.5f, Gfx.clip(title, 76, a != null, Gfx.SMALL + 0.5f), cx, cy - (more.isEmpty() ? 3.5f : 8), a == null ? Gfx.MUTED : Gfx.TEXT);
        if (!more.isEmpty()) Gfx.smallCentered(more, cx, cy + 2, a.isOn() ? Gfx.ACCENT : Gfx.MUTED);
        Gfx.unfade(old);
        Gfx.end();
    }

    private void take() {
        Action a = lit < 0 ? null : Actions.get(slice(lit));
        onClose();
        if (a != null) a.run().run();
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (!InputConstants.getKey(event).equals(key)) return false;
        take();
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (key.getType() != InputConstants.Type.MOUSE || event.button() != key.getValue()) return false;
        take();
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        take();
        return true;
    }
}
