package de.slyrex.frosch.art;

import java.util.LinkedHashMap;
import java.util.Map;

/** Original totems, ender pearls, golden apples and potions. */
final class Charms {
    private Charms() {
    }

    static void register() {
        Art.add("frog_king_totem", "totem", "Frog king", "frosch", () -> totem(frogKingAnim()), null);
        Art.add("crystal_heart_totem", "totem", "Crystal heart", "crystal", () -> totem(crystalHeartAnim()), null);
        Art.add("ring_totem", "totem", "Winged crown", "royal", () -> totem(wingedCrownAnim()), null);
        Art.add("phoenix_totem", "totem", "Phoenix", null, () -> totem(phoenixAnim()), null);

        Art.add("frog_eye_pearl", "pearl", "Frog eye", "frosch", () -> pearl(frogEyeAnim()), null);
        Art.add("galaxy_pearl", "pearl", "Galaxy", "crystal", () -> pearl(galaxyAnim()), null);
        Art.add("planet_pearl", "pearl", "Ringed planet", "royal", () -> pearl(planetAnim()), null);

        Art.add("lily_apple", "gapple", "Lily apple", "frosch", () -> apple(appleAnim(lilyApple(), 4, 6, false)), null);
        Art.add("gem_apple", "gapple", "Gem apple", "crystal", () -> apple(appleAnim(gemApple(), 9, 10, false)), null);
        Art.add("heart_apple", "gapple", "Golden heart", "royal", () -> apple(appleAnim(heartApple(), 8, 3, true)), null);

        Art.add("frog_flask", "potion", "Frog flask", "frosch", () -> bubbly(frogFlask(), new int[]{5, 8, 11}, 'f'), Charms::potionPreview);
        Art.add("crystal_vial", "potion", "Crystal vial", "crystal", () -> bubbly(crystalVial(), new int[]{6, 9}, 'c'), Charms::potionPreview);
        Art.add("royal_flask", "potion", "Royal flask", "royal", () -> bubbly(royalFlask(), new int[]{5, 8, 10}, 'r'), Charms::potionPreview);
    }

    // =====================================================================
    // Animations
    // =====================================================================

    /** The frog king blinks, flicks its tongue and its crown sparkles. */
    static Px frogKingAnim() {
        Px base = frogKing();
        Pal p = Ink.ALL;
        int w = p.get('W'), x = p.get('X'), lid = p.get('4'), lash = p.get('1'), tongue = p.get('p');
        Px t1 = base.copy(), t2 = base.copy();
        for (int tx = 7; tx <= 8; tx++) {
            t1.set(tx, 8, tongue);
            t2.set(tx, 8, tongue);
            t2.set(tx, 9, tongue);
        }
        t2.set(7, 10, tongue);
        return new Fx.Seq(base).hold(36).blink(w, x, lid, lash).hold(4).blink(w, x, lid, lash).hold(30)
                .add(t1, 2).add(t2, 3).again(2, 2).hold(24).twinkle(7, 0, Fx.WHITE).hold(10).twinkle(10, 1, Fx.WHITE).hold(18).build();
    }

    /** The heart beats and the two stars sparkle. */
    static Px crystalHeartAnim() {
        Pal p = Ink.gem(Tier.DIAMOND).and(Ink.ALL);
        return new Fx.Seq(crystalHeart()).hold(26).heartbeat(Fx.colors(p, "hlmd"), Fx.WHITE).hold(22)
                .twinkle(2, 2, Fx.WHITE).hold(12).twinkle(11, 3, Fx.WHITE).hold(20).build();
    }

    /** The wings beat twice, then the ruby sparkles. */
    static Px wingedCrownAnim() {
        Px base = wingedCrown();
        Px up = shiftColumns(base, new int[]{-2, -2, -1, -1}), down = shiftColumns(base, new int[]{1, 1, 1, 0});
        return new Fx.Seq(base).hold(34).add(up, 3).hold(3).add(down, 3).hold(3).again(1, 3).hold(3).again(2, 3)
                .hold(24).twinkle(6, 1, Fx.WHITE).hold(20).build();
    }

