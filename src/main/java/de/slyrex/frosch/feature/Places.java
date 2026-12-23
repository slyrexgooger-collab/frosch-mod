package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Place;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Places the player saved, and the place of the last death. They only exist on this PC. */
public final class Places {
    private static final int DEATH = 0xFF7070;
    private static boolean wasDead;

    private Places() {
    }

    /** Every place in the current world or on the current server, newest first. */
    public static List<Place> here() {
        String world = Session.world();
        List<Place> out = new ArrayList<>();
        for (Place p : FroschConfig.get().places) if (p.world.equals(world)) out.add(0, p);
        return out;
    }

    /** Places the compass points to: switched on and in the same dimension. */
    public static List<Place> visible() {
        String world = Session.world(), dim = Session.dimension();
        List<Place> out = new ArrayList<>();
        for (Place p : FroschConfig.get().places) if (p.shown && p.world.equals(world) && p.dimension.equals(dim)) out.add(p);
        return out;
    }

    /** Saves where the player is standing right now. */
    public static Place add(String name, int color) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        BlockPos at = mc.player.blockPosition();
        Place p = new Place();
        p.name = name;
        p.x = at.getX();
        p.y = at.getY();
        p.z = at.getZ();
        p.world = Session.world();
        p.dimension = Session.dimension();
        p.color = color;
        p.time = System.currentTimeMillis();
        FroschConfig.get().places.add(p);
        FroschConfig.save();
        return p;
    }

    /** Remembers where the player died. */
    public static void tick(Minecraft mc) {
        boolean dead = mc.player != null && mc.player.isDeadOrDying();
        if (dead && !wasDead && FroschConfig.get().placesDeath) {
            String world = Session.world();
            FroschConfig.get().places.removeIf(p -> p.death && p.world.equals(world));
            Place p = add("Last death", DEATH);
            p.death = true;
            FroschConfig.save();
            String where = FroschConfig.get().streamerMode ? "Saved under Places." : p.x + "  " + p.y + "  " + p.z;
            Toasts.show("You died here", where, Icons.of(Items.RECOVERY_COMPASS));
            FroschClient.notify("You died. The place is saved in the menu under Tools, Places.", ChatFormatting.WHITE);
        }
        wasDead = dead;
    }

    // ---------- directions: 0 = north, 90 = east ----------

    /** Compass direction for the way a player looks. */
    public static float heading(float yaw) {
        return ((yaw + 180) % 360 + 360) % 360;
    }

    /** Compass direction from the player to a place. */
    public static float direction(Place p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return 0;
        double dx = p.x + 0.5 - mc.player.getX(), dz = p.z + 0.5 - mc.player.getZ();
        return (float) ((Math.toDegrees(Math.atan2(dx, -dz)) + 360) % 360);
    }

    /** Distance on the map, without the height. */
    public static double distance(Place p) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? 0 : Math.hypot(p.x + 0.5 - mc.player.getX(), p.z + 0.5 - mc.player.getZ());
    }

    public static String meters(double d) {
        return d < 1000 ? Math.round(d) + " m" : String.format("%.1f km", d / 1000);
    }
}
