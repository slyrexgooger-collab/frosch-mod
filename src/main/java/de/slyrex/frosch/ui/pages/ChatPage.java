package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.PrivateChats;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.util.List;

/** Main chat, private messages, second chat window and their word lists. */
public class ChatPage extends Page {
    private static final String[] LISTS = {"Hide", "Highlight", "Second window"};
    private static int list;
    private final TextField word = new TextField("Add a word", 60);

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int half = half(), rx = x1 + half + 8;
        int yl = Ui.section(x1, y, half, "Main chat");
        yl = Ui.toggle(x1, yl, half, "Show the time", c.chatTimestamps, v -> c.chatTimestamps = v);
        yl = Ui.toggle(x1, yl, half, "Ad filter", "Hides lines with a word from the list below. People you already chat with are never hidden.", c.adBlock, v -> c.adBlock = v);
        yl = Ui.toggle(x1, yl, half, "Highlight your name", c.mentions, v -> c.mentions = v);
        yl = Ui.toggle(x1, yl, half, "Sound for your name", c.mentionSound, v -> c.mentionSound = v);
        int yr = Ui.section(rx, y, half, "Private messages");
        yr = Ui.toggle(rx, yr, half, "Sound for a new message", c.pmSound, v -> c.pmSound = v);
        yr = Ui.toggle(rx, yr, half, "Keep after a restart", "Saves your chats in a file on this PC only", c.pmKeep, PrivateChats::keep);
        yr = Ui.toggle(rx, yr, half, "In the second window", "Shows private messages in the second window too", c.secondChatPms, v -> c.secondChatPms = v);
        yr = Ui.toggle(rx, yr, half, "Only there", "Private messages no longer show up in the main chat", c.secondChatHidePmsInMain, v -> c.secondChatHidePmsInMain = v);

        y = Ui.section(x1, Math.max(yl, yr) + 4, w(), "Second window");
        int y1 = Ui.toggle(x1, y, half, "Show second window", "Its own chat for private messages and your words. With the chat open you can scroll it and click on a message to answer. Move it in the HUD editor.", c.secondChat, v -> c.secondChat = v);
        y1 = Ui.toggle(x1, y1, half, "Time in front", c.secondChatTime, v -> c.secondChatTime = v);
        int y2 = Ui.slider(rx, y, half, "Width", c.secondChatWidth, 140, 360, 10, "", v -> c.secondChatWidth = v);
        y2 = Ui.slider(rx, y2, half, "Lines", c.secondChatLines, 3, 24, 1, "", v -> c.secondChatLines = v);
        y1 = Ui.slider(x1, y1, half, "Lines stay for", c.secondChatSeconds, 5, 60, 5, " s", v -> c.secondChatSeconds = v);

        y = Ui.section(x1, Math.max(y1, y2) + 4, w(), "Words");
        y = Ui.tabs("chatWords", x1, y, w(), LISTS, list, i -> list = i);
        List<String> words = list == 0 ? c.adWords : list == 1 ? c.mentionWords : c.secondChatWords;
        return PageUtil.words(x1, y, w(), word, words, switch (list) {
            case 0 -> "Lines with these words are hidden";
            case 1 -> "Lines with these words are highlighted, like your name";
            default -> "Lines with these words go to the second window";
        });
    }
}
