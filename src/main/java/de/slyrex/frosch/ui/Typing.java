package de.slyrex.frosch.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * What Minecraft and other mods see while somebody types into a text field of this mod: a text box of the game with the focus.
 * They look for one before they use a key for themselves. It is never drawn, and no key reaches it.
 */
final class Typing extends EditBox {
    private static Typing box;

    private Typing() {
        super(Minecraft.getInstance().font, 0, 0, 1, 1, Component.empty());
    }

    /** The focus of a screen: this box while a text field of the mod is in use. */
    static GuiEventListener focus(GuiEventListener other) {
        if (Ui.focus() == null) return other;
        if (box == null) box = new Typing();
        return box;
    }

    @Override
    public boolean isFocused() {
        return Ui.focus() != null;
    }

    @Override
    public void setFocused(boolean on) {
        // only the text fields of the mod decide that
    }

    /** Called in every frame of a screen: the game sends letters only to who asks for them. */
    static void listen(Screen s, boolean on) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.screen() != s) return;
        if (on) mc.textInputManager().startTextInput(s);
        else mc.textInputManager().stopTextInput(s);
    }
}
