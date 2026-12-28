package de.slyrex.frosch.phone;

import de.slyrex.frosch.feature.Gallery;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** All screenshots of the player, to look at, to send, or as a wallpaper. */
final class PhotosApp extends App {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);
    private final Scroll list = new Scroll();
    private final Picker picker = new Picker("Add friends in the Friends app first.");
    private Gallery.Shot open;
    private boolean sends, wide;
    private int kind;

    @Override
    boolean back() {
        if (sends) sends = false;
        else if (open != null) {
            open = null;
            wide = false;
        } else return false;
        return true;
    }

    @Override
    boolean wide() {
        return wide && open != null && !sends;
    }

    @Override
    boolean dark() {
        return open != null && !sends || super.dark();
    }

    /** A picture of the gallery that fills a box; what does not fit is cut off. */
    static void photo(Gallery.Pic p, float a, float top, float b, float bottom, float r) {
        if (!p.ready()) return;
        float box = (b - a) / (bottom - top), u = 0, v = 0;
        if (p.ratio() > box) u = (1 - box / p.ratio()) / 2;
        else v = (1 - p.ratio() / box) / 2;
        Pictures.round(p.id, a, top, b, bottom, r, u, v, 1 - u, 1 - v, 0xFFFFFFFF);
    }

    /** All pictures in three columns. Returns the y below them. */
    static float grid(List<Gallery.Shot> all, float a, float y, float b, Consumer<Gallery.Shot> click) {
        float gap = 1.5f, cell = (b - a - 2 * gap) / 3;
        for (int i = 0; i < all.size(); i++) {
            float x = a + i % 3 * (cell + gap), cy = y + i / 3 * (cell + gap);
            if (!Ui.visible(cy, cy + cell)) continue;
            Gallery.Shot s = all.get(i);
            Gfx.round(x, cy, x + cell, cy + cell, 2, Style.OTHER);
            Gallery.Pic p = Gallery.small(s);
            photo(p, x, cy, x + cell, cy + cell, 2);
            if (p.broken()) Icon.IMAGE.draw(x + cell / 2, cy + cell / 2, 12, Style.FAINT);
            if (Ui.over(x, cy, x + cell, cy + cell)) Gfx.round(x, cy, x + cell, cy + cell, 2, 0x30FFFFFF);
            Ui.hit(x, cy, x + cell, cy + cell, () -> click.accept(s));
        }
        return y + (all.size() + 2) / 3 * (cell + gap) + 4;
    }

    @Override
    void draw() {
        List<Gallery.Shot> all = Gallery.list(kind);
        if (open != null && !all.contains(open)) open = null;
        if (sends && open != null) {
            float y = Kit.bar(y1, "Back", () -> sends = false, "Send to");
            picker.draw(x1, y, x2, y2, Chats.targets(), 1, "", who -> {
                sends = false;
                Chats.Chat c = Chats.with(who.getFirst());
                Phone.say("Sending the photo…", "");
                Pictures.pack(open.file(), jpeg -> Chats.write(c, "", jpeg), () -> Phone.say("That did not work", "The photo cannot be read."));
                PhoneScreen.chat(c.id);
            });
            return;
        }
        if (open != null) {
            one(all);
            return;
        }
        float bottom = y2 - 22;
        int start = list.begin(x1, y1, x2, bottom);
        float y = Kit.title(kind == 0 ? "Photos" : "Favorites", start + 3);
        if (all.isEmpty()) y = Kit.empty(Icon.IMAGE, kind == 0 ? "No photos" : "No favorites", kind == 0 ? "Take one with the Camera app or with F2." : "Open a photo and click the star.", y + 14);
        else y = grid(all, x1 + 3, y, x2 - 3, s -> open = s);
        list.end(start, (int) y);
        Kit.tabs(y2, "photos", new Icon[]{Icon.IMAGE, Icon.STAR_ON}, new String[]{"All photos", "Favorites"}, null, kind, i -> {
            kind = i;
            list.top();
        });
    }

    private void one(List<Gallery.Shot> all) {
        float top = y1 - PhoneScreen.BAR, bottom = y2 + PhoneScreen.FOOT;
        Gfx.round(x1, top, x2, bottom, 14, 0xFF000000);
        Gallery.Pic p = Gallery.big(open, true);
        if (!p.ready()) p = Gallery.small(open);
        if (p.ready()) {
            float w = w(), h = w / p.ratio(), most = wide ? bottom - top : y2 - y1 - 46;
            if (h > most) {
                h = most;
                w = h * p.ratio();
            }
            float cy = wide ? (top + bottom) / 2 : (y1 + 16 + y2 - 28) / 2;
            Pictures.round(p.id, cx() - w / 2, cy - h / 2, cx() + w / 2, cy + h / 2, 0, 0, 0, 1, 1, 0xFFFFFFFF);
        }
        int at = all.indexOf(open);
        if (wide) {
            Kit.icon(Icon.EXPAND, x2 - 14, y1 + 4, 11, 0xFFFFFFFF, () -> wide = false);
        } else {
            Kit.icon(Icon.BACK, x1 + 12, y1 + 8, 12, 0xFFFFFFFF, () -> open = null);
            Gfx.centered(false, Kit.SUB, open.time().format(TIME), cx(), y1 + 5, 0xD0FFFFFF);
            Kit.icon(Icon.EXPAND, x2 - 14, y1 + 8, 11, 0xFFFFFFFF, () -> wide = true);
            float y = y2 - 11, gap = w() / 4;
            boolean star = Gallery.favorite(open);
            Gallery.Shot s = open;
            Kit.icon(Icon.SEND, x1 + gap * 0.5f, y, 12, 0xFFFFFFFF, () -> {
                if (!Phone.settings().started) PhoneScreen.app("messages");
                else sends = true;
            });
            Kit.icon(star ? Icon.STAR_ON : Icon.STAR, x1 + gap * 1.5f, y, 12, star ? Style.YELLOW : 0xFFFFFFFF, () -> Gallery.favorite(s, !star));
            Kit.icon(Icon.IMAGE, x1 + gap * 2.5f, y, 12, 0xFFFFFFFF, () -> {
                Phone.settings().wallpaper = Wallpaper.PHOTO + s.name();
                Phone.say("New wallpaper", "Go to the home screen to see it.");
            });
            Ui.tip(x1 + gap * 2, y - 8, x1 + gap * 3, y + 8, "Use as wallpaper");
            Kit.icon(Icon.TRASH, x1 + gap * 3.5f, y, 12, Style.RED, () -> PhoneScreen.sheet("It goes to the trash of the gallery.", Kit.sure("Delete the photo", () -> {
                Gallery.move(s);
                open = null;
            })));
        }
        float cy = (y1 + y2) / 2;
        if (at > 0) Kit.icon(Icon.BACK, x1 + 10, cy, 13, 0xC0FFFFFF, () -> open = all.get(at - 1));
        if (at >= 0 && at < all.size() - 1) Kit.icon(Icon.NEXT, x2 - 10, cy, 13, 0xC0FFFFFF, () -> open = all.get(at + 1));
    }
}
