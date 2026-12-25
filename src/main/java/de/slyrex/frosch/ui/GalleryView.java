package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Gallery;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;

/** One screenshot in the whole window: zoom into it, step to the next one, and everything else that can be done with it. */
public final class GalleryView extends Screen {
    /** Height of the bar at the top and of the strip with the neighbors; width and step of the pictures in the strip. */
    private static final int TOP = 32, STRIP = 46, SMALL = 52, STEP = 56;
    private static final float MAX = 16;
    private static final int SHOW = 4000;

    private final Screen parent;
    /** In the order of the wall. A picture that is deleted leaves it. */
    private final List<Gallery.Shot> list;
    /** The place on the wall the picture grows from. */
    private final float[] from;
    private int at, side;
    private Gallery.Shot before;
    /** The open picture in its full size; null while it is not there. */
    private Gallery.Pic big;
    private float k = 1, vw, vh;
    /** Goals; the picture glides there. Zoom 1 shows all of it, x and y say how far it is moved away from the middle. */
    private float zoom = 1, goX, goY, grabX, grabY;
    /** Size of the picture at zoom 1. */
    private float fitW = 1, fitH = 1;
    private long sureUntil, next, since;
    private boolean playing;

    /** from: the box (x1, y1, x2, y2) of the small picture that was clicked. */
    public GalleryView(Screen parent, List<Gallery.Shot> list, int at, float... from) {
        super(Component.literal("Picture"));
        this.parent = parent;
        this.list = new ArrayList<>(list);
        this.at = at;
        this.from = from;
        Anim.set("galleryOpen", 0);
        Anim.set("galleryStrip", at);
        rest();
    }

    @Override
    public void onClose() {
        if (!list.isEmpty()) Gallery.last = list.get(at);
        if (minecraft != null) minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        super.removed();
        Ui.reset();
        FroschConfig.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        if (minecraft != null && minecraft.level == null) extractPanorama(g, delta);
    }

    // ---------- drawing ----------

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        k = Gfx.menuScale();
        vw = width / k;
        vh = height / k;
        g.pose().pushMatrix();
        g.pose().scale(k, k);
        Gfx.begin(g, k);
        Ui.begin(Ui.mouseX(k), Ui.mouseY(k), Math.round(vw), Math.round(vh));
        float open = Anim.to("galleryOpen", 1, 11);
        Gfx.fill(0, 0, vw, vh, Gfx.alpha(0xFF000000 | Gfx.PANEL, open));

        Gallery.Shot now = list.get(at);
        // while the player runs through the pictures the small ones are enough
        big = Gallery.big(now, Anim.millis() - since > 150);
        picture(now, open);
        float old = Gfx.fade(open);
        bar(now);
        if (list.size() > 1) {
            strip();
            arrow(-1);
            arrow(1);
            // the neighbors are loaded while the player still looks at this one
            if (big != null && big.ready()) for (int i = -1; i <= 1; i += 2) if (at + i >= 0 && at + i < list.size()) Gallery.big(list.get(at + i), true);
        }
        Gfx.unfade(old);
        if (playing && big != null && (big.ready() || big.broken()) && Anim.millis() > next) go(at + 1 < list.size() ? at + 1 : 0);

