package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.hud.HudPart;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Move, resize and switch the parts of the HUD. */
public class HudEditorScreen extends Screen {
    private static final int SNAP = 5;
    private final Screen parent;
    private final Map<HudPart, float[]> places = new HashMap<>();
    private HudPart held;
    private float grabX, grabY;
    /** Guide lines the held part sticks to, or -1. */
    private float lineX = -1, lineY = -1;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Move HUD"));
        this.parent = parent;
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        super.removed();
        Ui.reset();
        FroschConfig.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        if (minecraft != null && minecraft.level == null) extractPanorama(g, delta);
        g.fill(0, 0, width, height, 0x50000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        Gfx.begin(g);
        Ui.begin(Ui.mouseX(1), Ui.mouseY(1), width, height);
        float show = Anim.on(Anim.id("hudGrid"), held != null);
        if (show > 0.01f) {
            for (int i = 1; i < 8; i++) {
                Gfx.fill(width * i / 8f, 0, width * i / 8f + Gfx.hair(), height, Gfx.alpha(0x18FFFFFF, show));
                Gfx.fill(0, height * i / 8f, width, height * i / 8f + Gfx.hair(), Gfx.alpha(0x18FFFFFF, show));
            }
            if (lineX >= 0) Gfx.fill(lineX - 0.5f, 0, lineX + 0.5f, height, Gfx.alpha(Gfx.ACCENT, 0.8f));
            if (lineY >= 0) Gfx.fill(0, lineY - 0.5f, width, lineY + 0.5f, Gfx.alpha(Gfx.ACCENT, 0.8f));
        }
        for (HudPart p : Hud.PARTS) part(p);
        bar();
        Ui.end();
        Gfx.end();
    }

    private void part(HudPart p) {
        float[] at = p.place(width, height, true);
        places.put(p, at);
        long id = Anim.id("hudPart" + p.id);
        float size = glide(id + 1, p.size(), held == p), x1 = glide(id + 2, at[0], held == p), y1 = glide(id + 3, at[1], held == p);
        float x2 = x1 + at[2] * size / p.size(), y2 = y1 + at[3] * size / p.size();
        boolean on = p.on(), hover = held == null ? Ui.over(x1 - 2, y1 - 2, x2 + 2, y2 + 2) : held == p;
        float a = Anim.on(id, hover), old = Gfx.fade(0.35f + 0.65f * Anim.to(id + 4, on ? 1 : 0, 16));
        p.showAt(x1, y1, size, true);
        Gfx.unfade(old);
        Gfx.outline(x1 - 2, y1 - 2, x2 + 2, y2 + 2, 7, 0.7f + a * 0.6f, Gfx.lerpColor(on ? 0x60FFFFFF : 0x30FFFFFF, Gfx.ACCENT, a));
        if (a > 0.02f) {
            // name, size and what can be done
            String label = p.title + (on ? "" : " (off)") + "  " + Math.round(p.size() * 100) + " %";
            float w = Gfx.measure(true, Gfx.SMALL, label) + 12, lx = Math.max(2, Math.min(width - w - 2, x1 - 2));
            float ly = y1 - 17 + (y2 - y1 + 22) * Anim.to(id + 5, y1 < 19 ? 1 : 0, 20);
            old = Gfx.fade(a);
            Gfx.pill(lx, ly, lx + w, ly + 13, Gfx.ACCENT);
            Gfx.smallBold(label, lx + 6, ly + 3.5f, Gfx.ON_ACCENT);
            Gfx.unfade(old);
        }
        Ui.hitSilent(x1 - 2, y1 - 2, x2 + 2, y2 + 2, () -> {
            held = p;
            grabX = Ui.mouseX - x1;
            grabY = Ui.mouseY - y1;
        });
        Ui.hitRight(x1 - 2, y1 - 2, x2 + 2, y2 + 2, p::reset);
    }

    /** The mouse wheel and a reset let a part glide, a held part follows the mouse at once. */
    private static float glide(long id, float to, boolean held) {
        if (!held) return Anim.to(id, to, 22);
        Anim.set(id, to);
        return to;
    }

