package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Modrinth;
import de.slyrex.frosch.feature.Money;
import de.slyrex.frosch.feature.PackBrowser;
import de.slyrex.frosch.feature.ResourcePacks;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.feature.StarterPacks.Pack;
import de.slyrex.frosch.feature.StarterPacks.Preset;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Starter packs (downloaded from Modrinth, they belong to their authors), ready-made looks and the pack search. */
public class PacksPage extends Page {
    private static final Map<String, ItemStack> STACKS = new HashMap<>();
    private static final TextField SEARCH = new TextField("Search packs on Modrinth", 60).icon(Icon.SEARCH).enter(() -> search(false));
    private static boolean searched;
    private final ItemStack painting = Icons.of(Items.PAINTING);

    private static void search(boolean popular) {
        if (popular) SEARCH.clear();
        searched = true;
        PackBrowser.search(SEARCH.trimmed(), popular);
    }

    @Override
    public int render(int y) {
        y = intro(y) + 8;
        if (ResourcePacks.pending() > 0) y = changes(y) + 8;
        y = Ui.section(x1, y, w(), "Ready-made looks");
        y = presets(x1, y, w()) + 4;
        for (StarterPacks.Group group : StarterPacks.Group.values()) {
            Gfx.small(Gfx.clipSmall(group.desc, w() - 14 - Gfx.widthBold(group.title)), x1 + 9 + Gfx.widthBold(group.title), y + 4, Gfx.DIM);
            y = Ui.section(x1, y, w(), group.title);
            for (Pack p : StarterPacks.PACKS) if (p.group() == group) y = pack(p, y);
            y += 4;
        }
        return online(y);
    }

    private int intro(int y) {
        int h = 40, installed = StarterPacks.installedCount(), all = StarterPacks.PACKS.size();
        Ui.card(x1, y, x2, y + h);
        int bx = x2 - 74;
        Ui.button(bx, y + 11, 66, 18, Icon.FOLDER, "Folder", () -> Util.getPlatform().openPath(mc().getResourcePackDirectory()));
        if (installed < all && !StarterPacks.busy()) {
            bx -= 84;
            Ui.primary(bx, y + 11, 78, 18, Icon.DOWNLOAD, "Install all", StarterPacks::installAll);
        }
        float room = bx - x1 - 18;
        Gfx.bold(Gfx.clipBold("Starter packs for " + Modrinth.GAME_VERSION, room), x1 + 10, y + 7, Gfx.TEXT);
        if (StarterPacks.busy()) {
            Gfx.small(Gfx.clipSmall(StarterPacks.activity(), room), x1 + 10, y + 20, Gfx.ACCENT);
            Ui.progress(x1 + 10, y + 31, room, StarterPacks.activityProgress());
        } else {
            String state = installed == all ? "All " + all + " are installed" : installed + " of " + all + " installed";
            Gfx.small(Gfx.clipSmall(state + ". They belong to their authors.", room), x1 + 10, y + 22, Gfx.MUTED);
        }
        return y + h;
    }

    /** Packs that were switched on or off but not loaded yet. */
    private int changes(int y) {
        int n = ResourcePacks.pending();
        Gfx.round(x1, y, x2, y + 24, 7, Gfx.ACCENT_BG);
        Gfx.text(Gfx.clip(n + (n == 1 ? " change" : " changes") + ", loaded when you close the menu", w() - 100), x1 + 10, y + 8, Gfx.TEXT);
        Ui.primary(x2 - 83, y + 3, 80, 18, "Load now", ResourcePacks::applyPending);
        return y + 24;
    }

    /** The looks as cards; also on the start page. Returns the y below them. */
    static int presets(int x, int y, int w) {
        List<Preset> list = StarterPacks.PRESETS;
        int cols = w >= 420 ? 4 : 2, gap = 6, h = 46;
        float cw = (w - gap * (cols - 1)) / (float) cols;
        for (int i = 0; i < list.size(); i++) {
            float px = x + i % cols * (cw + gap);
            int py = y + i / cols * (h + gap);
            if (Ui.visible(py, py + h)) preset(list.get(i), px, py, cw, h);
        }
        return y + (list.size() + cols - 1) / cols * (h + gap);
    }

