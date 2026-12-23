package de.slyrex.frosch.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.cosmetic.KillShow;
import de.slyrex.frosch.feature.Outline;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Block outline: color and thickness. Kill effects. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @ModifyVariable(method = "submitHitOutline", at = @At("HEAD"), argsOnly = true)
    private int frosch$outlineColor(int color) {
        return Outline.color(color);
    }

    @ModifyVariable(method = "submitHitOutline", at = @At("HEAD"), argsOnly = true)
    private float frosch$outlineWidth(float width) {
        return Outline.width(width);
    }

    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void frosch$killEffects(PoseStack pose, LevelRenderState state, SubmitNodeCollector out, CallbackInfo ci) {
        KillShow.submit(pose, out, state.cameraRenderState.pos);
    }
}
