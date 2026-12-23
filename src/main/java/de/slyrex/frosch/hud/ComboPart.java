package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;

/** Counts the player's own hits in a row, right next to the crosshair. */
final class ComboPart extends HudPart {
    private int last;

    ComboPart() {
        super("combo", "Combo", 0.5f, 0.5f, 52, 0);
    }

    @Override
    public boolean on() {
        return FroschConfig.get().comboCounter;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().comboCounter = on;
    }

    @Override
    protected boolean filled() {
        return Hits.combo() >= 2;
    }

    @Override
    public int width(boolean sample) {
        return 50;
    }

    @Override
    public int height(boolean sample) {
        return 31;
    }

    @Override
    protected void draw(boolean sample) {
        int n = sample ? 7 : Hits.combo();
        long id = Anim.id("combo");
        if (!sample && n != last) {
            if (n > last) Anim.kick(id, 11);
            last = n;
        }
        float pop = sample ? 1 : Anim.spring(id, 1, 420, 15), left = sample ? 0.7f : Hits.comboLeft();
        int color = n < 5 ? Gfx.TEXT : n < 10 ? Gfx.ACCENT : n < 20 ? Gfx.GOLD : 0xFF000000 | Gfx.hsv(Anim.time() * 0.5f % 1, 0.55f, 1);
        float old = Gfx.fade(Anim.clamp(left * 5));
        Gfx.push();
        Gfx.zoom(pop, 4, 16);
        String text = n + "×";
        Gfx.text(true, 18, text, 1, 1, 0xA0000000);
        Gfx.text(true, 18, text, 0, 0, color);
        Gfx.pop();
        Gfx.text(true, Gfx.SMALL, "combo", 1.6f, 19.6f, 0xA0000000);
        Gfx.text(true, Gfx.SMALL, "combo", 1, 19, Gfx.TEXT);
        Gfx.pill(0, 28, 36, 30, 0x80000000);
        Gfx.pill(0, 28, Math.max(2, 36 * left), 30, color);
        Gfx.unfade(old);
    }
}
