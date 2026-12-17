package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.ui.Icons;
import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fight kit checklist: save what you carry as a kit, then see what is missing.
 * Only reads your own inventory - it never moves, picks up or buys items.
 */
public final class Kits {
    public record Missing(ItemStack stack, int have, int need) {
    }

    private Kits() {
    }

    public static Map<String, Integer> current() {
        Map<String, Integer> out = new LinkedHashMap<>();
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return out;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.isEmpty()) continue;
            String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
            out.merge(id, s.getCount(), Integer::sum);
        }
        return out;
    }

    public static void saveCurrent(String name) {
        Map<String, Integer> inv = current();
        if (inv.isEmpty() || name.isBlank()) return;
        FroschConfig c = FroschConfig.get();
        c.kits.put(name.trim(), inv);
        c.activeKit = name.trim();
        FroschConfig.save();
    }

    public static Item item(String id) {
        Identifier rl = Identifier.tryParse(id);
        if (rl == null) return Items.BARRIER;
        return BuiltInRegistries.ITEM.getValue(rl);
    }

    /** Missing items of the active kit (empty if nothing missing or no kit). */
    public static List<Missing> missing() {
        List<Missing> list = new ArrayList<>();
        FroschConfig c = FroschConfig.get();
        Map<String, Integer> kit = c.kits.get(c.activeKit);
        if (kit == null) return list;
        Map<String, Integer> have = new HashMap<>(current());
        for (Map.Entry<String, Integer> e : kit.entrySet()) {
            int h = have.getOrDefault(e.getKey(), 0);
            if (h < e.getValue()) list.add(new Missing(Icons.of(item(e.getKey())), h, e.getValue()));
        }
        return list;
    }

    public static int total(Map<String, Integer> kit) {
        int n = 0;
        for (int v : kit.values()) n += v;
        return n;
    }
}
