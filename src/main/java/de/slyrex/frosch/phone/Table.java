package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.phone.duel.Board;
import de.slyrex.frosch.phone.duel.Checkers;
import de.slyrex.frosch.phone.duel.Chess;
import de.slyrex.frosch.phone.duel.FourRow;
import de.slyrex.frosch.phone.duel.Reversi;
import de.slyrex.frosch.phone.duel.Sea;
import de.slyrex.frosch.phone.duel.TicTac;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.sounds.SoundEvents;

/** The board of a game for two on the glass: draws it and takes the moves of the player. */
abstract class Table {
    final Matches.Match m;

    Table(Matches.Match m) {
        this.m = m;
    }

    static Table of(Matches.Match m) {
        return switch (m.duel) {
            case Chess c -> new Squares(m);
            case Checkers c -> new Squares(m);
            case Reversi r -> new Stones(m);
            case FourRow f -> new Four(m);
            case TicTac t -> new Tic(m);
            case Sea s -> new SeaTable(m);
            default -> null;
        };
    }

    /** How high it wants to be when it is this wide. */
    float height(float w) {
        return w;
    }

    abstract void draw(float x1, float y1, float x2, float y2);

    /** What the player should know, or null. */
    String hint() {
        return null;
    }

    /** Small things next to the name of a player: what was taken, or how many stones there are. */
    void side(int who, float right, float cy) {
    }

    /** 0 to 1 while the last move is shown. */
    final float moves(float seconds) {
        return m.moved == 0 || !FroschConfig.get().uiAnimations ? 1 : Anim.clamp((Anim.now() - m.moved) / 1e9f / seconds);
    }

    static void sound(float pitch) {
        Ui.sound(SoundEvents.ITEM_FRAME_ADD_ITEM, pitch, 0.8f);
    }

    /** The squares of a board: light and dark. */
    static int[] wood() {
        return Phone.coinLook() ? new int[]{0xFFF7E2A0, 0xFFC68F2B} : Phone.bananaLook() ? new int[]{0xFFFFF3B0, 0xFFE3B02E} : Phone.sheepLook() ? new int[]{0xFFE2FAFF, 0xFF5CC8DE} : Phone.critterLook() ? new int[]{0xFFE6C4B8, 0xFF7E121E} : new int[]{0xFFE9EFDC, 0xFF75A26C};
    }

    // ---------- chess and checkers ----------

    private static final class Squares extends Table {
        private static final Icon[] PIECES = {null, Icon.CHESS_PAWN, Icon.CHESS_KNIGHT, Icon.CHESS_BISHOP, Icon.CHESS_ROOK, Icon.CHESS_QUEEN, Icon.CHESS_KING};
        private static final int[] WORTH = {0, 1, 3, 3, 5, 9, 0};

        private final Board b;
        private final boolean chess;
        private int picked = -1;
        private float x, y, cell;
        /** The piece in the hand of the player. */
        private boolean held, pulled;
        private float mx, my;
        /** A pawn that waits for its new piece: where it goes, or -1. */
        private int waits = -1;

        Squares(Matches.Match m) {
            super(m);
            b = (Board) m.duel;
            chess = b instanceof Chess;
        }

        private static int from(Board b, int move) {
            return b instanceof Chess ? Chess.from(move) : Checkers.path(move)[0];
        }

        private static int to(Board b, int move) {
            if (b instanceof Chess) return Chess.to(move);
            int[] p = Checkers.path(move);
            return p[p.length - 1];
        }

        /** The middle of a place. The own pieces are always at the bottom. */
        private float px(int place) {
            int f = place & 7;
            return x + ((m.me() == 0 ? f : 7 - f) + 0.5f) * cell;
        }

        private float py(int place) {
            int r = place >> 3;
            return y + ((m.me() == 0 ? 7 - r : r) + 0.5f) * cell;
        }

