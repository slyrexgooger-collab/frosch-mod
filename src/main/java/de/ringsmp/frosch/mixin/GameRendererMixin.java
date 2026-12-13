package de.ringsmp.frosch.mixin;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Warnings;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Eigener Totem-Pop: zählen und Animation optional ausblenden. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
    private void frosch$itemActivation(ItemStack stack, CallbackInfo ci) {
        if (stack.is(Items.TOTEM_OF_UNDYING)) {
            Warnings.ownTotemPops++;
            if (!FroschConfig.get().totemAnimation) ci.cancel();
        }
    }
}
