package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.ChatFeatures;
import de.slyrex.frosch.feature.PmReader;
import de.slyrex.frosch.feature.PrivateChats;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The player shows how a server writes private messages: the line, the name in it, and where the text begins. */
final class TeachMessage {
    private static final Pattern PART = Pattern.compile("[\\p{L}\\p{N}_]+|[^\\s\\p{L}\\p{N}_]+");
    private final Scroll list = new Scroll();
    private String line;
    private int name = -1, nameEnd, text = -1;

    void start() {
        line = null;
        name = text = -1;
        list.top();
    }

    void draw(int x, int y, int x2, int bottom, Runnable close) {
        Ui.card(x, y, x2, bottom);
        Gfx.bold("Show the mod a private message", x + 9, y + 8, Gfx.TEXT);
        Ui.iconButton(x2 - 22, y + 3, 18, Icon.CLOSE, "Back to the chats", close);
        Gfx.rule(x + 1, x2 - 1, y + 24, Gfx.STROKE_SOFT);
        int step = line == null ? 0 : name < 0 ? 1 : text < 0 ? 2 : 3;
        String[] ask = {"1. Which of these lines is a private message?", "2. Click the name of the other player.", "3. Click the first word of the message.", "Who wrote this message?"};
        Gfx.smallBold(ask[step], x + 9, y + 31, Gfx.ACCENT);
        if (step > 0) {
            float bw = Gfx.smallWidth("Back") + 14;
            boolean over = Ui.over(x2 - bw - 6, y + 28, x2 - 6, y + 41);
            Gfx.smallRight("Back", x2 - 13, y + 31, over ? Gfx.TEXT : Gfx.MUTED);
            Ui.hit(x2 - bw - 6, y + 28, x2 - 6, y + 41, () -> {
                if (text >= 0) text = -1;
                else if (name >= 0) name = -1;
                else line = null;
            });
        }
        int top = y + 44, learned = FroschConfig.get().pmPatternsIn.size() + FroschConfig.get().pmPatternsOut.size(), end = bottom - (learned > 0 ? 26 : 4);
        if (step == 0) lines(x, top, x2, end);
        else parts(x + 9, top + 2, x2 - x - 18, step);
        if (step == 3) {
            int bw = Math.min(130, (x2 - x - 24) / 2);
            Ui.primary(x + 9, bottom - 52, bw, 18, "They wrote it to me", () -> learn(false, close));
            Ui.primary(x + 13 + bw, bottom - 52, bw, 18, "I wrote it to them", () -> learn(true, close));
        }
        if (learned > 0) {
            Gfx.small(learned == 1 ? "1 format learned" : learned + " formats learned", x + 9, bottom - 17, Gfx.DIM);
            float w = Gfx.smallWidth("Forget") + 14;
            Gfx.smallRight("Forget", x2 - 13, bottom - 17, Ui.over(x2 - w - 6, bottom - 21, x2 - 6, bottom - 7) ? Gfx.RED : Gfx.MUTED);
            Ui.hit(x2 - w - 6, bottom - 21, x2 - 6, bottom - 7, () -> {
                FroschConfig.get().pmPatternsIn.clear();
                FroschConfig.get().pmPatternsOut.clear();
                FroschConfig.save();
            });
        }
    }

    /** The last lines of the chat that were not a private message for the mod, newest first. */
    private void lines(int x, int y, int x2, int bottom) {
        List<String> recent = new ArrayList<>(ChatFeatures.RECENT);
        if (recent.isEmpty()) {
            Gfx.small("Send a private message or get one, then come back.", x + 9, y + 4, Gfx.MUTED);
            return;
        }
        int start = list.begin(x + 5, y, x2 - 6, bottom), ly = start;
        for (int i = recent.size() - 1; i >= 0; i--) {
            String s = recent.get(i);
            if (Ui.visible(ly, ly + 18)) {
                Ui.surface(Anim.id("teach" + i), x + 5, ly, x2 - 8, ly + 18, 6, false);
                Gfx.text(Gfx.clip(s, x2 - x - 30), x + 12, ly + 5, Gfx.TEXT);
                Ui.hit(x + 5, ly, x2 - 8, ly + 18, () -> line = s);
            }
            ly += 21;
        }
        list.end(start, ly);
    }

    /** The line cut into words that can be clicked. */
    private void parts(int x, int y, int w, int step) {
        Matcher m = PART.matcher(line);
        float cx = x;
        int last = 0;
        while (m.find()) {
            String part = m.group();
            int from = m.start(), to = m.end();
            boolean word = Character.isLetterOrDigit(part.charAt(0)) || part.charAt(0) == '_';
            boolean can = step == 1 ? word && part.length() <= 20 : step == 2 && from >= nameEnd;
            boolean isName = name >= 0 && from == name, isText = text >= 0 && from >= text;
            float pw = Gfx.width(part) + (can || isName || isText ? 8 : 2);
            if (from > last) cx += 3;
            if (cx + pw > x + w && cx > x) {
                cx = x;
                y += 19;
            }
            if (isName || isText || can) {
                float a = Anim.on(Anim.id("part", from), can && Ui.over(cx, y, cx + pw, y + 16));
                Gfx.round(cx, y, cx + pw, y + 16, 5, isName ? Gfx.ACCENT : isText ? Gfx.ACCENT_BG : Gfx.lerpColor(Gfx.WELL, Gfx.CARD_HOVER, a));
                Gfx.text(part, cx + 4, y + 4, isName ? Gfx.ON_ACCENT : Gfx.TEXT);
            } else Gfx.text(part, cx + 1, y + 4, Gfx.DIM);
            if (can) Ui.hit(cx, y, cx + pw, y + 16, () -> {
                if (step == 1) {
                    name = from;
                    nameEnd = to;
                } else text = from;
            });
            cx += pw;
            last = to;
        }
    }

    private void learn(boolean out, Runnable close) {
        String p = PmReader.learn(line, name, nameEnd, text);
        if (p == null) {
            Ui.note("Every line would look like this one");
            return;
        }
        (out ? FroschConfig.get().pmPatternsOut : FroschConfig.get().pmPatternsIn).add(p);
        FroschConfig.save();
        PrivateChats.learned(line);
        Ui.note("Learned");
        close.run();
    }
}
