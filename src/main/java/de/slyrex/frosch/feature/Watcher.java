package de.slyrex.frosch.feature;

import de.slyrex.frosch.feature.Moments.Moment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Looks at the player once per tick and tells {@link Moments} what changed. */
public final class Watcher {
    private static LocalPlayer last;
    private static String dimension = "";
    private static boolean inWorld, dead, low;
    private static int hurt, level;
    private static boolean eating;

    private Watcher() {
    }

    public static void tick(Minecraft mc) {
        LocalPlayer me = mc.player;
        if (me == null) {
            if (inWorld) Moments.happened(Moment.LEAVE);
            inWorld = false;
            last = null;
            return;
        }
        if (!inWorld) {
            inWorld = true;
            dimension = Session.dimension();
            Moments.happened(Moment.JOIN, Session.world());
        }
        if (me != last) {
            // a new body: after joining, dying and in another dimension
            last = me;
            level = me.experienceLevel;
            hurt = 0;
        }
        if (!dimension.equals(Session.dimension())) {
            dimension = Session.dimension();
            Moments.happened(Moment.DIMENSION, dimension);
        }
        if (me.isDeadOrDying() != dead) {
            dead = !dead;
            Moments.happened(dead ? Moment.DEATH : Moment.RESPAWN);
        }
        if (me.hurtTime > hurt) Moments.happened(Moment.HURT);
        hurt = me.hurtTime;
        boolean few = !dead && me.getHealth() <= 6;
        if (few && !low) Moments.happened(Moment.LOW_HEALTH);
        low = few || low && me.getHealth() <= 10 && !dead;
        // the level is only known a moment after joining, that is not a level up
        if (me.experienceLevel == level + 1 && me.tickCount > 100) Moments.happened(Moment.LEVEL_UP);
        level = me.experienceLevel;
        boolean eats = me.isUsingItem() && me.getUseItemRemainingTicks() <= 1 && me.getUseItem().getUseDuration(me) <= 80;
        if (eats && !eating) Moments.happened(Moment.EAT);
        eating = eats;
    }
}
