package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschConfig;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

/** A piece of the Frosch menu on top of one of Minecraft's screens, e.g. the calculator next to the inventory. */
public abstract class Overlay {
    private static Overlay current;

    protected final Screen screen;
    /** Size of a menu unit in GUI units, and the size of the screen in menu units. */
    protected float scale = 1;
    protected int vw, vh;
    /** Text input is on for the overlay: since 26.3 Minecraft only sends typed letters while it is. */
    private boolean typing;
    /** The mouse button went down on the overlay and is still held. */
    protected boolean held;

    protected Overlay(Screen screen) {
        this.screen = screen;
    }

    /** Draws the overlay and registers its click areas. */
    protected abstract void draw();

    /** True where the mouse belongs to the overlay and not to the screen below. */
    protected abstract boolean covers(float x, float y);

    /** A key that no text field of the overlay wanted. True if the screen below must not get it. */
    protected boolean key(KeyEvent event) {
        return false;
    }

    /** A typed character, before a text field of the overlay gets it. True if the overlay used it. */
    protected boolean typed(int codepoint) {
        return false;
    }

    /** The mouse wheel, before the lists of the overlay get it. True if it was used. */
    protected boolean wheel(float x, float y, double amount) {
        return false;
    }

    /** True while typed letters and numbers are for the overlay. */
    protected boolean wantsTyping() {
        return Ui.focus() != null;
    }

    private void typing(boolean on) {
        if (on == typing && !on) return;
        typing = on;
        var input = Minecraft.getInstance().textInputManager();
        // a text field of the screen below may still need it
        if (on) input.startTextInput(this);
        else if (screen.getFocused() instanceof EditBox box) input.startTextInput(box);
        else input.stopTextInput(this);
    }

    /** Escape was pressed. True if the overlay closed something, else the screen closes. */
    protected boolean escape() {
        return false;
    }

    /** Puts an overlay on its screen. Called every time the screen is built, e.g. when the window changes its size. */
    public static void attach(Overlay o) {
        current = o;
        Ui.reset();
        ScreenMouseEvents.allowMouseClick(o.screen).register((s, e) -> !o.click(e));
        ScreenMouseEvents.allowMouseRelease(o.screen).register((s, e) -> !o.release(e));
        ScreenMouseEvents.allowMouseDrag(o.screen).register((s, e, dx, dy) -> !o.held);
        ScreenMouseEvents.allowMouseScroll(o.screen).register((s, x, y, sx, sy) -> !o.scroll(x, y, sy));
        ScreenKeyboardEvents.allowKeyPress(o.screen).register((s, e) -> !o.keyDown(e));
        ScreenEvents.remove(o.screen).register(s -> {
            if (current != o) return;
            current = null;
            Ui.reset();
            FroschConfig.save();
        });
    }

    /** Draws the overlay of a screen, if it has one. True if the mouse is on it. */
    public static boolean render(Screen screen, GuiGraphicsExtractor g) {
        return current != null && current.screen == screen && current.frame(g);
    }

    /** A mouse button goes down somewhere in the game. Unlike a click it also comes here when another mod keeps the click for itself. */
    public static void mouseDown() {
        Overlay o = current;
        if (o != null && o.screen == Minecraft.getInstance().gui.screen()) o.down(Ui.mouseX(o.scale), Ui.mouseY(o.scale));
    }

    /** Whoever clicks next to the overlay wants to type somewhere else. */
    protected void down(float x, float y) {
        if (!covers(x, y) && !Ui.popupOpen()) Ui.focus(null);
    }

    /** True if the mouse is on the overlay of this screen. */
    public static boolean covered(Screen screen, double mx, double my) {
        return current != null && current.screen == screen && current.covers((float) (mx / current.scale), (float) (my / current.scale));
    }

    /** A character was typed somewhere in the game. True if an overlay used it. */
    public static boolean charTyped(int codepoint) {
        if (current == null || current.screen != Minecraft.getInstance().gui.screen()) return false;
        if (current.typed(codepoint)) return true;
        TextField f = Ui.focus();
        if (f != null) f.typed(codepoint);
        return f != null;
    }

    private boolean frame(GuiGraphicsExtractor g) {
        typing(wantsTyping());
        g.nextStratum();
        scale = Gfx.menuScale();
        vw = (int) Math.ceil(screen.width / scale);
        vh = (int) Math.ceil(screen.height / scale);
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        Gfx.begin(g, scale);
        float x = Ui.mouseX(scale), y = Ui.mouseY(scale);
        // the mouse can move while a button is held, also without a drag event
        if (held) Ui.dragTo(x, y);
        Ui.begin(x, y, vw, vh);
        draw();
        Ui.end();
        Gfx.end();
        g.pose().popMatrix();
        return covers(x, y);
    }

    private boolean click(MouseButtonEvent e) {
        float x = (float) (e.x() / scale), y = (float) (e.y() / scale);
        if (!covers(x, y) && !Ui.popupOpen()) {
            Ui.focus(null);
            return false;
        }
        boolean right = e.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        if (right || e.button() == InputConstants.MOUSE_BUTTON_LEFT) Ui.click(x, y, right);
        held = true;
        return true;
    }

    /** Minecraft would drop the item on the cursor if it saw a release outside of the inventory. */
    private boolean release(MouseButtonEvent e) {
        boolean mine = held || covers((float) (e.x() / scale), (float) (e.y() / scale));
        if (held) Ui.release();
        held = false;
        return mine;
    }

    private boolean scroll(double x, double y, double amount) {
        float mx = (float) (x / scale), my = (float) (y / scale);
        return covers(mx, my) && (wheel(mx, my, amount) || Ui.wheel(mx, my, amount) || true);
    }

    private boolean keyDown(KeyEvent e) {
        if (e.isEscape()) {
            boolean popup = Ui.popupOpen();
            Ui.closePopup();
            Ui.focus(null);
            return popup || escape();
        }
        TextField f = Ui.focus();
        return f != null && f.key(e) || key(e);
    }
}
