package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.feature.MapArt;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Turns a picture into a plan for a flat map art. The player places the blocks. */
public class MapArtPage extends Page {
    private static final int SECTION = 16;
    private static int block;
    private static boolean dither = true;
    private static String file = "";
    /** The part of the plan that is shown big. */
    private static int column, row;
    private final Map<Object, ItemStack> stacks = new HashMap<>();
    private List<String> images = List.of();
    private long looked;

    private void pick(String image) {
        file = image;
        MapArt.build(file, block, dither);
    }

    @Override
    public int render(int y) {
        long now = System.currentTimeMillis();
        if (now - looked > 1500) {
            looked = now;
            images = MapArt.images();
        }
        if (images.isEmpty()) return drop(y);
        Ui.button(x2 - 66, y, 66, 18, Icon.FOLDER, "Folder", () -> Util.getPlatform().openPath(MapArt.DIR));
        int x = x1;
        for (String img : images) {
            String label = Gfx.clip(img, 120);
            if (x + Gfx.width(label) + 16 > x2 - 72 && x > x1) {
                x = x1;
                y += 20;
            }
            x = Ui.chip(x, y + 1, label, img.equals(file), () -> pick(img));
        }
        y += 24;
        int half = half(), rx = x1 + half + 8;
        Ui.choice(x1, y, half, "Blocks", new String[]{"Carpet", "Wool", "Concrete"}, block, v -> {
            block = v;
            if (!file.isEmpty()) pick(file);
        });
        y = Ui.toggle(rx, y, half, "Mix colors", "Mixes two blocks where one color does not fit well. Turn it off for logos and pixel art.", dither, v -> {
            dither = v;
            if (!file.isEmpty()) pick(file);
        });
        if (!MapArt.status.isEmpty()) {
            Gfx.text(Gfx.clip(MapArt.status, w()), x1 + 2, y + 2, Gfx.GOLD);
            y += 14;
        }
        if (file.isEmpty()) return drop(y + 2);
        if (!MapArt.hasPreview) return y;
        return needs(plan(y + 2));
    }

    /** A big field for the first picture. */
    private int drop(int y) {
        int h = Math.max(92, Math.min(170, bottom - y - 6)), cy = y + h / 2;
        float a = Ui.surface(Anim.id("mapDrop"), x1, y, x2, y + h, 10, false), cx = (x1 + x2) / 2f, move = Anim.time() * 6 % 10;
        int color = Gfx.lerpColor(0x38FFFFFF, Gfx.ACCENT, a);
        for (float x = x1 + 12 + move; x < x2 - 14; x += 10) {
            Gfx.fill(x, y + 7, Math.min(x2 - 12, x + 5), y + 7.8f, color);
            Gfx.fill(x1 + x2 - x - 5, y + h - 7.8f, x1 + x2 - x, y + h - 7, color);
        }
        for (float v = y + 12 + move; v < y + h - 14; v += 10) {
            Gfx.fill(x2 - 7.8f, v, x2 - 7, Math.min(y + h - 12, v + 5), color);
            Gfx.fill(x1 + 7, 2 * y + h - v - 5, x1 + 7.8f, 2 * y + h - v, color);
        }
        Icon.IMAGE.draw(cx, cy - 23 - 2 * (float) Math.sin(Anim.time() * 2.4f), 22, Gfx.ACCENT);
        Gfx.boldCentered("Drop a picture onto this window", cx, cy - 6, Gfx.TEXT);
        Gfx.smallCentered("A png or jpg becomes a plan for a flat map art", cx, cy + 6, Gfx.MUTED);
        Ui.button(Math.round(cx) - 46, cy + 20, 92, 18, Icon.FOLDER, "Open folder", () -> Util.getPlatform().openPath(MapArt.DIR));
        return y + h;
    }

