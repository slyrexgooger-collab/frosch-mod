package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.ui.Anim;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

/** Hats, masks, wings, buddies and auras on the players. */
public final class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    /** Who wears what, handed from the player to the picture of the player. */
    private record Worn(Outfit outfit, Rig rig, boolean own, boolean menu) {
    }

    /** A kill effect in the place of the menu figure. */
    private record Act(Thing effect, float time, Rig rig) {
    }

    private static final RenderStateDataKey<Worn> WORN = RenderStateDataKey.create(() -> "froschmod cosmetics");
    private static final RenderStateDataKey<Act> ACT = RenderStateDataKey.create(() -> "froschmod kill effect");
    private static final Map<AbstractClientPlayer, Rig> RIGS = new WeakHashMap<>();
    /** How many dressed players there are in this picture, and how many were in the last one. */
    private static int counted, crowd;
    /** How many things lie on the ground in this picture. */
    private static int lying;

    public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    /** Called after every picture of the world. */
    public static void drawn() {
        crowd = counted;
        counted = lying = 0;
    }

    /** Two pictures on the ground at the same height would flicker, so each thing lies a little higher than the one before it. In pixels, too little to see. */
    static float lift() {
        return lying++ % 12 * 0.06f;
    }

    /** Nanoseconds until something at this distance is painted again: up close 90 times a second, further away and in a crowd less often. */
    static long pause(double far) {
        return (long) (Math.max(7, far) * 1.6e6 * Math.max(1, crowd / 5f));
    }

    /** Called for every player that will be drawn. */
    public static void dress(AbstractClientPlayer player, AvatarRenderState s) {
        boolean own = player == Minecraft.getInstance().player;
        Outfit o = own ? Outfit.mine() : Outfits.of(player.getUUID());
        // something floating around an invisible player would give them away
        if (o == null || s.isInvisible || s.isSpectator) return;
        if (!own) counted++;
        Rig rig = RIGS.computeIfAbsent(player, p -> new Rig());
        rig.motion.color = o.color();
        rig.motion.hair = Hair.of(s);
        rig.move(s.x, s.y, s.z, s.bodyRot, player.onGround() || s.isPassenger || s.isInWater, s.isFallFlying);
        s.setData(WORN, new Worn(o, rig, own, false));
        if (!own && !o.cape().isEmpty()) s.skin = Cape.apply(s.skin, o.cape(), o.color(), s.distanceToCameraSq < 900);
        // on your own back the wings take the place of the elytra; on others you still see what they really wear
        if (own && o.thing(Slot.WINGS) != null && s.chestEquipment.has(DataComponents.GLIDER)) s.chestEquipment = ItemStack.EMPTY;
        Thing hat = o.thing(Slot.HAT);
        if (hat != null && s.nameTagAttachment != null) s.nameTagAttachment = s.nameTagAttachment.add(0, Math.max(0, hat.size() - 2.5f) / Rig.PIXELS * s.scale, 0);
    }

    /** The figure in the menu tries something on. */
    public static void dress(AvatarRenderState s, Outfit outfit, Rig rig) {
        rig.motion.color = outfit.color();
        rig.motion.hair = Hair.of(s);
        rig.rest();
        s.setData(WORN, new Worn(outfit, rig, true, true));
        if (outfit.thing(Slot.WINGS) != null && s.chestEquipment.has(DataComponents.GLIDER)) s.chestEquipment = ItemStack.EMPTY;
    }

    /** Shows a kill effect where the figure of the menu would stand. */
    public static void act(AvatarRenderState s, Thing effect, float time, int color, Rig rig) {
        rig.motion.color = color;
        s.isInvisible = s.isInvisibleToPlayer = true;
        s.setData(ACT, new Act(effect, time, rig));
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState s, float yRot, float xRot) {
        Act act = s.getData(ACT);
        if (act != null) {
            pose.pushPose();
            pixels(pose);
            pose.translate(0, -24, 0);
            Ink.submit(pose, out, light, act.rig.model(act.effect, act.time, 0));
            pose.popPose();
        }
        Worn w = s.getData(WORN);
        if (w == null || s.isInvisible) return;
        // not Anim.time(): that one stands still when the animations of the menu are off
        float t = Math.floorMod(Anim.now(), 3_600_000_000_000L) / 1e9f;
        // your own things are painted for every frame
        double far = w.own ? 0 : Math.sqrt(s.distanceToCameraSq);
        if (far > 128) return;
        long wait = w.own ? 0 : pause(far);
        w.rig.rough = far > 10;
        Thing hat = w.outfit.thing(Slot.HAT), face = w.outfit.thing(Slot.FACE), wings = w.outfit.thing(Slot.WINGS), buddy = w.outfit.thing(Slot.BUDDY), aura = w.outfit.thing(Slot.AURA);
        if (hat != null || face != null) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            pixels(pose);
            if (hat != null) Ink.submit(pose, out, light, w.rig.model(hat, t, wait));
            if (face != null) Ink.submit(pose, out, light, w.rig.model(face, t, wait));
            pose.popPose();
        }
        if (wings != null && !s.chestEquipment.has(DataComponents.GLIDER)) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pixels(pose);
            if (!s.chestEquipment.isEmpty()) pose.translate(0, 0, -1);
            Ink.submit(pose, out, light, w.rig.model(wings, t, wait));
            pose.popPose();
        }
        // these need somebody who stands, sits or walks
        if (far > 56 || s.isFallFlying || s.isVisuallySwimming || s.swimAmount > 0 || s.deathTime > 0 || s.hasPose(Pose.SLEEPING)) return;
        if (buddy != null) {
            pose.pushPose();
            pixels(pose);
            pose.translate(w.rig.buddyX, w.rig.buddyY + 0.8f * Curves.wave(t, 0.4f), w.rig.buddyZ);
            Ink.submit(pose, out, light, w.rig.model(buddy, t, wait));
            pose.popPose();
        }
        // who sneaks wants to hide
        if (aura != null && (w.own || !s.isDiscrete && Outfits.effects())) {
            pose.pushPose();
            pixels(pose);
            pose.translate(0, (s.isCrouching ? -24 + 2.13f : -24) + (w.menu ? 0 : lift()), 0);
            // it does not turn with the body
            if (!w.menu) pose.mulPose(new Matrix4f().rotationY((float) Math.toRadians(s.bodyRot)));
            Ink.submit(pose, out, light, w.rig.model(aura, t, wait));
            pose.popPose();
        }
        // in the world a trail stays where they walked, see TrailShow; the figure of the menu runs on the spot
        Thing trail = w.menu && w.rig.motion.speed > 0.5f ? w.outfit.thing(Slot.TRAIL) : null;
        if (trail != null) {
            pose.pushPose();
            pixels(pose);
            pose.translate(0, -24, 0);
            w.rig.motion.trail = Trail.run(t, trail.size());
            Ink.submit(pose, out, light, w.rig.model(trail, t, 0));
            pose.popPose();
        }
    }

    /** From the game's upside-down model space to the pixels of the brush. */
    private static void pixels(PoseStack pose) {
        pose.scale(1 / 16f, -1 / 16f, -1 / 16f);
    }
}
