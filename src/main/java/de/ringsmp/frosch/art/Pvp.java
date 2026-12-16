package de.ringsmp.frosch.art;

import java.util.Map;

/**
 * The PvP set: the shapes stay close to vanilla so nothing looks strange in a fight, but
 * every texture is drawn new: crisp outlines, a bright cutting edge, a gem in the guard,
 * bigger potion liquid and a calm glint.
 */
final class Pvp {
    private Pvp() {
    }

    static void register() {
        Art.add("pvp_sword", "sword", "Duel blade", "pvp", () -> Art.tiered("sword", Pvp::sword), Art.diamond("sword"));
        Art.add("pvp_pickaxe", "pickaxe", "Duel pick", "pvp", () -> Art.tiered("pickaxe", Pvp::pick), Art.diamond("pickaxe"));
        Art.add("pvp_axe", "axe", "Duel axe", "pvp", () -> Art.tiered("axe", Pvp::axe), Art.diamond("axe"));
        Art.add("pvp_shovel", "shovel", "Duel spade", "pvp", () -> Art.tiered("shovel", Pvp::shovel), Art.diamond("shovel"));
        Art.add("pvp_totem", "totem", "Clean totem", "pvp", () -> Art.one("textures/item/totem_of_undying.png", totem()), null);
        Art.add("pvp_pearl", "pearl", "Clear pearl", "pvp", () -> Art.one("textures/item/ender_pearl.png", pearl()), null);
        Art.add("pvp_apple", "gapple", "Shiny apple", "pvp", () -> Art.one("textures/item/golden_apple.png", apple()), null);
        Art.add("pvp_potion", "potion", "Clear bottles", "pvp", Pvp::potions, Charms::potionPreview);
        Art.add("pvp_crystal", "end_crystal", "Clean crystal", "pvp", () -> Gear.crystal(glass(), core(), 0x221A2A), Gear::crystalPreview);
        Art.add("pvp_shield", "shield", "Duel shield", "pvp", () -> Gear.shield(Gear.Shield.PVP), Gear::shieldPreview);
        Art.add("pvp_hotbar", "hotbar", "Clean", "pvp", () -> Gear.hotbar(0x9A0C0C10, 0xD0B9BCC6, 0xFFFFFFFF, 3), Gear::hotbarPreview);
        Art.add("pvp_glint", "glint", "Soft glint", "pvp", () -> Gear.glint(3), Gear::glintPreview);
    }

    /** Wooden handle: dark outline, wrap with a light stripe every third step. */
    private static void handle(Px img, Pal pal, int t0, int t1) {
        Diag.handle(img, pal, t0, t1, 'b', t -> Math.floorMod(t, 3) == 0 ? 'N' : 'n');
    }

    // =====================================================================
    // Sword: a little shorter than vanilla, bright edge, gem in the guard
    // =====================================================================

    static Px sword(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        Px img = new Px(16, 16);
        Diag.draw(img, (s, t) -> {
            int d = s - Diag.C;
            if (t < -2 || t > 13) return false;
            return t >= 12 ? d >= -1 && d <= 1 : d >= -1 && d <= 2;
        }, (s, t, edge) -> {
            int d = s - Diag.C;
            if (edge) return pal.get('o');
            if (d <= 0) return pal.get(t >= 2 ? 'h' : 'l');
            return pal.get(t <= 0 ? 'd' : t == 7 || t == 8 ? 'l' : 'm');
        });
        handle(img, pal, -13, -5);
        // guard: metal arms that bend a little toward the tip, the tier gem in the middle
        Diag.draw(img, (s, t) -> {
            int ds = Math.abs(s - Diag.C);
            return ds <= 5 && t >= -4 && t <= (ds >= 4 ? -1 : -2);
        }, (s, t, edge) -> {
            int ds = s - Diag.C;
            if (edge) return pal.get('o');
            if (ds == 0) return pal.get('A');
            if (Math.abs(ds) == 1) return pal.get('a');
            return pal.get(t >= -2 ? 'l' : 'm');
        });
        img.paste(Px.of(pal, ".o.", "oAo", ".o."), 0, 13);
        return img;
    }

