package de.slyrex.frosch.ui;

import de.slyrex.frosch.cosmetic.CosmeticLayer;
import de.slyrex.frosch.cosmetic.EmoteLayer;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Rig;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** The player's own figure in the menu with everything it wears. It can be turned to every side and its cape moves in the wind. */
public final class Portrait {
    /** The part of the menu a figure is drawn into. */
    public record Box(float x1, float y1, float x2, float y2) {
    }

    /** 0 = seen from behind, 180 = from the front; speed in degrees per second. */
    private static float turn = 202, speed, goal = Float.NaN;
    /** How fast it turns to its goal, and when the mouse turned it the last time; 0 = it is where it belongs. */
    private static float pull = 7;
    private static long touched;
    private static Consumer<AvatarRenderState> pose;
    private static float from, pulled;
    private static long last;
    /** All of these are only for the next figure: how fast it walks on the spot, where its head looks, and whether it sneaks or was hit. */
    private static float running, headTurn, headTilt;
    private static boolean sneaking, hurt;
    private static final Rig RIG = new Rig();

    private Portrait() {
    }

    /** Dragging with the mouse inside of the box turns the figure. */
    public static void turnable(Box b) {
        Ui.hitDrag(b.x1, b.y1, b.x2, b.y2, (x, y) -> {
            if (!Ui.dragged()) from = x;
            pulled += (from - x) * 2.2f;
            from = x;
            goal = Float.NaN;
            touched = Anim.now();
        });
        long now = Anim.now();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        if (Ui.dragging()) {
            if (touched != 0) touched = now;
            turn += pulled;
            if (dt > 0) speed += (pulled / dt - speed) * (1 - (float) Math.exp(-25 * dt));
        } else {
            // turns on a little when it is let go
            turn += speed * dt;
            speed *= (float) Math.exp(-4 * dt);
        }
        if (!Float.isNaN(goal)) turn += (goal - turn) * (1 - (float) Math.exp(-pull * dt));
        pulled = 0;
    }

    /** Turns to a side by itself, the short way around. */
    public static void face(float angle) {
        pull = 7;
        touched = 0;
        goal = angle + 360 * Math.round((turn - angle) / 360);
    }

    /** Turns back to a side softly when nobody has turned the figure for some seconds. Called every frame. */
    public static void comeBack(float angle, float seconds) {
        if (touched == 0 || Ui.dragging() || Anim.now() - touched < seconds * 1e9) return;
        face(angle);
        pull = 2.4f;
    }

    /** How the next figure stands: gets its state right before it is dressed and drawn. */
    public static void pose(Consumer<AvatarRenderState> how) {
        pose = how;
    }

    /** The next figure walks on the spot: 1 is running. From 0.5 on its trail can be seen. */
    public static void run(float speed) {
        running = Anim.to("portraitRuns", speed, 9);
    }

    public static void sneak(boolean on) {
        sneaking = on;
    }

    /** The next figure looks at something this far to the right of and below its head, but turns its head only by some degrees. */
    public static void lookAt(float right, float below, float most) {
        // where the head has to point to, seen from the body: to the front is 180
        float way = 180 - (float) Math.toDegrees(Math.atan2(right, 110)) - angle();
        way -= 360 * Math.round(way / 360);
        // whatever is behind its back does not matter to it
        float sees = Anim.clamp((150 - Math.abs(way)) / 50);
        headTurn = Anim.to("portraitTurns", Math.max(-most, Math.min(most, way)) * sees, 7);
        headTilt = Anim.to("portraitTilts", Math.max(-most, Math.min(most, (float) Math.toDegrees(Math.atan2(below, 170)))) * 0.7f * sees, 7);
    }

    /** The next figure lights up as if somebody had hit it. */
    public static void hurt(boolean on) {
        hurt = on;
    }

    /** The side the figure is seen from right now. */
    public static float angle() {
        return turn + 5 * (float) Math.sin(Anim.time() * 0.8f);
    }

    /** The height of a figure that has to fit under a ceiling together with its hat. */
    public static float under(float room, float height, Outfit outfit) {
        Thing hat = outfit.thing(Wardrobe.Slot.HAT);
        return hat == null ? height : Math.min(height, room / (1 + hat.size() / 32));
    }

