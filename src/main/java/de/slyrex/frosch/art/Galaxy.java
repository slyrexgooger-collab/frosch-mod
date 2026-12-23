package de.slyrex.frosch.art;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The Galaxy set: deep space inside the tools, moons, rockets and an astronaut. */
final class Galaxy {
    private Galaxy() {
    }

    /** Space x (black) z Z, violet e f, pink P, cyan c, moon gold a u U. */
    private static final Pal SPACE = Ink.ALL.and(Pal.of("x", 0x0B0620, "z", 0x1E1248, "Z", 0x3A2585, "e", 0x7A4DFF, "f", 0xC2A8FF, "P", 0xFF7AD9, "c", 0x6FE3FF,
            "a", 0x8A5A1E, "u", 0xF2B84B, "U", 0xFFE9A6));

    static void register() {
        Art.add("star_sword", "sword", "Star blade", "galaxy", () -> Art.tiered("sword", t -> stars(Galaxy::sword, t)), Art.diamond("sword"));
        Art.add("moon_pickaxe", "pickaxe", "Moon pick", "galaxy", () -> Art.tiered("pickaxe", t -> stars(Galaxy::pick, t)), Art.diamond("pickaxe"));
        Art.add("eclipse_axe", "axe", "Eclipse axe", "galaxy", () -> Art.tiered("axe", t -> stars(Galaxy::axe, t)), Art.diamond("axe"));
        Art.add("rocket_shovel", "shovel", "Rocket spade", "galaxy", () -> Art.tiered("shovel", t -> stars(Galaxy::shovel, t)), Art.diamond("shovel"));
        Art.add("astronaut_totem", "totem", "Astronaut", "galaxy", () -> Art.one("textures/item/totem_of_undying.png", astronaut()), null);
        Art.add("black_hole_pearl", "pearl", "Black hole", "galaxy", () -> Art.one("textures/item/ender_pearl.png", hole()), null);
        Art.add("comet_apple", "gapple", "Comet apple", "galaxy", () -> Art.one("textures/item/golden_apple.png", apple()), null);
        Art.add("rocket_flask", "potion", "Rocket flask", "galaxy", () -> Charms.bubbly(rocket(), new int[]{6, 9}, 'n'), Charms::potionPreview);
        Art.add("star_crystal", "end_crystal", "Star core", "galaxy", () -> Gear.crystal(glass(), core(), 0x1A1236), Gear::crystalPreview);
        Art.add("moon_shield", "shield", "Moon shield", "galaxy", () -> Gear.shield(shield(), 0xFFC2A8FF, 0xFF1E1248, 0xFF24184E, 0xFFC9C0EC), Gear::shieldPreview);
        Art.add("orbit_hotbar", "hotbar", "Orbit", "galaxy", () -> Gear.hotbar(0xB00A0620, 0xFF6A49E0, 0xFFD6C8FF, Galaxy::slot, Galaxy::selection), Gear::hotbarPreview);
        Art.add("nebula_glint", "glint", "Nebula", "galaxy", () -> Gear.glint(5), Gear::glintPreview);
    }

    private interface Sky {
        Px draw(Tier tier, double time);
    }

    /** Sixteen frames in which the stars twinkle one after the other. */
    private static Px stars(Sky art, Tier tier) {
        List<Px> f = new ArrayList<>();
        for (int i = 0; i < 16; i++) f.add(art.draw(tier, i / 16.0));
        return Fx.loop(f, 3);
    }

    /** Space at a pixel: dark blue to violet with stars that light up in turn. */
    private static int space(int x, int y, double time) {
        int n = Math.floorMod(x * 7 + y * 11 + x * y * 3, 17);
        if (n < 3) {
            double k = 0.5 + 0.5 * Math.sin((time + n / 3.0 + (x + y) * 0.07) * 2 * Math.PI);
            return Px.mix(0xFF5B3FC0, n == 1 ? 0xFFFFD6F4 : 0xFFFFFFFF, (float) (k * k));
        }
        double cloud = 0.5 + 0.5 * Math.sin(x * 0.9 + Math.sin(y * 0.7) * 1.4);
        return Px.mix(0xFF1B1046, 0xFF4A2A9C, (float) cloud);
    }