    // =====================================================================
    // Pickaxe: the classic arc, a metal collar at the handle
    // =====================================================================

    static Px pick(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        Px img = new Px(16, 16);
        handle(img, pal, -15, 5);
        double r1 = 8.0, shift = 1.6, r2 = r1 - 2.2;
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0, y = (s - t) / 2.0;
            double d1 = Math.hypot(x - 6.5, y - 8.5), d2 = Math.hypot(x - 6.5 + shift, y - 8.5 - shift);
            return d1 <= r1 && d2 > r2 && t >= 1;
        }, (s, t, edge) -> {
            if (edge) return pal.get('o');
            double x = (s + t) / 2.0, y = (s - t) / 2.0;
            double d1 = Math.hypot(x - 6.5, y - 8.5);
            int ds = s - Diag.C;
            if (r1 - d1 < 1.4) return pal.get(ds < 0 ? 'h' : 'l');
            return pal.get(Math.abs(ds) <= 1 ? 'm' : ds < 0 ? 'l' : 'd');
        });
        // collar where the handle meets the head
        Diag.dot(img, pal, 15, 3, 'd');
        Diag.dot(img, pal, 15, 5, 'm');
        return img;
    }

    // =====================================================================
    // Axe: a wide bit with a bright edge on the left
    // =====================================================================

    static Px axe(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        Px img = new Px(16, 16);
        handle(img, pal, -15, 9);
        // a broad bit to the upper left with a bright cutting edge, a smaller lobe behind the handle
        final double[] bit = {3.2, 3.6, 3.9, 4.0, 3.6, 2.6}; // half width along the handle for d = -1 .. -6
        Diag.draw(img, (s, t) -> {
            int d = s - Diag.C;
            if (d < -6 || d > 4) return false;
            double hw = d < 0 ? bit[-d - 1] : d == 0 ? 2.4 : 2.2 - (d - 1) * 0.3;
            return Math.abs(t - (d < 0 ? 5.3 : 5.5)) <= hw;
        }, (s, t, edge) -> {
            int d = s - Diag.C;
            if (edge) return pal.get('o');
            if (d <= -5) return pal.get('h');
            if (d >= 1) return pal.get(d >= 3 ? 'm' : 'd');
            if (t <= 2) return pal.get('d');
            return pal.get(d <= -3 ? 'l' : 'm');
        });
        return img;
    }

    // =====================================================================
    // Shovel: a rounded blade with a short point
    // =====================================================================

    static Px shovel(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        Px img = new Px(16, 16);
        handle(img, pal, -15, 5);
        final double cx = 11.5, cy = 3.5, r2 = Math.sqrt(2);
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy;
            double u = (x - y) / r2, v = (x + y) / r2;
            if (u < -3.2) return false;
            double half = u < 1.6 ? 3.0 : 3.0 * (1 - (u - 1.6) / 2.7);
            return Math.abs(v) <= half;
        }, (s, t, edge) -> {
            if (edge) return pal.get('o');
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy;
            double u = (x - y) / r2, v = (x + y) / r2;
            if (u < -2.2) return pal.get('d');
            return pal.get(v < -1.0 ? 'h' : v < 0.3 ? 'l' : v < 1.4 ? 'm' : 'd');
        });
        return img;
    }

    // =====================================================================
    // Totem, pearl, apple
    // =====================================================================

    /** The classic totem figure, cleaner: green eyes, short arms, a belt. */
    static Px totem() {
        return Px.of(Ink.ALL, Charms.sym(
                "........",
                ".....yyy",
                "....yuUU",
                "....yuUU",
                "....y43u",
                "....y32u",
                "....yuuy",
                "..yyyYuu",
                ".yuUyYuU",
                "..yuyYuU",
                "...yyYYu",
                ".....yY3",
                ".....yYY",
                "....yuYy",
                "....yyy.",
                "........"));
    }

    /** A teal pearl with a dark core and a clear shine. */
    static Px pearl() {
        return Charms.sphere(6.0, null, (x, y, dx, dy, d, light, edge) -> {
            if (edge) return 0xFF052520;
            int base = Px.mix(0xFF0C4F45, 0xFF2CC0A2, (float) light);
            if (d < 0.38) return Px.mix(0xFF06302A, 0xFF0F5A4E, (float) light);
            if (d < 0.52) return Px.mix(base, 0xFF06302A, 0.45f);
            if (d > 0.82) return Px.mix(base, 0xFF052520, 0.35f);
            return base;
        }).paste(Px.of(Ink.ALL, "**", "*."), 4, 4);
    }

    private static final Pal APPLE = Ink.ALL.with("o", 0x5A3605, "d", 0xA8700E, "m", 0xE3AA24, "l", 0xFFD84F, "h", 0xFFF4B8);

    /** The vanilla shape with a glossy shine and a fresh leaf. */
    static Px apple() {
        return Px.of(APPLE,
                "................",
                "........bb......",
                ".......bB..22...",
                "....oo.B.2443...",
                "...ohhoBo3332...",
                "..ohhhlooollmo..",
                ".ohhhllllllmmmo.",
                ".ohhlllllllmmmo.",
                ".ohllllllllmmdo.",
                ".olllllllllmmdo.",
                ".ollllllllmmmdo.",
                "..olllllmmmmdo..",
                "..ommlmmmmmddo..",
                "...oddmmmddoo...",
                "....ooo.ooo.....",
                "................");
    }

    // =====================================================================
    // Potions: a vanilla-like flask with a big window of liquid
    // =====================================================================

    static Map<String, Px> potions() {
        String[] body = {
                "................",
                "................",
                "................",
                "................",
                "................",
                "......c99c......",
                "......c98c......",
                "....cc9988cc....",
                "...ce9999888c...",
                "..ce999988887c..",
                "..ce999888877c..",
                "..c9998888777c..",
                "..c9988887776c..",
                "...c88777666c...",
                "....cc7666cc....",
                "......cccc......"};
        String[] cork = {
                "................",
                "................",
                "......bNNb......",
                "......bnBb......",
                ".....cvVVvc....."};
        String[] splash = {
                "........rq......",
                ".......rRRq.....",
                "......rRRRr.....",
                "......rrRrr.....",
                ".....cvVVvc....."};
        String[] linger = {
                ".......LL.......",
                "......LMML......",
                "......MLLM......",
                "......MMMM......",
                ".....cvVVvc....."};
        return Charms.potions(body, cork, splash, linger);
    }

    // =====================================================================
    // End crystal: thin white frames, a clear pink core
    // =====================================================================

    static Px glass() {
        return Px.of(Ink.ALL,
                "VVVVVVVVVVVVVVVV",
                "Vv............vV",
                "V..............V",
                "V..............V",
                "V..............V",
                "V..............V",
                "V..............V",
                "V..............V",
                "V..............V",
                "V..............V",
                "V..............V",
                "V..............V",
                "V..............V",
                "V..............V",
                "Vv............vV",
                "VVVVVVVVVVVVVVVV");
    }

    static Px core() {
        Px img = new Px(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double d = Math.hypot(x - 7.5, y - 7.5) / 10.6;
                int c;
                if (x == 0 || y == 0 || x == 15 || y == 15) c = 0xFF3A0F3F;
                else if (d < 0.16) c = 0xFFFFE6FA;
                else if (d < 0.3) c = 0xFFFF9BE9;
                else c = Px.mix(0xFFE04BC8, 0xFF6A1A86, (float) ((d - 0.3) / 0.55));
                img.set(x, y, c);
            }
        }
        return img;
    }
}
