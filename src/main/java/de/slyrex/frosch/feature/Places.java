package de.slyrex.frosch.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Place;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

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

    /** Places that are shown while playing: switched on and in the same dimension. */
    public static List<Place> visible() {
        String world = Session.world(), dim = Session.dimension();
        List<Place> out = new ArrayList<>();
        for (Place p : FroschConfig.get().places) if (p.shown && p.world.equals(world) && p.dimension.equals(dim)) out.add(p);
        return out;
    }

    /** Marks and beams are in the world. In streamer mode they are not, everybody could follow them to the base. */
    public static boolean marked() {
        FroschConfig c = FroschConfig.get();
        return c.placesShow && !c.streamerMode;
    }

    /** A beam of light at every place. One that is far away stands in its direction, close enough to be seen. */
    public static void submit(PoseStack pose, SubmitNodeCollector out, Vec3 camera) {
        Minecraft mc = Minecraft.getInstance();
        if (!marked() || !FroschConfig.get().placesBeam || mc.level == null || mc.gui.hud.isHidden()) return;
        double most = Math.min(110, mc.options.getEffectiveRenderDistance() * 11);
        float time = Math.floorMod(mc.level.getGameTime(), 40) + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (Place p : visible()) {
            double dx = p.x + 0.5 - camera.x, dz = p.z + 0.5 - camera.z, far = Math.hypot(dx, dz);
            // it gets thin when you come close, so it is never in the way
            float r = (float) Math.max(0, Math.min(1, (far - 6) / 14));
            if (r == 0) continue;
            double near = Math.min(1, most / far);
            int bottom = near < 1 ? mc.level.getMinY() : p.y, height = mc.level.getMaxY() + 200 - bottom;
            pose.pushPose();
            pose.translate(dx * near - 0.5, -camera.y, dz * near - 0.5);
            BeaconRenderer.submitBeaconBeam(pose, out, BeaconRenderer.BEAM_LOCATION, 1, time, bottom, height, 0xFF000000 | p.color, 0.14f * r, 0.3f * r);
            pose.popPose();
        }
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
