package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** A screen of the mod next to the menu, in its own size and design. The game goes on behind it. Passes the mouse and the keys on to {@link Ui}. */
public abstract class OwnScreen extends Screen {
    /** Units of the GUI in one unit of this screen, and the size of the window in these units. */
    protected float unit = 1;
    protected int vw, vh;
    private boolean broken;

    protected OwnScreen(String title) {
        super(Component.literal(title));
        Ui.reset();
    }

    protected abstract float unitNow();

    /** False = it looks like the menu. */
    protected boolean ownColors() {
        return true;
    }

    protected abstract boolean light();

    protected abstract int accent();

    protected abstract void paint(GuiGraphicsExtractor graphics);

    /** Escape or the back button of the mouse. False = the screen closes. */
    protected boolean back() {
        return false;
    }

    /** A key that no text field wanted. */
    protected boolean key(KeyEvent event) {
        return false;
    }

    /** Whether letters are wanted without a text field too. */
    protected boolean letters() {
        return false;
    }

    /** A letter that no text field wanted. */
    protected boolean letter(int codepoint) {
        return false;
    }

    protected boolean wheel(float x, float y, double amount) {
        return Ui.wheel(x, y, amount);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        if (minecraft.level == null) super.extractBackground(graphics, mx, my, delta);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        draw(graphics);
    }

    protected final void draw(GuiGraphicsExtractor graphics) {
        if (broken) return;
        Typing.listen(this, Ui.focus() != null || letters());
        unit = unitNow();
        vw = (int) Math.ceil(width / unit);
        vh = (int) Math.ceil(height / unit);
        Object old = ownColors() ? Gfx.dress(light(), accent()) : null;
        graphics.pose().pushMatrix();
        graphics.pose().scale(unit, unit);
        try {
            Gfx.beginPlain(graphics, unit);
            Ui.begin(Ui.mouseX(unit), Ui.mouseY(unit), vw, vh);
            paint(graphics);
            Ui.end();
            Gfx.end();
        } catch (RuntimeException | LinkageError e) {
            // a mistake must not end the game: only this screen is closed
            FroschClient.LOG.error("{} has a mistake", getTitle().getString(), e);
            broken = true;
            Ui.onlyPicture(false);
            Toasts.show(getTitle().getString() + " was closed", "It has a mistake. Everything else goes on.", null);
        } finally {
            if (old != null) Gfx.undress(old);
        }
        graphics.pose().popMatrix();
    }

    @Override
    public void tick() {
        if (broken) onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        Ui.reset();
    }

    @Override
    protected void setInitialFocus() {
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        float x = (float) (event.x() / unit), y = (float) (event.y() / unit);
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) Ui.click(x, y, false);
        else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) Ui.click(x, y, true);
        else if (event.button() == InputConstants.MOUSE_BUTTON_LEFT + 3) back();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return Ui.dragTo((float) (event.x() / unit), (float) (event.y() / unit));
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        Ui.release();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        return wheel((float) (mx / unit), (float) (my / unit), sy);
    }

    /** While a text field is in use, the game and other mods must not take the keys for themselves. */
    @Override
    public GuiEventListener getFocused() {
        return Typing.focus(super.getFocused());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            if (Ui.popupOpen()) Ui.closePopup();
            else {
                Ui.focus(null);
                if (!back()) onClose();
            }
            return true;
        }
        if (Ui.popupKey(event)) return true;
        TextField focus = Ui.focus();
        if (focus != null && focus.key(event)) return true;
        if (event.key() == InputConstants.KEY_TAB) {
            Ui.nextField(event.hasShiftDown());
            return true;
        }
        // while somebody types, a letter is a letter and not a key of the game
        return focus == null && key(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        TextField focus = Ui.focus();
        return focus != null ? focus.typed(event.codepoint()) : letter(event.codepoint());
    }
}
