package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/** Every sound of the games. All of them come from Minecraft. */
enum Beep {
    STEP(SoundEvents.FROG_STEP, 1.3f, 0.8f),
    SPRING(SoundEvents.SLIME_JUMP, 1.3f, 0.5f),
    CRACK(SoundEvents.TURTLE_EGG_CRACK, 1, 0.9f),
    SPLASH(SoundEvents.PLAYER_SPLASH, 1.1f, 0.5f),
    EAT(SoundEvents.FROG_EAT, 1.2f, 0.8f),
    TONGUE(SoundEvents.FROG_TONGUE, 1.1f, 0.8f),
    STING(SoundEvents.BEE_STING, 1, 0.7f),
    GOOD(SoundEvents.EXPERIENCE_ORB_PICKUP, 1, 0.4f),
    CHIME(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1),
    GROW(SoundEvents.PLAYER_LEVELUP, 1.4f, 0.35f),
    SLIDE(SoundEvents.ITEM_FRAME_ROTATE_ITEM, 1.5f, 0.5f),
    DIG(SoundEvents.BRUSH_GRAVEL, 1.2f, 0.5f),
    FLAG(SoundEvents.ITEM_FRAME_PLACE, 1, 0.9f),
    CAT(SoundEvents.OCELOT_HURT, 1.1f, 0.6f),
    FUSE(SoundEvents.CREEPER_PRIMED, 1, 0.7f),
    BOOM(SoundEvents.GENERIC_EXPLODE.value(), 1.1f, 0.45f),
    PLACE(SoundEvents.ITEM_FRAME_ADD_ITEM, 1.2f, 0.7f),
    TICK(SoundEvents.NOTE_BLOCK_HAT.value(), 1, 0.4f),
    GO(SoundEvents.NOTE_BLOCK_PLING.value(), 1.4f, 0.5f),
    BAD(SoundEvents.NOTE_BLOCK_BASS.value(), 0.7f, 0.6f),
    OVER(SoundEvents.NOTE_BLOCK_BASS.value(), 0.5f, 0.7f),
    RECORD(SoundEvents.PLAYER_LEVELUP, 0.9f, 0.5f);

    private final SoundEvent sound;
    private final float pitch, volume;

    Beep(SoundEvent sound, float pitch, float volume) {
        this.sound = sound;
        this.pitch = pitch;
        this.volume = volume;
    }

    void play() {
        play(1);
    }

    /** Higher or lower than normal, e.g. for a row of catches. */
    void play(float higher) {
        float loud = volume * Anim.clamp(FroschConfig.get().games.volume / 100f);
        if (loud > 0) Ui.sound(sound, Math.max(0.5f, Math.min(2, pitch * higher)), loud);
    }
}
