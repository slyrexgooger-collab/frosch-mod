package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** The figure of the player in front of its scene, with everything it wears. */
final class HomeMe {
    /** One texture is enough, there is only one start page at a time. */
    private static final HomeScenes PICTURE = new HomeScenes("me");
    /** After so many seconds the figure looks at the player again. */
    private static final float BACK = 5;
    private final long opened = Anim.now();

    HomeMe() {
        // whoever opens the start page is looked at, no matter how the figure was turned before
        Portrait.face(HomePose.mine().side);
    }

    void draw(FroschScreen s, int x1, int y1, int x2, int y2) {
        int w = x2 - x1, h = y2 - y1;
        boolean wide = w >= 300, tall = h >= 180;
        float px = tall ? wide ? x1 + w * 0.56f : x1 + w / 2f + 14 : wide ? x2 - Math.min(84, w * 0.2f) : (x1 + x2) / 2f, py = y2 - (tall ? 36 : h * 0.13f);
        PICTURE.draw(HomeScenes.mine(), x1, y1, x2, y2, 12, px, py, 2, tall ? HomeScenes.CORNER : wide ? HomeScenes.LEFT : HomeScenes.NONE);
        Outfit worn = Outfit.mine();
        float side = (py - y1) * 0.9f;
        Portrait.turnable(new Portrait.Box(Math.max(x1, px - h * 0.3f), y1, Math.min(x2, px + h * 0.3f), y2));
        figure(px, py, py - y1, worn, new Portrait.Box(Math.max(x1 + 1, px - side), y1 + 1, Math.min(x2 - 1, px + side), y2 - 1));

        if (tall) {
            if (wide) Gfx.text(true, 16, Gfx.clip(cape(), w - 60, true, 16), x1 + 14, y1 + 12, 0xFFFFFFFF);
            int top = wide ? 38 : 12, n = Slot.values().length;
            float step = Math.min(28, (h - top - 8) / (float) n);
            worn(s, worn, x1 + 12, y1 + top, Math.min(24, step - 2), 0, step);
            if (wide) buttons(s, x2 - 220, y2 - 28);
            else Ui.primary((int) px - 35, y2 - 27, 70, 18, "Dress up", () -> s.open(Module.COSMETICS));
        } else if (wide) {
            int x = x1 + 16, ty = y1 + (h - 92) / 2;
            Gfx.text(true, 18, Gfx.clip(cape(), w * 0.5f, true, 18), x, ty + 9, 0xFFFFFFFF);
            worn(s, worn, x, ty + 33, 24, 28, 0);
            buttons(s, x, ty + 63);
        } else {
            onPicture(x1 + 6, y2 - 24, Icon.SHIRT, "Dress up", () -> s.open(Module.COSMETICS));
            onPicture(x2 - 24, y2 - 24, Icon.REFRESH, "Something random", CosmeticsPage::random);
        }
        onPicture(x2 - 24, y1 + 6, Icon.IMAGE, "Scene and pose", () -> Ui.popup(new HomeStage(), x2 - 262, y1 + 28));
        Gfx.outline(x1, y1, x2, y2, 12, Gfx.STROKE);
    }

    private static String cape() {
        FroschConfig c = FroschConfig.get();
        return c.capeEnabled ? Cape.titleOf(c.cape) + " cape" : "No cape yet";
    }

    private static void buttons(FroschScreen s, int x, int y) {
        Ui.primary(x, y, 70, 18, "Dress up", () -> s.open(Module.COSMETICS));
        Ui.button(x + 75, y, 56, 18, "Capes", () -> s.open(Module.CAPE));
        Ui.button(x + 136, y, 72, 18, Icon.REFRESH, "Random", CosmeticsPage::random);
    }

    /** A round button that can be seen on every picture. */
    private static void onPicture(float x, float y, Icon icon, String hint, Runnable action) {
        Gfx.circle(x + 9, y + 9, 9, 0x8A081412);
        Ui.iconButton(x, y, 18, icon, 0xE0FFFFFF, hint, action);
    }

    private void figure(float px, float py, float room, Outfit worn, Portrait.Box box) {
        HomePose pose = HomePose.mine();
        Portrait.comeBack(pose.side, BACK);
        // who sits is lower by the length of the legs
        float size = Portrait.under(room * 0.97f, room * 0.87f, worn), feet = py + 1 + (pose == HomePose.SIT ? size * 0.286f : 0);
        // without animations nobody waves, but the chosen pose is still there
        float t = FroschConfig.get().uiAnimations ? (Anim.now() - opened) / 1e9f : 100;
        Portrait.pose(state -> {
            look(state, px, feet - size * 0.84f);
            pose.play(state, t);
        });
        if (!Portrait.draw(px, feet, size, 0.12f, worn, box)) Frog.draw(px - 24, py - 39 + (float) Math.sin(Anim.time() * 1.6f), 4);
    }

    /** The head follows the mouse a little, as long as the figure looks to the front. */
    private static void look(AvatarRenderState s, float x, float y) {
        float front = Anim.clamp(-2 * (float) Math.cos(Math.toRadians(s.bodyRot)) - 0.6f);
        s.yRot = Anim.to("homeLookX", front * Math.max(-30, Math.min(30, (x - Ui.mouseX) * 0.16f)), 8);
        s.xRot = Anim.to("homeLookY", front * Math.max(-14, Math.min(20, (Ui.mouseY - y) * 0.14f)), 8);
    }

    /** Everything the player wears as small pictures; a click opens its list. right and down are the steps to the next one. */
    static void worn(FroschScreen s, Outfit worn, float x, float y, float size, float right, float down) {
        for (Slot slot : Slot.values()) {
            Thing t = worn.thing(slot);
            long id = Anim.id("homeSlot", slot.ordinal() * 8);
            float a = Anim.on(id, Ui.over(x, y, x + size, y + size)), grow = Anim.spring(id + 1, a > 0.5f ? 1.15f : 1, 420, 15), cx = x + size / 2f, cy = y + size / 2f;
            Gfx.round(x, y, x + size, y + size, 6, Gfx.lerpColor(0x78081412, 0xA0204038, a));
            Gfx.outline(x, y, x + size, y + size, 6, Gfx.lerpColor(0x30FFFFFF, Gfx.ACCENT, a));
            if (t != null) {
                Ui.clip(x + 1, y + 1, x + size - 1, y + size - 1);
                HomeWidgets.model(t, worn.style(slot)).draw(cx, cy, (size - 2) * grow, a);
                Ui.unclip();
            } else Icon.PLUS.draw(cx, cy, 8 * grow, Gfx.lerpColor(0x80FFFFFF, Gfx.ACCENT, a));
            Ui.tip(x, y, x + size, y + size, t != null ? t.title() : CosmeticsPage.name(slot));
            Ui.hit(x, y, x + size, y + size, () -> {
                CosmeticsPage.open(slot.ordinal());
                s.open(Module.COSMETICS);
            });
            x += right;
            y += down;
        }
    }
}
