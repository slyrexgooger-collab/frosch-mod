package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.feature.Performance;
import de.slyrex.frosch.feature.Zoom;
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
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Hats, masks, wings, buddies and auras on the players. */
public final class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    /** Who wears what, handed from the player to the picture of the player. */
    private record Worn(Outfit outfit, Rig rig, BuddyLife life, Sets.Found set, boolean own, boolean menu) {
    }

    /** A kill effect in the place of the menu figure. */
    private record Act(Thing effect, int style, float time, Rig rig) {
    }

    private static final RenderStateDataKey<Worn> WORN = RenderStateDataKey.create(() -> "froschmod cosmetics");
    private static final RenderStateDataKey<Act> ACT = RenderStateDataKey.create(() -> "froschmod kill effect");
    private static final Map<AbstractClientPlayer, Rig> RIGS = new WeakHashMap<>();
    /** The others with cosmetics in this picture. After sorting the nearest one is the first. */
    private static final List<Rig> SEEN = new ArrayList<>();
    private static final Comparator<Rig> NEAREST = Comparator.comparingDouble(r -> r.order);
    private static final Matrix4f TURN = new Matrix4f();
    private static int before;
    private static long sorted, cleaned;
    /** How many things lie on the ground in this picture. */
    private static int lying;
    /** Zooming in makes things as big as if they were closer: 1 is a normal view, less is closer. */
    private static float lens = 1;
    /** Model pixels that one pixel of the screen covers in a distance of one block; and how wide the view is, up to the corners of the screen. */
    private static float dot = 0.02f, wide = 2;

    public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    /** Called after every picture of the world. */
    public static void drawn() {
        BuddyLife.drawn();
        long now = Anim.now();
        lying = 0;
        if (SEEN.size() != before || Math.abs(now - sorted) > 200_000_000L) {
            sorted = now;
            before = SEEN.size();
            sort();
        }
        int everything = 0;
        for (Rig r : SEEN) {
            r.seen = false;
            if (r.share == Rig.EVERYTHING) everything++;
        }
        Performance.shown(SEEN.size(), everything);
        SEEN.clear();
        Rig.left = Performance.paintTime();
        if (Math.abs(now - cleaned) > 5_000_000_000L) {
            cleaned = now;
            RIGS.values().removeIf(r -> r.old(now));
        }
        look(Minecraft.getInstance());
    }

    /** The nearest ones get everything. Who already has it keeps it a little longer, so nothing flickers when two change places. */
    private static void sort() {
        for (Rig r : SEEN) r.order = r.far * (r.share == Rig.EVERYTHING ? 0.8f : r.share == Rig.SOME ? 0.9f : 1);
        SEEN.sort(NEAREST);
        for (int i = 0; i < SEEN.size(); i++) rank(SEEN.get(i), i);
    }

    private static void rank(Rig rig, int rank) {
        Performance.Limits l = Performance.limits();
        rig.rank = rank;
        rig.share = rank < l.everything() ? Rig.EVERYTHING : rank < l.everything() + l.some() ? Rig.SOME : Rig.LITTLE;
    }

    /** Remembers for the next picture how big things look. */
    private static void look(Minecraft mc) {
        double half = Math.tan(Math.toRadians(mc.options.fov().get()) / 2), zoom = Zoom.factor() * (mc.player != null && mc.player.isScoping() ? 10 : 1);
        double high = Math.max(1, mc.getWindow().getHeight()), shape = mc.getWindow().getWidth() / high;
        lens = (float) (half / zoom / 0.7);
        dot = (float) (half / zoom * 2 / high * Rig.PIXELS);
        // running makes the view wider
        wide = (float) (half / zoom * 1.35 * Math.sqrt(1 + shape * shape));
    }

    /** False if a ball around a point is not on the screen for sure. */
    static boolean onScreen(Vec3 middle, double radius) {
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 way = middle.subtract(camera.position());
        double ahead = way.dot(Vec3.directionFromRotation(camera.xRot(), camera.yRot()));
        return ahead > -radius && Math.sqrt(Math.max(0, way.lengthSqr() - ahead * ahead)) < Math.max(0, ahead) * wide + radius * Math.sqrt(1 + wide * wide);
    }

    /** Two pictures on the ground at the same height would flicker, so each thing lies a little higher than the one before it. In pixels, too little to see. */
    static float lift() {
        return lying++ % 12 * 0.06f;
    }

    /** Nanoseconds until something of somebody else is painted again: next to you as often as the limits say, further away and in a crowd less often. */
    static long pause(double far, int rank) {
        double rate = Math.min(Performance.limits().rate(), 480 / Math.max(1, far * lens)) / (1 + rank / 6.0);
        return (long) (1e9 / Math.max(6, rate));
    }

    /** How many dressed players are nearer than this one, or -1 if this one does not show an aura and a trail. */
    static int rankOf(AbstractClientPlayer player, double far) {
        Rig rig = RIGS.get(player);
        return far > Performance.limits().distance() || rig != null && rig.share != Rig.EVERYTHING ? -1 : rig == null ? 0 : rig.rank;
    }

    /** Called for every player that will be drawn. */
    public static void dress(AbstractClientPlayer player, AvatarRenderState s) {
        boolean own = player == Minecraft.getInstance().player;
        Outfit o = own ? Outfit.mine() : Outfits.of(player.getUUID());
        // something floating around an invisible player would give them away
        if (o == null || s.isInvisible || s.isSpectator) return;
        long from = Performance.start();
        if (!own && !o.cape().isEmpty()) s.skin = Cape.apply(s.skin, o.cape(), o.color(), s.distanceToCameraSq < 900);
        if (!o.isPlain()) prepare(player, own, o, s);
        Performance.stop(own ? Performance.YOURS : Performance.OTHERS, from);
    }

    private static void prepare(AbstractClientPlayer player, boolean own, Outfit o, AvatarRenderState s) {
        Rig rig = RIGS.get(player);
        boolean fresh = rig == null;
        if (fresh) RIGS.put(player, rig = new Rig());
        rig.own = own;
        if (!own && !rig.seen) {
            rig.far = (float) Math.sqrt(s.distanceToCameraSq);
            if (fresh) {
                int nearer = 0;
                for (Rig r : SEEN) if (r.far < rig.far) nearer++;
                rank(rig, nearer);
            }
            rig.seen = true;
            SEEN.add(rig);
        }
        prepare(rig, o, s);
        rig.move(s.x, s.y, s.z, s.bodyRot, player.onGround() || s.isPassenger || s.isInWater, s.isFallFlying);
        BuddyLife life = BuddyLife.of(rig, player, own);
        Sets.Found set = set(o);
        BuddyLife.seen(s, o, set, rig, life, SetGlow.of(rig));
        s.setData(WORN, new Worn(o, rig, life, set, own, false));
        // on your own back the wings take the place of the elytra; on others you still see what they really wear
        if (own && o.thing(Slot.WINGS) != null && s.chestEquipment.has(DataComponents.GLIDER)) s.chestEquipment = ItemStack.EMPTY;
        if (s.nameTagAttachment != null) s.nameTagAttachment = s.nameTagAttachment.add(0, overHat(o, rig.size(Slot.HAT)) * s.scale, 0);
    }

    /** How much higher the name has to be because of the hat, in blocks. */
    static float overHat(Outfit o, float size) {
        Thing hat = o.thing(Slot.HAT);
        return hat == null ? 0 : Math.max(0, hat.size() * o.fit().size(Fit.HAT_SIZE) * size - 2.5f) / Rig.PIXELS;
    }

    /** The set whose show is seen, or null. Everybody can switch their own one off. */
    private static Sets.Found set(Outfit o) {
        return o.fit().get(Fit.NO_BONUS) == 0 ? Sets.of(o::id) : null;
    }

    private static void prepare(Rig rig, Outfit o, AvatarRenderState s) {
        rig.motion.color = o.color();
        rig.motion.hair = Hair.of(s);
        rig.motion.hat = o.fit().buddyHat(o.thing(Slot.HAT));
        rig.motion.hatStyle = rig.motion.hat != null && rig.motion.hat == o.thing(Slot.HAT) ? o.style(Slot.HAT) : 0;
        rig.place = o.fit().buddyPlace();
    }

    /** The figure in the menu tries something on. */
    public static void dress(AvatarRenderState s, Outfit outfit, Rig rig) {
        prepare(rig, outfit, s);
        rig.own = true;
        rig.rest();
        s.setData(WORN, new Worn(outfit, rig, BuddyLife.of(rig, true), set(outfit), true, true));
        if (outfit.thing(Slot.WINGS) != null && s.chestEquipment.has(DataComponents.GLIDER)) s.chestEquipment = ItemStack.EMPTY;
    }

    /** Shows a kill effect where the figure of the menu would stand. */
    public static void act(AvatarRenderState s, Thing effect, int style, float time, int color, Rig rig) {
        rig.motion.color = color;
        s.isInvisible = s.isInvisibleToPlayer = true;
        s.setData(ACT, new Act(effect, style, time, rig));
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState s, float yRot, float xRot) {
        Act act = s.getData(ACT);
        if (act != null) {
            pose.pushPose();
            pixels(pose);
            pose.translate(0, -24, 0);
            Ink.submit(pose, out, light, act.rig.model(act.effect, act.style, act.time, 0), true);
            pose.popPose();
        }
        Worn w = s.getData(WORN);
        if (w == null || s.isInvisible || w.rig.far > 128) return;
        long from = Performance.start();
        wear(pose, out, light, s, w);
        Performance.stop(w.own ? Performance.YOURS : Performance.OTHERS, from);
    }

    private void wear(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState s, Worn w) {
        // not Anim.time(): that one stands still when the animations of the menu are off
        float t = Math.floorMod(Anim.now(), 3_600_000_000_000L) / 1e9f;
        Outfit o = w.outfit;
        Rig rig = w.rig;
        Fit fit = o.fit();
        boolean own = w.own;
        Performance.Limits l = Performance.limits();
        // your own things are at a distance of 0
        float far = rig.far, close = far * lens;
        long wait = own ? Performance.ownPause() : pause(far, rig.rank);
        rig.rough = close > 10 || rig.share != Rig.EVERYTHING && close > 5;
        rig.least = close > 10 ? far * dot : 0;
        Thing hat = o.thing(Slot.HAT), face = o.thing(Slot.FACE), wings = o.thing(Slot.WINGS), buddy = o.thing(Slot.BUDDY), aura = o.thing(Slot.AURA);
        boolean some = rig.share <= Rig.SOME, here = far <= l.distance(), there = far <= l.distance() * 2;
        float hatSize = rig.grow(Slot.HAT, hat != null && there), faceSize = rig.grow(Slot.FACE, face != null && some && here), wingSize = rig.grow(Slot.WINGS, wings != null && some && there);
        float buddySize = rig.grow(Slot.BUDDY, buddy != null && some && here && (own || Performance.buddies()) && !EmoteLayer.together(s));
        // who sneaks wants to hide
        boolean hides = !own && (s.isDiscrete || !Outfits.effects());
        float auraSize = rig.grow(Slot.AURA, (aura != null || w.set != null) && rig.share == Rig.EVERYTHING && here && !hides && (w.menu || !Performance.calm()));
        boolean onHead = buddy != null && buddySize > 0 && rig.place == Rig.HEAD;
        if (hat != null && hatSize > 0 || face != null && faceSize > 0 || onHead) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            pixels(pose);
            if (face != null && faceSize > 0) {
                pose.pushPose();
                bigger(pose, faceSize, 4);
                Ink.submit(pose, out, light, rig.model(face, o.style(Slot.FACE), t, wait), own);
                pose.popPose();
            }
            float size = fit.size(Fit.HAT_SIZE) * hatSize, top = 8 + 0.5f * rig.motion.hair;
            if (hat != null && hatSize > 0) {
                pose.pushPose();
                bigger(pose, size, 7);
                Ink.submit(pose, out, light, rig.model(hat, o.style(Slot.HAT), t, wait), own);
                pose.popPose();
                top = 8 + hat.size() * size;
            }
            if (onHead) {
                pose.translate(0, top, 0);
                bigger(pose, 0.8f * fit.size(Fit.BUDDY_SIZE) * buddySize, 0);
                Ink.submit(pose, out, light, w.life.model(rig, buddy, o.style(Slot.BUDDY), t, wait), own);
            }
            pose.popPose();
        }
        if (wings != null && wingSize > 0 && !s.chestEquipment.has(DataComponents.GLIDER)) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pixels(pose);
            if (!s.chestEquipment.isEmpty()) pose.translate(0, 0, -1);
            bigger(pose, fit.size(Fit.WINGS_SIZE) * wingSize, -3);
            Ink.submit(pose, out, light, rig.model(wings, o.style(Slot.WINGS), t, wait), own);
            pose.popPose();
        }
        // these need somebody who stands, sits or walks
        if (s.isFallFlying || s.isVisuallySwimming || s.swimAmount > 0 || s.deathTime > 0 || s.hasPose(Pose.SLEEPING)) return;
        if (buddy != null && buddySize > 0 && !onHead) {
            pose.pushPose();
            pixels(pose);
            EmoteLayer.undo(s, pose);
            pose.translate(rig.buddyX, rig.buddyY + (rig.place == Rig.GROUND ? 0 : 0.8f * Curves.wave(t, 0.4f)), rig.buddyZ);
            bigger(pose, fit.size(Fit.BUDDY_SIZE) * buddySize, 0);
            Ink.submit(pose, out, light, w.life.model(rig, buddy, o.style(Slot.BUDDY), t, wait), own);
            pose.popPose();
        }
        if ((aura != null || w.set != null) && auraSize > 0 && !hides) {
            pose.pushPose();
            pixels(pose);
            EmoteLayer.undo(s, pose);
            pose.translate(0, (s.isCrouching ? -24 + 2.13f : -24) + (w.menu ? 0 : lift()), 0);
            // it does not turn with the body
            if (!w.menu) pose.mulPose(TURN.rotationY((float) Math.toRadians(s.bodyRot)));
            bigger(pose, auraSize, 0);
            if (aura != null) Ink.submit(pose, out, light, rig.model(aura, o.style(Slot.AURA), t, wait), own);
            if (w.set != null) Ink.submit(pose, out, light, SetGlow.of(rig).model(w.set, rig, t, wait), own);
            pose.popPose();
        }
        // in the world a trail stays where they walked, see TrailShow; the figure of the menu runs on the spot
        Thing trail = w.menu && rig.motion.speed > 0.5f ? o.thing(Slot.TRAIL) : null;
        if (trail != null) {
            pose.pushPose();
            pixels(pose);
            pose.translate(0, -24, 0);
            rig.motion.trail = Trail.run(t, trail.size());
            Ink.submit(pose, out, light, rig.model(trail, o.style(Slot.TRAIL), t, 0), true);
            pose.popPose();
        }
    }

    /** Makes a thing bigger or smaller around a height that stays where it is. */
    private static void bigger(PoseStack pose, float size, float y) {
        if (size == 1) return;
        pose.translate(0, y * (1 - size), 0);
        pose.scale(size, size, size);
    }

    /** From the game's upside-down model space to the pixels of the brush. */
    private static void pixels(PoseStack pose) {
        pose.scale(1 / 16f, -1 / 16f, -1 / 16f);
    }
}