        Ui.end();
        Gfx.end();
        g.pose().popMatrix();
    }

    /** The biggest version of a picture that is there already; null while there is none. */
    private static Gallery.Pic best(Gallery.Shot s, Gallery.Pic big) {
        if (big != null && big.ready()) return big;
        Gallery.Pic small = Gallery.small(s);
        return small.ready() ? small : null;
    }

    private float bottom() {
        return list.size() > 1 ? vh - STRIP : vh - 10;
    }

    private void picture(Gallery.Shot now, float open) {
        float midX = vw / 2, midY = (TOP + bottom()) / 2, in = Anim.out(Anim.fresh("galleryPicture", now, 0.22f));
        Ui.hitDrag(0, TOP, vw, bottom(), (x, y) -> {
            if (!Ui.dragged()) {
                grabX = x - goX;
                grabY = y - goY;
                return;
            }
            goX = x - grabX;
            goY = y - grabY;
            stay();
            // it sticks to the mouse
            Anim.set("galleryX", goX);
            Anim.set("galleryY", goY);
        });
        Gallery.Pic p = best(now, big);
        Gfx.clip(0, TOP, vw, bottom());
        if (before != null && in < 1) {
            Gallery.Pic old = best(before, Gallery.big(before, false));
            float[] fit = old == null ? null : fit(old);
            if (fit != null) GalleryArt.photo(old, midX - fit[0] / 2 - side * 40 * in, midY - fit[1] / 2, midX + fit[0] / 2 - side * 40 * in, midY + fit[1] / 2, 0, 1, Gfx.alpha(0xFFFFFFFF, 1 - in));
        }
        if (p != null) {
            float[] fit = fit(p);
            fitW = fit[0];
            fitH = fit[1];
            float z = Anim.to("galleryZoom", zoom, 18), x = midX + Anim.to("galleryX", goX, 18) + side * 40 * (1 - in), y = midY + Anim.to("galleryY", goY, 18);
            float x1 = x - fitW * z / 2, y1 = y - fitH * z / 2, x2 = x + fitW * z / 2, y2 = y + fitH * z / 2;
            if (from.length == 4 && open < 1) {
                x1 = Anim.lerp(from[0], x1, open);
                y1 = Anim.lerp(from[1], y1, open);
                x2 = Anim.lerp(from[2], x2, open);
                y2 = Anim.lerp(from[3], y2, open);
            }
            GalleryArt.photo(p, x1, y1, x2, y2, 0, 1, Gfx.alpha(0xFFFFFFFF, in));
        } else if (big != null && big.broken()) {
            Icon.IMAGE.draw(midX, midY - 8, 22, Gfx.DIM);
            Gfx.textCentered("This file cannot be read", midX, midY + 10, Gfx.MUTED);
        } else Ui.spinner(midX, midY, 9);
        Gfx.unclip();
    }

    private float[] fit(Gallery.Pic p) {
        float w = Math.min(vw - 16, (bottom() - TOP) * p.ratio());
        return new float[]{w, w / p.ratio()};
    }

    private void bar(Gallery.Shot now) {
        float x = vw - 26;
        int wide = big == null ? 0 : big.width();
        Ui.iconButton(x, 7, 18, Icon.CLOSE, "Back (Esc)", this::onClose);
        if (now.deleted()) Ui.iconButton(x -= 24, 7, 18, Icon.UNDO, "Put it back into the gallery", this::move);
        else Ui.deleteButton(x -= 24, 7, now, "Delete (Del): it moves to the folder screenshots/deleted", this::move);
        Ui.iconButton(x -= 20, 7, 18, Icon.FOLDER, "Open the folder", () -> Util.getPlatform().openPath(Gallery.openable(now.deleted())));
        Ui.iconButton(x -= 20, 7, 18, Icon.COPY, "Copy the path of the file (C)", () -> copy(now));
        if (!now.deleted()) {
            boolean star = Gallery.favorite(now);
            Ui.iconButton(x -= 20, 7, 18, star ? Icon.STAR_ON : Icon.STAR, star ? Gfx.GOLD : Gfx.MUTED, star ? "No favorite any more (F)" : "Favorite (F)", () -> Gallery.favorite(now, !star));
        }
        if (list.size() > 1) Ui.iconButton(x -= 20, 7, 18, playing ? Icon.PAUSE : Icon.PLAY, playing ? Gfx.ACCENT : Gfx.MUTED, playing ? "Stop (Space)" : "Show one after the other (Space)", this::play);
        Ui.iconButton(x -= 26, 7, 18, Icon.PLUS, "Closer (mouse wheel)", () -> zoom(zoom * 1.5f, vw / 2, (TOP + bottom()) / 2));
        x -= 32;
        // 100 percent = one pixel of the picture is one pixel of the screen
        String percent = wide > 0 ? Math.round(fitW * zoom / Gfx.pixel() / wide * 100) + " %" : "";
        Gfx.smallCentered(percent, x + 16, 12.8f, Gfx.MUTED);
        Ui.tip(x, 7, x + 32, 25, "Double click: real size");
        Ui.hit(x, 7, x + 32, 25, () -> real(vw / 2, (TOP + bottom()) / 2));
        Ui.iconButton(x -= 18, 7, 18, Icon.MINUS, "Further away (mouse wheel)", () -> zoom(zoom / 1.5f, vw / 2, (TOP + bottom()) / 2));

        float room = x - 22;
        Gfx.bold(Gfx.clipBold(GalleryArt.date(now), room), 12, 6, Gfx.TEXT);
        String about = at + 1 + " of " + list.size() + (wide > 0 ? "  ·  " + wide + " x " + big.height() : "") + "  ·  " + GalleryArt.size(now.size()) + "  ·  " + now.name();
        Gfx.small(Gfx.clipSmall(about, room), 12, 18, Gfx.MUTED);
        if (Gfx.smallWidth(about) > room) Ui.tip(12, 4, 12 + room, 28, now.name());
    }

    private void arrow(int dir) {
        if (at + dir < 0 || at + dir >= list.size()) return;
        float x = dir < 0 ? 10 : vw - 36, y = (TOP + bottom()) / 2 - 13;
        float near = Anim.on(Anim.id("galleryArrow", dir), Ui.over(dir < 0 ? 0 : vw - 90, TOP, dir < 0 ? 90 : vw, bottom()));
        float old = Gfx.fade(0.35f + 0.65f * near);
        Gfx.circle(x + 13, y + 13, 14, 0xF0000000 | Gfx.PANEL & 0xFFFFFF);
        Ui.iconButton(x, y, 26, dir < 0 ? Icon.BACK : Icon.NEXT, Gfx.TEXT, dir < 0 ? "Newer (left arrow)" : "Older (right arrow)", () -> go(at + dir));
        Gfx.unfade(old);
    }

    /** The neighbors in small. The strip glides, so that the open picture is always in the middle. */
    private void strip() {
        float y = vh - STRIP + 9, h = SMALL * 9 / 16f, place = Anim.to("galleryStrip", at, 14), n = vw / 2 / STEP + 1;
        for (int i = Math.max(0, (int) (place - n)); i <= Math.min(list.size() - 1, (int) (place + n)); i++) {
            float x = vw / 2 + (i - place) * STEP - SMALL / 2f, on = Math.max(0, 1 - Math.abs(i - place)), a = Anim.on(Anim.id("galleryStrip", i), Ui.over(x, y, x + SMALL, y + h)), e = 2 * on;
            Gallery.Pic p = Gallery.small(list.get(i));
            Gfx.round(x - e, y - e, x + SMALL + e, y + h + e, 4, Gfx.CARD);
            if (p.ready()) GalleryArt.photo(p, x - e, y - e, x + SMALL + e, y + h + e, 4, 1, Gfx.alpha(0xFFFFFFFF, 0.55f + 0.45f * Math.max(on, a)));
            Gfx.outline(x - e, y - e, x + SMALL + e, y + h + e, 4, 0.7f + 0.6f * on, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, Math.max(on, a * 0.6f)));
            int to = i;
            Ui.hit(x, y, x + SMALL, y + h, () -> go(to));
        }
    }

    // ---------- actions ----------

    private void go(int to) {
        if (to < 0 || to >= list.size() || to == at) return;
        before = list.get(at);
        side = to > at ? 1 : -1;
        at = to;
        since = Anim.millis();
        next = since + SHOW;
        rest();
    }

    /** Back to the whole picture, without gliding there. */
    private void rest() {
        zoom = 1;
        goX = goY = 0;
        sureUntil = 0;
        Anim.set("galleryZoom", 1);
        Anim.set("galleryX", 0);
        Anim.set("galleryY", 0);
    }

    /** The point under the mouse stays where it is. */
    private void zoom(float to, float x, float y) {
        to = Math.max(1, Math.min(MAX, to));
        float f = to / zoom, dx = x - vw / 2, dy = y - (TOP + bottom()) / 2;
        goX = dx - (dx - goX) * f;
        goY = dy - (dy - goY) * f;
        zoom = to;
        stay();
    }

    /** One pixel of the picture on one pixel of the screen, or back to the whole picture. */
    private void real(float x, float y) {
        int w = big == null ? 0 : big.width();
        zoom(zoom > 1.01f || w == 0 ? 1 : Math.max(1.5f, w * Gfx.pixel() / fitW), x, y);
    }

    /** The picture cannot be moved further than to its edge. */
    private void stay() {
        float x = Math.max(0, (fitW * zoom - vw) / 2 + 8), y = Math.max(0, (fitH * zoom - bottom() + TOP) / 2);
        goX = zoom <= 1 ? 0 : Math.max(-x, Math.min(x, goX));
        goY = zoom <= 1 ? 0 : Math.max(-y, Math.min(y, goY));
    }

    private void play() {
        playing = !playing;
        next = Anim.millis() + SHOW;
    }

    private static void copy(Gallery.Shot s) {
        Ui.copy(s.file().toAbsolutePath().normalize().toString());
    }

    /** Deletes the picture or puts it back, and shows the next one. */
    private void move() {
        Gallery.move(list.remove(at));
        before = null;
        if (list.isEmpty()) {
            onClose();
            return;
        }
        side = 1;
        at = Math.min(at, list.size() - 1);
        rest();
    }

    // ---------- input ----------

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        float x = (float) event.x() / k, y = (float) event.y() / k;
        boolean free = y > TOP && y < bottom() && x > 40 && x < vw - 40;
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return true;
        if (doubleClick && free) real(x, y);
        else Ui.click(x, y, false);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return Ui.dragTo((float) event.x() / k, (float) event.y() / k);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        Ui.release();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        float x = (float) mx / k, y = (float) my / k;
        if (y >= bottom()) go(at - (int) Math.signum(sy));
        else zoom(zoom * (sy > 0 ? 1.25f : 0.8f), x, y);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            onClose();
            return true;
        }
        Gallery.Shot now = list.get(at);
        float x = vw / 2, y = (TOP + bottom()) / 2;
        switch (event.key()) {
            case InputConstants.KEY_LEFT -> go(at - 1);
            case InputConstants.KEY_RIGHT -> go(at + 1);
            case InputConstants.KEY_HOME -> go(0);
            case InputConstants.KEY_END -> go(list.size() - 1);
            case InputConstants.KEY_UP -> zoom(zoom * 1.5f, x, y);
            case InputConstants.KEY_DOWN -> zoom(zoom / 1.5f, x, y);
            case InputConstants.KEY_SPACE -> play();
            case InputConstants.KEY_C -> copy(now);
            case InputConstants.KEY_F -> {
                if (!now.deleted()) Gallery.favorite(now, !Gallery.favorite(now));
            }
            case InputConstants.KEY_DELETE -> {
                if (now.deleted()) return true;
                if (Anim.millis() < sureUntil) move();
                else {
                    sureUntil = Anim.millis() + 3000;
                    Ui.note("Press again to delete");
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
