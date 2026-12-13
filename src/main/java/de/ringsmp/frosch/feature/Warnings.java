package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.FroschTheme;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Warnungen für die EIGENE Ausrüstung: Rüstung, Werkzeug, Totem-Zähler. */
public final class Warnings {
    public static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] ARMOR_NAMES = {"Helmet", "Chestplate", "Leggings", "Boots"};

    public static int ownTotemPops;
    public static int totemCount;
    private static final List<String> active = new ArrayList<>();
    private static final Set<String> warned = new HashSet<>();

    private Warnings() {
    }

    public static void tick(Minecraft mc) {
        active.clear();
        LocalPlayer p = mc.player;
        if (p == null) return;
        FroschConfig c = FroschConfig.get();

        int totems = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.is(Items.TOTEM_OF_UNDYING)) totems += s.getCount();
        }
        totemCount = totems;
        if (p.isDeadOrDying()) ownTotemPops = 0;

        if (c.armorWarn) {
            for (int i = 0; i < ARMOR.length; i++) {
                check("armor" + i, ARMOR_NAMES[i], p.getItemBySlot(ARMOR[i]), c.armorWarnPercent);
            }
        }
        if (c.toolWarn) {
            check("tool", "Tool", p.getMainHandItem(), c.toolWarnPercent);
        }
    }

    private static void check(String key, String name, ItemStack stack, int threshold) {
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            warned.remove(key);
            return;
        }
        int pct = percent(stack);
        if (pct <= threshold) {
            active.add(name + " almost broken: " + pct + "%");
            if (warned.add(key) && FroschConfig.get().warnSound) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ITEM_BREAK.value(), 1.2f, 0.6f));
            }
        } else {
            warned.remove(key);
        }
    }

    public static int percent(ItemStack stack) {
        int max = stack.getMaxDamage();
        if (max <= 0) return 100;
        return Math.round((max - stack.getDamageValue()) * 100f / max);
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (active.isEmpty() || mc.options.hideGui) return;
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        int y = g.guiHeight() / 2 - 40;
        for (String line : active) {
            int w = de.ringsmp.frosch.ui.Gfx.widthBold(line) + 18;
            int x = (g.guiWidth() - w) / 2;
            de.ringsmp.frosch.ui.Gfx.pill(g, x, y - 4, x + w, y + 11, blink ? 0xC0A01020 : 0xB00A1410);
            de.ringsmp.frosch.ui.Gfx.circle(g, x + 8, y + 3, 2, blink ? 0xFFFFFFFF : 0xFFFF6B6B);
            de.ringsmp.frosch.ui.Gfx.bold(g, line, x + 14, y, 0xFFFFFFFF);
            y += 18;
        }
    }
}
