package de.slyrex.frosch.feature;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Everything the item search can find about an item, in small letters. Every entry stands in a line of its own, with a line
 * break on both sides, so that whole entries can be found too. Only this class looks into Minecraft's items for the search.
 */
public record ItemWords(String names, String details, String mod, String tags, int count, List<ItemWords> inside) {
    /** Boxes can be in bundles and the other way around; nobody looks deeper than this. */
    private static final int DEEP = 2;

    public static ItemWords of(ItemStack stack) {
        return of(stack, DEEP);
    }

    private static ItemWords of(ItemStack stack, int deep) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        StringBuilder names = new StringBuilder("\n"), details = new StringBuilder("\n"), tags = new StringBuilder("\n");
        add(names, stack.getHoverName());
        add(names, stack.getItemName());
        // the id is the English name, which is found in every language of the game
        names.append(id.getPath().replace('_', ' ')).append('\n');
        enchantments(stack.getEnchantments(), details);
        enchantments(stack.get(DataComponents.STORED_ENCHANTMENTS), details);
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore != null) lore.lines().forEach(line -> add(details, line));
        stack.typeHolder().tags().forEach(t -> tags.append(t.location()).append('\n'));
        List<ItemWords> inside = new ArrayList<>();
        if (deep > 0) {
            ItemContainerContents box = stack.get(DataComponents.CONTAINER);
            if (box != null) box.nonEmptyItemCopyStream().filter(s -> !s.isEmpty()).forEach(s -> inside.add(of(s, deep - 1)));
            BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
            if (bundle != null) bundle.itemCopyStream().filter(s -> !s.isEmpty()).forEach(s -> inside.add(of(s, deep - 1)));
        }
        String mod = id.getNamespace(), title = FabricLoader.getInstance().getModContainer(mod).map(m -> m.getMetadata().getName()).orElse("");
        return new ItemWords(names.toString(), details.toString(), mod + "\n" + title.toLowerCase(Locale.ROOT), tags.toString(), stack.getCount(), inside);
    }

    /** "Sharpness V" and also "sharpness 5", because most people type it like that. */
    private static void enchantments(ItemEnchantments list, StringBuilder out) {
        if (list == null) return;
        for (Holder<Enchantment> e : list.keySet()) {
            int level = list.getLevel(e);
            String id = e.getRegisteredName();
            add(out, Enchantment.getFullname(e, level));
            out.append(e.value().description().getString().toLowerCase(Locale.ROOT)).append(' ').append(level).append('\n');
            out.append(id.substring(id.indexOf(':') + 1).replace('_', ' ')).append(' ').append(level).append('\n');
        }
    }

    private static void add(StringBuilder out, Component text) {
        out.append(text.getString().toLowerCase(Locale.ROOT)).append('\n');
    }
}
