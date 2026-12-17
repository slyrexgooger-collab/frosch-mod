package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.ChatFeatures;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Private messages as their own chats. A reply is only sent when you press Enter. */
public class MessagesPage extends Page {
    private static String selected;
    private EditBox input;

    @Override
    public void init() {
        input = box("Write a reply, Enter = send", 200, v -> { });
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public boolean enter() {
        if (input == null || !input.isFocused()) return false;
        ChatFeatures.Conversation conv = selected == null ? null : ChatFeatures.CONVERSATIONS.get(selected);
        if (conv != null && !input.getValue().isBlank()) {
            ChatFeatures.sendPm(conv.name, input.getValue());
            input.setValue("");
        }
        return true;
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        List<ChatFeatures.Conversation> convs = new ArrayList<>(ChatFeatures.CONVERSATIONS.values());
        Collections.reverse(convs);
        if (convs.isEmpty()) {
            Ui.card(g, x1, y, x2, y + 60);
            Gfx.bold(g, "No private messages yet", x1 + 10, y + 9, Gfx.TEXT);
            return Gfx.wrap(g, "As soon as someone messages you (or you message someone), the conversation shows up here. "
                    + "If your server's PMs are not detected, adjust pmPatternsIn and pmPatternsOut in config/froschmod.json.",
                    x1 + 10, y + 23, w() - 20, Gfx.MUTED);
        }
        if (selected == null || !ChatFeatures.CONVERSATIONS.containsKey(selected)) {
            selected = convs.get(0).name.toLowerCase(Locale.ROOT);
        }
        int listW = w() >= 480 ? 130 : 104;
        Gfx.glass(g, x1, y, x1 + listW, bottom, 8, Gfx.CARD, Gfx.STROKE_SOFT);
        int ly = y + 5;
        for (ChatFeatures.Conversation conv : convs) {
            if (ly + 20 > bottom) break;
            String key = conv.name.toLowerCase(Locale.ROOT);
            boolean sel = key.equals(selected);
            boolean hover = Ui.over(x1 + 4, ly, x1 + listW - 4, ly + 20);
            if (sel || hover) Gfx.round(g, x1 + 4, ly, x1 + listW - 4, ly + 20, 5, sel ? Gfx.ACCENT_BG : Gfx.CARD_HOVER);
            Gfx.circle(g, x1 + 13, ly + 10, 6, sel ? Gfx.ACCENT : 0x60FFFFFF);
            String initial = conv.name.substring(0, 1).toUpperCase(Locale.ROOT);
            Gfx.boldCentered(g, initial, x1 + 13, ly + 6, sel ? Gfx.ON_ACCENT : Gfx.TEXT);
            Gfx.text(g, Gfx.clip(conv.name, listW - 50), x1 + 24, ly + 6, Gfx.TEXT);
            if (conv.unread > 0 && !sel) {
                String n = String.valueOf(conv.unread);
                int nw = Gfx.width(n) + 8;
                Gfx.pill(g, x1 + listW - 8 - nw, ly + 4, x1 + listW - 8, ly + 16, Gfx.ACCENT);
                Gfx.text(g, n, x1 + listW - 4 - nw, ly + 6, Gfx.ON_ACCENT);
            }
            Ui.hit(x1 + 4, ly, x1 + listW - 4, ly + 20, () -> selected = key);
            ly += 22;
        }
        int rx = x1 + listW + 8;
        Gfx.glass(g, rx, y, x2, bottom - 24, 8, 0x30000000, Gfx.STROKE_SOFT);
        ChatFeatures.Conversation conv = ChatFeatures.CONVERSATIONS.get(selected);
        if (conv != null) {
            conv.unread = 0;
            boolean hide = FroschConfig.get().streamerMode;
            int by = bottom - 30;
            int maxW = (x2 - rx) * 2 / 3;
            for (int i = conv.messages.size() - 1; i >= 0 && by > y + 10; i--) {
                ChatFeatures.Msg m = conv.messages.get(i);
                List<String> lines = PageUtil.lines(hide ? "[hidden]" : m.text(), maxW - 14);
                int bh = lines.size() * 10 + 8;
                int bw = 0;
                for (String l : lines) bw = Math.max(bw, Gfx.width(l));
                bw += 14;
                int bx = m.out() ? x2 - 8 - bw : rx + 8;
                int top2 = by - bh;
                if (top2 < y + 4) break;
                Gfx.round(g, bx, top2, bx + bw, by, 7, m.out() ? Gfx.alpha(Gfx.ACCENT, 0.56f) : 0x50FFFFFF);
                int ty = top2 + 5;
                for (String l : lines) {
                    Gfx.text(g, l, bx + 7, ty, m.out() ? Gfx.ON_ACCENT : Gfx.TEXT);
                    ty += 10;
                }
                by = top2 - 4;
            }
        }
        Ui.field(g, input, rx, bottom - 18, x2 - rx);
        return bottom;
    }
}
