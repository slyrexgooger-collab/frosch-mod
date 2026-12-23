package de.slyrex.frosch.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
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
    /** A slot below the calculator must not light up or show a tooltip. */
    @WrapMethod(method = "extractContents")
    private void frosch$contents(GuiGraphicsExtractor g, Operation<Void> draw) {
        if (Overlay.covered((Screen) (Object) this, g.mouseX(), g.mouseY())) g.extractWithoutMouse(() -> draw.call(g));
        else draw.call(g);
    }

    @Inject(method = "extractCarriedItem", at = @At("HEAD"))
    private void frosch$overlay(GuiGraphicsExtractor g, CallbackInfo ci) {
        Overlay.render((Screen) (Object) this, g);
    }
}
