package de.slyrex.frosch.mixin;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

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

    @Invoker("getHoveredSlot")
    SlotWidget frosch$hovered();
}
