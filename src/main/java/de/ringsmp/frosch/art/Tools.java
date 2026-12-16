package de.ringsmp.frosch.art;

/** Original pickaxes, axes and shovels in the three themes, each in all seven tiers. */
final class Tools {
    private Tools() {
    }

    static void register() {
        Art.add("lily_pickaxe", "pickaxe", "Lily pick", "frosch", () -> Art.tiered("pickaxe", t -> anim(pick(t, Style.FROSCH), t, Style.FROSCH, 9, 3)), Art.diamond("pickaxe"));
        Art.add("shard_pickaxe", "pickaxe", "Shard pick", "crystal", () -> Art.tiered("pickaxe", t -> anim(pick(t, Style.CRYSTAL), t, Style.CRYSTAL, 12, 3)), Art.diamond("pickaxe"));
        Art.add("crown_pickaxe", "pickaxe", "Crown pick", "royal", () -> Art.tiered("pickaxe", t -> anim(pick(t, Style.ROYAL), t, Style.ROYAL, 11, 4)), Art.diamond("pickaxe"));
        Art.add("lily_axe", "axe", "Lily axe", "frosch", () -> Art.tiered("axe", t -> anim(axe(t, Style.FROSCH), t, Style.FROSCH, -1, -1)), Art.diamond("axe"));
        Art.add("shard_axe", "axe", "Shard axe", "crystal", () -> Art.tiered("axe", t -> anim(axe(t, Style.CRYSTAL), t, Style.CRYSTAL, 7, 1)), Art.diamond("axe"));
        Art.add("crown_axe", "axe", "Crown axe", "royal", () -> Art.tiered("axe", t -> anim(axe(t, Style.ROYAL), t, Style.ROYAL, 11, 4)), Art.diamond("axe"));
        Art.add("lily_shovel", "shovel", "Lily spade", "frosch", () -> Art.tiered("shovel", t -> anim(shovel(t, Style.FROSCH), t, Style.FROSCH, -1, -1)), Art.diamond("shovel"));
        Art.add("shard_shovel", "shovel", "Shard spade", "crystal", () -> Art.tiered("shovel", t -> anim(shovel(t, Style.CRYSTAL), t, Style.CRYSTAL, 12, 2)), Art.diamond("shovel"));
        Art.add("crown_shovel", "shovel", "Crown spade", "royal", () -> Art.tiered("shovel", t -> anim(shovel(t, Style.ROYAL), t, Style.ROYAL, -1, -1)), Art.diamond("shovel"));
    }

    enum Style {FROSCH, CRYSTAL, ROYAL}

    /**
     * Light runs over the head every few seconds; then the frog eyes blink (Frosch) or a
     * sparkle pops up at (sx, sy) (sx < 0: none).
     */
    static Px anim(Px img, Tier tier, Style st, int sx, int sy) {
        Pal pal = pal(tier, st);
        Fx.Seq seq = new Fx.Seq(img).hold(56).sweep(Fx.colors(pal, st == Style.ROYAL ? "mlhu" : "mlh"), false).hold(26);
        if (st == Style.FROSCH && sx >= 0) {
            int w = pal.get('W'), x = pal.get('X'), lid = pal.get('3'), lash = pal.get('1');
            seq.blink(w, x, lid, lash).hold(4).blink(w, x, lid, lash).hold(16);
        } else if (sx >= 0) {
            seq.twinkle(sx, sy, Fx.WHITE).hold(16);
        }
        return seq.build();
    }

    private static Pal pal(Tier tier, Style st) {
        return (st == Style.CRYSTAL ? Ink.gem(tier) : tier.pal).and(Ink.ALL);
    }

    /** The handle of every tool: from the bottom left corner up to t = top. */
    private static void handle(Px img, Pal pal, Style st, int top) {
        switch (st) {
            case FROSCH -> Diag.handle(img, pal, -15, top, '1', t -> Math.floorMod(t, 4) == 1 ? '3' : '2');
            case CRYSTAL -> Diag.handle(img, pal, -15, top, 'K', t -> Math.floorMod(t, 6) == 1 ? 'v' : 'k');
            case ROYAL -> Diag.handle(img, pal, -15, top, 'r', t -> Math.floorMod(t, 6) == 3 ? 'u' : 'R');
        }
    }

    /** End cap at the bottom left. */
    private static void cap(Px img, Pal pal, Style st) {
        switch (st) {
            case FROSCH -> img.paste(Px.of(pal, "1..", "41.", "321"), 0, 13);
            case CRYSTAL -> img.paste(Px.of(pal, "o..", "ho.", "lmo"), 0, 13);
            case ROYAL -> img.paste(Px.of(pal, "y..", "uy.", "Yuy"), 0, 13);
        }
    }

    // =====================================================================
    // Pickaxe: a crescent over the handle top
    // =====================================================================

