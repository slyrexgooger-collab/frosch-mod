package de.slyrex.frosch.mixin;

import de.slyrex.frosch.cosmetic.EmoteLayer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Emotes move the arms, legs and the head of a player. Armor and capes use the same model, so they move too. */
@Mixin(PlayerModel.class)
public class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void frosch$emote(AvatarRenderState state, CallbackInfo ci) {
        EmoteLayer.hold(state, (PlayerModel) (Object) this);
    }
}
