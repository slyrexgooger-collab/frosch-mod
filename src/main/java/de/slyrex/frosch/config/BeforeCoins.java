package de.slyrex.frosch.config;

import com.google.gson.JsonObject;

import java.util.LinkedHashMap;
import java.util.Map;

/** What the player had before the design of the coins was switched on, to give it back later. */
public final class BeforeCoins {
    /** True while the design of the coins is on. */
    public boolean saved = false;
    public JsonObject design = new JsonObject();
    public HudSettings.Style hud = new HudSettings.Style();
    public Map<String, HudSettings.Style> parts = new LinkedHashMap<>();
    public String scene = "night", wallpaper = "night";
    public int cover = 0, frame = 0, tint = 0;
}
