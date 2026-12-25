package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** The player's own effects with the time that is left. */
final class EffectsPart extends HudPart {
    private static final int ROW = 13, CELL = 26, MAX = 8;
    private static final String[] LAYOUTS = {"With names", "Only times", "Side by side"};
    private static final int NAMES = 0, BESIDE = 2;
    private static final String[] LEVELS = {"", " II", " III", " IV", " V"};

    private record Line(Identifier icon, String name, String time, boolean ending) {
    }

    private static final List<Line> SAMPLE = List.of(
            new Line(Gui.getMobEffectSprite(MobEffects.STRENGTH), "Strength II", "1:24", false),
            new Line(Gui.getMobEffectSprite(MobEffects.SPEED), "Speed II", "0:42", false),
            new Line(Gui.getMobEffectSprite(MobEffects.FIRE_RESISTANCE), "Fire Resistance", "0:08", true));
    private List<Line> lines = List.of();
    private long asked;

    EffectsPart() {
        super("effects", "Effect times", "Your effects with the time that is left", Group.FIGHT, Items.POTION, 0, 0.5f, 5, 0);
    }

    @Override
    public boolean on() {
        return FroschConfig.get().hudEffects;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().hudEffects = on;
    }

    @Override
    protected boolean filled() {
        return !lines(false).isEmpty();
    }

    private List<Line> lines(boolean sample) {
        long now = Anim.millis();
        if (now - asked >= 100 || now < asked) {
            asked = now;
            lines = read();
        }
        return lines.isEmpty() && sample ? SAMPLE : lines;
    }

    private static List<Line> read() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.getActiveEffects().isEmpty()) return List.of();
        List<Line> out = new ArrayList<>();
        List<MobEffectInstance> all = new ArrayList<>(mc.player.getActiveEffects());
        all.sort(Comparator.comparingInt(e -> e.isInfiniteDuration() ? Integer.MAX_VALUE : e.getDuration()));
        for (MobEffectInstance e : all) {
            if (!e.showIcon() || out.size() == MAX) continue;
            int s = e.getDuration() / 20, level = e.getAmplifier();
            String name = e.getEffect().value().getDisplayName().getString() + (level < LEVELS.length ? LEVELS[Math.max(0, level)] : " " + (level + 1));
            out.add(new Line(Gui.getMobEffectSprite(e.getEffect()), name, e.isInfiniteDuration() ? "∞" : String.format("%d:%02d", s / 60, s % 60),
                    !e.isInfiniteDuration() && s < 10));
        }
        return out;
    }

    @Override
    public int width(boolean sample) {
        if (choice(id) == BESIDE) return Math.max(1, lines(sample).size()) * CELL + 4;
        if (choice(id) != NAMES) return 50;
        float w = 60;
        for (Line l : lines(sample)) w = Math.max(w, measure(false, Gfx.SMALL, l.name) + 50);
        return Math.round(w);
    }

    @Override
    public int height(boolean sample) {
        return choice(id) == BESIDE ? 28 : Math.max(1, lines(sample).size()) * ROW + 6;
    }

    @Override
    protected void draw(boolean sample) {
        List<Line> lines = lines(sample);
        boolean beside = choice(id) == BESIDE, names = choice(id) == NAMES;
        int w = width(sample), n = 0;
        box(0, 0, w, height(sample));
        for (Line l : lines) {
            int color = l.ending ? Gfx.RED : accent();
            if (beside) center(true, Gfx.SMALL, l.time, 2 + n * CELL + CELL / 2f, 18, color);
            else {
                if (names) write(false, Gfx.SMALL, l.name, 20, n * ROW + 6.5f, plain());
                right(true, Gfx.SMALL, l.time, w - 6, n * ROW + 6.5f, color);
            }
            n++;
        }
        // the pictures come last: every one of them interrupts the texts
        n = 0;
        for (Line l : lines) {
            float a = strength() * (l.ending ? 0.7f + 0.3f * (float) Math.cos(Anim.time() * 7.85f) : 1);
            int s = beside ? 14 : 11, x = beside ? 2 + n * CELL + 6 : 5, y = beside ? 3 : n * ROW + 4;
            Gfx.raw().blitSprite(RenderPipelines.GUI_TEXTURED, l.icon, x, y, s, s, Gfx.alpha(0xFFFFFFFF, a));
            n++;
        }
    }

    @Override
    public int options(int x, int y, int w) {
        return Ui.choice(x, y, w, "Layout", LAYOUTS, choice(id), i -> choose(id, i));
    }
}
