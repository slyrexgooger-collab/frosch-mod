package de.slyrex.frosch.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.slyrex.frosch.feature.ItemInfo;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Shows what is inside a shulker box in its tooltip. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @ModifyReturnValue(method = "getTooltipImage", at = @At("RETURN"))
    private Optional<TooltipComponent> frosch$contents(Optional<TooltipComponent> image) {
        return image.isPresent() ? image : ItemInfo.contents((ItemStack) (Object) this);
    }
}
