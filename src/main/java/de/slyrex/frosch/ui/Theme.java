package de.slyrex.frosch.ui;

import de.slyrex.frosch.ui.Design.Part;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * A design, worked out: every color and shape the menu is drawn with. The player picks only a few
 * colors, all others are made from them, so that texts can be read on every window.
 */
public final class Theme {
    /** Edges around cards and buttons. */
    static final int NO_EDGE = 0, PIXEL = 2;
    /** Places of the navigation. */
    static final int POND = 0, SIDE = 1, TABS = 2;
    /** Size of the window; it never gets bigger than the screen. */
    static final int[] WIDTH = {600, 720, 880, 4000}, HEIGHT = {360, 430, 530, 4000};
    /** Blocks that can shine through the window. Only textures that do not move. */
    public static final String[] BLOCKS = {"", "dirt", "stone", "deepslate_tiles", "oak_planks", "dark_oak_planks", "cherry_planks", "moss_block", "nether_bricks",
            "netherrack", "end_stone", "purpur_block", "obsidian", "amethyst_block", "packed_ice", "dark_prismarine", "gold_block", "black_concrete_powder"};
    /** How much is left of the corners of the round design. */
    private static final float[] ROUND = {0, 0.35f, 0.7f, 1};
    /** Text on light and on dark windows, and thin dark layers on light windows. */
    private static final int BLACK = 0x17211C, WHITE = 0xF3F6F5, SMOKE = 0x2A3330;

    private static final Map<Design, Theme> KNOWN = new HashMap<>();

    /** True for a bright window with dark texts. */
    final boolean light;
    final int accent, second, accentBg, onAccent, windowTop, windowBottom, panel, card, cardHover, button, buttonHover;
    final int text, muted, dim, stroke, strokeSoft, well, field, track, red, gold;
    /** The pond: water, lily pads and the texts on it. */
    final int water, deep, pad, padLow, padSide, waterText, waterMuted;
    /** The edge of a block: line around it, light side, dark side. */
    final int frame, shine, shade;
    /** What thin white and black layers of the pages turn into on a light window. */
    final int smoke = SMOKE, sheet;
    final float round, textScale, speed;
    final int blend, edges, rows, window, darkness, opacity, grain, change, backdrop, amount, navigation, mascot;
    final boolean blur, shadows, pixelHeadings, pixelTexts, textShadow, spot, waves;
    /** The player picked a color for the water, so the pictures of the pond take it on too. */
    final boolean tinted;
    /** Coins sit and swim where there are animals and lily pads in the other designs. */
    final boolean coins, bananas;
    /** The block behind the window color, or null. */
    final Identifier block;

    static Theme of(Design d) {
        Theme t = KNOWN.get(d);
        if (t == null) {
            // while a color is dragged there is a new design in every frame
            if (KNOWN.size() > 80) KNOWN.clear();
            KNOWN.put(d, t = new Theme(d));
        }
        return t;
    }

