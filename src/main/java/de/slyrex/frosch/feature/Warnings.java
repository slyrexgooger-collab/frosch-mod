package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import net.minecraft.client.Minecraft;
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

/** Warnings about the player's own gear, and the totem counter. */
public final class Warnings {
    public static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] ARMOR_NAMES = {"Helmet", "Chestplate", "Leggings", "Boots"};

    public static int ownTotemPops;
    public static int totemCount;
    private static final List<String> active = new ArrayList<>();
    private static final Set<String> warned = new HashSet<>();

    private Warnings() {
    }

    /** Called twice a second. */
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
            for (int i = 0; i < ARMOR.length; i++) check("armor" + i, ARMOR_NAMES[i], p.getItemBySlot(ARMOR[i]), c.armorWarnPercent);
        }
        if (c.toolWarn) check("tool", "Tool", p.getMainHandItem(), c.toolWarnPercent);
    }

    private static void check(String key, String name, ItemStack stack, int threshold) {
        int pct = percent(stack);
        if (stack.isEmpty() || !stack.isDamageableItem() || pct > threshold) {
            warned.remove(key);
            return;
        }
        active.add(name + " almost broken: " + pct + " %");
        if (warned.add(key) && FroschConfig.get().warnSound) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ITEM_BREAK.value(), 1.2f, 0.6f));
        }
    }

    /** Durability that is left, in percent. */
    public static int percent(ItemStack stack) {
        int max = stack.getMaxDamage();
        return max <= 0 ? 100 : Math.round((max - stack.getDamageValue()) * 100f / max);
    }

    /** Red pills above the crosshair. */
    public static void draw(int screenW, int screenH) {
        float beat = 0.5f + 0.5f * (float) Math.sin(Anim.time() * 7), cx = screenW / 2f;
        int y = screenH / 2 - 44;
        for (String line : active) {
            float w = Gfx.measure(true, Gfx.BODY, line) + 28;
            Gfx.shadow(cx - w / 2, y, cx + w / 2, y + 16, 8, 6, Gfx.alpha(Gfx.RED, 0.45f * beat));
            Gfx.pill(cx - w / 2, y, cx + w / 2, y + 16, 0xD0000000 | Gfx.mix(0x2A0C0E, 0x7A1C22, beat));
            Icon.WARNING.draw(cx - w / 2 + 10, y + 8, 10, 0xFFFFFFFF);
            Gfx.bold(line, cx - w / 2 + 19, y + 4, 0xFFFFFFFF);
            y -= 20;
        }
    }
}
