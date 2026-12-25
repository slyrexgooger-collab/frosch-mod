package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Performance;
import de.slyrex.frosch.ui.Anim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Remembers for a few seconds where the players walked, and draws their trails there. */
public final class TrailShow {
    private static final int MOST = 64;
    private static final double FAR = 48;

    /** The last steps of one player in the world, in a ring. */
    private static final class Walk {
        final double[] x = new double[MOST], y = new double[MOST], z = new double[MOST];
        final long[] time = new long[MOST];
        final float[] at = new float[MOST];
        final boolean[] ground = new boolean[MOST];
        int first, count;
        AbstractClientPlayer player;
        Thing thing;
        final Brush brush = new Brush();
        final Motion motion = new Motion();
        /** Where the painted trail begins, and when it was painted. */
        Vec3 origin = Vec3.ZERO;
        long painted;
        int light;
        /** How many others are nearer, and how many blocks the trail reaches away from the player. */
        int rank;
        double reach;

        int slot(int i) {
            return (first + i) % MOST;
        }

        /** What is too long ago disappears. */
        void forget(long now) {
            while (count > 0 && now - time[first] > thing.size() * 1.2e9f) {
                first = (first + 1) % MOST;
                count--;
            }
            reach = 0;
            for (int i = 0; i < count; i++) reach = Math.max(reach, player.distanceToSqr(x[slot(i)], y[slot(i)], z[slot(i)]));
            reach = Math.sqrt(reach);
        }

        void step(long now) {
            int last = slot(count + MOST - 1);
            double dx = player.getX() - x[last], dy = player.getY() - y[last], dz = player.getZ() - z[last], way = Math.sqrt(dx * dx + dy * dy + dz * dz);
            // teleported
            if (count > 0 && way > 12) count = 0;
            if (count > 0 && way < 0.05) return;
            if (count == MOST) {
                first = (first + 1) % MOST;
                count--;
            }
            int n = slot(count);
            x[n] = player.getX();
            y[n] = player.getY();
            z[n] = player.getZ();
            time[n] = now;
            at[n] = count == 0 ? 0 : at[last] + (float) way;
            ground[n] = player.onGround();
            count++;
        }

        /** What is left of the way, seen from the place where the player is in this frame. */
        void look(Vec3 here, long now, boolean ownEyes) {
            origin = here;
            Trail w = motion.trail;
            w.clear();
            int from = 0;
            // who falls down would see nothing but the own trail
            if (ownEyes) for (int i = 0; i < count; i++) {
                int k = slot(i);
                double dx = x[k] - here.x, dz = z[k] - here.z;
                if (y[k] - here.y > 1 && dx * dx + dz * dz < 4) from = i + 1;
            }
            for (int i = from; i < count; i++) {
                int k = slot(i);
                w.add((float) (x[k] - here.x) * 16, (float) (y[k] - here.y) * 16, (float) (z[k] - here.z) * 16, at[k], (now - time[k]) / 1e9f, ground[k]);
            }
            int k = slot(count - 1);
            float rest = (float) here.distanceTo(new Vec3(x[k], y[k], z[k]));
            // the last step was taken at the end of a tick, and the player is still on the way there
            if (w.count > 1 && at[k] - at[slot(count - 2)] > rest) w.count--;
            if (w.count > 0) w.add(0, 0, 0, w.at[w.count - 1] + (float) Math.sqrt(w.x[w.count - 1] * w.x[w.count - 1] + w.y[w.count - 1] * w.y[w.count - 1] + w.z[w.count - 1] * w.z[w.count - 1]) / 16, 0, ground[k]);
        }
    }

    private static final Map<UUID, Walk> WALKS = new HashMap<>();

    private TrailShow() {
    }

    /** Called every tick. */
    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            WALKS.clear();
            return;
        }
        long now = Anim.now();
        boolean effects = Outfits.effects(), calm = Performance.calm();
        for (AbstractClientPlayer p : mc.level.players()) {
            boolean own = p == mc.player;
            Outfit o = own ? Outfit.mine() : effects ? Outfits.of(p.getUUID()) : null;
            Thing thing = o == null || o.trail().isEmpty() ? null : o.thing(Slot.TRAIL);
            double far = own || thing == null ? 0 : Math.sqrt(p.distanceToSqr(mc.player));
            // who sneaks or is invisible wants to hide: then nothing stays behind
            if (thing == null || p.isInvisible() || p.isSpectator() || p.isDiscrete() || p.isPassenger() || p.isSleeping() || p.isDeadOrDying() || far > FAR) {
                if (!WALKS.isEmpty()) WALKS.remove(p.getUUID());
                continue;
            }
            // outside of the limits no new steps are added, and the rest of the trail ends by itself
            int rank = own ? 0 : CosmeticLayer.rankOf(p, far);
            boolean grows = rank >= 0 && !calm;
            Walk w = WALKS.get(p.getUUID());
            if (w == null) {
                if (!grows) continue;
                WALKS.put(p.getUUID(), w = new Walk());
                w.motion.trail = new Trail();
            }
            w.player = p;
            w.thing = thing;
            w.rank = Math.max(0, rank);
            w.motion.color = o.color();
            w.motion.style = o.style(Slot.TRAIL);
            w.forget(now);
            if (grows) w.step(now);
            BlockPos above = BlockPos.containing(p.getX(), p.getY() + 0.5, p.getZ());
            w.light = mc.level.getBrightness(LightLayer.BLOCK, above) << 4 | mc.level.getBrightness(LightLayer.SKY, above) << 20;
        }
        WALKS.values().removeIf(w -> w.player.isRemoved() || w.player.level() != mc.level);
    }

    /** Draws the trails together with the players and mobs. */
    public static void submit(PoseStack pose, SubmitNodeCollector out, Vec3 camera) {
        if (WALKS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        long now = Anim.now();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), t = Math.floorMod(now, 3_600_000_000_000L) / 1e9f;
        for (Walk w : WALKS.values()) {
            Vec3 here = w.player.getPosition(part);
            if (w.count == 0 || !CosmeticLayer.onScreen(here, w.reach + 2)) continue;
            long from = Performance.start();
            boolean own = w.player == mc.player;
            double far = here.distanceTo(camera);
            long age = now - w.painted, wait = own ? Performance.ownPause() : CosmeticLayer.pause(far, w.rank);
            if (age >= wait && (own || Rig.left > 0 || age > wait * 3)) {
                w.painted = now;
                w.look(here, now, own && mc.options.getCameraType().isFirstPerson());
                w.brush.rough = far > 12;
                w.brush.clear();
                if (w.motion.trail.count > 1) Rig.paint(w.thing, w.brush, t, w.motion);
                if (!own) Rig.left -= System.nanoTime() - from;
            }
            pose.pushPose();
            pose.translate(w.origin.x - camera.x, w.origin.y - camera.y, w.origin.z - camera.z);
            pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
            pose.translate(0, CosmeticLayer.lift(), 0);
            Ink.submit(pose, out, w.light, w.brush, own);
            pose.popPose();
            Performance.stop(own ? Performance.YOURS : Performance.OTHERS, from);
        }
    }
}
