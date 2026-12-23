package de.slyrex.frosch.art;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The Inferno set: dark iron and basalt with lava that flows through the cracks. */
final class Inferno {
    private Inferno() {
    }

    /** Lava from almost black (a) to white hot (g); burnt metal x z Z. */
    private static final Pal HOT = Ink.ALL.and(Pal.of("a", 0x3A0A04, "c", 0x9C2207, "e", 0xE9500F, "f", 0xFF9A22, "g", 0xFFD957, "i", 0xFFF6C8,
            "x", 0x170C0E, "z", 0x3A2427, "Z", 0x664044));
    private static final int[] LAVA = {0xFF9C2207, 0xFFD23C0A, 0xFFF26A14, 0xFFFF9A22, 0xFFFFD957, 0xFFFFF6C8};

    static void register() {
        Art.add("lava_sword", "sword", "Flame blade", "inferno", () -> Art.tiered("sword", t -> flow(Inferno::sword, t)), Art.diamond("sword"));
        Art.add("lava_pickaxe", "pickaxe", "Magma pick", "inferno", () -> Art.tiered("pickaxe", t -> flow(Inferno::pick, t)), Art.diamond("pickaxe"));
        Art.add("lava_axe", "axe", "Hell cleaver", "inferno", () -> Art.tiered("axe", t -> flow(Inferno::axe, t)), Art.diamond("axe"));
        Art.add("lava_shovel", "shovel", "Cinder spade", "inferno", () -> Art.tiered("shovel", t -> flow(Inferno::shovel, t)), Art.diamond("shovel"));
        Art.add("imp_totem", "totem", "Fire imp", "inferno", () -> Art.one("textures/item/totem_of_undying.png", imp()), null);
        Art.add("magma_pearl", "pearl", "Magma orb", "inferno", () -> Art.one("textures/item/ender_pearl.png", orb()), null);
        Art.add("burning_apple", "gapple", "Burning apple", "inferno", () -> Art.one("textures/item/golden_apple.png", apple()), null);
        Art.add("demon_flask", "potion", "Demon flask", "inferno", () -> Charms.bubbly(flask(), new int[]{5, 8, 10}, 'n'), Charms::potionPreview);
        Art.add("magma_crystal", "end_crystal", "Magma core", "inferno", () -> Gear.crystal(glass(), core(), 0x2A1512), Gear::crystalPreview);
        Art.add("molten_shield", "shield", "Molten shield", "inferno", () -> Gear.shield(shield(), 0xFF664044, 0xFF170C0E, 0xFF2A181A, 0xFFB9A3A0), Gear::shieldPreview);
        Art.add("ember_hotbar", "hotbar", "Embers", "inferno", () -> Gear.hotbar(0xB0120608, 0xFF8E2A0C, 0xFFFFA22E, Inferno::slot, Inferno::selection), Gear::hotbarPreview);
        Art.add("ember_glint", "glint", "Embers", "inferno", () -> Gear.glint(4), Gear::glintPreview);
    }

    private interface Hot {
        Px draw(Tier tier, double time);
    }

    /** Twelve frames in which the lava moves one wave further. */
    private static Px flow(Hot art, Tier tier) {
        List<Px> f = new ArrayList<>();
        for (int i = 0; i < 12; i++) f.add(art.draw(tier, i / 12.0));
        return Fx.loop(f, 3);
    }

    /** Lava at a place along a crack: bright waves run through it. */
    private static int lava(double at, double time) {
        double k = 0.5 + 0.5 * Math.sin((at * 0.16 - time) * 2 * Math.PI);
        return LAVA[Math.max(0, Math.min(5, (int) Math.round(1 + k * 3.6)))];
    }

    /** Black iron handle with a glowing band now and then. */
    private static void handle(Px img, int t0, int t1) {
        Diag.handle(img, HOT, t0, t1, 'x', t -> Math.floorMod(t, 4) == 1 ? 'e' : Math.floorMod(t, 4) == 3 ? 'Z' : 'z');
    }

    // =====================================================================
    // Tools
    // =====================================================================

