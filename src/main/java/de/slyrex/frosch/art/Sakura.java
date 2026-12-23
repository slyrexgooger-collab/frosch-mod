package de.slyrex.frosch.art;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The Sakura set: cherry wood, blossoms and petals that fall. */
final class Sakura {
    private Sakura() {
    }

    /** Plum x X, pinks t P q, white w, blossom middle u, leaf 3 4, cherry wood b B n N. */
    private static final Pal PINK = Ink.ALL.and(Pal.of("x", 0x4A1B2E, "X", 0x8C3557, "t", 0xDD6A95, "P", 0xFF9EC4, "q", 0xFFD3E3, "w", 0xFFFFFF,
            "u", 0xFFC93F, "b", 0x2E1420, "B", 0x5A2A35, "n", 0x87484C, "N", 0xB57368));

    static void register() {
        Art.add("sakura_sword", "sword", "Blossom blade", "sakura", () -> Art.tiered("sword", t -> petals(sword(t), t, 0)), Art.diamond("sword"));
        Art.add("sakura_pickaxe", "pickaxe", "Branch pick", "sakura", () -> Art.tiered("pickaxe", t -> petals(pick(t), t, 1)), Art.diamond("pickaxe"));
        Art.add("fan_axe", "axe", "Fan axe", "sakura", () -> Art.tiered("axe", t -> petals(axe(t), t, 2)), Art.diamond("axe"));
        Art.add("petal_shovel", "shovel", "Petal spade", "sakura", () -> Art.tiered("shovel", t -> petals(shovel(t), t, 3)), Art.diamond("shovel"));
        Art.add("cat_totem", "totem", "Lucky cat", "sakura", () -> Art.one("textures/item/totem_of_undying.png", cat()), null);
        Art.add("blossom_pearl", "pearl", "Blossom orb", "sakura", () -> Art.one("textures/item/ender_pearl.png", orb()), null);
        Art.add("peach_apple", "gapple", "Golden peach", "sakura", () -> Art.one("textures/item/golden_apple.png", peach()), null);
        Art.add("gourd_flask", "potion", "Gourd bottle", "sakura", () -> Charms.bubbly(gourd(), new int[]{5, 8, 10}, 'n'), Charms::potionPreview);
        Art.add("blossom_crystal", "end_crystal", "Blossom core", "sakura", () -> Gear.crystal(glass(), core(), 0x3A1F2A), Gear::crystalPreview);
        Art.add("blossom_shield", "shield", "Blossom shield", "sakura", () -> Gear.shield(shield(), 0xFF87484C, 0xFF2E1420, 0xFF5A2A35, 0xFFFFE9F1), Gear::shieldPreview);
        Art.add("petal_hotbar", "hotbar", "Petals", "sakura", () -> Gear.hotbar(0x9A2A1019, 0xFFE27BA3, 0xFFFFE3EE, Sakura::slot, Sakura::selection), Gear::hotbarPreview);
        Art.add("petal_glint", "glint", "Petal shimmer", "sakura", () -> Gear.glint(6), Gear::glintPreview);
    }

    /** A petal falls past the item every few seconds, then a light runs over the metal. */
    private static Px petals(Px img, Tier tier, int variant) {
        Fx.Seq seq = new Fx.Seq(img).hold(30);
        int[] from = {12, 1, 14, 3};
        for (int i = 0; i < 14; i++) {
            Px f = img.copy();
            double k = i / 13.0;
            int x = (int) Math.round(from[variant] + (variant % 2 == 0 ? -6 : 8) * k + Math.sin(k * 9) * 1.4), y = (int) Math.round(-1 + k * 17);
            boolean flat = (i / 2) % 2 == 0;
            f.set(x, y, PINK.get('P'));
            f.set(flat ? x + 1 : x, flat ? y : y + 1, PINK.get('q'));
            seq.add(f, 2);
        }
        return seq.hold(16).sweep(Fx.colors(tier.pal, "dmlh"), true).hold(14).build();
    }

    /** Cherry wood with a pink wrap. */
    private static void handle(Px img, int t0, int t1) {
        Diag.handle(img, PINK, t0, t1, 'b', t -> Math.floorMod(t, 4) == 1 ? 'P' : 'n');
    }