        private int place(float px, float py) {
            int f = (int) Math.floor((px - x) / cell), r = (int) Math.floor((py - y) / cell);
            if (f < 0 || r < 0 || f > 7 || r > 7) return -1;
            return m.me() == 0 ? (7 - r) * 8 + f : r * 8 + 7 - f;
        }

        @Override
        void draw(float x1, float y1, float x2, float y2) {
            x = x1;
            y = y1;
            cell = (x2 - x1) / 8;
            int[] wood = wood();
            int[] all = m.mine() ? b.moves() : new int[0];
            if (all.length == 0) {
                picked = waits = -1;
                held = false;
            }
            Gfx.round(x1 - 2, y1 - 2, x2 + 2, y2 + 2, 3, Gfx.lerpColor(wood[1], 0xFF000000, 0.35f));
            for (int i = 0; i < 64; i++) {
                float a = px(i) - cell / 2, c = py(i) - cell / 2;
                Gfx.fill(a, c, a + cell, c + cell, ((i & 7) + (i >> 3)) % 2 == 0 ? wood[1] : wood[0]);
            }
            letters(wood);
            // the last move, the picked piece and a king in danger
            if (b.last != -1) {
                mark(from(b, b.last), 0x66FFE04A);
                mark(to(b, b.last), 0x66FFE04A);
            }
            if (picked >= 0) mark(picked, 0x8058C4FF);
            if (b instanceof Chess c && c.check() >= 0) {
                float k = 0.55f + 0.2f * (float) Math.sin(Anim.time() * 5);
                Gfx.glow(px(c.check()), py(c.check()), cell * 0.75f, cell * 0.75f, Gfx.alpha(0xFFFF2A2A, k));
            }
            boolean jump = !chess && all.length > 0 && Checkers.jumps(all[0]);
            // who has to jump should see it
            if (jump && picked < 0) for (int move : all) Gfx.outline(px(from(b, move)) - cell / 2 + 0.6f, py(from(b, move)) - cell / 2 + 0.6f, px(from(b, move)) + cell / 2 - 0.6f, py(from(b, move)) + cell / 2 - 0.6f, 2, 1, Gfx.alpha(Style.ORANGE, 0.6f + 0.3f * (float) Math.sin(Anim.time() * 4)));
            pieces();
            if (picked >= 0) {
                for (int move : all) {
                    if (from(b, move) != picked) continue;
                    float cx = px(to(b, move)), cy = py(to(b, move));
                    if (b.at(to(b, move)) != 0) Gfx.arc(cx, cy, cell * 0.48f, cell * 0.09f, 0, 360, 0x90203040);
                    else Gfx.circle(cx, cy, cell * (Ui.over(cx - cell / 2, cy - cell / 2, cx + cell / 2, cy + cell / 2) ? 0.22f : 0.15f), 0x70203040);
                }
            }
            if (held) hand(all);
            if (all.length > 0 && waits < 0) Ui.hitDrag(x1, y1, x2, y2, (px, py) -> {
                mx = px;
                my = py;
                if (Ui.dragged()) pulled = true;
                else press(place(px, py), all);
            });
            if (waits >= 0) crown(all);
        }

        private void letters(int[] wood) {
            for (int i = 0; i < 8; i++) {
                int f = m.me() == 0 ? i : 7 - i;
                Gfx.text(true, 3.4f, String.valueOf((char) ('a' + f)), x + (i + 1) * cell - 3, y + 8 * cell - 4.6f, i % 2 == 0 ? wood[0] : wood[1]);
                Gfx.text(true, 3.4f, String.valueOf(m.me() == 0 ? 8 - i : i + 1), x + 1, y + i * cell + 1, i % 2 == 0 ? wood[1] : wood[0]);
            }
        }

        private void mark(int place, int color) {
            Gfx.fill(px(place) - cell / 2, py(place) - cell / 2, px(place) + cell / 2, py(place) + cell / 2, color);
        }

