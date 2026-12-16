package de.ringsmp.frosch.art;

/** Original swords. Every design comes in all seven tiers. */
final class Swords {
    private Swords() {
    }

    static void register() {
        Art.add("lily_blade", "sword", "Lily blade", "frosch", () -> Art.tiered("sword", Swords::lilyAnim), Art.diamond("sword"));
        Art.add("shard_blade", "sword", "Shard blade", "crystal", () -> Art.tiered("sword", Swords::shardAnim), Art.diamond("sword"));
        Art.add("ring_sabre", "sword", "Ring sabre", "royal", () -> Art.tiered("sword", Swords::sabreAnim), Art.diamond("sword"));
        Art.add("katana", "sword", "Katana", null, () -> Art.tiered("sword", t -> shine(katana(t), t)), Art.diamond("sword"));
        Art.add("short_blade", "sword", "Short blade", null, () -> Art.tiered("sword", t -> shine(shortBlade(t), t)), Art.diamond("sword"));
    }

    // ---------- animations ----------

    /** A light runs up the blade every few seconds. */
    static Px shine(Px img, Tier tier) {
        return new Fx.Seq(img).hold(64).sweep(Fx.colors(tier.pal, "dmlh"), true).hold(12).build();
    }

    /** Shine on the blade, and the frog guard blinks twice now and then. */
    static Px lilyAnim(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        int w = pal.get('W'), x = pal.get('X'), lid = pal.get('3'), lash = pal.get('1');
        return new Fx.Seq(lily(tier)).hold(46).sweep(Fx.colors(tier.pal, "dmlh"), true).hold(30)
                .blink(w, x, lid, lash).hold(4).blink(w, x, lid, lash).hold(24).build();
    }

    /** Light runs over the crystal, sparkles jump from facet to facet and to the pommel gem. */
    static Px shardAnim(Tier tier) {
        Pal pal = Ink.gem(tier).and(Ink.ALL);
        return new Fx.Seq(shard(tier)).hold(30).sweep(Fx.colors(pal, "dmlh"), true).hold(16)
                .twinkle(9, 6, Fx.WHITE).hold(12).twinkle(11, 4, Fx.WHITE).hold(12).twinkle(1, 13, Fx.WHITE).hold(18).build();
    }

    /** The gold inlay flashes, then the ruby in the guard sparkles. */
    static Px sabreAnim(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        return new Fx.Seq(sabre(tier)).hold(44).sweep(Fx.colors(pal, "dlhu"), true).hold(24)
                .twinkle(6, 9, Fx.WHITE).hold(20).build();
    }

    /** Leaf shaped blade, a frog head as guard and a lily pad pommel. */
    static Px lily(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        Px img = new Px(16, 16);
        Diag.blade(img, pal, -1, 15, t -> t >= 14 ? 1 : t >= 11 ? 2 : t >= 5 ? 3 : 2, (d, k, t) -> {
            if (d == -(k - 1)) return 'h';
            if (d < 0) return 'l';
            if (d == 0) return k == 3 ? 'l' : 'm';
            return d == k - 1 ? 'd' : 'm';
        });
        // frog head with the blade coming out of its mouth, a green stem and a lily pad
        img.paste(Px.of(pal,
                "................",
                "................",
                "................",
                "................",
                "................",
                "....11..........",
                "...1WX1.........",
                "...1WW1.........",
                "...1244.........",
                "...1314411......",
                "....1313WX1.....",
                "...13122WW1.....",
                "..121.1111......",
                "1131............",
                "431.............",
                "321............."), 0, 0);
        return img;
    }

    /** Blade of cut crystal with spikes; every tier is its own gem. */
    static Px shard(Tier tier) {
        Pal pal = Ink.gem(tier).and(Ink.ALL);
        Px img = new Px(16, 16);
        Diag.blade(img, pal, -1, 15, t -> t >= 14 ? 1 : t >= 12 ? 2 : (t >= 1 && Math.floorMod(t - 2, 4) == 0) ? 3 : 2,
                (d, k, t) -> {
                    int seg = Math.floorMod(t - 2, 4);
                    if (seg == 0) return d < 0 ? 'l' : 'd';
                    if (d < 0) return seg == 1 ? 'h' : 'l';
                    if (d == 0) return seg == 1 ? 'l' : 'm';
                    return 'm';
                });
        Diag.handle(img, pal, -13, -5, 'K', t -> Math.floorMod(t, 4) == 3 ? 'v' : 'k');
        // crystal cross guard with a bright center and a gem pommel
        Diag.guard(img, pal, -3, 1, 4, 'o', (dt, ds) -> ds == 0 ? 'h' : dt > 0 ? 'l' : 'm');
        img.set(13, 2, pal.get('*'));
        img.paste(Px.of(pal,
                ".o..",
                "ohlo",
                "olm.",
                ".o.."), 0, 12);
        return img;
    }

    /** Blade with a gold inlay, a knuckle ring and a ruby. */
    static Px sabre(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        Px img = new Px(16, 16);
        Diag.blade(img, pal, -1, 15, t -> t >= 14 ? 1 : 2, (d, k, t) -> {
            if (d < 0) return 'h';
            if (d == 0) return t <= 8 ? 'u' : 'l';
            return 'd';
        });
        Diag.handle(img, pal, -13, -5, 'r', t -> (t + 40) % 4 == 3 ? 'u' : 'R');
        Diag.guard(img, pal, -3, 1, 4, 'y', (dt, ds) -> ds == 0 ? 'R' : dt > 0 ? 'U' : dt < 0 ? 'Y' : 'u');
        // knuckle ring
        img.paste(Px.of(pal,
                ".yy.",
                "y..y",
                "yu.y",
                ".yy."), 1, 9);
        img.paste(Px.of(pal,
                "yu.",
                "uY.",
                "..."), 0, 13);
        return img;
    }

    /** Slim blade with a bright edge, a round guard and a wrapped grip. */
    static Px katana(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        Px img = new Px(16, 16);
        Diag.draw(img, (s, t) -> {
            int d = s - Diag.C;
            int hi = t >= 14 ? 0 : t >= 12 ? 1 : 2;
            return t >= -2 && t <= 15 && d >= -1 && d <= hi;
        }, (s, t, edge) -> pal.get(edge ? 'o' : s - Diag.C == 0 ? 'h' : 'm'));
        Diag.handle(img, pal, -15, -5, 'K', t -> Math.floorMod(t, 4) == 1 ? 'w' : 'k');
        // round guard
        img.paste(Px.of(pal,
                ".yy.",
                "yuYy",
                "yYYy",
                ".yy."), 5, 7);
        return img;
    }

    /** A short blade that covers less of the screen. */
    static Px shortBlade(Tier tier) {
        Pal pal = tier.pal.and(Ink.ALL);
        Px img = new Px(16, 16);
        Diag.blade(img, pal, -1, 9, t -> t >= 8 ? 1 : 2, (d, k, t) -> d < 0 ? 'h' : d == 0 ? 'l' : 'm');
        Diag.handle(img, pal, -11, -5, 'b', t -> (t + 40) % 4 == 1 ? 'N' : 'n');
        Diag.guard(img, pal, -3, 1, 3, 'K', (dt, ds) -> ds == 0 ? 'A' : dt > 0 ? 'G' : 'k');
        img.paste(Px.of(pal,
                ".K.",
                "KaK",
                ".K."), 1, 12);
        return img;
    }
}
