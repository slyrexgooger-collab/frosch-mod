package de.slyrex.frosch.cosmetic;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** The sounds of the kill effects, made of Minecraft's own ones. */
public final class KillSounds {
    /** at: seconds after the start of the effect. */
    public record Cue(float at, SoundEvent sound, float volume, float pitch) {
    }

    private static final Map<String, List<Cue>> ALL = new HashMap<>();

    static {
        add("stomp", 0, SoundEvents.FROG_LONG_JUMP, 1, 0.6f);
        add("stomp", 0.34f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.8f);
        add("stomp", 0.36f, SoundEvents.SLIME_SQUISH, 1, 0.5f);
        add("stomp", 0.9f, SoundEvents.FROG_AMBIENT, 1, 0.65f);
        add("stomp", 2.02f, SoundEvents.FROG_LONG_JUMP, 1, 0.55f);

        add("slash", 0, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.4f);
        add("slash", 0.15f, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.1f);
        add("slash", 0.27f, SoundEvents.TRIDENT_RETURN, 1, 1.5f);
        add("slash", 0.3f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.3f);

        add("lightning", 0, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8f, 1.4f);
        add("lightning", 0.2f, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8f, 1.6f);
        add("lightning", 0.46f, SoundEvents.LIGHTNING_BOLT_IMPACT, 1, 0.9f);
        add("lightning", 0.46f, SoundEvents.LIGHTNING_BOLT_THUNDER, 1, 1.2f);

        for (int i = 0; i < 8; i++) add("blades", 0.1f + i * 0.085f, SoundEvents.TRIDENT_HIT_GROUND, 0.6f, 1 + i * 0.07f);
        add("blades", 1.05f, SoundEvents.MACE_SMASH_GROUND, 1, 0.8f);
        add("blades", 1.06f, SoundEvents.ANVIL_LAND, 0.35f, 1.3f);
        add("blades", 2.2f, SoundEvents.TRIDENT_RETURN, 0.8f, 1);

        add("dragon", 0, SoundEvents.ENDER_DRAGON_GROWL, 0.7f, 1.2f);
        for (int i = 0; i < 4; i++) add("dragon", 0.4f + i * 0.5f, SoundEvents.ENDER_DRAGON_FLAP, 0.8f, 0.8f);
        add("dragon", 1.7f, SoundEvents.FIRECHARGE_USE, 0.7f, 0.6f);

        add("blackhole", 0, SoundEvents.WARDEN_SONIC_CHARGE, 1, 0.75f);
        add("blackhole", 0.1f, SoundEvents.RESPAWN_ANCHOR_CHARGE, 1, 0.5f);
        add("blackhole", 1.1f, SoundEvents.ENDERMAN_TELEPORT, 0.8f, 0.5f);
        add("blackhole", 2.42f, SoundEvents.WARDEN_SONIC_BOOM, 0.9f, 1);

        add("meteor", 0, SoundEvents.GHAST_SHOOT, 1, 0.5f);
        add("meteor", 0.5f, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1, 0.8f);
        add("meteor", 0.5f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.7f);
        add("meteor", 0.9f, SoundEvents.FIRECHARGE_USE, 0.6f, 0.7f);

        add("ufo", 0, SoundEvents.BEACON_ACTIVATE, 1, 1.7f);
        add("ufo", 0.6f, SoundEvents.BEACON_POWER_SELECT, 1, 1.6f);
        add("ufo", 1.5f, SoundEvents.CONDUIT_ACTIVATE, 1, 1.7f);
        add("ufo", 2.4f, SoundEvents.BEACON_DEACTIVATE, 1, 1.7f);
        add("ufo", 2.75f, SoundEvents.ENDERMAN_TELEPORT, 0.8f, 0.7f);
        add("ufo", 3.25f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.8f);

        add("angel", 0, SoundEvents.BEACON_ACTIVATE, 0.8f, 1.3f);
        for (int i = 0; i < 6; i++) add("angel", 0.15f + i * 0.3f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, new float[]{0.75f, 0.94f, 1.12f, 1.5f, 1.33f, 1.5f}[i]);
        add("angel", 0.8f, SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 1, 0.9f);
        add("angel", 2.3f, SoundEvents.PLAYER_LEVELUP, 0.4f, 1.5f);

        add("tornado", 0, SoundEvents.BREEZE_INHALE, 1, 0.6f);
        add("tornado", 0.5f, SoundEvents.BREEZE_WHIRL, 1, 0.6f);
        add("tornado", 1.3f, SoundEvents.BREEZE_WHIRL, 1, 0.8f);
        add("tornado", 1.8f, SoundEvents.BREEZE_SHOOT, 1, 0.6f);

        add("ice", 0, SoundEvents.PLAYER_HURT_FREEZE, 1, 0.8f);
        add("ice", 0.1f, SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 0.8f);
        add("ice", 1.05f, SoundEvents.TURTLE_EGG_BREAK, 1, 1.4f);
        add("ice", 1.45f, SoundEvents.SPLASH_POTION_BREAK, 1, 0.7f);
        add("ice", 1.47f, SoundEvents.SPLASH_POTION_BREAK, 1, 1.2f);
        add("ice", 1.5f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.6f);

        for (int i = 0; i < 3; i++) add("grave", i * 0.17f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 1, 0.7f + i * 0.1f);
        add("grave", 0.6f, SoundEvents.PISTON_CONTRACT, 0.7f, 0.5f);
        add("grave", 1.1f, SoundEvents.BELL_BLOCK, 1, 0.55f);
        add("grave", 1.5f, SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 1, 0.8f);
        add("grave", 2.4f, SoundEvents.BELL_BLOCK, 0.7f, 0.55f);

        add("firework", 0, SoundEvents.FIREWORK_ROCKET_LAUNCH, 1, 1);
        add("firework", 0.62f, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1, 0.9f);
        add("firework", 0.85f, SoundEvents.FROG_AMBIENT, 1, 0.8f);
        for (int i = 0; i < 3; i++) add("firework", 1.12f + i * 0.25f, SoundEvents.FIREWORK_ROCKET_BLAST, 0.8f, 1 + i * 0.1f);
        add("firework", 1.7f, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.8f, 1.1f);

        add("jackpot", 0, SoundEvents.PLAYER_LEVELUP, 0.7f, 1.2f);
        for (int i = 0; i < 14; i++) add("jackpot", 0.1f + i * 0.12f, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.35f, 0.9f + 0.6f * Curves.rnd(i * 7 + 3));
        add("jackpot", 0.5f, SoundEvents.BELL_BLOCK, 0.7f, 1.7f);
        add("jackpot", 0.8f, SoundEvents.VILLAGER_CELEBRATE, 0.6f, 1.1f);

        for (int i = 0; i < 15; i++) add("frogs", 0.42f + i * 0.085f, SoundEvents.SLIME_SQUISH_SMALL, 0.5f, 0.8f + 0.7f * Curves.rnd(i * 5 + 1));
        for (int i = 0; i < 4; i++) add("frogs", 0.6f + i * 0.55f, SoundEvents.FROG_AMBIENT, 0.8f, 0.8f + 0.18f * i);
        add("frogs", 1.5f, SoundEvents.FROG_LONG_JUMP, 0.8f, 1.2f);

        add("confetti", 0, SoundEvents.FIREWORK_ROCKET_BLAST, 1, 1.4f);
        add("confetti", 0.05f, SoundEvents.PLAYER_LEVELUP, 0.6f, 1.6f);
        add("confetti", 0.25f, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.7f, 1.4f);

        add("anvil", 0, SoundEvents.PHANTOM_FLAP, 0.7f, 0.5f);
        add("anvil", 0.42f, SoundEvents.ANVIL_LAND, 1, 0.6f);
        add("anvil", 0.42f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.7f);
        add("anvil", 0.68f, SoundEvents.ANVIL_LAND, 0.4f, 0.9f);
        for (int i = 0; i < 4; i++) add("anvil", 1 + i * 0.28f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, 1.3f + (i % 2) * 0.3f);

        add("shark", 0.1f, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 0.8f, 1);
        add("shark", 0.8f, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1, 0.8f);
        add("shark", 1.3f, SoundEvents.EVOKER_FANGS_ATTACK, 1, 0.7f);
        add("shark", 1.86f, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1, 0.6f);

        add("reaper", 0, SoundEvents.BELL_BLOCK, 1, 0.5f);
        add("reaper", 0.1f, SoundEvents.WITHER_AMBIENT, 0.5f, 0.6f);
        add("reaper", 0.96f, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.6f);
        add("reaper", 1, SoundEvents.TRIDENT_RETURN, 0.9f, 0.7f);
        add("reaper", 1.25f, SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 1, 0.6f);
        add("reaper", 2.5f, SoundEvents.ENDERMAN_TELEPORT, 0.6f, 0.5f);

        add("kraken", 0, SoundEvents.SQUID_SQUIRT, 1, 0.6f);
        add("kraken", 0.15f, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1, 0.6f);
        add("kraken", 0.4f, SoundEvents.ELDER_GUARDIAN_CURSE, 0.35f, 0.7f);
        add("kraken", 0.95f, SoundEvents.SLIME_SQUISH, 1, 0.5f);
        add("kraken", 1.6f, SoundEvents.WARDEN_DIG, 0.7f, 1.4f);
        add("kraken", 2.3f, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1, 0.5f);

        add("tnt", 0.38f, SoundEvents.TNT_PRIMED, 1, 1);
        add("tnt", 1.45f, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1, 0.7f);
        add("tnt", 1.45f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.5f);

        add("glove", 0.05f, SoundEvents.PISTON_CONTRACT, 0.8f, 0.7f);
        add("glove", 0.45f, SoundEvents.PISTON_EXTEND, 1, 1.3f);
        add("glove", 0.62f, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.7f);
        add("glove", 0.62f, SoundEvents.GOAT_RAM_IMPACT, 1, 0.8f);
        add("glove", 0.7f, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.5f, 1.5f);
        add("glove", 1.4f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.9f);

        add("dust", 0.2f, SoundEvents.BRUSH_SAND_COMPLETED, 1, 0.8f);
        add("dust", 0.6f, SoundEvents.BRUSH_SAND_COMPLETED, 1, 0.65f);
        add("dust", 0.8f, SoundEvents.BREEZE_INHALE, 0.6f, 0.6f);
        add("dust", 1.1f, SoundEvents.BRUSH_SAND_COMPLETED, 0.8f, 0.55f);

        for (int i = 0; i < 3; i++) add("tree", 0.1f + i * 0.22f, SoundEvents.BONE_MEAL_USE, 1, 0.7f + i * 0.2f);
        for (int i = 0; i < 6; i++) add("tree", 0.6f + i * 0.3f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, new float[]{1.12f, 1.33f, 1.5f, 1.68f, 1.5f, 1.33f}[i]);
        add("tree", 2.4f, SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 0.8f, 1);

        for (int i = 0; i < 2; i++) add("gg", 0.4f + i * 0.28f, SoundEvents.MACE_SMASH_GROUND, 1, 1 + i * 0.2f);
        for (int i = 0; i < 2; i++) add("gg", 0.4f + i * 0.28f, SoundEvents.ANVIL_LAND, 0.35f, 1.5f + i * 0.3f);
        add("gg", 0.7f, SoundEvents.PLAYER_LEVELUP, 0.8f, 1.1f);
        add("gg", 0.72f, SoundEvents.FIREWORK_ROCKET_BLAST, 0.9f, 1.3f);
        add("gg", 1, SoundEvents.VILLAGER_CELEBRATE, 0.6f, 1.1f);
        add("gg", 1.2f, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.7f, 1.3f);
    }

    private KillSounds() {
    }

    private static void add(String effect, float at, SoundEvent sound, float volume, float pitch) {
        ALL.computeIfAbsent(effect, k -> new ArrayList<>()).add(new Cue(at, sound, volume, pitch));
    }

    /** All sounds of an effect that start between two times. */
    public static void between(String effect, float from, float to, Consumer<Cue> play) {
        for (Cue c : ALL.getOrDefault(effect, List.of())) if (c.at >= from && c.at < to) play.accept(c);
    }
}
