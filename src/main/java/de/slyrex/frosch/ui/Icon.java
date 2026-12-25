package de.slyrex.frosch.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Line icons of the menu, drawn for this mod. Each one is a small path on a 24 x 24 grid:
 * M/L points, C curve, Z close, O circle (x y r), R round box (x y w h r), A arc (x y r from to);
 * everything after F is filled instead of drawn as a line.
 */
public enum Icon {
    HOME("M 3.5 11 L 12 4 20.5 11 M 6 9.5 L 6 20 18 20 18 9.5 M 10 20 L 10 14.5 14 14.5 14 20"),
    BRUSH("M 20 4 L 11.8 12.3 C 9 11.3 6.5 13 6.3 15.5 C 6.1 17.5 5 18.6 3.5 19 C 7 21.2 12.6 20 13 16 C 13.1 14.4 12.7 13.2 11.8 12.3"),
    SWORD("M 20 4 L 20 8 10.5 17.5 6.5 13.5 16 4 Z M 4.8 12.2 L 11.8 19.2 M 8 16 L 4 20"),
    CHAT("M 5 5 L 19 5 C 20.1 5 21 5.9 21 7 L 21 15 C 21 16.1 20.1 17 19 17 L 11 17 6.5 20.5 6.5 17 5 17 C 3.9 17 3 16.1 3 15 L 3 7 C 3 5.9 3.9 5 5 5 Z"),
    TOOLS("R 3 8 18 12 2.5 M 8.5 8 L 8.5 6 C 8.5 4.9 9.4 4 10.5 4 L 13.5 4 C 14.6 4 15.5 4.9 15.5 6 L 15.5 8 M 3 13 L 21 13 M 12 11.5 L 12 14.5"),
    SLIDERS("M 4 7 L 11.4 7 M 16.6 7 L 20 7 O 14 7 2.6 M 4 17 L 7.4 17 M 12.6 17 L 20 17 O 10 17 2.6"),
    SEARCH("O 11 11 6.5 M 16 16 L 20.5 20.5"),
    BACK("M 15 5 L 8 12 15 19"),
    NEXT("M 9 5 L 16 12 9 19"),
    CLOSE("M 6 6 L 18 18 M 18 6 L 6 18"),
    PLUS("M 12 5 L 12 19 M 5 12 L 19 12"),
    MINUS("M 5 12 L 19 12"),
    CHECK("M 5 12.5 L 10 17.5 19.5 7"),
    COPY("R 8 8 12 12 2.5 M 16 4.3 L 7 4.3 C 5.4 4.3 4.3 5.4 4.3 7 L 4.3 16"),
    TRASH("M 4 7 L 20 7 M 9 7 L 9.5 4 14.5 4 15 7 M 6 7 L 7 20 17 20 18 7 M 10 11 L 10 16 M 14 11 L 14 16"),
    STAR("M 12 3.5 L 14.4 9.3 20.6 9.7 15.8 13.7 17.3 19.8 12 16.5 6.7 19.8 8.2 13.7 3.4 9.7 9.6 9.3 Z"),
    STAR_ON("F M 12 3 L 14.6 9 21.1 9.5 16.1 13.8 17.6 20.2 12 16.8 6.4 20.2 7.9 13.8 2.9 9.5 9.4 9 Z"),
    PLACE("M 12 21 C 7.5 16.5 5 13.3 5 10 C 5 6 8.1 3 12 3 C 15.9 3 19 6 19 10 C 19 13.3 16.5 16.5 12 21 Z O 12 10 2.5"),
    CALC("R 5 3 14 18 2.5 M 8.5 7.5 L 15.5 7.5 M 8.6 12 L 8.7 12 M 12 12 L 12.1 12 M 15.4 12 L 15.5 12 M 8.6 16.5 L 8.7 16.5 M 12 16.5 L 12.1 16.5 M 15.4 16.5 L 15.5 16.5"),
    COMPASS("O 12 12 9 M 15.8 8.2 L 13.6 13.6 8.2 15.8 10.4 10.4 Z"),
    EYE("M 2.5 12 C 5 7.5 8.3 5.5 12 5.5 C 15.7 5.5 19 7.5 21.5 12 C 19 16.5 15.7 18.5 12 18.5 C 8.3 18.5 5 16.5 2.5 12 Z O 12 12 3"),
    THUMB_UP("M 7 11 L 11 3.5 C 12.7 3.5 13.5 4.8 13.2 6.5 L 12.6 9.5 18.5 9.5 C 20 9.5 20.8 10.7 20.4 12 L 18.6 18.5 C 18.3 19.5 17.6 20 16.6 20 L 7 20 Z M 7 11 L 3.5 11 3.5 20 7 20"),
    THUMB_DOWN("M 7 13 L 11 20.5 C 12.7 20.5 13.5 19.2 13.2 17.5 L 12.6 14.5 18.5 14.5 C 20 14.5 20.8 13.3 20.4 12 L 18.6 5.5 C 18.3 4.5 17.6 4 16.6 4 L 7 4 Z M 7 13 L 3.5 13 3.5 4 7 4"),
    SHIELD("M 12 3 L 19.5 6 19.5 11.5 C 19.5 16 16.5 19.5 12 21 C 7.5 19.5 4.5 16 4.5 11.5 L 4.5 6 Z"),
    WARNING("M 12 4 L 21 19.5 3 19.5 Z M 12 10 L 12 14 M 12 16.8 L 12 16.9"),
    REFRESH("A 12 12 7.5 -40 230 M 18.5 2.8 L 18 7.2 13.6 6.8"),
    DOWNLOAD("M 12 4 L 12 15 M 7 10.5 L 12 15.5 17 10.5 M 4.5 20 L 19.5 20"),
    FOLDER("M 5 5 L 9.5 5 11.5 7.5 19 7.5 C 19.8 7.5 20.5 8.2 20.5 9 L 20.5 17.5 C 20.5 18.3 19.8 19 19 19 L 5 19 C 4.2 19 3.5 18.3 3.5 17.5 L 3.5 6.5 C 3.5 5.7 4.2 5 5 5 Z"),
    PLAY("M 7.5 5 L 18.5 12 7.5 19 Z"),
    PAUSE("M 8.5 5 L 8.5 19 M 15.5 5 L 15.5 19"),
    CLOCK("O 12 12 8.5 M 12 7.5 L 12 12 15.5 14"),
    SKULL("M 6.5 17 C 4.5 15.5 3.8 13.5 3.8 11.2 C 3.8 6.5 7.4 3.5 12 3.5 C 16.6 3.5 20.2 6.5 20.2 11.2 C 20.2 13.5 19.5 15.5 17.5 17 L 17.5 20.5 6.5 20.5 Z O 9 11.5 1.4 O 15 11.5 1.4"),
    LINK("M 13 5 L 19 5 19 11 M 19 5 L 11 13 M 10 6 L 6.5 6 C 5.5 6 5 6.5 5 7.5 L 5 17.5 C 5 18.5 5.5 19 6.5 19 L 16.5 19 C 17.5 19 18 18.5 18 17.5 L 18 14"),
    UNDO("M 8 5 L 4 9 8 13 M 4 9 L 14 9 C 17.5 9 20 11.3 20 14.5 C 20 17.7 17.5 20 14 20 L 9 20"),
    PENCIL("M 4 20 L 5 15.5 16 4.5 C 17 3.5 18.5 3.5 19.5 4.5 C 20.5 5.5 20.5 7 19.5 8 L 8.5 19 Z M 14 6.5 L 17.5 10"),
    ERASER("M 9 20 L 4.5 15.5 C 3.7 14.7 3.7 13.5 4.5 12.7 L 12.7 4.5 C 13.5 3.7 14.7 3.7 15.5 4.5 L 19.5 8.5 C 20.3 9.3 20.3 10.5 19.5 11.3 L 11 20 Z M 8.5 8.7 L 15.3 15.5 M 11 20 L 20 20"),
    MOVE("M 12 3 L 12 21 M 3 12 L 21 12 M 9 6 L 12 3 15 6 M 9 18 L 12 21 15 18 M 6 9 L 3 12 6 15 M 18 9 L 21 12 18 15"),
    INFO("O 12 12 8.5 M 12 11 L 12 16 M 12 8 L 12 8.1"),
    USER("O 12 8 4 M 4.5 20.5 C 5 16.5 8 14.5 12 14.5 C 16 14.5 19 16.5 19.5 20.5"),
    SMILE("O 12 12 9 M 8 14 C 9 16 10.5 17 12 17 C 13.5 17 15 16 16 14 M 9 9 L 9 9.8 M 15 9 L 15 9.8"),
    BACKSPACE("M 9 5.5 L 19 5.5 C 20.2 5.5 21 6.3 21 7.5 L 21 16.5 C 21 17.7 20.2 18.5 19 18.5 L 9 18.5 2.5 12 Z M 11.5 9.5 L 16.5 14.5 M 16.5 9.5 L 11.5 14.5"),
    IMAGE("R 3.5 5 17 14 2.5 O 8.5 9.5 1.5 M 4 17 L 9.5 12 13 15.5 16 12.5 20 16.5"),
    SEND("M 4 12 L 20 4.5 14 20 11.5 13.5 Z M 11.5 13.5 L 20 4.5"),
    BOX("M 12 3 L 20 7.5 20 16.5 12 21 4 16.5 4 7.5 Z M 4 7.5 L 12 12 20 7.5 M 12 12 L 12 21"),
    GRID("R 4 4 6.5 6.5 1.5 R 13.5 4 6.5 6.5 1.5 R 4 13.5 6.5 6.5 1.5 R 13.5 13.5 6.5 6.5 1.5"),
    BELL("M 6 16.5 L 6 11 C 6 7.7 8.7 5 12 5 C 15.3 5 18 7.7 18 11 L 18 16.5 19.5 18 4.5 18 Z M 10.5 21 L 13.5 21 M 12 3 L 12 5"),
    KEYBOARD("R 2.5 6 19 12 2.5 M 6.5 10 L 6.6 10 M 10 10 L 10.1 10 M 13.9 10 L 14 10 M 17.4 10 L 17.5 10 M 8 14 L 16 14"),
    HEART("M 12 20 C 6 15.5 3.5 12.5 3.5 9 C 3.5 6.3 5.5 4.5 7.8 4.5 C 9.6 4.5 11.1 5.5 12 7 C 12.9 5.5 14.4 4.5 16.2 4.5 C 18.5 4.5 20.5 6.3 20.5 9 C 20.5 12.5 18 15.5 12 20 Z"),
    HEART_ON("F M 12 20.4 C 6 15.9 3 12.5 3 9 C 3 6 5.2 4 7.8 4 C 9.6 4 11.1 5 12 6.5 C 12.9 5 14.4 4 16.2 4 C 18.8 4 21 6 21 9 C 21 12.5 18 15.9 12 20.4 Z"),
    LOCK("R 5 11 14 9.5 2.5 M 8 11 L 8 8 C 8 5.5 9.7 4 12 4 C 14.3 4 16 5.5 16 8 L 16 11"),
    UNLOCK("R 5 11 14 9.5 2.5 M 8 11 L 8 7.5 C 8 5 9.7 3.5 12 3.5 C 13.9 3.5 15.3 4.5 15.8 6"),
    PALETTE("M 12 3.5 C 7 3.5 3.5 7 3.5 12 C 3.5 17 7 20.5 11.5 20.5 C 13 20.5 13.7 19.5 13.3 18.3 C 12.7 16.6 13.6 15.2 15.5 15.2 L 17.5 15.2 C 19.4 15.2 20.5 13.9 20.5 11.8 C 20.5 7 17 3.5 12 3.5 Z O 8 9.5 0.9 O 12 7.5 0.9 O 16 9.5 0.9 O 7.6 14 0.9"),
    CAMERA("M 4 8 L 7.5 8 9 5.5 15 5.5 16.5 8 20 8 C 20.6 8 21 8.4 21 9 L 21 18 C 21 18.6 20.6 19 20 19 L 4 19 C 3.4 19 3 18.6 3 18 L 3 9 C 3 8.4 3.4 8 4 8 Z O 12 13 3.5"),
    GAMEPAD("M 7.5 7.5 L 16.5 7.5 C 19.5 7.5 21.5 10 21.5 13.5 C 21.5 16.5 20.5 18.2 18.8 18.2 C 17 18.2 16.2 15.7 14.5 15.7 L 9.5 15.7 C 7.8 15.7 7 18.2 5.2 18.2 C 3.5 18.2 2.5 16.5 2.5 13.5 C 2.5 10 4.5 7.5 7.5 7.5 Z M 8.3 10 L 8.3 13 M 6.8 11.5 L 9.8 11.5 O 15 12.7 0.4 O 17.2 10.5 0.4"),
    TROPHY("M 7 4 L 17 4 17 10 C 17 13 15 15 12 15 C 9 15 7 13 7 10 Z M 7 5.5 L 4 5.5 C 4 8.5 5 10.3 7.2 10.7 M 17 5.5 L 20 5.5 C 20 8.5 19 10.3 16.8 10.7 M 12 15 L 12 18.5 M 8.5 20 L 15.5 20"),
    CHART("M 4 20 L 20 20 M 6.5 16.5 L 6.5 12 M 12 16.5 L 12 5 M 17.5 16.5 L 17.5 9"),
    DICE("R 4 4 16 16 3 O 8.5 8.5 0.6 O 15.5 8.5 0.6 O 12 12 0.6 O 8.5 15.5 0.6 O 15.5 15.5 0.6"),
    GIFT("R 4 9 16 4 1 M 5.5 13 L 5.5 20 18.5 20 18.5 13 M 12 9 L 12 20 M 12 9 C 8.5 9 6.8 7.8 7 6 C 7.2 4.3 9.5 3.8 10.8 5.2 C 11.6 6.1 12 7.5 12 9 C 12 7.5 12.4 6.1 13.2 5.2 C 14.5 3.8 16.8 4.3 17 6 C 17.2 7.8 15.5 9 12 9"),
    LAYERS("M 12 4 L 20.5 8.5 12 13 3.5 8.5 Z M 3.5 12.5 L 12 17 20.5 12.5 M 3.5 16.3 L 12 20.8 20.5 16.3"),
    PIN("M 9 3.5 L 15 3.5 14.5 10 17.5 13.5 6.5 13.5 9.5 10 Z M 12 13.5 L 12 20.5"),
    FILTER("M 4 5 L 20 5 14 12.5 14 19.5 10 17.5 10 12.5 Z"),
    SHARE("O 6.5 12 2.5 O 17 6 2.5 O 17 18 2.5 M 8.7 10.8 L 14.8 7.2 M 8.7 13.2 L 14.8 16.8"),
    SAVE("M 5 4 L 16 4 20 8 20 20 4 20 4 5 C 4 4.4 4.4 4 5 4 Z M 8 4 L 8 9 15 9 15 4 M 8 20 L 8 14 16 14 16 20"),
    EXPAND("M 14 4 L 20 4 20 10 M 10 20 L 4 20 4 14 M 20 4 L 14 10 M 4 20 L 10 14"),
    MOON("M 19.5 14 C 15 15.8 9.5 12.5 9.8 6.5 C 9.8 5.5 10 4.6 10.3 3.8 C 6.3 5 3.8 8.3 3.8 12.2 C 3.8 17 7.6 20.5 12.2 20.5 C 15.7 20.5 18.5 18 19.5 14 Z"),
    SUN("O 12 12 4 M 12 2.5 L 12 5 M 12 19 L 12 21.5 M 2.5 12 L 5 12 M 19 12 L 21.5 12 M 5.3 5.3 L 7 7 M 17 17 L 18.7 18.7 M 5.3 18.7 L 7 17 M 17 7 L 18.7 5.3"),
    BOLT("M 13 3 L 5 13.5 11 13.5 10 21 19 10 12.8 10 Z"),
    FLAME("M 12 3 C 13 7 18 9 18 14.5 C 18 18 15.3 20.5 12 20.5 C 8.7 20.5 6 18 6 14.5 C 6 12.3 7.2 10.7 8.5 9.5 C 8.8 11 9.6 11.8 10.5 12 C 10.3 8.5 10.8 5.5 12 3 Z"),
    DROP("M 12 3.5 C 15.5 8 18 11 18 14.5 C 18 18 15.3 20.5 12 20.5 C 8.7 20.5 6 18 6 14.5 C 6 11 8.5 8 12 3.5 Z"),
    PAW("O 7 9 1.8 O 12 6.5 1.8 O 17 9 1.8 M 12 12 C 9 12 6.8 15 7 17.2 C 7.2 19.3 9.5 19.5 12 18.7 C 14.5 19.5 16.8 19.3 17 17.2 C 17.2 15 15 12 12 12 Z"),
    SHIRT("M 8.5 4 L 4 7 5.5 11 7.5 10.2 7.5 20 16.5 20 16.5 10.2 18.5 11 20 7 15.5 4 C 15 6 13.7 7 12 7 C 10.3 7 9 6 8.5 4 Z"),
    TARGET("O 12 12 8.5 O 12 12 4.5 O 12 12 0.7"),
    FLAG("M 6 21 L 6 4 M 6 5 L 18 5 15.5 9 18 13 6 13"),
    MUSIC("O 7 17.5 2.8 O 17 15.5 2.8 M 9.8 17.5 L 9.8 6 19.8 4 19.8 15.5"),
    FONT("M 5 6.5 L 5 4.5 19 4.5 19 6.5 M 12 4.5 L 12 19.5 M 9 19.5 L 15 19.5"),
    CURSOR("M 5 3.5 L 19 11 12.5 12.8 9.8 19 Z"),
    LIST("M 9 6 L 20 6 M 9 12 L 20 12 M 9 18 L 20 18 M 4.5 6 L 4.6 6 M 4.5 12 L 4.6 12 M 4.5 18 L 4.6 18"),
    HELP("O 12 12 8.5 M 9.5 9.8 C 9.7 8.2 10.7 7.5 12 7.5 C 13.5 7.5 14.5 8.4 14.5 9.7 C 14.5 11.5 12 11.6 12 13.6 M 12 16.3 L 12 16.4");

