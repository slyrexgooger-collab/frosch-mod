package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Looks closer while the zoom key is held, like a spyglass. It changes nothing but the player's own view. */
public final class Zoom {
    public static KeyMapping key;
    /** Changed with the mouse wheel while zooming. */
    private static double wheel = 1;
    private static double now = 1;
    private static long last;

    private Zoom() {
    }

    public static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        return FroschConfig.get().zoom && key != null && key.isDown() && mc.gui.screen() == null && mc.player != null;
    }

    /** How many times closer things look in this frame. */
    public static double factor() {
        FroschConfig c = FroschConfig.get();
        boolean on = active();
        if (!on) wheel = 1;
        double target = on ? Math.max(1.2, Math.min(40, c.zoomFactor * wheel)) : 1;
        long t = Anim.now();
        double dt = Math.min(0.1, (t - last) / 1e9);
        last = t;
        if (!c.zoomSmooth) now = target;
        else now = Math.exp(Math.log(now) + (Math.log(target) - Math.log(now)) * (1 - Math.exp(-dt * 16)));
        if (Math.abs(now - target) < 0.002 * target) now = target;
        return now;
    }

    /** The field of view that belongs to the zoom. */
    public static float fov(float fov) {
        double f = factor();
        return f == 1 ? fov : (float) Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(fov) / 2) / f));
    }

    /** Mouse wheel: closer or farther. True if the zoom used it. */
    public static boolean scroll(double amount) {
        if (!FroschConfig.get().zoomScroll || !active() || amount == 0) return false;
        wheel = Math.max(0.3, Math.min(10, wheel * (amount > 0 ? 1.2 : 1 / 1.2)));
        return true;
    }

    /** The mouse gets slower, so aiming stays easy. */
    public static double mouse() {
        return 1 / now;
    }
}
