package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.feature.Performance;
import de.slyrex.frosch.ui.Anim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Kill effects: they play where a player was beaten, always in the same size. Mobs never start one. */
public final class KillShow {
    /** Who hit somebody last, and when. */
    private record Hit(UUID by, long at) {
    }

    private static final class Show {
        final Brush brush = new Brush();
        final Motion motion = new Motion();
        final long start = Anim.now();
        Thing thing;
        Vec3 at;
        float yaw, heard;
        int light;
        boolean own;
        long painted;

        float time() {
            return (Anim.now() - start) / 1e9f;
        }
    }

    private static final int MOST = 5;
    private static final Map<Player, Hit> HITS = new WeakHashMap<>();
    private static final List<Show> SHOWS = new ArrayList<>();

    private KillShow() {
    }

    /** Somebody was hurt. */
    public static void hit(LivingEntity victim, DamageSource source) {
        if (!(victim instanceof Player loser) || !loser.level().isClientSide() || !(source.getEntity() instanceof Player p) || p == loser) return;
        HITS.put(loser, new Hit(p.getUUID(), Anim.millis()));
        if (loser == Minecraft.getInstance().player) Performance.fight();
    }

    /** You hit somebody. In the half second after the last damage the server says nothing about new hits, so it would miss the last one on somebody who burns. */
    public static InteractionResult attack(Player player, Level level, InteractionHand hand, Entity target, EntityHitResult at) {
        if (!level.isClientSide() || player.isSpectator()) return InteractionResult.PASS;
        Hits.attack(player);
        if (target instanceof Player victim) {
            HITS.put(victim, new Hit(player.getUUID(), Anim.millis()));
            Performance.fight();
        }
        return InteractionResult.PASS;
    }

    /** Somebody died: the last one who hit them within 5 seconds has won. */
    public static void died(LivingEntity victim) {
        if (!(victim instanceof Player)) return;
        Minecraft mc = Minecraft.getInstance();
        Hit h = victim.level().isClientSide() ? HITS.remove(victim) : null;
        long now = Anim.millis();
        // your own death is not a show, you would stand in the middle of it
        if (h == null || now - h.at > 5000 || mc.player == null || victim == mc.player) return;
        boolean mine = h.by.equals(mc.player.getUUID());
        if (mine) Hits.kill((Player) victim);
        Outfit o = mine ? Outfit.mine() : Outfits.effects() ? Outfits.of(h.by) : null;
        Thing thing = o == null ? null : o.thing(Slot.KILL);
        if (thing == null) return;
        play(thing, o.style(Slot.KILL), o.color(), victim.level(), victim.position(), victim, victim.level().getPlayerByUUID(h.by));
    }

    /** Shows an effect a few steps in front of the player. */
    public static void preview(Thing thing, int style) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        float yaw = mc.player.getYRot();
        Vec3 ahead = mc.player.position().add(-Curves.sin(yaw) * 6, 1, Curves.cos(yaw) * 6);
        play(thing, style, Outfit.mine().color(), mc.level, ahead, mc.player, mc.player);
    }

    private static void play(Thing thing, int style, int color, Level level, Vec3 at, Entity body, Entity winner) {
        // whoever died in the air close to the ground gets it on the ground
        HitResult ground = level.clip(new ClipContext(at.add(0, 0.2, 0), at.add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, body));
        Show s = new Show();
        s.thing = thing;
        s.motion.color = color;
        s.motion.style = style;
        s.at = ground.getType() == HitResult.Type.MISS ? at : ground.getLocation();
        s.yaw = winner == null ? 0 : (float) Math.toDegrees(Math.atan2(winner.getX() - at.x, winner.getZ() - at.z));
        BlockPos above = BlockPos.containing(s.at.x, s.at.y + 0.6, s.at.z);
        s.own = winner == Minecraft.getInstance().player;
        s.light = level.getBrightness(LightLayer.BLOCK, above) << 4 | level.getBrightness(LightLayer.SKY, above) << 20;
        while (SHOWS.size() >= MOST) SHOWS.removeFirst();
        SHOWS.add(s);
        sounds(s);
    }

    private static void sounds(Show s) {
        Minecraft mc = Minecraft.getInstance();
        float now = s.time() + 0.001f;
        if (FroschConfig.get().killSound && mc.level != null) {
            KillSounds.between(s.thing.id(), s.heard, now, c -> mc.level.playLocalSound(s.at.x, s.at.y + 1, s.at.z, c.sound(), SoundSource.PLAYERS, c.volume(), c.pitch(), false));
        }
        s.heard = now;
    }

    /** Called every tick. */
    public static void tick(Minecraft mc) {
        if (mc.level == null) SHOWS.clear();
        if (SHOWS.isEmpty()) return;
        SHOWS.removeIf(s -> s.time() >= s.thing.size());
        SHOWS.forEach(KillShow::sounds);
    }

    /** Draws the running effects together with the players and mobs. */
    public static void submit(PoseStack pose, SubmitNodeCollector out, Vec3 camera) {
        for (Show s : SHOWS) {
            float t = s.time();
            double far = s.at.distanceTo(camera);
            // the biggest ones reach ten blocks into the sky
            if (t >= s.thing.size() || far > 96 || !CosmeticLayer.onScreen(s.at, 11)) continue;
            long from = Performance.start(), now = Anim.now();
            if (now - s.painted >= (far < 16 ? Performance.ownPause() : CosmeticLayer.pause(far, 0))) {
                s.painted = now;
                s.brush.rough = far > 20;
                Rig.paint(s.thing, s.brush.clear().turnY(s.yaw), t, s.motion);
            }
            pose.pushPose();
            pose.translate(s.at.x - camera.x, s.at.y - camera.y, s.at.z - camera.z);
            pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
            pose.translate(0, CosmeticLayer.lift(), 0);
            Ink.submit(pose, out, s.light, s.brush, s.own);
            pose.popPose();
            Performance.stop(s.own ? Performance.YOURS : Performance.OTHERS, from);
        }
    }
}
