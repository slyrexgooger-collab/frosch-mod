package de.slyrex.frosch.mixin;

import de.slyrex.frosch.phone.Cam;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The camera of the Frog-Phone takes its pictures here, before the HUD and the screens are drawn. */
@Mixin(GameRenderer.class)
public abstract class WorldDrawnMixin {
    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void frosch$camera(CallbackInfo ci) {
        Cam.frame();
    }
}
