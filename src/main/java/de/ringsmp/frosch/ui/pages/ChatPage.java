package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

import java.util.List;

/** Main chat options, the second chat window and the word lists. */
public class ChatPage extends Page {
    private static final String[] LISTS = {"Ad filter", "Mentions", "Frosch Chat"};
    private static int list;
    private EditBox input;

    @Override
    public void init() {
        input = box("Add a word …", 60, v -> { });
    }

    @Override
    public boolean enter() {
        if (input == null || !input.isFocused()) return false;
        PageUtil.addWord(input, words());
        return true;
    }

    private static List<String> words() {
        FroschConfig c = FroschConfig.get();
        return switch (list) {
            case 0 -> c.adWords;
            case 1 -> c.mentionWords;
            default -> c.secondChatWords;
        };
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        int half = half();
        int yl = Ui.section(g, x1, y, half, "Main chat");
        yl = Ui.toggle(g, x1, yl, half, "Timestamps", c.chatTimestamps, v -> c.chatTimestamps = v);
        yl = Ui.toggle(g, x1, yl, half, "Ad filter", c.adBlock, v -> c.adBlock = v);
        yl = Ui.toggle(g, x1, yl, half, "Highlight mentions", c.mentions, v -> c.mentions = v);
        yl = Ui.toggle(g, x1, yl, half, "Sound on mention", c.mentionSound, v -> c.mentionSound = v);
        int rx = x1 + half + 8;
        int yr = Ui.section(g, rx, y, half, "Frosch Chat (2nd window)");
        yr = Ui.toggle(g, rx, yr, half, "Second chat window", c.secondChat, v -> c.secondChat = v);
        yr = Ui.toggle(g, rx, yr, half, "PMs in second window", c.secondChatPms, v -> c.secondChatPms = v);
        yr = Ui.toggle(g, rx, yr, half, "Hide PMs in main chat", c.secondChatHidePmsInMain, v -> c.secondChatHidePmsInMain = v);
        y = Math.max(yl, yr) + 6;
        y = Ui.section(g, x1, y, w(), "Word lists");
        int x = x1;
        for (int i = 0; i < LISTS.length; i++) {
            final int idx = i;
            x = Ui.chip(g, x, y, LISTS[i], list == i, () -> list = idx);
        }
        y += 20;
        String hint = switch (list) {
            case 0 -> "Lines containing these words are hidden.";
            case 1 -> "Highlighted in addition to your name.";
            default -> "Lines containing these words go to the Frosch Chat.";
        };
        Gfx.text(g, hint, x1, y, Gfx.DIM);
        y += 14;
        return PageUtil.wordList(g, x1, x2, y, input, words());
    }
}
