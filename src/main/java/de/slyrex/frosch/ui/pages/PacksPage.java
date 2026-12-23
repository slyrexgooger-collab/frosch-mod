package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Modrinth;
import de.slyrex.frosch.feature.Money;
import de.slyrex.frosch.feature.PackBrowser;
import de.slyrex.frosch.feature.ResourcePacks;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.feature.StarterPacks.Pack;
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

/** Hand-picked packs in groups (downloaded from Modrinth, they belong to their authors) and the pack search. */
public class PacksPage extends Page {
    private static final Map<String, ItemStack> STACKS = new HashMap<>();
    private static final TextField SEARCH = new TextField("Search packs on Modrinth", 60).icon(Icon.SEARCH).enter(() -> search(false));
    private static final StarterPacks.Group[] GROUPS = StarterPacks.Group.values();
    private static final String[] TABS = new String[GROUPS.length + 1];
    private static final int H = 46;
    private static int tab;
    private static boolean searched;

    static {
        for (int i = 0; i < GROUPS.length; i++) TABS[i] = GROUPS[i].title;
        TABS[GROUPS.length] = "Search";
    }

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
        y = Ui.tabs("packTabs", x1, y, w(), TABS, tab, i -> tab = i) + 2;
        if (tab == GROUPS.length) return online(y);
        Gfx.small(GROUPS[tab].desc, x1 + 2, y, Gfx.DIM);
        y += 13;
        int cols = w() >= 460 ? 2 : 1, i = 0;
        float cw = (w() - 6 * (cols - 1)) / (float) cols, t = Anim.fresh("packList", TABS[tab], 0.35f);
        for (Pack p : StarterPacks.PACKS) {
            if (p.group() != GROUPS[tab]) continue;
            int cy = y + i / cols * (H + 6);
            if (Ui.visible(cy, cy + H)) {
                float old = Gfx.fade(Anim.wave(t, i % cols + i / cols));
                pack(p, x1 + i % cols * (cw + 6), cy, cw);
                Gfx.unfade(old);
            }
            i++;
        }
        return y + (i + cols - 1) / cols * (H + 6);
    }

    private int intro(int y) {
        int h = 40, installed = StarterPacks.installedCount(), missing = StarterPacks.missing();
        Ui.card(x1, y, x2, y + h);
        int bx = x2 - 74;
        Ui.button(bx, y + 11, 66, 18, Icon.FOLDER, "Folder", () -> Util.getPlatform().openPath(mc().getResourcePackDirectory()));
        if (missing > 0 && !StarterPacks.busy()) {
            bx -= 124;
            Ui.primary(bx, y + 11, 118, 18, Icon.DOWNLOAD, "Get " + missing + " starter packs", StarterPacks::installAll);
            Ui.tip(bx, y + 11, bx + 118, y + 29, "The most useful packs. They are only downloaded, you turn them on yourself.");
        }
        float room = bx - x1 - 18;
        Gfx.bold(Gfx.clipBold(StarterPacks.PACKS.size() + " picked packs for " + Modrinth.GAME_VERSION, room), x1 + 10, y + 7, Gfx.TEXT);
        if (StarterPacks.busy()) {
            Gfx.small(Gfx.clipSmall(StarterPacks.activity(), room), x1 + 10, y + 20, Gfx.ACCENT);
            Ui.progress(x1 + 10, y + 31, room, StarterPacks.activityProgress());
        } else {
            Gfx.small(Gfx.clipSmall(installed + " installed. They come from Modrinth and belong to their authors.", room), x1 + 10, y + 22, Gfx.MUTED);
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

    static ItemStack stack(Pack p) {
        return STACKS.computeIfAbsent(p.id(), k -> p.stack());
    }

    private void pack(Pack p, float x, int y, float w) {
        StarterPacks.Status st = StarterPacks.status(p);
        String file = StarterPacks.file(p);
        boolean broken = file != null && StarterPacks.unusable(p) && !ResourcePacks.shown(file);
        if (file != null && !broken) {
            boolean on = ResourcePacks.shown(file);
            Ui.hit(x, y, x + w, y + H, () -> ResourcePacks.queue(file, !on));
        }
        card(p.id(), StarterPacks.icon(p), stack(p), p.title(), p.author(), StarterPacks.downloads(p), p.desc(), p.url(), x, y, w);
        int bx = Math.round(x + w - 76), by = y + 14;
        if (broken) {
            // Minecraft cannot read the info file of this pack, so the mod does not turn it on
            Gfx.smallRight("Broken pack", x + w - 10, by + 6, Gfx.RED);
            Ui.tip(x, y, x + w, y + H, "Minecraft " + Modrinth.GAME_VERSION + " cannot read this pack, so it stays off. Its author may fix it in an update.");
        } else if (file != null) Ui.switchAt(Anim.id("packSwitch" + p.id()), x + w - 32, y + 17, ResourcePacks.shown(file));
        else if (st.busy) Ui.busyButton(bx, by, 70, 18, st.progress > 0 ? Math.round(st.progress * 100) + " %" : "Waiting", st.progress);
        else Ui.button(bx, by, 70, 18, Icon.DOWNLOAD, st.failed ? "Again" : "Get it", () -> StarterPacks.install(p, true));
    }

    /** Picture, name, author and what a pack does. */
    private void card(String id, Identifier icon, ItemStack stack, String title, String author, long downloads, String about, String url, float x, int y, float w) {
        Ui.surface(Anim.id("pack" + id), x, y, x + w, y + H, 7, false);
        Gfx.round(x + 6, y + 6, x + 40, y + 40, 6, Gfx.WELL);
        if (icon != null) Gfx.image(icon, x + 6, y + 6, 34, 34, 0, 0, 1, 1, 1, 1, 0xFFFFFFFF);
        else Gfx.item(stack, x + 15, y + 15, 16);
        float tx = x + 47, room = w - 47 - 80;
        Gfx.bold(Gfx.clipBold(title, room), tx, y + 7, Gfx.TEXT);
        String from = "by " + author;
        if (downloads >= 0) from += ", " + Money.fmt(downloads).replace("$", "") + " downloads";
        Gfx.small(Gfx.clipSmall(about, room), tx, y + 31, Gfx.DIM);
        if (Gfx.smallWidth(about) > room) Ui.tip(tx, y + 28, tx + room, y + H, about);
        link(from, tx, y + 17, room, url);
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
        int cols = w() >= 460 ? 2 : 1, h = H;
        float tw = (w() - 6 * (cols - 1)) / (float) cols;
        List<PackBrowser.Hit> results = PackBrowser.RESULTS;
        for (int i = 0; i < results.size(); i++) {
            float x = x1 + i % cols * (tw + 6);
            int ty = y + 4 + i / cols * (h + 6);
            if (Ui.visible(ty, ty + h)) result(results.get(i), x, ty, tw);
        }
        return y + 4 + (results.size() + cols - 1) / cols * (h + 6);
    }

    private void result(PackBrowser.Hit hit, float x, int y, float w) {
        card(hit.slug, hit.icon, painting, hit.title, hit.author, hit.downloads, hit.description, "https://modrinth.com/resourcepack/" + hit.slug, x, y, w);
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
