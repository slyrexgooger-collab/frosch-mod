package de.slyrex.frosch.ui;

/** A coin made of pixels that turns around its own axis: a smiling face in front, a 30 on the back. It belongs to the first secret. */
public final class Coin {
    private static final String[] FRONT = {
            "....YYYYYY....",
            "..YYOOOOOOYY..",
            ".YOOOOOOOOOOy.",
            ".YOHHOOOOOOOy.",
            "YOOHOOOOOOOOoy",
            "YOOOGGOOGGOOoy",
            "YOOOGGOOGGOOoy",
            "YOOOOOOOOOOOoy",
            "YOOGOOOOOOGOoy",
            "YOOGGOOOOGGooy",
            ".YOOGLLLLGOoy.",
            ".YOOOGGGGOooy.",
            "..yyOOoooyyy..",
            "....yyyyyy....",
    }, BACK = {
            "....YYYYYY....",
            "..YYKKKKKKYY..",
            ".YKKKKKKKKKKy.",
            ".YKKKKKKKKKKy.",
            "YKNNNNKKNNNNKy",
            "YKKKKNKKNKKNKy",
            "YKKNNNKKNKKNKy",
            "YKKKKNKKNKKNKy",
            "YKKKKNKKNKKNKy",
            "YKNNNNKKNNNNKy",
            ".YKKKKKKKKKKy.",
            ".YKKKKKKKKKKy.",
            "..yyKKKKKKyy..",
            "....yyyyyy....",
    };
    private static final int SIDE = 14, RIM = 0xFFB98200, RIM_LOW = 0xFF7A5200;
    /** Seconds a found secret is celebrated. */
    private static final float PARTY = 3.4f;
    private static long party;

    private Coin() {
    }

    private static int color(char k) {
        return switch (k) {
            case 'Y' -> 0xFFFFF23A;
            case 'y' -> 0xFFE2A800;
            case 'O' -> 0xFFFFD021;
            case 'o' -> 0xFFF3B414;
            case 'H' -> 0xFFFFF7B8;
            case 'G' -> 0xFF3E9A14;
            case 'L' -> 0xFF72DD22;
            case 'K' -> 0xFF15130C;
            default -> 0xFFFFE61F;
        };
    }

    /** angle in radians: 0 shows the face, half a turn the back, a quarter turn only the edge. */
    public static void draw(float cx, float cy, float r, float angle) {
        float cos = (float) Math.cos(angle), k = Math.max(0.06f, Math.abs(cos)), px = 2 * r / SIDE, top = cy - r;
        // the thickness of the coin comes out at the side that turns away
        float edge = r * 0.24f * (float) Math.sin(angle) * (cos < 0 ? 1 : -1);
        float light = Math.max(0, (float) Math.cos(2 * angle - 0.7f));
        light = 0.28f * light * light * light * light * light * light;
        String[] art = cos < 0 ? BACK : FRONT;
        for (int row = 0; row < SIDE; row++) {
            String line = art[row];
            int first = 0;
            while (line.charAt(first) == '.') first++;
            float y1 = top + row * px, y2 = y1 + px, half = (SIDE / 2f - first) * px * k;
            if (Math.abs(edge) > 0.05f) Gfx.fill(cx - half + Math.min(0, edge), y1, cx + half + Math.max(0, edge), y2, row < 9 ? RIM : RIM_LOW);
            for (int c = first; c < SIDE - first; ) {
                char p = line.charAt(c);
                int end = c + 1;
                while (end < SIDE - first && line.charAt(end) == p) end++;
                Gfx.fill(cx + (c - SIDE / 2f) * px * k, y1, cx + (end - SIDE / 2f) * px * k, y2, light > 0.01f ? Gfx.lerpColor(color(p), 0xFFFFFFFF, light) : color(p));
                c = end;
            }
        }
    }

    /** Standing on a point, in the place of a small animal: it turns slowly and never shows only its edge for long. */
    static void stand(float cx, float feet, float r) {
        float t = Anim.time() * 1.5f;
        draw(cx, feet - r, r, t - 0.42f * (float) Math.sin(2 * t));
    }

    // ---------- when a secret is found ----------

    public static void celebrate() {
        party = Anim.now();
    }

    /** Coins fall through a box for a few seconds after a secret was found. */
    public static void party(float x1, float y1, float x2, float y2) {
        float t = (Anim.now() - party) / 1e9f;
        if (party == 0 || t > PARTY) return;
        float w = x2 - x1, h = y2 - y1;
        int n = Math.round(Math.min(60, 14 + w / 9));
        for (int i = 0; i < n; i++) {
            float at = t - (i * 0.37f) % 1.3f, r = 5 + i % 4 * 2;
            if (at <= 0) continue;
            float y = y1 - r + h * (0.35f * at + 0.55f * at * at) * (0.8f + 0.4f * ((i * 0.31f) % 1));
            if (y < y2 + r) draw(x1 + w * ((i * 0.618f) % 1), y, r, t * (3 + i % 4) + i);
        }
    }
}
