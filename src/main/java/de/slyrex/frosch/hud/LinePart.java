package de.slyrex.frosch.hud;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * A small part with one line: a picture, a name and a value, e.g. "FPS 144". The value is asked ten
 * times a second at most.
 */
public abstract class LinePart extends HudPart {
    private static final int HEIGHT = 16;
    private final String label, example;
    private String value = "";
    private int color;
    private long asked;
    private float width;

    /** label is the short name in front of the value, "" for none. The example is shown in the editor while there is no value. */
    protected LinePart(String id, String title, String about, Group group, Item icon, String label, String example, float homeX, float homeY, int dx, int dy) {
        super(id, title, about, group, icon, homeX, homeY, dx, dy);
        this.label = label;
        this.example = example;
    }

    /** What it shows, or "" when there is nothing to show right now. There is always a player and a world. */
    protected abstract String value(Minecraft mc);

    /** Color of the value; 0 = the normal one. */
    protected int color(Minecraft mc) {
        return 0;
    }

    /** The picture in front of the line; it may change, e.g. with what the player holds. */
    protected ItemStack picture() {
        return icon();
    }

    private String shown(boolean sample) {
        long now = Anim.millis();
        if (now - asked >= 100 || now < asked) {
            asked = now;
            Minecraft mc = Minecraft.getInstance();
            boolean there = mc.player != null && mc.level != null;
            value = there ? value(mc) : "";
            color = there ? color(mc) : 0;
        }
        return value.isEmpty() && sample ? example : value;
    }

    private boolean named() {
        return !label.isEmpty() && choice(id) == 0;
    }

    @Override
    protected boolean filled() {
        return !shown(false).isEmpty();
    }

    @Override
    public int width(boolean sample) {
        float w = (icons() ? 20 : 7) + (named() ? measure(false, Gfx.SMALL, label) + 6 : 0) + measure(true, Gfx.BODY, shown(sample)) + 6;
        // does not get narrower with every changing digit
        if (w > width || width - w > 8) width = w;
        return (int) Math.ceil(width);
    }

    @Override
    public int height(boolean sample) {
        return HEIGHT;
    }

    @Override
    protected void draw(boolean sample) {
        int w = width(sample);
        box(0, 0, w, HEIGHT);
        if (icons()) item(picture(), 5, 3, 10);
        if (named()) write(false, Gfx.SMALL, label, icons() ? 19 : 6, 5, quiet());
        right(true, Gfx.BODY, shown(sample), w - 6, 4, color == 0 ? plain() : color);
    }

    @Override
    public int options(int x, int y, int w) {
        return label.isEmpty() ? y : Ui.toggle(x, y, w, "Name in front", choice(id) == 0, v -> choose(id, v ? 0 : 1));
    }
}
