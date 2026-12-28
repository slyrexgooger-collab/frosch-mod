package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Moments;
import de.slyrex.frosch.feature.Warnings;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Boxes;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Pal;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Parts of the HUD that are more than a line: the player's own armor, inventory and cooldowns, and a small buddy. */
final class GearParts {
    private static final Map<Item, Integer> COUNTS = new HashMap<>();
    private static long counted;

    private GearParts() {
    }

    /** How many of these items the player carries; looked up four times a second. */
    static int count(LocalPlayer me, Item... items) {
        long now = Anim.millis();
        if (now - counted > 250 || now < counted) {
            counted = now;
            COUNTS.clear();
            var inv = me.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (!s.isEmpty()) COUNTS.merge(s.getItem(), s.getCount(), Integer::sum);
            }
        }
        int n = 0;
        for (Item i : items) n += COUNTS.getOrDefault(i, 0);
        return n;
    }

    private static int choice(String id) {
        return FroschConfig.get().hud.choices.getOrDefault(id, 0);
    }

    static void durability(ItemStack s, float x, float y, float w) {
        if (!s.isDamageableItem()) return;
        float left = Warnings.percent(s) / 100f;
        Boxes.fill(x, y, x + w, y + 2, 1, 0x40FFFFFF);
        Boxes.fill(x, y, x + Math.max(2, w * left), y + 2, 1, Gfx.health(left));
    }

    /** The own armor with what is left of it, side by side or one below the other. */
    static final class Armor extends HudPart {
        private static final String[] LAYOUTS = {"Side by side", "Below each other", "With numbers"};
        private static final ItemStack[] SAMPLE = {Icons.of(Items.NETHERITE_HELMET), Icons.of(Items.NETHERITE_CHESTPLATE), Icons.of(Items.NETHERITE_LEGGINGS), Icons.of(Items.NETHERITE_BOOTS)};
        private final List<ItemStack> worn = new ArrayList<>();

        Armor() {
            super("armor", "Armor", "Your armor and what is left of it", Group.GEAR, Items.NETHERITE_CHESTPLATE, 0.5f, 1, 145, -4);
        }

        private List<ItemStack> worn(boolean sample) {
            worn.clear();
            LocalPlayer me = Minecraft.getInstance().player;
            if (me != null) for (int i = 0; i < Warnings.ARMOR.length; i++) {
                ItemStack s = me.getItemBySlot(Warnings.ARMOR[i]);
                if (!s.isEmpty()) worn.add(s);
            }
            if (worn.isEmpty() && sample) worn.addAll(List.of(SAMPLE));
            return worn;
        }

        @Override
        protected boolean filled() {
            return !worn(false).isEmpty();
        }

        @Override
        public int width(boolean sample) {
            return choice(id) == 0 ? worn(sample).size() * 20 + 6 : choice(id) == 1 ? 26 : 56;
        }

        @Override
        public int height(boolean sample) {
            return choice(id) == 0 ? 27 : worn(sample).size() * (choice(id) == 1 ? 22 : 18) + 5;
        }

        @Override
        protected void draw(boolean sample) {
            box(0, 0, width(sample), height(sample));
            float x = 4, y = 4;
            for (ItemStack s : worn(sample)) {
                item(s, x + 1, y, 16);
                if (choice(id) == 2) {
                    write(true, Gfx.BODY, Warnings.percent(s) + " %", x + 21, y + 4, Warnings.percent(s) > 30 ? plain() : Gfx.health(Warnings.percent(s) / 100f));
                    y += 18;
                    continue;
                }
                durability(s, x, y + 17, 18);
                if (choice(id) == 0) x += 20;
                else y += 22;
            }
        }

        @Override
        public int options(int x, int y, int w) {
            return Ui.choice(x, y, w, "Layout", LAYOUTS, choice(id), i -> {
                FroschConfig.get().hud.choices.put(id, i);
                FroschConfig.save();
            });
        }
    }

    /** The 27 slots of the own inventory without opening it. */
    static final class Backpack extends HudPart {
        Backpack() {
            super("inventory", "Inventory", "What is in your inventory, without opening it", Group.GEAR, Items.CHEST, 1, 0.5f, -5, 0);
        }

        @Override
        public int width(boolean sample) {
            return 9 * 18 + 8;
        }

        @Override
        public int height(boolean sample) {
            return 3 * 18 + 8;
        }

        @Override
        protected void draw(boolean sample) {
            box(0, 0, width(sample), height(sample));
            LocalPlayer me = Minecraft.getInstance().player;
            for (int i = 0; i < 27; i++) {
                float x = 5 + i % 9 * 18, y = 5 + i / 9 * 18;
                ItemStack s = me == null ? ItemStack.EMPTY : me.getInventory().getItem(9 + i);
                if (s.isEmpty()) {
                    Boxes.fill(x, y, x + 16, y + 16, 3, Gfx.WELL);
                    continue;
                }
                Gfx.item(s, x, y, 16);
                if (s.getCount() > 1) Gfx.text(true, Gfx.SMALL, "" + s.getCount(), x + 17 - Gfx.measure(true, Gfx.SMALL, "" + s.getCount()), y + 10, 0xFFFFFFFF);
                else if (s.isDamaged()) durability(s, x + 1, y + 14, 14);
            }
        }
    }

    /** Items of the hotbar that cannot be used yet, and how long that takes. */
    static final class Cooldowns extends HudPart {
        private final List<ItemStack> waiting = new ArrayList<>();

        Cooldowns() {
            super("cooldowns", "Item cooldowns", "Pearls, shield and others while you have to wait", Group.FIGHT, Items.ENDER_PEARL, 0.5f, 0.5f, 0, 34);
        }

        private List<ItemStack> waiting(boolean sample) {
            waiting.clear();
            LocalPlayer me = Minecraft.getInstance().player;
            if (me != null) for (int i = 0; i < 10; i++) {
                ItemStack s = i == 9 ? me.getOffhandItem() : me.getInventory().getItem(i);
                if (s.isEmpty() || !me.getCooldowns().isOnCooldown(s) || waiting.stream().anyMatch(w -> w.is(s.getItem()))) continue;
                waiting.add(s);
            }
            if (waiting.isEmpty() && sample) waiting.add(icon());
            return waiting;
        }

        @Override
        protected boolean filled() {
            return !waiting(false).isEmpty();
        }

        @Override
        public int width(boolean sample) {
            return waiting(sample).size() * 22 + 4;
        }

        @Override
        public int height(boolean sample) {
            return 27;
        }

        @Override
        protected void draw(boolean sample) {
            LocalPlayer me = Minecraft.getInstance().player;
            box(0, 0, width(sample), 27);
            float x = 5;
            for (ItemStack s : waiting(sample)) {
                float left = me == null || sample && !me.getCooldowns().isOnCooldown(s) ? 0.4f : me.getCooldowns().getCooldownPercent(s, 0);
                item(s, x, 4, 16);
                Boxes.fill(x - 1, 22, x + 17, 24, 1, 0x40FFFFFF);
                Boxes.fill(x - 1, 22, x - 1 + Math.max(2, 18 * (1 - left)), 24, 1, accent());
                x += 22;
            }
        }
    }

    /** How strong the next hit is, as a bar. It is only there while the hit is not ready. */
    static final class Swing extends HudPart {
        Swing() {
            super("swing", "Attack bar", "How strong your next hit is", Group.FIGHT, Items.IRON_SWORD, 0.5f, 0.5f, 0, 22);
        }

        private static float ready() {
            LocalPlayer me = Minecraft.getInstance().player;
            return me == null ? 1 : me.getAttackStrengthScale(0);
        }

        @Override
        protected boolean filled() {
            return ready() < 1;
        }

        @Override
        protected boolean boxed() {
            return false;
        }

        @Override
        public int width(boolean sample) {
            return 44;
        }

        @Override
        public int height(boolean sample) {
            return 4;
        }

        @Override
        protected void draw(boolean sample) {
            float s = ready() < 1 || !sample ? ready() : 0.7f;
            Boxes.fill(0, 0, 44, 4, 2, 0x80000000);
            Boxes.fill(0, 0, Math.max(4, 44 * s), 4, 2, s > 0.9f ? accent() : Gfx.alpha(accent(), 0.65f));
        }
    }

    /** The own clicks per second, left and right. */
    static final class Clicks extends HudPart {
        Clicks() {
            super("cps", "Clicks", "Your clicks per second, left and right", Group.FIGHT, Items.STONE_BUTTON, 1, 0, -5, 140);
        }

        @Override
        public int width(boolean sample) {
            return 62;
        }

        @Override
        public int height(boolean sample) {
            return 16;
        }

        @Override
        protected void draw(boolean sample) {
            box(0, 0, 62, 16);
            String s = KeysPart.clicks(false) + " | " + KeysPart.clicks(true);
            write(false, Gfx.SMALL, "CPS", 6, 5, quiet());
            right(true, Gfx.BODY, s, 56, 4, plain());
        }
    }

    /** The buddy, small and without a word: it only hops when something happens to the player. */
    static final class SmallBuddy extends HudPart {
        SmallBuddy() {
            super("frog", "Small buddy", "Hops when something happens to you", Group.FUN, Items.LILY_PAD, 0.5f, 1, -138, -3);
            Moments.listen((m, text) -> {
                if (m == Moments.Moment.KILL || m == Moments.Moment.LEVEL_UP || m == Moments.Moment.TASK || m == Moments.Moment.RECORD) Anim.kick(Anim.id("hudFrog"), 210);
                else if (m == Moments.Moment.CRIT || m == Moments.Moment.EAT || m == Moments.Moment.MESSAGE || m == Moments.Moment.TIMER || m == Moments.Moment.TOTEM) Anim.kick(Anim.id("hudFrog"), 130);
            });
        }

        @Override
        protected boolean boxed() {
            return false;
        }

        @Override
        public int width(boolean sample) {
            return 24;
        }

        @Override
        public int height(boolean sample) {
            return 22;
        }

        @Override
        protected void draw(boolean sample) {
            float hop = Math.max(0, Anim.spring(Anim.id("hudFrog"), 0, 260, 9));
            Pal.draw(0, 6 - 0.4f * hop, 1.5f);
        }
    }
}
