package de.slyrex.frosch.feature;

import de.slyrex.frosch.Calc;
import de.slyrex.frosch.FroschConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.CommonColors;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Extra lines in item tooltips: durability, food, prices and what is inside a shulker box. */
public final class ItemInfo {
    /** The 27 slots of a shulker box, and its color. */
    public record Contents(List<ItemStack> items, int color) implements TooltipComponent {
    }

    private ItemInfo() {
    }

    public static void tooltip(ItemStack stack, List<Component> lines) {
        FroschConfig c = FroschConfig.get();
        if (c.ahPrices) AhPrices.tooltip(stack, lines);
        Optional<TooltipComponent> box = contents(stack);
        if (box.isPresent()) {
            // Minecraft lists the first five items as text, the picture shows all of them
            lines.removeIf(l -> l.getContents() instanceof TranslatableContents t
                    && (t.getKey().equals("item.container.item_count") || t.getKey().equals("item.container.more_items")));
            double sum = c.ahPrices ? AhPrices.value(((Contents) box.get()).items) : 0;
            if (sum > 0) lines.add(line("Contents: ", "about " + Money.fmt(sum), ChatFormatting.GOLD));
        }
        FoodProperties food = c.itemInfo ? stack.get(DataComponents.FOOD) : null;
        if (food != null) {
            lines.add(line("Food: ", String.format(Locale.ROOT, "%s drumsticks, %.1f saturation", Calc.formatShort(food.nutrition() / 2.0), food.saturation()), ChatFormatting.GREEN));
        }
        if (c.itemInfo && stack.isDamageableItem()) {
            int max = stack.getMaxDamage(), percent = Warnings.percent(stack);
            lines.add(line("Durability: ", max - stack.getDamageValue() + " / " + max + " (" + percent + " %)",
                    percent > 50 ? ChatFormatting.GREEN : percent > 20 ? ChatFormatting.YELLOW : ChatFormatting.RED));
        }
    }

    private static Component line(String label, String value, ChatFormatting color) {
        return Component.literal(label).withStyle(ChatFormatting.GRAY).append(Component.literal(value).withStyle(color));
    }

    /** What is inside a shulker box; empty for other items, empty boxes and when the preview is off. */
    public static Optional<TooltipComponent> contents(ItemStack stack) {
        if (!FroschConfig.get().shulkerPreview || !(stack.getItem() instanceof BlockItem b) || !(b.getBlock() instanceof ShulkerBoxBlock box)) return Optional.empty();
        ItemContainerContents inside = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
        inside.copyInto(items);
        if (items.stream().allMatch(ItemStack::isEmpty)) return Optional.empty();
        return Optional.of(new Contents(items, box.getColor() == null ? 0x976797 : CommonColors.TEXTURE_TINT_COLORS.pick(box.getColor()) & 0xFFFFFF));
    }
}
