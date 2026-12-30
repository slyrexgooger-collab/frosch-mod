package de.slyrex.frosch.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.slyrex.frosch.feature.Zoom;
import de.slyrex.frosch.ui.Overlay;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zoom: a slower mouse, and the wheel changes how close it is. And the overlays notice where somebody clicks. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void frosch$turn(LocalPlayer player, double x, double y, Operation<Void> turn) {
        double k = Zoom.mouse();
        turn.call(player, x * k, y * k);
    }

    @Inject(method = "onButton", at = @At("HEAD"))
    private void frosch$button(long window, MouseButtonInfo button, int action, CallbackInfo ci) {
        if (action == 1) Overlay.mouseDown();
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void frosch$scroll(long window, double x, double y, CallbackInfo ci) {
        if (Zoom.scroll(y)) ci.cancel();
    }
}
