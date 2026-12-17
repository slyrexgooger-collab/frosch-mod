package de.ringsmp.frosch.ui.pages;

import com.mojang.blaze3d.Blaze3D;
import de.ringsmp.frosch.art.Art;
import de.ringsmp.frosch.feature.TextureMixer;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Preview3D;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Texture mixer: pick a style for every item, from Frosch originals, Slyrex effects, colors or your packs. */
public class MixerPage extends Page {
    private static final String[] FILTERS = {"All", "Original", "Slyrex", "Colors", "Crew", "Packs"};
    private static int texCat;
    private static int styleFilter;
    private static boolean scanned;
    private int listScroll, listMax, gridScroll, gridMax;
    private int lx2, rx1;

    @Override
    public void init() {
        if (!scanned && !TextureMixer.scanning()) {
            scanned = true;
            TextureMixer.scanAsync();
        }
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public boolean enter() {
        TextureMixer.buildAsync();
        return true;
    }

    @Override
    public boolean scrolled(double mx, double my, int step) {
        if (mx < lx2) listScroll = Math.max(0, Math.min(listMax, listScroll - step));
        else if (mx < rx1) gridScroll = Math.max(0, Math.min(gridMax, gridScroll - step));
        return true;
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y1) {
        List<TextureMixer.Category> cats = TextureMixer.CATEGORIES;
        texCat = Math.max(0, Math.min(texCat, cats.size() - 1));
        TextureMixer.Category cat = cats.get(texCat);
        // narrow window: no preview column, the buttons move under the list
        boolean narrow = w() < 440;
        int side = w() >= 560 ? 146 : w() >= 330 ? 120 : 104;
        lx2 = x1 + side;
        rx1 = narrow ? x2 + 1 : x2 - side;
        int listBottom = narrow ? bottom - 50 - THEME_H : bottom;

        // ---- categories ----
        Gfx.glass(g, x1, y1, lx2, listBottom, 8, Gfx.CARD, Gfx.STROKE_SOFT);
        Ui.clip(g, x1, y1 + 3, lx2, listBottom - 3);
        int y = y1 + 6 - listScroll;
        String group = "";
        for (int i = 0; i < cats.size(); i++) {
            TextureMixer.Category c = cats.get(i);
            if (!c.group().equals(group)) {
                group = c.group();
                Gfx.smallBold(g, group.toUpperCase(Locale.ROOT), x1 + 8, y + 3, Gfx.ACCENT);
                y += 13;
            }
            boolean sel = i == texCat;
            boolean hover = Ui.over(x1 + 4, y, lx2 - 4, y + 20);
            if (sel || hover) Gfx.round(g, x1 + 4, y, lx2 - 4, y + 20, 5, sel ? Gfx.ACCENT_BG : Gfx.CARD_HOVER);
            if (sel) Gfx.outline(g, x1 + 4, y, lx2 - 4, y + 20, 5, Gfx.alpha(Gfx.ACCENT, 0.6f));
            g.item(c.stack(), x1 + 7, y + 2);
            String s = TextureMixer.selected(c);
            String badge = s.equals("vanilla") ? "" : s.startsWith("orig:") || s.startsWith("sun:") ? "Orig"
                    : s.startsWith("fx:") ? "Slyrex" : s.startsWith("tint:") || s.startsWith("grad:") ? "Color" : s.startsWith("pack:crew:") ? "Crew" : "Pack";
            int bw = badge.isEmpty() ? 0 : Gfx.smallWidth(badge) + 8;
            Gfx.text(g, Gfx.clip(c.name(), side - 38 - bw), x1 + 27, y + 6, Gfx.TEXT);
            if (!badge.isEmpty()) {
                Gfx.pill(g, lx2 - 8 - bw, y + 5, lx2 - 8, y + 15, Gfx.ACCENT_BG);
                Gfx.small(g, badge, lx2 - 4 - bw, y + 7, Gfx.ACCENT);
            }
            final int idx = i;
            Ui.hit(x1 + 4, y, lx2 - 4, y + 20, () -> {
                texCat = idx;
                gridScroll = 0;
            });
            y += 22;
        }
        listMax = Math.max(0, y + listScroll - y1 - (listBottom - y1) + 6);
        Ui.unclip(g);
        Ui.scrollbar(g, lx2 - 5, y1 + 4, listBottom - 4, listScroll, listMax);

        String sel = TextureMixer.selected(cat);
        if (narrow) {
            int hw = (side - 4) / 2;
            int by = listBottom + 6;
            Ui.button(g, x1, by, hw, 18, "Reset", TextureMixer::resetAll);
            Ui.button(g, x1 + hw + 4, by, hw, 18, "Folder", () -> Blaze3D.openPath(mc().getResourcePackDirectory()));
            by += 22;
            Ui.button(g, x1, by, hw, 18, "Rescan", TextureMixer::scanAsync);
            Ui.button(g, x1 + hw + 4, by, hw, 18, "Dupes", TextureMixer::removeDuplicatePacksAsync);
            if (Ui.over(x1 + hw + 4, by, x1 + side, by + 18)) Ui.tooltip("Remove duplicate packs");
            themeButtons(g, x1, by + 22, side);
            renderGrid(g, y1, cat, sel, true);
            return bottom;
        }

        // ---- preview and actions ----
        int rx2 = x2;
        Gfx.glass(g, rx1, y1, rx2, y1 + 90, 8, 0x50000000, Gfx.STROKE_SOFT);
        TextureMixer.Preview pv = TextureMixer.preview(cat, sel);
        if (Preview3D.draw(g, cat, sel, (rx1 + rx2) / 2, y1 + 36, 58)) {
            // drawn the way it looks in the game
        } else if (pv != null) {
            drawPreview(g, pv, (rx1 + rx2) / 2, y1 + 40, rx2 - rx1 - 16, 64);
        } else {
            Gfx.item(g, cat.stack(), (rx1 + rx2) / 2 - 24, y1 + 16, 48);
        }
        Gfx.textCentered(g, Gfx.clip(styleName(cat, sel), rx2 - rx1 - 10), (rx1 + rx2) / 2, y1 + 76, Gfx.TEXT);
        int by = y1 + 96;
        String applyLabel = TextureMixer.building() ? "Applying …" : TextureMixer.pending() ? "Apply changes ⏎" : "Applied · rebuild";
        Ui.primary(g, rx1, by, rx2 - rx1, 20, applyLabel, TextureMixer::buildAsync);
        if (TextureMixer.pending() && !TextureMixer.building()) Gfx.circle(g, rx2 - 6, by + 4, 3, Gfx.GOLD);
        by += 24;
        int hw = (rx2 - rx1 - 4) / 2;
        Ui.button(g, rx1, by, hw, 18, "Reset all", TextureMixer::resetAll);
        Ui.button(g, rx1 + hw + 4, by, hw, 18, "Folder", () -> Blaze3D.openPath(mc().getResourcePackDirectory()));
        by += 22;
        Ui.button(g, rx1, by, hw, 18, "Rescan", TextureMixer::scanAsync);
        Ui.button(g, rx1 + hw + 4, by, hw, 18, "Remove dupes", TextureMixer::removeDuplicatePacksAsync);
        by += 26;
        Gfx.smallBold(g, "FROSCH SETS", rx1 + 2, by, Gfx.ACCENT);
        by += 11;
        themeButtons(g, rx1, by, rx2 - rx1);
        by += THEME_H + 6;
        g.enableScissor(rx1, by, rx2, bottom);
        by = Gfx.wrap(g, TextureMixer.status(), rx1 + 2, by, rx2 - rx1 - 4, Gfx.ACCENT);
        Gfx.wrap(g, "Pick a style for each item. Originals are drawn by the Frosch Mod itself, Crew packs come from Slyrex & friends. Changes are applied with Apply or when you close the menu.",
                rx1 + 2, by + 4, rx2 - rx1 - 4, Gfx.DIM);
        g.disableScissor();

        renderGrid(g, y1, cat, sel, false);
        return bottom;
    }

    /** Height of one set button; the buttons sit two per row. */
    private static final int SET_H = 22;
    /** Height of all set buttons together. */
    private static final int THEME_H = ((Art.THEMES.size() + 1) / 2) * (SET_H + 4) - 4;

    /** One button per Frosch set, with the set's totem as picture; a click gives every item the set's style. */
    private void themeButtons(GuiGraphicsExtractor g, int x, int y, int w) {
        int n = Art.THEMES.size();
        int bw = (w - 4) / 2;
        for (int i = 0; i < n; i++) {
            Art.Theme th = Art.THEMES.get(i);
            int bx = x + (i % 2) * (bw + 4), by = y + (i / 2) * (SET_H + 4);
            boolean on = TextureMixer.themeActive(th.id());
            boolean hover = Ui.over(bx, by, bx + bw, by + SET_H);
            int col = 0xFF000000 | th.color();
            Gfx.round(g, bx, by, bx + bw, by + SET_H, 6, on ? Gfx.alpha(col, 0.25f) : hover ? 0x4CFFFFFF : 0x2CFFFFFF);
            Gfx.outline(g, bx, by, bx + bw, by + SET_H, 6, on || hover ? Gfx.alpha(col, 0.9f) : Gfx.STROKE_SOFT);
            TextureMixer.Preview icon = themeIcon(th);
            if (icon != null) drawPreview(g, icon, bx + 12, by + SET_H / 2, 16, 16);
            else Gfx.circle(g, bx + 12, by + SET_H / 2, 4, col);
            String name = Gfx.clipSmall(th.name(), bw - 25);
            Gfx.small(g, name, bx + 22, by + SET_H / 2 - 3, on ? col : Gfx.TEXT);
            if (hover) Ui.tooltip(th.name() + " set: " + th.about() + ". Click to give every item this style.");
            Ui.hitFront(bx, by, bx + bw, by + SET_H, () -> TextureMixer.applyTheme(th.id()));
        }
    }

    /** The set's totem, as its picture on the button. */
    private static TextureMixer.Preview themeIcon(Art.Theme th) {
        for (Art.Design d : Art.inTheme(th.id())) {
            if (!d.category().equals("totem")) continue;
            for (TextureMixer.Category c : TextureMixer.CATEGORIES) {
                if (c.id().equals("totem")) return TextureMixer.preview(c, "orig:" + d.id());
            }
        }
        return null;
    }

    /** Draws a preview centered in a box, keeping its shape; enlarged by whole steps so pixels stay sharp. */
    private static void drawPreview(GuiGraphicsExtractor g, TextureMixer.Preview p, int cx, int cy, int maxW, int maxH) {
        float s = Math.min(maxW / (float) p.w(), maxH / (float) p.h());
        if (s >= 1) s = (float) Math.floor(s);
        int dw = Math.max(1, Math.round(p.w() * s)), dh = Math.max(1, Math.round(p.h() * s));
        g.blit(RenderPipelines.GUI_TEXTURED, p.id(), cx - dw / 2, cy - dh / 2, 0, p.v(), dw, dh, p.w(), p.h(), p.w(), p.texH());
    }

    /** Header, filter and the style tiles between the list and the preview column. */
    private void renderGrid(GuiGraphicsExtractor g, int y1, TextureMixer.Category cat, String sel, boolean narrow) {
        int mx1 = lx2 + 10, mx2 = narrow ? x2 - 6 : rx1 - 10;
        List<TextureMixer.Style> all = TextureMixer.styles(cat);
        if (narrow) {
            String applyLabel = TextureMixer.building() ? "…" : TextureMixer.pending() ? "Apply ⏎" : "Applied";
            int aw = Gfx.width(applyLabel) + 18;
            Ui.primary(g, x2 - aw, y1, aw, 17, applyLabel, TextureMixer::buildAsync);
            if (TextureMixer.pending() && !TextureMixer.building()) Gfx.circle(g, x2 - 5, y1 + 4, 3, Gfx.GOLD);
            if (Ui.over(x2 - aw, y1, x2, y1 + 17)) Ui.tooltip("Applies your picks. Also happens when you close the menu.");
            Gfx.big(g, Gfx.clip(cat.name(), (int) ((x2 - aw - 6 - mx1) / 1.2f)), mx1, y1 + 3, 1.2f, Gfx.TEXT);
            String label = "Show: " + FILTERS[styleFilter] + " ›";
            Ui.chip(g, mx1, y1 + 20, label, styleFilter != 0, () -> {
                styleFilter = (styleFilter + 1) % FILTERS.length;
                gridScroll = 0;
            });
            int cx = mx1 + Gfx.width(label) + 22;
            Gfx.small(g, Gfx.clipSmall(TextureMixer.status(), x2 - cx), cx, y1 + 25, Gfx.ACCENT);
        } else {
            Gfx.big(g, Gfx.clip(cat.name(), (mx2 - mx1) - 60), mx1, y1 + 2, 1.35f, Gfx.TEXT);
        }
        List<TextureMixer.Style> styles = new ArrayList<>();
        for (TextureMixer.Style st : all) {
            boolean keep = switch (styleFilter) {
                case 1 -> st.badge().equals("Original");
                case 2 -> st.badge().equals("Slyrex");
                case 3 -> st.badge().equals("Color");
                case 4 -> st.badge().equals("Crew");
                case 5 -> st.badge().equals("Your pack") || st.badge().equals("Starter");
                default -> true;
            };
            if (keep || st.id().equals("vanilla")) styles.add(st);
        }
        if (!narrow) {
            String count = all.size() + " styles";
            Gfx.small(g, count, mx2 - Gfx.smallWidth(count), y1 + 6, Gfx.MUTED);
            int need = -5;
            for (String f : FILTERS) need += Gfx.width(f) + 21;
            if (need <= mx2 - mx1) {
                int fx = mx1;
                for (int i = 0; i < FILTERS.length; i++) {
                    final int idx = i;
                    fx = Ui.chip(g, fx, y1 + 17, FILTERS[i], styleFilter == i, () -> {
                        styleFilter = idx;
                        gridScroll = 0;
                    });
                }
            } else {
                // not enough room for every filter: one chip that steps through them
                Ui.chip(g, mx1, y1 + 17, "Show: " + FILTERS[styleFilter] + " ›", styleFilter != 0, () -> {
                    styleFilter = (styleFilter + 1) % FILTERS.length;
                    gridScroll = 0;
                });
            }
        }
        int gy1 = y1 + 38;
        Ui.clip(g, mx1 - 2, gy1, mx2 + 2, bottom);
        int cols = Math.max(2, (mx2 - mx1 + 6) / 62);
        int tw = (mx2 - mx1 - 6 * (cols - 1)) / cols;
        int th = 70;
        int gy = gy1 + 2 - gridScroll;
        for (int i = 0; i < styles.size(); i++) {
            TextureMixer.Style st = styles.get(i);
            int tx = mx1 + (i % cols) * (tw + 6);
            int ty = gy + (i / cols) * (th + 6);
            if (ty > bottom || ty + th < gy1) continue;
            boolean isSel = st.id().equals(sel);
            boolean hover = Ui.over(tx, ty, tx + tw, ty + th);
            float a = Gfx.anim("style:" + i, hover ? 1f : 0f, 18f);
            Gfx.round(g, tx, ty, tx + tw, ty + th, 7, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
            Gfx.outline(g, tx, ty, tx + tw, ty + th, 7, isSel ? Gfx.ACCENT : Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.STROKE, a));
            badge(g, st.badge(), tx + 4, ty + 4);
            TextureMixer.Preview p = TextureMixer.preview(cat, st.id());
            if (Preview3D.draw(g, cat, st.id(), tx + tw / 2, ty + 31, 36)) {
                // drawn the way it looks in the game
            } else if (p != null) {
                drawPreview(g, p, tx + tw / 2, ty + 32, Math.min(tw - 8, 48), 32);
            } else {
                g.item(cat.stack(), tx + tw / 2 - 8, ty + 24);
            }
            Gfx.small(g, Gfx.clipSmall(st.name(), tw - 10), tx + 5, ty + th - 11, Gfx.TEXT);
            if (isSel) {
                Gfx.circle(g, tx + tw - 9, ty + 9, 5, Gfx.ACCENT);
                Gfx.small(g, "✓", tx + tw - 11, ty + 6, Gfx.ON_ACCENT);
            }
            Ui.hit(tx, ty, tx + tw, ty + th, () -> TextureMixer.select(cat, st.id()));
        }
        int rows = (styles.size() + cols - 1) / cols;
        gridMax = Math.max(0, rows * (th + 6) + 4 - (bottom - gy1));
        gridScroll = Math.min(gridScroll, gridMax);
        Ui.unclip(g);
        Ui.scrollbar(g, mx2 + 4, gy1, bottom, gridScroll, gridMax);
    }

    private static void badge(GuiGraphicsExtractor g, String badge, int x, int y) {
        int bw = Gfx.smallWidth(badge) + 8;
        int bg, fg;
        switch (badge) {
            case "Minecraft" -> {
                bg = 0x40FFFFFF;
                fg = Gfx.MUTED;
            }
            case "Original" -> {
                bg = Gfx.ACCENT_BG;
                fg = Gfx.ACCENT;
            }
            case "Color" -> {
                bg = 0x40FF8FB1;
                fg = 0xFFFFC9D9;
            }
            case "Slyrex" -> {
                bg = 0x50B57FFF;
                fg = 0xFFE4D1FF;
            }
            case "Crew" -> {
                bg = 0x40FF7A45;
                fg = 0xFFFFC2A8;
            }
            case "Starter" -> {
                bg = 0x407DD3FC;
                fg = 0xFFBAE6FD;
            }
            default -> {
                bg = 0x40FFD166;
                fg = Gfx.GOLD;
            }
        }
        Gfx.pill(g, x, y, x + bw, y + 9, bg);
        Gfx.small(g, badge, x + 4, y + 2, fg);
    }

    private static String styleName(TextureMixer.Category cat, String id) {
        for (TextureMixer.Style s : TextureMixer.styles(cat)) if (s.id().equals(id)) return s.name();
        return "Vanilla";
    }
}