        private void pieces() {
            int[] before = m.before;
            int steps = !chess && b.last != -1 ? Checkers.path(b.last).length - 1 : 1;
            float t = before == null ? 1 : moves(0.24f * steps);
            boolean[] goes = new boolean[64];
            int[] from = new int[64];
            java.util.Arrays.fill(from, -1);
            if (t < 1) for (int i = 0; i < 64; i++) {
                if (b.at(i) == 0 || b.at(i) == before[i]) continue;
                // where it came from: the end of the last move, or the rook next to it
                int o = i == to(b, b.last) ? from(b, b.last) : -1;
                if (o < 0) for (int k = 0; k < 64; k++) if (before[k] == b.at(i) && b.at(k) != before[k]) o = k;
                from[i] = o;
                if (o >= 0) goes[o] = true;
            }
            float soft = Anim.inOut(t);
            if (t < 1) for (int i = 0; i < 64; i++) if (before[i] != 0 && b.at(i) != before[i] && !goes[i]) piece(before[i], px(i), py(i), Gfx.alpha(0xFFFFFFFF, 1 - t), 1 - 0.3f * t);
            for (int pass = 0; pass < 2; pass++) for (int i = 0; i < 64; i++) {
                if (b.at(i) == 0 || pass == 0 != from[i] < 0 || held && pulled && i == picked) continue;
                float cx = px(i), cy = py(i);
                if (from[i] >= 0) {
                    if (steps > 1) {
                        int[] path = Checkers.path(b.last);
                        int s = Math.min(steps - 1, (int) (soft * steps));
                        float k = soft * steps - s;
                        cx = Anim.lerp(px(path[s]), px(path[s + 1]), k);
                        cy = Anim.lerp(py(path[s]), py(path[s + 1]), k) - (float) Math.sin(Math.PI * k) * cell * 0.4f;
                    } else {
                        cx = Anim.lerp(px(from[i]), cx, soft);
                        cy = Anim.lerp(py(from[i]), cy, soft);
                    }
                }
                piece(b.at(i), cx, cy, 0xFFFFFFFF, i == picked ? 1.08f : 1);
            }
        }

        private void piece(int p, float cx, float cy, int fade, float k) {
            if (chess) chessPiece(p, cx, cy, cell * 0.98f * k, fade);
            else {
                float old = Gfx.fade((fade >>> 24) / 255f);
                Gfx.shadow(cx - cell * 0.38f, cy - cell * 0.3f, cx + cell * 0.38f, cy + cell * 0.46f, cell * 0.38f, 2, 0x50000000);
                GameTile.stone(cx, cy, cell * 0.38f * k, p > 0 ? 0xFFE0484F : 0xFF34373E);
                if (Math.abs(p) == Checkers.KING) crown(cx, cy, cell * 0.3f, 0xFFFFD24A);
                Gfx.unfade(old);
            }
        }

        private static void crown(float cx, float cy, float r, int c) {
            for (int i = -1; i < 2; i++) Gfx.triangle(cx + i * r * 0.62f - r * 0.4f, cy + r * 0.4f, cx + i * r * 0.62f + r * 0.4f, cy + r * 0.4f, cx + i * r * 0.8f, cy - r * (i == 0 ? 0.8f : 0.62f), c);
            Gfx.fill(cx - r * 0.98f, cy + r * 0.34f, cx + r * 0.98f, cy + r * 0.72f, c);
        }

        private void press(int place, int[] all) {
            pulled = false;
            if (place >= 0 && picked >= 0 && go(place, all)) return;
            boolean mine = false;
            for (int move : all) mine |= from(b, move) == place;
            if (!mine) {
                picked = -1;
                held = false;
                return;
            }
            // a second click puts it back
            picked = picked == place ? -1 : place;
            held = picked >= 0;
        }

        /** Tries to move the picked piece to a place. */
        private boolean go(int place, int[] all) {
            for (int move : all) {
                if (from(b, move) != picked || to(b, move) != place) continue;
                if (chess && Chess.becomes(move) != 0) {
                    waits = place;
                    held = false;
                    return true;
                }
                play(move);
                return true;
            }
            return false;
        }