    private static void preset(Preset p, float x, int y, float w, int h) {
        boolean loading = false, off = false;
        for (String id : p.packs()) {
            Pack pack = StarterPacks.byId(id);
            if (pack == null) continue;
            loading |= StarterPacks.status(pack).busy;
            String file = StarterPacks.file(pack);
            off |= file != null && !ResourcePacks.shown(file) && !StarterPacks.unusable(pack);
        }
        // packs can also be turned off in Minecraft's own menu
        boolean active = p.id().equals(FroschConfig.get().lookPreset) && (loading || !off);
        long id = Anim.id("preset" + p.id());
        float a = Ui.surface(id, x, y, x + w, y + h, 8, active), grow = Anim.spring(id + 5, a > 0.5f ? 1.2f : 1, 420, 15);
        Gfx.round(x + 7, y + 7, x + 29, y + 29, 6, Gfx.WELL);
        float size = 16 * grow;
        Gfx.item(STACKS.computeIfAbsent(p.id(), k -> p.stack()), x + 18 - size / 2, y + 18 - size / 2, size);
        Gfx.bold(Gfx.clipBold(p.name(), w - 42), x + 35, y + 9, Gfx.TEXT);
        Gfx.small(Gfx.clipSmall(p.packs().isEmpty() ? "your own packs" : p.packs().size() + " packs", w - 42), x + 35, y + 20, Gfx.MUTED);
        if (active && loading) {
            Ui.spinner(x + 12, y + 37, 3);
            Gfx.small("Installing", x + 20, y + 34, Gfx.ACCENT);
        } else if (active) {
            Icon.CHECK.draw(x + 12, y + 37, 8, Gfx.ACCENT);
            Gfx.small("In use", x + 19, y + 34, Gfx.ACCENT);
        } else Gfx.small("Use this look", x + 8, y + 34, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        Ui.tip(x, y, x + w, y + h, p.desc());
        Ui.hit(x, y, x + w, y + h, () -> StarterPacks.apply(p));
    }

    private int pack(Pack p, int y) {
        int h = 34;
        if (!Ui.visible(y, y + h)) return y + h + 4;
        Ui.surface(Anim.id("pack" + p.id()), x1, y, x2, y + h, 7, false);
        Identifier icon = StarterPacks.icon(p);
        if (icon != null) Gfx.image(icon, x1 + 5, y + 5, 24, 24, 0, 0, 1, 1, 1, 1, 0xFFFFFFFF);
        else {
            Gfx.round(x1 + 5, y + 5, x1 + 29, y + 29, 5, Gfx.WELL);
            Gfx.item(STACKS.computeIfAbsent(p.id(), k -> p.stack()), x1 + 9, y + 9, 16);
        }
        StarterPacks.Status st = StarterPacks.status(p);
        String file = StarterPacks.file(p);
        boolean broken = file != null && StarterPacks.unusable(p) && !ResourcePacks.shown(file);
        int tx = x1 + 37, room = x2 - (file != null && !broken ? 48 : 96) - tx;
        String title = Gfx.clipBold(p.title(), room);
        Gfx.bold(title, tx, y + 8, Gfx.TEXT);
        float dx = tx + Gfx.widthBold(title) + 7;
        if (tx + room - dx > 40) Gfx.small(Gfx.clipSmall(p.desc(), tx + room - dx), dx, y + 9, Gfx.DIM);

        if (broken) {
            // Minecraft cannot read the info file of this pack, so the mod does not turn it on
            Gfx.smallRight("Broken pack", x2 - 12, y + 14, Gfx.RED);
            Ui.tip(x1, y, x2, y + h, "Minecraft " + Modrinth.GAME_VERSION + " cannot read this pack, so it stays off. Its author may fix it in an update.");
        } else if (file != null) {
            boolean on = ResourcePacks.shown(file);
            Ui.switchAt(Anim.id("packSwitch" + p.id()), x2 - 34, y + 11, on);
            Ui.hit(x1, y, x2, y + h, () -> {
                ResourcePacks.queue(file, !on);
                FroschConfig.get().lookPreset = "";
                FroschConfig.save();
            });
        } else if (st.busy) Ui.busyButton(x2 - 90, y + 8, 82, 18, st.text, st.progress);
        else Ui.button(x2 - 90, y + 8, 82, 18, Icon.DOWNLOAD, st.failed ? "Try again" : "Install", () -> StarterPacks.install(p, true));
        link("by " + p.author(), tx, y + 20, room, p.url());
        return y + h + 4;
    }

    /** Author with a link to Modrinth. */
    private void link(String text, float x, int y, float room, String url) {
        String t = Gfx.clipSmall(text, room - 12);
        float w = Gfx.smallWidth(t) + 13, a = Anim.on(Anim.id("url" + url), Ui.over(x - 2, y - 1, x + w, y + 10));
        int color = Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a);
        Gfx.small(t, x, y + 1, color);
        Icon.LINK.draw(x + w - 6, y + 4, 7, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        Ui.tip(x - 2, y - 1, x + w, y + 10, "Open on Modrinth");
        Ui.hit(x - 2, y - 1, x + w, y + 10, () -> PageUtil.openUrl(s, url));
    }

    // ---------- search on Modrinth ----------

    private int online(int y) {
        y = Ui.section(x1, y + 2, w(), "More from Modrinth");
        SEARCH.draw(x1, y, w() - 158);
        Ui.primary(x2 - 152, y, 60, 18, "Search", () -> search(false));
        Ui.button(x2 - 88, y, 88, 18, Icon.SWORD, "Popular PvP", () -> search(true));
        y += 22;
        if (!searched || PackBrowser.loading || PackBrowser.RESULTS.isEmpty()) {
            if (PackBrowser.loading) Ui.spinner(x1 + 7, y + 5, 3.5f);
            String info = PackBrowser.loading ? "Searching" : searched ? PackBrowser.status : "X-ray, fullbright and health packs are hidden, most servers ban players for them";
            Gfx.small(Gfx.clipSmall(info, w() - 18), x1 + (PackBrowser.loading ? 15 : 2), y + 2, Gfx.DIM);
            y += 14;
        }
        int cols = w() >= 460 ? 2 : 1, h = 46;
        float tw = (w() - 6 * (cols - 1)) / (float) cols;
        List<PackBrowser.Hit> results = PackBrowser.RESULTS;
        for (int i = 0; i < results.size(); i++) {
            float x = x1 + i % cols * (tw + 6);
            int ty = y + 4 + i / cols * (h + 6);
            if (Ui.visible(ty, ty + h)) result(results.get(i), x, ty, tw, h);
        }
        return y + 4 + (results.size() + cols - 1) / cols * (h + 6);
    }

    private void result(PackBrowser.Hit hit, float x, int y, float w, int h) {
        String url = "https://modrinth.com/resourcepack/" + hit.slug;
        Ui.surface(Anim.id("hit" + hit.slug), x, y, x + w, y + h, 7, false);
        if (hit.icon != null) Gfx.image(hit.icon, x + 6, y + 6, 34, 34, 0, 0, 1, 1, 1, 1, 0xFFFFFFFF);
        else {
            Gfx.round(x + 6, y + 6, x + 40, y + 40, 6, Gfx.WELL);
            Gfx.item(painting, x + 15, y + 15, 16);
        }
        float tx = x + 47, room = w - 47 - 80;
        Gfx.bold(Gfx.clipBold(hit.title, room), tx, y + 7, Gfx.TEXT);
        link("by " + hit.author + ", " + Money.fmt(hit.downloads).replace("$", "") + " downloads", tx, y + 17, room, url);
        Gfx.small(Gfx.clipSmall(hit.description, room), tx, y + 31, Gfx.DIM);
        Ui.tip(tx, y + 28, tx + room, y + h, hit.description);

        int bx = Math.round(x + w - 76), by = y + 14, bw = 70;
        if (hit.file != null) {
            boolean on = ResourcePacks.shown(hit.file);
            if (on) Ui.button(bx, by, bw, 18, Icon.CHECK, "On", () -> ResourcePacks.queue(hit.file, false));
            else Ui.primary(bx, by, bw, 18, "Turn on", () -> ResourcePacks.queue(hit.file, true));
        } else if (hit.busy()) Ui.busyButton(bx, by, bw, 18, hit.state, hit.progress);
        else if (hit.state.isEmpty() || hit.state.equals("Failed")) {
            Ui.button(bx, by, bw, 18, Icon.DOWNLOAD, hit.state.isEmpty() ? "Get it" : "Again", () -> PackBrowser.download(hit));
        } else Gfx.smallCentered(Gfx.clipSmall(hit.state, bw), bx + bw / 2f, by + 6, Gfx.MUTED);
    }
}
