package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Place;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Marks for the player's own places while playing: the distance always, the name when you look at it. */
final class PlaceMarks {
    private PlaceMarks() {
    }

    static void draw(Minecraft mc, int w, int h) {
        if (!Places.marked() || mc.player == null) return;
        var camera = mc.gameRenderer.getMainCamera();
        Vec3 eye = camera.position(), ahead = Vec3.directionFromRotation(camera.xRot(), camera.yRot());
        for (Place p : Places.visible()) {
            Vec3 way = new Vec3(p.x + 0.5 - eye.x, p.y + 1.4 - eye.y, p.z + 0.5 - eye.z);
            double far = way.length(), near = mc.player.position().distanceTo(new Vec3(p.x + 0.5, p.y, p.z + 0.5));
            // behind you, or you are already there
            if (near < 3 || way.dot(ahead) <= 0) continue;
            Vec3 at = mc.gameRenderer.projectPointToScreen(eye.add(way.scale(Math.min(1, 40 / far))));
            float x = (float) (at.x + 1) / 2 * w, y = (float) (1 - at.y) / 2 * h;
            if (x > -30 && x < w + 30 && y > -30 && y < h + 30) mark(p, x, y, (float) Math.hypot(x - w / 2f, y - h / 2f), Anim.clamp((float) (near - 3) / 5));
        }
    }

    /** aim: how far it is from the crosshair. */
    private static void mark(Place p, float x, float y, float aim, float show) {
        float look = Anim.to(Anim.id("placeMark" + p.time), aim < 45 ? 1 : 0, 14);
        int color = 0xFF000000 | p.color;
        // the crosshair stays visible
        float old = Gfx.fade(show * (0.85f + 0.15f * look) * Anim.clamp(0.3f + aim / 14));
        float r = 6.5f + 1.5f * look;
        Gfx.glow(x, y, r * 2.4f, r * 2.4f, Gfx.alpha(color, 0.35f + 0.25f * look));
        Gfx.circle(x, y, r, 0xE0000000 | Gfx.WINDOW_BOTTOM & 0xFFFFFF);
        Gfx.ellipseLine(x, y, r, r, 1.3f, color);
        (p.death ? Icon.SKULL : Icon.PLACE).draw(x, y, r * 1.35f, color);
        Gfx.unfade(old);

        // the distance below it, and the name comes out when you look there
        String far = Places.meters(Places.distance(p));
        float fw = Gfx.measure(true, Gfx.SMALL, far), nw = Gfx.measure(true, Gfx.BODY, p.name), w = fw + 10 + (nw + 5) * look, left = x - w / 2, top = y + r + 3;
        old = Gfx.fade(show * (0.85f + 0.15f * look));
        Gfx.pill(left, top, left + w, top + 12, 0xB0000000 | Gfx.WINDOW_BOTTOM & 0xFFFFFF);
        Gfx.text(true, Gfx.SMALL, far, left + w - fw - 5, top + 3, Gfx.TEXT);
        if (look > 0.02f) {
            float name = Gfx.fade(Anim.clamp(look * 2 - 1));
            Gfx.text(true, Gfx.BODY, p.name, left + 5, top + 2, color);
            Gfx.unfade(name);
        }
        Gfx.unfade(old);
    }
}