        private void play(int move) {
            boolean takes = b.at(to(b, move)) != 0 || !chess && Checkers.jumps(move), byHand = pulled;
            picked = waits = -1;
            held = false;
            if (!Matches.make(m, b.name(move))) return;
            // it was already carried there
            if (byHand) m.before = null;
            sound(takes ? 0.8f : 1.2f);
        }

        /** The piece follows the mouse until the button goes up. */
        private void hand(int[] all) {
            if (Ui.dragging()) {
                if (pulled && picked >= 0) {
                    int over = place(mx, my);
                    if (over >= 0) mark(over, 0x40FFFFFF);
                    piece(b.at(picked), mx, my - cell * 0.15f, 0xFFFFFFFF, 1.25f);
                }
                return;
            }
            held = false;
            if (!pulled || picked < 0) return;
            int over = place(mx, my);
            if (over == picked || over < 0 || !go(over, all)) picked = over == picked ? picked : -1;
        }

        /** A pawn has reached the other side. */
        private void crown(int[] all) {
            Gfx.fill(x, y, x + 8 * cell, y + 8 * cell, 0x90000000);
            Ui.hitSilent(x, y, x + 8 * cell, y + 8 * cell, () -> picked = waits = -1);
            float w = cell * 1.35f, left = x + 4 * cell - 2 * w, top = y + 4 * cell - w / 2;
            Gfx.round(left - 4, top - 4, left + 4 * w + 4, top + w + 4, 7, Style.light ? 0xFFF7F7F9 : 0xFF2A2A2D);
            int[] to = {Chess.QUEEN, Chess.ROOK, Chess.BISHOP, Chess.KNIGHT};
            for (int i = 0; i < 4; i++) {
                float a = left + i * w;
                int piece = to[i];
                if (Ui.over(a, top, a + w, top + w)) Gfx.round(a, top, a + w, top + w, 5, Gfx.alpha(Style.TINT, 0.45f));
                chessPiece(m.me() == 0 ? piece : -piece, a + w / 2, top + w / 2, w * 0.9f, 0xFFFFFFFF);
                Ui.hit(a, top, a + w, top + w, () -> {
                    for (int move : all) if (from(b, move) == picked && to(b, move) == waits && Chess.becomes(move) == piece) {
                        play(move);
                        return;
                    }
                });
            }
        }

        @Override
        String hint() {
            if (b instanceof Chess c) return c.check() >= 0 && m.mine() ? "Your king is in check" : null;
            return m.mine() && Checkers.jumps(b.moves()[0]) ? "You have to jump" : null;
        }

        /** What this player has taken from the other one. */
        @Override
        void side(int who, float right, float cy) {
            int[] left = new int[7];
            int sign = who == 0 ? -1 : 1, worth = 0;
            for (int i = 0; i < 64; i++) {
                int p = b.at(i);
                if (p * sign > 0) left[Math.abs(p)]++;
                if (chess) worth += WORTH[Math.abs(p)] * (p * sign > 0 ? -1 : 1);
            }
            if (!chess) {
                int taken = 12 - left[1] - left[2];
                if (taken == 0) return;
                Kit.right(true, 6.5f, "×" + taken, right, cy - 3.3f, Style.TEXT);
                GameTile.stone(right - 16, cy, 4, who == 0 ? 0xFF34373E : 0xFFE0484F);
                return;
            }
            if (worth > 0) {
                Kit.right(false, 5.5f, "+" + worth, right, cy - 2.8f, Style.MUTED);
                right -= Gfx.measure(false, 5.5f, "+" + worth) + 3;
            }
            int[] start = {0, 8, 2, 2, 2, 1};
            for (int k = 1; k <= 5; k++) for (int i = left[k]; i < start[k]; i++) {
                chessPiece(k * sign, right - 4, cy, 9, 0xFFFFFFFF);
                right -= k == 1 ? 3.4f : 4.6f;
            }
        }

