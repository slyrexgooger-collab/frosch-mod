package de.slyrex.frosch.hud;

import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.feature.Moments;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.ui.Anim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.entity.Entity;

/** Knows when a part of the HUD is shown: only in fights, only while moving, only on some servers ... */
public final class Rules {
    public static final String[] TIMES = {"Always", "In fights", "Not in fights", "While moving", "While standing", "In menus"};
    /** A fight is over when nothing happened for this long, and a walk after a short stop. In milliseconds. */
    private static final int FIGHT = 8000, WALK = 1200;

    private static long lastHit = -FIGHT, lastStep = -WALK;
    private static boolean fight, moving, menu, tab, debug;
    private static String world = "", dimension = "";

    static {
        Moments.listen((m, text) -> {
            if (m == Moments.Moment.HIT || m == Moments.Moment.CRIT || m == Moments.Moment.KILL || m == Moments.Moment.HURT) lastHit = Anim.millis();
        });
    }

    private Rules() {
    }

    /** Looks once per frame what the player does. */
    static void look(Minecraft mc) {
        long now = Anim.millis();
        Entity e = mc.player.getRootVehicle();
        if (Math.abs(e.getX() - e.xo) + Math.abs(e.getY() - e.yo) + Math.abs(e.getZ() - e.zo) > 0.01) lastStep = now;
        fight = now - lastHit < FIGHT;
        moving = now - lastStep < WALK;
        menu = mc.gui.screen() != null && !(mc.gui.screen() instanceof ChatScreen);
        tab = mc.options.keyPlayerList.isDown();
        debug = mc.getDebugOverlay().showDebugScreen();
        world = Session.world();
        dimension = Session.dimension();
    }

    static boolean allow(HudSettings.When w) {
        if (w.noTab && tab || w.noDebug && debug) return false;
        if (!w.dimensions.isEmpty() && !w.dimensions.contains(dimension) || !w.worlds.isEmpty() && !w.worlds.contains(world)) return false;
        return switch (w.time) {
            case 1 -> fight;
            case 2 -> !fight;
            case 3 -> moving;
            case 4 -> !moving;
            case 5 -> menu;
            default -> true;
        };
    }
}
