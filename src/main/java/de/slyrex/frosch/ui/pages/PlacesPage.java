package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Place;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.util.List;
import java.util.Locale;

/** Coordinates the player saved, with an arrow that points there. */
public class PlacesPage extends Page {
    private static final int[] COLORS = {0x4ADE80, 0x7DD3FC, 0xB197FC, 0xF9A8D4, 0xFCD34D, 0xFDBA74};
    private static int color = COLORS[0];
    private final TextField name = new TextField("Name, e.g. Base", 24).enter(this::save);

    private void save() {
        if (mc().player == null) {
            Ui.note("Join a world first");
            return;
        }
        Places.add(name.isEmpty() ? "Place " + (Places.here().size() + 1) : name.trimmed(), color);
        name.clear();
        Ui.note("Saved");
        int i = 0;
        while (i < COLORS.length && COLORS[i] != color) i++;
        color = COLORS[(i + 1) % COLORS.length];
    }

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int bw = 102, cw = COLORS.length * 14 + 8;
        name.draw(x1, y, w() - bw - cw - 8);
        float cx = x2 - bw - cw + 6;
        for (int col : COLORS) {
            boolean on = col == color;
            float r = Anim.spring(Anim.id("placeColor", col), on ? 5.4f : Ui.over(cx - 7, y, cx + 7, y + 18) ? 5 : 4, 500, 22);
            if (on) Gfx.ellipseLine(cx, y + 9, 7, 7, 1, 0xFFFFFFFF);
            Gfx.circle(cx, y + 9, r, 0xFF000000 | col);
            Ui.hit(cx - 7, y, cx + 7, y + 18, () -> color = col);
            cx += 14;
        }
        Ui.primary(x2 - bw, y, bw, 18, Icon.PLACE, "Save this place", this::save);
        y += 24;
        int half = half();
        int rx = x1 + half + 8, below = Ui.toggle(x1, y, half, "Show them while you play", "A mark in the direction of every place, with the distance. Look at it to read the name.", c.placesShow, v -> c.placesShow = v);
        below = Math.max(below, Ui.toggle(rx, y, half, "Beam of light", "Stands at your places like the beam of a beacon", c.placesBeam && c.placesShow, v -> {
            c.placesBeam = v;
            if (v) c.placesShow = true;
        }));
        y = Ui.toggle(x1, below, half, "Remember where I died", c.placesDeath, v -> c.placesDeath = v);
        y = Math.max(y, Ui.toggle(rx, below, half, "Show on the compass", "The compass itself is on the page Compass", c.compassPlaces, v -> c.compassPlaces = v));
        if (c.streamerMode && c.placesShow) y = Gfx.wrapSmall("Streamer mode is on, so nothing is shown while you play.", x1 + 2, y, w() - 4, Gfx.GOLD) + 4;

        List<Place> here = Places.here();
        y = Ui.section(x1, y + 2, w(), Session.world().isEmpty() ? "Places" : "Places on " + Gfx.clipBold(Session.world(), w() / 2f), "Compass", () -> s.open(Module.COMPASS));
        if (mc().player == null) return Ui.empty(x1, y, w(), Icon.PLACE, "Join a world to see and save places");
        if (here.isEmpty()) return Ui.empty(x1, y, w(), Icon.PLACE, "Save your base, a shop or a portal, and find your way back");
        int cols = w() >= 460 ? 2 : 1;
        for (int i = 0; i < here.size(); i++) {
            int x = cols == 1 || i % 2 == 0 ? x1 : x1 + half + 8, py = y + i / cols * 36;
            if (Ui.visible(py, py + 32)) place(here.get(i), x, py, cols == 1 ? w() : half);
        }
        return y + (here.size() + cols - 1) / cols * 36;
    }

    private void place(Place p, int x, int y, int w) {
        int h = 32, col = 0xFF000000 | p.color;
        boolean near = p.dimension.equals(Session.dimension()), hidden = FroschConfig.get().streamerMode;
        Ui.surface(Anim.id("place" + p.time), x, y, x + w, y + h, 8, false);
        // arrow: up = straight ahead
        float cx = x + 17, cy = y + h / 2f;
        Gfx.circle(cx, cy, 11, Gfx.alpha(col, 0.18f));
        if (near && mc().player != null) {
            float turn = Places.direction(p) - Places.heading(mc().player.getYRot());
            Gfx.push();
            Gfx.turn(turn, cx, cy);
            Gfx.line(cx, cy + 5, cx, cy - 5, 1.6f, col);
            Gfx.line(cx - 3.6f, cy - 1.4f, cx, cy - 5.4f, 1.6f, col);
            Gfx.line(cx + 3.6f, cy - 1.4f, cx, cy - 5.4f, 1.6f, col);
            Gfx.pop();
        } else if (p.death) Icon.SKULL.draw(cx, cy, 11, col);
        else Icon.PLACE.draw(cx, cy, 11, col);

        int bx = x + w - 58;
        String far = near ? Places.meters(Places.distance(p)) : name(p.dimension);
        Gfx.bold(Gfx.clipBold(p.name, bx - x - 40 - Gfx.smallWidth(far)), x + 34, y + 7, Gfx.TEXT);
        Gfx.smallRight(far, bx - 3, y + 8, near ? Gfx.TEXT : Gfx.MUTED);
        String at = p.x + "  " + p.y + "  " + p.z;
        Gfx.small(hidden ? "hidden" : Gfx.clipSmall(at, bx - x - 40), x + 34, y + 19, Gfx.MUTED);
        if (!hidden) Ui.tip(x + 34, y, bx, y + h, other(p));

        Ui.iconButton(bx, y + 7, 18, Icon.EYE, p.shown ? Gfx.ACCENT : Gfx.DIM, p.shown ? "Shown while you play" : "Hidden while you play", () -> {
            p.shown = !p.shown;
            FroschConfig.save();
        });
        Ui.iconButton(bx + 18, y + 7, 18, Icon.COPY, "Copy the coordinates", () -> Ui.copy(p.x + " " + p.y + " " + p.z));
        Ui.deleteButton(bx + 36, y + 7, p, "Delete this place", () -> {
            FroschConfig.get().places.remove(p);
            FroschConfig.save();
        });
    }

    private static String name(String dimension) {
        return switch (dimension) {
            case "overworld" -> "Overworld";
            case "the_nether" -> "Nether";
            case "the_end" -> "The End";
            default -> dimension.replace('_', ' ');
        };
    }

    /** Where the place is on the other side of a nether portal. */
    private static String other(Place p) {
        return switch (p.dimension) {
            case "overworld" -> String.format(Locale.ROOT, "Through the Nether: %d  %d", Math.floorDiv(p.x, 8), Math.floorDiv(p.z, 8));
            case "the_nether" -> String.format(Locale.ROOT, "In the Overworld: %d  %d", p.x * 8, p.z * 8);
            default -> name(p.dimension);
        };
    }
}
