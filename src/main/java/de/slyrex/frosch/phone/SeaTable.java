package de.slyrex.frosch.phone;

import de.slyrex.frosch.phone.duel.Duel;
import de.slyrex.frosch.phone.duel.Sea;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.sounds.SoundEvents;

import java.util.List;
import java.util.Random;

/** Sea battle: first the player places the ships, then the sea of the other one is big and the own one is small. */
final class SeaTable extends Table {
    private static final Random RANDOM = new Random();
    /** Size of a place in the small sea. */
    private static final float SMALL = 6.2f;

    private final Sea s;
    /** The ships while they are placed. */
    private String fleet = Sea.random(RANDOM);
    private int held = -1, grab;
    private boolean pulled;
    private float x, y, cell, mx, my;
    /** The last shot that was already heard, and when it came. */
    private int heard;
    private long struck;

    SeaTable(Matches.Match m) {
        super(m);
        s = (Sea) m.duel;
        heard = shot();
    }

    @Override
    float height(float w) {
        return w + 7 + 10 * SMALL;
    }

    private int shot() {
        return s.lastShot < 0 || s.at(s.lastAt, s.lastShot) == Sea.UNKNOWN ? -1 : s.lastAt * 100 + s.lastShot;
    }

    private boolean places() {
        return m.state == Matches.RUNS && Matches.fleet(m) == null;
    }

    @Override
    String hint() {
        return places() ? "Drag your ships, click to turn them" : Matches.fleet(m) != null && s.places() ? "Waiting until " + m.name() + " has placed the ships" : m.mine() ? "Your shot" : null;
    }

    @Override
    void draw(float x1, float y1, float x2, float y2) {
        int me = m.me(), now = shot();
        if (now != heard) {
            heard = now;
            struck = Anim.now();
            boolean hit = now >= 0 && s.at(s.lastAt, s.lastShot) >= Sea.HIT;
            Ui.sound(hit ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.PLAYER_SPLASH, hit ? 1.3f : 1.2f, hit ? 0.35f : 0.3f);
        }
        cell = (x2 - x1) / 10;
        x = x1;
        y = y1;
        if (places()) {
            place(x2);
            return;
        }
        String mine = Matches.fleet(m);
        sea(x1, y1, cell, 1 - me, s.fleet(1 - me));
        float by = y1 + 10 * cell + 7;
        sea(x1, by, SMALL, me, mine != null ? mine : s.fleet(me));
        left(x1 + 10 * SMALL + 7, by, x2, 1 - me);
        if (!m.mine() || s.places()) return;
        for (int i = 0; i < 100; i++) {
            if (s.at(1 - me, i) != Sea.UNKNOWN) continue;
            float a = x1 + i % 10 * cell, b = y1 + i / 10 * cell;
            int at = i;
            if (Ui.over(a, b, a + cell, b + cell)) {
                float cx = a + cell / 2, cy = b + cell / 2, r = cell * (0.42f + 0.04f * (float) Math.sin(Anim.time() * 7));
                Gfx.fill(x1, b, x1 + 10 * cell, b + cell, 0x18FFFFFF);
                Gfx.fill(a, y1, a + cell, y1 + 10 * cell, 0x18FFFFFF);
                Gfx.arc(cx, cy, r, 0.9f, 0, 360, 0xFFFFFFFF);
                for (int k = 0; k < 4; k++) AppIcon.hand(cx + r * 0.6f * (float) Math.sin(k * Math.PI / 2), cy - r * 0.6f * (float) Math.cos(k * Math.PI / 2), k * 90, r * 0.6f, 0.9f, 0xFFFFFFFF);
            }
            Ui.hitSilent(a, b, a + cell, b + cell, () -> Matches.make(m, String.format("s%02d", at)));
        }
    }

    // ---------- the ships of the player ----------