    private final String path;
    private List<float[]> strokes;
    private int filledFrom;

    Icon(String path) {
        this.path = path;
    }

    /** Draws the icon around a point. */
    public void draw(float cx, float cy, float size, int color) {
        Gfx.icon(this, cx, cy, size, color);
    }

    Atlas.Cell cell(int px) {
        long key = 2L << 40 | (long) ordinal() << 16 | px;
        Atlas.Cell c = Atlas.get(key);
        if (c != null) return c;
        if (strokes == null) parse();
        float k = 24f / px, half = Math.max(0.95f, 0.6f * k);
        return Atlas.add(key, px, px, 0, 0, (x, y) -> {
            float gx = (x + 0.5f) * k, gy = (y + 0.5f) * k, d = 99;
            boolean inside = false;
            for (int i = 0; i < strokes.size(); i++) {
                float[] s = strokes.get(i);
                for (int p = 2; p < s.length; p += 2) {
                    if (i < filledFrom) d = Math.min(d, distance(gx, gy, s[p - 2], s[p - 1], s[p], s[p + 1]) - half);
                    else {
                        d = Math.min(d, distance(gx, gy, s[p - 2], s[p - 1], s[p], s[p + 1]));
                        if (s[p - 1] > gy != s[p + 1] > gy && gx < (s[p] - s[p - 2]) * (gy - s[p - 1]) / (s[p + 1] - s[p - 1]) + s[p - 2]) inside = !inside;
                    }
                }
            }
            if (inside) d = -Math.abs(d);
            return Math.round(255 * Math.max(0, Math.min(1, 0.5f - d / k)));
        });
    }

