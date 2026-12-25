package de.slyrex.frosch.config;

import java.util.ArrayList;
import java.util.List;

/** The item search in chests and the inventory. */
public final class SearchSettings {
    public boolean on = true;
    /** Where the field is shown without being called: at chests and boxes, at the own inventory, at everything else with slots. */
    public boolean chests = true, inventory = true, others;
    /** 0 above the slots, 1 below them; and 0 to 2 for the left side, the middle and the right side. */
    public int place, side = 2;
    /** The field only appears after Ctrl + F. */
    public boolean hidden;
    public boolean key = true;
    /** How found items are marked: 0 frame, 1 corners, 2 light. */
    public int style;
    /** Color of the marks, 0 = the color of the menu. */
    public int color;
    /** How dark everything else gets, in percent. */
    public int dark = 70;
    /** Also looks at enchantments and lore, and into boxes and bundles. */
    public boolean details = true, inside = true;
    /** The search stays for the next chest when that is opened soon after. */
    public boolean keep = true;
    /** A double click on an item searches for it: 0 never, 1 while a search is on, 2 always. */
    public int doubleClick = 1;
    /** Saved searches. */
    public List<String> favorites = new ArrayList<>(List.of("diamond, netherite", "#logs", "shulker"));
}