    /** Draws the player standing on a point. False when there is no world. */
    public static boolean draw(float cx, float bottom, float height, float tilt, Outfit outfit, Box box) {
        float run = running;
        boolean low = sneaking;
        running = 0;
        sneaking = false;
        Consumer<AvatarRenderState> how = pose;
        pose = null;
        LivingEntity player = Minecraft.getInstance().player;
        if (player == null) return false;
        EntityRenderer<? super LivingEntity, ?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        EntityRenderState state = renderer.createRenderState(player, 1);
        state.nameTag = null;
        state.nameTagAttachment = null;
        if (state instanceof LivingEntityRenderState body) {
            body.bodyRot = angle();
            body.yRot = headTurn;
            body.xRot = headTilt;
            headTurn = headTilt = 0;
            body.scale = 1;
            // always standing, also after dying or while gliding
            body.deathTime = 0;
            body.hasRedOverlay = hurt;
            hurt = false;
            body.isAutoSpinAttack = false;
            body.bedOrientation = null;
            body.pose = low ? Pose.CROUCHING : Pose.STANDING;
            body.walkAnimationSpeed = 0.85f * run;
            body.walkAnimationPos = Anim.seconds("portraitSteps", 5 + 8 * run);
        }
        if (state instanceof AvatarRenderState avatar) {
            EmoteLayer.none(avatar);
            avatar.isCrouching = low;
            avatar.isFallFlying = avatar.isVisuallySwimming = avatar.isPassenger = false;
            avatar.swimAmount = avatar.elytraRotX = 0;
            float t = Anim.time();
            avatar.capeFlap = 4 + 2.5f * (float) Math.sin(t * 1.7f);
            avatar.capeLean = 14 + 9 * (float) Math.sin(t * 1.1f);
            avatar.capeLean2 = 3 * (float) Math.sin(t * 0.9f);
            avatar.capeLean += 34 * run;
            if (how != null) how.accept(avatar);
            RIG.motion.speed = run;
            CosmeticLayer.dress(avatar, outfit, RIG);
        }
        show(state, cx, bottom, height, tilt, box);
        return true;
    }

    /** Draws somebody else, who does not have to be near or on this server. how sets the way they stand, outfit may be null. */
    public static void guest(PlayerSkin skin, Outfit outfit, Rig rig, Consumer<AvatarRenderState> how, float cx, float bottom, float height, float tilt, Box box) {
        AvatarRenderState state = new AvatarRenderState();
        state.entityType = EntityTypes.PLAYER;
        state.skin = skin;
        state.pose = Pose.STANDING;
        state.scale = 1;
        state.bodyRot = 180;
        float t = Anim.time();
        state.ageInTicks = t * 20;
        state.capeFlap = 4 + 2.5f * (float) Math.sin(t * 1.7f);
        state.capeLean = 14 + 9 * (float) Math.sin(t * 1.1f);
        how.accept(state);
        if (outfit != null) CosmeticLayer.dress(state, outfit, rig);
        show(state, cx, bottom, height, tilt, box);
    }

    /** Plays a finisher where the figure would stand. False when there is no world. */
    public static boolean act(Thing effect, int style, float time, float cx, float bottom, float height, float tilt, Box box) {
        AbstractClientPlayer player = Minecraft.getInstance().player;
        if (player == null) return false;
        AvatarRenderState state = new AvatarRenderState();
        state.entityType = EntityTypes.PLAYER;
        state.skin = player.getSkin();
        state.bodyRot = angle();
        CosmeticLayer.act(state, effect, style, time, Gfx.ACCENT & 0xFFFFFF, RIG);
        show(state, cx, bottom, height, tilt, box);
        return true;
    }

    private static void show(EntityRenderState state, float cx, float bottom, float height, float tilt, Box box) {
        state.lightCoords = 15728880;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        // these pictures ignore the scale of the menu, so the place on the screen is worked out here
        // and their box can only be on whole units, so the figure is moved inside of it by the rest
        GuiGraphicsExtractor g = Gfx.raw();
        Vector2f at = g.pose().transformPosition(new Vector2f(cx, bottom)), a = g.pose().transformPosition(new Vector2f(box.x1, box.y1)), b = g.pose().transformPosition(new Vector2f(box.x2, box.y2));
        float size = height * Math.abs(g.pose().m00()) * Gfx.grown() / 2.05f;
        int x1 = Math.round(a.x), y1 = Math.round(a.y), x2 = Math.round(b.x), y2 = Math.round(b.y);
        if (size < 1 || x2 <= x1 || y2 <= y1) return;
        Vector3f middle = new Vector3f((at.x - (x1 + x2) / 2f) / size, (at.y - (y1 + y2) / 2f) / size - 0.025f, 0);
        // the last turn is for names: they always look at the camera
        g.entity(state, size, middle, new Quaternionf().rotateZ((float) Math.PI).rotateX(-tilt), new Quaternionf().rotateX(-tilt), x1, y1, x2, y2);
    }
}
