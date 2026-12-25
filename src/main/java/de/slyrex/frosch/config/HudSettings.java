package de.slyrex.frosch.config;

import de.slyrex.frosch.FroschConfig;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** How the HUD looks, when its parts are shown, and saved layouts. */
public final class HudSettings {
    /** What a color can be besides an RGB number. */
    public static final int THEME = -1, RAINBOW = -2;

    /** Small own settings of single parts: part id -> number of the choice. */
    public Map<String, Integer> choices = new LinkedHashMap<>();
    /** The style of all parts that have no own one. */
    public Style style = new Style();
    /** Parts with an own style: part id -> style. */
    public Map<String, Style> styles = new LinkedHashMap<>();
    /** Parts that are not always shown: part id -> rule. */
    public Map<String, When> when = new LinkedHashMap<>();
    /** Exact places of parts that were moved since 4.0: part id -> pin. */
    public Map<String, Pin> pins = new LinkedHashMap<>();
    /** Parts that cannot be moved by accident. */
    public List<String> locked = new ArrayList<>();
    /** All parts from the back to the front; empty = the normal order. The list is never changed, only replaced. */
    public List<String> order = new ArrayList<>();
    public Keys keys = new Keys();

    /** Layouts the player saved, and the name of the one on the screen ("" = something was changed since then). */
    public List<Layout> layouts = new ArrayList<>();
    public String layout = "";

    // ---------- the editor ----------
    public boolean snap = true, grid = false;
    public boolean panelLeft = false;

    /** The box, the colors and the text of a part. */
    public static final class Style {
        /** One of HudPart.BOXES. */
        public int box = 0;
        public int boxColor = THEME;
        /** In percent. */
        public int opacity = 66;
        public int round = 6, padding = 0;
        /** Colors of names, of values, and of the one important thing. */
        public int names = THEME, values = THEME, marks = THEME;
        /** Minecraft's font instead of the one of the menu. */
        public boolean pixelFont = false;
        public boolean shadow = false;
        /** The small pictures in front of lines. */
        public boolean icons = true;

        public Style copy() {
            Style s = new Style();
            s.box = box;
            s.boxColor = boxColor;
            s.opacity = opacity;
            s.round = round;
            s.padding = padding;
            s.names = names;
            s.values = values;
            s.marks = marks;
            s.pixelFont = pixelFont;
            s.shadow = shadow;
            s.icons = icons;
            return s;
        }
    }

    /** When a part is shown. */
    public static final class When {
        /** One of Rules.TIMES. */
        public int time = 0;
        /** Not while the tab list or F3 is open. */
        public boolean noTab = false, noDebug = false;
        /** Only in these dimensions, and only on these servers or worlds; empty = everywhere. */
        public List<String> dimensions = new ArrayList<>(), worlds = new ArrayList<>();
    }

    /**
     * Keeps a part at the edge or in the middle of the screen, whatever size the window has. It
     * only counts as long as x and y are the same as in the Spot of the part.
     */
    public static final class Pin {
        public float x, y;
        /** 0 = left or top edge, 0.5 = middle, 1 = right or bottom edge, plus a distance. */
        public float ax, ay, dx, dy;
    }

    /** The keystrokes; see KeysPart. */
    public static final class Keys {
        public boolean mouse = true;
        /** Sneaking and sprinting. */
        public boolean more = false;
        public int size = 18, gap = 2, round = 5;
        public int pressed = THEME;
        /** One of KeysPart.MOTIONS. */
        public int motion = 0;
        /** Where the clicks per second are: 0 = under the name, 1 = instead of it, 2 = in an own line. */
        public int clicks = 0;
    }

    /** Everything that belongs to a layout. */
    public static final class Layout {
        public String name = "";
        /** What it is good for; only the ready-made ones have that. */
        public transient String about = "";
        public Map<String, FroschConfig.Spot> spots = new LinkedHashMap<>();
        public Map<String, Pin> pins = new LinkedHashMap<>();
        /** Older settings by their name in FroschConfig. */
        public Map<String, Boolean> switches = new LinkedHashMap<>();
        public Map<String, Integer> numbers = new LinkedHashMap<>();
        public Style style = new Style();
        public Map<String, Style> styles = new LinkedHashMap<>();
        public Map<String, When> when = new LinkedHashMap<>();
        public Map<String, Integer> choices = new LinkedHashMap<>();
        public List<String> order = new ArrayList<>(), locked = new ArrayList<>();
        public Keys keys = new Keys();
    }
}
