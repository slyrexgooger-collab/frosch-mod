package de.slyrex.frosch.ui;

import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe;

/** The animal of the mod, wherever one sits: the player's own buddy, the frog as long as there is none, and what belongs to a secret in its design. */
public final class Pal {
    /** One model for every direction it can look in, so it does not matter in how many places it sits. */
    private static final int STEP = 12;
    private static final BuddyView[] VIEWS = new BuddyView[7];

    private Pal() {
    }

    public static boolean buddy() {
        return Outfit.mine().thing(Wardrobe.Slot.BUDDY) != null;
    }

    /** x and y are the top left corner of the frog, which has 12 x 10 pixels. The others stand in the same place. */
    public static void draw(float x, float y, float px) {
        if (Gfx.theme().coins) Coin.stand(x + 6 * px, y + 10 * px, 5.5f * px);
        else if (Gfx.theme().bananas) Banana.stand(x + 6 * px, y + 10 * px, 5.5f * px);
        else if (Gfx.theme().mascot >= Mascot.SMOKER) Critter.stand(Gfx.theme().mascot == Mascot.SHEEP, x + 6 * px, y + 10 * px, 5.5f * px);
        else if (buddy()) stand(x + 6 * px, y + 10 * px, px, 18);
        else Frog.draw(x, y, px);
    }

    /** The own buddy on a point, about as big as the frog with pixels of this size. yaw above 0 = it looks to the left. */
    static void stand(float cx, float feet, float px, float yaw) {
        int side = Math.max(-3, Math.min(3, Math.round(yaw / STEP)));
        BuddyView view = VIEWS[side + 3];
        if (view == null) view = VIEWS[side + 3] = new BuddyView();
        view.draw(cx, feet, px * Math.min(1, 12 / Math.max(1, view.top())), side * STEP, 30);
    }

    /** For the small games: draws the buddy, or what belongs to a secret, instead of the frog. False if it is the frog. high = 1 as it is, less = flat, more = long. */
    public static boolean plays(float cx, float feet, float px, float look, float high) {
        boolean coin = Gfx.theme().coins, banana = Gfx.theme().bananas, critter = Gfx.theme().mascot >= Mascot.SMOKER;
        if (!coin && !banana && !critter && !buddy()) return false;
        Gfx.push();
        Gfx.zoom(2 - high, high, cx, feet);
        if (coin) Coin.draw(cx, feet - 6 * px, 6 * px, 0.6f * look);
        else if (banana) Banana.draw(cx, feet - 6 * px, 6 * px, 20 * look);
        else if (critter) Critter.stand(Gfx.theme().mascot == Mascot.SHEEP, cx, feet, 6 * px);
        else stand(cx, feet, 1.15f * px, -30 * look);
        Gfx.pop();
        return true;
    }
}
