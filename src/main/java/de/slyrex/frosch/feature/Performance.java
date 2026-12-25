package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PerformanceSettings;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.FroschScreen;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;

/**
 * Measures what the mod costs, and says how much of the other players is shown. In the automatic mode it watches how
 * fast the game runs and goes down and up in small steps, so that the cosmetics are never the reason for a slow game.
 */
public final class Performance {
    /** What is measured. */
    public static final int YOURS = 0, OTHERS = 1, HUD = 2, SKY = 3, MENU = 4;
    public static final String[] MODES = {"Automatic", "Beautiful", "Fast", "Own limits"};
    public static final int AUTOMATIC = 0, BEAUTIFUL = 1, FAST = 2, OWN = 3;
    /** So many seconds are kept for the chart. */
    public static final int SECONDS = 60;

    /**
     * What is shown of others.
     *
     * @param everything so many of the nearest players show everything
     * @param some       so many after them show no aura and no trail; all the others only have a hat and a cape
     * @param distance   up to how many blocks buddies, masks, auras and trails are shown; hats and wings twice as far
     * @param rate       how many times a second the things of somebody next to you move; further away it is less
     */
    public record Limits(int everything, int some, int distance, int rate) {
    }

    /** The steps of the automatic mode, the most beautiful one first. */
    private static final Limits[] STEPS = {new Limits(8, 24, 56, 60), new Limits(6, 16, 48, 45), new Limits(4, 12, 40, 35), new Limits(3, 8, 32, 30), new Limits(2, 6, 24, 25)};
    private static final Limits ALL = new Limits(40, 60, 64, 60), FEW = new Limits(2, 6, 24, 25);
    private static Limits own = STEPS[0];

    /** Nanoseconds in this second, then milliseconds for each picture: in the last second, and in the seconds before. */
    private static final long[] SPENT = new long[5];
    private static final float[] COST = new float[5];
    private static final float[][] PAST = new float[MENU][SECONDS];
    private static int ticks, newest, known, fps, around, dressed;
    private static long since, hudFrom, menuFrom, fought;
    /** The step of the automatic mode; for how many seconds it was too slow, and fast enough; how long it has to be fast enough; seconds since it went up. */
    private static int step, bad, good, patience = 8, raised = 1000;
    /** The game sorts, sends and draws what the mod gives to it. That takes about half as long again, and cannot be measured here. */
    private static final float WITH_GAME = 1.5f;

    private Performance() {
    }

