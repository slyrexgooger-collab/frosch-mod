package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;

import java.util.List;

/** A compass, and the way to the places the player saved. */
final class CompassApp extends App {
    private static final String[] WINDS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private final Scroll list = new Scroll();
    /** The place the arrow on the dial points to. */
    private FroschConfig.Place goal;

    @Override
    void draw() {
        var p = mc().player;
        int start = list.begin(x1, y1, x2, y2);
        float y = Kit.title("Compass", start + 3);
        if (p == null) {
            y = Kit.empty(Icon.COMPASS, "No world", "Join a world, then the needle knows where north is.", y + 14);
            list.end(start, (int) y);
            return;
        }
        float heading = Places.heading(p.getYRot()), r = 48, cy = y + r + 8;
        Gfx.circle(cx(), cy, r, Style.CARD);
        for (int i = 0; i < 72; i++) {
            float a = (i * 5 - heading) * 0.0174533f, sx = (float) Math.sin(a), sy = -(float) Math.cos(a);
            boolean big = i % 18 == 0, mid = i % 6 == 0;
            float in = r - (big ? 9 : mid ? 7 : 4.5f);
            Gfx.line(cx() + sx * in, cy + sy * in, cx() + sx * (r - 2), cy + sy * (r - 2), big ? 1.4f : 0.7f, i == 0 ? Style.RED : mid ? Style.TEXT : Style.FAINT);
        }
        for (int i = 0; i < 4; i++) {
            float a = (i * 90 - heading) * 0.0174533f;
            Gfx.centered(true, 9, WINDS[i * 2], cx() + (r - 16) * (float) Math.sin(a), cy - (r - 16) * (float) Math.cos(a) - 4.8f, i == 0 ? Style.RED : Style.TEXT);
        }
        if (goal != null && !FroschConfig.get().places.contains(goal)) goal = null;
        if (goal != null) arrow(cx(), cy, r * 0.42f, Places.direction(goal) - heading, 0xFF000000 | goal.color);
        // this is where the player looks
        Gfx.triangle(cx() - 4, cy - r - 5, cx() + 4, cy - r - 5, cx(), cy - r + 1.5f, Style.TINT);
        y = cy + r + 6;
        Gfx.centered(false, 19, Math.round(heading) % 360 + "° " + WINDS[Math.round(heading / 45) % 8], cx(), y, Style.TEXT);
        Gfx.centered(false, 6.5f, p.getBlockX() + "  " + p.getBlockY() + "  " + p.getBlockZ(), cx(), y + 21, Style.MUTED);
        y += 36;
        List<FroschConfig.Place> all = Places.here();
        Kit.Group g = new Kit.Group("places", y);
        String dim = Session.dimension();
        for (FroschConfig.Place at : all) {
            boolean here = at.dimension.equals(dim);
            g.own(24, () -> goal = goal == at ? null : at, b -> {
                if (here) arrow(b[0] + 14, b[1] + 12, 7, Places.direction(at) - heading, 0xFF000000 | at.color);
                else Icon.PLACE.draw(b[0] + 14, b[1] + 12, 10, 0xFF000000 | at.color);
                Kit.bold(Gfx.clip(at.name, b[2] - b[0] - 70, true, Kit.TEXT), b[0] + 27, b[1] + 4.5f, goal == at ? Style.TINT : Style.TEXT);
                Kit.sub(at.x + " " + at.y + " " + at.z, b[0] + 27, b[1] + 13.5f, Style.MUTED);
                Kit.right(false, Kit.SUB, here ? Places.meters(Places.distance(at)) : words(at.dimension), b[2] - 22, b[1] + 9, Style.MUTED);
                Kit.icon(Icon.MORE, b[2] - 11, b[1] + 12, 9, Style.FAINT, () -> PhoneScreen.sheet(at.name, List.of(new Kit.Option(Icon.SEND, "Send to a friend", () -> MessagesApp.send(Card.place(at))),
                        new Kit.Option(Icon.TRASH, "Delete the place", Style.RED, () -> {
                            FroschConfig.get().places.remove(at);
                            FroschConfig.save();
                        }))));
            });
        }
        g.action("Save this place", Style.TINT, () -> {
            goal = Places.add("Place " + (all.size() + 1), Gfx.ACCENTS[all.size() % Gfx.ACCENTS.length]);
            Phone.say("Saved", "You can rename it in the menu.");
        });
        list.end(start, (int) g.end());
    }

    private static String words(String dimension) {
        return dimension.equals("the_nether") ? "Nether" : dimension.equals("the_end") ? "End" : dimension.equals("overworld") ? "Overworld" : dimension;
    }

    /** An arrow around a point; 0 degrees is up. */
    private static void arrow(float cx, float cy, float r, float degrees, int color) {
        float a = Anim.around(Anim.id("arrow" + color + (int) r), Math.floorMod(Math.round(degrees), 360), 360, 14);
        Gfx.push();
        Gfx.turn(a, cx, cy);
        Gfx.triangle(cx, cy - r, cx - r * 0.62f, cy + r * 0.75f, cx, cy + r * 0.4f, color);
        Gfx.triangle(cx, cy - r, cx, cy + r * 0.4f, cx + r * 0.62f, cy + r * 0.75f, Gfx.lerpColor(color, 0xFF000000, 0.22f));
        Gfx.pop();
    }
}
