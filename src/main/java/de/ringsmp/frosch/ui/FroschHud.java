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
    private static final ItemStack FPS = new ItemStack(Items.REDSTONE), XYZ = new ItemStack(Items.COMPASS),
            TIME = new ItemStack(Items.CLOCK), TOTEM = new ItemStack(Items.TOTEM_OF_UNDYING),
            MONEY = new ItemStack(Items.EMERALD), KIT = new ItemStack(Items.CHEST), GIFT = new ItemStack(Items.GOLD_INGOT);

    private record Row(ItemStack icon, String label, String value, int color) {
    }

    public record Layout(List<Row> rows, List<ItemStack> armor, List<Kits.Missing> missing, int w, int h) {
    }

    private FroschHud() {
    }

    public static Layout build(Minecraft mc) {
        FroschConfig c = FroschConfig.get();
        if (mc.player == null) return null;
        List<Row> rows = new ArrayList<>();
        if (c.hudFps) {
            int fps = mc.getFps();
            rows.add(new Row(FPS, "FPS", String.valueOf(fps), fps >= 60 ? Gfx.ACCENT : fps >= 30 ? Gfx.GOLD : Gfx.RED));
        }
        if (c.hudCoords) {
            BlockPos p = mc.player.blockPosition();
            rows.add(new Row(XYZ, "XYZ", c.streamerMode ? "hidden" : p.getX() + "  " + p.getY() + "  " + p.getZ(), Gfx.TEXT));
        }
        if (c.hudClock) rows.add(new Row(TIME, "Time", LocalTime.now().format(CLOCK), Gfx.TEXT));
        if (c.hudTotems) {
            String v = Warnings.totemCount + (Warnings.ownTotemPops > 0 ? "  · " + Warnings.ownTotemPops + " popped" : "");
            rows.add(new Row(TOTEM, "Totems", v, Warnings.totemCount > 0 ? Gfx.TEXT : Gfx.RED));
        }
        if (c.moneyHud && c.moneyTracker) {
            double net = Money.sessionIn - Money.sessionOut;
            rows.add(new Row(MONEY, "Session", (net >= 0 ? "+" : "") + Money.fmt(net), net >= 0 ? Gfx.ACCENT : Gfx.RED));
        }
        List<Kits.Missing> missing = List.of();
        if (c.kitHud && c.kits.containsKey(c.activeKit)) {
            missing = Kits.missing();
            rows.add(new Row(KIT, "Kit", missing.isEmpty() ? "complete" : missing.size() + " missing",
                    missing.isEmpty() ? Gfx.ACCENT : Gfx.GOLD));
        }
        if (c.hudGiveaway) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime next = Giveaway.nextDraw(now);
            if (next != null) rows.add(new Row(GIFT, c.giveawayPrize, Giveaway.countdown(now, next), Gfx.GOLD));
        }
        List<ItemStack> armor = new ArrayList<>();
        if (c.hudArmor) {
            for (int i = Warnings.ARMOR.length - 1; i >= 0; i--) {
                ItemStack s = mc.player.getItemBySlot(Warnings.ARMOR[i]);
                if (!s.isEmpty()) armor.add(s);
            }
        }
        if (rows.isEmpty() && armor.isEmpty()) return null;

        int labelW = 0, valueW = 0;
        for (Row r : rows) {
            labelW = Math.max(labelW, Gfx.smallWidth(r.label()));
            valueW = Math.max(valueW, Gfx.widthBold(r.value()));
        }
        int innerW = Math.max(Math.max(16 + 4 + labelW + 10 + valueW, armor.size() * 22), 70);
        int w = innerW + 14;
        int h = 14 + rows.size() * 13 + (missing.isEmpty() ? 0 : 14) + (armor.isEmpty() ? 0 : 24) + 6;
        return new Layout(rows, armor, missing, w, h);
    }

    public static int[] position(Layout l, int sw, int sh) {
        FroschConfig c = FroschConfig.get();
        int defX = (c.hudCorner == 1 || c.hudCorner == 3) ? sw - l.w() - 5 : 5;
        int defY = c.hudCorner >= 2 ? sh - l.h() - 5 : 5;
        return HudLayout.place(c.hudX, c.hudY, l.w(), l.h(), sw, sh, defX, defY);
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!FroschConfig.get().hudEnabled || mc.options.hideGui || mc.player == null) return;
        if (mc.screen instanceof FroschScreen || mc.screen instanceof HudEditorScreen) return;
        Layout l = build(mc);
        if (l == null) return;
        int[] p = position(l, g.guiWidth(), g.guiHeight());
        draw(g, l, p[0], p[1]);
    }

    public static void draw(GuiGraphics g, Layout l, int x, int y) {
        int boxW = l.w(), boxH = l.h();
        Gfx.glass(g, x, y, x + boxW, y + boxH, 6, 0xA0000000 | (Gfx.GLASS & 0xFFFFFF), 0x26FFFFFF);
        FroschTheme.frog(g, x + 6, y + 4, 1);
        Gfx.smallBold(g, "FROSCH", x + 21, y + 5, Gfx.ACCENT);
        g.fill(x + 6, y + 14, x + boxW - 6, y + 15, 0x18FFFFFF);

        int ry = y + 17;
        for (Row r : l.rows()) {
            Gfx.item(g, r.icon(), x + 6, ry, 10);
            Gfx.small(g, r.label(), x + 20, ry + 2, Gfx.MUTED);
            Gfx.bold(g, r.value(), x + boxW - 7 - Gfx.widthBold(r.value()), ry + 1, r.color());
            ry += 13;
        }
        if (!l.missing().isEmpty()) {
            int ix = x + 20;
            for (int i = 0; i < Math.min(l.missing().size(), (boxW - 26) / 12); i++) {
                Gfx.item(g, l.missing().get(i).stack(), ix, ry, 10);
                ix += 12;
            }
            ry += 14;
        }
        if (!l.armor().isEmpty()) {
            g.fill(x + 6, ry, x + boxW - 6, ry + 1, 0x18FFFFFF);
            int ax = x + 6;
            for (ItemStack s : l.armor()) {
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
