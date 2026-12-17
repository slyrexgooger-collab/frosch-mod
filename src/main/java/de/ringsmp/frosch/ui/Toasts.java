package de.ringsmp.frosch.ui;

import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Small glass notifications that slide in at the top right. */
public final class Toasts {
    private static final long LIFE = 4500;

    private record Toast(String title, String text, ItemStack icon, long start) {
    }

    private static final List<Toast> LIST = new CopyOnWriteArrayList<>();

    private Toasts() {
    }

    /** Can be called from any thread. */
    public static void show(String title, String text, ItemStack icon) {
        if (!FroschConfig.get().toasts) return;
        LIST.add(new Toast(title, text == null ? "" : text, icon, System.currentTimeMillis()));
        while (LIST.size() > 4) LIST.remove(0);
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (FroschConfig.get().uiSounds) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_IN, 1.2f, 0.35f));
        });
    }

    /** HUD hook while no screen is open (screens draw toasts on top of themselves). */
    public static void renderHud(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (Minecraft.getInstance().gui.screen() != null) return;
        render(g);
    }

    public static void render(GuiGraphicsExtractor g) {
        if (LIST.isEmpty()) return;
        long now = System.currentTimeMillis();
        int y = 8;
        int sw = g.guiWidth();
        for (Toast t : LIST) {
            long age = now - t.start();
            if (age > LIFE) {
                LIST.remove(t);
                continue;
            }
            float in = Gfx.easeOut(age / 260f);
            float out = age > LIFE - 350 ? (age - (LIFE - 350)) / 350f : 0f;
            float a = in * (1 - out);
            int textW = Math.max(Gfx.widthBold(t.title()), Gfx.smallWidth(t.text()));
            int w = Math.max(130, Math.min(260, textW + 40));
            int h = t.text().isEmpty() ? 22 : 30;
            int x = sw - 8 - Math.round(w * a);
            Gfx.shadow(g, x, y, x + w, y + h, 7, 0.6f * a);
            Gfx.glass(g, x, y, x + w, y + h, 7, 0xE60A100D, Gfx.alpha(Gfx.ACCENT, 0.55f));
            if (t.icon() != null && !t.icon().isEmpty()) g.item(t.icon(), x + 7, y + (h - 16) / 2);
            else FroschTheme.frog(g, x + 8, y + (h - 10) / 2, 1);
            int tx = x + 29;
            Gfx.bold(g, Gfx.clip(t.title(), w - 36), tx, y + (t.text().isEmpty() ? 7 : 5), Gfx.TEXT);
            if (!t.text().isEmpty()) Gfx.small(g, Gfx.clipSmall(t.text(), w - 36), tx, y + 17, Gfx.MUTED);
            float left = 1f - age / (float) LIFE;
            g.fill(x + 6, y + h - 2, x + 6 + Math.round((w - 12) * left), y + h - 1, Gfx.alpha(Gfx.ACCENT, 0.8f));
            y += Math.round((h + 5) * a);
        }
    }
}
