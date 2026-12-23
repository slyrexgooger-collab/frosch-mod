package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** The player's own effects with the time that is left. */
final class EffectsPart extends HudPart {
    private static final int ROW = 13, MAX = 8;
    private static final String[] LEVELS = {"", " II", " III", " IV", " V"};

    private record Line(Identifier icon, String name, String time, boolean ending) {
    }

    private static final List<Line> SAMPLE = List.of(
            new Line(Gui.getMobEffectSprite(MobEffects.STRENGTH), "Strength II", "1:24", false),
            new Line(Gui.getMobEffectSprite(MobEffects.SPEED), "Speed II", "0:42", false),
            new Line(Gui.getMobEffectSprite(MobEffects.FIRE_RESISTANCE), "Fire Resistance", "0:08", true));

    EffectsPart() {
        super("effects", "Effect times", 0, 0.5f, 5, 0);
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

    private static List<Line> lines(boolean sample) {
        Minecraft mc = Minecraft.getInstance();
        List<Line> out = new ArrayList<>();
        if (mc.player != null) {
            List<MobEffectInstance> all = new ArrayList<>(mc.player.getActiveEffects());
            all.sort(Comparator.comparingInt(e -> e.isInfiniteDuration() ? Integer.MAX_VALUE : e.getDuration()));
            for (MobEffectInstance e : all) {
                if (!e.showIcon() || out.size() == MAX) continue;
                int s = e.getDuration() / 20, level = e.getAmplifier();
                String name = e.getEffect().value().getDisplayName().getString() + (level < LEVELS.length ? LEVELS[Math.max(0, level)] : " " + (level + 1));
                out.add(new Line(Gui.getMobEffectSprite(e.getEffect()), name, e.isInfiniteDuration() ? "∞" : String.format("%d:%02d", s / 60, s % 60),
                        !e.isInfiniteDuration() && s < 10));
            }
        }
        return out.isEmpty() && sample ? SAMPLE : out;
    }

    @Override
    public int width(boolean sample) {
        float w = 60;
        for (Line l : lines(sample)) w = Math.max(w, Gfx.measure(false, Gfx.SMALL, l.name) + 50);
        return Math.round(w);
    }

    @Override
    public int height(boolean sample) {
        return Math.max(1, lines(sample).size()) * ROW + 6;
    }

    @Override
    protected void draw(boolean sample) {
        int w = width(sample), y = 3;
        box(0, 0, w, height(sample));
        for (Line l : lines(sample)) {
            float a = l.ending ? 0.7f + 0.3f * (float) Math.cos(Anim.time() * 7.85f) : 1;
            Gfx.raw().blitSprite(RenderPipelines.GUI_TEXTURED, l.icon, 5, y + 1, 11, 11, Gfx.alpha(0xFFFFFFFF, a));
            Gfx.small(l.name, 20, y + 3.5f, Gfx.TEXT);
            Gfx.text(true, Gfx.SMALL, l.time, w - 6 - Gfx.measure(true, Gfx.SMALL, l.time), y + 3.5f, l.ending ? Gfx.RED : Gfx.ACCENT);
            y += ROW;
        }
    }
}
