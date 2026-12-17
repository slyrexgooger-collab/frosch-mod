package de.ringsmp.frosch.ui.pages;

import com.mojang.blaze3d.Blaze3D;
import de.ringsmp.frosch.ui.Icons;
import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Modrinth;
import de.ringsmp.frosch.feature.Money;
import de.ringsmp.frosch.feature.PackBrowser;
import de.ringsmp.frosch.feature.ResourcePacks;
import de.ringsmp.frosch.feature.StarterPacks;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Starter packs (download once, credit to the authors), one-click looks and the Modrinth search. */
public class PacksPage extends Page {
    private static final ItemStack PAINTING = Icons.of(Items.PAINTING);
    private static final Map<String, ItemStack> STACKS = new HashMap<>();
    private static String query = "";
    private static boolean searched;
    private EditBox box;

    @Override
    public void init() {
        box = box("Search packs on Modrinth …", 60, v -> query = v);
        box.setValue(query);
    }

    @Override
    public boolean enter() {
        if (box == null || !box.isFocused()) return false;
        searched = true;
        PackBrowser.search(query, false);
        return true;
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        y = intro(g, y) + 8;
        if (ResourcePacks.pending() > 0) y = pendingBar(g, y) + 8;
        y = Ui.section(g, x1, y, w(), "One-click looks");
        y = presets(g, x1, y, w()) + 4;
        for (StarterPacks.Group group : StarterPacks.Group.values()) {
            y = Ui.section(g, x1, y, w(), group.title);
            Gfx.small(g, group.desc, x1 + 1, y - 2, Gfx.DIM);
            y += 10;
            for (StarterPacks.Pack p : StarterPacks.PACKS) if (p.group() == group) y = packRow(g, y, p);
            y += 4;
        }
        return online(g, y);
    }

    private int intro(GuiGraphicsExtractor g, int y) {
        int h = 50;
        Ui.card(g, x1, y, x2, y + h);
        int bw = 0;
        Ui.button(g, x2 - 70, y + 8, 62, 18, "Folder", () -> Blaze3D.openPath(mc().getResourcePackDirectory()));
        bw += 70;
        int missing = StarterPacks.PACKS.size() - StarterPacks.installedCount();
        if (missing > 0 && !StarterPacks.busy()) {
            Ui.primary(g, x2 - 70 - 92, y + 8, 86, 18, "Install all", StarterPacks::installAll);
            bw += 92;
        }
        int tw = w() - bw - 20;
        Gfx.bold(g, "Starter packs", x1 + 10, y + 8, Gfx.TEXT);
        Gfx.small(g, Gfx.clipSmall("Hand-picked packs from Modrinth for 1.21.11. They belong to their authors.", tw), x1 + 10, y + 21, Gfx.MUTED);
        if (StarterPacks.busy()) {
            Gfx.small(g, StarterPacks.activity(), x1 + 10, y + 34, Gfx.ACCENT);
            Ui.progress(g, x2 - 160, y + 36, 150, StarterPacks.activityProgress());
        } else {
            String st = StarterPacks.installedCount() + " of " + StarterPacks.PACKS.size() + " installed"
                    + (missing > 0 && !FroschConfig.get().starterAutoInstall ? " · auto install is off" : "");
            Gfx.small(g, st, x1 + 10, y + 34, missing == 0 ? Gfx.ACCENT : Gfx.MUTED);
        }
        return y + h;
    }

    private int pendingBar(GuiGraphicsExtractor g, int y) {
        int n = ResourcePacks.pending();
        Gfx.round(g, x1, y, x2, y + 24, 7, Gfx.alpha(Gfx.ACCENT, 0.18f));
        Gfx.outline(g, x1, y, x2, y + 24, 7, Gfx.alpha(Gfx.ACCENT, 0.6f));
        Gfx.text(g, n + (n == 1 ? " change" : " changes") + " · applied when you close the menu", x1 + 10, y + 8, Gfx.TEXT);
        Ui.primary(g, x2 - 96, y + 3, 90, 18, "Apply now", ResourcePacks::applyPending);
        return y + 24;
    }

