package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;

import java.util.Locale;

/** What the figure on the start page does. All of it is made of poses that Minecraft has itself. */
enum HomePose {
    STAND("Stand", 190), WAVE("Wave", 190), SIT("Sit", 200), DANCE("Dance", 190), SNEAK("Sneak", 204), WIND("Cape in the wind", 122);

    /** When the greeting starts after the page was opened, and how long it takes, in seconds. */
    private static final float START = 0.3f, HELLO = 2.7f;

    final String id = name().toLowerCase(Locale.ROOT), title;
    /** The side it shows: 180 is the front, 0 the back. */
    final float side;

    HomePose(String title, float side) {
        this.title = title;
        this.side = side;
    }

    static HomePose mine() {
        String id = FroschConfig.get().home.pose;
        for (HomePose p : values()) if (p.id.equals(id)) return p;
        return STAND;
    }

    /** t are the seconds since the page was opened. */
    void play(AvatarRenderState s, float t) {
        s.swingAnimation = 0;
        switch (this) {
            case SIT -> s.isPassenger = true;
            case SNEAK -> s.isCrouching = true;
            case DANCE -> dance(s, t);
            case WIND -> {
                s.capeLean = 112 + 12 * sin(t * 5.1f) + 7 * sin(t * 8.7f);
                s.capeLean2 = 9 * sin(t * 3.3f);
                s.capeFlap = 8 + 5 * sin(t * 11);
            }
            default -> {
            }
        }
        // it greets when the page opens, and in the pose "Wave" again and again
        float hello = this == WAVE ? t % (HELLO + 2) : t - START;
        if (hello >= 0 && hello < HELLO && this != DANCE) wave(s, hello);
    }

    /**
     * Lifts the right arm, waves with it and lets it down again. Minecraft only knows the arm straight up (for a
     * trident); on the way there it swings like for a hit, and is up to a spyglass for a moment.
     */
    private static void wave(AvatarRenderState s, float t) {
        // nobody waves with a sword
        s.rightHandItemState.clear();
        s.currentSwing = new LivingEntity.SwingDescription(s.mainArm == HumanoidArm.RIGHT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, SwingAnimation.DEFAULT, 6);
        float left = HELLO - t, edge = Math.min(t, left * 0.6f);
        if (edge < 0.18f) {
            s.rightArmPose = ArmPose.EMPTY;
            s.swingAnimation = 1 - 0.84f * edge / 0.18f;
        } else if (edge < 0.22f) s.rightArmPose = ArmPose.SPYGLASS;
        else {
            s.rightArmPose = ArmPose.THROW_TRIDENT;
            // the end of a hit leans the lifted arm to the side
            s.swingAnimation = 0.85f + 0.14f * (float) Math.cos((t - 0.22f) * 10.5f);
        }
    }

    /** Down and up on the beat, and in the second half an arm goes up with every step. */
    private static void dance(AvatarRenderState s, float t) {
        float beat = t * 2.1f, swing = sin(beat * (float) Math.PI / 2);
        int step = (int) beat % 8;
        s.isCrouching = beat % 1 < 0.45f;
        s.bodyRot += 24 * swing;
        s.yRot = -16 * swing;
        s.xRot = s.isCrouching ? 10 : 0;
        s.walkAnimationSpeed = 0.5f;
        s.walkAnimationPos = beat * 4.7f;
        if (step < 4) return;
        s.rightHandItemState.clear();
        s.leftHandItemState.clear();
        if (step % 2 == 0) s.rightArmPose = ArmPose.THROW_TRIDENT;
        else s.leftArmPose = ArmPose.THROW_TRIDENT;
    }

    private static float sin(float v) {
        return (float) Math.sin(v);
    }
}
