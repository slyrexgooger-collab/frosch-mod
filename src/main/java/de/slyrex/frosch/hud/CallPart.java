package de.slyrex.frosch.hud;

import de.slyrex.frosch.phone.PhoneHud;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import net.minecraft.world.item.Items;

/** A call of the Frog-Phone while the player plays: who it is, how long, and the picture of the one who talks. */
final class CallPart extends HudPart {
    private static final int WIDTH = 96, ROW = 16, FILM = 56;

    CallPart() {
        super("call", "Call", "A call of the Frog-Phone, with its video", Group.TOOLS, Items.AMETHYST_CLUSTER, 0, 1, 5, -5);
    }

    @Override
    protected boolean onFromStart() {
        return true;
    }

    @Override
    protected boolean filled() {
        return PhoneHud.calls();
    }

    @Override
    public int width(boolean sample) {
        return WIDTH;
    }

    @Override
    public int height(boolean sample) {
        return ROW + (sample || PhoneHud.shows() ? FILM + 2 : 0);
    }

    @Override
    protected void draw(boolean sample) {
        int h = height(sample);
        box(0, 0, WIDTH, h);
        if (h > ROW) {
            if (PhoneHud.shows()) PhoneHud.film(2, 2, WIDTH - 2, 2 + FILM, Math.max(0, corners() - 2));
            else {
                Gfx.round(2, 2, WIDTH - 2, 2 + FILM, Math.max(0, corners() - 2), Gfx.WELL);
                Icon.VIDEO.draw(WIDTH / 2f, 2 + FILM / 2f, 18, quiet());
            }
        }
        float y = h - ROW / 2f;
        boolean mic = !PhoneHud.calls() || PhoneHud.mic();
        (mic ? Icon.PHONE : Icon.MIC_OFF).draw(10, y, 9, mic ? accent() : Gfx.RED);
        String time = PhoneHud.calls() ? PhoneHud.time() : "4:12";
        right(false, Gfx.SMALL, time, WIDTH - 6, y - 3.4f, quiet());
        write(true, Gfx.SMALL, clip(true, Gfx.SMALL, PhoneHud.calls() ? PhoneHud.who() : "Frog_One", WIDTH - 26 - measure(false, Gfx.SMALL, time)), 18, y - 3.4f, plain());
    }
}
