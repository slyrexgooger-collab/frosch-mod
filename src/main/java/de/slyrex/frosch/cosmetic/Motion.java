package de.slyrex.frosch.cosmetic;

/** How the one who wears something moves right now. */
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
}
