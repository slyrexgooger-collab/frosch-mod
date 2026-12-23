package de.slyrex.frosch.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Where the inventory is on the screen and which slot the mouse is on. */
@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
    @Accessor("leftPos")
    int frosch$left();

    @Accessor("topPos")
    int frosch$top();

    @Accessor("imageWidth")
    int frosch$width();

    @Accessor("imageHeight")
    int frosch$height();

    @Accessor("hoveredSlot")
    Slot frosch$hovered();

    @Accessor("hoveredSlot")
    void frosch$hover(Slot slot);
}
