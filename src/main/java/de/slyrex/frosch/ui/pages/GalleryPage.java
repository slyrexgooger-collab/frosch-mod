package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.GallerySettings;
import de.slyrex.frosch.feature.Gallery;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.GalleryArt;
import de.slyrex.frosch.ui.GalleryView;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.util.Util;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** The player's screenshots as a wall of small pictures, day by day. Only what can be seen is loaded, so thousands of files are no problem. */
public class GalleryPage extends Page {
    private static final String[] LISTS = {"All", "Favorites", "Deleted"}, SIZES = {"small", "normal", "big"}, CORNERS = {"Top left", "Top right", "Bottom left", "Bottom right"};
    /** About how wide the pictures are in the three sizes. */
    private static final int[] WIDTHS = {104, 156, 212};
    private static final int GAP = 4, HEAD = 18;
    private static int what;

    /** The pictures of one day: from the first to the one before "to". */
    private record Day(String title, int from, int to) {
        /** Height of the day on the wall, with its heading and a little space below. */
        float height(int cols, float step) {
            return HEAD + (to - from + cols - 1) / cols * step + 4;
        }
    }

    private final Scroll wall = new Scroll();
    private List<Gallery.Shot> shown = List.of();
    private List<Day> days = List.of();

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        header(y);
        int top = y + 23;
        List<Gallery.Shot> list = Gallery.list(what);
        if (list != shown) days = days(shown = list);
        if (list.isEmpty()) {
            nothing(top);
            return bottom;
        }
        int size = Math.max(0, Math.min(2, FroschConfig.get().gallery.size)), room = w() - 6;
        int cols = Math.max(2, Math.round((room + GAP) / (float) (WIDTHS[size] + GAP)));
        float tw = (room - (cols - 1) * GAP) / (float) cols, th = Math.round(tw * 9 / 16), step = th + GAP, right = x1 + room;
        int start = wall.begin(x1, top, right, bottom);
        float at = start;
        Day above = null;
        for (Day d : days) {
            float end = at + d.height(cols, step);
            if (Ui.visible(at, end)) {
                if (at < top - 2 && end > top + 24) above = d;
                else heading(d, at, right);
                // only the rows on the screen
                int rows = (d.to - d.from + cols - 1) / cols, first = Math.max(0, (int) ((top - at - HEAD) / step)), last = Math.min(rows, (int) ((bottom - at - HEAD) / step) + 1);
                for (int i = d.from + first * cols; i < Math.min(d.to, d.from + last * cols); i++) {
                    int n = i - d.from;
                    tile(i, x1 + n % cols * (tw + GAP), at + HEAD + n / cols * step, tw, th);
                }
            }
            at = end;
        }
        wall.end(start, Math.round(at));
        // the day stays readable while its pictures scroll by
        if (above != null) {
            float w = Gfx.widthBold(above.title) + 16;
            Gfx.pill(x1 + 4, top + 4, x1 + 4 + w, top + 20, 0xF0000000 | Gfx.PANEL & 0xFFFFFF);
            Gfx.boldCentered(above.title, x1 + 4 + w / 2, top + 8, Gfx.TEXT);
        }
        if (Gallery.last != null) back(cols, step);
        return bottom;
    }

    private void header(int y) {
        int x = x1;
        for (int i = 0; i < LISTS.length; i++) {
            int n = Gallery.list(i).size(), to = i;
            x = Ui.chip(x, y, n == 0 ? LISTS[i] : LISTS[i] + "  " + n, what == i, () -> {
                what = to;
                wall.top();
            });
        }
        GallerySettings c = FroschConfig.get().gallery;
        Ui.iconButton(x2 - 18, y - 1, 18, Icon.FOLDER, "Open the folder", () -> Util.getPlatform().openPath(Gallery.openable(what == Gallery.DELETED)));
        Ui.iconButton(x2 - 38, y - 1, 18, Icon.SLIDERS, "What happens after a screenshot", () -> Ui.popup(new Options(), x2 - 230, y + 20));
        Ui.iconButton(x2 - 58, y - 1, 18, Icon.GRID, "Size of the pictures: " + SIZES[Math.max(0, Math.min(2, c.size))], () -> {
            c.size = (c.size + 1) % 3;
            FroschConfig.save();
        });
    }

    private void nothing(int y) {
        if (!Gallery.loaded()) {
            Ui.spinner((x1 + x2) / 2f, y + 40, 8);
            return;
        }
        String text = switch (what) {
            case Gallery.FAVORITES -> "Put a star on a picture and you find it here";
            case Gallery.DELETED -> "Nothing here. Pictures you delete wait in the folder screenshots/deleted";
            default -> mc().options.keyScreenshot.isUnbound() ? "No pictures yet. The key for screenshots is not set in the controls"
                    : "No pictures yet. Press " + mc().options.keyScreenshot.getTranslatedKeyMessage().getString() + " in the game to take one";
        };
        Ui.empty(x1, y + 4, w(), what == Gallery.FAVORITES ? Icon.STAR : what == Gallery.DELETED ? Icon.TRASH : Icon.CAMERA, text);
    }

    private static List<Day> days(List<Gallery.Shot> list) {
        List<Day> out = new ArrayList<>();
        int from = 0;
        for (int i = 1; i <= list.size(); i++) {
            LocalDate day = list.get(from).time().toLocalDate();
            if (i < list.size() && list.get(i).time().toLocalDate().equals(day)) continue;
            out.add(new Day(GalleryArt.day(day), from, i));
            from = i;
        }
        return out;
    }

    private void heading(Day d, float y, float right) {
        Gfx.bold(d.title, x1 + 1, y + 4, Gfx.TEXT);
        int n = d.to - d.from;
        Gfx.smallRight(n == 1 ? "1 picture" : n + " pictures", right - 1, y + 5, Gfx.DIM);
    }

    private void tile(int i, float x, float y, float w, float h) {
        Gallery.Shot shot = shown.get(i);
        Gallery.Pic p = Gallery.small(shot);
        long id = Anim.id("shot", (int) shot.key());
        boolean over = Ui.over(x, y, x + w, y + h), star = Gallery.favorite(shot);
        float a = Anim.on(id, over), in = Anim.to(id + 1, p.ready() ? 1 : 0, 9);
        if (in < 1) Gfx.round(x, y, x + w, y + h, 6, Gfx.CARD);
        if (p.ready()) GalleryArt.photo(p, x, y, x + w, y + h, 6, 1 + 0.06f * a, Gfx.alpha(0xFFFFFFFF, in));
        else if (p.broken()) Icon.IMAGE.draw(x + w / 2, y + h / 2, 14, Gfx.DIM);
        Gfx.outline(x, y, x + w, y + h, 6, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, a));
        Ui.hit(x, y, x + w, y + h, () -> mc().gui.setScreen(new GalleryView(s, shown, i, x, y, x + w, y + h)));

        float old = Gfx.fade(a), cx = x + w - 11, cy = y + 11;
        String time = GalleryArt.TIME.format(shot.time());
        float tw = Gfx.smallWidth(time) + 10;
        if (a > 0.01f) label(x + 4, y + h - 16, x + 4 + tw, y + h - 4);
        if (a > 0.01f) Gfx.smallCentered(time, x + 4 + tw / 2, y + h - 12.8f, Gfx.TEXT);
        Gfx.unfade(old);
        // the star of a favorite can always be seen
        boolean gone = shot.deleted();
        old = Gfx.fade(star && !gone ? 1 : a);
        if (a > 0.01f || star && !gone) {
            label(cx - 7, cy - 7, cx + 7, cy + 7);
            (gone ? Icon.UNDO : star ? Icon.STAR_ON : Icon.STAR).draw(cx, cy, 9, star && !gone ? Gfx.GOLD : Gfx.TEXT);
        }
        Gfx.unfade(old);
        if (!over) return;
        if (gone) Ui.tip(cx - 9, cy - 9, cx + 9, cy + 9, "Put it back into the gallery");
        Ui.hit(cx - 9, cy - 9, cx + 9, cy + 9, () -> {
            if (gone) Gallery.move(shot);
            else Gallery.favorite(shot, !star);
        });
    }

    /** What lies under signs and texts on a picture. */
    private static void label(float x1, float y1, float x2, float y2) {
        Gfx.pill(x1, y1, x2, y2, 0xE6000000 | Gfx.PANEL & 0xFFFFFF);
    }

    /** After the big view: scrolls to the picture that was open last. */
    private void back(int cols, float step) {
        int i = shown.indexOf(Gallery.last);
        Gallery.last = null;
        float at = 0;
        for (Day d : days) {
            if (i >= d.from && i < d.to) {
                float y = at + HEAD + (i - d.from) / cols * step;
                wall.show(y - HEAD, y + step);
            }
            at += d.height(cols, step);
        }
    }

    /** The small window with the settings of the picture that slides in. */
    private static final class Options implements Ui.Popup {
        @Override
        public int width() {
            return 230;
        }

        @Override
        public int height() {
            return 3 * (Ui.ROW + Ui.GAP) + 12;
        }

        @Override
        public void draw(int x, int y) {
            GallerySettings c = FroschConfig.get().gallery;
            int w = width() - 16;
            x += 8;
            y = Ui.toggle(x, y + 8, w, "Show new pictures", "A new screenshot slides in at a corner for some seconds", c.popup, v -> c.popup = v);
            y = Ui.choice(x, y, w, "Corner", CORNERS, Math.max(0, Math.min(3, c.corner)), v -> c.corner = v);
            Ui.slider(x, y, w, "Stays", c.seconds, 2, 15, 1, " s", v -> c.seconds = v);
        }
    }

    /** The small moving picture on the card of this page. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        List<Gallery.Shot> list = Gallery.list(Gallery.ALL);
        float h = (y2 - y1) * 0.7f, w = h * 1.25f, cx = (x1 + x2) / 2, cy = (y1 + y2) / 2;
        // the newest picture lies in the middle, on top of the two before
        for (int i = 2; i >= 0; i--) {
            int side = i == 0 ? 0 : i == 1 ? -1 : 1;
            Gfx.push();
            Gfx.move(side * w * (0.52f + 0.12f * lift), side == 0 ? -lift : 3);
            Gfx.turn(side * (8 + 5 * lift) + 1.4f * (float) Math.sin(t * 1.4f + i * 2), cx, cy);
            GalleryArt.instant(i < list.size() ? list.get(i) : null, cx - w / 2, cy - h / 2, w, h);
            Gfx.pop();
        }
    }
}
