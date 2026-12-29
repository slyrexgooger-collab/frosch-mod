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
        add("stomp", 0.98f, SoundEvents.FROG_TONGUE, 1, 0.7f);
        add("stomp", 1.25f, SoundEvents.FROG_EAT, 1, 0.7f);
        add("stomp", 1.6f, SoundEvents.FROG_AMBIENT, 1, 0.65f);
        add("stomp", 2.05f, SoundEvents.FROG_LONG_JUMP, 1, 0.55f);

        add("slash", 0.09f, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.4f);
        add("slash", 0.19f, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.1f);
        add("slash", 0.54f, SoundEvents.TRIDENT_HIT_GROUND, 0.4f, 1.9f);
        add("slash", 0.56f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.3f);
        add("slash", 0.6f, SoundEvents.TRIDENT_RETURN, 0.8f, 1.5f);

        add("lightning", 0.16f, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8f, 1.4f);
        add("lightning", 0.36f, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8f, 1.6f);
        add("lightning", 0.6f, SoundEvents.LIGHTNING_BOLT_IMPACT, 1, 0.9f);
        add("lightning", 0.6f, SoundEvents.LIGHTNING_BOLT_THUNDER, 1, 1.2f);
        add("lightning", 1.25f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 1, 0.8f);

        for (int i = 0; i < 8; i++) add("blades", 0.42f + i * 0.07f, SoundEvents.TRIDENT_HIT_GROUND, 0.6f, 1 + i * 0.07f);
        add("blades", 1.12f, SoundEvents.MACE_SMASH_GROUND, 1, 0.8f);
        add("blades", 1.13f, SoundEvents.ANVIL_LAND, 0.35f, 1.3f);
        add("blades", 2.2f, SoundEvents.TRIDENT_RETURN, 0.8f, 1);

        add("dragon", 0.2f, SoundEvents.MACE_SMASH_GROUND, 0.9f, 0.6f);
        add("dragon", 0.26f, SoundEvents.ENDER_DRAGON_GROWL, 0.7f, 1.2f);
        add("dragon", 0.75f, SoundEvents.ENDER_DRAGON_FLAP, 0.7f, 0.9f);
        add("dragon", 1.32f, SoundEvents.FIRECHARGE_USE, 0.8f, 0.6f);
        add("dragon", 1.4f, SoundEvents.GHAST_SHOOT, 0.7f, 0.5f);
        for (int i = 0; i < 3; i++) add("dragon", 2.05f + i * 0.35f, SoundEvents.ENDER_DRAGON_FLAP, 0.8f - i * 0.2f, 0.8f);

        add("blackhole", 0, SoundEvents.WARDEN_SONIC_CHARGE, 1, 0.75f);
        add("blackhole", 0.12f, SoundEvents.RESPAWN_ANCHOR_CHARGE, 1, 0.5f);
        add("blackhole", 1.15f, SoundEvents.ENDERMAN_TELEPORT, 0.8f, 0.5f);
        add("blackhole", 2.12f, SoundEvents.BREEZE_INHALE, 0.9f, 1.4f);
        add("blackhole", 2.42f, SoundEvents.WARDEN_SONIC_BOOM, 0.9f, 1);

        add("meteor", 0, SoundEvents.GHAST_SHOOT, 1, 0.5f);
        add("meteor", 0.5f, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1, 0.8f);
        add("meteor", 0.5f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.7f);
        add("meteor", 0.9f, SoundEvents.FIRECHARGE_USE, 0.6f, 0.7f);
        add("meteor", 1.85f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 1, 0.7f);

        add("ufo", 0, SoundEvents.BEACON_ACTIVATE, 1, 1.7f);
        add("ufo", 0.55f, SoundEvents.BEACON_POWER_SELECT, 1, 1.6f);
        add("ufo", 1.3f, SoundEvents.CONDUIT_ACTIVATE, 1, 1.7f);
        add("ufo", 2.28f, SoundEvents.SLIME_SQUISH_SMALL, 1, 1.2f);
        add("ufo", 2.36f, SoundEvents.BEACON_DEACTIVATE, 1, 1.7f);
        add("ufo", 2.72f, SoundEvents.ENDERMAN_TELEPORT, 0.8f, 0.7f);
        add("ufo", 3.12f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.8f);

        add("angel", 0, SoundEvents.BEACON_ACTIVATE, 0.8f, 1.3f);
        for (int i = 0; i < 3; i++) add("angel", 0.55f + i * 0.64f, SoundEvents.PHANTOM_FLAP, 0.6f, 1.2f);
        for (int i = 0; i < 6; i++) add("angel", 0.7f + i * 0.28f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, new float[]{0.75f, 0.94f, 1.12f, 1.5f, 1.33f, 1.5f}[i]);
        add("angel", 0.8f, SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 1, 0.9f);
        add("angel", 2.45f, SoundEvents.PLAYER_LEVELUP, 0.4f, 1.5f);

        add("tornado", 0, SoundEvents.BREEZE_INHALE, 1, 0.6f);
        add("tornado", 0.4f, SoundEvents.BREEZE_WHIRL, 1, 0.6f);
        add("tornado", 1.2f, SoundEvents.BREEZE_WHIRL, 1, 0.8f);
        add("tornado", 1.75f, SoundEvents.BREEZE_SHOOT, 1, 0.6f);
        add("tornado", 2.4f, SoundEvents.BRUSH_SAND_COMPLETED, 0.8f, 0.8f);

        add("ice", 0, SoundEvents.PLAYER_HURT_FREEZE, 1, 0.8f);
        add("ice", 0.1f, SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 0.8f);
        add("ice", 0.95f, SoundEvents.TURTLE_EGG_BREAK, 1, 1.4f);
        add("ice", 1.2f, SoundEvents.TURTLE_EGG_BREAK, 1, 1.2f);
        add("ice", 1.45f, SoundEvents.SPLASH_POTION_BREAK, 1, 0.7f);
        add("ice", 1.47f, SoundEvents.SPLASH_POTION_BREAK, 1, 1.2f);
        add("ice", 1.55f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.6f);

        for (int i = 0; i < 2; i++) add("grave", 0.28f + i * 0.16f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 1, 0.7f + i * 0.1f);
        add("grave", 0.66f, SoundEvents.MACE_SMASH_GROUND, 0.9f, 0.6f);
        add("grave", 1.2f, SoundEvents.BELL_BLOCK, 1, 0.55f);
        add("grave", 1.5f, SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 1, 0.8f);
        add("grave", 2.4f, SoundEvents.BELL_BLOCK, 0.7f, 0.55f);
        add("grave", 3.45f, SoundEvents.PISTON_CONTRACT, 0.5f, 0.5f);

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
        for (int i = 0; i < 4; i++) add("anvil", 0.9f + i * 0.28f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, 1.3f + (i % 2) * 0.3f);
        add("anvil", 2.2f, SoundEvents.PHANTOM_FLAP, 0.5f, 1.4f);

        add("creeper", 0.1f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 1, 0.7f);
        add("creeper", 0.42f, SoundEvents.TNT_PRIMED, 1, 1.1f);
        for (int i = 0; i < 4; i++) add("creeper", 0.45f + i * 0.2f, SoundEvents.HORSE_STEP_WOOD, 0.9f, 0.7f + i * 0.1f);
        add("creeper", 1.25f, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1, 0.9f);
        add("creeper", 1.25f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.8f);
        add("creeper", 1.32f, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.7f, 1.3f);
        add("creeper", 1.8f, SoundEvents.HORSE_STEP_WOOD, 1, 0.6f);
        add("creeper", 2.15f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.8f);

        add("warden", 0.02f, SoundEvents.WARDEN_DIG, 0.7f, 1.3f);
        add("warden", 0.36f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 1, 0.6f);
        add("warden", 0.76f, SoundEvents.BREEZE_INHALE, 1, 0.7f);
        add("warden", 1.1f, SoundEvents.WARDEN_SONIC_BOOM, 0.9f, 1.1f);
        add("warden", 1.12f, SoundEvents.RAVAGER_ROAR, 0.9f, 0.8f);
        add("warden", 2, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.4f);
        add("warden", 2.42f, SoundEvents.WARDEN_DIG, 0.7f, 1.3f);
        add("warden", 2.95f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 0.8f, 0.8f);

        add("crystal", 0.06f, SoundEvents.PISTON_EXTEND, 0.7f, 0.5f);
        add("crystal", 0.42f, SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 0.9f);
        for (int i = 0; i < 9; i++) add("crystal", 0.5f + 1.08f * (float) Math.sqrt(i / 9f), SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 0.8f + i * 0.12f);
        add("crystal", 0.9f, SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.7f, 1.4f);
        add("crystal", 1.65f, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1, 0.8f);
        add("crystal", 1.65f, SoundEvents.DRAGON_FIREBALL_EXPLODE, 0.7f, 1.4f);
        add("crystal", 1.67f, SoundEvents.SPLASH_POTION_BREAK, 1, 0.6f);
        add("crystal", 1.95f, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.8f, 1.3f);

        add("wither", 0.08f, SoundEvents.PISTON_EXTEND, 0.8f, 0.5f);
        add("wither", 0.12f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 1, 0.6f);
        for (int i = 0; i < 3; i++) add("wither", 0.5f + i * 0.16f, SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.7f, 0.7f + i * 0.2f);
        add("wither", 0.95f, SoundEvents.BEACON_ACTIVATE, 0.9f, 0.6f);
        add("wither", 1.35f, SoundEvents.ENDERMAN_TELEPORT, 0.7f, 0.6f);
        add("wither", 1.65f, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1, 0.7f);
        add("wither", 1.65f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.6f);
        add("wither", 1.75f, SoundEvents.GHAST_SHOOT, 0.6f, 1.2f);
        for (int i = 0; i < 3; i++) add("wither", 2.39f + i * 0.13f, SoundEvents.FIREWORK_ROCKET_BLAST, 0.8f, 0.8f + i * 0.15f);
        add("wither", 2.95f, SoundEvents.FIRE_EXTINGUISH, 0.4f, 1.2f);

        add("mace", 0, SoundEvents.PHANTOM_FLAP, 0.7f, 0.5f);
        for (int i = 0; i < 3; i++) add("mace", 0.3f + i * 0.055f, SoundEvents.BREEZE_SHOOT, 0.5f, 1 + i * 0.2f);
        add("mace", 0.46f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.6f);
        add("mace", 0.46f, SoundEvents.ANVIL_LAND, 0.4f, 0.5f);
        add("mace", 0.95f, SoundEvents.BREEZE_WHIRL, 0.9f, 0.9f);
        add("mace", 1.45f, SoundEvents.BREEZE_SHOOT, 1, 0.7f);
        add("mace", 1.62f, SoundEvents.SLIME_SQUISH_SMALL, 1, 1.4f);
        add("mace", 1.8f, SoundEvents.BREEZE_INHALE, 0.7f, 1.3f);

        for (int i = 0; i < 8; i++) add("trident", 0.26f + i * 0.08f, SoundEvents.TRIDENT_HIT_GROUND, 0.7f, 0.8f + i * 0.06f);
        add("trident", 0.3f, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.4f, 1.4f);
        add("trident", 0.92f, SoundEvents.CONDUIT_ACTIVATE, 0.9f, 1.5f);
        add("trident", 1.35f, SoundEvents.LIGHTNING_BOLT_IMPACT, 1, 0.9f);
        add("trident", 1.35f, SoundEvents.LIGHTNING_BOLT_THUNDER, 1, 1.1f);
        for (int i = 0; i < 4; i++) add("trident", 1.75f + i * 0.12f, SoundEvents.TRIDENT_RETURN, 0.7f, 1 + i * 0.1f);

        add("arrows", 0, SoundEvents.ARROW_SHOOT, 1, 0.7f);
        add("arrows", 0.1f, SoundEvents.CROSSBOW_SHOOT, 0.8f, 0.8f);
        for (int i = 0; i < 9; i++) add("arrows", 0.36f + i * 0.085f, SoundEvents.ARROW_HIT, 0.6f, 0.9f + (i * 5 % 7) * 0.05f);
        add("arrows", 1.02f, SoundEvents.PHANTOM_FLAP, 0.6f, 1.3f);
        add("arrows", 1.25f, SoundEvents.MACE_SMASH_GROUND, 1, 0.9f);
        add("arrows", 1.25f, SoundEvents.TRIDENT_HIT_GROUND, 1, 0.6f);
        add("arrows", 1.6f, SoundEvents.FROG_AMBIENT, 1, 1);
        add("arrows", 2.2f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 0.6f, 1.2f);

        for (int i = 0; i < 4; i++) add("portal", 0.3f + i * 0.11f, SoundEvents.PISTON_CONTRACT, 0.5f, 0.7f + i * 0.1f);
        for (int i = 0; i < 6; i++) add("portal", 0.52f + i * 0.08f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 0.8f + i * 0.14f);
        add("portal", 1, SoundEvents.BEACON_ACTIVATE, 1, 0.7f);
        add("portal", 1.05f, SoundEvents.BREEZE_INHALE, 1, 0.5f);
        add("portal", 1.95f, SoundEvents.ENDERMAN_TELEPORT, 0.8f, 0.6f);
        add("portal", 2.2f, SoundEvents.BEACON_DEACTIVATE, 1, 1);
        add("portal", 2.42f, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.7f, 1.4f);
        add("portal", 2.9f, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.6f, 1.5f);
        add("portal", 2.9f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.8f);

        add("shark", 0.02f, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 0.7f, 1);
        // two low notes that come faster and faster
        float[] near = {0.18f, 0.32f, 0.52f, 0.64f, 0.76f, 0.85f, 0.93f, 0.99f};
        for (int i = 0; i < near.length; i++) add("shark", near[i], SoundEvents.NOTE_BLOCK_BASS.value(), 0.5f + i * 0.07f, i % 2 == 0 ? 0.53f : 0.56f);
        add("shark", 1.02f, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1, 0.8f);
        add("shark", 1.38f, SoundEvents.EVOKER_FANGS_ATTACK, 1, 0.7f);
        add("shark", 1.43f, SoundEvents.FOX_BITE, 1, 0.6f);
        add("shark", 1.95f, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1, 0.6f);
        add("shark", 2.35f, SoundEvents.PLAYER_BURP, 0.7f, 0.7f);

        add("reaper", 0, SoundEvents.BELL_BLOCK, 1, 0.5f);
        add("reaper", 0.1f, SoundEvents.WITHER_AMBIENT, 0.4f, 0.6f);
        add("reaper", 0.5f, SoundEvents.WARDEN_HEARTBEAT, 1, 0.9f);
        add("reaper", 0.78f, SoundEvents.WARDEN_HEARTBEAT, 1, 1.1f);
        add("reaper", 0.96f, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.6f);
        add("reaper", 1, SoundEvents.TRIDENT_RETURN, 0.9f, 0.7f);
        add("reaper", 1.05f, SoundEvents.SKELETON_HURT, 0.6f, 0.6f);
        add("reaper", 1.2f, SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 1, 0.6f);
        add("reaper", 2.03f, SoundEvents.IRON_TRAPDOOR_CLOSE, 1, 0.8f);
        add("reaper", 2.06f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.7f);
        add("reaper", 2.55f, SoundEvents.ENDERMAN_TELEPORT, 0.6f, 0.5f);

        add("kraken", 0, SoundEvents.SQUID_SQUIRT, 1, 0.6f);
        add("kraken", 0.1f, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 0.8f, 0.6f);
        for (int i = 0; i < 4; i++) add("kraken", 0.24f + i * 0.09f, SoundEvents.GENERIC_SPLASH, 0.5f, 0.6f + 0.15f * i);
        add("kraken", 0.55f, SoundEvents.RAVAGER_ROAR, 0.5f, 0.6f);
        add("kraken", 0.95f, SoundEvents.SLIME_SQUISH, 1, 0.5f);
        add("kraken", 1.18f, SoundEvents.SLIME_SQUISH, 1, 0.7f);
        add("kraken", 1.25f, SoundEvents.ALLAY_HURT, 0.8f, 0.8f);
        add("kraken", 1.6f, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 1, 0.7f);
        add("kraken", 2.18f, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1, 0.5f);
        for (int i = 0; i < 2; i++) add("kraken", 2.46f + i * 0.19f, SoundEvents.SLIME_SQUISH_SMALL, 0.8f, 1.2f + 0.3f * i);
        add("kraken", 2.85f, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 1, 0.8f);

        for (int i = 0; i < 3; i++) add("tnt", 0.21f + i * 0.2f, SoundEvents.COMPOSTER_FILL, 1, 0.8f + i * 0.1f);
        for (int i = 0; i < 4; i++) add("tnt", 0.72f + i * 0.07f, SoundEvents.COMPOSTER_EMPTY, 0.9f, 0.7f + i * 0.08f);
        add("tnt", 0.8f, SoundEvents.TNT_PRIMED, 1, 1);
        add("tnt", 1.12f, SoundEvents.TNT_PRIMED, 0.7f, 1.3f);
        add("tnt", 1.5f, SoundEvents.GENERIC_EXPLODE.value(), 1, 0.8f);
        add("tnt", 1.5f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.5f);
        add("tnt", 1.55f, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.6f, 0.7f);

        add("glove", 0.03f, SoundEvents.BRUSH_GRAVEL_COMPLETED, 1, 0.8f);
        add("glove", 0.24f, SoundEvents.PISTON_CONTRACT, 0.8f, 0.6f);
        add("glove", 0.49f, SoundEvents.LEVER_CLICK, 0.8f, 1);
        add("glove", 0.52f, SoundEvents.PISTON_EXTEND, 1, 1.3f);
        add("glove", 0.6f, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.7f);
        add("glove", 0.6f, SoundEvents.GOAT_RAM_IMPACT, 1, 0.8f);
        add("glove", 0.7f, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.5f, 1.5f);
        add("glove", 1.2f, SoundEvents.PISTON_CONTRACT, 0.7f, 0.8f);
        add("glove", 1.5f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.9f);
        add("glove", 1.95f, SoundEvents.COMPOSTER_EMPTY, 0.8f, 0.8f);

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

        // the statue turns to gold, the coin falls on it and spins
        for (int i = 0; i < 6; i++) add("midas", 0.08f + i * 0.11f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 0.7f + i * 0.16f);
        add("midas", 0.8f, SoundEvents.PHANTOM_FLAP, 0.6f, 0.5f);
        add("midas", 1.32f, SoundEvents.ANVIL_LAND, 0.6f, 1.5f);
        add("midas", 1.32f, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.8f);
        add("midas", 1.34f, SoundEvents.BELL_BLOCK, 0.9f, 1.8f);
        for (int i = 0; i < 12; i++) add("midas", 1.5f + i * 0.11f, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.35f, 1 + 0.6f * Curves.rnd(i * 7 + 5));
        for (int i = 0; i < 9; i++) add("midas", 1.75f + 1.2f * (float) Math.sqrt(i / 9f), SoundEvents.TRIDENT_HIT_GROUND, 0.25f, 1.7f + i * 0.03f);
        add("midas", 2.95f, SoundEvents.PLAYER_LEVELUP, 0.5f, 1.7f);

        // a slip, a whistle on the way up, a thump, and a big soft banana from above
        add("slip", 0.02f, SoundEvents.SLIME_JUMP_SMALL, 0.6f, 1.6f);
        add("slip", 0.33f, SoundEvents.SLIME_SQUISH_SMALL, 1, 1.4f);
        for (int i = 0; i < 6; i++) add("slip", 0.36f + i * 0.06f, SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.5f, 0.8f + i * 0.17f);
        add("slip", 1.06f, SoundEvents.PLAYER_BIG_FALL, 0.9f, 0.9f);
        add("slip", 1.42f, SoundEvents.MACE_SMASH_GROUND, 0.8f, 0.8f);
        add("slip", 1.44f, SoundEvents.SLIME_SQUISH, 1, 0.6f);
        for (int i = 0; i < 6; i++) add("slip", 1.95f + 0.13f * i, SoundEvents.SLIME_SQUISH_SMALL, 0.4f, 0.9f + 0.5f * Curves.rnd(i * 7 + 2));
        add("slip", 1.85f, SoundEvents.VILLAGER_CELEBRATE, 0.5f, 1.4f);
        add("slip", 3, SoundEvents.CHICKEN_EGG, 0.5f, 1.3f);

        // the bell of the crossing, two whistles, then the train rolls through
        for (int i = 0; i < 6; i++) add("train", 0.08f + i * 0.19f, SoundEvents.NOTE_BLOCK_COW_BELL.value(), 0.6f, i % 2 == 0 ? 1.2f : 1);
        for (float at : new float[]{0.42f, 0.7f}) for (float pitch : new float[]{0.75f, 0.94f, 1.12f}) add("train", at, SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.9f, pitch);
        add("train", 0.35f, SoundEvents.MINECART_RIDING, 0.6f, 0.7f);
        add("train", 1.08f, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.6f);
        add("train", 1.08f, SoundEvents.ANVIL_LAND, 0.5f, 0.6f);
        add("train", 1.1f, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.6f, 0.8f);
        for (int i = 0; i < 10; i++) add("train", 1.12f + i * 0.1f + (i % 2) * 0.03f, SoundEvents.HORSE_STEP_WOOD, 0.9f, i % 2 == 0 ? 0.6f : 0.75f);
        for (int i = 0; i < 5; i++) add("train", 0.7f + i * 0.28f, SoundEvents.FIRE_EXTINGUISH, 0.25f, 0.6f + i * 0.05f);
        add("train", 2.13f, SoundEvents.SLIME_SQUISH, 0.8f, 0.8f);
        add("train", 2.3f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 1.8f);
        add("train", 3, SoundEvents.PISTON_CONTRACT, 0.5f, 0.7f);

        for (int i = 0; i < 5; i++) add("chicken", 0.2f + i * 0.14f, SoundEvents.PHANTOM_FLAP, 0.4f, 1.3f + i * 0.12f);
        add("chicken", 0.95f, SoundEvents.FIREWORK_ROCKET_BLAST, 0.8f, 1.5f);
        add("chicken", 0.96f, SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.9f, 1.3f);
        for (int i = 0; i < 3; i++) add("chicken", 1.15f + i * 0.16f, SoundEvents.CHICKEN_EGG, 0.7f, 0.6f + i * 0.12f);
        add("chicken", 1.95f, SoundEvents.CHICKEN_EGG, 1, 1);
        for (int i = 0; i < 6; i++) add("chicken", 2.5f + i * 0.14f, SoundEvents.SLIME_SQUISH_SMALL, 0.4f, 1.4f + (i % 2) * 0.3f);
        add("chicken", 2.65f, SoundEvents.TURTLE_EGG_CRACK, 0.9f, 1.2f);
        add("chicken", 2.95f, SoundEvents.TURTLE_EGG_HATCH, 1, 1.2f);
        add("chicken", 3, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.7f);

        // the ball rolls, then all pins fall
        for (int i = 0; i < 7; i++) add("bowling", 0.3f + i * 0.1f, SoundEvents.MINECART_RIDING, 0.12f + i * 0.03f, 1.4f - i * 0.05f);
        for (int i = 0; i < 9; i++) add("bowling", 1 + 0.55f * (float) Math.sqrt(i / 9f), SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 0.7f, 0.7f + 0.7f * Curves.rnd(i * 5 + 2));
        add("bowling", 1, SoundEvents.MACE_SMASH_GROUND, 0.9f, 1.2f);
        add("bowling", 1.02f, SoundEvents.HORSE_STEP_WOOD, 1, 0.6f);
        for (int i = 0; i < 6; i++) add("bowling", 1.4f + i * 0.07f, SoundEvents.NOTE_BLOCK_BIT.value(), 0.5f, new float[]{0.75f, 0.94f, 1.12f, 1.5f, 1.5f, 1.89f}[i]);
        add("bowling", 1.9f, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.7f, 1.3f);
        add("bowling", 1.95f, SoundEvents.VILLAGER_CELEBRATE, 0.6f, 1.1f);
        add("bowling", 2.15f, SoundEvents.SLIME_SQUISH, 0.8f, 0.8f);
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