    /** Moves the wing columns (the outer four on each side) up or down. */
    private static Px shiftColumns(Px base, int[] dy) {
        Px out = base.copy();
        for (int i = 0; i < dy.length; i++) {
            for (int x : new int[]{i, base.w - 1 - i}) {
                for (int y = 0; y < base.h; y++) out.set(x, y, base.get(x, y - dy[i]));
            }
        }
        return out;
    }

    /** The fire of the phoenix flickers all the time. */
    static Px phoenixAnim() {
        int[] ramp = {0xFF5A0E06, 0xFFB8260E, 0xFFF0571A, 0xFFFFA22E, 0xFFFFE27A, 0xFFFFFFFF};
        return Fx.flicker(phoenix(), ramp, 8, 2);
    }

    /** The frog eye looks left and right and blinks. */
    static Px frogEyeAnim() {
        java.util.List<Px> f = new java.util.ArrayList<>();
        f.add(frogEye(0, 0));
        f.add(frogEye(-1.2, 0));
        f.add(frogEye(1.2, 0));
        f.add(frogEye(0, 0.55));
        f.add(frogEye(0, 1));
        int[] order = {0, 1, 0, 2, 0, 3, 4, 3};
        int[] ticks = {40, 24, 6, 24, 30, 2, 3, 2};
        return Px.strip(f, new Anim(order, ticks));
    }

    /** The galaxy turns and the stars twinkle. */
    static Px galaxyAnim() {
        java.util.List<Px> f = new java.util.ArrayList<>();
        for (int i = 0; i < 16; i++) f.add(galaxy(i * Math.PI / 8, i));
        return Fx.loop(f, 3);
    }

    /** The planet turns (a storm moves over it) and a light runs around the ring. */
    static Px planetAnim() {
        java.util.List<Px> f = new java.util.ArrayList<>();
        for (int i = 0; i < 16; i++) f.add(planet(i / 16.0));
        return Fx.loop(f, 3);
    }

    /** Light runs over the gold, then a sparkle (or a heartbeat for the heart). */
    static Px appleAnim(Px base, int sx, int sy, boolean beat) {
        Fx.Seq seq = new Fx.Seq(base).hold(50).sweep(Fx.colors(APPLE, "dmlh"), false).hold(24);
        if (beat) seq.heartbeat(Fx.colors(APPLE, "dmlh"), 0xFFFFF4B8).hold(16);
        return seq.twinkle(sx, sy, Fx.WHITE).hold(20).build();
    }

    /**
     * Bubbles rise in every bottle; on top the frog blinks ('f'), the cap sparkles ('c') or
     * the crown sparkles ('r'); 'n' leaves the top alone. The liquid overlay itself stays still.
     */
    static Map<String, Px> bubbly(Map<String, Px> tex, int[] columns, char extra) {
        Px liquid = tex.get("textures/item/potion_overlay.png");
        Map<String, Px> out = new LinkedHashMap<>();
        for (Map.Entry<String, Px> e : tex.entrySet()) {
            if (e.getValue() == liquid) {
                out.put(e.getKey(), liquid);
                continue;
            }
            java.util.List<Px> frames = Fx.bubbleFrames(e.getValue(), liquid, columns, 36, 12);
            switch (extra) {
                case 'f' -> {
                    Pal p = Ink.ALL;
                    for (int i = 30; i <= 31; i++) frames.set(i, Fx.shutEyes(frames.get(i), p.get('W'), p.get('X'), p.get('4'), p.get('1')));
                }
                case 'c' -> {
                    Fx.star(frames.get(28), 8, 0, Fx.WHITE, false);
                    Fx.star(frames.get(29), 8, 0, Fx.WHITE, true);
                    Fx.star(frames.get(30), 8, 0, Fx.WHITE, true);
                    Fx.star(frames.get(31), 8, 0, Fx.WHITE, false);
                }
                case 'n' -> {
                }
                default -> {
                    Fx.star(frames.get(28), 7, 0, Fx.WHITE, false);
                    Fx.star(frames.get(29), 7, 0, Fx.WHITE, true);
                    Fx.star(frames.get(30), 7, 0, Fx.WHITE, true);
                    Fx.star(frames.get(31), 7, 0, Fx.WHITE, false);
                }
            }
            out.put(e.getKey(), Fx.loop(frames, 2));
        }
        return out;
    }

