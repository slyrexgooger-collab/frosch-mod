package de.slyrex.frosch.ui.pages.builder;

import de.slyrex.frosch.Calc;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BuilderSettings;
import de.slyrex.frosch.config.BuilderSettings.Want;
import de.slyrex.frosch.feature.Shopping;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;

import java.util.List;

/** What still has to be collected. The list knows what the player already carries. */
final class ListTab extends Part {
    private static final int LINE = 30;

    private final TextField amount = new TextField("Amount: 320 or 5 s", 24).enter(this::add);

    private void add() {
        long n = AmountTab.count(amount.get().isBlank() ? "64" : amount.get(), 64);
        if (n < 1) {
            Ui.note("How many?");
            return;
        }
        Shopping.add(settings().block, (int) n);
        amount.set("");
    }

    @Override
    public int draw(int x, int y, int w, int h) {
        BuilderSettings c = settings();
        int first = (w - 80) / 2;
        block(x, y, first, "Item", c.block, true, id -> c.block = id);
        amount.draw(x + first + 6, y + 3, w - first - 80);
        Ui.primary(x + w - 68, y + 2, 68, 20, Icon.PLUS, "Add", this::add);
        y += 32;
        List<Want> all = List.copyOf(Shopping.list());
        if (all.isEmpty()) {
            y = Ui.empty(x, y, w, Icon.CHECK, "Nothing to collect. Add something here, or with the plus in the other tools");
            Ui.button(x, y + 2, 130, 20, Icon.DOWNLOAD, "Paste a list", ListTab::paste);
            return y + 26;
        }
        long open = all.stream().filter(t -> !Shopping.done(t)).count();
        y = Ui.section(x, y, w, open == 0 ? "All collected" : open == 1 ? "One thing is missing" : open + " things are missing");
        for (int i = 0; i < all.size(); i++) {
            if (Ui.visible(y, y + LINE)) line(x, y, w, all.get(i), i);
            y += LINE;
        }
        return buttons(x, y + 4, w);
    }

    private static void line(int x, int y, int w, Want t, int i) {
        int have = Shopping.have(t.item);
        boolean done = Shopping.done(t);
        long id = Anim.id("shopping", i);
        float a = Ui.surface(id, x, y, x + w, y + LINE - 4, 6, false), tick = Anim.to(id + 9, done ? 1 : 0, 18), cy = y + (LINE - 4) / 2f;
        Gfx.round(x + 7, cy - 6, x + 19, cy + 6, 3, Gfx.lerpColor(Gfx.WELL, Gfx.ACCENT, tick));
        Gfx.outline(x + 7, cy - 6, x + 19, cy + 6, 3, Gfx.lerpColor(Gfx.lerpColor(Gfx.STROKE, Gfx.MUTED, a), Gfx.ACCENT, tick));
        if (tick > 0.05f) Icon.CHECK.draw(x + 13, cy, 9 * tick, Gfx.ON_ACCENT);
        float old = Gfx.fade(1 - 0.45f * tick);
        Gfx.item(Shopping.stack(t.item), x + 26, cy - 8, 16);
        String stacks = Calc.formatStacks(t.amount), number = Calc.formatLong(have) + " / " + Calc.formatLong(t.amount);
        float bar = Math.min(120, w * 0.26f), right = x + w - 28, room = w - bar - 92;
        Gfx.text(Gfx.clip(Shopping.name(t.item), room), x + 48, stacks.isEmpty() ? cy - 3.5f : cy - 8, Gfx.TEXT);
        if (!stacks.isEmpty()) Gfx.small(Gfx.clipSmall(stacks, room), x + 48, cy + 2, Gfx.MUTED);
        Gfx.smallRight(number, right, cy - 7, done ? Gfx.MUTED : Gfx.TEXT);
        Ui.progress(right - bar, cy + 4, bar, Math.min(1, have / (double) t.amount));
        Gfx.unfade(old);
        Ui.hit(x, y, x + w - 22, y + LINE - 4, () -> {
            t.done = !t.done;
            FroschConfig.save();
        });
        Ui.remove(x + w - 13, cy, () -> {
            Shopping.list().remove(t);
            FroschConfig.save();
        });
    }

    private static int buttons(int x, int y, int w) {
        int bw = (w - 12) / 4;
        Ui.button(x, y, bw, 20, Icon.COPY, "Copy as text", () -> Ui.copy(Shopping.text()));
        Ui.button(x + bw + 4, y, bw, 20, Icon.LINK, "Share", () -> Ui.copy(Shopping.code()));
        Ui.button(x + 2 * (bw + 4), y, bw, 20, Icon.DOWNLOAD, "Paste", ListTab::paste);
        Ui.button(x + 3 * (bw + 4), y, bw, 20, Icon.CHECK, "Clear finished", () -> {
            Shopping.list().removeIf(Shopping::done);
            FroschConfig.save();
        });
        Gfx.small(Gfx.clipSmall("A click ticks something off. The HUD can show what is missing next.", w), x + 1, y + 26, Gfx.DIM);
        return y + 38;
    }

    private static void paste() {
        int n = Shopping.paste(Minecraft.getInstance().keyboardHandler.getClipboard());
        Ui.note(n == 0 ? "No list in the clipboard" : n == 1 ? "One thing added" : n + " things added");
    }
}
