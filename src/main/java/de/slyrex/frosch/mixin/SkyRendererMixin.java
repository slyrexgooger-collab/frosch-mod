package de.slyrex.frosch.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.feature.CustomSky;
import de.slyrex.frosch.feature.Looks;
import de.slyrex.frosch.feature.Performance;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void frosch$skyColor(ClientLevel level, float partialTick, Camera camera, SkyRenderState state, CallbackInfo ci) {
        state.skyColor = Looks.blendSky(state.skyColor);
        state.sunriseAndSunsetColor = Looks.blendSunset(state.sunriseAndSunsetColor);
    }

    // custom sky packs go over the sky color and the sunset, under the sun, moon and stars (as in OptiFine)
    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"))
    private void frosch$customSky(PoseStack poseStack, float sunAngle, float moonAngle, float starAngle, MoonPhase moonPhase,
                                  float rainBrightness, float starBrightness, CallbackInfo ci) {
        long from = Performance.start();
        CustomSky.render(sunAngle);
        Performance.stop(Performance.SKY, from);
    }
}
