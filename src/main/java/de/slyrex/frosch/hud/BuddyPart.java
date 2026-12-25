package de.slyrex.frosch.hud;

import de.slyrex.frosch.config.PetSettings;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;

/** Your buddy on the screen: it reacts to what happens to you and says short things about your own gear, timers and messages. */
final class BuddyPart extends HudPart {
    private static final int W = 44, H = 40;
    private final BuddyView view = new BuddyView();

    BuddyPart() {
        super("buddy", "Buddy", "Your buddy sits here, reacts and talks to you", Group.FUN, Items.FROGSPAWN, 0.5f, 1, 122, -2);
    }

    private static PetSettings pet() {
        return FroschConfig.get().pet;
    }

    @Override
    protected boolean filled() {
        return BuddyCare.pal() != null;
    }

    @Override
    public int width(boolean sample) {
        return W;
    }

    @Override
    public int height(boolean sample) {
        return H + (pet().hudName ? 9 : 0);
    }

    @Override
    protected void draw(boolean sample) {
        float cx = W / 2f, feet = H - 7;
        Scene.pad(cx, feet + 1.5f, 15);
        view.draw(cx, feet, Math.min(3, 26 / view.top()), 14, 24);
        if (pet().hudName && BuddyCare.pal() != null) {
            String level = " " + BuddyCare.level(BuddyCare.pal()), name = Gfx.clipSmall(BuddyCare.name(), 70);
            float x = cx - (Gfx.smallWidth(name) + Gfx.smallWidth(level)) / 2;
            write(false, Gfx.SMALL, name, x, H + 1, plain());
            write(false, Gfx.SMALL, level, x + Gfx.smallWidth(name), H + 1, accent());
        }
        if (!pet().hudTalks) return;
        // the bubble has to stay on the screen, wherever the player has put the buddy
        Minecraft mc = Minecraft.getInstance();
        float[] at = place(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(), sample);
        float left = (2 - at[0]) / size(), right = (mc.getWindow().getGuiScaledWidth() - 2 - at[0]) / size(), head = feet - Math.min(26, view.top() * 3) - 2;
        boolean above = at[1] + (head - 20) * size() > 0;
        BuddyView.bubble(sample ? "Hello" : BuddyCare.says(), cx, above ? head : H + 2, above, left, right, sample ? 1 : BuddyCare.saysNow());
    }

    @Override
    public int options(int x, int y, int w) {
        PetSettings p = pet();
        y = Ui.toggle(x, y, w, "Talks to me", "Timers, messages, your own armor, bags and food", p.hudTalks, v -> p.hudTalks = v);
        return Ui.toggle(x, y, w, "Name and level", p.hudName, v -> p.hudName = v);
    }
}
