package de.slyrex.frosch.mixin;

import de.slyrex.frosch.ui.Overlay;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.CharacterEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Letters and numbers typed while the calculator or the emoji picker lies on another screen. */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void frosch$typed(long window, CharacterEvent event, CallbackInfo ci) {
        if (Overlay.charTyped(event.codepoint())) ci.cancel();
    }
}
