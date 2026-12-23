package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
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

/** Kill effects: they play where somebody was beaten. */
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
        float yaw, size, heard;
        int light;

        float time() {
            return (Anim.now() - start) / 1e9f;
        }
    }

    private static final int MOST = 5;
    private static final Map<LivingEntity, Hit> HITS = new WeakHashMap<>();
    private static final List<Show> SHOWS = new ArrayList<>();
    private static long lastMob;

    private KillShow() {
    }

    /** Somebody was hurt. */
    public static void hit(LivingEntity victim, DamageSource source) {
        if (victim.level().isClientSide() && source.getEntity() instanceof Player p && p != victim) HITS.put(victim, new Hit(p.getUUID(), Anim.millis()));
    }

    /** You hit somebody. In the half second after the last damage the server says nothing about new hits, so it would miss the last one on somebody who burns. */
    public static InteractionResult attack(Player player, Level level, InteractionHand hand, Entity target, EntityHitResult at) {
        if (level.isClientSide() && !player.isSpectator() && target instanceof LivingEntity victim) HITS.put(victim, new Hit(player.getUUID(), Anim.millis()));
        return InteractionResult.PASS;
    }

    /** Somebody died: the last one who hit them within 5 seconds has won. */
    public static void died(LivingEntity victim) {
        Minecraft mc = Minecraft.getInstance();
        Hit h = victim.level().isClientSide() ? HITS.remove(victim) : null;
        long now = Anim.millis();
        // your own death is not a show, you would stand in the middle of it
        if (h == null || now - h.at > 5000 || mc.player == null || victim == mc.player) return;
        boolean mine = h.by.equals(mc.player.getUUID()), mob = !(victim instanceof Player);
        // others only show it for real fights; a mob farm shows it now and then
        if (mob && (!mine || !FroschConfig.get().killMobs || now - lastMob < 700)) return;
        Outfit o = mine ? Outfit.mine() : Outfits.effects() ? Outfits.of(h.by) : null;
        Thing thing = o == null ? null : o.thing(Slot.KILL);
        if (thing == null) return;
        if (mob) lastMob = now;
        play(thing, o.color(), victim.level(), victim.position(), victim, victim.level().getPlayerByUUID(h.by), Math.max(0.7f, Math.min(1.5f, victim.getBbHeight() / 1.8f)));
    }

    /** Shows an effect a few steps in front of the player. */
    public static void preview(Thing thing) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        float yaw = mc.player.getYRot();
        Vec3 ahead = mc.player.position().add(-Curves.sin(yaw) * 6, 1, Curves.cos(yaw) * 6);
        play(thing, Outfit.mine().color(), mc.level, ahead, mc.player, mc.player, 1);
    }

    private static void play(Thing thing, int color, Level level, Vec3 at, Entity body, Entity winner, float size) {
        // whoever died in the air close to the ground gets it on the ground
        HitResult ground = level.clip(new ClipContext(at.add(0, 0.2, 0), at.add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, body));
        Show s = new Show();
        s.thing = thing;
        s.motion.color = color;
        s.at = ground.getType() == HitResult.Type.MISS ? at : ground.getLocation();
        s.yaw = winner == null ? 0 : (float) Math.toDegrees(Math.atan2(winner.getX() - at.x, winner.getZ() - at.z));
        s.size = size;
        BlockPos above = BlockPos.containing(s.at.x, s.at.y + 0.6, s.at.z);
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
        SHOWS.removeIf(s -> s.time() >= s.thing.size());
        SHOWS.forEach(KillShow::sounds);
    }

    /** Draws the running effects together with the players and mobs. */
    public static void submit(PoseStack pose, SubmitNodeCollector out, Vec3 camera) {
        for (Show s : SHOWS) {
            double away = s.at.distanceTo(camera);
            // smaller from close up, so it never hides the rest of the fight
            float t = s.time(), near = (float) Math.min(1, (away - 1.4) / 3.6);
            if (t >= s.thing.size() || away > 96 || near < 0.02f) continue;
            s.thing.painter().paint(s.brush.clear().turnY(s.yaw), t, s.motion);
            pose.pushPose();
            pose.translate(s.at.x - camera.x, s.at.y - camera.y, s.at.z - camera.z);
            float scale = s.size * near / 16;
            pose.scale(scale, scale, scale);
            Ink.submit(pose, out, s.light, s.brush);
            pose.popPose();
        }
    }
}
