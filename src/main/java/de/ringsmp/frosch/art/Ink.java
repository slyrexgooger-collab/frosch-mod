package de.ringsmp.frosch.art;

/** Shared colors of the Frosch originals. Each group uses its own letters. */
final class Ink {
    private Ink() {
    }

    /** Frog greens 1 (outline) to 5 (highlight), W eye white, X pupil, p pink. */
    static final Pal FROG = Pal.of("1", 0x0C3620, "2", 0x1A6B3C, "3", 0x2BAE5A, "4", 0x5FDB88, "5", 0xBDF8CF,
            "W", 0xF4FFF6, "X", 0x08110B, "p", 0xFF8FB1);
    /** Gold y (outline) Y u U. */
    static final Pal GOLD = Pal.of("y", 0x5C3802, "Y", 0xC08210, "u", 0xFFCF3F, "U", 0xFFF3B0);
    /** Ruby r (outline) R q. */
    static final Pal RUBY = Pal.of("r", 0x620A1B, "R", 0xCC1E3A, "q", 0xFF7287);
    /** Silver s (outline) S v V. */
    static final Pal SILVER = Pal.of("s", 0x2F3541, "S", 0x8994A6, "v", 0xD4DCE8, "V", 0xFFFFFF);
    /** Near black K, dark k, gray G, white w, sparkle *. */
    static final Pal DARK = Pal.of("K", 0x0D0D11, "k", 0x25252D, "G", 0x4A4A56, "w", 0xF0F0F4, "*", 0xFFFFFF);
    /** Wood b (outline) B n N. */
    static final Pal BROWN = Pal.of("b", 0x29180C, "B", 0x55351A, "n", 0x86582E, "N", 0xB5844B);

    static final Pal ALL = FROG.and(GOLD).and(RUBY).and(SILVER).and(DARK).and(BROWN);

    /** Gem ramps for the crystal designs: every tier is its own stone. Letters o d m l h. */
    static Pal gem(Tier t) {
        return switch (t) {
            case WOODEN -> Pal.of("o", 0x4A2105, "d", 0x9A4B0C, "m", 0xD9831A, "l", 0xFFBE4A, "h", 0xFFEBB0); // amber
            case STONE -> Pal.of("o", 0x1F1D27, "d", 0x474354, "m", 0x777188, "l", 0xB0A9C2, "h", 0xE9E5F5); // smoky quartz
            case COPPER -> Pal.of("o", 0x4D1608, "d", 0xA03A15, "m", 0xE36A2C, "l", 0xFFA46A, "h", 0xFFDCC0); // sunstone
            case IRON -> Pal.of("o", 0x36435D, "d", 0x8CA3C4, "m", 0xC9D8EE, "l", 0xEEF6FF, "h", 0xFFFFFF); // quartz
            case GOLDEN -> Pal.of("o", 0x5A3A00, "d", 0xB58100, "m", 0xF0C01B, "l", 0xFFE36B, "h", 0xFFF9CC); // citrine
            case DIAMOND -> Pal.of("o", 0x0A2E47, "d", 0x197DAF, "m", 0x3EC8EE, "l", 0x9CEFFF, "h", 0xEAFFFF); // diamond
            case NETHERITE -> Pal.of("o", 0x160A25, "d", 0x481E76, "m", 0x8040C8, "l", 0xC08CFF, "h", 0xF1DEFF); // amethyst
        };
    }
}
