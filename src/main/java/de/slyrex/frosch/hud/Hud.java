package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.feature.Warnings;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudEditorScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/** Draws every part of the Frosch HUD. */
public final class Hud {
    public static final HudPart INFO = new InfoPart(), KEYS = new KeysPart(), COMPASS = new CompassPart(),
            EFFECTS = new EffectsPart(), TIMERS = new TimersPart(), TODOS = new TodosPart(),
            COMBO = new ComboPart(), KILLS = new KillPart();
    public static final ChatPart CHAT = new ChatPart();
    public static final List<HudPart> PARTS = Stream.of(List.of(CHAT, INFO, TIMERS, TODOS, EFFECTS, KEYS, COMPASS, COMBO, KILLS), MoreParts.all())
            .flatMap(List::stream).toList();
    private static final Map<String, HudPart> BY_ID = new HashMap<>();

    static {
        for (HudPart p : PARTS) BY_ID.put(p.id, p);
    }

    /** The wish the sorted list was made for. */
    private static List<String> wish;
    private static List<HudPart> sorted = PARTS;
    /** Places of the parts whose items are still waiting, see HudPart.item. */
    private static final float[][] DRAWN = new float[80][];
    private static final Set<HudPart> BROKEN = new HashSet<>();

    private Hud() {
    }

    /** The part with this id, or null. */
    public static HudPart part(String id) {
        return BY_ID.get(id);
    }

    /** Every part from the back to the front. */
    public static List<HudPart> order() {
        List<String> now = FroschConfig.get().hud.order;
        if (now != wish) {
            wish = now;
            List<HudPart> all = new ArrayList<>(PARTS);
            // parts that came later lie on top
            if (now != null && !now.isEmpty()) all.sort(Comparator.comparingInt(p -> Math.floorMod(now.indexOf(p.id), Integer.MAX_VALUE)));
            sorted = List.copyOf(all);
        }
        return sorted;
    }

    /** Puts a part on top of all others, or below them. */
    public static void layer(HudPart p, boolean front) {
        List<String> ids = new ArrayList<>(order().stream().map(o -> o.id).toList());
        ids.remove(p.id);
        ids.add(front ? ids.size() : 0, p.id);
        FroschConfig.get().hud.order = ids;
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
        parts(mc, g.guiWidth(), g.guiHeight());
        Warnings.draw(g.guiWidth(), g.guiHeight());
        Gfx.end();
    }

    private static void parts(Minecraft mc, int w, int h) {
        Layouts.keep();
        Rules.look(mc);
        HudPart.holdItems(true);
        int n = 0;
        for (HudPart p : order()) {
            float a = BROKEN.contains(p) ? 0 : p.visible();
            if (a <= 0) continue;
            float[] at = p.place(w, h, false);
            // the items of a part below this one must not come out on top of it
            boolean crowded = n == DRAWN.length;
            for (int i = 0; i < n && !crowded; i++) crowded = meet(DRAWN[i], at);
            if (crowded) {
                HudPart.drawItems();
                n = 0;
            }
            DRAWN[n++] = at;
            try {
                p.show(at[0], at[1], a);
            } catch (RuntimeException e) {
                // a mistake must not end the game: only this part is off until the next start
                FroschClient.LOG.error("The part {} of the HUD has a mistake", p.id, e);
                BROKEN.add(p);
            }
        }
        HudPart.drawItems();
        HudPart.holdItems(false);
    }

    /** True when two places (x, y, width, height) overlap. */
    public static boolean meet(float[] a, float[] b) {
        return a[0] < b[0] + b[2] && b[0] < a[0] + a[2] && a[1] < b[1] + b[3] && b[1] < a[1] + a[3];
    }
}
