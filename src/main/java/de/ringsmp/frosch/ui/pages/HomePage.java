package de.ringsmp.frosch.ui.pages;

import net.minecraft.world.item.DyeColor;
import de.ringsmp.frosch.ui.FroschScreen;
import de.ringsmp.frosch.ui.Icons;
import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.Giveaway;
import de.ringsmp.frosch.feature.Looks;
import de.ringsmp.frosch.feature.StarterPacks;
import de.ringsmp.frosch.ui.FroschTheme;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Module;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Dashboard: hero, quick toggles, one-click looks and the giveaway. */
public class HomePage extends Page {
    private record Quick(String title, ItemStack icon, Module page, Supplier<Boolean> get, Consumer<Boolean> set) {
    }

    private static final List<Quick> QUICK = List.of(
            new Quick("Crosshair", Icons.of(Items.SPYGLASS), Module.CROSSHAIR,
                    () -> FroschConfig.get().crosshairCustom, v -> FroschConfig.get().crosshairCustom = v),
            new Quick("Keystrokes", Icons.of(Items.TARGET), Module.KEYSTROKES,
                    () -> FroschConfig.get().keystrokes, v -> FroschConfig.get().keystrokes = v),
            new Quick("Block outline", Icons.of(Items.GLASS), Module.CROSSHAIR,
                    () -> FroschConfig.get().outlineEnabled, v -> FroschConfig.get().outlineEnabled = v),
            new Quick("Frosch cape", Icons.of(Items.BANNER.pick(DyeColor.GREEN)), Module.CAPE,
                    () -> FroschConfig.get().capeEnabled, v -> FroschConfig.get().capeEnabled = v),
            new Quick("Hit color", Icons.of(Items.DYE.pick(DyeColor.RED)), Module.LOOKS,
                    () -> FroschConfig.get().hitColorEnabled, v -> {
                FroschConfig.get().hitColorEnabled = v;
                Looks.applyHitColor();
            }),
            new Quick("Custom sky", Icons.of(Items.SUNFLOWER), Module.LOOKS,
                    () -> FroschConfig.get().skyEnabled, v -> FroschConfig.get().skyEnabled = v),
            new Quick("HUD panel", Icons.of(Items.CLOCK), Module.HUD,
                    () -> FroschConfig.get().hudEnabled, v -> FroschConfig.get().hudEnabled = v),
            new Quick("Frosch chat", Icons.of(Items.PAPER), Module.CHAT,
                    () -> FroschConfig.get().secondChat, v -> FroschConfig.get().secondChat = v)
    );
    private static final ItemStack GOLD = Icons.of(Items.GOLD_INGOT);

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        y = hero(g, y) + 10;
        y = giveaway(g, y);
        y = Ui.section(g, x1, y, w(), "Quick toggles");
        y = quick(g, y) + 4;
        y = Ui.sectionLink(g, x1, y, w(), "Your look", "All packs ›", () -> s.open(Module.PACKS));
        return PacksPage.presets(g, x1, y, w());
    }

    private int hero(GuiGraphicsExtractor g, int y) {
        int h = 74;
        Gfx.round(g, x1, y, x2, y + h, 10, Gfx.alpha(Gfx.ACCENT, 0.14f));
        Gfx.outline(g, x1, y, x2, y + h, 10, Gfx.alpha(Gfx.ACCENT, 0.45f));
        // lily pads floating on the right
        long t = System.currentTimeMillis();
        int[][] pads = {{60, 22, 14}, {104, 50, 9}, {32, 52, 7}, {140, 20, 6}};
        for (int[] p : pads) {
            int bob = Math.round((float) Math.sin(t / 900.0 + p[0]) * 2);
            Gfx.circle(g, x2 - p[0], y + p[1] + bob, p[2], Gfx.alpha(Gfx.ACCENT, 0.12f));
        }
        int bob = Math.round((float) Math.sin(t / 700.0) * 1.5f);
        FroschTheme.frogAnimated(g, x1 + 14, y + 17 + bob, 4);
        int tx = x1 + 76;
        Gfx.big(g, "Frosch Mod " + FroschScreen.VERSION, tx, y + 14, 1.6f, Gfx.TEXT);
        Gfx.text(g, Gfx.clip("Clean looks, PvP tools and the RingSmp giveaway.", x2 - tx - 10), tx, y + 34, Gfx.MUTED);
        if (StarterPacks.busy()) {
            Gfx.small(g, StarterPacks.activity(), tx, y + 50, Gfx.ACCENT);
            Ui.progress(g, tx, y + 60, Math.min(220, x2 - tx - 20), StarterPacks.activityProgress());
        } else {
            String st = StarterPacks.readyCount() + " of " + StarterPacks.PACKS.size() + " starter packs ready · everything is rule-safe";
            Gfx.small(g, Gfx.clipSmall(st, x2 - tx - 10), tx, y + 52, Gfx.ACCENT);
        }
        return y + h;
    }

    private int giveaway(GuiGraphicsExtractor g, int y) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next = Giveaway.nextDraw(now);
        if (next == null) return y;
        int h = 34;
        boolean hover = Ui.over(x1, y, x2, y + h);
        float a = Gfx.anim("homeGift", hover ? 1f : 0f, 18f);
        Gfx.round(g, x1, y, x2, y + h, 8, Gfx.lerpColor(0x24FFD166, 0x3CFFD166, a));
        Gfx.outline(g, x1, y, x2, y + h, 8, Gfx.alpha(Gfx.GOLD, 0.35f + 0.35f * a));
        g.item(GOLD, x1 + 9, y + 9);
        FroschConfig c = FroschConfig.get();
        Gfx.bold(g, c.giveawayPrize + " giveaway", x1 + 32, y + 7, Gfx.TEXT);
        String status = Giveaway.joinStatus(mc());
        String cd = Giveaway.countdown(now, next);
        int cdw = Gfx.bigWidth(cd, 1.3f);
        Gfx.small(g, Gfx.clipSmall(status, x2 - x1 - 60 - cdw), x1 + 32, y + 20, Gfx.MUTED);
        Gfx.big(g, cd, x2 - 12 - cdw, y + 8, 1.3f, Gfx.GOLD);
        Gfx.small(g, "next draw", x2 - 12 - Gfx.smallWidth("next draw"), y + 23, Gfx.DIM);
        Ui.hit(x1, y, x2, y + h, () -> s.open(Module.GIVEAWAY));
        return y + h + 10;
    }

    private int quick(GuiGraphicsExtractor g, int y) {
        int cols = w() >= 520 ? 4 : 2, gap = 6;
        int cw = (w() - gap * (cols - 1)) / cols, ch = 42;
        for (int i = 0; i < QUICK.size(); i++) {
            Quick q = QUICK.get(i);
            int x = x1 + (i % cols) * (cw + gap), yy = y + (i / cols) * (ch + gap);
            boolean on = q.get().get();
            boolean hover = Ui.over(x, yy, x + cw, yy + ch);
            float a = Gfx.anim("quick:" + i, hover ? 1f : 0f, 18f);
            float o = Gfx.anim("quickOn:" + i, on ? 1f : 0f, 14f);
            Gfx.round(g, x, yy, x + cw, yy + ch, 8, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
            Gfx.outline(g, x, yy, x + cw, yy + ch, 8, Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.alpha(Gfx.ACCENT, 0.7f), o));
            Gfx.round(g, x + 6, yy + 6, x + 26, yy + 26, 6, 0x40000000);
            g.item(q.icon(), x + 8, yy + 8);
            Gfx.bold(g, Gfx.clip(q.title(), cw - 68), x + 32, yy + 8, Gfx.TEXT);
            Gfx.small(g, on ? "On" : "Off", x + 32, yy + 19, on ? Gfx.ACCENT : Gfx.DIM);
            Ui.switchAt(g, x + cw - 30, yy + 8, on, "quick" + i);
            String link = "Settings ›";
            int lw = Gfx.smallWidth(link);
            boolean lh = Ui.over(x + 29, yy + 27, x + 35 + lw, yy + 39);
            Gfx.small(g, link, x + 32, yy + 30, lh ? Gfx.ACCENT : Gfx.MUTED);
            Ui.hitFront(x + 29, yy + 27, x + 35 + lw, yy + 39, () -> s.open(q.page()));
            Ui.hit(x, yy, x + cw, yy + ch, () -> {
                q.set().accept(!on);
                FroschConfig.save();
            });
        }
        return y + ((QUICK.size() + cols - 1) / cols) * (ch + gap);
    }
}
