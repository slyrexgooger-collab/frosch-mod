package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.config.HomeSettings.Tile;

import java.util.ArrayList;
import java.util.List;

/** Ready-made start pages: the parts in their order, each with its columns and rows. The first one is there from the start. */
enum HomeLayout {
    DASHBOARD("Dashboard", "me:3x2 clock:1x1 world:1x1 switches:4x1 buddy:1x1 today:1x1 news:2x1 looks:4x1 timers:1x2 places:1x2 messages:2x2"),
    CLASSIC("Classic", "me:4x2 switches:4x1 looks:4x1"),
    COMPACT("Compact", "me:2x2 clock:1x1 world:1x1 buddy:1x1 today:1x1 switches:4x1"),
    BIG_ME("Big me", "me:2x4 clock:1x1 world:1x1 switches:2x1 buddy:1x1 today:1x1 looks:4x1");

    final String title;
    private final String parts;

    HomeLayout(String title, String parts) {
        this.title = title;
        this.parts = parts;
    }

    List<Tile> tiles() {
        List<Tile> out = new ArrayList<>();
        for (String part : parts.split(" ")) {
            int at = part.indexOf(':');
            out.add(new Tile(part.substring(0, at), part.charAt(at + 1) - '0', part.charAt(at + 3) - '0'));
        }
        return out;
    }
}
