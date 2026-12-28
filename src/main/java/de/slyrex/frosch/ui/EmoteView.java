package de.slyrex.frosch.ui;

import de.slyrex.frosch.cosmetic.Emote;
import de.slyrex.frosch.cosmetic.EmoteLayer;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Rig;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.phone.People;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.UUID;

/** The player making an emote, for the wheel and the menu. In one for two somebody else joins in. Works without a world too. */
public final class EmoteView {
    /** Seconds from standing still into an emote and back, and how long it rests before it starts again. */
    private static final float IN = 0.22f, OUT = 0.26f, REST = 0.9f;
    /** The one who joins in. */
    private static final PlayerSkin GUEST = DefaultPlayerSkin.get(new UUID(7, 11));
    /** Model pixels in a height of 1, see {@link Portrait}. */
    private static final float PIXELS = 17.07f * 2.05f;

    private final Rig one = new Rig(), two = new Rig();

    /** How long one round takes together with the rest after it. */
    public static float round(Emote e) {
        return e.endless() ? e.seconds() : e.seconds() + REST;
    }

    /**
     * Draws an emote t seconds after its start, again and again; below 0 it stands still in its best moment.
     * side is where the player looks: 180 is to the front, 90 to the right.
     */
    public void draw(Emote e, float t, boolean plain, float cx, float bottom, float height, float room, float side, float tilt, Portrait.Box box) {
        int round = t < 0 ? 0 : (int) (t / round(e));
        boolean still = t < 0;
        float at = still ? e.moment() : e.endless() ? t : t - round * round(e), much = still ? 1 : Anim.inOut(Anim.clamp(at / IN)) * (e.endless() ? 1 : 1 - Anim.inOut(Anim.clamp((at - e.seconds()) / OUT)));
        Outfit worn = Outfit.mine();
        // small pictures only have room for what is on the body
        if (plain) worn = worn.with(Slot.AURA, "").with(Slot.TRAIL, "").with(Slot.BUDDY, "");
        PlayerSkin me = People.skin(People.me());
        if (!e.two()) {
            Portrait.guest(me, worn, one, s -> {
                s.bodyRot = side;
                EmoteLayer.dress(s, e, at, 0, 0, much);
            }, cx, bottom, Math.min(height, room / 34 * PIXELS), tilt, box);
            return;
        }
        // both stand on a line through the middle and look at each other; the nearer one is drawn last
        float turn = side - e.orbit(at), tall = Math.min(height, room / (e.gap() + 22) * PIXELS), half = e.gap() / 2 / PIXELS * tall;
        float x = half * (float) Math.sin(Math.toRadians(turn)), near = -half * (float) Math.cos(Math.toRadians(turn));
        int luck = round * 4 + 5;
        Outfit mine = worn;
        for (int i = 0; i < 2; i++) {
            boolean first = i == 0 == near > 0;
            float to = first ? -1 : 1;
            Portrait.guest(first ? me : GUEST, first ? mine : null, first ? one : two, s -> {
                s.bodyRot = first ? turn : turn + 180;
                EmoteLayer.dress(s, e, at, first ? 0 : 1, luck, much);
            }, cx + to * x, bottom + to * near * (float) Math.sin(tilt), tall, tilt, box);
        }
    }
}
