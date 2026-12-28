package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Kits;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.feature.Warnings;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Pal;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Panel with FPS, ping, position, time, totems, kit and armor. The own buddy sits on top of it. */
final class InfoPart extends HudPart {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final int ROW = 12, FROG = 8;
    private static final long WIDTH = Anim.id("infoWidth");
    private static final String NO_FROG = "info.frog";
    /** Colors of the style; any other number is a color itself. */
    private static final int PLAIN = 0, GOOD = 1, QUIET = 2;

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
        super("info", "Info panel", "FPS, position, time and more in one box", Group.BASICS, Items.PAINTING, 0, 0, 5, 3);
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
            rows.add(new Row(fps, "FPS", String.valueOf(n), n >= 60 ? GOOD : n >= 30 ? Gfx.GOLD : Gfx.RED));
        }
        if (c.hudPing) {
            int ms = Session.ping();
            rows.add(new Row(ping, "Ping", ms < 0 ? "-" : ms + " ms", ms < 0 ? QUIET : ms <= 80 ? GOOD : ms <= 180 ? Gfx.GOLD : Gfx.RED));
        }
        if (c.hudCoords) {
            BlockPos p = mc.player == null ? null : mc.player.blockPosition();
            rows.add(new Row(xyz, "XYZ", p == null ? "0  64  0" : c.streamerMode ? "hidden" : p.getX() + "  " + p.getY() + "  " + p.getZ(), PLAIN));
        }
        if (c.hudClock) rows.add(new Row(clock, "Time", LocalTime.now().format(CLOCK), PLAIN));
        if (c.hudSession) rows.add(new Row(session, "Playing", Session.time(), PLAIN));
        if (c.hudTotems) {
            String v = Warnings.totemCount + (Warnings.ownTotemPops > 0 ? " · " + Warnings.ownTotemPops + " popped" : "");
            rows.add(new Row(totem, "Totems", v, Warnings.totemCount > 0 ? PLAIN : Gfx.RED));
        }

        // last, because the missing items are shown below it
        if (c.kitHud && c.kits.containsKey(c.activeKit)) {
            missing = Kits.missing();
            rows.add(new Row(kit, "Kit", missing.isEmpty() ? "complete" : missing.size() + " missing", missing.isEmpty() ? GOOD : Gfx.GOLD));
        }
        if (c.hudArmor && mc.player != null) {
            for (int i = Warnings.ARMOR.length - 1; i >= 0; i--) {
                ItemStack s = mc.player.getItemBySlot(Warnings.ARMOR[i]);
                if (!s.isEmpty()) armor.add(s);
            }
        }
        float label = 0, value = 0;
        for (Row r : rows) {
            label = Math.max(label, measure(false, Gfx.SMALL, r.label));
            value = Math.max(value, measure(true, Gfx.BODY, r.value));
        }
        int w = Math.max(72, Math.max(Math.round(label + value) + (icons() ? 40 : 27), armor.size() * 21 + 9));
        // does not get narrower with every changing digit
        width = w > width || width - w > 6 ? w : width;
    }

    private static int frog() {
        return choice(NO_FROG) == 0 ? FROG : 0;
    }

    @Override
    public int width(boolean sample) {
        build();
        return Math.round(Anim.to(WIDTH, width, 16));
    }

    @Override
    public int height(boolean sample) {
        build();
        return frog() + 8 + Math.max(1, rows.size()) * ROW + (missing.isEmpty() ? 0 : 13) + (armor.isEmpty() ? 0 : 23);
    }

    private static int color(int c) {
        return c == PLAIN ? plain() : c == GOOD ? accent() : c == QUIET ? quiet() : c;
    }

    @Override
    protected void draw(boolean sample) {
        int width = width(sample), frog = frog(), y = frog + 4;
        box(0, frog, width, height(sample));
        if (frog > 0) Pal.draw(width - 21, -padding(), 1);
        if (rows.isEmpty() && armor.isEmpty()) write(false, Gfx.SMALL, "Empty", 8, y + 3, quiet());
        for (Row r : rows) {
            if (icons()) item(r.icon, 6, y + 1, 10);
            write(false, Gfx.SMALL, r.label, icons() ? 20 : 7, y + 3, quiet());
            right(true, Gfx.BODY, r.value, width - 7, y + 2, color(r.color));
            y += ROW;
        }
        if (!missing.isEmpty()) {
            for (int i = 0; i < Math.min(missing.size(), (width - 26) / 12); i++) item(missing.get(i).stack(), 20 + i * 12, y + 1, 10);
            y += 13;
        }
        int x = 6;
        for (ItemStack s : armor) {
            item(s, x + 1, y + 1, 16);
            GearParts.durability(s, x, y + 18, 18);
            x += 21;
        }
    }

    @Override
    public int options(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.toggle(x, y, w, "FPS", c.hudFps, v -> c.hudFps = v);
        y = Ui.toggle(x, y, w, "Ping", c.hudPing, v -> c.hudPing = v);
        y = Ui.toggle(x, y, w, "Coordinates", c.hudCoords, v -> c.hudCoords = v);
        y = Ui.toggle(x, y, w, "Clock", c.hudClock, v -> c.hudClock = v);
        y = Ui.toggle(x, y, w, "Time played", "How long you have been on this server", c.hudSession, v -> c.hudSession = v);
        y = Ui.toggle(x, y, w, "Totems", "Totems you carry, and how many of yours popped", c.hudTotems, v -> c.hudTotems = v);
        y = Ui.toggle(x, y, w, "Armor", c.hudArmor, v -> c.hudArmor = v);
        y = Ui.toggle(x, y, w, "Fight kit", "What is missing from the kit you picked", c.kitHud, v -> c.kitHud = v);
        return Ui.toggle(x, y, w, "Buddy on top", choice(NO_FROG) == 0, v -> choose(NO_FROG, v ? 0 : 1));
    }
}
