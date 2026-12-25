package de.slyrex.frosch.feature;

/**
 * Works out which blocks belong to a circle, a ball, a dome and so on. Both halves of a row are the same, so a row is only
 * the place where it starts and the place where the hole in its middle starts, both counted from the end.
 */
public final class Shape {
    public enum Kind {
        CIRCLE("Circle"), OVAL("Oval"), BALL("Sphere"), DOME("Dome"), EGG("Egg"), TOWER("Tower"), CONE("Cone");

        public final String title;

        Kind(String title) {
            this.title = title;
        }

        /** Only one layer. */
        public boolean flat() {
            return this == CIRCLE || this == OVAL;
        }

        /** The depth can be another one than the width. */
        public boolean deep() {
            return this == OVAL || this == EGG || this == TOWER;
        }

        /** The height can be chosen. */
        public boolean high() {
            return !flat() && this != BALL;
        }
    }

    public static final int MIN = 3, MAX = 99;
    private static final double TINY = 1e-6;

    public final Kind kind;
    /** Blocks from side to side, from the bottom to the top, and from the back to the front. */
    public final int w, h, d;
    public final int total;
    private final int[] start, hole, layers;

    /** thickness is the thickness of the wall when the shape is not filled. */
    public Shape(Kind kind, int width, int depth, int height, int thickness, boolean filled) {
        this.kind = kind;
        w = Math.clamp(width, MIN, MAX);
        d = kind.deep() ? Math.clamp(depth, MIN, MAX) : w;
        h = kind.flat() ? 1 : kind == Kind.BALL ? w : Math.clamp(height, 1, MAX);
        start = new int[h * d];
        hole = new int[h * d];
        layers = new int[h];
        int sum = 0, less = Math.max(0, thickness - 1);
        for (int y = 0; y < h; y++) {
            for (int z = 0; z < d; z++) {
                int i = y * d + z, a = first(y, z, 0), b = w;
                // a block is hidden when all its neighbors belong to the shape too
                if (!filled && a < w) {
                    b = Math.max(first(y, z, less) + 1, Math.max(first(y, z - 1, less), first(y, z + 1, less)));
                    b = Math.max(b, Math.max(first(y - 1, z, less), first(y + 1, z, less)));
                }
                start[i] = a;
                hole[i] = Math.max(a, b);
                layers[y] += Math.max(0, w - 2 * a) - Math.max(0, w - 2 * hole[i]);
            }
            sum += layers[y];
        }
        total = sum;
    }

    /** The first block of a row that is inside of the shape when it is made smaller by some blocks all around; w for an empty row. */
    private int first(int y, int z, int smaller) {
        if (z < 0 || z >= d) return w;
        double rx = w / 2.0 - smaller, rz = d / 2.0 - smaller, up = 0;
        if (kind == Kind.BALL || kind == Kind.EGG) up = (y + 0.5 - h / 2.0) / Math.max(0.01, h / 2.0 - smaller);
        if (kind == Kind.DOME) {
            // the upper half of a ball: an odd one has its widest layer at the bottom. Below the bottom it is open
            double half = w % 2 == 0 ? 0.5 : 0;
            up = (Math.max(0, y) + half) / Math.max(0.01, h - 0.5 + half - smaller);
        }
        if (kind == Kind.CONE) {
            if (y >= h) return w;
            // the tip is one block, or four on an even base
            double tip = smaller > 0 ? 0 : w % 2 == 0 ? 0.75 : 0.5;
            rx = rz = Math.max(tip, w / 2.0 * (1 - Math.max(0, y) / (double) h) - smaller);
        }
        if (rx <= 0 || rz <= 0) return w;
        double side = (z + 0.5 - d / 2.0) / rz, rest = 1 - up * up - side * side;
        if (rest < -TINY) return w;
        int x = (int) Math.ceil(w / 2.0 - rx * Math.sqrt(Math.max(0, rest)) - 0.5 - TINY);
        return x > (w - 1) / 2 ? w : Math.max(0, x);
    }

    /** Where a row starts; w or more when it is empty. It ends at the same distance from the other side. */
    public int start(int y, int z) {
        return start[y * d + z];
    }

    /** Where the hole in the middle of a row starts; more than half of w when there is none. */
    public int hole(int y, int z) {
        return hole[y * d + z];
    }

    public boolean at(int x, int y, int z) {
        if (x < 0 || y < 0 || z < 0 || x >= w || y >= h || z >= d) return false;
        int i = y * d + z, side = Math.min(x, w - 1 - x);
        return side >= start[i] && side < hole[i];
    }

    /** How many blocks a layer has. */
    public int layer(int y) {
        return layers[y];
    }
}
