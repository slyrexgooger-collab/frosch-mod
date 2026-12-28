package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.games.Arcade;

/** The pictures of the games, in the same style as the ones of the apps. */
final class GameTile {
    private GameTile() {
    }

    /** s is half of the size. */
    static void draw(String id, float cx, float cy, float s) {
        for (Arcade a : Arcade.GAMES) {
            if (!a.id.equals(id)) continue;
            int[] c = switch (a) {
                case HOP -> new int[]{0xFF7FD6F2, 0xFF2E8FC4};
                case CATCHER -> new int[]{0xFFB6E36B, 0xFF4E9A36};
                case TADPOLE -> new int[]{0xFF56C2C9, 0xFF1C6C86};
                case ORES -> new int[]{0xFF7A6FF0, 0xFF3B2E9A};
                case CREEPERS -> new int[]{0xFFC9A67C, 0xFF7C5A38};
            };
            AppIcon.back(cx, cy, s, c[0], c[1]);
            float size = s * 1.3f;
            Gfx.item(a.icon(), cx - size / 2, cy - size / 2, size);
            return;
        }
        switch (id) {
            case "chess" -> {
                AppIcon.back(cx, cy, s, 0xFF8FBF7F, 0xFF3F7A4C);
                Icon.CHESS_KNIGHT.solid(cx, cy, s * 1.6f, AppIcon.ink(0xFFF8F5EA));
                Icon.CHESS_KNIGHT.draw(cx, cy, s * 1.6f, 0xFF25302A);
            }
            case "checkers" -> {
                AppIcon.back(cx, cy, s, 0xFFE9C48C, 0xFFA8713D);
                stone(cx + s * 0.22f, cy + s * 0.2f, s * 0.44f, AppIcon.ink(0xFF34373E));
                stone(cx - s * 0.2f, cy - s * 0.18f, s * 0.44f, AppIcon.ink(0xFFE0484F));
            }
            case "four" -> {
                AppIcon.back(cx, cy, s, 0xFF4C8DF6, 0xFF1D4FC0);
                for (int i = 0; i < 9; i++) {
                    int c = i == 2 || i == 4 || i == 6 ? 0xFFFF5A52 : i == 3 || i == 7 || i == 8 ? 0xFFFFD43C : 0xFF163D97;
                    Gfx.circle(cx + s * 0.52f * (i % 3 - 1), cy + s * 0.52f * (i / 3 - 1), s * 0.21f, AppIcon.ink(c));
                }
            }
            case "sea" -> {
                AppIcon.back(cx, cy, s, 0xFF65C7F7, 0xFF1267B5);
                int c = AppIcon.ink(0xFFF4F6F8), dark = AppIcon.ink(0xFF5B6B7C);
                Gfx.fill(cx - s * 0.06f, cy - s * 0.62f, cx + s * 0.02f, cy - s * 0.2f, dark);
                Gfx.round(cx - s * 0.26f, cy - s * 0.3f, cx + s * 0.22f, cy + s * 0.08f, s * 0.05f, c);
                Gfx.strip(cx - s * 0.72f, cy + s * 0.04f, cx + s * 0.72f, cy + s * 0.04f, cy + s * 0.4f, cy + s * 0.4f, dark, dark);
                for (int i = 0; i < 4; i++) Gfx.arc(cx + s * (-0.54f + 0.36f * i), cy + s * 0.36f, s * 0.22f, s * 0.09f, 100, 260, c);
            }
            case "reversi" -> {
                AppIcon.back(cx, cy, s, 0xFF3FB27F, 0xFF17704A);
                for (int i = 0; i < 4; i++) stone(cx + s * 0.33f * (i % 2 * 2 - 1), cy + s * 0.33f * (i / 2 * 2 - 1), s * 0.28f, AppIcon.ink(i == 0 || i == 3 ? 0xFFF6F6F2 : 0xFF24272C));
            }
            case "tictac" -> {
                AppIcon.back(cx, cy, s, 0xFFFFFFFF, 0xFFE3E6EE);
                int line = AppIcon.ink(0xFFB6BCC9);
                for (int i = -1; i < 2; i += 2) {
                    Gfx.fill(cx + s * (0.22f * i - 0.03f), cy - s * 0.66f, cx + s * (0.22f * i + 0.03f), cy + s * 0.66f, line);
                    Gfx.fill(cx - s * 0.66f, cy + s * (0.22f * i - 0.03f), cx + s * 0.66f, cy + s * (0.22f * i + 0.03f), line);
                }
                for (int i = 0; i < 3; i++) cross(cx + s * 0.44f * (i - 1), cy + s * 0.44f * (1 - i), s * 0.12f, s * 0.08f, AppIcon.ink(0xFFFF5A52));
                Gfx.arc(cx - s * 0.44f, cy - s * 0.44f, s * 0.17f, s * 0.08f, 0, 360, AppIcon.ink(0xFF3D8BFF));
                Gfx.arc(cx + s * 0.44f, cy + s * 0.44f, s * 0.17f, s * 0.08f, 0, 360, AppIcon.ink(0xFF3D8BFF));
            }
            default -> {
                AppIcon.back(cx, cy, s, 0xFF8E8E93, 0xFF55555A);
                Icon.HELP.draw(cx, cy, s * 1.2f, AppIcon.ink(0xFFFFFFFF));
            }
        }
    }

    /** A round stone with an edge. */
    static void stone(float cx, float cy, float r, int color) {
        int dark = Gfx.lerpColor(color, 0xFF000000, 0.35f), light = Gfx.lerpColor(color, 0xFFFFFFFF, 0.16f);
        Gfx.circle(cx, cy + r * 0.12f, r, dark);
        Gfx.ellipse(cx, cy, r, r, light, color);
        Gfx.arc(cx, cy, r * 0.72f, r * 0.1f, 0, 360, Gfx.alpha(dark, 0.55f));
    }

    static void cross(float cx, float cy, float r, float width, int color) {
        Gfx.line(cx - r, cy - r, cx + r, cy + r, width, color);
        Gfx.line(cx + r, cy - r, cx - r, cy + r, width, color);
    }
}
