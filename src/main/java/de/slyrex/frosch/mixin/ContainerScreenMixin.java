package de.slyrex.frosch.mixin;

import de.slyrex.frosch.ui.Overlay;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the calculator above the slots, but below the item on the cursor and the tooltips. */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin {
    @Inject(method = "extractCarriedItem", at = @At("HEAD"))
    private void frosch$overlay(GuiGraphicsExtractor g, int mouseX, int mouseY, CallbackInfo ci) {
        // a slot below the calculator must not show a tooltip
        if (Overlay.render((Screen) (Object) this, g)) ((ContainerScreenAccessor) this).frosch$hover(null);
    }
}