    /** Called once when the game starts. */
    public static void init() {
        HudElementRegistry.attachElementBefore(FroschClient.id("hud"), FroschClient.id("hud_starts"), (g, delta) -> hudFrom = start());
        HudElementRegistry.attachElementAfter(FroschClient.id("hud"), FroschClient.id("hud_ends"), (g, delta) -> stop(HUD, hudFrom));
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (!(screen instanceof FroschScreen)) return;
            ScreenEvents.beforeExtract(screen).register((s, g, mx, my, delta) -> menuFrom = start());
            ScreenEvents.afterExtract(screen).register((s, g, mx, my, delta) -> stop(MENU, menuFrom));
        });
    }

    // ---------- measuring ----------

    public static long start() {
        return System.nanoTime();
    }

    public static void stop(int kind, long from) {
        SPENT[kind] += System.nanoTime() - from;
    }

    /** Stops one measurement and starts the next one. */
    public static long next(int kind, long from) {
        long now = System.nanoTime();
        SPENT[kind] += now - from;
        return now;
    }

    /** Called every tick, also in the main menu (then mc.player is null). */
    public static void tick(Minecraft mc) {
        if (++ticks < 20) return;
        ticks = 0;
        long now = System.nanoTime();
        float seconds = Math.min(5, (now - since) / 1e9f);
        since = now;
        fps = mc.getFps();
        float pictures = Math.max(1, fps * seconds);
        for (int i = 0; i < SPENT.length; i++) {
            // the HUD is hidden behind this menu: its last number is the one from playing
            if (i != HUD || !(mc.gui.screen() instanceof FroschScreen)) COST[i] = SPENT[i] / 1e6f / pictures;
            SPENT[i] = 0;
        }
        if (mc.level == null) {
            known = around = dressed = 0;
            return;
        }
        newest = (newest + 1) % SECONDS;
        known = Math.min(SECONDS, known + 1);
        for (int i = 0; i < PAST.length; i++) PAST[i][newest] = COST[i];
        if (FroschConfig.get().performance.mode == AUTOMATIC) decide(mc);
    }

    /** One step down when the game is slow because of the cosmetics, and up again when there was room for a while. */
    private static void decide(Minecraft mc) {
        // with vertical synchronization a picture always takes as long as the screen needs
        float goal = 0.95f * Math.min(mc.options.enableVsync().get() ? 58 : 100, mc.options.framerateLimit().get());
        float part = (COST[YOURS] + COST[OTHERS]) * WITH_GAME * fps / 1000;
        raised++;
        // below 45 the graphics card may be the slow one, and auras are work for it too
        if (fps < goal && part > 0.1f || fps < Math.min(45, goal) && around > 4 && step < 2) {
            good = 0;
            if (++bad < 2 || step == STEPS.length - 1) return;
            step++;
            bad = 0;
            // going up was too early, so it waits longer the next time
            if (raised < 40) patience = Math.min(120, patience * 2);
            return;
        }
        bad = 0;
        good++;
        if (step > 0 && good >= patience && (fps >= goal || part < 0.05f)) {
            step--;
            good = raised = 0;
        }
        if (step == 0 && good > 180) patience = 8;
    }

    /** Milliseconds for each picture in the last second. */
    public static float cost(int kind) {
        return COST[kind];
    }

    /** The same some seconds ago, without the menu. */
    public static float past(int kind, int secondsAgo) {
        return secondsAgo >= known ? 0 : PAST[kind][Math.floorMod(newest - secondsAgo, SECONDS)];
    }

    /** How far the current second is, 0 to 1. */
    public static float second() {
        return Math.min(1, (System.nanoTime() - since) / 1e9f);
    }

    /** For how many seconds there are numbers. 0 without a world. */
    public static int known() {
        return known;
    }

    public static int fps() {
        return fps;
    }

    /** Called after every picture: how many others wear something, and how many of them show everything. */
    public static void shown(int all, int everything) {
        around = all;
        dressed = everything;
    }

    public static int around() {
        return around;
    }

    public static int dressed() {
        return dressed;
    }

    // ---------- limits ----------

    /** 0 to {@link #lastStep}: how far the automatic mode had to go down. */
    public static int step() {
        return step;
    }

    public static int lastStep() {
        return STEPS.length - 1;
    }

    public static Limits limits() {
        PerformanceSettings c = FroschConfig.get().performance;
        return switch (c.mode) {
            case BEAUTIFUL -> ALL;
            case FAST -> FEW;
            case OWN -> own(Math.clamp(c.everything, 0, 40), Math.clamp(c.some, 0, 60), Math.clamp(c.distance, 16, 96), Math.clamp(c.rate, 15, 90));
            default -> STEPS[step];
        };
    }

    private static Limits own(int everything, int some, int distance, int rate) {
        Limits l = own;
        return l.everything == everything && l.some == some && l.distance == distance && l.rate == rate ? l : (own = new Limits(everything, some, distance, rate));
    }

    /** Nanoseconds until your own things are painted again: 90 times a second are enough on every screen. */
    public static long ownPause() {
        return (long) (1e9f / Math.min(90, limits().rate * 1.5f));
    }

    /** So many nanoseconds of each picture may be used for painting others. What does not fit in is painted for the next picture. */
    public static long paintTime() {
        return (long) (Math.max(0.25f, (step == 0 ? 50f : 30f) / Math.max(1, fps)) * 1e6f);
    }

    /** False if the buddies of others are hidden. */
    public static boolean buddies() {
        return FroschConfig.get().performance.buddies;
    }

    /** The player hit another one, or was hit by one. */
    public static void fight() {
        fought = Anim.millis();
    }

    /** True while auras and trails are gone, because the player fights and wants to see it well. */
    public static boolean calm() {
        return FroschConfig.get().performance.calmFights && Anim.millis() - fought < 8000;
    }
}
