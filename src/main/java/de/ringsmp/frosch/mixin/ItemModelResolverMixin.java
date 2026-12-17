package de.ringsmp.frosch.mixin;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import de.ringsmp.frosch.feature.ItemLooks;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers which item a render state shows, for the item model module. */
@Mixin(ItemModelResolver.class)
public abstract class ItemModelResolverMixin {
    @Inject(method = "updateForTopItem", at = @At("TAIL"))
    private void frosch$rememberItem(ItemStackRenderState state, ItemStack stack, ItemDisplayContext ctx,
                                     @Nullable Level level, @Nullable ItemOwner owner, int seed, CallbackInfo ci) {
        ((ItemLooks.Holder) state).frosch$setItem(stack.isEmpty() ? null : stack.getItem());
    }
}
