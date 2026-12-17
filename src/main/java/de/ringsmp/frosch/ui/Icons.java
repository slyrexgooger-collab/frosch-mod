package de.ringsmp.frosch.ui;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Item icons for menus, also on the title screen. */
public final class Icons {
    private Icons() {
    }

    public static ItemStack of(ItemLike like) {
        Item item = like.asItem();
        Holder.Reference<Item> holder = item.builtInRegistryHolder();
        if (holder.areComponentsBound()) return new ItemStack(item);
        // Since 26.1 items get their data only in a world. For an icon the model is enough.
        return new ItemStack(Holder.direct(item, DataComponentMap.builder()
                .set(DataComponents.ITEM_MODEL, holder.key().identifier()).build()));
    }
}