        private static void chessPiece(int p, float cx, float cy, float size, int fade) {
            Icon i = PIECES[Math.abs(p)];
            float a = (fade >>> 24) / 255f;
            i.solid(cx, cy, size, Gfx.alpha(p > 0 ? 0xFFFBF8EE : 0xFF454B55, a));
            i.draw(cx, cy, size, Gfx.alpha(p > 0 ? 0xFF2A2C30 : 0xFF0C0E12, a));
        }
    }

    // ---------- reversi ----------

    private static final class Stones extends Table {
        private final Reversi b;

        Stones(Matches.Match m) {
            super(m);
            b = (Reversi) m.duel;
        }

        @Override
        void draw(float x1, float y1, float x2, float y2) {
            float cell = (x2 - x1) / 8, t = m.before == null ? 1 : moves(0.45f);
            Gfx.round(x1 - 2, y1 - 2, x2 + 2, y2 + 2, 3, 0xFF123F2B);
            Gfx.round(x1, y1, x2, y2, 1.5f, 1.5f, 0xFF2E9466, 0xFF237A53);
            for (int i = 1; i < 8; i++) {
                Gfx.fill(x1 + i * cell - 0.2f, y1, x1 + i * cell + 0.2f, y2, 0x60103A28);
                Gfx.fill(x1, y1 + i * cell - 0.2f, x2, y1 + i * cell + 0.2f, 0x60103A28);
            }
            boolean mine = m.mine();
            for (int i = 0; i < 64; i++) {
                float cx = x1 + ((i & 7) + 0.5f) * cell, cy = y1 + (7 - (i >> 3) + 0.5f) * cell;
                int now = b.at(i), was = m.before == null ? now : m.before[i];
                if (now == 0) {
                    if (!mine || b.turns(i, b.turn) == 0) continue;
                    int place = i;
                    boolean over = Ui.over(cx - cell / 2, cy - cell / 2, cx + cell / 2, cy + cell / 2);
                    if (over) stone(cx, cy, cell * 0.4f, b.turn == 0 ? 1 : -1, 0.5f);
                    else Gfx.circle(cx, cy, cell * 0.11f, 0x70FFFFFF);
                    Ui.hitSilent(cx - cell / 2, cy - cell / 2, cx + cell / 2, cy + cell / 2, () -> {
                        if (Matches.make(m, b.name(place))) sound(1.1f);
                    });
                    continue;
                }
                float r = cell * 0.4f;
                if (was == 0 && t < 1) stone(cx, cy, r * (1.5f - 0.5f * Anim.out(Math.min(1, t * 2))), now, Math.min(1, t * 4));
                else if (was != now && t < 1) {
                    // it turns over, the ones that are farther away a little later
                    float far = b.last == Reversi.PASS ? 0 : Math.max(Math.abs((b.last & 7) - (i & 7)), Math.abs((b.last >> 3) - (i >> 3))) / 7f, k = Anim.clamp(t * 1.8f - far * 0.8f);
                    Gfx.push();
                    Gfx.zoom(Math.max(0.05f, Math.abs(1 - 2 * k)), 1, cx, cy);
                    stone(cx, cy - (float) Math.sin(Math.PI * k) * cell * 0.15f, r, k < 0.5f ? was : now, 1);
                    Gfx.pop();
                } else stone(cx, cy, r, now, 1);
                if (i == b.last) Gfx.circle(cx, cy, cell * 0.07f, Style.RED);
            }
        }

        private static void stone(float cx, float cy, float r, int side, float a) {
            float old = Gfx.fade(a);
            Gfx.circle(cx + r * 0.08f, cy + r * 0.16f, r, 0x60082418);
            Gfx.ellipse(cx, cy, r, r, side > 0 ? 0xFF3C414A : 0xFFFFFFFF, side > 0 ? 0xFF15171B : 0xFFD8DAD6);
            Gfx.unfade(old);
        }

        @Override
        void side(int who, float right, float cy) {
            Kit.right(true, 10, String.valueOf(b.count(who)), right, cy - 5, Style.TEXT);
            stone(right - 21, cy, 5, who == 0 ? 1 : -1, 1);
        }
    }

