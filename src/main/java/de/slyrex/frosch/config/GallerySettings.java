package de.slyrex.frosch.config;

import java.util.ArrayList;
import java.util.List;

/** The gallery of screenshots. */
public final class GallerySettings {
    /** File names of the pictures with a star. */
    public List<String> favorites = new ArrayList<>();
    /** Size of the pictures on the wall: 0 = small, 1 = normal, 2 = big. */
    public int size = 1;
    /** A new screenshot slides in at a corner for some seconds. Corners 0 and 1 are at the top, 0 and 2 on the left. */
    public boolean popup = true;
    public int corner = 3, seconds = 5;
}
