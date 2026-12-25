package de.slyrex.frosch.cosmetic;

/** How the one who wears something moves right now, and how the thing is worn. */
public final class Motion {
    /** 0 = stands, 1 = runs. */
    public float speed;
    /** Blocks per second, up is positive. */
    public float rise;
    /** Beats of the wings since the start; faster in the air. */
    public float beats;
    /** 0 on the ground, 1 in the air. */
    public float air;
    /** How far soft things are left behind to the side and to the back, about -1 to 1. */
    public float swayX, swayZ;
    /** How far hair, a hood or a helmet reaches out of the head, in pixels. */
    public float hair;
    /** Theme color of the wearer, 0xRRGGBB. */
    public int color = 0x4ADE80;
    /** The way they have just walked, or null. */
    Trail trail;

    /** Which of its styles the thing has that is painted right now; 0 is the first one. */
    public int style;

    /** How a buddy feels, one of these, and since how many seconds. */
    public static final int CALM = 0, HAPPY = 1, ASLEEP = 2, SCARED = 3, ANGRY = 4;
    public int mood;
    public float moodFor;
    /** What the buddy wears on its head, or null. */
    Wardrobe.Thing hat;
    int hatStyle;

    /** The value for the style of the thing: one for each style, in the order of the list. */
    int pick(int... perStyle) {
        return perStyle[Math.floorMod(style, perStyle.length)];
    }

    /** The colors for the style of the thing. */
    int[] palette(int[]... perStyle) {
        return perStyle[Math.floorMod(style, perStyle.length)];
    }

    /**
     * Puts the hat of a buddy on its head. Call it while the brush moves with the head: y is the top of
     * the head, z its middle, and width how wide it is, all in the pixels the brush has right now.
     */
    void wearHat(Brush b, float t, float y, float z, float width) {
        if (hat == null) return;
        int mine = style;
        float hairy = hair;
        style = hatStyle;
        hair = 0;
        b.push().move(0, y, z).size(width / 8f).move(0, -8, 0);
        hat.painter().paint(b, t, this);
        b.pop();
        style = mine;
        hair = hairy;
    }
}