    /** The whole picture on the left, 16 x 16 blocks of it on the right. */
    private int plan(int y) {
        int size = MapArt.SIZE, parts = size / SECTION;
        Gfx.round(x1, y, x1 + size + 8, y + size + 8, 8, Gfx.WELL);
        int px = x1 + 4, py = y + 4;
        Gfx.image(MapArt.PREVIEW, px, py, size, size, 0, 0, size, size, size, size, 0xFFFFFFFF);
        float sx = px + Anim.to("mapColumn", column, 20) * SECTION, sy = py + Anim.to("mapRow", row, 20) * SECTION;
        Gfx.outline(sx - 1, sy - 1, sx + SECTION + 1, sy + SECTION + 1, 2, 1.5f, Gfx.ACCENT);
        Ui.hitDrag(px, py, px + size, py + size, (mx, my) -> {
            column = Math.max(0, Math.min(parts - 1, (int) (mx - px) / SECTION));
            row = Math.max(0, Math.min(parts - 1, (int) (my - py) / SECTION));
        });

        int bx = x1 + size + 18, room = x2 - bx, cell = Math.max(4, Math.min(8, Math.min(room, size) / SECTION));
        Gfx.round(bx, y, bx + cell * SECTION + 8, y + cell * SECTION + 8, 8, Gfx.WELL);
        MapArt.Need under = null;
        int ux = 0, uy = 0;
        for (int r = 0; r < SECTION; r++) {
            for (int c = 0; c < SECTION; c++) {
                int mx = column * SECTION + c, my = row * SECTION + r;
                MapArt.Need n = MapArt.at(mx, my);
                if (n == null) continue;
                float cx = bx + 4 + c * cell, cy = y + 4 + r * cell;
                Gfx.fill(cx, cy, cx + cell - 0.4f, cy + cell - 0.4f, 0xFF000000 | n.color());
                if (!Ui.over(cx, cy, cx + cell, cy + cell)) continue;
                under = n;
                ux = mx;
                uy = my;
                Gfx.outline(cx - 0.5f, cy - 0.5f, cx + cell, cy + cell, 1, 1, 0xFFFFFFFF);
            }
        }
        if (under != null) Ui.tooltip(stack(under).getHoverName().getString() + "\nblock " + (ux + 1) + " from the left, " + (uy + 1) + " from the top");
        int tx = bx + cell * SECTION + 18;
        if (x2 - tx > 70) {
            Gfx.bold("Part " + (column + 1) + ", " + (row + 1), tx, y + 4, Gfx.TEXT);
            Gfx.wrapSmall("Click on the picture to see 16 × 16 blocks of it. Point at a block to read its name.", tx, y + 17, x2 - tx, Gfx.MUTED);
        }
        return y + size + 14;
    }

    private ItemStack stack(MapArt.Need n) {
        return stacks.computeIfAbsent(n.item(), k -> Icons.of(n.item()));
    }

    private int needs(int y) {
        y = Ui.section(x1, y, w(), "Blocks you need");
        int cols = w() >= 440 ? 3 : 2, gap = 6;
        float cw = (w() - gap * (cols - 1)) / (float) cols;
        for (int i = 0; i < MapArt.NEEDS.size(); i++) {
            MapArt.Need n = MapArt.NEEDS.get(i);
            float x = x1 + i % cols * (cw + gap);
            int ty = y + i / cols * 24;
            if (!Ui.visible(ty, ty + 20)) continue;
            Ui.card(x, ty, x + cw, ty + 20);
            Gfx.item(stack(n), x + 3, ty + 2, 16);
            int stacksOf = n.count() / 64, rest = n.count() % 64;
            String count = stacksOf == 0 ? String.valueOf(rest) : stacksOf + " × 64" + (rest == 0 ? "" : " + " + rest);
            Gfx.text(Gfx.clip(stack(n).getHoverName().getString(), cw - 34 - Gfx.smallWidth(count)), x + 23, ty + 6, Gfx.TEXT);
            Gfx.smallRight(count, x + cw - 7, ty + 7, Gfx.MUTED);
        }
        return y + (MapArt.NEEDS.size() + cols - 1) / cols * 24;
    }

    @Override
    public boolean files(List<Path> files) {
        for (Path f : files) {
            String name = MapArt.add(f);
            if (name == null) Ui.note("Only png and jpg pictures work");
            else pick(name);
        }
        looked = 0;
        return true;
    }
}