    /** A blade with barbs on its back, a lava crack in the middle and horns as guard. */
    static Px sword(Tier tier, double time) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        Diag.draw(img, (s, t) -> {
            int d = s - Diag.C;
            if (t < -2 || t > 15) return false;
            return t >= 14 ? Math.abs(d) <= 1 : t >= 12 ? d >= -2 && d <= 2 : d >= -3 && d <= (Math.floorMod(t, 4) == 1 && t > 0 ? 4 : t < 11 ? 3 : 2);
        }, (s, t, edge) -> {
            int d = s - Diag.C;
            if (edge) return pal.get('o');
            if (d == 0) return lava(t, time);
            return pal.get(d < -1 ? 'h' : d < 0 ? 'l' : d == 1 ? 'm' : 'd');
        });
        handle(img, -13, -5);
        // horns that bend toward the tip, a glowing eye between them
        Diag.draw(img, (s, t) -> {
            int ds = Math.abs(s - Diag.C);
            return ds <= 6 && t >= (ds >= 5 ? -2 : -4) && t <= (ds <= 2 ? -2 : ds <= 4 ? -1 : 1);
        }, (s, t, edge) -> {
            int ds = Math.abs(s - Diag.C);
            if (ds == 0) return HOT.get(t == -2 || t == -4 ? 'x' : 'g');
            if (edge) return HOT.get(ds >= 6 && t >= 0 ? 'f' : 'x');
            return HOT.get(ds >= 5 ? 'e' : ds >= 3 ? 'Z' : 'z');
        });
        img.paste(Px.of(HOT, ".x.", "xex", ".x."), 0, 13);
        return img;
    }

    /** The arc of a pickaxe with a crack from tip to tip. */
    static Px pick(Tier tier, double time) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        handle(img, -15, 5);
        final double r1 = 8.0, shift = 1.7, r2 = r1 - 2.4;
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0, y = (s - t) / 2.0;
            double d1 = Math.hypot(x - 6.5, y - 8.5), d2 = Math.hypot(x - 6.5 + shift, y - 8.5 - shift);
            return d1 <= r1 && d2 > r2 && t >= 1;
        }, (s, t, edge) -> {
            double x = (s + t) / 2.0, y = (s - t) / 2.0;
            double d1 = Math.hypot(x - 6.5, y - 8.5);
            if (edge) return pal.get('o');
            int ds = s - Diag.C;
            if (r1 - d1 >= 1.3 && r1 - d1 < 2.3) return lava(ds, time);
            return pal.get(ds < 0 ? (r1 - d1 < 1.3 ? 'h' : 'l') : (r1 - d1 < 1.3 ? 'l' : 'd'));
        });
        Diag.dot(img, HOT, 15, 3, 'z');
        Diag.dot(img, HOT, 15, 5, 'g');
        return img;
    }

    /** A heavy bit with a horn on top; the crack splits on its way to the cutting edge. */
    static Px axe(Tier tier, double time) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        handle(img, -15, 9);
        Diag.head(img, 3, (u, v) -> u >= 0 ? Math.hypot(u, v) <= 6.9 && Math.abs(v) <= (u < 1.6 ? 1.9 : 1.9 + (u - 1.6) * 0.95) : Math.abs(v) <= 2.1 + u * 0.5, (u, v, edge) -> {
            if (edge) return pal.get('o');
            if (u > 1.2 && u < 5.4 && Math.abs(Math.abs(v) - (u - 1.6) * 0.62) < 0.6) return lava(u * 1.7, -time);
            if (Math.hypot(u, v) > 5.2) return pal.get('h');
            return pal.get(u < 0 ? (v > 0 ? 'm' : 'd') : u < 1.4 ? 'd' : v > 0.4 ? 'l' : 'm');
        });
        return img;
    }

    /** A pointed blade with an ember burning in its heart. */
    static Px shovel(Tier tier, double time) {
        Pal pal = tier.pal;
        Px img = new Px(16, 16);
        handle(img, -15, 5);
        final double cx = 11.3, cy = 3.7, r2 = Math.sqrt(2);
        Diag.draw(img, (s, t) -> {
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy, u = (x - y) / r2, v = (x + y) / r2;
            if (u < -3.4) return false;
            double half = u < -1 ? 3.3 : 3.3 * (1 - (u + 1) / 6.2);
            return Math.abs(v) <= half;
        }, (s, t, edge) -> {
            double x = (s + t) / 2.0 - cx, y = (s - t) / 2.0 - cy, u = (x - y) / r2, v = (x + y) / r2;
            if (edge) return pal.get('o');
            if (Math.abs(v) < 0.9 - Math.max(0, u) * 0.25 && u > -2.4 && u < 2.2) return lava(u * 1.6, time);
            return pal.get(v < -1.2 ? 'h' : v < 0.2 ? 'l' : v < 1.6 ? 'm' : 'd');
        });
        return img;
    }

    // =====================================================================
    // Totem, pearl, apple, potions
    // =====================================================================

    /** A little devil with gold horns and bat wings: it flaps, blinks and its eyes glow. */
    static Px imp() {
        Pal p = HOT.with("A", 0x5A0B10, "D", 0xB31F1C, "E", 0xE8513A, "H", 0xFF9A6E);
        Px base = Px.of(p, Charms.sym(
                "..y.....",
                ".yu.....",
                ".yU..AAA",
                ".yuuADEH",
                "..yyADEE",
                "...ADDDD",
                "a..AgiDD",
                "ca.ADggD",
                "ccaADDDD",
                "aecADWAW",
                "aceaADAA",
                ".acaAADD",
                ".aa.ADEH",
                "....ADEE",
                "....ADAD",
                "....AA.A"));
        Px up = wings(base, -1), down = wings(base, 1);
        int glow = p.get('g'), hot = p.get('i');
        Px shut = base.copy();
        for (int i = 0; i < shut.p.length; i++) if (shut.p[i] == glow || shut.p[i] == hot) shut.p[i] = p.get('A');
        return new Fx.Seq(base).hold(22).add(up, 3).hold(3).add(down, 3).hold(3).again(1, 3).hold(3).again(2, 3).hold(20)
                .add(shut, 3).hold(5).again(3, 3).hold(16).heartbeat(c -> c == glow, 0xFFFFFFFF).hold(12).build();
    }

    /** The three wing columns on both sides moved up or down. */
    private static Px wings(Px base, int dy) {
        Px out = base.copy();
        for (int i = 0; i < 3; i++) {
            for (int x : new int[]{i, 15 - i}) for (int y = 5; y < 15; y++) out.set(x, y, base.get(x, y - dy) == 0 || y - dy < 5 ? 0 : base.get(x, y - dy));
        }
        return out;
    }

    /** A ball of cooled lava; the cracks glow and fade. */
    static Px orb() {
        List<Px> f = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            double time = i / 16.0;
            f.add(Charms.sphere(6.6, null, (x, y, dx, dy, d, light, edge) -> {
                double n = Math.sin(dx * 1.15 + Math.sin(dy * 0.9) * 1.6) + Math.sin(dy * 1.25 - dx * 0.35 + 1.2);
                double crack = 1 - Math.min(1, Math.abs(n) / 0.62);
                if (edge) return crack > 0.45 ? 0xFF9C2207 : 0xFF120809;
                if (crack > 0.1) return lava(d * 7 + dx * 0.4, time + crack * 0.12);
                return Px.mix(0xFF1E1113, 0xFF6B4A4A, (float) light);
            }));
        }
        return Fx.loop(f, 3);
    }

    /** The golden apple with a flame where the leaf was. */
    static Px apple() {
        Pal p = HOT.with("o", 0x5A2405, "d", 0xB8560C, "m", 0xEC9A1E, "l", 0xFFCB45, "h", 0xFFF1B0);
        Px base = Px.of(p,
                "........c.......",
                ".......ce.......",
                "....c..cfe......",
                ".....ccefgec....",
                "......cefigc....",
                "....oocegigeoo..",
                "...ohhocegcolmo.",
                "..ohhhlloollmmo.",
                "..ohlllllllmmmo.",
                "..olllllllllmdo.",
                "..ollllllllmmdo.",
                "..olllllllmmmdo.",
                "...olllmmmmmdo..",
                "...odmmmmmmddo..",
                "....oddmmdddo...",
                ".....ooo.ooo....");
        int[] ramp = {p.get('c'), p.get('e'), p.get('f'), p.get('g'), p.get('i')};
        return Fx.flicker(base, ramp, 8, 2);
    }

    /** A round flask with a horned stopper of black iron. */
    static Map<String, Px> flask() {
        String[] body = {
                "................",
                "................",
                "................",
                "................",
                "................",
                "......c99c......",
                "....cc9988cc....",
                "...ce9999888c...",
                "..ce999998888c..",
                "..c9999988887c..",
                "..c9999888877c..",
                "..c9998888777c..",
                "..c9988887776c..",
                "...c88877766c...",
                "....cc7766cc....",
                "......cccc......"};
        String[] horns = {
                "...y........y...",
                "...yu......uy...",
                "...yUuKKKKuUy...",
                "....yyKGGKyy....",
                "......KkkK......"};
        return Charms.potions(body, horns, Charms.append(horns, ".....rRqqRr....."), Charms.append(horns, ".....MLLLLM....."));
    }

    // =====================================================================
    // Crystal, shield, hotbar
    // =====================================================================

    /** A cage of basalt; the corners still glow. */
    static Px glass() {
        Px img = new Px(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int e = Math.min(Math.min(x, 15 - x), Math.min(y, 15 - y)), corner = Math.min(x, 15 - x) + Math.min(y, 15 - y);
                if (e == 0) img.set(x, y, corner < 3 ? HOT.get('g') : corner < 5 ? HOT.get('e') : (x + y) % 5 == 0 ? HOT.get('Z') : HOT.get('z'));
                else if (e == 1 && corner < 6) img.set(x, y, HOT.get(corner < 4 ? 'f' : 'c'));
            }
        }
        return img;
    }

    /** White hot in the middle, black crust with cracks around it. */
    static Px core() {
        Px img = new Px(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double dx = x - 7.5, dy = y - 7.5, d = Math.hypot(dx, dy) / 10.6;
                double n = Math.abs(Math.sin(dx * 0.95 + Math.sin(dy * 0.8) * 1.5) + Math.sin(dy * 1.05 - dx * 0.3 + 0.6));
                int hot = d < 0.14 ? 0xFFFFF6C8 : Px.mix(0xFFFFD957, 0xFFE9500F, (float) Math.min(1, (d - 0.14) / 0.5));
                img.set(x, y, d > 0.24 && n > 0.55 ? Px.mix(0xFF2A1512, 0xFF5E2A1A, (float) Math.max(0, 1 - d * 1.2)) : hot);
            }
        }
        return img;
    }

    /** The front of the shield: iron plates that broke over a lake of lava, a flame in the middle. */
    static Px shield() {
        return Px.of(HOT,
                "xxxxxxxxxxxx",
                "xZZZZxxZZZZx",
                "xZzzzexzzzZx",
                "xZzzzecxzzZx",
                "xZxxzzfxzxZx",
                "xZzzcxxgzzzx",
                "xzzzzecggfzx",
                "xzzxeefgifzx",
                "xzzcefggifcx",
                "xzcefgiigfex",
                "xecefgiiggex",
                "xecefgiiigex",
                "xzcefggiigex",
                "xzcceffggfcx",
                "xzzccefffczx",
                "xZzzxcccxzzx",
                "xZzxzzexzzZx",
                "xZxzzexzzxZx",
                "xZzzexzzzzZx",
                "xZzexzzzzzZx",
                "xZZZZxxZZZZx",
                "xxxxxxxxxxxx");
    }

    /** Glowing coals at the bottom of every slot. */
    private static void slot(Px img, int x0, int y0, int index) {
        for (int x = 2; x < 18; x++) {
            int k = Math.floorMod(x * 7 + index * 5, 11);
            img.set(x0 + x, y0 + 18, k < 3 ? 0xFFFFD957 : k < 7 ? 0xFFF26A14 : 0xFF9C2207);
            if (k < 2) img.set(x0 + x, y0 + 17, 0xC0F26A14);
            else if (k < 5) img.blend(x0 + x, y0 + 17, 0x60D23C0A);
        }
    }

    /** Flames lick over the top of the frame. */
    private static Px selection(Px frame) {
        List<Px> f = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Px img = frame.copy();
            for (int x = 1; x < 23; x++) {
                double a = Math.sin(x * 1.1 + i * Math.PI / 4) + Math.sin(x * 2.3 - i * Math.PI / 2) * 0.7;
                int h = (int) Math.round(1.8 + a * 1.1);
                for (int k = 0; k < h; k++) img.set(x, 3 - k, k == h - 1 ? 0xFFE9500F : k == 0 ? 0xFFFFD957 : 0xFFFF9A22);
            }
            f.add(img);
        }
        return Fx.loop(f, 3);
    }
}
