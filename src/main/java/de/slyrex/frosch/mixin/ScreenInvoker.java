package de.slyrex.frosch.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** What Minecraft does with a click on a link or command in the chat, for the second chat window. */
@Mixin(Screen.class)
public interface ScreenInvoker {
    @Invoker("defaultHandleGameClickEvent")
    static void frosch$click(ClickEvent event, Minecraft mc, Screen screen) {
        throw new AssertionError();
    }
}
