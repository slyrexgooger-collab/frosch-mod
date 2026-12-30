package de.slyrex.frosch.phone;

import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.ui.Gfx;

/** The colors of the phone: light or dark, with the color the player picked. */
final class Style {
    static final int BLUE = 0xFF0A84FF, GREEN = 0xFF30D158, RED = 0xFFFF453A, ORANGE = 0xFFFF9F0A, YELLOW = 0xFFFFD60A, PINK = 0xFFFF375F, PURPLE = 0xFFBF5AF2, TEAL = 0xFF40C8E0, GRAY = 0xFF8E8E93,
            INDIGO = 0xFF5E5CE6, BROWN = 0xFFAC8E68;

    static final String[] TINTS = {"Blue", "Green", "Mint", "Orange", "Pink", "Purple", "Gold", "Like the menu"};
    private static final int[] TINT_COLORS = {BLUE, GREEN, 0xFF34D8B4, ORANGE, PINK, PURPLE, 0xFFF2B632};

    static final String[] FRAMES = {"Midnight", "Silver", "Ocean", "Rose", "Mint", "Lilac", "Ruby", "Gold"};
    /** The edge of the phone: its color, the bright side and the dark side. */
    static final int[][] FRAME_COLORS = {{0xFF33363D, 0xFF6A6F7A, 0xFF17191D}, {0xFFC9CDD3, 0xFFF7F8FA, 0xFF8E939C}, {0xFF2F5D8C, 0xFF6FA0D0, 0xFF183450}, {0xFFE3A5AC, 0xFFFBD9DC, 0xFFA8666E},
            {0xFF7CC4A4, 0xFFC4EEDB, 0xFF417C62}, {0xFFA897D6, 0xFFDCD2F7, 0xFF66559A}, {0xFFB3243A, 0xFFEE6478, 0xFF640F1D}, {0xFFD6A73A, 0xFFFFE9A6, 0xFF7E5A12}};

    static final String[] COVERS = {"None", "Frog", "Cat", "Bear", "Bunny", "Creeper", "Coins", "Banana", "Red frog", "Sheep"};
    /** The last covers belong to the secrets. */
    static final int COINS = 6, BANANA = 7, SMOKE = 8, SHEEP = 9;

    static final String[] ICONS = {"Colorful", "Dark", "One color", "Glass"};

    /** Background, boxes, pressed boxes, texts from strong to weak, lines, fields and bars. */
    static int BACK, CARD, PRESSED, TEXT, MUTED, FAINT, LINE, FIELD, BAR, TINT, OTHER;
    static boolean light;

    private Style() {
    }

    static int tint() {
        int i = Phone.settings().tint;
        return i >= 0 && i < TINT_COLORS.length ? TINT_COLORS[i] : 0xFF000000 | de.slyrex.frosch.FroschConfig.get().accent;
    }

    /** Called at the start of every picture. */
    static void apply() {
        PhoneSettings s = Phone.settings();
        light = s.light;
        TINT = tint();
        BACK = light ? 0xFFF2F2F7 : 0xFF000000;
        CARD = light ? 0xFFFFFFFF : 0xFF1C1C1E;
        PRESSED = light ? 0xFFD9D9DE : 0xFF3A3A3C;
        TEXT = light ? 0xFF000000 : 0xFFFFFFFF;
        MUTED = light ? 0xFF7C7C82 : 0xFF98989F;
        FAINT = light ? 0xFFB4B4BA : 0xFF5A5A5F;
        LINE = light ? 0xFFE0E0E4 : 0xFF2E2E31;
        FIELD = light ? 0xFFE3E3E8 : 0xFF1F1F22;
        BAR = light ? 0xF2F9F9FB : 0xF2161618;
        OTHER = light ? 0xFFE4E4E9 : 0xFF2A2A2D;
        // a yellow text on white cannot be read
        if (light && Gfx.luminance(TINT & 0xFFFFFF) > 0.35f) TINT = Gfx.lerpColor(TINT, 0xFF000000, 0.35f);
    }

    /** Black or white, whatever can be read on a color. */
    static int on(int color) {
        return Gfx.luminance(color & 0xFFFFFF) > 0.5f ? 0xFF14140F : 0xFFFFFFFF;
    }
}
