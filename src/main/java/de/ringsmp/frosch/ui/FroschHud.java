package de.ringsmp.frosch.ui;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.Giveaway;
import de.ringsmp.frosch.feature.Kits;
import de.ringsmp.frosch.feature.Money;
import de.ringsmp.frosch.feature.Warnings;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Glass HUD panel: FPS, position, time, totems, giveaway, money, kit and armor. */
public final class FroschHud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    private record Row(ItemStack icon, String label, String value, int color) {
    }

    private FroschHud() {
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        FroschConfig c = FroschConfig.get();
        if (!c.hudEnabled || mc.options.hideGui || mc.player == null) return;
        if (mc.screen instanceof FroschScreen) return;

        List<Row> rows = new ArrayList<>();
        if (c.hudFps) {
            int fps = mc.getFps();
            rows.add(new Row(new ItemStack(Items.REDSTONE), "FPS", String.valueOf(fps),
                    fps >= 60 ? Gfx.ACCENT : fps >= 30 ? Gfx.GOLD : Gfx.RED));
        }
        if (c.hudCoords) {
            BlockPos p = mc.player.blockPosition();
            rows.add(new Row(new ItemStack(Items.COMPASS), "XYZ",
                    c.streamerMode ? "hidden" : p.getX() + "  " + p.getY() + "  " + p.getZ(), Gfx.TEXT));
        }
        if (c.hudClock) rows.add(new Row(new ItemStack(Items.CLOCK), "Time", LocalTime.now().format(CLOCK), Gfx.TEXT));
        if (c.hudTotems) {
            String v = Warnings.totemCount + (Warnings.ownTotemPops > 0 ? "  · " + Warnings.ownTotemPops + " popped" : "");
            rows.add(new Row(new ItemStack(Items.TOTEM_OF_UNDYING), "Totems", v, Warnings.totemCount > 0 ? Gfx.TEXT : Gfx.RED));
        }
        if (c.moneyHud && c.moneyTracker) {
            double net = Money.sessionIn - Money.sessionOut;
            rows.add(new Row(new ItemStack(Items.EMERALD), "Session", (net >= 0 ? "+" : "") + Money.fmt(net), net >= 0 ? Gfx.ACCENT : Gfx.RED));
        }
        List<Kits.Missing> missing = List.of();
        if (c.kitHud && c.kits.containsKey(c.activeKit)) {
            missing = Kits.missing();
            rows.add(new Row(new ItemStack(Items.CHEST), "Kit", missing.isEmpty() ? "complete ✔" : missing.size() + " missing",
                    missing.isEmpty() ? Gfx.ACCENT : Gfx.GOLD));
        }
        if (c.hudGiveaway) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime next = Giveaway.nextDraw(now);
            if (next != null) rows.add(new Row(new ItemStack(Items.GOLD_INGOT), c.giveawayPrize, Giveaway.countdown(now, next), Gfx.GOLD));
        }

        List<ItemStack> armor = new ArrayList<>();
        if (c.hudArmor) {
            for (int i = Warnings.ARMOR.length - 1; i >= 0; i--) {
                ItemStack s = mc.player.getItemBySlot(Warnings.ARMOR[i]);
                if (!s.isEmpty()) armor.add(s);
            }
        }
        if (rows.isEmpty() && armor.isEmpty()) return;

        // size
        int labelW = 0, valueW = 0;
        for (Row r : rows) {
            labelW = Math.max(labelW, Gfx.smallWidth(r.label()));
            valueW = Math.max(valueW, Gfx.widthBold(r.value()));
        }
        int innerW = Math.max(16 + 4 + labelW + 10 + valueW, armor.size() * 22);
        innerW = Math.max(innerW, 70);
        int boxW = innerW + 14;
        int headerH = 14;
        int missingRow = !missing.isEmpty() ? 14 : 0;
        int boxH = headerH + rows.size() * 13 + missingRow + (armor.isEmpty() ? 0 : 24) + 6;
        int sw = g.guiWidth(), sh = g.guiHeight();
        int x = (c.hudCorner == 1 || c.hudCorner == 3) ? sw - boxW - 5 : 5;
        int y = (c.hudCorner >= 2) ? sh - boxH - 5 : 5;

        Gfx.glass(g, x, y, x + boxW, y + boxH, 6, 0x9A0A1410, 0x26FFFFFF);
        // header
        FroschTheme.frog(g, x + 6, y + 4, 1);
        Gfx.small(g, "FROSCH", x + 21, y + 5, Gfx.ACCENT);
        g.fill(x + 6, y + headerH, x + boxW - 6, y + headerH + 1, 0x18FFFFFF);

        int ry = y + headerH + 3;
        for (Row r : rows) {
            g.pose().pushMatrix();
            g.pose().translate(x + 6, ry);
            g.pose().scale(0.625f, 0.625f);
            g.renderItem(r.icon(), 0, 0);
            g.pose().popMatrix();
            Gfx.small(g, r.label(), x + 20, ry + 2, Gfx.MUTED);
            Gfx.bold(g, r.value(), x + boxW - 7 - Gfx.widthBold(r.value()), ry + 1, r.color());
            ry += 13;
        }
        if (!missing.isEmpty()) {
            int ix = x + 20;
            for (int i = 0; i < Math.min(missing.size(), (boxW - 26) / 12); i++) {
                g.pose().pushMatrix();
                g.pose().translate(ix, ry);
                g.pose().scale(0.625f, 0.625f);
                g.renderItem(missing.get(i).stack(), 0, 0);
                g.pose().popMatrix();
                ix += 12;
            }
            ry += 14;
        }
        if (!armor.isEmpty()) {
            g.fill(x + 6, ry, x + boxW - 6, ry + 1, 0x18FFFFFF);
            int ax = x + 6;
            for (ItemStack s : armor) {
                g.renderItem(s, ax + 2, ry + 3);
                int pct = Warnings.percent(s);
                int col = pct > 50 ? Gfx.ACCENT : pct > 20 ? Gfx.GOLD : Gfx.RED;
                if (s.isDamageableItem()) {
                    Gfx.pill(g, ax + 1, ry + 20, ax + 19, ry + 22, 0x40FFFFFF);
                    Gfx.pill(g, ax + 1, ry + 20, ax + 1 + Math.max(2, 18 * pct / 100), ry + 22, col);
                }
                ax += 22;
            }
        }
    }
}
