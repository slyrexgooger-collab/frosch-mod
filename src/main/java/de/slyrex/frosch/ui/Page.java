package de.slyrex.frosch.ui;

import net.minecraft.client.Minecraft;

import java.nio.file.Path;
import java.util.List;

/** One page of the menu. The screen sets the content area before every frame. */
public abstract class Page {
    protected FroschScreen s;
    /** Content area: left and right edge and the visible top and bottom. */
    protected int x1, x2, top, bottom;

    final void attach(FroschScreen screen) {
        s = screen;
    }

    final void area(int x1, int x2, int top, int bottom) {
        this.x1 = x1;
        this.x2 = x2;
        this.top = top;
        this.bottom = bottom;
    }

    /** Draws the page from y and returns the y of its end (for scrolling). */
    public abstract int render(int y);

    /** True if the page fills the content area itself and does its own scrolling. */
    public boolean fixedLayout() {
        return false;
    }

    /** Enter was pressed outside of a text field. Return true if the page used it. */
    public boolean enter() {
        return false;
    }

    /** Files were dropped on the window. Return true if the page used them. */
    public boolean files(List<Path> files) {
        return false;
    }

    protected int w() {
        return x2 - x1;
    }

    /** Width of one of two columns. */
    protected int half() {
        return (w() - 8) / 2;
    }

    protected static Minecraft mc() {
        return Minecraft.getInstance();
    }
}