    /** Violet handle with light rings. */
    private static void handle(Px img, int t0, int t1) {
        Diag.handle(img, SPACE, t0, t1, 'x', t -> Math.floorMod(t, 4) == 1 ? 'f' : 'Z');
    }

    // =====================================================================
    // Tools
    // =====================================================================

    /** The middle of the blade is a window into space; a crescent moon holds it. */
    static Px sword(Tier tier, double time) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        Diag.draw(img, (s, t) -> t >= -2 && t <= 15 && Math.abs(s - Diag.C) <= (t >= 14 ? 1 : t >= 12 ? 2 : 3), (s, t, edge) -> {
            int d = s - Diag.C;
            if (edge) return pal.get('o');
            if (d == 0 || d == 1 && t < 12) return space((s + t) / 2, (s - t) / 2, time);
            return pal.get(d < -1 ? 'h' : d < 0 ? 'l' : 'm');
        });
        handle(img, -13, -5);
        moon(img, 6.1, 8.9, 4.7, 3.9, 1.9, true);
        img.paste(Px.of(SPACE, ".x.", "xPx", ".x."), 0, 13);
        return img;
    }

    /** A gold crescent around (cx, cy) that opens toward the tip of the item. */
    private static void moon(Px img, double cx, double cy, double r, double r2, double shift, boolean star) {
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double d1 = Math.hypot(x - cx, y - cy), d2 = Math.hypot(x - cx - shift, y - cy + shift);
                if (d1 > r || d2 < r2) continue;
                boolean edge = d1 > r - 1 || d2 < r2 + 0.55 && Math.abs((x - cx) + (y - cy)) > 3.4;
                img.set(x, y, SPACE.get(edge ? 'a' : (x - cx) + (y - cy) < 0 ? 'U' : 'u'));
            }
        }
        if (star) img.set(6, 9, 0xFFFFFFFF);
    }

    /** A crescent moon with craters as head. */
    static Px pick(Tier tier, double time) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        handle(img, -15, 5);
        final double r1 = 8.2, shift = 2.4, r2 = 7.2;
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0, y = (s - t) / 2.0;
            return Math.hypot(x - 6.3, y - 8.7) <= r1 && Math.hypot(x - 6.3 + shift, y - 8.7 - shift) > r2 && t >= 0;
        }, (s, t, edge) -> {
            double x = (s + t) / 2.0, y = (s - t) / 2.0, in = r1 - Math.hypot(x - 6.3, y - 8.7);
            int ds = s - Diag.C;
            if (edge) return pal.get('o');
            if (in > 1.2 && in < 2.7 && Math.abs(ds) <= 5) return space((int) x, (int) y, time);
            return pal.get(in <= 1.2 ? (ds < 1 ? 'h' : 'l') : ds < 0 ? 'm' : 'd');
        });
        img.set(9, 6, SPACE.get('U'));
        return img;
    }

    /** A moon as blade, dark on the inside like in an eclipse. */
    static Px axe(Tier tier, double time) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        handle(img, -15, 9);
        Diag.head(img, 4, (u, v) -> Math.hypot(u - 1.9, v) <= 4.9 && (u > 0.2 || Math.abs(v) <= 2.2 && u > -1.6), (u, v, edge) -> {
            if (edge) return pal.get('o');
            double r = Math.hypot(u - 1.9, v), hole = Math.hypot(u - 0.7, v);
            if (u > -0.4 && hole < 2.7) return space((int) Math.round(u * 2 + 20), (int) Math.round(v * 2 + 20), time);
            return pal.get(u < 0 ? 'd' : r > 3.3 && u > 2 ? 'h' : v > 0 ? 'l' : 'm');
        });
        return img;
    }

    /** A little rocket: nose, round window and two fins at the handle. */
    static Px shovel(Tier tier, double time) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        handle(img, -15, 3);
        final double cx = 11.0, cy = 4.0, q = Math.sqrt(2);
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy, u = (x - y) / q, v = Math.abs(x + y) / q;
            if (u < -4.2 || u > 4.4) return false;
            if (u < -1.6 && v <= 3.6 && v > 2.0) return u + (v - 2) * 0.3 > -3.9;
            return v <= (u < 1 ? 2.3 : 2.3 * Math.sqrt(Math.max(0, 1 - (u - 1) * (u - 1) / 16)));
        }, (s, t, edge) -> {
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy, u = (x - y) / q, v = (x + y) / q;
            if (edge) return pal.get('o');
            if (Math.abs(v) > 2 && u < -1) return SPACE.get('P');
            if (Math.hypot(u, v) < 1.1) return Math.sin(time * 2 * Math.PI) > 0.2 && u > 0 ? 0xFFFFFFFF : SPACE.get(v < 0 ? 'c' : 'e');
            if (u > 3) return SPACE.get('P');
            return pal.get(v < -0.8 ? 'h' : v < 0.6 ? 'l' : 'd');
        });
        // flame at the back
        img.set(8, 8, SPACE.get('U'));
        return img;
    }

    // =====================================================================
    // Totem, pearl, apple, potions
    // =====================================================================

    /** An astronaut with open arms: light runs over the visor, a star floats by. */
    static Px astronaut() {
        Pal p = SPACE.with("o", 0x2A2D44, "d", 0x8D95B8, "m", 0xC6CCE2, "l", 0xF4F6FF, "k", 0x15102E, "j", 0x2B1D66, "J", 0x5A3CC4);
        Px base = Px.of(p, Charms.sym(
                "........",
                "....oooo",
                "...ollll",
                "..olmkkk",
                "..olkkjj",
                "..ulkjjj",
                "..ulkjjJ",
                "..olkkjJ",
                "..odmkkk",
                "...odmmm",
                ".ooouuuu",
                "ollolmmm",
                "omdoluPc",
                ".oo.olmm",
                "....olmo",
                "....ooo."));
        base.set(5, 5, 0xFFFFFFFF);
        base.set(6, 5, p.get('c'));
        base.set(5, 6, p.get('c'));
        base.set(10, 7, p.get('P'));
        List<Px> sweep = Fx.sweepFrames(base, Fx.colors(p, "kjJ"), false);
        Fx.Seq seq = new Fx.Seq(base).hold(30);
        for (Px f : sweep) seq.add(f, 2);
        return seq.hold(16).twinkle(14, 2, 0xFFFFE9A6).hold(10).twinkle(1, 8, 0xFFC2A8FF).hold(14).twinkle(13, 6, Fx.WHITE).hold(12).build();
    }

    /** A black hole: the glowing disk turns around it, light bends over the top. */
    static Px hole() {
        List<Px> f = new ArrayList<>();
        double ca = Math.cos(Math.toRadians(-24)), sa = Math.sin(Math.toRadians(-24));
        for (int i = 0; i < 16; i++) {
            double turn = i / 16.0 * 2 * Math.PI;
            Px img = new Px(16, 16);
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    double dx = x - 7.5, dy = y - 7.5, u = dx * ca - dy * sa, v = dx * sa + dy * ca, d = Math.hypot(dx, dy);
                    double disk = Math.hypot(u / 7.8, v / 2.7), a = Math.atan2(v / 2.7, u / 7.8);
                    double glow = 0.55 + 0.45 * Math.sin(2 * a - disk * 5 + turn * 1.0);
                    boolean front = v > 0;
                    if (disk > 0.42 && disk < 1 && (front || d > 3.4)) {
                        int c = disk < 0.6 ? Px.mix(0xFFFFC46B, 0xFFFFFFFF, (float) glow) : disk < 0.82 ? Px.mix(0xFFE0559C, 0xFFFFB06B, (float) glow) : Px.mix(0xFF4A23A8, 0xFFB06BFF, (float) glow);
                        img.set(x, y, c);
                    } else if (d <= 3.4) img.set(x, y, 0xFF05030D);
                    else if (d <= 4.6) img.set(x, y, Px.mix(0xFFE0559C, 0xFFFFE9C2, (float) (0.5 - 0.5 * Math.sin(Math.atan2(dy, dx) + turn))));
                    else if (d <= 5.5) img.set(x, y, 0xFF2A1466);
                }
            }
            f.add(img);
        }
        return Fx.loop(f, 3);
    }

    /** A golden apple; a small comet circles around it. */
    static Px apple() {
        Pal p = SPACE.with("o", 0x5A3605, "d", 0xA8700E, "m", 0xE3AA24, "l", 0xFFD84F, "h", 0xFFF4B8);
        Px base = Px.of(p,
                "................",
                ".........b......",
                "........bB......",
                "........B.......",
                "....ooooBooo....",
                "...ohhlloollmo..",
                "..ohhlllllllmmo.",
                "..ohlllllllmmmo.",
                "..olllllldllmdo.",
                "..olldlllllmmdo.",
                "..ollllllllmmdo.",
                "..ollllldlmmmdo.",
                "...olllmmmmmdo..",
                "...odmmmmmmddo..",
                "....oddoomddo...",
                ".....oo..ooo....");
        List<Px> f = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            Px img = base.copy();
            for (int k = 6; k >= 0; k--) {
                double a = (i - k * 0.55) / 24.0 * 2 * Math.PI;
                double x = 7.5 + Math.cos(a) * 7.4, y = 8.6 + Math.sin(a) * 2.6 - Math.cos(a) * 2.4;
                int px = (int) Math.round(x), py = (int) Math.round(y);
                if (Math.sin(a) < 0 && base.solid(px, py)) continue;
                img.set(px, py, k == 0 ? 0xFFFFFFFF : k < 3 ? 0xFFC9F4FF : k < 5 ? 0xFF6FE3FF : 0xFF7A4DFF);
            }
            f.add(img);
        }
        return Fx.loop(f, 2);
    }

    /** A bottle in the shape of a rocket; the stopper is its nose. */
    static Map<String, Px> rocket() {
        Pal p = SPACE;
        String[] body = {
                "................",
                "................",
                "................",
                "................",
                "......c99c......",
                ".....c9988c.....",
                ".....c9988c.....",
                "....ce99888c....",
                "....ce99888c....",
                "....c999887c....",
                "...qc998887cq...",
                "..qRc988877cRr..",
                "..qRc888777cRr..",
                "..rRcc7776ccRr..",
                "..rr..cccc..rr..",
                "................"};
        String[] nose = {
                ".......vv.......",
                "......vVSs......",
                ".....svVSSs.....",
                ".....sssss s....".replace(" ", "s")};
        String[] red = {
                ".......qq.......",
                "......qqRr......",
                ".....rqRRRr.....",
                ".....rrrrrr....."};
        String[] violet = {
                ".......LL.......",
                "......LLMM......",
                ".....MLLMMM.....",
                ".....MMMMMM....."};
        Map<String, Px> out = Charms.potions(body, nose, red, violet);
        for (Map.Entry<String, Px> e : out.entrySet()) {
            if (e.getKey().endsWith("overlay.png")) continue;
            Px img = e.getValue();
            img.set(7, 15, p.get('u'));
            img.set(8, 15, p.get('U'));
        }
        return out;
    }

    // =====================================================================
    // Crystal, shield, hotbar
    // =====================================================================

    /** A thin violet frame with a star in every corner. */
    static Px glass() {
        Px img = new Px(16, 16);
        for (int i = 0; i < 16; i++) {
            int c = i % 5 == 0 ? 0xFFFFFFFF : 0xFF8F6BFF;
            for (int[] q : new int[][]{{i, 0}, {i, 15}, {0, i}, {15, i}}) img.set(q[0], q[1], c);
        }
        for (int[] q : new int[][]{{1, 1}, {14, 1}, {1, 14}, {14, 14}}) {
            Fx.star(img, q[0], q[1], 0xFFFFFFFF, true);
            img.set(q[0], q[1] == 1 ? 3 : 12, 0x906FE3FF);
            img.set(q[0] == 1 ? 3 : 12, q[1], 0x906FE3FF);
        }
        return img;
    }

    /** A star with long rays in front of a violet cloud. */
    static Px core() {
        Px img = new Px(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double dx = Math.abs(x - 7.5), dy = Math.abs(y - 7.5), d = Math.hypot(dx, dy);
                double ray = Math.max(Math.max(0, 1 - Math.min(dx, dy) * 0.95) * Math.max(0, 1 - Math.max(dx, dy) / 8.5), Math.max(0, 1 - Math.abs(dx - dy) * 0.9) * Math.max(0, 0.75 - d / 8.5));
                double k = Math.min(1, Math.max(ray, 1.15 - d * 0.36));
                int back = space(x, y, 0.3);
                img.set(x, y, k > 0.75 ? 0xFFFFFFFF : k > 0.45 ? 0xFFFFD6F4 : k > 0.15 ? Px.mix(back, 0xFFFF7AD9, (float) k + 0.2f) : back);
            }
        }
        return img;
    }

    /** Night sky with a crescent moon and hills. */
    static Px shield() {
        return Px.of(SPACE,
                "zzzzzzzzzzzz",
                "zffffffffffz",
                "zfxxxxxcxxfz",
                "zfxwxxxxxxfz",
                "zfxxxuUxxxfz",
                "zfxxuUxxwxfz",
                "zfxuUUxxxxfz",
                "zfxuUUxxxxfz",
                "zfxuUUUxxufz",
                "zfzauUUUUafz",
                "zfzzauuuazfz",
                "zfzzzaaazzfz",
                "zfzczzzzzzfz",
                "zfzzzzzzPzfz",
                "zfZzzwzzzzfz",
                "zfZZzzzzzZfz",
                "zfZeZzzzZZfz",
                "zfeeeZZZeefz",
                "zfeeeeeeeefz",
                "zfefeeeefefz",
                "zffffffffffz",
                "zzzzzzzzzzzz");
    }

    /** A few stars in every slot, never the same ones. */
    private static void slot(Px img, int x0, int y0, int index) {
        java.util.Random rnd = new java.util.Random(91 + index * 17L);
        for (int i = 0; i < 7; i++) img.set(x0 + 2 + rnd.nextInt(16), y0 + 2 + rnd.nextInt(16), i % 3 == 0 ? 0xC0FFFFFF : 0x80C2A8FF);
        img.set(x0 + 1 + (index % 2) * 17, y0 + 1, 0xFFFFFFFF);
    }

    /** A planet with a ring on top of the frame; a moon runs around the frame. */
    private static Px selection(Px frame) {
        Px planet = Px.of(SPACE,
                "...oPPo...".replace('o', 'x'),
                "ffxPPccxff",
                ".effffffe.",
                "...xPcx...");
        List<Px> f = new ArrayList<>();
        int around = 2 * (22 + 21);
        for (int i = 0; i < 20; i++) {
            Px img = frame.copy();
            for (int k = 7; k >= 0; k--) {
                int at = Math.floorMod(Math.round((i * around - k * 20) / 20f), around);
                int x = at < 22 ? 1 + at : at < 43 ? 22 : at < 65 ? 22 - (at - 43) : 1, y = at < 22 ? 1 : at < 43 ? 1 + at - 22 : at < 65 ? 21 : 21 - (at - 65);
                int c = k == 0 ? 0xFFFFFFFF : Px.mix(0xFF6FE3FF, 0xFF6A49E0, k / 8f);
                img.set(x, y, c);
            }
            f.add(img.paste(planet, 7, 0));
        }
        return Fx.loop(f, 2);
    }
}
