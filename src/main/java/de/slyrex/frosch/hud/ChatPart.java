package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.ChatFeatures;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** Second chat window for private messages and the player's own keywords. */
final class ChatPart extends HudPart {
    private static final int WIDTH = 220, LINES = 10, LINE = 9;
    private static final long FADE = 15_000;

    private record Line(FormattedCharSequence text, float alpha) {
    }

    ChatPart() {
        super("chat", "Second chat", 1, 1, -4, -48);
    }

    @Override
    public boolean on() {
        return FroschConfig.get().secondChat;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().secondChat = on;
    }

    @Override
    protected boolean filled() {
        return !ChatFeatures.SECOND_CHAT.isEmpty();
    }

    @Override
    public int width(boolean sample) {
        return WIDTH;
    }

    @Override
    public int height(boolean sample) {
        return LINES * LINE + 17;
    }

    /** Newest line first. */
    private static List<Line> lines(boolean all) {
        List<Line> out = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (int i = ChatFeatures.SECOND_CHAT.size() - 1; i >= 0 && out.size() < LINES; i--) {
            ChatFeatures.SecondLine l = ChatFeatures.SECOND_CHAT.get(i);
            float a = all ? 1 : Math.max(0, Math.min(1, (FADE - (now - l.time())) / 2000f));
            if (a < 0.05f) break;
            List<FormattedCharSequence> parts = Minecraft.getInstance().font.split(l.text(), WIDTH - 12);
            for (int k = parts.size() - 1; k >= 0 && out.size() < LINES; k--) out.add(new Line(parts.get(k), a));
        }
        return out;
    }

    @Override
    protected void draw(boolean sample) {
        List<Line> lines = lines(sample || Minecraft.getInstance().gui.screen() instanceof ChatScreen);
        if (lines.isEmpty() && sample) {
            for (String s : new String[]{"Private messages show up here", "Lines with your keywords too"}) {
                lines.add(new Line(Component.literal(s).getVisualOrderText(), 1));
            }
        }
        if (lines.isEmpty()) return;
        // the window grows upwards from its lower edge
        int bottom = height(sample), top = bottom - lines.size() * LINE - 17;
        float a = lines.get(0).alpha, old = Gfx.fade(a);
        box(0, top, WIDTH, bottom);
        Gfx.smallBold("Frosch chat", 7, top + 4, Gfx.ACCENT);
        Gfx.unfade(old);
        int y = bottom - LINE - 3;
        for (Line l : lines) {
            Gfx.raw().text(Minecraft.getInstance().font, l.text, 6, y, Gfx.alpha(0xFFFFFFFF, l.alpha), true);
            y -= LINE;
        }
    }
}
