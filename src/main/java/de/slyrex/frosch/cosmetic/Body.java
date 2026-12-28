package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * How an emote holds a player: in pixels and degrees, and in the directions of {@link Brush}, so x goes to the left
 * of the player, y up and z to the front. Everything at 0 is a player who stands still.
 */
public final class Body {
    /** One arm or leg: raised to the front, spread to its side, turned to the middle. Raised by 90 it points straight to the front, by 180 up. */
    static final class Limb {
        float up, out, in;

        void set(float up, float out, float in) {
            this.up = up;
            this.out = out;
            this.in = in;
        }
    }

    /** The hips of the model, seen from the neck, and one of its pixels in blocks. */
    private static final float HIPS = 12, UNIT = 1 / Rig.PIXELS;

    /** The whole figure: moved, then turned to the left, leaned to the front and rolled to the left around a point that is this high above the ground. */
    float x, y, z, turn, lean, roll, pivot;
    /** What is above the hips: bent to the front, bent to the left, turned to the left. */
    float bend, sway, twist;
    /** The head: down, to the left, tipped to the left. look = how much it still follows the mouse. */
    float nod, shake, tip, look;
    final Limb right = new Limb(), left = new Limb(), rightLeg = new Limb(), leftLeg = new Limb();
    /** How much lower the name hangs. */
    float low;
    /** For two: how far both have walked around each other. */
    float orbit;

    /** 0 = the player stands as always, 1 = all of the emote. */
    float much = 1;
    /** For two: 0 has asked, 1 has joined; waits = nobody has joined yet. luck is the same number on every computer. */
    int role, luck;
    boolean waits;

    /** Forgets the last picture. */
    Body rest() {
        x = y = z = turn = lean = roll = bend = sway = twist = nod = shake = tip = low = orbit = 0;
        pivot = 12;
        look = 1;
        right.set(0, 0, 0);
        left.set(0, 0, 0);
        rightLeg.set(0, 0, 0);
        leftLeg.set(0, 0, 0);
        return this;
    }

    void arms(float up, float out, float in) {
        right.set(up, out, in);
        left.set(up, out, in);
    }

    void legs(float up, float out, float in) {
        rightLeg.set(up, out, in);
        leftLeg.set(up, out, in);
    }

    // ---------- on the model ----------

    /** Moves the parts of the model. Clothes, armor, capes and things in the hand follow by themselves. */
    void hold(HumanoidModel<?> m) {
        Matrix3f hips = new Matrix3f().rotationZYX(rad(sway * much), -rad(twist * much), rad(bend * much));
        float still = 1 + (look - 1) * much;
        part(m.head, hips, 0, 0, m.head.xRot * still + rad(nod * much), m.head.yRot * still - rad(shake * much), m.head.zRot + rad(tip * much));
        part(m.body, hips, 0, 0, m.body.xRot * (1 - much), m.body.yRot * (1 - much), m.body.zRot * (1 - much));
        limb(m.rightArm, hips, right, -1, 5);
        limb(m.leftArm, hips, left, 1, 5);
        limb(m.rightLeg, null, rightLeg, -1, 0);
        limb(m.leftLeg, null, leftLeg, 1, 0);
    }

    private void limb(ModelPart p, Matrix3f hips, Limb l, int side, float x) {
        float rx = mix(p.xRot, -rad(l.up)), ry = mix(p.yRot, rad(l.in) * side), rz = mix(p.zRot, -rad(l.out) * side);
        if (hips == null) p.setRotation(rx, ry, rz);
        else part(p, hips, x * side, 2, rx, ry, rz);
    }

    /** Turns a part together with the upper body; x and y are its place on a player who stands still. */
    private static void part(ModelPart p, Matrix3f hips, float x, float y, float rx, float ry, float rz) {
        Vector3f v = hips.transform(new Vector3f(x, y - HIPS, 0));
        p.x += v.x - x;
        p.y += v.y + HIPS - y;
        p.z += v.z;
        new Matrix3f(hips).rotateZYX(rz, ry, rx).getEulerAnglesZYX(v);
        p.setRotation(v.x, v.y, v.z);
    }

    // ---------- the whole figure ----------

    private boolean moves() {
        return much > 0 && (x != 0 || y != 0 || z != 0 || turn != 0 || lean != 0 || roll != 0);
    }

    /** Moves the whole figure. Called while y is still up and the player looks to -z. */
    void place(PoseStack pose) {
        if (moves()) pose.mulPose(new Matrix4f().translate(-x * much * UNIT, (y * much + pivot) * UNIT, -z * much * UNIT)
                .rotateY(way(turn)).rotateX(-way(lean)).rotateZ(way(roll)).translate(0, -pivot * UNIT, 0));
    }

    /** Takes {@link #place} back for what does not belong to the body, like a buddy or an aura. Called in the pixels of the brush, with 0 at the neck. */
    void undo(PoseStack pose) {
        if (moves()) pose.mulPose(new Matrix4f().translate(0, pivot - 24, 0).rotateZ(way(roll)).rotateX(-way(lean)).rotateY(-way(turn))
                .translate(-x * much, 24 - pivot - y * much, -z * much));
    }

    /** On the way back to standing still, nobody turns around more than once. */
    private float way(float degrees) {
        return rad(much == 1 ? degrees : (degrees - 360 * Math.round(degrees / 360)) * much);
    }

    private float mix(float from, float to) {
        return from + (to - from) * much;
    }

    private static float rad(float degrees) {
        return (float) Math.toRadians(degrees);
    }
}
