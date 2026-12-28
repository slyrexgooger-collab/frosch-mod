package de.slyrex.frosch.phone;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Coin;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.concurrent.ThreadLocalRandom;

/** Heads or tails. Only for players who found the secret with the coins. */
final class CoinApp extends App {
    private static final float FLIES = 1.5f;
    private boolean heads = true, before = true, told = true;
    private long thrown;
    private int headsCount, tailsCount;

    @Override
    boolean dark() {
        return true;
    }

    @Override
    boolean key(KeyEvent e) {
        if (e.key() != InputConstants.KEY_SPACE && e.key() != InputConstants.KEY_RETURN) return false;
        flip();
        return true;
    }

    private void flip() {
        if (Anim.now() - thrown < FLIES * 1e9) return;
        before = heads;
        heads = ThreadLocalRandom.current().nextBoolean();
        thrown = Anim.now();
        told = false;
        Tone.click(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.8f);
    }

    @Override
    void draw() {
        float top = y1 - PhoneScreen.BAR, bottom = y2 + PhoneScreen.FOOT, t = Math.min(1, (Anim.now() - thrown) / (FLIES * 1e9f));
        Wallpaper.draw("coins", x1, top, x2, bottom, 14);
        Gfx.round(x1, top, x2, bottom, 14, 0x70000000);
        // up and down again, with half a turn more when the side changes
        float high = 4 * t * (1 - t), ground = (y1 + y2) / 2 + 26, turns = 5 + (heads == before ? 0 : 0.5f);
        float angle = (before ? 0 : (float) Math.PI) + turns * 2 * (float) Math.PI * Anim.out(t);
        Gfx.ellipse(cx(), ground + 42, 34 * (1 - 0.5f * high), 6 * (1 - 0.5f * high), 0x70000000);
        Coin.draw(cx(), ground - 95 * high, 34 * (1 + 0.15f * high), angle);
        if (t >= 1) {
            if (!told) {
                told = true;
                if (heads) headsCount++;
                else tailsCount++;
                Tone.click(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.3f);
            }
            Gfx.centered(true, 17, thrown == 0 ? "Heads or tails?" : heads ? "Heads" : "Tails", cx(), y1 + 26, 0xFFFFE07A);
        }
        Gfx.centered(false, 7, headsCount + " heads, " + tailsCount + " tails", cx(), y1 + 47, 0xC0FFFFFF);
        Kit.button(x1 + 24, y2 - 38, x2 - 24, y2 - 16, "Flip the coin", 0xFFF2B632, 0xFF2A1B02, this::flip);
        Ui.hitSilent(cx() - 38, ground - 40, cx() + 38, ground + 40, this::flip);
    }
}
