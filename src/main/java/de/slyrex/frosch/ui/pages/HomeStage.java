package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HomeSettings;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Ui;

import java.util.List;

/** The small window where the scene and the pose of the figure are picked. */
final class HomeStage implements Ui.Popup {
    private static final int W = 262, PAD = 10, PICTURE = 34, LINE = PICTURE + 14;
    private static final HomeScenes[] PICTURES = new HomeScenes[HomeScenes.Kind.values().length];

    @Override
    public int width() {
        return W;
    }

    @Override
    public int height() {
        return 176 + 2 * 21;
    }

    @Override
    public void draw(int x, int y) {
        HomeSettings home = FroschConfig.get().home;
        int x1 = x + PAD, w = W - 2 * PAD;
        Gfx.bold("Scene", x1, y + 9, Gfx.TEXT);
        y += 22;
        List<HomeScenes.Kind> kinds = HomeScenes.kinds();
        int columns = (kinds.size() + 1) / 2;
        float tw = (w - (columns - 1) * 6) / (float) columns;
        for (int i = 0; i < kinds.size(); i++) scene(home, i, x1 + i % columns * (tw + 6), y + i / columns * LINE, tw);
        y = Ui.toggle(x1, y + 2 * LINE, w, "Like the world around you", "Day or night, the Nether or the End, just like the place where you are", HomeScenes.WORLD.equals(home.scene),
                on -> home.scene = on ? HomeScenes.WORLD : HomeScenes.mine().id);
        Gfx.bold("Pose", x1, y + 5, Gfx.TEXT);
        y += 17;
        int cx = x1;
        for (HomePose p : HomePose.values()) {
            // the longest name goes into the second row
            if (p == HomePose.SNEAK) {
                cx = x1;
                y += 21;
            }
            cx = Ui.chip(cx, y, p.title, HomePose.mine() == p, () -> {
                home.pose = p.id;
                Portrait.face(p.side);
                FroschConfig.save();
            });
        }
    }

    private static void scene(HomeSettings home, int i, float x, float y, float w) {
        HomeScenes.Kind kind = HomeScenes.Kind.values()[i];
        if (PICTURES[i] == null) PICTURES[i] = new HomeScenes("small_" + kind.id);
        boolean on = kind.id.equals(home.scene);
        float a = Anim.on(Anim.id("homeScene", i), Ui.over(x, y, x + w, y + LINE - 2));
        PICTURES[i].draw(kind, x, y, x + w, y + PICTURE, 6, x + w * 0.7f, y + PICTURE * 0.88f, 0.75f, HomeScenes.NONE);
        Gfx.outline(x, y, x + w, y + PICTURE, 6, on ? 1.4f : 1, on ? Gfx.ACCENT : Gfx.lerpColor(Gfx.STROKE, Gfx.TEXT, a));
        Gfx.smallCentered(Gfx.clipSmall(kind.title, w + 4), x + w / 2, y + PICTURE + 3, on ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Ui.hit(x, y, x + w, y + LINE - 2, () -> {
            home.scene = kind.id;
            FroschConfig.save();
        });
    }
}
