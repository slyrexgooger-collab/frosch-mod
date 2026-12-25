package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.cosmetic.Fit;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Model3D;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Ui;

/** Popup with the hats for the buddy. It stays open, so that one can try many. */
final class ClosetHats implements Ui.Popup {
    private static final int CELL = 30, COLS = 9, COUNT = Fit.BUDDY_HATS.size() + 2;

    private final ClosetStage stage;
    private final Model3D[] models = new Model3D[COUNT];

    ClosetHats(ClosetStage stage) {
        this.stage = stage;
        for (int i = 2; i < COUNT; i++) {
            Thing hat = Wardrobe.get(Slot.HAT, Fit.BUDDY_HATS.get(i - 2));
            if (hat != null) models[i] = new Model3D(hat);
        }
    }

    @Override
    public int width() {
        return COLS * CELL + 14;
    }

    @Override
    public int height() {
        return (COUNT + COLS - 1) / COLS * CELL + 14;
    }

    @Override
    public void draw(int x, int y) {
        Outfit mine = Outfit.mine();
        int worn = mine.fit().get(Fit.BUDDY_HAT);
        for (int i = 0; i < COUNT; i++) {
            if (i >= 2 && models[i] == null) continue;
            float cx = x + 8 + i % COLS * CELL, cy = y + 8 + i / COLS * CELL;
            float size = CELL - 2, a = Ui.surface(Anim.id("closetHat", i), cx, cy, cx + size, cy + size, 6, i == worn);
            Thing hat = i == 0 ? null : i == 1 ? mine.thing(Slot.HAT) : Wardrobe.get(Slot.HAT, Fit.BUDDY_HATS.get(i - 2));
            if (i >= 2) {
                Ui.clip(cx + 1, cy + 1, cx + size - 1, cy + size - 1);
                models[i].draw(cx + size / 2, cy + size / 2, size - 2, a);
                Ui.unclip();
            } else (i == 0 ? Icon.CLOSE : Icon.LINK).draw(cx + size / 2, cy + size / 2, 11, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
            String title = i == 0 ? "No hat" : i == 1 ? "The same as yours" : hat.title();
            Ui.tip(cx, cy, cx + size, cy + size, title);
            if (Ui.over(cx, cy, cx + size, cy + size)) stage.tryOn(mine.with(mine.fit().with(Fit.BUDDY_HAT, i)), title, "Click to put it on your buddy");
            int pick = i;
            Ui.hit(cx, cy, cx + size, cy + size, () -> {
                Closet.fit(Fit.BUDDY_HAT, pick);
                ClosetStage.puff(Slot.BUDDY, Gfx.ACCENT);
            });
        }
    }
}
