package de.slyrex.frosch.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Moments;
import de.slyrex.frosch.feature.Warnings;
import de.slyrex.frosch.feature.Zoom;
import de.slyrex.frosch.phone.Cam;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Counts the player's own totem pops, hides their animation if wanted, and zooms. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
    private void frosch$itemActivation(ItemStack stack, CallbackInfo ci) {
        if (!stack.is(Items.TOTEM_OF_UNDYING)) return;
        Warnings.ownTotemPops++;
        Moments.happened(Moments.Moment.TOTEM);
        if (!FroschConfig.get().totemAnimation) ci.cancel();
    }

    /** world is false for the hand, which keeps its size. The front camera of the phone does not zoom. */
    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    private float frosch$zoom(float fov, Camera camera, float partialTick, boolean world) {
        return world && !Cam.drawsFront() ? Zoom.fov(fov) : fov;
    }
}
