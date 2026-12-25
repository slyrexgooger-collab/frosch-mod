package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.mixin.BossBarsAccessor;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;

/** Compass strip with the points of the compass and the player's own places. It never shows other players. */
final class CompassPart extends HudPart {
    private static final String[] NAMES = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    /** Half of the angle the strip shows. */
    private static final float VIEW = 80;

    CompassPart() {
        super("compass", "Compass", "Directions and your places", Group.WORLD, Items.COMPASS, 0.5f, 0, 0, 4);
    }

    @Override
    public boolean on() {
        return FroschConfig.get().compass;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().compass = on;
    }

    @Override
    protected boolean boxed() {
        return false;
    }

    @Override
    public int width(boolean sample) {
        return Math.max(120, Math.min(340, FroschConfig.get().compassWidth));
    }

    @Override
    public int height(boolean sample) {
        FroschConfig c = FroschConfig.get();
        return 18 + (c.compassDegrees || c.compassPlaces ? 10 : 0) + (c.compassCoords ? 9 : 0);
    }

    /** Boss bars are at the top center too, so the compass moves below them. */
    @Override
    protected float pushDown() {
        int bars = ((BossBarsAccessor) Minecraft.getInstance().gui.hud.getBossOverlay()).frosch$bars().size();
        return Anim.to("compassDown", Math.min(5, bars) * 19, 10);
    }

    /** Difference between two directions, -180 to 180. */
    private static float turn(float from, float to) {
        return ((to - from) % 360 + 540) % 360 - 180;
    }

    /** Things get see-through towards both ends of the strip. */
    private static float edge(float degrees) {
        return Anim.clamp((VIEW - Math.abs(degrees)) / 26);
    }

    @Override
    protected void draw(boolean sample) {
        Minecraft mc = Minecraft.getInstance();
        FroschConfig c = FroschConfig.get();
        float w = width(sample), mid = w / 2, step = mid / VIEW;
        float heading = mc.player == null ? 40 : Places.heading(mc.player.getYRot());
        if (sample) heading = (heading + 25 * (float) Math.sin(Anim.time() * 0.6f) + 360) % 360;

        int dark = boxKind() == NO_BOX ? 0 : 0x98000000 | boxColor(Gfx.WINDOW_BOTTOM) & 0xFFFFFF, none = dark & 0xFFFFFF;
        Gfx.fillSideways(0, 2, mid * 0.6f, 16, none, dark);
        Gfx.fill(mid * 0.6f, 2, w - mid * 0.6f, 16, dark);
        Gfx.fillSideways(w - mid * 0.6f, 2, w, 16, dark, none);
        int line = Gfx.alpha(accent(), 0.55f);
        Gfx.fillSideways(mid * 0.2f, 16, mid, 16 + Gfx.hair(), line & 0xFFFFFF, line);
        Gfx.fillSideways(mid, 16, w - mid * 0.2f, 16 + Gfx.hair(), line, line & 0xFFFFFF);

        for (int deg = 0; deg < 360; deg += 15) {
            float d = turn(heading, deg), a = edge(d);
            if (a <= 0) continue;
            float x = mid + d * step;
            if (deg % 45 != 0) {
                Gfx.line(x, 11.5f, x, 15, Gfx.hair(), Gfx.alpha(0xB0FFFFFF, a));
                continue;
            }
            boolean main = deg % 90 == 0;
            float size = main ? 9 : 6.5f;
            center(main, size, NAMES[deg / 45], x, main ? 4.5f : 6, Gfx.alpha(deg == 0 ? accent() : main ? plain() : quiet(), a));
        }
        // needle
        Gfx.pill(mid - 0.6f, 1, mid + 0.6f, 4, accent());
        Gfx.pill(mid - 0.6f, 14, mid + 0.6f, 18, accent());

        FroschConfig.Place ahead = null;
        if (c.compassPlaces && mc.player != null) {
            float best = 7;
            for (FroschConfig.Place p : Places.visible()) {
                float d = turn(heading, Places.direction(p)), at = Math.max(-VIEW + 8, Math.min(VIEW - 8, d));
                float x = mid + at * step, a = Math.abs(d) > VIEW - 8 ? 0.45f : 1;
                int color = Gfx.alpha(0xFF000000 | p.color, a);
                Gfx.circle(x, 16.2f, 3.6f, Gfx.alpha(0xD0000000, a));
                if (p.death) Icon.SKULL.draw(x, 16.2f, 7, color);
                else Gfx.circle(x, 16.2f, 2.5f, color);
                if (Math.abs(d) < best) {
                    best = Math.abs(d);
                    ahead = p;
                }
            }
        }
        float y = 21;
        if (ahead != null) label(ahead.name + "  " + Places.meters(Places.distance(ahead)), mid, y, 0xFF000000 | ahead.color);
        else if (c.compassDegrees) label(NAMES[Math.round(heading / 45) % 8] + "  " + Math.round(heading) % 360 + "°", mid, y, plain());
        if (c.compassDegrees || c.compassPlaces) y += 10;
        if (c.compassCoords) {
            BlockPos p = mc.player == null ? BlockPos.ZERO : mc.player.blockPosition();
            label(c.streamerMode ? "hidden" : p.getX() + "  " + p.getY() + "  " + p.getZ(), mid, y, plain());
        }
    }

    /** Small text with a shadow, readable in front of the sky too. */
    private static void label(String s, float cx, float y, int color) {
        center(true, Gfx.SMALL, s, cx + 0.5f, y + 0.5f, 0xB0000000);
        center(true, Gfx.SMALL, s, cx, y, color);
    }

    @Override
    public int options(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.slider(x, y, w, "Width", c.compassWidth, 120, 340, 10, " px", v -> c.compassWidth = v);
        y = Ui.toggle(x, y, w, "Degrees", c.compassDegrees, v -> c.compassDegrees = v);
        y = Ui.toggle(x, y, w, "Coordinates", c.compassCoords, v -> c.compassCoords = v);
        return Ui.toggle(x, y, w, "Your places", c.compassPlaces, v -> c.compassPlaces = v);
    }
}
