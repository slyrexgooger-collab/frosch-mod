package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.cosmetic.Brush;
import de.slyrex.frosch.cosmetic.Motion;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Print;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Model3D;

/** A doll with a whole outfit on. It costs little, so there can be many of them, and it needs no world. */
final class ClosetDoll {
    /** From its feet to the top of its head in model pixels. */
    static final float TALL = 32;
    private static final Brush BRUSH = new Brush();

    private final Print print = new Print();
    private final Motion motion = new Motion();
    private Outfit painted;
    private float yaw;

    /** Stands on a point; yaw 0 is seen from the front. It is only painted again while it moves, or when it wears something else. */
    void draw(Outfit outfit, float cx, float floor, float height, float yaw, boolean moves) {
        if (moves || yaw != this.yaw || !outfit.equals(painted)) {
            float t = Anim.time();
            this.yaw = yaw;
            painted = outfit;
            motion.color = Gfx.ACCENT & 0xFFFFFF;
            motion.beats = t * 0.42f;
            Model3D.doll(BRUSH.clear(), true);
            outfit.paint(BRUSH, t, motion);
            print.take(BRUSH, yaw, 8, 0, -24, 0);
        }
        Model3D.put(print, cx, floor, height / TALL);
    }
}
