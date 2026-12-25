package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Remembers the player's own hits and kills for the mark at the crosshair, the combo and the kill
 * banner. Only what the server has confirmed counts, and nothing here tells how much health others have.
 */
public final class Hits {
    public static final int HIT = 0, CRIT = 1, KILL = 2;
    public static final String[] SOUNDS = {"None", "Ding", "Pling", "Bell", "Pop", "Crystal", "Frog"};
    private static final String[] SOUND_IDS = {"", "entity.arrow.hit_player", "block.note_block.pling", "block.note_block.bell", "entity.item.pickup", "block.amethyst_block.chime", "entity.frog.tongue"};
    /** Milliseconds: a combo is over after this time without a hit, and the next kill has to follow within the other one. */
    private static final long COMBO = 3000, MULTI = 10_000;

    private static long markAt, critAt, comboAt, killAt;
    private static int mark, combo, row, multi;
    private static String beaten = "";

    private Hits() {
    }

    // ---------- what happens ----------

    /** The player attacks something. If it lands as a critical hit is only known right now. */
    public static void attack(Player me) {
        if (me.getAttackStrengthScale(0.5f) > 0.9f && me.fallDistance > 0 && !me.onGround() && !me.onClimbable() && !me.isInWater() && !me.isPassenger() && !me.isMobilityRestricted() && !me.isSprinting()) critAt = Anim.millis();
    }

    /** The server says that somebody was hurt. */
    public static void hurt(LivingEntity victim, DamageSource source) {
        Player me = Minecraft.getInstance().player;
        if (me == null || !victim.level().isClientSide()) return;
        Entity by = source.getEntity();
        if (victim == me) {
            if (by != null && by != me) combo = 0;
            return;
        }
        if (by != me) return;
        long now = Anim.millis();
        // a sweep hits many at the same time, but it is one hit
        boolean same = now - comboAt < 60;
        if (!same) combo = now - comboAt < COMBO ? combo + 1 : 1;
        comboAt = now;
        boolean crit = now - critAt < 600;
        mark(crit ? CRIT : HIT);
        if (!same) Moments.happened(crit ? Moments.Moment.CRIT : Moments.Moment.HIT);
        critAt = 0;
        if (!same) play(FroschConfig.get().hitSound, 1 + 0.05f * Math.min(12, combo - 1));
    }

    /** The player has beaten another player. */
    public static void kill(Player victim) {
        long now = Anim.millis();
        multi = now - killAt < MULTI ? multi + 1 : 1;
        row++;
        killAt = now;
        beaten = victim.getName().getString();
        mark(KILL);
        play(FroschConfig.get().hitSound, 1.9f);
        Moments.happened(Moments.Moment.KILL, beaten);
    }

    private static void mark(int kind) {
        // the mark of a kill stays, even if the server tells the damage a moment later
        if (mark == KILL && kind != KILL && Anim.millis() - markAt < 500) return;
        mark = kind;
        markAt = Anim.millis();
    }

    /** Called every tick. */
    public static void tick(Minecraft mc) {
        if (mc.player != null && !mc.player.isDeadOrDying()) return;
        combo = row = multi = 0;
        if (mc.player == null) markAt = killAt = 0;
    }

    public static void play(int sound, float pitch) {
        int i = Math.floorMod(sound, SOUNDS.length);
        if (i == 0) return;
        SoundEvent s = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(SOUND_IDS[i]));
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(s), Math.min(2, pitch), FroschConfig.get().hitSoundVolume / 100f));
    }

    // ---------- what is shown ----------

    /** Seconds since the last hit or kill, and what it was. */
    public static float sinceMark() {
        return markAt == 0 ? 99 : (Anim.millis() - markAt) / 1000f;
    }

    public static int mark() {
        return mark;
    }

    /** Hits in a row without being hit. */
    public static int combo() {
        return Anim.millis() - comboAt < COMBO ? combo : 0;
    }

    /** What is left of the time for the next hit, 1 to 0. */
    public static float comboLeft() {
        return Anim.clamp(1 - (Anim.millis() - comboAt) / (float) COMBO);
    }

    public static float sinceKill() {
        return killAt == 0 ? 99 : (Anim.millis() - killAt) / 1000f;
    }

    /** Who was beaten last. */
    public static String beaten() {
        return beaten;
    }

    /** Kills shortly after each other. */
    public static int multi() {
        return multi;
    }

    /** Kills since the player's own last death. */
    public static int row() {
        return row;
    }
}
