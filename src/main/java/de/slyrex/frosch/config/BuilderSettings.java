package de.slyrex.frosch.config;

import java.util.ArrayList;
import java.util.List;

/** What was typed into the builder tools last, and the shopping list. */
public final class BuilderSettings {
    public int tab;

    // ---------- shapes ----------
    public int shape, width = 15, depth = 11, height = 8, thickness = 1;
    /** The layer that is shown, counted from the bottom. */
    public int layer;
    public boolean filled;
    /** The block the shape is built with: its color in the picture, and what goes on the shopping list. */
    public String block = "minecraft:stone_bricks";

    // ---------- gradient and palette ----------
    public String from = "minecraft:blackstone", to = "minecraft:calcite";
    public int steps = 9;
    /** Which kinds of blocks may be used, one bit for each (see BlockTones.Kind). */
    public int kinds = 31;
    public boolean upwards, mixed = true;
    /** The color the palette looks for, and the block it came from last. */
    public int color = 0x5B8C5A;
    public String sample = "minecraft:moss_block";

    // ---------- portals ----------
    /** The numbers belong to a portal in the Nether. */
    public boolean nether;
    public int x = 800, y = 64, z = -320;
    /** The free space inside of the frame. */
    public int portalWidth = 2, portalHeight = 3;

    // ---------- amounts ----------
    public String amount = "5000";
    public int stack = 64;
    public int form, length = 12, breadth = 9, tall = 5;

    // ---------- shopping list ----------
    public List<Want> list = new ArrayList<>();

    /** Something that still has to be collected. */
    public static final class Want {
        public String item = "";
        public int amount = 1;
        public boolean done;
    }
}
