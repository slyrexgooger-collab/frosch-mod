package de.slyrex.frosch.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.cosmetic.CosmeticLayer;
import de.slyrex.frosch.cosmetic.EmoteLayer;
import de.slyrex.frosch.cosmetic.EmotePlay;
import de.slyrex.frosch.cosmetic.TagShow;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Players wear hats, wings, buddies and auras, their names have a look, and they make emotes. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin<T extends Avatar & ClientAvatarEntity> extends LivingEntityRenderer<T, AvatarRenderState, PlayerModel> {
    protected AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void frosch$layer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        addLayer(new CosmeticLayer(this));
        addLayer(new EmoteLayer(this));
    }

    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("TAIL"))
    private void frosch$emote(AvatarRenderState state, PoseStack pose, float bodyRot, float scale, CallbackInfo ci) {
        EmoteLayer.place(state, pose);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void frosch$dress(Avatar avatar, AvatarRenderState state, float partial, CallbackInfo ci) {
        if (!(avatar instanceof AbstractClientPlayer player)) return;
        TagShow.dress(player, state, partial);
        CosmeticLayer.dress(player, state);
        EmotePlay.dress(player, state);
    }

    @Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"))
    private void frosch$sign(AvatarRenderState state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera, CallbackInfo ci) {
        TagShow.before(state, pose, out, camera.orientation);
    }

    @Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("RETURN"))
    private void frosch$signed(AvatarRenderState state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera, CallbackInfo ci) {
        pose.popPose();
    }
}
