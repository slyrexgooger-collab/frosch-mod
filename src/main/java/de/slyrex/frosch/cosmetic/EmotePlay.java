package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.phone.EmoteLine;
import de.slyrex.frosch.ui.Anim;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static de.slyrex.frosch.cosmetic.Curves.*;

/** Who makes which emote right now: the player and the others with the mod. An emote ends as soon as somebody moves, is hit or does something else. */
public final class EmotePlay {
    /** Seconds from standing still into an emote and back. */
    private static final float IN = 0.22f, OUT = 0.26f;
    /** Nobody waits longer for a partner, in seconds; how near a partner has to be, and how far somebody may slide away, in blocks. */
    private static final float WAIT = 20, NEAR = 3.6f, STILL = 0.45f;

    private static final class Act {
        final Emote emote;
        final Body body = new Body();
        final Brush[] brushes;
        final UUID with;
        /** In nanoseconds; ended 0 = it goes on. */
        long from = Anim.now(), ended;
        /** Where the player stood when it began; not a number until somebody sees it. */
        double x = Double.NaN, y, z;
        float heard;
        /** For two: how far they are turned around each other in the picture, in degrees. */
        float turn;

        Act(Emote emote, UUID with) {
            this.emote = emote;
            this.with = with;
            brushes = new Brush[emote.extras.size()];
            for (int i = 0; i < brushes.length; i++) brushes[i] = new Brush();
        }

        float time() {
            return (Anim.now() - from) / 1e9f;
        }

        void end() {
            if (ended == 0) ended = Anim.now();
        }
    }

    /** Somebody near who waits for a partner. */
    public record Offer(Player player, Emote emote) {
    }

    private static final Map<UUID, Act> ACTS = new HashMap<>();
    private static ClientLevel world;
    /** Where the camera was put for the emote, or null if it was not changed. */
    private static CameraType camera;

    private EmotePlay() {
    }

    // ---------- the own ones ----------

    /** Starts an emote. Returns what is in the way, or null. */
    public static String play(Emote e) {
        LocalPlayer me = Minecraft.getInstance().player;
        if (me == null) return "Join a world first.";
        if (!free(me)) return "Stand on the ground for that.";
        begin(me.getUUID(), e);
        if (FroschConfig.get().moves.share) EmoteLine.start(e.id());
        look(e);
        return null;
    }

    /** Joins somebody who waits. The server then tells everybody that it begins. */
    public static void join(Offer o) {
        LocalPlayer me = Minecraft.getInstance().player;
        if (me != null && free(me)) EmoteLine.join(o.player.getUUID(), o.emote.id());
    }

    public static void stop() {
        LocalPlayer me = Minecraft.getInstance().player;
        Act a = me == null ? null : ACTS.get(me.getUUID());
        if (a == null || a.ended != 0) return;
        a.end();
        if (a.emote.endless() || a.body.waits || a.with != null) EmoteLine.start("stop");
    }

    /** What the player does right now, or null. */
    public static Emote mine() {
        LocalPlayer me = Minecraft.getInstance().player;
        Act a = me == null ? null : ACTS.get(me.getUUID());
        return a == null || a.ended != 0 ? null : a.emote;
    }

    private static boolean free(LocalPlayer me) {
        return me.isAlive() && !me.isPassenger() && !me.isFallFlying() && !me.isSpectator() && !me.isSleeping() && me.getPose() == Pose.STANDING && (me.onGround() || me.isInWater());
    }

    /** Shows the player from outside, like the key F5: from the front, but from behind when somebody else will stand there. */
    private static void look(Emote e) {
        var o = Minecraft.getInstance().options;
        CameraType now = o.getCameraType();
        if (!FroschConfig.get().moves.camera || now != CameraType.FIRST_PERSON && now != camera) return;
        camera = e.two() ? CameraType.THIRD_PERSON_BACK : CameraType.THIRD_PERSON_FRONT;
        o.setCameraType(camera);
    }

    private static void lookBack() {
        var o = Minecraft.getInstance().options;
        if (o.getCameraType() == camera) o.setCameraType(CameraType.FIRST_PERSON);
        camera = null;
    }

