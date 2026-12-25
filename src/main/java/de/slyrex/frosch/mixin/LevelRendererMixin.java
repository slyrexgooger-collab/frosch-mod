package de.slyrex.frosch.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.cosmetic.CosmeticLayer;
import de.slyrex.frosch.cosmetic.Ink;
import de.slyrex.frosch.cosmetic.KillShow;
import de.slyrex.frosch.cosmetic.TrailShow;
import de.slyrex.frosch.feature.Outline;
import de.slyrex.frosch.feature.Places;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Block outline: color and thickness. Kill effects, trails and the beams of the own places. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true)
    private int frosch$outlineColor(int color) {
        return Outline.color(color);
    }

    @ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true)
    private float frosch$outlineWidth(float width) {
        return Outline.width(width);
    }

    /** Before the players, so the rings around them lie on top. */
    @Inject(method = "submitEntities", at = @At("HEAD"))
    private void frosch$effects(PoseStack pose, LevelRenderState state, SubmitNodeCollector out, CallbackInfo ci) {
        Ink.begin();
        KillShow.submit(pose, out, state.cameraRenderState.pos);
        TrailShow.submit(pose, out, state.cameraRenderState.pos);
    }

    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void frosch$afterEntities(PoseStack pose, LevelRenderState state, SubmitNodeCollector out, CallbackInfo ci) {
        Places.submit(pose, out, state.cameraRenderState.pos);
        CosmeticLayer.drawn();
        Ink.end(pose, out);
    }
}
