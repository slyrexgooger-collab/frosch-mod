package de.ringsmp.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Keystrokes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag the HUD panel and the keystrokes to where you want them. */
public class HudEditorScreen extends Screen {
    private static final int SNAP = 6;
    private final Screen parent;
    /** 0 = nothing, 1 = HUD panel, 2 = keystrokes */
    private int dragging;
    private double offX, offY;
    private int hudX, hudY, hudW, hudH, keyX, keyY;
    private boolean snapX, snapY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Move HUD"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int bw = 100;
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> {
            FroschConfig c = FroschConfig.get();
            c.hudX = c.hudY = c.keysX = c.keysY = -1;
            FroschConfig.save();
        }).bounds(width / 2 - bw - 4, height - 30, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 + 4, height - 30, bw, 20).build());
    }

    @Override
    public void onClose() {
        FroschConfig.save();
        if (minecraft != null) minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        if (minecraft != null && minecraft.level == null) extractPanorama(g, delta);
        g.fill(0, 0, width, height, 0x38000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        FroschConfig c = FroschConfig.get();
        // positions
        FroschHud.Layout l = minecraft != null ? FroschHud.build(minecraft) : null;
        hudW = l != null ? l.w() : 110;
        hudH = l != null ? l.h() : 60;
        if (dragging != 1) {
            int[] p = HudLayout.place(c.hudX, c.hudY, hudW, hudH, width, height,
                    (c.hudCorner == 1 || c.hudCorner == 3) ? width - hudW - 5 : 5, c.hudCorner >= 2 ? height - hudH - 5 : 5);
            hudX = p[0];
            hudY = p[1];
        }
        if (dragging != 2) {
            int[] p = Keystrokes.position(width, height);
            keyX = p[0];
            keyY = p[1];
        }
        if (dragging != 0) {
            if (snapX) g.fill(width / 2, 0, width / 2 + 1, height, Gfx.alpha(Gfx.ACCENT, 0.6f));
            if (snapY) g.fill(0, height / 2, width, height / 2 + 1, Gfx.alpha(Gfx.ACCENT, 0.6f));
        }

        // HUD panel
        if (l != null) {
            FroschHud.draw(g, l, hudX, hudY);
        } else {
            Gfx.glass(g, hudX, hudY, hudX + hudW, hudY + hudH, 6, 0xA0000000 | (Gfx.GLASS & 0xFFFFFF), 0x26FFFFFF);
            FroschTheme.frog(g, hudX + 6, hudY + 4, 1);
            Gfx.smallBold(g, "FROSCH", hudX + 21, hudY + 5, Gfx.ACCENT);
            Gfx.small(g, "HUD panel", hudX + 8, hudY + 24, Gfx.MUTED);
            Gfx.small(g, "(join a world to see it)", hudX + 8, hudY + 34, Gfx.DIM);
        }
        frame(g, hudX, hudY, hudW, hudH, "HUD panel", c.hudEnabled, mx, my, dragging == 1);

        // keystrokes
        Keystrokes.draw(g, keyX, keyY);
        frame(g, keyX, keyY, Keystrokes.width(), Keystrokes.height(), "Keystrokes", c.keystrokes, mx, my, dragging == 2);

        String hint = "Drag the boxes with the mouse · Esc = done";
        Gfx.boldCentered(g, "Move HUD", width / 2, height / 2 - 22, Gfx.TEXT);
        Gfx.textCentered(g, hint, width / 2, height / 2 - 8, Gfx.MUTED);
        super.extractRenderState(g, mx, my, delta);
    }

    private void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, String label, boolean on, int mx, int my, boolean active) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + h;
        int col = active ? Gfx.ACCENT : hover ? Gfx.alpha(Gfx.ACCENT, 0.8f) : 0x80FFFFFF;
        Gfx.outline(g, x - 2, y - 2, x + w + 2, y + h + 2, 4, col);
        String t = label + (on ? "" : " (off)");
        int ty = y - 12 < 2 ? y + h + 4 : y - 12;
        Gfx.small(g, t, x, ty, on ? Gfx.TEXT : Gfx.DIM);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        double mx = event.x(), my = event.y();
        if (mx >= keyX && mx < keyX + Keystrokes.width() && my >= keyY && my < keyY + Keystrokes.height()) {
            dragging = 2;
            offX = mx - keyX;
            offY = my - keyY;
            return true;
        }
        if (mx >= hudX && mx < hudX + hudW && my >= hudY && my < hudY + hudH) {
            dragging = 1;
            offX = mx - hudX;
            offY = my - hudY;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging == 0) return super.mouseDragged(event, dx, dy);
        int w = dragging == 1 ? hudW : Keystrokes.width();
        int h = dragging == 1 ? hudH : Keystrokes.height();
        int x = (int) Math.round(event.x() - offX);
        int y = (int) Math.round(event.y() - offY);
        x = Math.max(0, Math.min(width - w, x));
        y = Math.max(0, Math.min(height - h, y));
        snapX = snapY = false;
        if (x < SNAP) x = 0;
        if (width - w - x < SNAP) x = width - w;
        if (y < SNAP) y = 0;
        if (height - h - y < SNAP) y = height - h;
        if (Math.abs(x + w / 2 - width / 2) < SNAP) {
            x = width / 2 - w / 2;
            snapX = true;
        }
        if (Math.abs(y + h / 2 - height / 2) < SNAP) {
            y = height / 2 - h / 2;
            snapY = true;
        }
        FroschConfig c = FroschConfig.get();
        if (dragging == 1) {
            hudX = x;
            hudY = y;
            c.hudX = HudLayout.fraction(x, w, width);
            c.hudY = HudLayout.fraction(y, h, height);
        } else {
            keyX = x;
            keyY = y;
            c.keysX = HudLayout.fraction(x, w, width);
            c.keysY = HudLayout.fraction(y, h, height);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != 0) {
            dragging = 0;
            snapX = snapY = false;
            FroschConfig.save();
            return true;
        }
        return super.mouseReleased(event);
    }
}
