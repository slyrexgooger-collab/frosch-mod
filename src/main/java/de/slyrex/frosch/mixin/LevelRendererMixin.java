package de.slyrex.frosch.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.cosmetic.CosmeticLayer;
import de.slyrex.frosch.cosmetic.Ink;
import de.slyrex.frosch.cosmetic.KillShow;
import de.slyrex.frosch.cosmetic.TrailShow;
import de.slyrex.frosch.feature.Outline;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.phone.Cam;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Block outline: color and thickness. Kill effects, trails and the beams of the own places. The front camera of the phone. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow
    private double prevCamRotX;

    @Shadow
    private void applyFrustum(Frustum frustum) {
    }

    /**
     * The front camera is a few blocks away and looks back. If the game looked for the visible parts of the world
     * from there, they would be missing for the player for a moment. So it takes those it knows, in the other direction.
     */
    @Inject(method = "cullTerrain", at = @At("HEAD"), cancellable = true)
    private void frosch$frontParts(Camera camera, Frustum frustum, boolean spectator, CallbackInfo ci) {
        if (!Cam.drawsFront() || Cam.SODIUM) return;
        applyFrustum(LevelRenderer.offsetFrustum(frustum));
        prevCamRotX = Double.NaN;
        ci.cancel();
    }

    /** Water and glass stay sorted for the eyes of the player. */
    @Inject(method = "scheduleTranslucentSectionResort", at = @At("HEAD"), cancellable = true)
    private void frosch$frontSorting(Vec3 camera, CallbackInfo ci) {
        if (Cam.drawsFront()) ci.cancel();
    }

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
        // the friends in a video call do not have to know the own places
        if (!Cam.drawsFront()) Places.submit(pose, out, state.cameraRenderState.pos);
        CosmeticLayer.drawn();
        Ink.end(pose, out);
    }
}