    private void place(float x2) {
        water(x, y, cell);
        for (int i = 0; i < Sea.SHIPS.length; i++) if (i != held || !pulled) ship(fleet, i, x, y, cell, 0);
        if (held >= 0) {
            String tried = tried();
            boolean good = tried != null;
            if (pulled) {
                boolean flat = fleet.charAt(held * 3 + 2) == 'h';
                float back = (grab + 0.5f) * cell, a = mx - (flat ? back : cell / 2), b = my - (flat ? cell / 2 : back);
                if (good) ship(tried, held, x, y, cell, 0x60FFFFFF);
                ship(flat, Sea.SHIPS[held], a, b, cell, good ? 0 : 0x90FF3030);
            }
            if (!Ui.dragging()) {
                if (pulled && good) fleet = tried;
                else if (!pulled) turn();
                held = -1;
                pulled = false;
            }
        }
        Ui.hitDrag(x, y, x + 10 * cell, y + 10 * cell, (px, py) -> {
            mx = px;
            my = py;
            if (Ui.dragged()) {
                pulled |= held >= 0;
                return;
            }
            pulled = false;
            held = -1;
            int at = (int) ((py - y) / cell) * 10 + (int) ((px - x) / cell);
            for (int i = 0; i < Sea.SHIPS.length; i++) {
                int[] all = Sea.ship(fleet, i);
                for (int k = 0; k < all.length; k++) if (all[k] == at) {
                    held = i;
                    grab = k;
                }
            }
        });
        float by = y + 10 * cell + 10, half = (x2 - x) / 2;
        Kit.button(x, by, x + half - 3, by + 20, "Shuffle", Style.OTHER, Style.TEXT, () -> {
            fleet = Sea.random(RANDOM);
            sound(1.4f);
        });
        Kit.button(x + half + 3, by, x2, by + 20, "Ready", Style.TINT, Style.on(Style.TINT), () -> Matches.ships(m, fleet));
        for (int i = 0; i < 5; i++) ship(true, Sea.SHIPS[i], x + new float[]{0, 5.6f, 0, 3.6f, 7.2f}[i] * cell, by + 27 + (i > 1 ? cell : 0), cell * 0.9f, 0);
    }

    /** The fleet with the held ship at the mouse, or null if it does not fit there. */
    private String tried() {
        boolean flat = fleet.charAt(held * 3 + 2) == 'h';
        int cx = (int) Math.floor((mx - x) / cell) - (flat ? grab : 0), cy = (int) Math.floor((my - y) / cell) - (flat ? 0 : grab), n = Sea.SHIPS[held] - 1;
        if (cx < 0 || cy < 0 || cx + (flat ? n : 0) > 9 || cy + (flat ? 0 : n) > 9) return null;
        return with(cy * 10 + cx, flat);
    }

    private String with(int at, boolean flat) {
        String f = fleet.substring(0, held * 3) + String.format("%02d", at) + (flat ? 'h' : 'v') + fleet.substring(held * 3 + 3);
        return Sea.fits(f) ? f : null;
    }

    /** Turns the ship around the place that was clicked, or around another one if there is no room. */
    private void turn() {
        boolean flat = fleet.charAt(held * 3 + 2) == 'h';
        int at = Sea.ship(fleet, held)[grab], n = Sea.SHIPS[held];
        for (int d = 0; d < 2 * n; d++) {
            int k = grab + (d % 2 == 0 ? d / 2 : -(d + 1) / 2);
            if (k < 0 || k >= n) continue;
            int cx = at % 10 - (flat ? 0 : k), cy = at / 10 - (flat ? k : 0);
            if (cx < 0 || cy < 0 || cx + (flat ? 0 : n - 1) > 9 || cy + (flat ? n - 1 : 0) > 9) continue;
            String f = with(cy * 10 + cx, !flat);
            if (f == null) continue;
            fleet = f;
            sound(1.2f);
            return;
        }
        sound(0.6f);
    }

    // ---------- pictures ----------

    private static void water(float x, float y, float c) {
        float w = 10 * c;
        Gfx.round(x - 1.5f, y - 1.5f, x + w + 1.5f, y + w + 1.5f, 3, 0xFF0B3C6C);
        Gfx.fill(x, y, x + w, y + w, 0xFF2F93D8, 0xFF1662A6);
        float t = Anim.time() * 0.5f;
        for (int i = 0; i < 9; i++) {
            float wx = x + w * (0.08f + 0.84f * ((i * 0.37f + 0.02f * (float) Math.sin(t + i)) % 1)), wy = y + w * (0.07f + 0.86f * (i * 0.23f % 1));
            Gfx.arc(wx, wy, c * 0.45f, c * 0.07f, 125, 235, 0x30FFFFFF);
        }
        for (int i = 1; i < 10; i++) {
            Gfx.fill(x + i * c - 0.15f, y, x + i * c + 0.15f, y + w, 0x2EFFFFFF);
            Gfx.fill(x, y + i * c - 0.15f, x + w, y + i * c + 0.15f, 0x2EFFFFFF);
        }
    }

