package de.slyrex.frosch.ui;

import de.slyrex.frosch.cosmetic.Brush;
import de.slyrex.frosch.cosmetic.Ink;
import de.slyrex.frosch.cosmetic.Print;
import de.slyrex.frosch.cosmetic.Tag;
import de.slyrex.frosch.cosmetic.TagArt;
import net.minecraft.network.chat.Component;

/** Nametags as flat pictures for the tiles of the menu. */
public final class TagView {
    private static final Brush BRUSH = new Brush();
    private static final Print PRINT = new Print();

    private TagView() {
    }

    /**
     * A name with its look around a point.
     *
     * @param wide how much room there is
     * @param most the biggest size of one dot of the letters
     */
    public static void draw(Tag look, String name, float cx, float cy, float wide, float most, float t) {
        Component text = look.write(Component.literal(name), name, t);
        float w = Gfx.vanillaWidth(text, 8), dot = Math.min(most, wide / (w + 2 * TagArt.plate(look.plate()).side() + 4));
        TagArt.paint(BRUSH.clear().bright(true), look, w, t);
        PRINT.take(BRUSH, 0, 0, 0, 0, 0);
        Gfx.picture(Ink.SHEET);
        for (int i = 0, k = 0; i < PRINT.count; i++, k += 4) Gfx.corner(cx + PRINT.at[k] * dot, cy + PRINT.at[k + 1] * dot, PRINT.at[k + 2], PRINT.at[k + 3], PRINT.color[i]);
        Gfx.picture(null);
        Gfx.vanilla(text, cx - w / 2 * dot, cy - 3.5f * dot, 8 * dot, 0xFFFFFFFF);
    }

    /** One of the small pictures around a point. */
    public static void picture(TagArt.Picture p, float cx, float cy, float px) {
        BuddyView.pixels(p.rows(), cx - p.rows()[0].length() * px / 2, cy - p.rows().length * px / 2, px, p.colors());
    }
}
