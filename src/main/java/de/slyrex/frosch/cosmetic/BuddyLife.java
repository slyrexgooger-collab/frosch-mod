package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Acts.Sign;
import de.slyrex.frosch.cosmetic.Acts.Trick;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.ui.Anim;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Brings a buddy to life: it feels something, does tricks, shows signs, holds an umbrella and looks at its friends.
 * There is one for every place where a buddy is drawn, and what it feels is in its {@link Mind}. Your own buddy has
 * the same mind everywhere and hears from BuddyCare what happens to you. The buddies of others only react to what
 * everybody can see, so they never tell more about their players than the game does.
 */
public final class BuddyLife {
    /** What a buddy feels and does right now. All times are those of {@link Anim#now}. */
    public static final class Mind {
        /** A feeling that passes, and when. */
        private int strong;
        private long until;
        private int mood;
        private long since, last;
        private Trick trick;
        private long trickAt;
        private Sign sign;
        private long signAt, signEnd;
        /** When it was startled, and when it struck out together with its player. */
        private long jolt, lunge;
        /** Few hearts, or its player has just died. Only your own buddy knows that. */
        public boolean weak, sad;
        private boolean wet, sneaks, tired;
        /** The same from 0 to 1, so that the umbrella and the cloud come and go softly. */
        private float umbrella, duck, grief;

        /** What it has seen of its player. */
        private long looked, still;
        private double x, z;
        private float head;
        private boolean night, swings;
        private int hurt;

        private Mind() {
        }

        /** It feels something for some seconds, one of the moods in {@link Motion}. */
        public void feel(int mood, float seconds) {
            wake();
            strong = mood;
            until = Anim.now() + (long) (seconds * 1e9);
        }

        public void play(Trick trick) {
            wake();
            this.trick = trick;
            trickAt = Anim.now();
            sign = null;
            until = 0;
        }

        public void show(Sign sign, float seconds) {
            wake();
            this.sign = sign;
            signAt = Anim.now();
            signEnd = signAt + (long) (seconds * 1e9);
        }

        /** It jumps in the air. */
        public void startle() {
            wake();
            jolt = Anim.now();
        }

        /** Somebody moves, so it does not fall asleep. */
        public void wake() {
            still = Anim.now();
            tired = false;
        }

        /** There is no world, so there is no weather and nobody to look at. */
        public void rest() {
            weak = sad = wet = sneaks = tired = false;
        }

        /** The trick it does right now, or null. */
        public Trick trick() {
            return trick;
        }

        /** How it looks right now, one of the moods in {@link Motion}. */
        public int mood() {
            return mood;
        }

        public boolean wet() {
            return wet;
        }

        /** Looks at what everybody can see of a player: rain, night, sneaking, standing still, being hurt and striking. */
        public void watch(AbstractClientPlayer p) {
            long now = Anim.now();
            sneaks = p.isCrouching();
            if (now - looked > 500_000_000L) {
                looked = now;
                boolean sky = Session.dimension().equals("overworld");
                long time = Math.floorMod(p.level().getOverworldClockTime(), 24000L);
                night = sky && time > 13000 && time < 23000;
                wet = sky && !p.isInWater() && p.level().isRainingAt(p.blockPosition().above());
                if (Math.abs(p.getX() - x) + Math.abs(p.getZ() - z) > 0.3 || Math.abs(p.getYHeadRot() - head) > 3) still = now;
                x = p.getX();
                z = p.getZ();
                head = p.getYHeadRot();
                tired = now - still > (night ? 15_000_000_000L : 150_000_000_000L);
            }
            if (p.hurtTime > hurt) {
                startle();
                if (now > until || strong == Motion.SCARED) feel(Motion.SCARED, 1.3f);
            }
            hurt = p.hurtTime;
            if (p.isSwinging() && !swings) lunge = now;
            swings = p.isSwinging();
        }

        /** Tells the painter how the buddy feels right now. */
        private void live(Motion m) {
            long now = Anim.now();
            float k = 1 - (float) Math.exp(-7 * Math.min(0.1f, (now - last) / 1e9f));
            last = now;
            if (trick != null && ago(trickAt) >= trick.seconds) trick = null;
            if (now > signEnd) sign = null;
            boolean feels = FroschConfig.get().pet.feels;
            int next = trick != null ? trick == Trick.NAP ? Motion.ASLEEP : Motion.CALM : !feels ? Motion.CALM : now < until ? strong : weak ? Motion.SCARED : tired ? Motion.ASLEEP : Motion.CALM;
            if (next != mood) {
                mood = next;
                since = now;
            }
            m.mood = mood;
            m.moodFor = ago(since);
            umbrella += ((wet && feels ? 1 : 0) - umbrella) * k;
            duck += ((sneaks ? 1 : 0) - duck) * k;
            grief += ((sad && feels ? 1 : 0) - grief) * k;
        }

