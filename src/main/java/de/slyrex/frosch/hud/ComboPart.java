package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Boxes;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.world.item.Items;

/** Counts the player's own hits in a row, right next to the crosshair. */
final class ComboPart extends HudPart {
    private int last;

    ComboPart() {
        super("combo", "Combo", "Your own hits in a row", Group.FIGHT, Items.DIAMOND_SWORD, 0.5f, 0.5f, 52, 0);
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
    protected boolean boxed() {
        return false;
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
        int color = n < 5 ? plain() : n < 10 ? accent() : n < 20 ? Gfx.GOLD : 0xFF000000 | Gfx.hsv(Anim.time() * 0.5f % 1, 0.55f, 1);
        float old = Gfx.fade(Anim.clamp(left * 5));
        Gfx.push();
        Gfx.zoom(pop, 4, 16);
        String text = n + "×";
        write(true, 18, text, 1, 1, 0xA0000000);
        write(true, 18, text, 0, 0, color);
        Gfx.pop();
        write(true, Gfx.SMALL, "combo", 1.6f, 19.6f, 0xA0000000);
        write(true, Gfx.SMALL, "combo", 1, 19, plain());
        Boxes.fill(0, 28, 36, 30, 1, 0x80000000);
        Boxes.fill(0, 28, Math.max(2, 36 * left), 30, 1, color);
        Gfx.unfade(old);
    }
}
