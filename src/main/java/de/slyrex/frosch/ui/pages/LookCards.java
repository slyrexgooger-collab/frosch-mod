package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Look;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.feature.Looks;
import de.slyrex.frosch.feature.MyLooks;
import de.slyrex.frosch.feature.MyLooks.Part;
import de.slyrex.frosch.feature.PaintedSky;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.SortGrid;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** The looks as cards. A click uses one; while they are edited, they can be sorted, changed and deleted. */
final class LookCards {
    /** The heading is drawn by the page. */
    static final int HEAD = 17;
    private static final int H = 80, PICTURE = 46, GAP = HomeGrid.GAP;
    private static final Slot[] SHOWN = {Slot.WINGS, Slot.HAT, Slot.FACE, Slot.BUDDY, Slot.AURA};
    private final SortGrid<Look> grid = new SortGrid<>();

    /** With its heading. */
    static int height(int cols, boolean editing) {
        int n = FroschConfig.get().looks.size() + (editing ? 0 : 1);
        return HEAD + Math.max(1, (n + cols - 1) / cols) * (H + GAP) - GAP;
    }

    /** editor opens a look to change it. */
    void draw(int x, int y, int w, int cols, boolean editing, Consumer<Look> editor) {
        List<Look> list = FroschConfig.get().looks;
        grid.begin(list.size() + (editing ? 0 : 1), x, y, w, cols, H, GAP);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < list.size(); i++) {
                Look l = list.get(i);
                if (grid.held(l) != (pass == 1)) continue;
                float[] at = grid.at(l, i, "look" + System.identityHashCode(l));
                if (!Ui.visible((int) at[1], (int) at[1] + H)) continue;
                if (editing) {
                    Gfx.push();
                    if (pass == 1) {
                        Gfx.zoom(1.04f, at[0] + grid.width() / 2, at[1] + H / 2f);
                        grid.lift(at[0], at[1], 8);
                    }
                    grid.drag(list, l, at[0], at[1]);
                    card(l, at[0], at[1], grid.width(), true);
                    Gfx.pop();
                    Ui.iconButton(at[0] + grid.width() - 39, at[1] + H - 25, 18, Icon.PENCIL, "Change this look", () -> editor.accept(l));
                    Ui.deleteButton(at[0] + grid.width() - 21, at[1] + H - 25, l, "Delete this look", () -> {
                        FroschConfig.get().looks.remove(l);
                        FroschConfig.save();
                    });
                } else {
                    card(l, at[0], at[1], grid.width(), false);
                    Ui.hit(at[0], at[1], at[0] + grid.width(), at[1] + H, () -> MyLooks.use(l));
                    Ui.hitRight(at[0], at[1], at[0] + grid.width(), at[1] + H, () -> editor.accept(l));
                }
            }
        }
        if (!editing) {
            float[] at = grid.at(null, list.size(), "newLook");
            if (Ui.visible((int) at[1], (int) at[1] + H)) add(at[0], at[1], grid.width(), editor);
        }
    }

    /** The last card saves everything the player has right now. */
    private void add(float x, float y, float w, Consumer<Look> editor) {
        long id = Anim.id("addLook");
        float a = Ui.surface(id, x, y, x + w, y + H, 8, false), grow = Anim.spring(id + 5, a > 0.5f ? 1.25f : 1, 420, 14), cx = x + w / 2;
        Gfx.circle(cx, y + 28, 11 * grow, Gfx.lerpColor(Gfx.WELL, Gfx.ACCENT_BG, a));
        Icon.PLUS.draw(cx, y + 28, 12 * grow, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
        Gfx.boldCentered(Gfx.clipBold("Save my look", w - 10), cx, y + 47, Gfx.TEXT);
        Gfx.smallCentered(Gfx.clipSmall("Everything you have now", w - 10), cx, y + 60, Gfx.MUTED);
        Ui.tip(x, y, x + w, y + H, "Saves your packs, textures, cape, cosmetics, colors and crosshair. Later one click brings all of it back.");
        Ui.hit(x, y, x + w, y + H, () -> editor.accept(MyLooks.create()));
    }

    private void card(Look l, float x, float y, float w, boolean editing) {
        boolean active = MyLooks.active(l), loading = MyLooks.loading(l);
        long id = Anim.id("lookCard" + System.identityHashCode(l));
        float a = Ui.surface(id, x, y, x + w, y + H, 8, active), lift = Anim.spring(id + 5, a > 0.5f ? 1 : 0, 300, 14);
        picture(l, x + 4, y + 4, w - 8, PICTURE, lift, a);
        float room = w - 16 - (editing ? 40 : 0), ty = y + PICTURE + 10;
        Gfx.bold(Gfx.clipBold(l.name.isBlank() ? "Look" : l.name, room), x + 8, ty, Gfx.TEXT);
        ty += 11.5f;
        if (loading) {
            Ui.spinner(x + 12, ty + 3, 3);
            Gfx.small(Gfx.clipSmall("Installing packs", room - 12), x + 20, ty, Gfx.ACCENT);
        } else if (active) {
            Icon.CHECK.draw(x + 12, ty + 3, 8, Gfx.ACCENT);
            Gfx.small("In use", x + 19, ty, Gfx.ACCENT);
        } else Gfx.small(Gfx.clipSmall(editing ? "Drag to sort" : "Use this look", room), x + 8, ty, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        if (editing) return;
        StringBuilder tip = new StringBuilder();
        for (Part p : Part.values()) if (MyLooks.has(l, p)) tip.append(tip.isEmpty() ? "" : "\n").append(p.title).append(": ").append(MyLooks.about(l, p));
        Ui.tip(x, y, x + w, y + H, tip.toString());
    }

    /** Sky, cape, cosmetics and packs of a look in one small picture. */
    void picture(Look l, float x, float y, float w, float h, float lift, float hover) {
        int theme = 0xFF000000 | MyLooks.number(l, "accent", FroschConfig.get().accent);
        int preset = MyLooks.number(l, "skyPreset", 0);
        Looks.Tint tint = MyLooks.yes(l, "skyEnabled") ? Looks.tint(preset, MyLooks.number(l, "skyColor", 0), 100) : null;
        int sky = tint != null ? 0xFF000000 | tint.sky() : Gfx.lerpColor(0xFF10201C, theme, 0.22f);
        if (tint != null && PaintedSky.of(preset) != null) {
            LooksPage.picture(preset, x, y, w, h, hover);
            Gfx.fill(x, y, x + w, y + h, 0x30000000, 0x70000000);
        } else Gfx.round(x, y, x + w, y + h, 6, 6, Gfx.lerpColor(sky, 0xFF000000, 0.55f), Gfx.lerpColor(sky, 0xFF000000, 0.15f));
        Ui.clip(x, y, x + w, y + h);
        Gfx.glow(x + w * 0.3f, y + h, w * 0.5f, h * 0.9f, Gfx.alpha(theme, 0.28f + 0.14f * hover));
        Outfit o = MyLooks.outfit(l);
        List<Thing> things = new ArrayList<>();
        if (o != null) for (Slot s : SHOWN) if (o.thing(s) != null && things.size() < 3) things.add(o.thing(s));
        List<String> packs = l.packs == null ? List.of() : l.packs;
        float left = x + 6;
        if (o != null && !o.cape().isEmpty()) {
            float ch = h - 9, cw = ch * Cape.W / Cape.H;
            Identifier tex = Cape.texture(o.cape(), hover > 0.5f);
            Gfx.push();
            Gfx.turn(3 * lift * (float) Math.sin(Anim.time() * 5), left + cw / 2, y + 4);
            Gfx.shadow(left, y + 5, left + cw, y + 4 + ch, 2, 5, 0x70000000);
            if (tex != null) Gfx.image(tex, left, y + 4, cw, ch, 8, 8, Cape.W, Cape.H, 512, 256, 0xFFFFFFFF);
            Gfx.pop();
            left += cw + 3;
        }
        for (Thing t : things) {
            if (left + 26 > x + w) break;
            HomeWidgets.model(t, o.style(t.slot())).draw(left + 15, y + h / 2 + (t.slot() == Slot.HAT ? 3 : 0), 34 + 3 * lift, hover);
            left += 29;
        }
        if (left < x + 8) {
            float size = 24 + 4 * lift;
            Gfx.item(MyLooks.icon(l), x + 23 - size / 2, y + h / 2 - size / 2, size);
        }
        packs(packs, x + w - 5, y + h - 5, hover);
        Ui.unclip();
    }

    /** The pictures of the packs, one half over the other; under the mouse they spread out. */
    private static void packs(List<String> packs, float right, float bottom, float hover) {
        int n = Math.min(4, packs.size());
        float step = 8 + 4 * hover, size = 14;
        if (packs.size() > n) {
            String more = "+" + (packs.size() - n);
            Gfx.smallBold(more, right - Gfx.smallBoldWidth(more), bottom - 10, 0xE0FFFFFF);
            right -= Gfx.smallBoldWidth(more) + 3;
        }
        for (int i = 0; i < n; i++) {
            float px = right - size - (n - 1 - i) * step, py = bottom - size;
            pack(packs.get(packs.size() - 1 - i), px, py, size);
        }
    }

    /** The picture of one pack. */
    static void pack(String entry, float x, float y, float size) {
        StarterPacks.Pack p = MyLooks.starter(entry);
        Identifier icon = p == null ? null : StarterPacks.icon(p);
        Gfx.round(x - 1, y - 1, x + size + 1, y + size + 1, size / 4, 0xFF0C1614);
        if (icon != null) Gfx.image(icon, x, y, size, size, 0, 0, 1, 1, 1, 1, 0xFFFFFFFF);
        else if (p != null) Gfx.item(PacksPage.stack(p), x + 1, y + 1, size - 2);
        else Icon.IMAGE.draw(x + size / 2, y + size / 2, size - 4, Gfx.MUTED);
    }
}
