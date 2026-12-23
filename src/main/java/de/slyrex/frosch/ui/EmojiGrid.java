package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Emojis;
import de.slyrex.frosch.feature.Emojis.Emoji;
import de.slyrex.frosch.feature.Emotes;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Emojis to pick from: search, groups and a grid. Used by the menu page and by the picker in the chat. */
public final class EmojiGrid {
    private static final int CELL = 22, FOOT = 15;
    /** 0 = favorites and last used, then the groups. */
    private static int group = 1;

    private final Scroll scroll = new Scroll();
    private final TextField search = new TextField("Search", 24, s -> scroll.top()).icon(Icon.SEARCH);
    private final Consumer<Emoji> pick;
    private final String hint;
    private String lastQuery = "";
    private List<Emoji> found = List.of();
    /** Favorites and last used. Built once, so nothing jumps away under the mouse while clicking. */
    private List<Emoji> mine;

    public EmojiGrid(String hint, Consumer<Emoji> pick) {
        this.hint = hint;
        this.pick = pick;
    }

    /** Picks the first match of the search. */
    public boolean first() {
        List<Emoji> list = list();
        if (search.isEmpty() || list.isEmpty()) return false;
        pick.accept(list.get(0));
        search.clear();
        scroll.top();
        return true;
    }

    private List<Emoji> list() {
        String q = search.trimmed();
        if (!q.isEmpty()) {
            if (!q.equals(lastQuery)) found = Emojis.search(lastQuery = q);
            return found;
        }
        if (group > 0) return Emojis.GROUPS.get(group - 1).list();
        if (mine == null) {
            Set<String> all = new LinkedHashSet<>(FroschConfig.get().emojiFavorites);
            all.addAll(FroschConfig.get().emojiRecent);
            mine = new ArrayList<>();
            for (String s : all) mine.add(Emojis.of(s));
        }
        return mine;
    }

    public void draw(int x, int y, int w, int h) {
        search.draw(x, y, w);
        groups(x, y + 22, w);
        int top = y + 46, bottom = y + h - FOOT;
        List<Emoji> list = list();
        Emoji under = null;
        int start = scroll.begin(x, top, x + w, bottom), cy = start;
        float room = w - 5, cx = 0;
        int columns = (int) (room / CELL);
        float cell = room / columns, t = Anim.fresh("emojiList", search.isEmpty() ? group : -1, 0.35f);
        for (int i = 0; i < list.size(); i++) {
            Emoji e = list.get(i);
            float width = cell;
            if (e.text().length() > 2) width = Math.min(room, Gfx.vanillaWidth(Component.literal(e.text()), 8) + 14);
            if (cx + width > room + 0.5f) {
                cx = 0;
                cy += CELL;
            }
            if (Ui.visible(cy, cy + CELL) && cell(e, x + cx, cy, width, Anim.wave(t, (int) ((cx + cy - start) / CELL / 2)))) under = e;
            cx += width;
        }
        if (list.isEmpty()) {
            Gfx.smallCentered(Gfx.clipSmall(search.isEmpty() ? "Right click an emoji to keep it here" : "Nothing found", w - 8), x + w / 2f, top + 24, Gfx.MUTED);
        }
        scroll.end(start, cy + CELL);

        float fy = bottom + 5;
        if (under == null) Gfx.small(Gfx.clipSmall(hint, w - 4), x + 2, fy, Gfx.DIM);
        else {
            String name = under.name().isEmpty() ? "" : ":" + under.name() + ":";
            Gfx.smallBold(name, x + 2, fy, Gfx.TEXT);
            Gfx.smallRight(Emotes.favorite(under.text()) ? "Right click: no favorite" : "Right click: favorite", x + w - 2, fy, Gfx.DIM);
        }
    }

    /** One sign per group; the light slides to the chosen one. */
    private void groups(int x, int y, int w) {
        int n = Emojis.GROUPS.size() + 1;
        float gw = w / (float) n, on = Anim.to("emojiSearch", search.isEmpty() ? 1 : 0, 16), at = x + Anim.to("emojiGroup", group, 18) * gw;
        Gfx.pill(x, y, x + w, y + 20, Gfx.WELL);
        Gfx.pill(at + 1, y + 1, at + gw - 1, y + 19, Gfx.alpha(Gfx.ACCENT, 0.28f * on));
        for (int i = 0; i < n; i++) {
            float gx = x + i * gw, a = Anim.on(Anim.id("emojiTab", i), Ui.over(gx, y, gx + gw, y + 20)), lit = Math.max(a, i == group ? on : 0);
            int color = Gfx.lerpColor(Gfx.MUTED, i == 0 ? Gfx.GOLD : Gfx.TEXT, lit);
            if (i == 0) Icon.CLOCK.draw(gx + gw / 2, y + 10, 10, color);
            else Gfx.emoji(Emojis.GROUPS.get(i - 1).sign(), gx + gw / 2, y + 10 - a, 10, color);
            Ui.tip(gx, y, gx + gw, y + 20, i == 0 ? "Favorites and last used" : Emojis.GROUPS.get(i - 1).title());
            int go = i;
            Ui.hit(gx, y, gx + gw, y + 20, () -> {
                group = go;
                mine = null;
                search.clear();
                scroll.top();
            });
        }
    }

    /** True while the mouse is on it. */
    private boolean cell(Emoji e, float x, float y, float w, float in) {
        boolean hover = Ui.over(x, y, x + w, y + CELL);
        long id = Anim.id(e.text());
        float a = Anim.on(id, hover), pop = Anim.spring(id + 1, Ui.pressed(x, y, x + w, y + CELL) ? 0.8f : hover ? 1.32f : 1, 480, 17);
        if (a > 0.01f) {
            Gfx.glow(x + w / 2, y + CELL / 2f, w * 0.7f, CELL * 0.75f, Gfx.alpha(e.color(), 0.35f * a));
            Gfx.round(x + 1, y + 1, x + w - 1, y + CELL - 1, 6, Gfx.alpha(0x24FFFFFF, a));
        }
        float old = Gfx.fade(in);
        Gfx.push();
        Gfx.zoom(pop * (0.5f + 0.5f * in), x + w / 2, y + CELL / 2f);
        if (e.text().length() > 2) Gfx.vanilla(Component.literal(e.text()), x + 7, y + 7, 8, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        else Gfx.emoji(e.text(), x + w / 2, y + CELL / 2f, 11, e.color());
        Gfx.pop();
        Gfx.unfade(old);
        if (Emotes.favorite(e.text())) Icon.STAR_ON.draw(x + w - 5, y + 5, 5, Gfx.GOLD);
        Ui.hit(x, y, x + w, y + CELL, () -> pick.accept(e));
        Ui.hitRight(x, y, x + w, y + CELL, () -> {
            Emotes.toggleFavorite(e.text());
            mine = null;
            Ui.note(Emotes.favorite(e.text()) ? "Favorite" : "Removed");
        });
        return hover;
    }
}