    /** A blossom of five petals, 5x5, middle at (x, y). */
    private static void blossom(Px img, int x, int y) {
        img.paste(Px.of(PINK,
                ".PqP.",
                "PqtqP",
                "qtutq",
                "PqtqP",
                ".P.P."), x - 2, y - 2);
    }

    /** A small one, 3x3. */
    private static void bud(Px img, int x, int y) {
        img.paste(Px.of(PINK,
                ".P.",
                "PuP",
                "t.t"), x - 1, y - 1);
    }

    // =====================================================================
    // Tools
    // =====================================================================

    /** A slim blade that bends a little, a blossom as guard and a long wrapped grip. */
    static Px sword(Tier tier) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        Diag.draw(img, (s, t) -> {
            int d = s - Diag.C + bend(t);
            return t >= -3 && t <= 14 && d >= -2 && d <= (t >= 13 ? 0 : 2);
        }, (s, t, edge) -> {
            int d = s - Diag.C + bend(t);
            if (edge) return pal.get('o');
            return d <= -1 ? pal.get('h') : pal.get(d == 0 ? (Math.floorMod(t, 6) < 2 ? 'h' : 'l') : 'm');
        });
        Diag.handle(img, PINK, -15, -5, 'x', t -> Math.floorMod(t, 4) == 1 ? 'w' : 't');
        blossom(img, 6, 9);
        return img;
    }

    private static int bend(int t) {
        return t >= 2 && t <= 10 ? 1 : 0;
    }

    /** The classic arc on a branch that still blooms. */
    static Px pick(Tier tier) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        handle(img, -15, 5);
        final double r1 = 8.0, shift = 1.6, r2 = r1 - 2.3;
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0, y = (s - t) / 2.0;
            return Math.hypot(x - 6.5, y - 8.5) <= r1 && Math.hypot(x - 6.5 + shift, y - 8.5 - shift) > r2 && t >= 1;
        }, (s, t, edge) -> {
            double x = (s + t) / 2.0, y = (s - t) / 2.0, in = r1 - Math.hypot(x - 6.5, y - 8.5);
            int ds = s - Diag.C;
            if (edge) return pal.get('o');
            return pal.get(in < 1.4 ? (ds < 0 ? 'h' : 'l') : ds < -1 ? 'l' : ds < 3 ? 'm' : 'd');
        });
        blossom(img, 10, 5);
        img.set(4, 10, PINK.get('4'));
        img.set(5, 9, PINK.get('3'));
        bud(img, 5, 12);
        return img;
    }

    /** An open fan as blade: ribs run from the handle to the edge. */
    static Px axe(Tier tier) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        handle(img, -15, 9);
        Diag.head(img, 3, (u, v) -> u > -0.5 && Math.hypot(u, v) <= 7.0 && Math.abs(v) <= 1.2 + Math.max(0, u) * 0.95, (u, v, edge) -> {
            double r = Math.hypot(u, v), a = Math.atan2(v, u + 0.6);
            if (edge) return pal.get('o');
            if (r > 5.3) return pal.get('h');
            if (r > 4.2 && r < 5.0 && Math.abs(Math.sin(a * 5)) > 0.8) return PINK.get('P');
            return pal.get(Math.sin(a * 11) > 0 ? 'l' : 'd');
        });
        bud(img, 9, 6);
        return img;
    }

    /** A blade like a cherry petal, with the notch at the tip. */
    static Px shovel(Tier tier) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        handle(img, -15, 5);
        final double cx = 11.3, cy = 3.7, q = Math.sqrt(2);
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy, u = (x - y) / q, v = Math.abs(x + y) / q;
            if (u < -3.6 || u > 3.9) return false;
            double half = 3.4 * Math.sqrt(Math.max(0, 1 - (u - 0.8) * (u - 0.8) / 20));
            return v <= half && !(u > 2.6 && v < (u - 2.6) * 1.1);
        }, (s, t, edge) -> {
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy, u = (x - y) / q, v = (x + y) / q;
            if (edge) return pal.get('o');
            if (Math.abs(v) < 0.5 && u < 1.2) return PINK.get(u < -1 ? 't' : 'P');
            return pal.get(v < -1.1 ? 'h' : v < 0 ? 'l' : v < 1.6 ? 'm' : 'd');
        });
        return img;
    }

    // =====================================================================
    // Totem, pearl, apple, potions
    // =====================================================================

    /** A lucky cat with a gold coin; it waves with its paw. */
    static Px cat() {
        Pal p = PINK.with("o", 0x4B2A33, "l", 0xFFFFFF, "m", 0xEBCFD7, "r", 0x9C1530, "R", 0xE0304C, "y", 0x8A5A0E, "Y", 0xE8A91C, "U", 0xFFF1B0);
        Px up = Px.of(p,
                ".oo.......oo.oo.",
                ".oto.....otoolPo",
                ".otloooooltoollo",
                ".ollllllllloolmo",
                "olllllllllllolmo",
                "ollolllllollolmo",
                "olololllololomo.",
                "olPPlltllPPloo..",
                "omlllololllmo...",
                ".oRRRRRRRRRRo...",
                ".orrrrUYrrrro...",
                "..olllYylllo....",
                ".ollooooooollo..",
                ".olmoUUYYYomlo..",
                ".ommoUYYYyommo..",
                "..ooooooooooo...");
        Px down = up.copy();
        for (int y = 6; y >= 0; y--) for (int x = 13; x < 16; x++) down.set(x, y, up.get(x, y - 2));
        for (int y = 0; y < 3; y++) down.set(12, y, 0);
        return new Fx.Seq(up).hold(22).add(down, 5).hold(5).again(1, 5).hold(5).again(1, 5).hold(24).twinkle(6, 13, Fx.WHITE).hold(14).twinkle(6, 10, Fx.WHITE).hold(10).build();
    }

    /** A glass ball with a blossom that turns inside. */
    static Px orb() {
        List<Px> f = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            double turn = i / 20.0 * 2 * Math.PI / 5;
            f.add(Charms.sphere(6.6, null, (x, y, dx, dy, d, light, edge) -> {
                if (edge) return 0xFF8C3557;
                double a = Math.atan2(dy, dx) + turn, r = Math.hypot(dx, dy), petal = 2.5 + 2.4 * Math.abs(Math.cos(2.5 * a));
                if (r < 1.1) return 0xFFFFC93F;
                if (r < petal) return Px.mix(0xFFFFFFFF, 0xFFFF9EC4, (float) Math.max(0, 1 - r / petal * 1.1));
                return Px.mix(0xFFC24B7C, 0xFFF9A9C8, (float) light);
            }).paste(Px.of(PINK, "ww", "w."), 4, 3));
        }
        return Fx.loop(f, 3);
    }

    /** A golden peach with two leaves and a blossom. */
    static Px peach() {
        Pal p = PINK.with("o", 0x6A3410, "d", 0xD0762A, "m", 0xF6B03A, "l", 0xFFD65C, "h", 0xFFF4C0, "e", 0xFF8F7A);
        Px base = Px.of(p,
                "................",
                "................",
                ".........B......",
                "....111.B..11...",
                "...14431B1441...",
                "....oo33o33oo...",
                "...ohhlooellmo..",
                "..ohhllldellmmo.",
                "..ohlllldelmmmo.",
                "..olllllldelmmo.",
                "..olllllldmeedo.",
                "..olllllldeeddo.",
                "...ollllmdeedo..",
                "....olmmmedoo...",
                ".....oommoo.....",
                ".......oo.......");
        blossom(base, 4, 4);
        return new Fx.Seq(base).hold(46).sweep(Fx.colors(p, "dmlhe"), false).hold(22).twinkle(12, 7, Fx.WHITE).hold(20).build();
    }

    /** A gourd with a red cord around its waist. */
    static Map<String, Px> gourd() {
        String[] body = {
                "................",
                "................",
                "......cccc......",
                ".....c9988c.....",
                "....ce99888c....",
                "....c999887c....",
                ".....c9887c.....",
                "....rRqRRRRr....",
                "...c9999888cR...",
                "..ce99998888cr..",
                "..c9999888877c..",
                "..c9998888777c..",
                "..c9988887776c..",
                "...c88877766c...",
                "....cc7766cc....",
                "......cccc......"};
        String[] cork = {".......nn.......", "......bNnb......"};
        String[] splash = {".......qq.......", "......rqRr......"};
        String[] linger = {".......LL.......", "......MLMM......"};
        return Charms.potions(body, cork, splash, linger);
    }

    // =====================================================================
    // Crystal, shield, hotbar
    // =====================================================================

    /** A frame of cherry wood with blossoms in two corners. */
    static Px glass() {
        Px img = new Px(16, 16);
        for (int i = 0; i < 16; i++) {
            int c = PINK.get(i % 4 == 0 ? 'N' : 'n');
            for (int[] q : new int[][]{{i, 0}, {i, 15}, {0, i}, {15, i}}) img.set(q[0], q[1], c);
        }
        blossom(img, 2, 2);
        blossom(img, 13, 13);
        bud(img, 13, 2);
        bud(img, 2, 13);
        return img;
    }

    /** One big blossom on pink. */
    static Px core() {
        Px img = new Px(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double dx = x - 7.5, dy = y - 8.0, r = Math.hypot(dx, dy), a = Math.atan2(dy, dx) + Math.PI / 2;
                double petal = 3.2 + 4.2 * Math.abs(Math.cos(2.5 * a)) - (Math.abs(Math.sin(2.5 * a)) < 0.16 ? 1.1 : 0);
                int c;
                if (r < 1.6) c = 0xFFFFC93F;
                else if (r < petal) c = Px.mix(0xFFFF7FB0, 0xFFFFF1F6, (float) Math.min(1, (r - 1.6) / 3.6));
                else c = Px.mix(0xFFC24B7C, 0xFF7A2A52, (float) Math.min(1, r / 11));
                img.set(x, y, c);
            }
        }
        return img;
    }

    /** A blooming branch in front of the full moon, framed in dark wood. */
    static Px shield() {
        Px img = new Px(12, 22);
        for (int y = 0; y < 22; y++) {
            for (int x = 0; x < 12; x++) {
                int e = Math.min(Math.min(x, 11 - x), Math.min(y, 21 - y));
                double moon = Math.hypot(x - 6.2, y - 7.0);
                img.set(x, y, e == 0 ? PINK.get('b') : e == 1 ? PINK.get('n') : moon < 3.4 ? (moon < 2.4 ? 0xFFFFF8EC : 0xFFFFE7DA) : Px.mix(0xFF8C2F5E, 0xFFFFB6D0, (y - 2) / 18f));
            }
        }
        for (int[] q : new int[][]{{2, 19}, {2, 18}, {3, 17}, {3, 16}, {4, 15}, {4, 14}, {5, 13}, {5, 12}, {6, 11}, {6, 10}, {7, 9}, {8, 8}, {9, 8}, {5, 15}, {6, 15}, {7, 16}, {8, 16}, {4, 12}, {3, 11}}) img.set(q[0], q[1], PINK.get('b'));
        for (int[] q : new int[][]{{3, 9}, {8, 6}, {8, 14}, {6, 18}}) bud(img, q[0], q[1]);
        for (int[] q : new int[][]{{5, 5}, {3, 14}, {9, 11}, {4, 19}, {9, 19}}) img.set(q[0], q[1], PINK.get('q'));
        return img;
    }

    /** Petals that lie in the corners of the slots. */
    private static void slot(Px img, int x0, int y0, int index) {
        if (index % 2 == 0) {
            img.paste(Px.of(PINK, "Pq.", "quP", ".P."), x0 + 1, y0 + 1);
        } else {
            img.set(x0 + 17, y0 + 18, PINK.get('q'));
            img.set(x0 + 16, y0 + 18, PINK.get('P'));
            img.set(x0 + 18, y0 + 17, PINK.get('P'));
        }
        if (index % 3 == 1) {
            img.set(x0 + 2, y0 + 17, 0xC0FF9EC4);
            img.set(x0 + 3, y0 + 17, 0xC0FFD3E3);
        }
    }

    /** Blossoms on two corners of the frame; a petal sails down on the sides. */
    private static Px selection(Px frame) {
        List<Px> f = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Px img = frame.copy();
            for (int side = 0; side < 2; side++) {
                int y = Math.floorMod(i + side * 10, 20) + 2, x = (side == 0 ? 21 : 1) + (i / 3) % 2;
                img.set(x, y, PINK.get('w'));
                img.set(x, y + 1, PINK.get('q'));
            }
            blossom(img, 2, 2);
            blossom(img, 21, 20);
            f.add(img);
        }
        return Fx.loop(f, 3);
    }
}