    private Theme(Design d) {
        int base = d.get(Part.BASE);
        light = contrast(BLACK, base) > contrast(WHITE, base);
        int away = light ? 0x000000 : 0xFFFFFF, a = readable(d.get(Part.ACCENT), base, 3.3f, away);
        accent = solid(a);
        accentBg = (light ? 0x2C000000 : 0x33000000) | a;
        blend = d.get(Part.BLEND);
        int b = blend == 0 ? a : readable(d.get(Part.SECOND), base, 2.2f, away);
        int on = Math.min(contrast(0xFFFFFF, a), contrast(0xFFFFFF, b)) > 3.2f ? 0xFFFFFF : 0x07120C;
        // one text has to be readable on both ends of a button
        for (int i = 0; i < 12 && contrast(on, b) < 3.2f; i++) b = Gfx.mix(b, a, 0.25f);
        second = solid(b);
        onAccent = solid(on);

        opacity = d.get(Part.OPACITY);
        windowTop = percent(opacity) << 24 | Gfx.mix(base, a, light ? 0.02f : 0.05f);
        float darker = light ? 0.05f : Math.max(0.25f, 0.6f - 1.2f * Gfx.luminance(base));
        windowBottom = percent(Math.min(100, opacity + 2)) << 24 | Gfx.mix(Gfx.mix(base, 0x000000, darker), a, 0.03f);
        panel = 0xFA000000 | (light ? Gfx.mix(base, 0xFFFFFF, 0.6f) : Gfx.mix(Gfx.mix(base, 0xFFFFFF, 0.015f), a, 0.05f));
        sheet = Gfx.mix(0xFCFEFD, a, 0.02f);
        card = light ? 0x8C000000 | sheet : 0x12000000 | Gfx.mix(0xFFFFFF, a, 0.25f);
        cardHover = light ? 0xD6000000 | sheet : 0x22000000 | Gfx.mix(0xFFFFFF, a, 0.35f);

        int ink = light ? BLACK : WHITE;
        text = solid(Gfx.mix(ink, a, 0.04f));
        muted = solid(Gfx.mix(soft(ink, base, light ? 5.8f : 7.6f), a, 0.1f));
        dim = solid(Gfx.mix(soft(ink, base, light ? 3.6f : 3.9f), a, 0.1f));
        red = solid(readable(0xFF7070, base, 3.6f, away));
        gold = solid(readable(0xFFD166, base, 3.2f, away));

        edges = d.get(Part.EDGES);
        boolean pixel = edges == PIXEL;
        stroke = edges == NO_EDGE ? 0 : light ? 0x3C000000 | SMOKE : 0x26FFFFFF;
        strokeSoft = edges == NO_EDGE ? 0 : light ? 0x22000000 | SMOKE : 0x14FFFFFF;
        well = light ? 0x20000000 | SMOKE : 0x4A000000;
        field = light ? 0xE0000000 | sheet : 0x66000000;
        track = light ? 0x3A000000 | SMOKE : 0x30FFFFFF;
        // Minecraft's buttons are solid blocks
        button = pixel ? solid(Gfx.mix(base, 0xFFFFFF, light ? 0.45f : 0.17f)) : light ? 0xE6000000 | sheet : 0x1CFFFFFF;
        buttonHover = pixel ? solid(Gfx.mix(base, 0xFFFFFF, light ? 0.75f : 0.29f)) : light ? solid(sheet) : 0x30FFFFFF;
        frame = light ? solid(Gfx.mix(base, 0x000000, 0.62f)) : 0xC4000000;
        shine = light ? 0xE8FFFFFF : 0x40FFFFFF;
        shade = light ? 0x66000000 : 0x5A000000;

        int w = d.get(Part.WATER), p = d.get(Part.PADS);
        int pool = w >= 0 ? w : light ? Gfx.mix(0x86C5DA, a, 0.15f) : Gfx.mix(0x12303A, a, 0.20f);
        int depth = w >= 0 ? Gfx.mix(w, 0x000000, light ? 0.3f : 0.62f) : light ? Gfx.mix(0x4E9CB8, a, 0.10f) : Gfx.mix(0x050D12, a, 0.05f);
        tinted = w >= 0;
        coins = d.get(Part.MASCOT) == Mascot.COIN;
        bananas = d.get(Part.MASCOT) == Mascot.BANANA;
        water = solid(pool);
        deep = solid(depth);
        pad = solid(p >= 0 ? p : Gfx.mix(0x3FA85F, a, 0.25f));
        padLow = solid(p >= 0 ? Gfx.mix(p, 0x000000, 0.38f) : Gfx.mix(0x1F6B3C, a, 0.10f));
        padSide = p >= 0 ? solid(Gfx.mix(p, 0x000000, 0.62f)) : 0xFF123F25;
        int ground = Gfx.mix(pool, depth, 0.45f), letters = contrast(BLACK, ground) > contrast(WHITE, ground) ? BLACK : WHITE;
        waterText = solid(letters);
        waterMuted = solid(soft(letters, ground, 6.4f));

        round = ROUND[d.get(Part.ROUNDNESS)];
        shadows = d.is(Part.SHADOWS);
        rows = d.get(Part.ROWS);
        window = d.get(Part.WINDOW);
        darkness = d.get(Part.DARKNESS);
        blur = d.is(Part.BLUR);
        int pattern = d.get(Part.PATTERN);
        block = pattern == 0 ? null : block(pattern);
        grain = d.get(Part.GRAIN);
        pixelHeadings = d.is(Part.HEADINGS);
        pixelTexts = d.is(Part.TEXTS);
        // a dark shadow below dark letters would only blur them
        textShadow = d.is(Part.TEXT_SHADOW) && !light;
        textScale = d.get(Part.TEXT_SIZE) / 100f;
        speed = d.get(Part.SPEED) / 100f;
        change = d.get(Part.CHANGE);
        backdrop = d.get(Part.BACKDROP);
        amount = d.get(Part.AMOUNT);
        spot = d.is(Part.SPOT);
        waves = d.is(Part.WAVES);
        navigation = d.get(Part.NAVIGATION);
        mascot = d.get(Part.MASCOT);
    }

    /** Texture of one of the {@link #BLOCKS}. */
    static Identifier block(int i) {
        return Identifier.withDefaultNamespace("textures/block/" + BLOCKS[i] + ".png");
    }

    // ---------- colors ----------

    private static int solid(int rgb) {
        return 0xFF000000 | rgb;
    }

    private static int percent(int p) {
        return Math.round(p * 2.55f);
    }

    /** How much two colors stand out from each other, from 1 to 21. Small texts need about 4.5. */
    static float contrast(int a, int b) {
        float x = bright(a) + 0.05f, y = bright(b) + 0.05f;
        return x > y ? x / y : y / x;
    }

    /** Brightness as the eye sees it, 0 to 1. */
    private static float bright(int rgb) {
        return 0.2126f * bright(rgb, 16) + 0.7152f * bright(rgb, 8) + 0.0722f * bright(rgb, 0);
    }

    private static float bright(int rgb, int shift) {
        return (float) Math.pow((rgb >> shift & 255) / 255f, 2.2);
    }

    /** Moves a color towards white or black until it stands out enough from the ground. */
    private static int readable(int rgb, int ground, float wanted, int away) {
        for (int i = 0; i < 24 && contrast(rgb, ground) < wanted; i++) rgb = Gfx.mix(rgb, away, 0.08f);
        return rgb;
    }

    /** A quieter text color: fades into the ground until just the wanted contrast is left. */
    private static int soft(int text, int ground, float wanted) {
        float near = 0, far = 1;
        for (int i = 0; i < 8; i++) {
            float t = (near + far) / 2;
            if (contrast(Gfx.mix(text, ground, t), ground) > wanted) near = t;
            else far = t;
        }
        return Gfx.mix(text, ground, near);
    }
}
