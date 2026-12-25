package de.slyrex.frosch.config;

import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** How the menu looks and moves, see the page "Design". The allowed values are in ui/Design. The accent color is still in FroschConfig. */
public final class ThemeSettings {
    // ---------- Colors ----------
    /** Second accent color, and how the first one runs into it: 0 not at all, 1 to the right, 2 down, 3 to the lower right corner. */
    public int second = 0x5EEAD4;
    public int blend = 0;
    /** Color of the window. Its brightness decides if the design is a dark or a light one. */
    public int base = 0x111917;
    /** Percent: how solid the window is, and how dark the game behind it gets. */
    public int opacity = 96, darkness = 50;
    public boolean blur = true;
    /** Block that shines through the window (one of Theme.BLOCKS), and how strong it is in percent. */
    public int pattern = 0, grain = 25;
    /** Color of the pond and its lily pads; -1 = one that fits to the accent color. */
    public int water = -1, pads = -1;

    // ---------- Shapes ----------
    /** 0 square ... 3 round */
    public int roundness = 3;
    /** 0 none, 1 thin line, 2 light and dark edge like Minecraft's buttons */
    public int edges = 1;
    public boolean shadows = true;
    /** 0 compact, 1 normal, 2 airy */
    public int rows = 1;
    /** 0 small, 1 normal, 2 big, 3 the whole screen */
    public int window = 1;

    // ---------- Text ----------
    /** Minecraft's own letters instead of the smooth ones. */
    public boolean pixelHeadings = false, pixelTexts = false;
    public boolean textShadow = false;
    /** Percent, only for the smooth letters. */
    public int textSize = 100;

    // ---------- Motion ----------
    /** Percent. */
    public int speed = 100;
    /** How one page follows another: 0 slides, 1 fades, 2 grows, 3 at once */
    public int change = 0;
    /** What floats around the window (one of Backdrop.NAMES), and how much of it in percent. */
    public int backdrop = 1, amount = 50;
    /** Spot of light at the mouse, and waves from clicks and in the pond. */
    public boolean spot = true, waves = true;

    // ---------- Navigation ----------
    /** 0 pond, 1 bar at the left side, 2 tabs on top */
    public int navigation = 0;
    /** The animal on the open tab, one of Mascot.NAMES. */
    public int mascot = 0;

    // ---------- Not part of a design ----------
    /** One of Ui.CLICK_NAMES, and percent. */
    public int clickSound = 0, clickVolume = 50;
    /** Notifications: 0 top left, 1 top right, 2 bottom left, 3 bottom right; percent; seconds */
    public int toastCorner = 1, toastSize = 100, toastSeconds = 5;
    public List<Own> own = new ArrayList<>();
    /** Settings the search knows: what is written on the row -> page and the part of the page. */
    public Map<String, String> known = new LinkedHashMap<>();

    /** A design the player saved or got from a friend. */
    public static final class Own {
        public String name = "";
        public JsonObject values = new JsonObject();
    }
}