    /** How far the player and a partner have to turn around each other, only in the own picture, so that they are seen from the side and not one behind the other. */
    private static float aside(LocalPlayer me, Player other) {
        if (Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON) return 0;
        float line = (float) Math.toDegrees(Math.atan2(me.getX() - other.getX(), other.getZ() - me.getZ())), now = Mth.wrapDegrees(line - me.getYRot());
        return Math.copySign(Math.clamp(Math.abs(now), 65f, 115f), now) - now;
    }

    /** Somebody near who waits for a partner, or null. */
    public static Offer offer() {
        LocalPlayer me = Minecraft.getInstance().player;
        if (me == null || world == null) return null;
        Offer best = null;
        double near = NEAR * NEAR;
        for (Map.Entry<UUID, Act> e : ACTS.entrySet()) {
            Act a = e.getValue();
            if (!a.body.waits || a.ended != 0 || e.getKey().equals(me.getUUID())) continue;
            Player p = world.getPlayerByUUID(e.getKey());
            if (p == null || p.isInvisible() || Math.abs(p.getY() - me.getY()) > 0.6 || p.distanceToSqr(me) > near) continue;
            near = p.distanceToSqr(me);
            best = new Offer(p, a.emote);
        }
        return best;
    }

    /** Players near who make an emote without an end: the player can dance with them. */
    public static List<Offer> dancers() {
        LocalPlayer me = Minecraft.getInstance().player;
        List<Offer> all = new ArrayList<>();
        if (me == null || world == null) return all;
        for (Map.Entry<UUID, Act> e : ACTS.entrySet()) {
            Act a = e.getValue();
            Player p = !a.emote.endless() || a.ended != 0 || !a.emote.open() || e.getKey().equals(me.getUUID()) ? null : world.getPlayerByUUID(e.getKey());
            if (p != null && !p.isInvisible() && p.distanceToSqr(me) < 100) all.add(new Offer(p, a.emote));
        }
        return all;
    }

    // ---------- from the server ----------

    /** Somebody starts an emote. One for two waits for a partner. */
    public static void begin(UUID who, Emote e) {
        Act a = new Act(e, null);
        a.body.waits = e.two();
        // whoever dances next to somebody with the same dance dances in time with them
        if (e.endless() && world != null) for (Map.Entry<UUID, Act> other : ACTS.entrySet()) {
            Act o = other.getValue();
            Player p = world.getPlayerByUUID(who), q = world.getPlayerByUUID(other.getKey());
            if (o.emote != e || o.ended != 0 || p == null || q == null || p == q || p.distanceToSqr(q) > 144) continue;
            float round = e.seconds();
            a.from -= (long) ((o.time() % round) * 1e9);
            a.heard = a.time();
            break;
        }
        ACTS.put(who, a);
    }

    public static void end(UUID who) {
        Act a = ACTS.get(who);
        if (a != null) a.end();
    }

    /** Two do it together. The first one has asked. luck is a number from 0 to 255 that is the same for everybody. */
    public static void pair(UUID one, UUID two, Emote e, int luck) {
        Act asks = ACTS.get(one);
        // nobody can be pulled into an emote who did not ask for it
        if (asks == null || !asks.body.waits || asks.ended != 0 || asks.emote != e) return;
        if (world == null || world.getPlayerByUUID(one) == null || world.getPlayerByUUID(two) == null) return;
        Act a = new Act(e, two), b = new Act(e, one);
        b.body.role = 1;
        b.from = a.from;
        a.body.luck = b.body.luck = luck;
        ACTS.put(one, a);
        ACTS.put(two, b);
        LocalPlayer me = Minecraft.getInstance().player;
        if (!me.getUUID().equals(one) && !me.getUUID().equals(two)) return;
        look(e);
        a.turn = b.turn = aside(me, world.getPlayerByUUID(me.getUUID().equals(one) ? two : one));
    }

    // ---------- every tick ----------

