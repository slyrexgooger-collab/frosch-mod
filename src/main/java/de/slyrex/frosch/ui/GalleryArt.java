package de.slyrex.frosch.ui;

import de.slyrex.frosch.feature.Gallery;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** What all places that show screenshots have in common: the picture in a box, and how dates and sizes are written. */
public final class GalleryArt {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH), DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private GalleryArt() {
    }

    /** Draws the middle of a picture so that it fills a box with round corners. zoom shows less of it, but bigger. */
    public static void photo(Gallery.Pic p, float x1, float y1, float x2, float y2, float r, float zoom, int color) {
        float w = x2 - x1, h = y2 - y1, box = w / h;
        float du = Math.min(1, box / p.ratio()) / zoom, dv = Math.min(1, p.ratio() / box) / zoom;
        r = Math.min(r * Gfx.theme().round, h / 2);
        // thin stripes where the corners are round, the rest in one piece
        int n = r < 0.5f ? 0 : 6;
        float top = 0, in = n == 0 ? 0 : r;
        Gfx.picture(p.id);
        for (int i = 1; i <= 2 * n + 1; i++) {
            float bottom = i <= n ? r * i / n : n == 0 ? h : h - r * (2 * n + 1 - i) / n, k = r - Math.min(bottom, h - bottom);
            float next = n == 0 || k <= 0 ? 0 : r - (float) Math.sqrt(Math.max(0, r * r - k * k));
            corner(x1, y1, w, h, in, top, du, dv, color);
            corner(x1, y1, w, h, next, bottom, du, dv, color);
            corner(x1, y1, w, h, w - next, bottom, du, dv, color);
            corner(x1, y1, w, h, w - in, top, du, dv, color);
            top = bottom;
            in = next;
        }
        Gfx.picture(null);
    }

    private static void corner(float x1, float y1, float w, float h, float x, float y, float du, float dv, int color) {
        Gfx.corner(x1 + x, y1 + y, (1 - du) / 2 + x / w * du, (1 - dv) / 2 + y / h * dv, color);
    }

    /** An instant photo with a paper edge; without a picture it shows a small landscape. */
    public static void instant(Gallery.Shot shot, float x, float y, float w, float h) {
        Gallery.Pic p = shot == null ? null : Gallery.small(shot);
        Gfx.fill(x - 0.5f, y - 0.5f, x + w + 0.5f, y + h + 0.5f, 0xFF8C8779);
        Gfx.fill(x, y, x + w, y + h, 0xFFF4F1EA);
        float e = w * 0.06f, bottom = y + h - 2.6f * e;
        if (p == null) ScreenArt.landscape(x + e, y + e, x + w - e, bottom);
        else if (p.ready()) photo(p, x + e, y + e, x + w - e, bottom, 0, 1, 0xFFFFFFFF);
        else Gfx.fill(x + e, y + e, x + w - e, bottom, 0xFF2A3330);
    }

    /** "Today", "Monday, 21 December" or "21 December 2025". */
    public static String day(LocalDate d) {
        LocalDate now = LocalDate.now();
        return d.equals(now) ? "Today" : d.equals(now.minusDays(1)) ? "Yesterday" : d.getYear() == now.getYear() ? DAY.format(d) : DATE.format(d);
    }

    static String date(Gallery.Shot s) {
        return DATE.format(s.time()) + ", " + TIME.format(s.time());
    }

    public static String size(long bytes) {
        return bytes < 1024 * 1024 ? Math.max(1, bytes / 1024) + " KB" : String.format(Locale.ENGLISH, "%.1f MB", bytes / 1024f / 1024f);
    }
}