    private void sea(float x, float y, float c, int who, String ships) {
        water(x, y, c);
        if (ships != null) for (int i = 0; i < Sea.SHIPS.length; i++) ship(ships, i, x, y, c, 0);
        for (int i = 0; i < 100; i++) {
            int k = s.at(who, i);
            if (k == Sea.UNKNOWN) continue;
            float cx = x + (i % 10 + 0.5f) * c, cy = y + (i / 10 + 0.5f) * c;
            if (k == Sea.WATER) Gfx.circle(cx, cy, c * 0.13f, 0xC8FFFFFF);
            else {
                Gfx.fill(cx - c / 2, cy - c / 2, cx + c / 2, cy + c / 2, k == Sea.SUNK ? 0xB07A1420 : 0x70FF4A3A);
                GameTile.cross(cx, cy, c * 0.24f, c * 0.14f, k == Sea.SUNK ? 0xFFFF8A80 : 0xFFFFFFFF);
            }
        }
        if (heard / 100 != who || heard < 0) return;
        float cx = x + (heard % 10 + 0.5f) * c, cy = y + (heard % 100 / 10 + 0.5f) * c, t = (Anim.now() - struck) / 6e8f;
        boolean hit = s.at(who, heard % 100) >= Sea.HIT;
        if (t < 1) for (int i = 0; i < 2; i++) {
            float k = Anim.clamp(t * 1.4f - i * 0.3f);
            if (k > 0) Gfx.arc(cx, cy, c * (0.3f + k), c * 0.12f, 0, 360, Gfx.alpha(hit ? 0xFFFFB03A : 0xFFFFFFFF, 1 - k));
        }
        Gfx.outline(cx - c / 2, cy - c / 2, cx + c / 2, cy + c / 2, 1, c * 0.08f, 0xFFFFE04A);
    }

    private static void ship(String fleet, int i, float x, float y, float c, int tint) {
        int at = Sea.ship(fleet, i)[0];
        ship(fleet.charAt(i * 3 + 2) == 'h', Sea.SHIPS[i], x + at % 10 * c, y + at / 10 * c, c, tint);
    }

    private static void ship(boolean flat, int n, float x, float y, float c, int tint) {
        float w = flat ? n * c : c, h = flat ? c : n * c, e = c * 0.12f;
        hull(x + e, y + e, x + w - e, y + h - e, tint == 0 ? 0xFF56616F : tint);
        if (tint != 0 && tint >>> 24 < 0x80) return;
        hull(x + 1.7f * e, y + 1.7f * e, x + w - 1.7f * e, y + h - 1.7f * e, tint == 0 ? 0xFF98A4B2 : tint);
        for (int i = 0; i < n; i++) {
            float cx = x + (flat ? i + 0.5f : 0.5f) * c, cy = y + (flat ? 0.5f : i + 0.5f) * c;
            Gfx.circle(cx, cy, c * 0.17f, 0xFF66717F);
            if (i == 0 || i == n - 1) AppIcon.hand(cx, cy, (flat ? 90 : 180) + (i == 0 ? 180 : 0), c * 0.3f, c * 0.1f, 0xFF4B5561);
        }
    }

    private static void hull(float x1, float y1, float x2, float y2, int color) {
        Gfx.round(x1, y1, x2, y2, Math.min(x2 - x1, y2 - y1) / 2, color);
    }

    /** Next to the small sea: the ships of the other one that still swim. */
    private void left(float a, float y, float b, int who) {
        Gfx.text(true, 5.5f, Gfx.clip(m.name(), b - a, true, 5.5f), a, y, Style.TEXT);
        List<Integer> left = s.left(who);
        Gfx.text(false, 5.2f, left.size() == 1 ? "has 1 ship left" : "has " + left.size() + " ships left", a, y + 7.5f, Style.MUTED);
        float c = Math.min(8, (b - a) / 7), at = y + 18;
        for (int i = 0; i < Sea.SHIPS.length; i++) {
            boolean there = left.remove((Integer) Sea.SHIPS[i]);
            float old = Gfx.fade(there ? 1 : 0.22f);
            ship(true, Sea.SHIPS[i], a, at, c, 0);
            Gfx.unfade(old);
            if (!there) Icon.CLOSE.draw(a + Sea.SHIPS[i] * c + 5, at + c / 2, 6, Style.RED);
            at += c + 0.8f;
        }
    }

    @Override
    void side(int who, float right, float cy) {
        if (m.duel.result() != Duel.OPEN && !s.shows() && !s.honest(m.duel.result()) && who == m.duel.result()) Kit.right(true, 5.5f, "Did not play fair", right, cy - 2.8f, Style.RED);
    }
}
