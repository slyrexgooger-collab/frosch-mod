package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.ChatFeatures;
import de.slyrex.frosch.feature.Emotes;
import de.slyrex.frosch.feature.PrivateChats;
import de.slyrex.frosch.hud.ChatPart;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.mixin.ChatScreenAccessor;
import de.slyrex.frosch.mixin.ScreenInvoker;
import de.slyrex.frosch.ui.pages.MessagesPage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Style;

/**
 * What the mod adds to the open chat: the second window, and a button for emojis next to the chat line. A click
 * only writes something into the chat line; sending stays up to the player.
 */
public final class ChatOverlay extends Overlay implements ChatPart.Actions {
    private static final int W = 216, H = 178;
    private static boolean open;
    private final EmojiGrid grid = new EmojiGrid("Click to write it into the chat", e -> {
        input().insertText(e.text());
        Emotes.used(e.text());
        Ui.focus(null);
    });
    private float[] button = new float[4], panel = new float[4], second;

    private ChatOverlay(ChatScreen screen) {
        super(screen);
    }

    public static void attach(ChatScreen screen) {
        FroschConfig c = FroschConfig.get();
        if (!c.emojiButton && !c.secondChat) return;
        ChatOverlay o = new ChatOverlay(screen);
        if (c.emojiButton) o.input().setWidth(screen.width - 4 - 16);
        Hud.CHAT.closed();
        Overlay.attach(o);
    }

    private EditBox input() {
        return ((ChatScreenAccessor) screen).frosch$input();
    }

    private static boolean in(float[] box, float x, float y) {
        return box != null && x >= box[0] && x < box[2] && y >= box[1] && y < box[3];
    }

    private boolean inPanel(float x, float y) {
        return in(button, x, y) || open && in(panel, x, y);
    }

    @Override
    protected boolean covers(float x, float y) {
        return in(second, x, y) || FroschConfig.get().emojiButton && inPanel(x, y);
    }

    @Override
    protected boolean wheel(float x, float y, double amount) {
        if (!in(second, x, y) || inPanel(x, y)) return false;
        Hud.CHAT.wheel(amount);
        return true;
    }

    @Override
    protected void draw() {
        second = Hud.CHAT.live(screen.width, screen.height, scale, this);
        if (FroschConfig.get().emojiButton) emojis();
    }

    // ---------- second window ----------

    @Override
    public void line(ChatFeatures.SecondLine line) {
        // what was typed already becomes the message
        String typed = input().getValue(), start = PrivateChats.prefix(line.who);
        if (typed.startsWith("/")) {
            String[] p = typed.split(" ", 3);
            typed = p.length == 3 ? p[2] : "";
        }
        input().setValue(start + typed);
        input().moveCursorToEnd(false);
    }

    @Override
    public void style(Style style) {
        if (style.getClickEvent() != null) ScreenInvoker.frosch$click(style.getClickEvent(), Minecraft.getInstance(), screen);
    }

    @Override
    public void messages() {
        MessagesPage.newest();
        Minecraft.getInstance().gui.setScreen(FroschScreen.at(Module.MESSAGES, null));
    }

    @Override
    public void settings() {
        Minecraft.getInstance().gui.setScreen(FroschScreen.at(Module.CHAT, null));
    }

    // ---------- emojis ----------

    private void emojis() {
        float cx = (screen.width - 10) / scale, cy = (screen.height - 8) / scale, r = 6 / scale;
        button = new float[]{cx - r, cy - r, cx + r + 2, cy + r};
        boolean hover = Ui.over(button[0], button[1], button[2], button[3]);
        float a = Anim.on(Anim.id("emojiButton"), hover || open), hop = Anim.spring("emojiHop", hover ? 1 : 0);
        Gfx.push();
        Gfx.zoom(1 + 0.18f * hop, cx, cy);
        Gfx.turn(12 * hop, cx, cy);
        Icon.SMILE.draw(cx, cy, 1.8f * r, Gfx.lerpColor(0xFFC8D2CE, Gfx.GOLD, a));
        Gfx.pop();
        Ui.tip(button[0], button[1], button[2], button[3], "Emojis");
        Ui.hit(button[0], button[1], button[2], button[3], () -> open = !open);

        float show = Anim.spring(Anim.id("emojiPanel"), open ? 1 : 0, 300, 23);
        if (show < 0.02f && !open) return;
        int h = Math.min(H, vh - Math.round(22 / scale) - 8), x = vw - W - 4, y = Math.round(vh - 18 / scale) - h;
        panel = new float[]{x, y, x + W, y + h};
        float old = Gfx.fade(Anim.clamp(show * 1.6f));
        boolean only = Ui.onlyPicture(!open);
        Gfx.push();
        Gfx.zoom(0.5f + 0.5f * show, x + W - 6, y + h);
        Ui.panel(x, y, x + W, y + h, 10);
        Ui.hitSilent(x, y, x + W, y + h, () -> {
        });
        grid.draw(x + 7, y + 7, W - 14, h - 11);
        Gfx.pop();
        Ui.onlyPicture(only);
        Gfx.unfade(old);
    }

    @Override
    protected boolean key(KeyEvent event) {
        // Enter in the search picks the first match instead of sending the message
        if (Ui.focus() == null) return false;
        if (event.isConfirmation()) grid.first();
        return true;
    }

    @Override
    protected boolean escape() {
        if (!open) return false;
        open = false;
        return true;
    }
}
