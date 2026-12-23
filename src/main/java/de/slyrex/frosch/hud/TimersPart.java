package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Timers;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;

import java.util.ArrayList;
import java.util.List;

/** Running timers with a ring that gets shorter. */
final class TimersPart extends HudPart {
    private static final int ROW = 18, WIDTH = 92;
    private static final FroschConfig.Timer SAMPLE = new FroschConfig.Timer();

    static {
        SAMPLE.name = "Timer";
        SAMPLE.seconds = 300;
        SAMPLE.left = 184_000;
    }

    TimersPart() {
        super("timers", "Timers", 0, 0, 5, 3);
    }

    @Override
    protected HudPart above() {
        return Hud.INFO;
    }

    @Override
    public boolean on() {
        return FroschConfig.get().hudTimers;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().hudTimers = on;
    }

    @Override
    protected boolean filled() {
        return !shown(false).isEmpty();
    }

    private static List<FroschConfig.Timer> shown(boolean sample) {
        List<FroschConfig.Timer> out = new ArrayList<>();
        for (FroschConfig.Timer t : FroschConfig.get().timers) if (Timers.started(t) && out.size() < 5) out.add(t);
        return out.isEmpty() && sample ? List.of(SAMPLE) : out;
    }

    @Override
    public int width(boolean sample) {
        return WIDTH;
    }

    @Override
    public int height(boolean sample) {
        return Math.max(1, shown(sample).size()) * (ROW + 3) - 3;
    }

    @Override
    protected void draw(boolean sample) {
        int y = 0;
        for (FroschConfig.Timer t : shown(sample)) {
            long left = Timers.left(t);
            boolean rings = Timers.ringing(t);
            int color = rings || left < 10_000 ? Gfx.RED : t.left > 0 ? Gfx.MUTED : Gfx.ACCENT;
            box(0, y, WIDTH, y + ROW);
            if (rings) Gfx.round(0, y, WIDTH, y + ROW, 6, Gfx.alpha(Gfx.RED, 0.25f + 0.2f * (float) Math.sin(Anim.time() * 9)));
            Gfx.arc(10, y + 9, 5.5f, 1.8f, 0, 360, 0x30FFFFFF);
            Gfx.arc(10, y + 9, 5.5f, 1.8f, 0, 360 * Anim.clamp(left / (t.seconds * 1000f)), color);
            String time = rings ? "Time is up" : Timers.format(left);
            float tw = Gfx.measure(true, Gfx.BODY, time);
            Gfx.small(Gfx.clipSmall(t.name, WIDTH - 30 - tw), 20, y + 6, Gfx.TEXT);
            Gfx.text(true, Gfx.BODY, time, WIDTH - 6 - tw, y + 5, color);
            y += ROW + 3;
        }
    }
}