    static Px pick(Tier tier, Style st) {
        Pal pal = pal(tier, st);
        Px img = new Px(16, 16);
        handle(img, pal, st, 5);
        // outer circle around (6.5, 8.5), inner circle moved toward the handle: thick middle, thin ends
        double r1 = st == Style.CRYSTAL ? 8.6 : 8.2, shift = 1.5, r2 = r1 - 2.1;
        int tMin = st == Style.CRYSTAL ? 0 : 2;
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0, y = (s - t) / 2.0;
            double d1 = Math.hypot(x - 6.5, y - 8.5), d2 = Math.hypot(x - 6.5 + shift, y - 8.5 - shift);
            return d1 <= r1 && d2 > r2 && t >= tMin;
        }, (s, t, edge) -> {
            if (edge) return pal.get('o');
            double x = (s + t) / 2.0, y = (s - t) / 2.0;
            double d1 = Math.hypot(x - 6.5, y - 8.5);
            boolean outer = r1 - d1 < 1.6;
            int ds = s - Diag.C;
            return switch (st) {
                case FROSCH -> pal.get(outer ? (ds < 0 ? 'h' : 'l') : 'm');
                case CRYSTAL -> pal.get(Math.floorMod(ds, 6) < 3 ? (outer ? 'h' : 'l') : (outer ? 'l' : 'd'));
                case ROYAL -> pal.get(Math.abs(ds) <= 1 ? 'u' : outer ? (ds < 0 ? 'h' : 'l') : 'm');
            };
        });
        switch (st) {
            case FROSCH -> img.paste(Px.of(pal, ".11.", "1WX1", "1WW1", ".11."), 9, 3);
            case CRYSTAL -> img.set(12, 3, pal.get('*'));
            case ROYAL -> img.paste(Px.of(pal, ".y.", "yRy", ".y."), 10, 3);
        }
        cap(img, pal, st);
        return img;
    }

    // =====================================================================
    // Axe: a blade on the upper left of the handle top
    // =====================================================================

    static Px axe(Tier tier, Style st) {
        Pal pal = pal(tier, st);
        Px img = new Px(16, 16);
        String[] head = switch (st) {
            // bearded blade with a wide edge and a green collar
            case FROSCH -> new String[]{
                    ".oo.............",
                    "ohho............",
                    "ohlho...........",
                    "ohllhooo1111....",
                    "ohllllmm2433....",
                    "ohllmmmd1223....",
                    "olmmddooo11.....",
                    "olmdo...........",
                    "omdo............",
                    ".oo.............",
            };
            // a cluster of crystal spikes
            case CRYSTAL -> new String[]{
                    "......o.........",
                    ".....oho.oo.....",
                    "...oohlloho.....",
                    "..ohhllllmo.....",
                    ".ohhllmmmmo.....",
                    "..olmmmmddo.....",
                    "...oomddddo.....",
                    ".....oodoo......",
                    ".......o........",
            };
            // half moon blade, a gold collar and a back spike
            case ROYAL -> new String[]{
                    "....oo..........",
                    "...ohho.........",
                    "..ohllmo........",
                    "..ohlmmmoyy.....",
                    "..olmmmmyuUy....",
                    "..olmmmdyYuyy...",
                    "...odmmdoyyuUy..",
                    "....oddo..yyy...",
                    ".....oo.........",
            };
        };
        img.paste(Px.of(pal, head), st == Style.FROSCH ? 2 : 1, 0);
        handle(img, pal, st, 9);
        cap(img, pal, st);
        return img;
    }

    // =====================================================================
    // Shovel: a spade at the handle top
    // =====================================================================

    static Px shovel(Tier tier, Style st) {
        Pal pal = pal(tier, st);
        Px img = new Px(16, 16);
        handle(img, pal, st, 5);
        // u runs along the handle toward the tip, v across it (v < 0 is the lit upper left side)
        final double cx = 11.5, cy = 3.5, r2 = Math.sqrt(2);
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy;
            double u = (x - y) / r2, v = (x + y) / r2;
            if (u < -3.3) return false;
            return switch (st) {
                // round lily pad with a notch at the tip
                case FROSCH -> (u * u) / (3.9 * 3.9) + (v * v) / (3.0 * 3.0) <= 1 && !(u > 2.4 && Math.abs(v) < 0.8);
                // cut gem
                case CRYSTAL -> Math.abs(u) / 4.4 + Math.abs(v) / 3.1 <= 1;
                // a spade from a deck of cards
                case ROYAL -> (u >= -0.8 && Math.abs(v) <= (4.3 - u) * 0.68)
                        || Math.pow(u + 1.1, 2) + Math.pow(Math.abs(v) - 1.45, 2) <= 1.8 * 1.8;
            };
        }, (s, t, edge) -> {
            if (edge) return pal.get('o');
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy;
            double u = (x - y) / r2, v = (x + y) / r2;
            if (st == Style.ROYAL && u < -2.2) return pal.get(u < -2.8 ? 'Y' : 'u');
            if (st == Style.CRYSTAL) return pal.get(v < -0.4 ? (u > 0 ? 'h' : 'l') : v < 0.4 ? 'l' : (u > 0 ? 'm' : 'd'));
            return pal.get(v < -1.2 ? 'h' : v < 0.2 ? 'l' : v < 1.3 ? 'm' : 'd');
        });
        if (st == Style.CRYSTAL) img.set(12, 2, pal.get('*'));
        cap(img, pal, st);
        return img;
    }
}
