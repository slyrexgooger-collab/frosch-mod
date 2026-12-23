package de.slyrex.frosch.art;

import java.util.LinkedHashMap;
import java.util.Map;

/** Original end crystals, shields, hotbars and enchantment glints. */
final class Gear {
    private Gear() {
    }

    static void register() {
        Art.add("frog_crystal", "end_crystal", "Frog core", "frosch", () -> crystal(frogGlass(), frogCore(), 0x1A3A26), Gear::crystalPreview);
        Art.add("prism_crystal", "end_crystal", "Prism", "crystal", () -> crystal(prismGlass(), prismCore(), 0x1E2A3A), Gear::crystalPreview);
        Art.add("royal_crystal", "end_crystal", "Cut ruby", "royal", () -> crystal(royalGlass(), royalCore(), 0x2A1418), Gear::crystalPreview);

        Art.add("frog_shield", "shield", "Frog shield", "frosch", () -> shield(Shield.FROSCH), Gear::shieldPreview);
        Art.add("crystal_shield", "shield", "Ice shield", "crystal", () -> shield(Shield.CRYSTAL), Gear::shieldPreview);
        Art.add("royal_shield", "shield", "Crown shield", "royal", () -> shield(Shield.ROYAL), Gear::shieldPreview);

        Art.add("lily_hotbar", "hotbar", "Lily", "frosch", () -> hotbar(0xA00C2016, 0xFF2BAE5A, 0xFF8CF0B0, 0), Gear::hotbarPreview);
        Art.add("glass_hotbar", "hotbar", "Glass", "crystal", () -> hotbar(0x8A0E1622, 0xC0A9DCFF, 0xFFFFFFFF, 1), Gear::hotbarPreview);
        Art.add("gold_hotbar", "hotbar", "Gold", "royal", () -> hotbar(0xB0160A0D, 0xFFD39A1C, 0xFFFFE27A, 2), Gear::hotbarPreview);

        Art.add("leaf_glint", "glint", "Leaf shimmer", "frosch", () -> glint(0), Gear::glintPreview);
        Art.add("prism_glint", "glint", "Prism", "crystal", () -> glint(1), Gear::glintPreview);
        Art.add("gold_glint", "glint", "Gold dust", "royal", () -> glint(2), Gear::glintPreview);
    }

    // =====================================================================
    // End crystal: 128x64, glass cube faces at (0,0), core cube at (64,0), base at (0,32)
    // =====================================================================

    static Map<String, Px> crystal(Px glass, Px core, int baseColor) {
        Px img = new Px(128, 64);
        int[][] faces = {{16, 0}, {32, 0}, {0, 16}, {16, 16}, {32, 16}, {48, 16}};
        for (int[] f : faces) {
            img.paste(glass, f[0], f[1]);
            img.paste(core, f[0] + 64, f[1]);
        }
        // base (only under crystals that spawn in the End): dark stone with a light rim
        Px top = base(24, 24, baseColor);
        img.paste(top, 24, 32);
        img.paste(top, 48, 32);
        Px side = base(24, 8, baseColor);
        for (int i = 0; i < 4; i++) img.paste(side, i * 24, 56);
        return Art.one("textures/entity/end_crystal/end_crystal.png", img);
    }

