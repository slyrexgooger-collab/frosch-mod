package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.feature.Warnings;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudEditorScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

/** Draws every part of the Frosch HUD. */
public final class Hud {
    public static final HudPart INFO = new InfoPart(), KEYS = new KeysPart(), COMPASS = new CompassPart(),
            EFFECTS = new EffectsPart(), TIMERS = new TimersPart(), TODOS = new TodosPart(),
            COMBO = new ComboPart(), KILLS = new KillPart();
    public static final ChatPart CHAT = new ChatPart();
    public static final List<HudPart> PARTS = List.of(CHAT, INFO, TIMERS, TODOS, EFFECTS, KEYS, COMPASS, COMBO, KILLS);

    private Hud() {
    }

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null || mc.gui.screen() instanceof FroschScreen || mc.gui.screen() instanceof HudEditorScreen) return;
        Gfx.begin(g);
        PlaceMarks.draw(mc, g.guiWidth(), g.guiHeight());
        if (FroschConfig.get().hitMarker && mc.options.getCameraType().isFirstPerson()) {
            float scale = Math.max(1, mc.getWindow().getGuiScale());
            HitMark.draw(mc.getWindow().getWidth() / 2 / scale, mc.getWindow().getHeight() / 2 / scale, Hits.mark(), Hits.sinceMark());
        }
        for (HudPart p : PARTS) if (p.on() && p.filled()) p.show(g.guiWidth(), g.guiHeight(), false);
        Warnings.draw(g.guiWidth(), g.guiHeight());
        Gfx.end();
    }
}