        /** Moves the whole buddy around its feet. False while it cannot be seen. */
        private boolean move(Brush b, float top) {
            float j = hill(clamp(ago(jolt) / 0.4f)), l = hill(clamp(ago(lunge) / 0.3f));
            b.move(0, 3.4f * j, 2.2f * l).turnX(13 * l + 8 * grief).turnZ(7 * j);
            b.size(1 + 0.12f * duck, 1 - 0.28f * duck - 0.07f * grief, 1 + 0.12f * duck);
            return trick == null || Acts.move(b, trick, ago(trickAt), top / 2);
        }

        /** What is around it and does not move with its body. */
        private void around(Brush b, float t, float top, float wide, float front, int color) {
            if (grief > 0.02f) Acts.gloom(b, t, grief, top);
            else if (umbrella > 0.02f) Acts.umbrella(b, t, umbrella, top, wide);
            if (trick != null) Acts.props(b, trick, ago(trickAt), top, wide, color);
            else if (sign != null) Acts.sign(b, sign, ago(signAt), -ago(signEnd), sign == Sign.MUNCH ? top : top + 5 * Math.max(umbrella, grief), wide, front);
        }

        private static float ago(long at) {
            return (Anim.now() - at) / 1e9f;
        }
    }

    /** What your own buddy feels. */
    public static final Mind MINE = new Mind();
    /** How big your own buddy has grown, 1 is the normal size. */
    public static float grown = 1;

    /** Friends stand at most this many blocks apart, and only the nearest players are compared. */
    private static final double NEAR = 4;
    private static final int MOST = 5;

    private static final Map<Rig, BuddyLife> ALL = new WeakHashMap<>();
    private static final Brush SCRATCH = new Brush();

    private final Mind mind;
    private final Brush brush = new Brush();
    /** What is painted, and how big it is: the height of its head, to the sides and to the front. */
    private Thing thing, hat;
    private int style, hatStyle;
    private float top = 8, wide = 4.5f, front = 4;
    private long painted;
    /** Which way it looks, and until when there is a friend in the direction goal. */
    private float look, goal;
    private long friend, turned;

    private BuddyLife(Mind mind) {
        this.mind = mind;
    }

    /** Your own buddy for a place in the menu or in the HUD. */
    public static BuddyLife mine() {
        return new BuddyLife(MINE);
    }

    static BuddyLife of(Rig rig, boolean own) {
        return ALL.computeIfAbsent(rig, r -> new BuddyLife(own ? MINE : new Mind()));
    }

    /** The life of the buddy of a player in the world. Your own one is told everything by BuddyCare. */
    static BuddyLife of(Rig rig, AbstractClientPlayer player, boolean own) {
        BuddyLife life = of(rig, own);
        if (!own) life.mind.watch(player);
        return life;
    }

    /** The buddy with everything it does. It is painted again when the last time is longer ago than wait nanoseconds. */
    Brush model(Rig rig, Thing buddy, int style, float t, long wait) {
        long now = Anim.now();
        if (buddy == thing && style == this.style && now - painted < wait) return brush;
        painted = now;
        brush.rough = rig.rough;
        brush.least = rig.least;
        paint(brush.clear(), buddy, style, t, rig.motion);
        return brush;
    }

    /** Paints your own buddy with its feet at 0, 0, 0, or the frog if you have none. */
    public void paint(Brush b, float t, Motion m) {
        Outfit o = Outfit.mine();
        Thing buddy = o.thing(Slot.BUDDY);
        m.hat = buddy == null ? null : o.fit().buddyHat(o.thing(Slot.HAT));
        m.hatStyle = m.hat != null && m.hat == o.thing(Slot.HAT) ? o.style(Slot.HAT) : 0;
        paint(b, buddy == null ? Wardrobe.all(Slot.BUDDY).get(0) : buddy, buddy == null ? 0 : o.style(Slot.BUDDY), t, m);
    }

    /** How high its head is, in pixels. */
    public float top() {
        return top;
    }

    private void paint(Brush b, Thing buddy, int style, float t, Motion m) {
        mind.live(m);
        m.style = style;
        if (buddy != thing || style != this.style || m.hat != hat || m.hatStyle != hatStyle) measure(buddy, style, m);
        try {
            b.push();
            if (mind == MINE) b.size(grown);
            b.push();
            turn(b, t);
            if (mind.move(b, top)) Rig.paint(buddy, b, t, m);
            b.pop();
            b.bright(false).light(false).skin(Brush.GRAIN);
            mind.around(b, t, top, wide, front, m.color);
            b.pop();
        } catch (RuntimeException e) {
            // its painter failed and has emptied the brush, Rig has told the log about it
            b.clear();
        }
    }