    /** Mirrors 8-wide half rows into symmetric 16-wide rows. */
    static String[] sym(String... half) {
        String[] out = new String[half.length];
        for (int i = 0; i < half.length; i++) out[i] = half[i] + new StringBuilder(half[i]).reverse();
        return out;
    }

    private static Map<String, Px> totem(Px img) {
        return Art.one("textures/item/totem_of_undying.png", img);
    }

    private static Map<String, Px> pearl(Px img) {
        return Art.one("textures/item/ender_pearl.png", img);
    }

    private static Map<String, Px> apple(Px img) {
        return Art.one("textures/item/golden_apple.png", img);
    }

    // =====================================================================
    // Totems
    // =====================================================================

    /** A frog with a crown, big eyes and a wide smile. */
    static Px frogKing() {
        return Px.of(Ink.ALL, sym(
                ".....u.U",
                "..11.uuU",
                ".1WW1YYR",
                ".1WX1yyy",
                "14554444",
                "14444444",
                "1p414444",
                "13341111",
                ".1333333",
                "..135555",
                ".1313555",
                ".1213555",
                "..123555",
                "..113335",
                ".142111.",
                ".1111..."));
    }

    /** A cut heart gem with silver wings. */
    static Px crystalHeart() {
        Pal p = Ink.gem(Tier.DIAMOND).and(Ink.ALL);
        return Px.of(p,
                "................",
                "................",
                "..*.............",
                "...........*....",
                "s...oo....oo...s",
                "vs.ohho..ollo.Ss",
                "Vvsohhlooollmovs",
                "vVvohlllhllmmoVv",
                "svVohllhlllmdovS",
                ".svVolllhlmmdoS.",
                "..ssvolhlmmdoss.",
                "...ssvolmdoSs...",
                ".....ssomoss....",
                ".......oo.......",
                "................",
                "................");
    }

    /** A crown with rubies and two gold wings. */
    static Px wingedCrown() {
        return Px.of(Ink.ALL, sym(
                "........",
                "......rR",
                "......rq",
                ".......y",
                "y...y..u",
                "uy.yUyyu",
                "Uuy.yuyU",
                "uUuyyuuu",
                ".uUuyuuu",
                "..uuyYuu",
                "...yyyyy",
                "....yuRq",
                "....yYYR",
                ".....yyy",
                "........",
                "........"));
    }

    /** A fire bird rising with open wings. */
    static Px phoenix() {
        Pal p = Pal.of("a", 0x5A0E06, "b", 0xB8260E, "c", 0xF0571A, "e", 0xFFA22E, "f", 0xFFE27A, "g", 0xFFFFFF, "k", 0x1A0805);
        return Px.of(p, sym(
                "........",
                "......af",
                ".....afe",
                "a....acf",
                "ba...aeg",
                "cba..acf",
                "ecba.abe",
                "fecbaabe",
                ".fecbbcc",
                "..fecccc",
                "...aecee",
                "....aeef",
                ".....aaf",
                "....ab.a",
                "...abc..",
                "....a..."));
    }

    // =====================================================================
    // Ender pearls (spheres)
    // =====================================================================

