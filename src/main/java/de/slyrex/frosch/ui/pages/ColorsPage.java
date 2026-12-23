package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.ColorCodes;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;

/** Text with a color gradient, as codes for the chat or a name. */
public class ColorsPage extends Page {
    private static final int[] COLORS = new int[ColorCodes.PRESETS.length];

    static {
        for (int i = 0; i < COLORS.length; i++) COLORS[i] = ColorCodes.parse(ColorCodes.PRESETS[i], 0);
    }

    private static final TextField TEXT = new TextField("Your text", 100).set("Frosch");

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        String text = TEXT.get();
        int from = ColorCodes.parse(c.colorFrom, 0x3DDC84), to = ColorCodes.parse(c.colorTo, 0xB8F5C8);

        // big preview in Minecraft's own letters
        Ui.card(x1, y, x2, y + 48);
        Component shown = ColorCodes.preview(text.isEmpty() ? "Your text" : text, from, to, c.colorBold);
        float size = 18;
        while (size > 8 && Gfx.vanillaWidth(shown, size) > w() - 24) size--;
        Gfx.vanilla(shown, x1 + (w() - Gfx.vanillaWidth(shown, size)) / 2, y + 24 - size / 2, size, 0xFFFFFFFF);
        y += 54;

        TEXT.draw(x1, y, w());
        y += 24;
        int half = half(), rx = x1 + half + 8;
        Ui.color(x1, y, half, "From", from, COLORS, v -> c.colorFrom = ColorCodes.hex(v));
        y = Ui.color(rx, y, half, "To", to, COLORS, v -> c.colorTo = ColorCodes.hex(v));
        Ui.choice(x1, y, half, "Code", ColorCodes.FORMATS, c.colorFormat, v -> c.colorFormat = v);
        y = Ui.toggle(rx, y, half, "Bold", c.colorBold, v -> c.colorBold = v);

        String result = ColorCodes.build(text, from, to, c.colorFormat, c.colorBold);
        Gfx.round(x1, y, x2, y + 20, 6, Gfx.WELL);
        boolean tooLong = result.length() > 256;
        String length = result.length() + " / 256";
        Gfx.small(Gfx.clipSmall(result, w() - 26 - Gfx.smallWidth(length)), x1 + 8, y + 7, Gfx.MUTED);
        Gfx.smallRight(length, x2 - 8, y + 7, tooLong ? Gfx.RED : Gfx.DIM);
        if (tooLong) Ui.tip(x1, y, x2, y + 20, "Too long for one chat message");
        y += 26;
        int bw = (w() - 12) / 3;
        Ui.primary(x1, y, bw, 20, Icon.COPY, "Copy", () -> Ui.copy(result));
        Ui.button(x1 + bw + 6, y, bw, 20, Icon.CHAT, "Put into chat", () -> mc().gui.setScreen(new ChatScreen(result, false)));
        Ui.button(x1 + 2 * (bw + 6), y, w() - 2 * (bw + 6), 20, Icon.STAR, "Keep", () -> {
            if (text.isBlank()) return;
            c.colorTemplates.add(0, new FroschConfig.ColorTemplate(text, c.colorFrom, c.colorTo, c.colorBold));
            FroschConfig.save();
        });
        y = Ui.section(x1, y + 28, w(), "Kept texts");
        if (c.colorTemplates.isEmpty()) return Ui.empty(x1, y, w(), Icon.STAR, "Texts you keep show up here");

        float x = x1;
        for (int i = 0; i < c.colorTemplates.size(); i++) {
            FroschConfig.ColorTemplate t = c.colorTemplates.get(i);
            Component line = ColorCodes.preview(t.text, ColorCodes.parse(t.from, 0x3DDC84), ColorCodes.parse(t.to, 0xB8F5C8), t.bold);
            float cw = Math.min(w(), Gfx.vanillaWidth(line, 8) + 30);
            if (x + cw > x2 && x > x1) {
                x = x1;
                y += 24;
            }
            Ui.surface(Anim.id("kept", i), x, y, x + cw, y + 20, 6, false);
            Ui.clip(x, y, x + cw - 18, y + 20);
            Gfx.vanilla(line, x + 8, y + 6, 8, 0xFFFFFFFF);
            Ui.unclip();
            Ui.hit(x, y, x + cw, y + 20, () -> {
                TEXT.set(t.text);
                c.colorFrom = t.from;
                c.colorTo = t.to;
                c.colorBold = t.bold;
                FroschConfig.save();
            });
            int n = i;
            Ui.remove(x + cw - 11, y + 10, () -> {
                if (n < c.colorTemplates.size()) c.colorTemplates.remove(n);
                FroschConfig.save();
            });
            x += cw + 6;
        }
        return y + 24;
    }
}
