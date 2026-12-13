package de.ringsmp.frosch.mixin;

import de.ringsmp.frosch.feature.Looks;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Inject(method = "computeFogColor", at = @At("RETURN"))
    private void frosch$fogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darken,
                                 CallbackInfoReturnable<Vector4f> cir) {
        if (camera.getFluidInCamera() == FogType.NONE && cir.getReturnValue() != null) Looks.blendFog(cir.getReturnValue());
    }
}
