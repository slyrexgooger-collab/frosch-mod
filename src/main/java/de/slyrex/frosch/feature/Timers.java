package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Timer;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashSet;
import java.util.Set;

/** Timers that ring. They keep running while the game is closed. */
public final class Timers {
    /** How long a finished timer rings. */
    private static final long RING = 6000;
    private static final Set<Timer> ANNOUNCED = new HashSet<>();

    private Timers() {
    }

    public static void start(String name, int seconds) {
        Timer t = new Timer();
        t.name = name;
        t.seconds = Math.max(1, seconds);
        FroschConfig.get().timers.add(t);
        restart(t);
    }

    public static void restart(Timer t) {
        t.left = 0;
        t.endsAt = System.currentTimeMillis() + t.seconds * 1000L;
        FroschConfig.save();
    }

    public static void pause(Timer t) {
        if (t.left > 0) {
            t.endsAt = System.currentTimeMillis() + t.left;
            t.left = 0;
        } else {
            t.left = Math.max(1, left(t));
            t.endsAt = 0;
        }
        FroschConfig.save();
    }

    /** Running, paused or ringing. */
    public static boolean started(Timer t) {
        return t.endsAt > 0 || t.left > 0;
    }

    public static boolean ringing(Timer t) {
        return t.endsAt > 0 && t.endsAt <= System.currentTimeMillis();
    }

    /** Milliseconds that are left. */
    public static long left(Timer t) {
        return t.left > 0 ? t.left : t.endsAt == 0 ? t.seconds * 1000L : Math.max(0, t.endsAt - System.currentTimeMillis());
    }

    /** 1:02:03 or 4:05 */
    public static String format(long millis) {
        long s = (millis + 999) / 1000;
        return s >= 3600 ? String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String.format("%d:%02d", s / 60, s % 60);
    }

    /** Called twice a second. */
    public static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        for (Timer t : FroschConfig.get().timers) {
            if (!ringing(t)) continue;
            long over = now - t.endsAt;
            if (ANNOUNCED.add(t)) {
                Moments.happened(Moments.Moment.TIMER, t.name);
                Toasts.show("Time is up", t.name, Icons.of(Items.CLOCK));
                FroschClient.notify("Timer \"" + t.name + (over > RING ? "\" ran out while you were away." : "\" is done."), ChatFormatting.GOLD);
            }
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL.value(), over / 500 % 2 == 0 ? 1.2f : 1.6f, 0.7f));
            if (over < RING) continue;
            // finished: stays in the list and can be started again
            ANNOUNCED.remove(t);
            t.endsAt = 0;
            FroschConfig.save();
        }
    }
}