    /** Looks how big the buddy is together with its hat. Tiny things fly around it and do not count, and some buddies jump: the lowest of four pictures is right. */
    private void measure(Thing buddy, int style, Motion m) {
        thing = buddy;
        this.style = style;
        hat = m.hat;
        hatStyle = m.hatStyle;
        int mood = m.mood;
        m.mood = Motion.CALM;
        top = wide = front = 99;
        for (int i = 0; i < 4; i++) {
            Rig.paint(buddy, SCRATCH.clear(), i * 1.7f, m);
            float high = 0, far = 0, near = 0;
            for (int layer = Brush.SOLID; layer <= Brush.GLASS; layer++) {
                Brush.Faces f = SCRATCH.faces[layer];
                for (int o = 0; o < f.count * 20; o += 20) {
                    float dx = f.at[o] - f.at[o + 10], dy = f.at[o + 1] - f.at[o + 11], dz = f.at[o + 2] - f.at[o + 12];
                    if (!f.closed[o / 20] || dx * dx + dy * dy + dz * dz < 3) continue;
                    for (int k = o; k < o + 20; k += 5) {
                        high = Math.max(high, f.at[k + 1]);
                        far = Math.max(far, Math.abs(f.at[k]));
                        near = Math.max(near, f.at[k + 2]);
                    }
                }
            }
            top = Math.min(top, high);
            wide = Math.min(wide, far);
            front = Math.min(front, near);
        }
        top = Math.max(3, Math.min(18, top));
        wide = Math.max(2.5f, Math.min(6, wide));
        front = Math.max(1.5f, Math.min(5, front));
        m.mood = mood;
    }

    // ---------- friends ----------

    /** Turns to a friend, and both hop at the same time because they share one clock. */
    private void turn(Brush b, float t) {
        long now = Anim.now();
        boolean met = now < friend;
        float way = (met ? goal : 0) - look, dt = Math.min(0.1f, (now - turned) / 1e9f);
        turned = now;
        look += (way - 360 * Math.round(way / 360)) * (1 - (float) Math.exp(-5 * dt));
        b.turnY(look);
        float hops = fract(t / 5) * 5 / 0.65f;
        if (met && hops < 3) b.move(0, 3.4f * hill(part(fract(hops), 0.15f, 0.85f)), 0);
    }

    /** Somebody in this picture: where they and their buddy are in the world, and how they are turned. */
    private record Seen(Outfit outfit, Sets.Found set, BuddyLife life, SetGlow glow, double far, double x, double y, double z, double bx, double bz, float yaw, float head) {
    }

    private static final List<Seen> SEEN = new ArrayList<>();

    /** Remembers a player who does not hide, to find friends when the picture is done. */
    static void seen(AvatarRenderState s, Outfit o, Sets.Found set, Rig rig, BuddyLife life, SetGlow glow) {
        if (s.isDiscrete) return;
        float sin = sin(s.bodyRot), cos = cos(s.bodyRot);
        SEEN.add(new Seen(o, set, life, glow, s.distanceToCameraSq, s.x, s.y, s.z, s.x + (rig.buddyX * cos - rig.buddyZ * sin) / Rig.PIXELS, s.z + (rig.buddyX * sin + rig.buddyZ * cos) / Rig.PIXELS,
                s.bodyRot, rig.place == Rig.HEAD ? s.yRot : 0));
    }

    /** Called after every picture of the world: the same kind of buddies look at each other, the same full sets share sparks. */
    static void drawn() {
        if (SEEN.size() > 1) {
            SEEN.sort(Comparator.comparingDouble(Seen::far));
            int n = Math.min(MOST, SEEN.size());
            for (int i = 0; i < n; i++) {
                Seen a = SEEN.get(i), best = null;
                double least = NEAR * NEAR;
                for (int k = 0; k < n; k++) {
                    Seen b = SEEN.get(k);
                    double d = (a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) + (a.z - b.z) * (a.z - b.z);
                    if (k == i || d > NEAR * NEAR) continue;
                    if (k > i && a.set != null && b.set != null && a.set.big() && b.set.big() && a.set.set() == b.set.set()) {
                        a.glow.meet((float) (b.x - a.x) * Rig.PIXELS, (float) (b.y - a.y) * Rig.PIXELS, (float) (b.z - a.z) * Rig.PIXELS);
                    }
                    if (d > least || a.outfit.buddy().isEmpty() || !a.outfit.buddy().equals(b.outfit.buddy())) continue;
                    least = d;
                    best = b;
                }
                if (best != null) a.life.meet(best.bx - a.bx, best.bz - a.bz, a.yaw, a.head);
            }
        }
        SEEN.clear();
    }

    /** For the next moment there is a friend in this direction of the world. */
    private void meet(double dx, double dz, float yaw, float head) {
        float s = sin(yaw), c = cos(yaw);
        friend = Anim.now() + 300_000_000L;
        goal = (float) Math.toDegrees(Math.atan2(dx * c + dz * s, dz * c - dx * s)) + head;
    }
}