    /** Panel below the middle: every part with its switch, reset and done. It steps back while something is moved. */
    private void bar() {
        float hide = Anim.on(Anim.id("hudBar"), held != null);
        int half = (Hud.PARTS.size() + 1) / 2;
        List<List<HudPart>> rows = List.of(Hud.PARTS.subList(0, half), Hud.PARTS.subList(half, Hud.PARTS.size()));
        int w = Math.max(236, 24 + Math.max(chips(rows.get(0)), chips(rows.get(1)))), h = 92, x = (width - w) / 2, y = Math.min(height - h - 4, height / 2 + 24), cy = y + 9;
        float old = Gfx.fade(1 - 0.88f * hide);
        Ui.panel(x, y, x + w, y + h, 10);
        if (held == null) Ui.hitSilent(x, y, x + w, y + h, () -> {
        });
        for (List<HudPart> row : rows) {
            int cx = x + (w - chips(row)) / 2;
            for (HudPart p : row) cx = Ui.chip(cx, cy, p.title, p.on(), () -> p.set(!p.on()));
            cy += 20;
        }
        Gfx.smallCentered("Drag to move, mouse wheel to resize, right click to reset", x + w / 2f, cy + 1, Gfx.MUTED);
        Ui.button(x + w / 2 - 74, cy + 13, 72, 18, Icon.UNDO, "Reset all", () -> Hud.PARTS.forEach(HudPart::reset));
        Ui.primary(x + w / 2 + 2, cy + 13, 72, 18, "Done", this::onClose);
        Gfx.unfade(old);
    }

    /** Width of the switches for these parts next to each other. */
    private static int chips(List<HudPart> parts) {
        return parts.stream().mapToInt(p -> Gfx.width(p.title) + 20).sum() - 4;
    }

    // ---------- input ----------

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) Ui.click((float) event.x(), (float) event.y(), false);
        else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) Ui.click((float) event.x(), (float) event.y(), true);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (held == null) return false;
        float[] at = places.get(held);
        float x = stick((float) event.x() - grabX, at[2], width, true), y = stick((float) event.y() - grabY, at[3], height, false);
        held.moveTo(x, y, width, height, true);
        return true;
    }

    /** Sticks to the edges and the middle of the screen and to the edges of the other parts. */
    private float stick(float v, float size, float screen, boolean horizontal) {
        float best = SNAP, out = v, line = -1;
        float[] edges = {0, size / 2, size};
        for (float edge : edges) {
            for (HudPart p : Hud.PARTS) {
                if (p == held || !p.on()) continue;
                float[] o = places.get(p);
                float from = o[horizontal ? 0 : 1], to = from + o[horizontal ? 2 : 3];
                for (float t : new float[]{from, to}) {
                    if (edge != size / 2 && Math.abs(v + edge - t) < best) {
                        best = Math.abs(v + edge - t);
                        out = t - edge;
                        line = t;
                    }
                }
            }
        }
        if (Math.abs(v + size / 2 - screen / 2) < SNAP) {
            out = screen / 2 - size / 2;
            line = screen / 2;
        } else if (v < SNAP) {
            out = 0;
            line = -1;
        } else if (v + size > screen - SNAP) {
            out = screen - size;
            line = -1;
        }
        if (horizontal) lineX = line;
        else lineY = line;
        return out;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        held = null;
        lineX = lineY = -1;
        Ui.release();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        for (int i = Hud.PARTS.size() - 1; i >= 0; i--) {
            HudPart p = Hud.PARTS.get(i);
            float[] at = places.get(p);
            if (at == null || held != null && held != p || held == null && !(mx >= at[0] && mx < at[0] + at[2] && my >= at[1] && my < at[1] + at[3])) continue;
            // grows around its middle
            float cx = at[0] + at[2] / 2, cy = at[1] + at[3] / 2;
            p.resize(Math.round((p.size() + (sy > 0 ? 0.05f : -0.05f)) * 20) / 20f);
            float w = p.width(true) * p.size(), h = p.height(true) * p.size();
            p.moveTo(cx - w / 2, cy - h / 2, width, height, true);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!event.isEscape() && !event.isConfirmation()) return false;
        onClose();
        return true;
    }
}
