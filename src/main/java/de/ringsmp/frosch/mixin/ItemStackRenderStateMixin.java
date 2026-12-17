package de.ringsmp.frosch.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.ringsmp.frosch.feature.ItemLooks;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the own size and position of the item model module. */
@Mixin(ItemStackRenderState.class)
public abstract class ItemStackRenderStateMixin implements ItemLooks.Holder {

    @Shadow
    ItemDisplayContext displayContext;
    @Unique
    private Item frosch$item;
    @Unique
    private boolean frosch$pushed;

    @Override
    public void frosch$setItem(Item item) {
        frosch$item = item;
    }

    @Inject(method = "clear", at = @At("TAIL"))
    private void frosch$clear(CallbackInfo ci) {
        frosch$item = null;
    }

    @Inject(method = "submit", at = @At("HEAD"))
    private void frosch$before(PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, int outline, CallbackInfo ci) {
        frosch$pushed = ItemLooks.apply(frosch$item, displayContext, pose);
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void frosch$after(PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, int outline, CallbackInfo ci) {
        if (frosch$pushed) pose.popPose();
        frosch$pushed = false;
    }
}
