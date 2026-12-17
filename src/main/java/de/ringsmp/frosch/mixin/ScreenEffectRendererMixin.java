package de.ringsmp.frosch.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Feuer-Overlay: normal, niedrig oder aus. */
@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
    private static void frosch$fireHead(PoseStack pose, SubmitNodeCollector buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
        int mode = FroschConfig.get().fireOverlay;
        if (mode == 2) {
            ci.cancel();
        } else if (mode == 1) {
            pose.pushPose();
            pose.translate(0.0F, -0.3F, 0.0F);
        }
    }

    @Inject(method = "submitFire", at = @At("RETURN"))
    private static void frosch$fireReturn(PoseStack pose, SubmitNodeCollector buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
        if (FroschConfig.get().fireOverlay == 1) pose.popPose();
    }
}
