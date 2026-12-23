package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Kits;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Saves the fight kit and shows what is missing. It only reads the inventory. */
public class KitsPage extends Page {
    private final TextField name = new TextField("Name of the kit", 24).enter(this::save);
    private final Map<String, ItemStack> stacks = new HashMap<>();

    private void save() {
        FroschConfig c = FroschConfig.get();
        if (mc().player == null) {
            Ui.note("Join a world first");
            return;
        }
        if (Kits.current().isEmpty()) {
            Ui.note("Your inventory is empty");
            return;
        }
        String n = name.trimmed();
        Kits.saveCurrent(n.isEmpty() ? "Kit " + (c.kits.size() + 1) : n);
        name.clear();
        Ui.note("Saved");
    }

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int bw = 118;
        name.draw(x1, y, w() - bw - 6);
        Ui.primary(x2 - bw, y, bw, 18, Icon.BOX, "Save my inventory", this::save);
        y = Gfx.wrapSmall("Put your whole kit into your inventory and save it. Later you see at a glance what is missing. Nothing is moved or bought for you.",
                x1 + 2, y + 24, w() - 4, Gfx.DIM) + 4;
        y = Ui.toggle(x1, y, w(), "Show the kit in the HUD", c.kitHud, v -> c.kitHud = v);
        if (c.kits.isEmpty()) return Ui.empty(x1, y, w(), Icon.BOX, "No kits yet");

        int cols = w() >= 420 ? 3 : 2, gap = 6, h = 40, i = 0;
        float cw = (w() - gap * (cols - 1)) / (float) cols;
        for (String kit : new ArrayList<>(c.kits.keySet())) {
            card(kit, x1 + i % cols * (cw + gap), y + i / cols * (h + gap), cw, h);
            i++;
        }
        y += (i + cols - 1) / cols * (h + gap) + 4;
        return c.kits.containsKey(c.activeKit) ? missing(y) : y;
    }

    private void card(String kit, float x, int y, float w, int h) {
        FroschConfig c = FroschConfig.get();
        Map<String, Integer> items = c.kits.get(kit);
        boolean on = kit.equals(c.activeKit);
        Ui.surface(Anim.id("kit" + kit), x, y, x + w, y + h, 8, on);
        Gfx.bold(Gfx.clipBold(kit, w - 90), x + 9, y + 6, on ? Gfx.ACCENT : Gfx.TEXT);
        Gfx.smallRight(Kits.total(items) + " items", x + w - 22, y + 7, Gfx.DIM);
        int k = 0, fit = (int) ((w - 16) / 17);
        for (String id : items.keySet()) {
            if (k >= fit) break;
            Gfx.item(stacks.computeIfAbsent(id, n -> Icons.of(Kits.item(n))), x + 8 + k++ * 17, y + 18, 16);
        }
        Ui.hit(x, y, x + w, y + h, () -> {
            c.activeKit = on ? "" : kit;
            FroschConfig.save();
        });
        Ui.remove(x + w - 11, y + 10, () -> {
            c.kits.remove(kit);
            if (on) c.activeKit = "";
            FroschConfig.save();
        });
    }

    private int missing(int y) {
        List<Kits.Missing> missing = Kits.missing();
        String kit = FroschConfig.get().activeKit;
        if (mc().player == null) return Ui.empty(x1, y, w(), Icon.INFO, "Join a world to compare " + kit + " with your inventory");
        if (missing.isEmpty()) {
            Gfx.round(x1, y, x2, y + 24, 8, Gfx.ACCENT_BG);
            Icon.CHECK.draw(x1 + 14, y + 12, 11, Gfx.ACCENT);
            Gfx.bold(Gfx.clipBold(kit + " is complete", w() - 40), x1 + 26, y + 8, Gfx.ACCENT);
            return y + 28;
        }
        y = Ui.section(x1, y, w(), "Missing from " + kit);
        int cols = w() >= 480 ? 4 : w() >= 330 ? 3 : 2, gap = 6;
        float tw = (w() - gap * (cols - 1)) / (float) cols;
        for (int i = 0; i < missing.size(); i++) {
            Kits.Missing m = missing.get(i);
            float x = x1 + i % cols * (tw + gap);
            int ty = y + i / cols * 28;
            if (!Ui.visible(ty, ty + 24)) continue;
            Ui.card(x, ty, x + tw, ty + 24);
            Gfx.item(m.stack(), x + 5, ty + 4, 16);
            String n = m.have() + " / " + m.need();
            Gfx.text(Gfx.clip(m.stack().getHoverName().getString(), tw - 38 - Gfx.widthBold(n)), x + 26, ty + 6, Gfx.TEXT);
            Gfx.text(true, Gfx.BODY, n, x + tw - 7 - Gfx.measure(true, Gfx.BODY, n), ty + 6, m.have() == 0 ? Gfx.RED : Gfx.GOLD);
            Ui.progress(x + 26, ty + 17, tw - 33, m.have() / (double) m.need());
        }
        return y + (missing.size() + cols - 1) / cols * 28;
    }
}
