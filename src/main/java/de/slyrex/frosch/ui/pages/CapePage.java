package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Capes: the worn one on the player's own figure, and all of them to pick from. */
public class CapePage extends Page {
    private static final String[] GROUPS = {"New", "Scenes", "Frosch", "Crew", "Own"};
    private static final int OWN = 4;
    private static int group;
    private final Scroll scroll = new Scroll();
    private List<Cape.Style> own = List.of();
    private long looked;

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        int left = Math.max(104, Math.min(170, w() * 3 / 10));
        preview(y, left);
        int x = x1 + left + 10, w = x2 - x;
        int top = Ui.tabs("capes", x, y, w, GROUPS, group, i -> {
            group = i;
            scroll.top();
        });
        if (group == OWN) top = ownTools(x, top, w);
        List<Cape.Style> list = switch (group) {
            case 0 -> Cape.NEW;
            case 1 -> Cape.SCENES;
            case 2 -> Cape.FROSCH;
            case 3 -> Cape.CREW;
            default -> own();
        };
        int start = scroll.begin(x - 3, top - 3, x2 + 1, bottom), end = tiles(list, x, start + 3, w - 5);
        scroll.end(start, end);
        return bottom;
    }

    // ---------- the worn cape ----------

    private void preview(int y, int w) {
        FroschConfig c = FroschConfig.get();
        int b = bottom - 26;
        Scene.draw(x1, y, x1 + w, b, 10, 1, false);
        float cx = x1 + w / 2f, floor = b - 20, h = Math.min(b - y - 40, w * 1.35f);
        Scene.pad(cx, floor, w * 0.3f);
        Portrait.Box box = new Portrait.Box(x1, y, x1 + w, b);
        Portrait.turnable(box);
        // wings and auras would cover the cape
        Outfit worn = Outfit.mine().with(Slot.WINGS, "").with(Slot.AURA, "").with(Slot.BUDDY, "");
        if (!Portrait.draw(cx, floor + 1, Portrait.under(b - y - 28, h, worn), 0.12f, worn, box)) {
            // no world, no player: the cape alone in the wind
            Identifier tex = Cape.texture(c.cape, true);
            float ch = h * 0.74f, cw = ch * 80 / 128;
            if (tex != null) {
                Gfx.push();
                Gfx.turn(2.5f * (float) Math.sin(Anim.time() * 1.3f), cx, floor - h);
                Gfx.shadow(cx - cw / 2, floor - h + 6, cx + cw / 2, floor - h + 6 + ch, 2, 8, 0x80000000);
                picture(tex, cx - cw / 2, floor - h + 4, cw, ch);
                Gfx.pop();
            }
        } else Gfx.smallCentered("Drag to turn", cx, b - 10, 0x90FFFFFF);
        Gfx.outline(x1, y, x1 + w, b, 10, Gfx.STROKE);
        String name = Cape.titleOf(c.cape);
        if (c.capeEnabled) Ui.button(x1, bottom - 20, w, 20, "Take off " + name, () -> wear(false));
        else Ui.primary(x1, bottom - 20, w, 20, "Wear " + name, () -> wear(true));
    }

    private static void wear(boolean on) {
        FroschConfig.get().capeEnabled = on;
        FroschConfig.save();
    }

    private static void picture(Identifier tex, float x, float y, float w, float h) {
        Gfx.image(tex, x, y, w, h, 8, 8, Cape.W, Cape.H, 512, 256, 0xFFFFFFFF);
    }

    // ---------- all capes ----------

    private int tiles(List<Cape.Style> list, int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        int cols = Math.max(2, (w + 6) / 74), gap = 6, h = 96;
        float tw = (w - gap * (cols - 1)) / (float) cols, t = Anim.fresh("capeList", group, 0.35f);
        for (int i = 0; i < list.size(); i++) {
            Cape.Style style = list.get(i);
            float tx = x + i % cols * (tw + gap);
            int ty = y + i / cols * (h + gap);
            if (Ui.visible(ty, ty + h)) tile(style, tx, ty, tw, h, c.capeEnabled && c.cape.equals(style.id()), Anim.wave(t, i % cols + i / cols));
        }
        return y + (list.size() + cols - 1) / cols * (h + gap);
    }

    private void tile(Cape.Style style, float x, int y, float w, int h, boolean worn, float in) {
        long id = Anim.id("cape" + style.id());
        float a = Ui.surface(id, x, y, x + w, y + h, 8, worn), lift = Anim.spring(id + 5, a > 0.5f ? 1 : 0, 300, 14);
        Identifier tex = Cape.texture(style.id(), a > 0.5f || worn);
        float ph = 68, pw = ph * 80 / 128, cx = x + w / 2, py = y + 8;
        float old = Gfx.fade(in);
        Gfx.push();
        Gfx.zoom((1 + 0.07f * lift) * (0.7f + 0.3f * in), cx, py);
        Gfx.turn(3.5f * lift * (float) Math.sin(Anim.time() * 5), cx, py);
        Gfx.shadow(cx - pw / 2, py + 2, cx + pw / 2, py + ph, 2, 5 + 4 * lift, 0x60000000);
        float seen = Gfx.fade(Anim.to(id + 7, tex == null ? 0 : 1, 14));
        if (tex != null) picture(tex, cx - pw / 2, py, pw, ph);
        Gfx.unfade(seen);
        if (Cape.broken(style.id())) Icon.IMAGE.draw(cx, py + ph / 2, 16, Gfx.DIM);
        Gfx.pop();
        float room = w - (worn ? 18 : 8);
        Gfx.smallCentered(Gfx.clipSmall(style.title(), room), cx + (worn ? 5 : 0), y + h - 13, worn ? Gfx.ACCENT : Gfx.TEXT);
        if (worn) Icon.CHECK.draw(cx - Math.min(room, Gfx.smallWidth(style.title())) / 2 - 2, y + h - 10, 7, Gfx.ACCENT);
        Gfx.unfade(old);
        Ui.hit(x, y, x + w, y + h, () -> {
            if (worn) wear(false);
            else Cape.wear(style.id());
        });
        if (style.id().startsWith("own:")) Ui.iconButton(x + w - 19, y + 3, 16, Icon.TRASH, "Delete this picture", () -> {
            Cape.delete(style.id());
            looked = 0;
        });
    }

    // ---------- own pictures ----------

    private List<Cape.Style> own() {
        long now = System.currentTimeMillis();
        if (now - looked > 1500) {
            looked = now;
            own = Cape.own();
        }
        return own;
    }

    private int ownTools(int x, int y, int w) {
        String text = "Drop a png, jpg or gif onto this window, or put it into the folder. A gif becomes an animated cape. Only you can see your own pictures.";
        int h = Math.max(34, Gfx.wrapSmallHeight(text, w - 104) + 16);
        Ui.card(x, y, x + w, y + h);
        Icon.IMAGE.draw(x + 16, y + h / 2f, 14, Gfx.ACCENT);
        Gfx.wrapSmall(text, x + 30, y + 8, w - 104, Gfx.MUTED);
        Ui.button(x + w - 68, y + (h - 18) / 2, 60, 18, Icon.FOLDER, "Folder", () -> {
            try {
                Files.createDirectories(Cape.FOLDER);
                Util.getPlatform().openPath(Cape.FOLDER);
            } catch (IOException e) {
                Ui.note("The folder could not be opened");
            }
        });
        return y + h + 8;
    }

    @Override
    public boolean files(List<Path> files) {
        for (Path f : files) {
            String error = Cape.add(f);
            Ui.note(error == null ? "New cape" : error);
        }
        group = OWN;
        looked = 0;
        return true;
    }
}
