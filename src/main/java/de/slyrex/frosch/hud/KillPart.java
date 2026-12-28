package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Boxes;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.world.item.Items;
import de.slyrex.frosch.ui.Heads;

/** Shows for three seconds who the player has beaten, and how many in a row. */
final class KillPart extends HudPart {
    private static final int H = 32;
    /** Room for the number of kills in a row. */
    private static final int SIDE = 33;
    private static final float SHOWN = 3.2f;
    private static final String[] MULTI = {"Double kill", "Triple kill", "Quad kill", "Penta kill", "Frog mode"};

    KillPart() {
        super("kills", "Kill banner", "Who you have beaten, for three seconds", Group.FIGHT, Items.NETHERITE_SWORD, 0.5f, 0, 0, 60);
    }

    @Override
    public boolean on() {
        return FroschConfig.get().killBanner;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().killBanner = on;
    }

    @Override
    protected boolean filled() {
        return Hits.sinceKill() < SHOWN;
    }

    @Override
    public int width(boolean sample) {
        return 113 + side();
    }

    @Override
    public int height(boolean sample) {
        return H;
    }

    /** Some fonts are wider than others. */
    private static int side() {
        return Math.max(SIDE, Math.round(measure(false, Gfx.SMALL, "in a row") + 9));
    }

    @Override
    protected void draw(boolean sample) {
        int w = width(sample);
        float t = sample ? Anim.time() % 6 : Hits.sinceKill(), end = sample ? 0 : Anim.clamp((t - SHOWN + 0.45f) / 0.45f);
        if (sample) t = Math.max(t, 0.3f);
        int multi = sample ? 2 : Hits.multi(), row = sample ? 3 : Hits.row();
        String name = sample ? "Player" : Hits.beaten();
        boolean many = multi > 1;
        int color = many ? Gfx.GOLD : accent();

        float old = Gfx.fade(Anim.clamp(t * 9) * (1 - end));
        Gfx.push();
        Gfx.move(0, -16 * (1 - Anim.back(Anim.clamp(t / 0.3f))) - 10 * end * end);
        if (many) burst(t, w, color);
        if (boxKind() == GLASS) {
            Gfx.shadow(0, 1, w, H + 1, 9, 7, Gfx.alpha(many ? color : 0xFF000000, 0.4f));
            Boxes.fill(0, 0, w, H, 9, 0xD0000000 | boxColor(Gfx.WINDOW_TOP) & 0xFFFFFF);
            Boxes.line(0, 0, w, H, 9, Gfx.hair(), Gfx.alpha(color, 0.7f));
        } else box(0, 0, w, H);
        shine(t, w);
        Heads.draw(name, 6, 6, 20);

        int side = side(), right = row > 1 ? w - side - 3 : w - 8;
        if (many) {
            write(true, 10.5f, MULTI[Math.min(multi, MULTI.length + 1) - 2], 32, 5.5f, color);
            write(false, Gfx.SMALL, clip(false, Gfx.SMALL, name, right - 34), 32, 19.5f, plain());
        } else {
            write(false, Gfx.SMALL, "You beat", 32, 6, quiet());
            write(true, 10, clip(true, 10, name, right - 34), 32, 15, plain());
        }
        if (row > 1) {
            Gfx.fill(w - side, 7, w - side + 0.5f, H - 7, 0x30FFFFFF);
            center(true, 12, String.valueOf(row), w - side / 2f, 5, color);
            center(false, Gfx.SMALL, "in a row", w - side / 2f, 20, quiet());
        }
        Gfx.pop();
        Gfx.unfade(old);
    }

    /** Sparks that fly out from behind the banner. */
    private static void burst(float t, int w, int color) {
        float p = t / 0.7f;
        if (p >= 1) return;
        for (int i = 0; i < 18; i++) {
            double angle = i * 0.349 + (i % 3) * 0.1;
            float far = (16 + 9 * (i % 4)) * Anim.out(p), x = w / 2f + (float) Math.cos(angle) * (w / 2f + far), y = H / 2f + (float) Math.sin(angle) * (H / 2f + far);
            Gfx.circle(x, y, 1.7f * (1 - p), Gfx.alpha(i % 2 == 0 ? color : 0xFFFFFFFF, 1 - p));
        }
    }

    /** A streak of light runs over the banner once. */
    private static void shine(float t, int w) {
        float x = (t - 0.25f) / 0.45f * (w + 40) - 40, mid = x + 20, y1 = 1, y2 = H - 1;
        if (x > w - 8 || mid < 8) return;
        Gfx.fillSideways(Math.max(8, x), y1, Math.max(8, Math.min(w - 8, mid)), y2, 0x00FFFFFF, 0x38FFFFFF);
        if (mid < w - 8) Gfx.fillSideways(mid, y1, Math.min(w - 8, mid + 20), y2, 0x38FFFFFF, 0x00FFFFFF);
    }
}