    /** The look presets as cards (also used on the home page). */
    public static int presets(GuiGraphicsExtractor g, int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        List<StarterPacks.Preset> list = StarterPacks.PRESETS;
        int cols = w >= 420 ? 4 : 2, gap = 6;
        int cw = (w - gap * (cols - 1)) / cols, ch = 46;
        for (int i = 0; i < list.size(); i++) {
            StarterPacks.Preset p = list.get(i);
            int px = x + (i % cols) * (cw + gap), py = y + (i / cols) * (ch + gap);
            boolean active = p.id().equals(c.lookPreset);
            boolean hover = Ui.over(px, py, px + cw, py + ch);
            float a = Gfx.anim("preset:" + p.id() + ":" + x, hover ? 1f : 0f, 18f);
            Gfx.round(g, px, py, px + cw, py + ch, 8, active ? Gfx.alpha(Gfx.ACCENT, 0.22f) : Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
            Gfx.outline(g, px, py, px + cw, py + ch, 8, active ? Gfx.ACCENT : Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.STROKE, a));
            Gfx.round(g, px + 6, py + 6, px + 26, py + 26, 6, 0x40000000);
            g.item(STACKS.computeIfAbsent(p.id(), k -> p.stack()), px + 8, py + 8);
            Gfx.bold(g, Gfx.clip(p.name(), cw - 40), px + 32, py + 8, Gfx.TEXT);
            Gfx.small(g, p.packs().isEmpty() ? "your own packs" : p.packs().size() + " packs", px + 32, py + 19, Gfx.MUTED);
            boolean loading = false;
            for (String id : p.packs()) {
                StarterPacks.Pack pack = StarterPacks.byId(id);
                if (pack != null && StarterPacks.status(pack).busy) loading = true;
            }
            String st = active && loading ? "Installing …" : active ? "✓ Active" : "Use this look";
            Gfx.small(g, st, px + 8, py + 33, active ? Gfx.ACCENT : hover ? Gfx.TEXT : Gfx.DIM);
            if (hover) Ui.tooltip(p.desc());
            Ui.hit(px, py, px + cw, py + ch, () -> StarterPacks.apply(p));
        }
        return y + ((list.size() + cols - 1) / cols) * (ch + gap);
    }