    public static void tick(Minecraft mc) {
        if (mc.level != world) {
            world = mc.level;
            ACTS.values().removeIf(a -> a.with != null || !a.emote.endless());
            if (mc.player != null) ACTS.remove(mc.player.getUUID());
        }
        if (camera != null && mine() == null) lookBack();
        LocalPlayer me = mc.player;
        if (me == null) return;
        Act mine = ACTS.get(me.getUUID());
        if (mine != null && mine.ended == 0 && (!free(me) || me.hurtTime > 0 || me.isSwinging() || pressed(mc))) stop();
        for (Map.Entry<UUID, Act> e : ACTS.entrySet()) {
            Act a = e.getValue();
            float t = a.time();
            if (a.ended == 0 && (a.body.waits ? t > WAIT : !a.emote.endless() && t >= a.emote.seconds())) a.end();
            Player p = world.getPlayerByUUID(e.getKey());
            if (FroschConfig.get().moves.sound && a.ended == 0 && !a.body.waits && a.body.role == 0 && p != null && p.distanceToSqr(me) < 400)
                a.emote.sounds(a.heard, t, c -> world.playLocalSound(p.getX(), p.getY() + 1, p.getZ(), c.sound(), SoundSource.PLAYERS, c.volume(), c.pitch(), false));
            a.heard = t;
        }
        ACTS.values().removeIf(a -> a.ended != 0 && Anim.now() - a.ended > OUT * 1e9);
    }

    /** The player wants to do something else. */
    private static boolean pressed(Minecraft mc) {
        var o = mc.options;
        for (KeyMapping k : new KeyMapping[]{o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump, o.keyShift, o.keyAttack, o.keyUse}) if (k.isDown()) return true;
        return false;
    }

    // ---------- the picture ----------

    /** Called for every player that will be drawn. */
    public static void dress(AbstractClientPlayer p, AvatarRenderState s) {
        Act a = ACTS.isEmpty() ? null : ACTS.get(p.getUUID());
        if (a == null) return;
        float t = a.time();
        if (Double.isNaN(a.x) || t < 0.6f) {
            a.x = s.x;
            a.y = s.y;
            a.z = s.z;
        }
        Act partner = a.with == null ? null : ACTS.get(a.with);
        if (Math.hypot(s.x - a.x, s.z - a.z) > STILL || Math.abs(s.y - a.y) > 0.6 || s.isCrouching || s.isPassenger || s.isFallFlying || s.isVisuallySwimming || s.hasRedOverlay || s.deathTime > 0
                || a.with != null && (partner == null || partner.ended != 0)) a.end();
        float much = smooth(Math.min(1, t / IN)) * (a.ended == 0 ? 1 : 1 - smooth(Math.min(1, (Anim.now() - a.ended) / 1e9f / OUT)));
        if (much <= 0 || s.isInvisible || s.isSpectator) return;
        Body b = a.body;
        a.emote.hold(b, t);
        b.much = much;
        if (partner != null && !Double.isNaN(partner.x)) meet(s, a, partner);
        if (s.nameTagAttachment != null) s.nameTagAttachment = s.nameTagAttachment.add(0, (Math.max(0, b.y) - b.low) * much / Rig.PIXELS, 0);
        EmoteLayer.dress(s, a.emote, b, t, a.brushes, p == Minecraft.getInstance().player);
    }

    /** Two who do something together look at each other and stand as near as they need to; only in the picture. */
    private static void meet(AvatarRenderState s, Act a, Act partner) {
        double dx = partner.x - a.x, dz = partner.z - a.z, far = Math.hypot(dx, dz);
        if (far > NEAR + 1.5) {
            a.end();
            return;
        }
        if (far < 0.05) {
            dx = a.body.role == 0 ? 1 : -1;
            dz = 0;
            far = 1;
        }
        double w = Math.toRadians(a.body.orbit + a.turn), x = (dx * Math.cos(w) - dz * Math.sin(w)) / far, z = (dx * Math.sin(w) + dz * Math.cos(w)) / far, half = a.emote.gap / Rig.PIXELS / 2;
        float much = a.body.much;
        s.x += ((a.x + partner.x) / 2 - x * half - s.x) * much;
        s.z += ((a.z + partner.z) / 2 - z * half - s.z) * much;
        s.bodyRot = Mth.rotLerp(much, s.bodyRot, (float) Math.toDegrees(Math.atan2(-x, z)));
        s.yRot = Mth.rotLerp(much, s.yRot, 0);
        s.xRot *= 1 - much;
    }
}
