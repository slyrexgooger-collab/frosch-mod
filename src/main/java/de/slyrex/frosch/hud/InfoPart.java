package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Kits;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.feature.Warnings;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Panel with FPS, ping, position, time, totems, kit and armor. A frog sits on top of it. */
final class InfoPart extends HudPart {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final int ROW = 12, FROG = 8;

    private record Row(ItemStack icon, String label, String value, int color) {
    }

    private final ItemStack fps = new ItemStack(Items.REDSTONE), ping = new ItemStack(Items.ENDER_PEARL), xyz = new ItemStack(Items.FILLED_MAP),
            clock = new ItemStack(Items.CLOCK), session = new ItemStack(Items.CAKE), totem = new ItemStack(Items.TOTEM_OF_UNDYING),
            kit = new ItemStack(Items.CHEST);
    private final List<Row> rows = new ArrayList<>();
    private final List<ItemStack> armor = new ArrayList<>();
    private List<Kits.Missing> missing = List.of();
    private int width;
    private long built;

    InfoPart() {
        super("info", "Info panel", 0, 0, 5, 3);
    }

    @Override
    public boolean on() {
        return FroschConfig.get().hudEnabled;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().hudEnabled = on;
    }

    @Override
    protected boolean filled() {
        build();
        return !rows.isEmpty() || !armor.isEmpty();
    }

    private void build() {
        long now = System.currentTimeMillis();
        if (now - built < 50) return;
        built = now;
        FroschConfig c = FroschConfig.get();
        Minecraft mc = Minecraft.getInstance();
        rows.clear();
        armor.clear();
        missing = List.of();
        if (c.hudFps) {
            int n = mc.getFps();
            rows.add(new Row(fps, "FPS", String.valueOf(n), n >= 60 ? Gfx.ACCENT : n >= 30 ? Gfx.GOLD : Gfx.RED));
        }
        if (c.hudPing) {
            int ms = Session.ping();
            rows.add(new Row(ping, "Ping", ms < 0 ? "-" : ms + " ms", ms < 0 ? Gfx.MUTED : ms <= 80 ? Gfx.ACCENT : ms <= 180 ? Gfx.GOLD : Gfx.RED));
        }
        if (c.hudCoords) {
            BlockPos p = mc.player == null ? null : mc.player.blockPosition();
            rows.add(new Row(xyz, "XYZ", p == null ? "0  64  0" : c.streamerMode ? "hidden" : p.getX() + "  " + p.getY() + "  " + p.getZ(), Gfx.TEXT));
        }
        if (c.hudClock) rows.add(new Row(clock, "Time", LocalTime.now().format(CLOCK), Gfx.TEXT));
        if (c.hudSession) rows.add(new Row(session, "Playing", Session.time(), Gfx.TEXT));
        if (c.hudTotems) {
            String v = Warnings.totemCount + (Warnings.ownTotemPops > 0 ? " · " + Warnings.ownTotemPops + " popped" : "");
            rows.add(new Row(totem, "Totems", v, Warnings.totemCount > 0 ? Gfx.TEXT : Gfx.RED));
        }

        // last, because the missing items are shown below it
        if (c.kitHud && c.kits.containsKey(c.activeKit)) {
            missing = Kits.missing();
            rows.add(new Row(kit, "Kit", missing.isEmpty() ? "complete" : missing.size() + " missing", missing.isEmpty() ? Gfx.ACCENT : Gfx.GOLD));
        }
        if (c.hudArmor && mc.player != null) {
            for (int i = Warnings.ARMOR.length - 1; i >= 0; i--) {
                ItemStack s = mc.player.getItemBySlot(Warnings.ARMOR[i]);
                if (!s.isEmpty()) armor.add(s);
            }
        }
        float label = 0, value = 0;
        for (Row r : rows) {
            label = Math.max(label, Gfx.measure(false, Gfx.SMALL, r.label));
            value = Math.max(value, Gfx.measure(true, Gfx.BODY, r.value));
        }
        int w = Math.max(72, Math.max(Math.round(label + value) + 40, armor.size() * 21 + 9));
        // does not get narrower with every changing digit
        width = w > width || width - w > 6 ? w : width;
    }

    @Override
    public int width(boolean sample) {
        build();
        return Math.round(Anim.to("infoWidth", width, 16));
    }

    @Override
    public int height(boolean sample) {
        build();
        return FROG + 8 + Math.max(1, rows.size()) * ROW + (missing.isEmpty() ? 0 : 13) + (armor.isEmpty() ? 0 : 23);
    }

    @Override
    protected void draw(boolean sample) {
        int width = width(sample);
        box(0, FROG, width, height(sample));
        Frog.draw(width - 21, 0, 1);
        int y = FROG + 4;
        if (rows.isEmpty() && armor.isEmpty()) Gfx.small("Empty", 8, y + 3, Gfx.MUTED);
        for (Row r : rows) {
            Gfx.item(r.icon, 6, y + 1, 10);
            Gfx.small(r.label, 20, y + 3, Gfx.MUTED);
            Gfx.text(true, Gfx.BODY, r.value, width - 7 - Gfx.measure(true, Gfx.BODY, r.value), y + 2, r.color);
            y += ROW;
        }
        if (!missing.isEmpty()) {
            for (int i = 0; i < Math.min(missing.size(), (width - 26) / 12); i++) Gfx.item(missing.get(i).stack(), 20 + i * 12, y + 1, 10);
            y += 13;
        }
        int x = 6;
        for (ItemStack s : armor) {
            Gfx.item(s, x + 1, y + 1, 16);
            if (s.isDamageableItem()) {
                float left = Warnings.percent(s) / 100f;
                Gfx.pill(x, y + 18, x + 18, y + 20, 0x40FFFFFF);
                Gfx.pill(x, y + 18, x + Math.max(2, 18 * left), y + 20, Gfx.health(left));
            }
            x += 21;
        }
    }
}
