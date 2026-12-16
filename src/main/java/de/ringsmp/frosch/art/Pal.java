package de.ringsmp.frosch.art;

/**
 * Maps letters of a pixel map to colors. Colors up to 0xFFFFFF are opaque; larger values
 * carry their own alpha (0xAARRGGBB). '.' and ' ' are always transparent.
 */
public final class Pal {
    private final int[] c = new int[128];
    private final boolean[] has = new boolean[128];

    /** Pal.of("o", 0x102030, "m", 0x405060, ...) */
    public static Pal of(Object... kv) {
        return new Pal().with(kv);
    }

    /** A copy with more (or replaced) letters. */
    public Pal with(Object... kv) {
        Pal n = copy();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            String keys = (String) kv[i];
            int col = ((Number) kv[i + 1]).intValue();
            if (Integer.toUnsignedLong(col) <= 0xFFFFFFL) col |= 0xFF000000;
            for (char k : keys.toCharArray()) {
                n.c[k] = col;
                n.has[k] = true;
            }
        }
        return n;
    }

    /** A copy where the letters of other replace this palette's letters. */
    public Pal and(Pal other) {
        Pal n = copy();
        for (int i = 0; i < 128; i++) {
            if (other.has[i]) {
                n.c[i] = other.c[i];
                n.has[i] = true;
            }
        }
        return n;
    }

    public int get(char ch) {
        if (ch == '.' || ch == ' ') return 0;
        if (ch >= 128 || !has[ch]) throw new IllegalArgumentException("No color for letter '" + ch + "'");
        return c[ch];
    }

    public boolean has(char ch) {
        return ch < 128 && has[ch];
    }

    private Pal copy() {
        Pal n = new Pal();
        System.arraycopy(c, 0, n.c, 0, 128);
        System.arraycopy(has, 0, n.has, 0, 128);
        return n;
    }
}
