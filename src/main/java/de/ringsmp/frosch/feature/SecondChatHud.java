package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.Gfx;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** Zweites Chatfenster rechts unten (PNs und eigene Stichwörter). */
public final class SecondChatHud {
    private static final int WIDTH = 220;
    private static final long FADE_MS = 15_000;

    private SecondChatHud() {
    }

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!FroschConfig.get().secondChat || mc.gui.hud.isHidden() || ChatFeatures.SECOND_CHAT.isEmpty()) return;
        boolean open = mc.gui.screen() instanceof ChatScreen;
        long now = System.currentTimeMillis();
        Font font = mc.font;

        List<FormattedCharSequence> lines = new ArrayList<>();
        List<Integer> alphas = new ArrayList<>();
        for (int i = ChatFeatures.SECOND_CHAT.size() - 1; i >= 0 && lines.size() < 10; i--) {
            ChatFeatures.SecondLine l = ChatFeatures.SECOND_CHAT.get(i);
            long age = now - l.time();
            int alpha = open ? 255 : age > FADE_MS ? 0 : age > FADE_MS - 2000 ? (int) (255 * (FADE_MS - age) / 2000) : 255;
            if (alpha <= 8) continue;
            List<FormattedCharSequence> wrapped = font.split(l.text(), WIDTH - 8);
            for (int k = wrapped.size() - 1; k >= 0 && lines.size() < 10; k--) {
                lines.add(wrapped.get(k));
                alphas.add(alpha);
            }
        }
        if (lines.isEmpty()) return;

        int x = g.guiWidth() - WIDTH - 4;
        int bottom = g.guiHeight() - 48;
        int top = bottom - lines.size() * 9 - 14;
        int maxAlpha = 0;
        for (int a : alphas) maxAlpha = Math.max(maxAlpha, a);
        float fa = maxAlpha / 255f;
        Gfx.glass(g, x, top, x + WIDTH, bottom, 6, Gfx.alpha(0xA0000000 | (Gfx.GLASS & 0xFFFFFF), fa), Gfx.alpha(0x26FFFFFF, fa));
        if (maxAlpha > 40) Gfx.small(g, "FROSCH CHAT", x + 6, top + 4, Gfx.alpha(Gfx.ACCENT, fa));
        int y = bottom - 10;
        for (int i = 0; i < lines.size(); i++) {
            int a = Math.max(5, alphas.get(i));
            g.text(font, lines.get(i), x + 6, y, (a << 24) | 0xFFFFFF, true);
            y -= 9;
        }
    }
}