    private int packRow(GuiGraphicsExtractor g, int y, StarterPacks.Pack p) {
        int h = 34;
        if (!Ui.visible(y, y + h)) return y + h + 4;
        boolean hover = Ui.over(x1, y, x2, y + h);
        float a = Gfx.anim("pack:" + p.id(), hover ? 1f : 0f, 18f);
        Gfx.round(g, x1, y, x2, y + h, 7, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
        Gfx.outline(g, x1, y, x2, y + h, 7, Gfx.STROKE_SOFT);
        Gfx.round(g, x1 + 5, y + 5, x1 + 29, y + 29, 5, 0x40000000);
        Identifier icon = StarterPacks.icon(p);
        if (icon != null) g.blit(RenderPipelines.GUI_TEXTURED, icon, x1 + 5, y + 5, 0, 0, 24, 24, 24, 24, 24, 24);
        else g.item(STACKS.computeIfAbsent(p.id(), k -> p.stack()), x1 + 9, y + 9);

        int rightW = 112;
        int tx = x1 + 36;
        int textW = w() - 36 - rightW;
        String title = Gfx.clip(p.title(), textW);
        Gfx.bold(g, title, tx, y + 7, Gfx.TEXT);
        int descX = tx + Gfx.widthBold(title) + 8;
        if (textW - (descX - tx) > 40) Gfx.small(g, Gfx.clipSmall(p.desc(), textW - (descX - tx)), descX, y + 8, Gfx.DIM);
        String by = "by " + p.author();
        Gfx.small(g, Gfx.clipSmall(by, textW - 70), tx, y + 21, Gfx.MUTED);
        int lx = tx + Math.min(Gfx.smallWidth(by), textW - 70) + 8;
        String link = "Modrinth ↗";
        boolean lh = Ui.over(lx - 3, y + 18, lx + Gfx.smallWidth(link) + 3, y + 30);
        Gfx.small(g, link, lx, y + 21, lh ? Gfx.ACCENT : Gfx.DIM);
        Ui.hitFront(lx - 3, y + 18, lx + Gfx.smallWidth(link) + 3, y + 30, () -> PageUtil.openUrl(s, p.url()));

        StarterPacks.Status st = StarterPacks.status(p);
        String file = StarterPacks.file(p);
        if (file != null && StarterPacks.unusable(p) && !ResourcePacks.shown(file)) {
            // Minecraft cannot read the pack's info file: the mod does not turn it on
            String t = "Broken pack";
            Gfx.small(g, t, x2 - 12 - Gfx.smallWidth(t), y + 14, 0xFFFF9A8A);
            if (Ui.over(x2 - 100, y, x2, y + h)) {
                Ui.tooltip("Minecraft " + Modrinth.GAME_VERSION + " cannot read this pack's info file, so it stays off. Its author may fix it in an update.");
            }
        } else if (file != null) {
            boolean on = ResourcePacks.shown(file);
            Gfx.small(g, on ? "On" : "Off", x2 - 58, y + 14, on ? Gfx.ACCENT : Gfx.DIM);
            Ui.switchAt(g, x2 - 38, y + 11, on, "pack" + p.id());
            Ui.hit(x1, y, x2, y + h, () -> {
                ResourcePacks.queue(file, !on);
                FroschConfig.get().lookPreset = "";
                FroschConfig.save();
            });
        } else if (st.busy) {
            Ui.busyButton(g, x2 - 100, y + 8, 92, 18, st.text, st.progress);
        } else {
            Ui.primary(g, x2 - 100, y + 8, 92, 18, st.failed ? "Retry" : "Install", () -> StarterPacks.install(p, true));
        }
        return y + h + 4;
    }

    private int online(GuiGraphicsExtractor g, int y) {
        y = Ui.section(g, x1, y + 4, w(), "More packs from Modrinth");
        Ui.field(g, box, x1, y, w() - 196);
        Ui.primary(g, x2 - 190, y, 90, 18, "Search", () -> {
            searched = true;
            PackBrowser.search(query, false);
        });
        Ui.button(g, x2 - 96, y, 96, 18, "Popular PvP", () -> {
            if (box != null) box.setValue("");
            query = "";
            searched = true;
            PackBrowser.search("", true);
        });
        y += 22;
        String info = searched ? (PackBrowser.loading ? "Loading … " : "") + PackBrowser.status
                : "Search any pack. X-ray, fullbright and health packs are hidden (RingSmp rules).";
        Gfx.small(g, Gfx.clipSmall(info, w() - 4), x1 + 2, y + 1, Gfx.DIM);
        y += 13;
        int cols = w() >= 460 ? 2 : 1, gap = 6, th = 46;
        int tw = (w() - gap * (cols - 1)) / cols;
        List<PackBrowser.Hit> results = PackBrowser.RESULTS;
        for (int i = 0; i < results.size(); i++) {
            PackBrowser.Hit hit = results.get(i);
            int tx = x1 + (i % cols) * (tw + gap);
            int ty = y + (i / cols) * (th + gap);
            if (!Ui.visible(ty, ty + th)) continue;
            boolean hover = Ui.over(tx, ty, tx + tw, ty + th);
            Gfx.round(g, tx, ty, tx + tw, ty + th, 7, hover ? Gfx.CARD_HOVER : Gfx.CARD);
            Gfx.outline(g, tx, ty, tx + tw, ty + th, 7, Gfx.STROKE_SOFT);
            Gfx.round(g, tx + 5, ty + 5, tx + 41, ty + 41, 6, 0x40000000);
            if (hit.icon != null) g.blit(RenderPipelines.GUI_TEXTURED, hit.icon, tx + 7, ty + 7, 0, 0, 32, 32, 32, 32, 32, 32);
            else g.item(PAINTING, tx + 15, ty + 15);
            int textW = tw - 48 - 82;
            Gfx.bold(g, Gfx.clip(hit.title, textW), tx + 46, ty + 6, Gfx.TEXT);
            Gfx.small(g, Gfx.clipSmall("by " + hit.author + " · " + Money.fmt(hit.downloads).replace("$", "") + " downloads", textW),
                    tx + 46, ty + 18, Gfx.MUTED);
            Gfx.small(g, Gfx.clipSmall(hit.description, textW), tx + 46, ty + 29, Gfx.DIM);
            int bx = tx + tw - 80;
            String state = hit.state;
            if (hit.file != null) {
                boolean on = ResourcePacks.shown(hit.file);
                if (on) Ui.button(g, bx, ty + 14, 74, 18, "On ✓", () -> ResourcePacks.queue(hit.file, false));
                else Ui.primary(g, bx, ty + 14, 74, 18, "Turn on", () -> ResourcePacks.queue(hit.file, true));
            } else if (hit.busy()) {
                Ui.busyButton(g, bx, ty + 14, 74, 18, state, hit.progress);
            } else if (state.isEmpty() || state.equals("Failed")) {
                Ui.primary(g, bx, ty + 14, 74, 18, state.isEmpty() ? "Download" : "Retry", () -> PackBrowser.download(hit));
            } else {
                Gfx.small(g, state, bx + 37 - Gfx.smallWidth(state) / 2, ty + 19, Gfx.MUTED);
            }
            Ui.hit(tx, ty, tx + 41, ty + th, () -> PageUtil.openUrl(s, "https://modrinth.com/resourcepack/" + hit.slug));
        }
        return y + ((results.size() + cols - 1) / cols) * (th + gap);
    }
}