    private static float distance(float x, float y, float ax, float ay, float bx, float by) {
        float dx = bx - ax, dy = by - ay, l = dx * dx + dy * dy;
        float t = l == 0 ? 0 : Math.max(0, Math.min(1, ((x - ax) * dx + (y - ay) * dy) / l));
        return (float) Math.hypot(x - ax - t * dx, y - ay - t * dy);
    }

    /** Turns the path into lines. */
    private void parse() {
        List<float[]> out = new ArrayList<>();
        List<Float> line = new ArrayList<>();
        filledFrom = Integer.MAX_VALUE;
        String[] t = path.split(" ");
        char cmd = 'M';
        int i = 0;
        while (i < t.length) {
            if (Character.isLetter(t[i].charAt(0))) {
                cmd = t[i++].charAt(0);
                if (cmd == 'F') filledFrom = 0;
                if (cmd == 'Z') {
                    line.add(line.get(0));
                    line.add(line.get(1));
                }
                if (cmd == 'F' || cmd == 'Z') continue;
            }
            switch (cmd) {
                case 'L' -> {
                    line.add(num(t[i++]));
                    line.add(num(t[i++]));
                }
                case 'C' -> {
                    float x0 = line.get(line.size() - 2), y0 = line.get(line.size() - 1);
                    float[] p = new float[6];
                    for (int k = 0; k < 6; k++) p[k] = num(t[i++]);
                    for (int k = 1; k <= 12; k++) {
                        float s = k / 12f, u = 1 - s;
                        line.add(u * u * u * x0 + 3 * u * u * s * p[0] + 3 * u * s * s * p[2] + s * s * s * p[4]);
                        line.add(u * u * u * y0 + 3 * u * u * s * p[1] + 3 * u * s * s * p[3] + s * s * s * p[5]);
                    }
                }
                default -> {
                    end(out, line);
                    if (cmd == 'M') {
                        line.add(num(t[i++]));
                        line.add(num(t[i++]));
                    } else if (cmd == 'O') {
                        arc(line, num(t[i++]), num(t[i++]), num(t[i++]), 0, 360);
                    } else if (cmd == 'A') {
                        arc(line, num(t[i++]), num(t[i++]), num(t[i++]), num(t[i++]), num(t[i++]));
                    } else if (cmd == 'R') {
                        float x = num(t[i++]), y = num(t[i++]), w = num(t[i++]), h = num(t[i++]), r = num(t[i++]);
                        arc(line, x + w - r, y + r, r, -90, 0);
                        arc(line, x + w - r, y + h - r, r, 0, 90);
                        arc(line, x + r, y + h - r, r, 90, 180);
                        arc(line, x + r, y + r, r, 180, 270);
                        line.add(line.get(0));
                        line.add(line.get(1));
                    } else {
                        throw new IllegalStateException(this + ": " + cmd);
                    }
                }
            }
        }
        end(out, line);
        strokes = out;
    }

    private static float num(String s) {
        return Float.parseFloat(s);
    }

    private static void arc(List<Float> line, float cx, float cy, float r, float from, float to) {
        int n = Math.max(4, Math.round(Math.abs(to - from) / 15));
        for (int k = 0; k <= n; k++) {
            double a = Math.toRadians(from + (to - from) * k / n);
            line.add(cx + r * (float) Math.cos(a));
            line.add(cy + r * (float) Math.sin(a));
        }
    }

    private static void end(List<float[]> out, List<Float> line) {
        if (line.isEmpty()) return;
        float[] s = new float[line.size()];
        for (int k = 0; k < s.length; k++) s[k] = line.get(k);
        out.add(s);
        line.clear();
    }
}