    // ---------- four in a row ----------

    private static final class Four extends Table {
        private final FourRow b;
        private int over = -1;

        Four(Matches.Match m) {
            super(m);
            b = (FourRow) m.duel;
        }

        @Override
        float height(float w) {
            return w * 7.1f / 7;
        }

        private static int color(int side) {
            return side > 0 ? 0xFFFF5148 : 0xFFFFD23A;
        }

        private static void stone(float cx, float cy, float r, int side) {
            int c = color(side);
            Gfx.circle(cx, cy, r, Gfx.lerpColor(c, 0xFF000000, 0.22f));
            Gfx.ellipse(cx, cy - r * 0.04f, r * 0.76f, r * 0.76f, Gfx.lerpColor(c, 0xFFFFFFFF, 0.14f), c);
        }

        @Override
        void draw(float x1, float y1, float x2, float y2) {
            // whole pixels, otherwise there are lines between the holes
            float px = Gfx.pixel(), cell = (float) Math.floor((x2 - x1) / FourRow.COLS / px) * px, x = Gfx.snap((x1 + x2) / 2 - cell * 3.5f), y = Gfx.snap(y2 - cell * FourRow.ROWS), r = cell * 0.44f;
            boolean mine = m.mine();
            int mark = m.me() == 0 ? 1 : -1;
            if (mine && over >= 0 && b.rests(over) >= 0) {
                stone(Anim.to("fourHand", x + (over + 0.5f) * cell, 26), y - cell * 0.55f, r, mark);
                int rest = b.rests(over);
                Gfx.circle(x + (over + 0.5f) * cell, y + (FourRow.ROWS - 0.5f - rest / FourRow.COLS) * cell, r, Gfx.alpha(color(mark), 0.28f));
            }
            Gfx.round(x - 2.5f, y - 2.5f, x + 7 * cell + 2.5f, y2 + 2.5f, 5, 5, 0xFF2456C8, 0xFF193F9B);
            Gfx.fill(x, y, x + 7 * cell, y2, Style.light ? 0xFFDDE6F7 : 0xFF0C1836);
            if (mine && over >= 0 && b.rests(over) >= 0) Gfx.circle(x + (over + 0.5f) * cell, y + (FourRow.ROWS - 0.5f - b.rests(over) / FourRow.COLS) * cell, r, Gfx.alpha(color(mark), 0.3f));
            // the stones are behind the holes
            int top = -1;
            if (b.last >= 0) for (int row = FourRow.ROWS - 1; row >= 0 && top < 0; row--) if (b.at(row * FourRow.COLS + b.last) != 0) top = row * FourRow.COLS + b.last;
            Ui.clip(x, y - cell, x + 7 * cell, y2);
            for (int i = 0; i < 42; i++) {
                if (b.at(i) == 0) continue;
                float cy = y + (FourRow.ROWS - 0.5f - i / FourRow.COLS) * cell;
                if (i == top && m.before != null) cy = fall(y - cell * 0.55f, cy, (FourRow.ROWS - i / FourRow.COLS + 0.5f));
                stone(x + (i % FourRow.COLS + 0.5f) * cell, cy, r, b.at(i));
            }
            Ui.unclip();
            for (int i = 0; i < 42; i++) Icon.HOLE.draw(x + (i % FourRow.COLS + 0.5f) * cell, y + (i / FourRow.COLS + 0.5f) * cell, cell, 0xFF2F68E0);
            int[] row = b.row();
            if (row != null && moves(0.7f) >= 1) {
                float k = 0.5f + 0.5f * (float) Math.sin(Anim.time() * 6);
                for (int i : row) Gfx.arc(x + (i % FourRow.COLS + 0.5f) * cell, y + (FourRow.ROWS - 0.5f - i / FourRow.COLS) * cell, r, cell * 0.1f, 0, 360, Gfx.alpha(0xFFFFFFFF, 0.55f + 0.45f * k));
            }
            over = -1;
            if (mine) for (int c = 0; c < FourRow.COLS; c++) {
                int col = c;
                if (Ui.over(x + c * cell, y1 - 4, x + (c + 1) * cell, y2)) over = c;
                if (b.rests(c) >= 0) Ui.hitSilent(x + c * cell, y1 - 4, x + (c + 1) * cell, y2, () -> {
                    if (Matches.make(m, b.name(col))) sound(0.9f);
                });
            }
        }

