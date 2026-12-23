package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.feature.Looks;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** Start page: the pond with the player, quick switches and ready-made looks. */
public class HomePage extends Page {
    private record Quick(String title, Module page, Predicate<FroschConfig> get, BiConsumer<FroschConfig, Boolean> set) {
        Quick(Module page) {
            this(page.title, page, page.main()::get, page.main()::set);
        }
    }

    private static final List<Quick> QUICK = List.of(new Quick(Module.HUD), new Quick(Module.CROSSHAIR), new Quick(Module.COMPASS), new Quick(Module.KEYSTROKES),
            new Quick(Module.ZOOM), new Quick(Module.OUTLINE),
            new Quick("Hit color", Module.LOOKS, c -> c.hitColorEnabled, (c, on) -> {
                c.hitColorEnabled = on;
                Looks.applyHitColor();
            }),
            new Quick("Second chat", Module.CHAT, c -> c.secondChat, (c, on) -> c.secondChat = on));

    @Override
    public int render(int y) {
        y = pond(y) + 10;
        if (StarterPacks.busy()) y = packs(y);
        y = Ui.section(x1, y, w(), "Quick switches");
        y = switches(y) + 6;
        y = Ui.section(x1, y, w(), "Ready-made looks", "All packs", () -> s.open(Module.PACKS));
        return PacksPage.presets(x1, y, w());
    }

    private int pond(int y) {
        int h = Math.max(88, Math.min(122, (bottom - top) / 2)), b = y + h;
        Scene.draw(x1, y, x2, b, 12, 1, false);
        float px = x2 - Math.min(80, w() * 0.14f), py = b - h * 0.13f;
        Scene.pad(px, py, h * 0.30f);
        Portrait.turnable(new Portrait.Box(px - h * 0.3f, y, px + h * 0.3f, b));
        Outfit worn = Outfit.mine();
        if (!Portrait.draw(px, py + 1, Portrait.under(h * 0.84f, h * 0.76f, worn), 0.12f, worn, new Portrait.Box(px - h * 0.75f, y + 1, x2 - 1, b - 1))) Frog.draw(px - 24, py - 39 + (float) Math.sin(Anim.time() * 1.6f), 4);

        FroschConfig c = FroschConfig.get();
        int x = x1 + 16, room = (int) (w() * 0.5f), ty = y + (h - 72) / 2;
        String cape = c.capeEnabled ? Cape.titleOf(c.cape) + " cape" : "No cape yet";
        Gfx.text(true, 18, Gfx.clip(cape, room, true, 18), x, ty + 10, 0xFFFFFFFF);
        Gfx.small("Drag your player to turn around", x, ty + 34, 0xD0FFFFFF);
        Ui.primary(x, ty + 54, 76, 18, "Dress up", () -> s.open(Module.COSMETICS));
        Ui.button(x + 82, ty + 54, 76, 18, "Capes", () -> s.open(Module.CAPE));
        Gfx.outline(x1, y, x2, b, 12, Gfx.STROKE);
        return b;
    }

    private int packs(int y) {
        Ui.card(x1, y, x2, y + 24);
        Ui.spinner(x1 + 13, y + 12, 4);
        Gfx.small(Gfx.clipSmall(StarterPacks.activity(), w() / 2f), x1 + 24, y + 9, Gfx.MUTED);
        Ui.progress(x1 + w() * 0.6f, y + 11, w() * 0.4f - 12, StarterPacks.activityProgress());
        return y + 32;
    }

    private int switches(int y) {
        FroschConfig c = FroschConfig.get();
        int cols = w() >= 440 ? 4 : 2, gap = 6, h = 32;
        float cw = (w() - gap * (cols - 1)) / (float) cols;
        for (int i = 0; i < QUICK.size(); i++) {
            Quick q = QUICK.get(i);
            float x = x1 + i % cols * (cw + gap);
            int ty = y + i / cols * (h + gap);
            if (Ui.visible(ty, ty + h)) quick(q, x, ty, cw, h, q.get.test(c));
        }
        return y + (QUICK.size() + cols - 1) / cols * (h + gap);
    }

    /** The whole tile is a switch and lights up; the arrow opens the page behind it. */
    private void quick(Quick q, float x, int y, float w, int h, boolean on) {
        long id = Anim.id("quick" + q.title);
        float a = Ui.surface(id, x, y, x + w, y + h, 8, on), lit = Anim.to(id + 3, on ? 1 : 0, 14);
        float pop = Anim.spring(id + 4, on ? 1 : 0, 320, 13);
        if (lit > 0.01f) Gfx.round(x, y, x + w, y + h, 8, Gfx.alpha(Gfx.ACCENT, 0.15f * lit));
        ItemStack st = q.page.stack();
        float size = 16 + 3 * pop + 1.5f * a;
        Gfx.item(st, x + 17 - size / 2, y + h / 2f - size / 2, size);
        Gfx.bold(Gfx.clipBold(q.title, w - 54), x + 32, y + 7, Gfx.TEXT);
        Gfx.small(on ? "On" : "Off", x + 32, y + 18.5f, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, lit));
        Ui.hit(x, y, x + w, y + h, () -> {
            q.set.accept(FroschConfig.get(), !on);
            FroschConfig.save();
        });
        Ui.iconButton(x + w - 21, y + h / 2f - 8, 16, Icon.NEXT, "Settings", () -> s.open(q.page));
    }
}
