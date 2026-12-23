package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Notifications that jump in at the top right. */
public final class Toasts {
    private static final long LIFE = 4500, OUT = 320;

    private record Toast(String title, String text, ItemStack icon, long start) {
        /** The same message, but it slides out now. */
        Toast leave(long now) {
            return new Toast(title, text, icon, Math.min(start, now - LIFE + OUT));
        }
    }

    private static final List<Toast> LIST = new CopyOnWriteArrayList<>();

    private Toasts() {
    }

    /** Can be called from any thread. Without an icon the frog brings the news. */
    public static void show(String title, String text, ItemStack icon) {
        if (!FroschConfig.get().toasts) return;
        long now = Anim.millis();
        LIST.add(new Toast(title, text == null ? "" : text, icon == null ? ItemStack.EMPTY : icon, now));
        // room for four, the oldest ones make way
        for (int i = 0; i < LIST.size() - 4; i++) LIST.set(i, LIST.get(i).leave(now));
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (FroschConfig.get().uiSounds) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_IN, 1.2f, 0.35f));
        });
    }

    /** HUD hook while no screen is open; screens draw the notifications on top of themselves. */
    public static void renderHud(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (Minecraft.getInstance().gui.screen() != null) return;
        FroschScreen.fadeOut(g);
        render(g);
    }

    public static void render(GuiGraphicsExtractor g) {
        if (LIST.isEmpty()) return;
        long now = Anim.millis();
        LIST.removeIf(t -> now - t.start > LIFE);
        Gfx.begin(g);
        float y = 8;
        int sw = g.guiWidth();
        for (Toast t : LIST) {
            float age = now - t.start, in = Anim.back(Anim.clamp(age / 420)), out = Anim.inOut(Anim.clamp((age - LIFE + OUT) / OUT));
            float w = Math.max(130, Math.min(250, Math.max(Gfx.widthBold(t.title), Gfx.smallWidth(t.text)) + 44));
            float h = t.text.isEmpty() ? 24 : 32, x = sw - 8 - w + (1 - in) * (w + 16) + out * (w + 16);
            Gfx.shadow(x, y + 2, x + w, y + h + 2, 9, 9, 0x80000000);
            Gfx.round(x, y, x + w, y + h, 9, 9, 0xF4000000 | Gfx.PANEL & 0xFFFFFF, 0xF4000000 | Gfx.WINDOW_BOTTOM & 0xFFFFFF);
            Gfx.outline(x, y, x + w, y + h, 9, Gfx.alpha(Gfx.ACCENT, 0.45f));
            Gfx.arc(x + 17, y + h / 2, 11, 1.4f, 0, 360 * (1 - age / LIFE), Gfx.alpha(Gfx.ACCENT, 0.9f * (1 - out)));
            if (t.icon.isEmpty()) Frog.draw(x + 11, y + h / 2 - 5, 1);
            else Gfx.item(t.icon, x + 11, y + h / 2 - 6, 12);
            Gfx.bold(Gfx.clipBold(t.title, w - 42), x + 34, y + (t.text.isEmpty() ? 8 : 6), Gfx.TEXT);
            if (!t.text.isEmpty()) Gfx.small(Gfx.clipSmall(t.text, w - 42), x + 34, y + 18, Gfx.MUTED);
            y += (h + 6) * (1 - out);
        }
        Gfx.end();
    }
}
