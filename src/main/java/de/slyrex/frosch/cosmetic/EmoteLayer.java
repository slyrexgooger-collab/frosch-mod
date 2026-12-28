package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.item.ItemStack;

/** Brings an emote onto the picture of a player: the way the body is held, and what is painted for it. */
public final class EmoteLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    /** An emote in the middle of being played, handed from the player to the picture of the player. */
    private record Doing(Emote emote, Body body, float t, Brush[] brushes, boolean own) {
    }

    private static final RenderStateDataKey<Doing> DOING = RenderStateDataKey.create(() -> "froschmod emote");

    public EmoteLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    /** brushes: one for everything that is painted, or null for new ones. */
    static void dress(AvatarRenderState s, Emote emote, Body body, float t, Brush[] brushes, boolean own) {
        s.setData(DOING, new Doing(emote, body, t, brushes, own));
        if (body.much < 0.4f) return;
        // both hands are free
        s.rightHandItemState.clear();
        s.leftHandItemState.clear();
        s.rightHandItemStack = s.leftHandItemStack = ItemStack.EMPTY;
        s.rightArmPose = s.leftArmPose = HumanoidModel.ArmPose.EMPTY;
    }

    /** A figure in the menu makes an emote. role and luck are for the ones for two, a role below 0 waits for somebody. */
    public static void dress(AvatarRenderState s, Emote emote, float t, int role, int luck, float much) {
        Body b = new Body();
        b.much = much;
        b.role = Math.max(0, role);
        b.waits = role < 0;
        b.luck = luck;
        emote.hold(b, t);
        if (much > 0) dress(s, emote, b, t, null, true);
    }

    /** Ends what the real player does, for a figure in the menu. */
    public static void none(AvatarRenderState s) {
        s.setData(DOING, null);
    }

    // ---------- called by the game ----------

    public static void place(AvatarRenderState s, PoseStack pose) {
        Doing d = s.getData(DOING);
        if (d != null) d.body.place(pose);
    }

    public static void hold(AvatarRenderState s, HumanoidModel<?> model) {
        Doing d = s.getData(DOING);
        if (d != null) d.body.hold(model);
    }

    /** What follows bends with the upper body. */
    public static void bend(AvatarRenderState s, EntityModel<?> model, PoseStack pose) {
        if (s.getData(DOING) != null && model instanceof HumanoidModel<?> h) h.body.translateAndRotate(pose);
    }

    /** What follows does not move with the body. In the pixels of the brush, with 0 at the neck. */
    static void undo(AvatarRenderState s, PoseStack pose) {
        Doing d = s.getData(DOING);
        if (d != null) d.body.undo(pose);
    }

    /** Two do something together. Their buddies would be between them. */
    static boolean together(AvatarRenderState s) {
        Doing d = s.getData(DOING);
        return d != null && d.emote.two() && !d.body.waits;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState s, float yRot, float xRot) {
        Doing d = s.getData(DOING);
        if (d == null || s.isInvisible || d.body.much < 0.3f) return;
        int n = 0;
        for (Emote.Extra e : d.emote.extras) {
            Brush b = d.brushes == null ? new Brush() : d.brushes[n++].clear();
            float old = b.fade(d.body.much);
            e.show().paint(b, d.t, d.body);
            b.unfade(old);
            pose.pushPose();
            ModelPart part = switch (e.at()) {
                case ARM -> getParentModel().rightArm;
                case CHEST -> getParentModel().body;
                case GROUND -> null;
            };
            if (part != null) part.translateAndRotate(pose);
            pose.scale(1 / 16f, -1 / 16f, -1 / 16f);
            if (part == null) {
                d.body.undo(pose);
                pose.translate(0, -24, 0);
            }
            Ink.submit(pose, out, light, b, d.own);
            pose.popPose();
        }
    }
}
