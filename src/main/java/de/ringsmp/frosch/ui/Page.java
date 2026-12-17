package de.ringsmp.frosch.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

import java.util.function.Consumer;

/** One page of the Frosch menu. The screen sets the content area before every frame. */
public abstract class Page {
    protected FroschScreen s;
    /** Content area: left/right edge and the visible top/bottom. */
    protected int x1, x2, top, bottom;

    final void attach(FroschScreen screen) {
        this.s = screen;
    }

    final void area(int x1, int x2, int top, int bottom) {
        this.x1 = x1;
        this.x2 = x2;
        this.top = top;
        this.bottom = bottom;
    }

    /** Create text boxes here (called again when the window is resized). */
    public void init() {
    }

    /** Draws the page from y and returns the y of its end (for scrolling). */
    public abstract int render(GuiGraphicsExtractor g, int y);

    /** True if the page fills the content area itself and does its own scrolling. */
    public boolean fixedLayout() {
        return false;
    }

    /** Enter was pressed. Return true if the page used it. */
    public boolean enter() {
        return false;
    }

    /** Mouse wheel for pages with a fixed layout. */
    public boolean scrolled(double mx, double my, int step) {
        return false;
    }

    public void close() {
    }

    protected int w() {
        return x2 - x1;
    }

    protected int half() {
        return (w() - 8) / 2;
    }

    protected EditBox box(String hint, int maxLen, Consumer<String> responder) {
        return s.box(hint, maxLen, responder);
    }

    protected static Minecraft mc() {
        return Minecraft.getInstance();
    }
}
