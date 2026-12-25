package de.slyrex.frosch.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import de.slyrex.frosch.feature.CustomSky;
import de.slyrex.frosch.feature.Looks;
import de.slyrex.frosch.feature.Performance;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.MoonPhase;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void frosch$skyColor(ClientLevel level, float partialTick, Camera camera, SkyRenderState state, CallbackInfo ci) {
        Vector3fc s = state.skyColor;
        int sky = Looks.blendSky(0xFF000000 | to255(s.x()) << 16 | to255(s.y()) << 8 | to255(s.z()));
        state.skyColor = new Vector3f((sky >> 16 & 255) / 255f, (sky >> 8 & 255) / 255f, (sky & 255) / 255f);
        Vector4fc u = state.sunriseAndSunsetColor;
        int sun = Looks.blendSunset(to255(u.w()) << 24 | to255(u.x()) << 16 | to255(u.y()) << 8 | to255(u.z()));
        state.sunriseAndSunsetColor = new Vector4f((sun >> 16 & 255) / 255f, (sun >> 8 & 255) / 255f, (sun & 255) / 255f, (sun >>> 24) / 255f);
    }

    private static int to255(float v) {
        return Math.round(Math.max(0, Math.min(1, v)) * 255);
    }

    // custom sky packs go over the sky color and the sunset, under the sun, moon and stars (as in OptiFine)
    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"))
    private void frosch$customSky(RenderPass pass, PoseStack poseStack, float sunAngle, float moonAngle, float starAngle, MoonPhase moonPhase,
                                  float rainBrightness, float starBrightness, CallbackInfo ci) {
        long from = Performance.start();
        CustomSky.render(pass, sunAngle);
        Performance.stop(Performance.SKY, from);
    }
}