    /** Shades a sphere of radius r at (7.5, 7.5); light from the top left. */
    static Px sphere(double r, java.util.function.DoubleUnaryOperator unused, SphereShade shade) {
        Px img = new Px(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double dx = x - 7.5, dy = y - 7.5, d = Math.hypot(dx, dy);
                if (d > r) continue;
                boolean edge = d > r - 1.0;
                // light: 1 at the top left, 0 at the bottom right
                double nx = dx / r, ny = dy / r;
                double light = Math.max(0, Math.min(1, 0.55 - 0.45 * (nx + ny) / Math.sqrt(2) - 0.25 * (d / r) * (d / r)));
                img.set(x, y, shade.color(x, y, dx, dy, d / r, light, edge));
            }
        }
        return img;
    }

    interface SphereShade {
        int color(int x, int y, double dx, double dy, double dist, double light, boolean edge);
    }

    /** A frog eye: golden green iris, a wide pupil and a wet shine. */
    static Px frogEye() {
        return frogEye(0, 0);
    }

    /**
     * The frog eye looking sideways (look in pixels, minus is left) with the lids closed by
     * a part (0 open, 1 shut).
     */
    static Px frogEye(double look, double shut) {
        int[] iris = {0x3B5A0A, 0x7EA316, 0xB9D92E, 0xE2F56A};
        double r = 6.6;
        Px img = sphere(r, null, (x, y, dx, dy, d, light, edge) -> {
            if (edge) return 0xFF123A1E;
            // lids: the upper one comes down to the middle, the lower one a little up
            double top = -r + shut * r * 1.05, bottom = r - shut * r * 0.45;
            if (shut > 0 && (dy < top || dy > bottom)) {
                boolean rim = dy < top ? dy > top - 1 : dy < bottom + 1;
                return rim ? 0xFF123A1E : light > 0.45 ? 0xFF3FA866 : 0xFF1F6E3E;
            }
            if (d > 0.78) return light > 0.45 ? 0xFF3FA866 : 0xFF1F6E3E;
            if (Math.abs(dy) < 1.4 && Math.abs(dx - look) < 3.2) return 0xFF0A0F08; // pupil
            int i = Math.min(3, (int) (light * 4.2));
            return 0xFF000000 | iris[i];
        });
        return shut >= 0.5 ? img : img.paste(Px.of(Ink.ALL, "**", "*."), 4, 4);
    }

    /** A dark sphere with a spiral galaxy and stars. */
    static Px galaxy() {
        return galaxy(0, 0);
    }

    /** The galaxy turned by rot (radians of the arm pattern); step makes the stars twinkle. */
    static Px galaxy(double rot, int step) {
        Px img = sphere(6.6, null, (x, y, dx, dy, d, light, edge) -> {
            if (edge) return 0xFF0E0624;
            double ang = Math.atan2(dy, dx), rr = d * 6.6;
            double arm = Math.sin(2 * ang - rr * 0.9 + rot);
            int base = Px.mix(0xFF1B0B3E, 0xFF3A1A78, (float) light);
            if (arm > 0.55 && rr > 1.5) return Px.mix(base, 0xFF9B6BFF, (float) (0.35 + 0.5 * (arm - 0.55) / 0.45));
            if (rr < 1.6) return 0xFFF2E6FF;
            if (rr < 2.6) return 0xFFB58CFF;
            return base;
        });
        int[][] stars = {{4, 5}, {10, 4}, {11, 10}, {5, 11}};
        for (int i = 0; i < stars.length; i++) {
            int phase = Math.floorMod(step - i * 4, 16);
            int c = phase < 2 ? 0xFFFFFFFF : phase < 8 ? 0xFFCFE6FF : 0xFF8C7CC8;
            img.set(stars[i][0], stars[i][1], c);
            if (phase == 0) Fx.star(img, stars[i][0], stars[i][1], 0xFFFFFFFF, true);
        }
        return img;
    }

    /** A teal planet with a tilted gold ring. */
    static Px planet() {
        return planet(0);
    }

    /** The planet at a point of its turn (0..1): a storm moves over it, a light runs around the ring. */
    static Px planet(double turn) {
        final double r = 5.2;
        Px img = sphere(r, null, (x, y, dx, dy, d, light, edge) -> {
            if (edge) return 0xFF0B2B3A;
            int band = (int) Math.floor((dy + dx * 0.35) * 0.9);
            int c = Math.floorMod(band, 2) == 0 ? 0xFF1E8FA8 : 0xFF2BB5C4;
            // storm: on the sphere at a longitude that turns with the planet
            double lat = dy / r, half = Math.sqrt(Math.max(0, 1 - lat * lat));
            if (half > 0.05) {
                double lon = Math.asin(Math.max(-1, Math.min(1, (dx / r) / half)));
                double storm = turn * 2 * Math.PI - Math.PI;
                double dl = Math.atan2(Math.sin(lon - storm), Math.cos(lon - storm));
                if (Math.cos(storm) > -0.2 && Math.abs(dl) < 0.42 && Math.abs(lat - 0.28) < 0.17) c = 0xFFFF9D5C;
            }
            return Px.mix(Px.mix(c, 0xFF07303F, 0.5f), Px.mix(c, 0xFFD8FFF8, 0.45f), (float) light);
        });
        // ring: a tilted ellipse, behind the planet on top and in front of it below
        double ca = Math.cos(Math.toRadians(-22)), sa = Math.sin(Math.toRadians(-22));
        double glint = turn * 2 * Math.PI;
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double dx = x - 7.5, dy = y - 7.5;
                double u = dx * ca - dy * sa, v = dx * sa + dy * ca;
                double e = (u * u) / (7.9 * 7.9) + (v * v) / (2.9 * 2.9);
                if (e < 0.5 || e > 1.0) continue;
                boolean onPlanet = Math.hypot(dx, dy) <= r;
                if (onPlanet && v < 0) continue;
                int c = e > 0.82 ? 0xFF7A4C04 : (u < -1 ? 0xFFFFE680 : u < 2 ? 0xFFF5C232 : 0xFFD49A1A);
                double a = Math.atan2(v / 2.9, u / 7.9);
                double da = Math.abs(Math.atan2(Math.sin(a - glint), Math.cos(a - glint)));
                if (e <= 0.82 && da < 0.35) c = 0xFFFFFFFF;
                else if (e <= 0.82 && da < 0.7) c = Px.mix(c, 0xFFFFFFFF, 0.5f);
                img.set(x, y, c);
            }
        }
        return img;
    }

    // =====================================================================
    // Potions: one body shape, a top for drinking, splash and lingering
    // =====================================================================

    /** Glass outline c, shine e, faint shine E, liquid 6 (dark) to 9 (light). */
    private static final Pal GLASS = Ink.ALL.and(Ink.gem(Tier.DIAMOND)).with("c", 0x1B2B40, "e", 0xB0FFFFFF, "E", 0x50FFFFFF,
            "9", 0xFFFFFF, "8", 0xE2E2E2, "7", 0xC0C0C0, "6", 0x9A9A9A, "L", 0xB48CFF, "M", 0x5E3FA6);

    private static final String LIQUID = "6789";

    /**
     * Builds potion.png, splash_potion.png, lingering_potion.png and the shared liquid overlay.
     * The liquid digits of the body go to the overlay (Minecraft tints it with the potion color)
     * and stay see-through in the bottle. Each top replaces the first rows of the body.
     */
    static Map<String, Px> potions(String[] body, String[] drink, String[] splash, String[] linger) {
        Map<String, Px> out = new LinkedHashMap<>();
        out.put("textures/item/potion.png", bottle(body, drink));
        out.put("textures/item/splash_potion.png", bottle(body, splash));
        out.put("textures/item/lingering_potion.png", bottle(body, linger));
        String[] liquid = new String[body.length];
        for (int i = 0; i < body.length; i++) liquid[i] = body[i].replaceAll("[^" + LIQUID + "]", ".");
        out.put("textures/item/potion_overlay.png", Px.of(GLASS, liquid));
        return out;
    }

    private static Px bottle(String[] body, String[] top) {
        String[] rows = body.clone();
        System.arraycopy(top, 0, rows, 0, top.length);
        for (int i = 0; i < rows.length; i++) rows[i] = rows[i].replaceAll("[" + LIQUID + "]", ".");
        return Px.of(GLASS, rows);
    }

    /** Menu picture: a red splash potion (with its bubbles if it has some). */
    static Px potionPreview(Map<String, Px> tex) {
        Px liquid = Art.still(tex.get("textures/item/potion_overlay.png")).copy();
        for (int i = 0; i < liquid.p.length; i++) {
            int c = liquid.p[i];
            if ((c >>> 24) == 0) continue;
            float k = ((c >> 16) & 255) / 255f;
            liquid.p[i] = Px.rgb((int) (0xF8 * k), (int) (0x24 * k), (int) (0x23 * k));
        }
        return Fx.perFrame(tex.get("textures/item/splash_potion.png"), f -> liquid.copy().paste(f, 0, 0));
    }

    /** Round flask with a frog as stopper. Splash has a gold collar, lingering a purple one. */
    static Map<String, Px> frogFlask() {
        String[] body = {
                "................",
                "................",
                "................",
                "................",
                "................",
                ".....c9988c.....",
                "...cc999888cc...",
                "..ce999988877c..",
                ".ce99999888777c.",
                ".ce99998888777c.",
                ".c999988887777c.",
                ".c998888877776c.",
                ".c988888777766c.",
                "..c8887777666c..",
                "...cc777666cc...",
                ".....cccccc....."};
        String[] frog = {
                ".....11..11.....",
                "....1WX11XW1....",
                "....14444441....",
                "....1p3223p1....",
                ".....c1111c....."};
        return potions(body, frog,
                append(frog, "....yuUUUUuy...."),
                append(frog, "....MLLLLLLM...."));
    }

    /** A bottle cut like a gem with a silver cap. */
    static Map<String, Px> crystalVial() {
        String[] body = {
                "................",
                "................",
                "................",
                "................",
                "......c99c......",
                ".....c9998c.....",
                "....c999988c....",
                "...c99999888c...",
                "..ce999988887c..",
                ".ce99999888777c.",
                ".c998888877776c.",
                "..c8888777766c..",
                "...c87777666c...",
                "....c776666c....",
                ".....c7666c.....",
                "......cccc......"};
        String[] cap = {
                ".......oo.......",
                "......olho......",
                "......svvs......",
                ".....sSvvSs....."};
        return potions(body, cap,
                append(cap, ".....yuUUuy....."),
                append(cap, ".....MLLLLM....."));
    }

    /** A drop shaped bottle with a gold crown. */
    static Map<String, Px> royalFlask() {
        String[] body = {
                "................",
                "................",
                "................",
                "................",
                "................",
                "......c99c......",
                ".....c9998c.....",
                "....c999988c....",
                "...ce9999888c...",
                "..ce999998887c..",
                ".c999998888777c.",
                ".c998888877776c.",
                ".c988888777766c.",
                "..c8887777666c..",
                "...cc777666cc...",
                ".....cccccc....."};
        String[] crown = {
                ".....u.uu.u.....",
                ".....uuuuuu.....",
                ".....yRuuRy.....",
                "......yYYy......",
                "......cyyc......"};
        return potions(body, crown,
                append(crown, ".....rRRRRr....."),
                append(crown, ".....MLLLLM....."));
    }

    static String[] append(String[] rows, String row) {
        String[] out = java.util.Arrays.copyOf(rows, rows.length + 1);
        out[rows.length] = row;
        return out;
    }

    // =====================================================================
    // Golden apples
    // =====================================================================

    private static final Pal APPLE = Ink.ALL.with("o", 0x5A3605, "d", 0xA8700E, "m", 0xE3AA24, "l", 0xFFD84F, "h", 0xFFF4B8);

    /** A golden apple with a lily pad leaf and a small pink flower. */
    static Px lilyApple() {
        return Px.of(APPLE,
                "................",
                ".........11.....",
                "......b.1441....",
                "......bp4331....",
                "....ooBpp21oo...",
                "...ohhlboollmo..",
                "..ohhllnlllmmmo.",
                "..ohlllllllmmmo.",
                "..ohllllllmmmdo.",
                "..olllllllmmmdo.",
                "..olllllmmmmddo.",
                "..olllmmmmmddo..",
                "...olmmmmmdddo..",
                "....odmmdddoo...",
                ".....oo..oo.....",
                "................");
    }

    /** A golden apple cut like a gem. */
    static Px gemApple() {
        return Px.of(APPLE,
                "................",
                "........b.......",
                ".......bB.13....",
                "........B3441...",
                "....oooooB111...",
                "...ohhhhUllmo...",
                "..ohhhhhUlllmo..",
                "..ohhhhUllllmo..",
                "..oUUUUlllmmmo..",
                "..ollllUmmmmdo..",
                "..olllllUmmddo..",
                "...ollllUmmdo...",
                "...ommmmUdddo...",
                "....odddUddo....",
                ".....oooooo.....",
                "................");
    }

    /** A heart shaped golden apple with a crown leaf. */
    static Px heartApple() {
        return Px.of(APPLE,
                "................",
                "......u.u.u.....",
                "......uuuuu.....",
                ".......yRy......",
                "..ooo...b..ooo..",
                ".ohhlo.oBo.ollo.",
                "ohhhllooollllmmo",
                "ohhlllllllllmmmo",
                "ohllllllllllmmdo",
                ".ollllllllmmmdo.",
                ".olllllllmmmddo.",
                "..olllmmmmmddo..",
                "...olmmmmmddo...",
                "....olmmmddo....",
                ".....odddoo.....",
                "......ooo.......");
    }
}