        /** A stone falls faster and faster, and jumps up once at the end. */
        private float fall(float from, float to, float cells) {
            float need = 0.13f * (float) Math.sqrt(cells), t = moves(need * 1.7f) * 1.7f;
            if (t < 1) return Anim.lerp(from, to, t * t);
            float k = (t - 1) / 0.7f;
            return to - (to - from) * 0.09f * 4 * k * (1 - k);
        }
    }

    // ---------- tic tac toe ----------

    private static final class Tic extends Table {
        private final TicTac b;

        Tic(Matches.Match m) {
            super(m);
            b = (TicTac) m.duel;
        }

        @Override
        void draw(float x1, float y1, float x2, float y2) {
            float cell = (x2 - x1) / 3, line = 1.3f;
            boolean mine = m.mine();
            Gfx.round(x1 - 2, y1 - 2, x2 + 2, y2 + 2, 8, Style.CARD);
            for (int i = 1; i < 3; i++) {
                Gfx.pill(x1 + i * cell - line, y1 + 5, x1 + i * cell + line, y2 - 5, Style.FAINT);
                Gfx.pill(x1 + 5, y1 + i * cell - line, x2 - 5, y1 + i * cell + line, Style.FAINT);
            }
            for (int i = 0; i < 9; i++) {
                float cx = x1 + (i % 3 + 0.5f) * cell, cy = y1 + (2 - i / 3 + 0.5f) * cell;
                int place = i;
                if (b.at(i) != 0) {
                    sign(b.at(i), cx, cy, cell * 0.27f, i == b.last ? moves(0.35f) : 1, 1);
                    continue;
                }
                if (!mine) continue;
                if (Ui.over(cx - cell / 2, cy - cell / 2, cx + cell / 2, cy + cell / 2)) sign(m.me() == 0 ? 1 : -1, cx, cy, cell * 0.27f, 1, 0.25f);
                Ui.hitSilent(cx - cell / 2, cy - cell / 2, cx + cell / 2, cy + cell / 2, () -> {
                    if (Matches.make(m, b.name(place))) sound(1.3f);
                });
            }
            int[] row = b.row();
            float t = moves(0.7f) * 2 - 1;
            if (row == null || t <= 0) return;
            float ax = x1 + (row[0] % 3 + 0.5f) * cell, ay = y1 + (2.5f - row[0] / 3) * cell, bx = x1 + (row[2] % 3 + 0.5f) * cell, by = y1 + (2.5f - row[2] / 3) * cell, dx = (bx - ax) * 0.16f, dy = (by - ay) * 0.16f;
            Gfx.line(ax - dx, ay - dy, Anim.lerp(ax - dx, bx + dx, t), Anim.lerp(ay - dy, by + dy, t), 3, Style.GREEN);
        }

        private static void sign(int side, float cx, float cy, float r, float t, float a) {
            float w = r * 0.32f;
            if (side > 0) {
                int c = Gfx.alpha(0xFFFF5A52, a);
                float p = Math.min(1, t * 2), q = Math.max(0, t * 2 - 1);
                Gfx.line(cx - r, cy - r, cx - r + 2 * r * p, cy - r + 2 * r * p, w, c);
                if (q > 0) Gfx.line(cx + r, cy - r, cx + r - 2 * r * q, cy - r + 2 * r * q, w, c);
            } else Gfx.arc(cx, cy, r * 1.12f, w, 0, 360 * t, Gfx.alpha(0xFF3D8BFF, a));
        }
    }
}