    private static Px base(int w, int h, int color) {
        Px p = new Px(w, h);
        int c = 0xFF000000 | color;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean rim = x == 0 || y == 0 || x == w - 1 || y == h - 1;
                int n = ((x * 7 + y * 13) ^ (x * y)) % 5;
                p.set(x, y, rim ? Px.mix(c, 0xFFFFFFFF, 0.25f) : Px.mix(c, n == 0 ? 0xFF000000 : 0xFFFFFFFF, n == 0 ? 0.3f : n * 0.03f));
            }
        }
        return p;
    }

    /** Menu picture: one core face with the glass frame over it. */
    static Px crystalPreview(Map<String, Px> tex) {
        Px t = tex.get("textures/entity/end_crystal/end_crystal.png");
        return t.sub(80, 16, 16, 16).paste(t.sub(16, 16, 16, 16), 0, 0);
    }

    static Px frogGlass() {
        return Px.of(Ink.ALL,
                "1111111111111111",
                "1444444444444441",
                "1433........3341",
                "143..........341",
                "14............41",
                "14............41",
                "14............41",
                "14............41",
                "14............41",
                "14............41",
                "14............41",
                "14............41",
                "143..........341",
                "1433........3341",
                "1444444444444441",
                "1111111111111111");
    }

    static Px frogCore() {
        return Px.of(Ink.ALL,
                "1111111111111111",
                "1444444444444441",
                "1443333333333441",
                "143WWW3333WWW341",
                "143WXX3333XXW341",
                "143WWW3333WWW341",
                "1433333333333341",
                "1433333333333341",
                "14p3333333333p41",
                "1431333333331341",
                "1433111111113341",
                "1433333333333341",
                "1433333333333341",
                "1423333333333241",
                "1222222222222221",
                "1111111111111111");
    }

    static Px prismGlass() {
        Pal p = Ink.gem(Tier.DIAMOND).and(Ink.ALL);
        return Px.of(p,
                "VVVVVVVVVVVVVVVV",
                "VlllllllllllllhV",
                "Vlv..........vlV",
                "Vl.v........v.lV",
                "Vl..v......v..lV",
                "Vl............lV",
                "Vl............lV",
                "Vl............lV",
                "Vl............lV",
                "Vl............lV",
                "Vl............lV",
                "Vl..v......v..lV",
                "Vl.v........v.lV",
                "Vlv..........vlV",
                "VhllllllllllllmV",
                "VVVVVVVVVVVVVVVV");
    }

    static Px prismCore() {
        Pal p = Ink.gem(Tier.DIAMOND).and(Ink.ALL);
        Px img = new Px(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double d = Math.abs(x - 7.5) + Math.abs(y - 7.5);
                char c = x == 0 || y == 0 || x == 15 || y == 15 ? 'o' : d < 2 ? '*' : d < 4 ? 'h' : d < 6.5 ? 'l' : d < 9.5 ? 'm' : 'd';
                if (c == 'l' && (x + y) % 4 == 0) c = 'h';
                img.set(x, y, p.get(c));
            }
        }
        return img;
    }

    static Px royalGlass() {
        return Px.of(Ink.ALL,
                "yyyyyyyyyyyyyyyy",
                "yRRuuuuRRuuuuRRy",
                "yRR..........RRy",
                "yu............Yy",
                "yu............Yy",
                "yu............Yy",
                "yu............Yy",
                "yR............Ry",
                "yR............Ry",
                "yu............Yy",
                "yu............Yy",
                "yu............Yy",
                "yu............Yy",
                "yRR..........RRy",
                "yRRYYYYRRYYYYRRy",
                "yyyyyyyyyyyyyyyy");
    }

    static Px royalCore() {
        Px img = new Px(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                // a cut stone in a gold frame that stands on its corner
                double d = Math.abs(x - 7.5) + Math.abs(y - 7.5);
                boolean edge = x == 0 || y == 0 || x == 15 || y == 15;
                int c;
                if (edge) c = 0xFF4A0814;
                else if (d > 5.5 && d < 7.5) c = (x + y < 15) ? 0xFFFFD84D : 0xFFC48A12;
                else if (d < 1.5) c = 0xFFFFF3B0;
                else if (d < 3.5 && x + y < 15) c = 0xFFFF7287;
                else c = (x + y < 14) ? 0xFFD8253F : 0xFFA81530;
                img.set(x, y, c);
            }
        }
        return img;
    }

    // =====================================================================
    // Shield: 64x64, plate box 12x22x1 at (0,0), handle box at (26,0)
    // =====================================================================

    enum Shield {FROSCH, CRYSTAL, ROYAL, PVP}

    static Map<String, Px> shield(Shield st) {
        Map<String, Px> out = new LinkedHashMap<>();
        out.put("textures/entity/shield_base_nopattern.png", shieldTexture(st, true));
        out.put("textures/entity/shield_base.png", shieldTexture(st, false));
        return out;
    }

    /** Menu picture: the middle of the front with the emblem, 16x16. */
    static Px shieldPreview(Map<String, Px> tex) {
        return new Px(16, 16).paste(tex.get("textures/entity/shield_base_nopattern.png").sub(1, 4, 12, 16), 2, 0);
    }

    private static Px shieldTexture(Shield st, boolean emblem) {
        Pal p = Ink.gem(Tier.DIAMOND).and(Ink.ALL);
        int rimLight, rimDark, fillA, fillB, back;
        switch (st) {
            case FROSCH -> {
                rimLight = p.get('4');
                rimDark = p.get('1');
                fillA = p.get('3');
                fillB = p.get('2');
                back = 0xFF1A4F30;
            }
            case CRYSTAL -> {
                rimLight = p.get('V');
                rimDark = p.get('s');
                fillA = 0xFF8FD9F2;
                fillB = 0xFF5FB7DE;
                back = 0xFF3B6F8C;
            }
            case PVP -> {
                rimLight = p.get('v');
                rimDark = p.get('s');
                fillA = p.get('n');
                fillB = p.get('B');
                back = 0xFF4A3220;
            }
            default -> {
                rimLight = p.get('u');
                rimDark = p.get('y');
                fillA = p.get('R');
                fillB = 0xFFA8162E;
                back = 0xFF5A0C1A;
            }
        }
        Px front = new Px(12, 22);
        for (int y = 0; y < 22; y++) {
            for (int x = 0; x < 12; x++) {
                boolean outer = x == 0 || y == 0 || x == 11 || y == 21;
                boolean inner = x == 1 || y == 1 || x == 10 || y == 20;
                int c;
                if (outer) c = rimDark;
                else if (inner) c = (x == 1 || y == 1) ? rimLight : Px.mix(rimLight, rimDark, 0.45f);
                else if (!emblem) c = Px.mix(fillA, 0xFFFFFFFF, 0.55f); // banner patterns go on top of this
                else c = switch (st) {
                    case FROSCH -> (x % 3 == 1) ? fillB : fillA; // planks
                    case CRYSTAL -> ((x + y) / 3) % 2 == 0 ? fillA : fillB; // facets
                    case PVP -> x % 4 == 1 ? fillB : (x * 5 + y * 3) % 13 == 0 ? p.get('N') : fillA; // oak planks
                    default -> (y % 4 == 2 && x % 2 == 0) ? fillB : fillA; // stitched velvet
                };
                front.set(x, y, c);
            }
        }
        if (emblem) {
            Px e = switch (st) {
                case FROSCH -> Px.of(p,
                        ".11..11.",
                        "1WX11XW1",
                        "1WW11WW1",
                        "14444441",
                        "1p4444p1",
                        "14111141",
                        ".144441.",
                        "..1111..");
                case CRYSTAL -> Px.of(p,
                        "...oo...",
                        "..ohho..",
                        ".ohh*lo.",
                        "ohhllmmo",
                        "ollmmddo",
                        ".olmmdo.",
                        "..omdo..",
                        "...oo...");
                case ROYAL -> Px.of(p,
                        "........",
                        "...UU...",
                        ".U.uu.U.",
                        ".u.uu.u.",
                        ".uuuuuu.",
                        ".uVuuVu.",
                        ".YYYYYY.",
                        "........");
                // iron boss in the middle, a steel band across
                case PVP -> Px.of(p,
                        "........",
                        "........",
                        "..ssss..",
                        ".svVvSs.",
                        ".sVvvSs.",
                        ".svSSSs.",
                        "..ssss..",
                        "........");
            };
            front.paste(e, 2, 7);
            if (st == Shield.ROYAL) {
                for (int[] r : new int[][]{{2, 2}, {9, 2}, {2, 19}, {9, 19}}) front.set(r[0], r[1], p.get('U'));
            }
            if (st == Shield.PVP) {
                for (int x = 2; x < 10; x++) {
                    int c = front.get(x, 10);
                    if (c != p.get('s') && c != p.get('v') && c != p.get('V')) front.set(x, 10, p.get('S'));
                }
                for (int[] r : new int[][]{{2, 2}, {9, 2}, {2, 19}, {9, 19}}) front.set(r[0], r[1], p.get('v'));
            }
        }
        return shieldTexture(front, rimLight, rimDark, back);
    }

    /** A shield with its own front (12x22). Banner patterns go on a plain plate in the color blank. */
    static Map<String, Px> shield(Px front, int rimLight, int rimDark, int back, int blank) {
        Px plain = new Px(12, 22);
        for (int y = 0; y < 22; y++) for (int x = 0; x < 12; x++) plain.set(x, y, x == 0 || y == 0 || x == 11 || y == 21 ? rimDark : x == 1 || y == 1 || x == 10 || y == 20 ? rimLight : blank);
        Map<String, Px> out = new LinkedHashMap<>();
        out.put("textures/entity/shield_base_nopattern.png", shieldTexture(front, rimLight, rimDark, back));
        out.put("textures/entity/shield_base.png", shieldTexture(plain, rimLight, rimDark, back));
        return out;
    }

    private static Px shieldTexture(Px front, int rimLight, int rimDark, int back) {
        Px img = new Px(64, 64).paste(front, 1, 1);
        // back face (14,1) 12x22: rim and a plain plate
        for (int y = 0; y < 22; y++) {
            for (int x = 0; x < 12; x++) {
                boolean outer = x == 0 || y == 0 || x == 11 || y == 21;
                img.set(14 + x, 1 + y, outer ? rimDark : (x % 4 == 1 ? Px.mix(back, 0xFF000000, 0.2f) : back));
            }
        }
        // edges of the plate
        for (int x = 0; x < 12; x++) {
            img.set(1 + x, 0, rimLight);
            img.set(13 + x, 0, rimDark);
        }
        for (int y = 0; y < 22; y++) {
            img.set(0, 1 + y, rimLight);
            img.set(13, 1 + y, rimDark);
        }
        // handle box 2x6x6 at (26,0)
        int h1 = 0xFF3A2A1E, h2 = 0xFF5A4330;
        img.fill(32, 0, 36, 6, h2);
        img.fill(26, 6, 42, 12, h1);
        img.fill(32, 6, 34, 12, h2);
        img.fill(40, 6, 42, 12, h2);
        return img;
    }

    // =====================================================================
    // Hotbar: nine rounded slots, a selection frame and offhand slots. Items cover the
    // middle 16x16 of a slot (2 px border left) and of the selection (4 px band left),
    // so every ornament stays in those bands.
    // =====================================================================

    static Map<String, Px> hotbar(int fill, int border, int light, int style) {
        Map<String, Px> out = new LinkedHashMap<>();
        Px bar = new Px(182, 22);
        for (int i = 0; i < 9; i++) slot(bar, 1 + i * 20, 1, fill, border, light, style, i);
        out.put("textures/gui/sprites/hud/hotbar.png", bar);

        Px sel = new Px(24, 23);
        selection(sel, border, light, style);
        out.put("textures/gui/sprites/hud/hotbar_selection.png", sel);

        Px left = new Px(29, 24);
        slot(left, 1, 2, fill, border, light, style, 0);
        out.put("textures/gui/sprites/hud/hotbar_offhand_left.png", left);
        Px right = new Px(29, 24);
        slot(right, 8, 2, fill, border, light, style, 1);
        out.put("textures/gui/sprites/hud/hotbar_offhand_right.png", right);
        return out;
    }

    interface SlotArt {
        /** Ornaments on the 20x20 slot at (x0, y0). */
        void draw(Px img, int x0, int y0, int index);
    }

    /** A hotbar with own ornaments. select gets the plain frame around the chosen slot and may return a moving one. */
    static Map<String, Px> hotbar(int fill, int border, int light, SlotArt art, java.util.function.UnaryOperator<Px> select) {
        Map<String, Px> out = new LinkedHashMap<>();
        int[][] sizes = {{182, 22}, {29, 24}, {29, 24}};
        String[] names = {"hotbar", "hotbar_offhand_left", "hotbar_offhand_right"};
        for (int i = 0; i < 3; i++) {
            Px img = new Px(sizes[i][0], sizes[i][1]);
            for (int k = 0; k < (i == 0 ? 9 : 1); k++) {
                int x = i == 2 ? 8 : 1 + k * 20, y = i == 0 ? 1 : 2;
                slot(img, x, y, fill, border, light, 4, k);
                art.draw(img, x, y, i + k);
            }
            out.put("textures/gui/sprites/hud/" + names[i] + ".png", img);
        }
        Px sel = new Px(24, 23);
        selection(sel, border, light, 4);
        out.put("textures/gui/sprites/hud/hotbar_selection.png", select.apply(sel));
        return out;
    }

    /** One 20x20 slot with a beveled 2 px border and the set's ornaments on it. */
    private static void slot(Px img, int x0, int y0, int fill, int border, int light, int style, int index) {
        final int n = 20;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                if ((x == 0 || x == n - 1) && (y == 0 || y == n - 1)) continue;
                boolean outer = x == 0 || y == 0 || x == n - 1 || y == n - 1;
                boolean inner = !outer && (x == 1 || y == 1 || x == n - 2 || y == n - 2);
                boolean lit = x <= 1 || y <= 1;
                int c = switch (style) {
                    case 0 -> outer ? border : inner ? (lit ? Px.mix(border, light, 0.45f) : 0xFF0F4A28) : fill;
                    case 1 -> outer ? border : inner ? (lit ? 0x90FFFFFF : 0x70405A78) : fill;
                    case 2 -> outer ? 0xFF6A4006 : inner ? (lit ? light : border) : fill;
                    case 4 -> outer ? border : inner ? Px.mix(border, lit ? light : 0xFF000000, 0.5f) : fill;
                    default -> outer || ((x == 1 || x == n - 2) && (y == 1 || y == n - 2)) ? border : fill;
                };
                img.set(x0 + x, y0 + y, c);
            }
        }
        switch (style) {
            case 0 -> { // a light leaf at the top left, a dark one at the bottom right, now and then a pink flower
                img.set(x0 + 1, y0 + 1, light);
                img.set(x0 + 2, y0 + 1, light);
                img.set(x0 + 1, y0 + 2, light);
                img.set(x0 + n - 2, y0 + n - 2, 0xFF0A3019);
                img.set(x0 + n - 3, y0 + n - 2, 0xFF0A3019);
                img.set(x0 + n - 2, y0 + n - 3, 0xFF0A3019);
                if (index % 3 == 1) {
                    img.set(x0 + n - 2, y0 + 1, 0xFFFF8FB1);
                    img.set(x0 + n - 3, y0 + 1, 0xFFFFC9D9);
                }
            }
            case 1 -> { // frosted glass: two soft stripes of shine, a sparkle on every other slot
                for (int k = 0; k < 6; k++) img.blend(x0 + 2 + k, y0 + 7 - k, 0x24FFFFFF);
                for (int k = 0; k < 3; k++) img.blend(x0 + 2 + k, y0 + 4 - k, 0x24FFFFFF);
                if (index % 2 == 0) {
                    img.set(x0 + n - 2, y0 + 1, 0xFFFFFFFF);
                    img.set(x0 + n - 3, y0 + 1, 0xC0FFFFFF);
                    img.set(x0 + n - 2, y0 + 2, 0xC0FFFFFF);
                }
            }
            case 2 -> { // gold rivets in the corners and a ruby on top
                for (int[] r : new int[][]{{1, 1}, {n - 2, 1}, {1, n - 2}, {n - 2, n - 2}}) img.set(x0 + r[0], y0 + r[1], 0xFFFFF3B0);
                img.set(x0 + 9, y0, 0xFF620A1B);
                img.set(x0 + 10, y0, 0xFF620A1B);
                img.set(x0 + 9, y0 + 1, 0xFFFF7287);
                img.set(x0 + 10, y0 + 1, 0xFFCC1E3A);
            }
            default -> {
            }
        }
    }

    /** The selection: a 2 px frame; the 4 px band around the item carries the ornaments. */
    private static void selection(Px img, int border, int light, int style) {
        int w = img.w, h = img.h; // 24 x 23
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((x == 0 || x == w - 1) && (y == 0 || y == h - 1)) continue;
                boolean outer = x == 0 || y == 0 || x == w - 1 || y == h - 1;
                boolean inner = x == 1 || y == 1 || x == w - 2 || y == h - 2;
                boolean nearCorner = (x == 1 || x == w - 2) && (y == 1 || y == h - 2);
                if (outer || nearCorner) img.set(x, y, light);
                else if (inner) img.set(x, y, style == 3 ? light : border);
            }
        }
        switch (style) {
            case 0 -> { // two frog eyes peek over the top and look at the item
                Px eye = Px.of(Ink.ALL, ".11.", "1WX1", "1WW1", ".11.");
                img.paste(eye, 4, 0);
                img.paste(eye.flipX(), w - 8, 0);
            }
            case 1 -> { // a cut gem in every corner
                Px gem = Px.of(Ink.gem(Tier.DIAMOND).and(Ink.ALL), ".lh.", "lh*l", "mlld", ".md.");
                img.paste(gem, 0, 0);
                img.paste(gem, w - 4, 0);
                img.paste(gem, 0, h - 4);
                img.paste(gem, w - 4, h - 4);
            }
            case 2 -> { // a crown on top, rubies on the sides
                img.paste(Px.of(Ink.ALL,
                        "U..UU..U",
                        "uU.uu.Uu",
                        "uuuqRuuu",
                        "yYYYYYYy"), 8, 0);
                Px ruby = Px.of(Ink.ALL, "qR", "Rr");
                img.paste(ruby, 0, 10);
                img.paste(ruby, w - 2, 10);
            }
            default -> {
            }
        }
    }

    static Px hotbarPreview(Map<String, Px> tex) {
        Px bar = tex.get("textures/gui/sprites/hud/hotbar.png");
        Px out = bar.sub(0, 0, 42, 22);
        return out.paste(tex.get("textures/gui/sprites/hud/hotbar_selection.png").frame(0), 19, 0);
    }

    // =====================================================================
    // Enchantment glint: 128x128, added on top of items (black = no change)
    // =====================================================================

    static Map<String, Px> glint(int style) {
        Px img = new Px(128, 128);
        java.util.Random rnd = new java.util.Random(4242 + style);
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                double u = (x + y) / 128.0, v = (x - y) / 128.0;
                int c;
                switch (style) {
                    case 0 -> { // green streaks
                        double s1 = Math.pow(0.5 + 0.5 * Math.sin(u * Math.PI * 6), 6);
                        double s2 = Math.pow(0.5 + 0.5 * Math.sin((u * 2 + v) * Math.PI * 4 + 1), 10);
                        double k = Math.min(1, 0.18 + s1 * 0.6 + s2 * 0.5);
                        c = Px.rgb((int) (40 * k), (int) (210 * k), (int) (110 * k));
                    }
                    case 1 -> { // rainbow bands
                        double hue = (u * 3) % 1.0;
                        double band = Math.pow(0.5 + 0.5 * Math.sin(u * Math.PI * 8), 3);
                        int rgb = java.awt.Color.HSBtoRGB((float) hue, 0.65f, (float) (0.25 + 0.6 * band));
                        c = 0xFF000000 | (rgb & 0xFFFFFF);
                    }
                    case 2 -> { // warm gold haze
                        double s = Math.pow(0.5 + 0.5 * Math.sin(u * Math.PI * 4), 4);
                        double k = 0.15 + 0.45 * s;
                        c = Px.rgb((int) (255 * k), (int) (190 * k), (int) (60 * k));
                    }
                    case 4 -> { // embers: hot veins on a dark red haze
                        double s1 = Math.pow(0.5 + 0.5 * Math.sin((u * 2 + 0.35 * Math.sin(v * Math.PI * 4)) * Math.PI * 4), 8);
                        double k = 0.12 + 0.2 * Math.pow(0.5 + 0.5 * Math.sin(v * Math.PI * 2 + 1), 2);
                        c = Px.rgb((int) (255 * Math.min(1, k + s1 * 0.75)), (int) (90 * k + 130 * s1), (int) (20 * k + 30 * s1));
                    }
                    case 5 -> { // nebula: violet and blue clouds
                        double a = 0.5 + 0.5 * Math.sin(u * Math.PI * 4 + 1.4 * Math.sin(v * Math.PI * 2)), b = 0.5 + 0.5 * Math.sin((v + u) * Math.PI * 4 + 1.8 * Math.sin(u * Math.PI * 2));
                        double k = 0.14 + 0.5 * a * a * b;
                        c = Px.rgb((int) ((90 + 110 * b) * k), (int) ((70 + 70 * a) * k), (int) (255 * k));
                    }
                    case 6 -> { // soft pink bands
                        double s1 = Math.pow(0.5 + 0.5 * Math.sin((u + 0.12 * Math.sin(v * Math.PI * 4)) * Math.PI * 4), 3);
                        double k = 0.15 + 0.42 * s1;
                        c = Px.rgb((int) (255 * k), (int) (120 * k), (int) (175 * k));
                    }
                    default -> { // soft lavender, calm enough for fights
                        double s1 = Math.pow(0.5 + 0.5 * Math.sin(u * Math.PI * 4), 3);
                        double s2 = Math.pow(0.5 + 0.5 * Math.sin((u + v * 0.5) * Math.PI * 2 + 2), 4);
                        double k = 0.16 + 0.38 * s1 + 0.16 * s2;
                        c = Px.rgb((int) (150 * k), (int) (110 * k), (int) (255 * k));
                    }
                }
                img.set(x, y, c);
            }
        }
        // sparkles (none for the calm PvP glint)
        int n = style == 2 ? 160 : style == 3 ? 0 : style == 5 ? 130 : 90;
        for (int i = 0; i < n; i++) {
            int x = rnd.nextInt(128), y = rnd.nextInt(128);
            int col = switch (style) {
                case 0 -> 0xFFB8FFD0;
                case 1, 5 -> 0xFFFFFFFF;
                case 4 -> 0xFFFFC040;
                case 6 -> 0xFFFFD3E3;
                default -> 0xFFFFE9A0;
            };
            img.set(x, y, col);
            if (rnd.nextInt(3) == 0) {
                int dim = Px.mix(col, 0xFF000000, 0.5f);
                img.set(x + 1, y, dim);
                img.set(x - 1, y, dim);
                img.set(x, y + 1, dim);
                img.set(x, y - 1, dim);
            }
        }
        Map<String, Px> out = new LinkedHashMap<>();
        out.put("textures/misc/enchanted_glint_item.png", img);
        out.put("textures/misc/enchanted_glint_armor.png", img);
        return out;
    }

    static Px glintPreview(Map<String, Px> tex) {
        return tex.get("textures/misc/enchanted_glint_item.png").sub(0, 0, 32, 32);
    }
}
