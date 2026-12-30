package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.hud.HudPart;
import de.slyrex.frosch.hud.Layouts;
import de.slyrex.frosch.hud.LinePart;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The HUD editor. The real screen is the canvas: every part stands where it is in the game and can be
 * dragged, resized, and picked and aligned together with others. The library of parts, the style and
 * the layouts are in the {@link HudPanel} at the side. Positions in this class are in units of the menu.
 */
public class HudEditorScreen extends Screen {
    /** In units of the GUI: how near something has to be to stick, the space between two parts, the space to the edge, and the grid. */
    private static final int SNAP = 5, GAP = 3, MARGIN = 4, GRID = 10;
    private static final int STEPS = 80;

    /** What the held mouse button does. */
    private enum Act {
        NONE, MOVE, SIZE, BAND, CARRY
    }

    /** A picture in one color, for buttons. */
    interface Sign {
        void draw(float cx, float cy, int color);
    }

    private final Screen parent;
    private final HudPanel panel = new HudPanel(this);
    /** Box of every part (left, top, right, bottom), and the one that is drawn, which glides after it. */
    private final Map<HudPart, float[]> places = new HashMap<>(), drawn = new HashMap<>();
    /** Boxes of the parts that are moved, from when it began. */
    private final Map<HudPart, float[]> starts = new HashMap<>();
    private final Set<HudPart> chosen = new LinkedHashSet<>(), before = new LinkedHashSet<>();
    private Act act = Act.NONE;
    /** False until the mouse went a little way with the button held, so that a click never moves anything. */
    private boolean moved;
    private boolean several, free;
    /** Size of a menu unit in GUI units, and the screen in menu units. */
    private float k = 1, vw, vh;
    private float fromX, fromY, atX, atY, startSize;
    private int corner;
    private HudPart carried, solo;
    /** Guide lines the moved parts stick to, or -1. */
    private float lineX = -1, lineY = -1;
    /** The best place to stick to so far: how far away it is, where that puts the part, and its guide line. */
    private float best, goal, mark;

    private final Deque<String> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    private String stepBefore, layoutBefore = "", lastKind;
    private long lastStep;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Move HUD"));
        this.parent = parent;
    }

    /** Opens it with the settings of a part. */
    public HudEditorScreen(Screen parent, HudPart part) {
        this(parent);
        if (part != null) settings(part);
    }

    @Override
    public void onClose() {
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
        g.fill(0, 0, width, height, 0x50000000);
    }

    // ---------- drawing ----------

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        Typing.listen(this, true);
        k = Gfx.menuScale();
        vw = width / k;
        vh = height / k;
        g.pose().pushMatrix();
        g.pose().scale(k, k);
        Gfx.begin(g, k);
        Ui.begin(Ui.mouseX(k), Ui.mouseY(k), Math.round(vw), Math.round(vh));
        Ui.hitSilent(0, 0, vw, vh, this::startBand);
        if (minecraft != null && minecraft.level == null) ghosts();
        grid();

        boolean busy = act != Act.NONE && moved, onPanel = panel.covers(Ui.mouseX, Ui.mouseY);
        HudPart hovered = null;
        places.clear();
        drawn.clear();
        chosen.removeIf(p -> !p.on() && p != panel.part());
        for (HudPart p : Hud.order()) {
            if (!p.on() && p != panel.part() || carrying() && p == carried) continue;
            float[] r = part(p);
            if (!busy && !onPanel && faint(p) == 1 && Ui.over(r[0] - 2, r[1] - 2, r[2] + 2, r[3] + 2)) hovered = p;
        }
        for (HudPart p : drawn.keySet()) frame(p, p == hovered);
        if (lineX >= 0) Gfx.fill(lineX - 0.5f, 0, lineX + 0.5f, vh, Gfx.alpha(Gfx.ACCENT, 0.8f));
        if (lineY >= 0) Gfx.fill(0, lineY - 0.5f, vw, lineY + 0.5f, Gfx.alpha(Gfx.ACCENT, 0.8f));
        if (act == Act.BAND && moved) {
            float x1 = Math.min(fromX, atX), y1 = Math.min(fromY, atY), x2 = Math.max(fromX, atX), y2 = Math.max(fromY, atY);
            Boxes.fill(x1, y1, x2, y2, 2, Gfx.alpha(Gfx.ACCENT, 0.14f));
            Boxes.line(x1, y1, x2, y2, 2, Gfx.hair(), Gfx.ACCENT);
        }
        if (hovered != null && !chosen.contains(hovered)) tag(hovered, drawn.get(hovered));
        if (!busy || act == Act.SIZE) handles();
        if (!busy) tools();
        else if (act == Act.SIZE) for (HudPart p : starts.keySet()) tag(p, drawn.get(p));

        panel.draw(Math.round(vw), Math.round(vh), carrying() || busy && panelInTheWay());
        if (carrying()) {
            float[] e = carried.extent(true);
            float size = carried.size() / k;
            carried.showAt(atX, atY, size, true);
            Boxes.line(atX - 2, atY - 2, atX + e[0] * size + 2, atY + e[1] * size + 2, 4, Gfx.hair(), Gfx.ACCENT);
        }
        Ui.end();
        Gfx.end();
        g.pose().popMatrix();
    }

    private boolean carrying() {
        return act == Act.CARRY && moved;
    }

    /** Outside of a world there is no hotbar and no crosshair, but parts are placed next to them. */
    private void ghosts() {
        float cx = vw / 2, half = 91 / k;
        Boxes.line(cx - half, vh - 22 / k, cx + half, vh, 1, Gfx.hair(), 0x50FFFFFF);
        Gfx.fill(cx - 4.5f, vh / 2 - 0.5f, cx + 4.5f, vh / 2 + 0.5f, 0x80FFFFFF);
        Gfx.fill(cx - 0.5f, vh / 2 - 4.5f, cx + 0.5f, vh / 2 + 4.5f, 0x80FFFFFF);
    }

    private void grid() {
        boolean on = FroschConfig.get().hud.grid;
        float a = Anim.on(Anim.id("hudGrid"), on || act != Act.NONE && moved && act != Act.BAND), step = on ? GRID / k : vw / 8, down = on ? step : vh / 8;
        if (a < 0.02f) return;
        for (int i = 1; i * step < vw; i++) Gfx.fill(i * step, 0, i * step + Gfx.hair(), vh, Gfx.alpha(!on || i % 5 == 0 ? 0x18FFFFFF : 0x0CFFFFFF, a));
        for (int i = 1; i * down < vh; i++) Gfx.fill(0, i * down, vw, i * down + Gfx.hair(), Gfx.alpha(!on || i % 5 == 0 ? 0x18FFFFFF : 0x0CFFFFFF, a));
    }

    /** 1 for a part that can be used, less for one that is only a shadow while another one is edited alone. */
    private float faint(HudPart p) {
        return solo != null && solo != p ? 0.1f : 1;
    }

    /** Draws a part and returns the box it is drawn in. */
    private float[] part(HudPart p) {
        float[] at = p.place(width, height, true);
        boolean held = starts.containsKey(p) && moved;
        long id = Anim.id("hudPart" + p.id);
        float size = glide(id, p.size() / k, held), x = glide(id + 1, at[0] / k, held), y = glide(id + 2, at[1] / k, held), grown = size / p.size();
        places.put(p, new float[]{at[0] / k, at[1] / k, (at[0] + at[2]) / k, (at[1] + at[3]) / k});
        float[] r = {x, y, x + at[2] * grown, y + at[3] * grown};
        drawn.put(p, r);
        float old = Gfx.fade(Anim.to(id + 3, faint(p) * (p.on() ? 1 : 0.4f), 14));
        p.showAt(x, y, size, true);
        Gfx.unfade(old);
        if (faint(p) < 1) return r;
        Ui.hitSilent(r[0] - 2, r[1] - 2, r[2] + 2, r[3] + 2, () -> press(p));
        Ui.hitRight(r[0] - 2, r[1] - 2, r[2] + 2, r[3] + 2, () -> settings(p));
        return r;
    }

    /** What was changed by a button or by undo glides to its new place, what is held follows the mouse at once. */
    private static float glide(long id, float to, boolean held) {
        if (!held) return Anim.to(id, to, 22);
        Anim.set(id, to);
        return to;
    }

    private void frame(HudPart p, boolean hover) {
        if (faint(p) < 1) return;
        float[] r = drawn.get(p);
        boolean picked = chosen.contains(p);
        float a = Anim.on(Anim.id("hudFrame" + p.id), hover || picked);
        Boxes.line(r[0] - 2, r[1] - 2, r[2] + 2, r[3] + 2, 4, Gfx.hair() * (picked ? 2 : 1), Gfx.lerpColor(0x26FFFFFF, picked ? Gfx.ACCENT : 0xB0FFFFFF, a));
        if (a > 0.02f && locked(p)) {
            Gfx.circle(r[2] + 1, r[1] - 1, 5, Gfx.alpha(Gfx.PANEL, a));
            Icon.LOCK.draw(r[2] + 1, r[1] - 1, 7, Gfx.alpha(Gfx.TEXT, a));
        }
    }

    /** Name and size at a part. */
    private void tag(HudPart p, float[] r) {
        String text = p.title + "  " + Math.round(p.size() * 100) + " %";
        float w = Gfx.smallBoldWidth(text) + 12, x = Math.max(2, Math.min(vw - w - 2, r[0] - 2)), y = r[1] < 19 ? r[3] + 5 : r[1] - 18;
        Gfx.pill(x, y, x + w, y + 13, Gfx.PANEL);
        Gfx.outline(x, y, x + w, y + 13, 6.5f, Gfx.STROKE);
        Gfx.smallBold(text, x + 6, y + 3.5f, Gfx.TEXT);
    }

    /** Corners of a single part to drag it bigger or smaller. */
    private void handles() {
        if (chosen.size() != 1) return;
        HudPart p = chosen.iterator().next();
        float[] r = drawn.get(p);
        if (r == null || locked(p) || faint(p) < 1) return;
        for (int i = 0; i < 4; i++) {
            int n = i;
            float x = i % 2 == 0 ? r[0] - 2 : r[2] + 2, y = i < 2 ? r[1] - 2 : r[3] + 2;
            boolean hot = act == Act.SIZE ? corner == i : Ui.over(x - 5, y - 5, x + 5, y + 5);
            float s = Anim.spring(Anim.id("hudCorner", i), hot ? 3.4f : 2.4f, 500, 24);
            Gfx.round(x - s, y - s, x + s, y + s, 1.2f, hot ? Gfx.ACCENT : 0xFFFFFFFF);
            Ui.hitSilent(x - 5, y - 5, x + 5, y + 5, () -> {
                act = Act.SIZE;
                corner = n;
                startSize = p.size();
                begin(List.of(p));
            });
        }
    }

    /** Name and the most important buttons right at what is picked. */
    private void tools() {
        float[] b = around(chosen.stream().map(drawn::get).toList());
        if (b == null) return;
        boolean one = chosen.size() == 1;
        HudPart p = chosen.iterator().next();
        String name = one ? p.title : chosen.size() + " parts", size = one ? Math.round(p.size() * 100) + " %" : "";
        float s = 16, lw = Gfx.smallBoldWidth(name) + (one ? Gfx.smallWidth(size) + 5 : 0), w = lw + 14 + (one ? 4 : 10) * s, h = 18;
        float x = Math.max(4, Math.min(vw - w - 4, (b[0] + b[2] - w) / 2)), y = b[1] - h - 7 < 4 ? Math.min(vh - h - 4, b[3] + 7) : b[1] - h - 7;
        Ui.panel(x, y, x + w, y + h, 6);
        Ui.hitSilent(x, y, x + w, y + h, () -> {
        });
        Gfx.smallBold(name, x + 7, y + 6, Gfx.TEXT);
        if (one) Gfx.small(size, x + 12 + Gfx.smallBoldWidth(name), y + 6, Gfx.MUTED);
        x += lw + 11;
        y += 1;
        if (one) {
            button(x, y, s, true, panel.part() == p, "Settings and style (right click)", (cx, cy, c) -> Icon.SLIDERS.draw(cx, cy, 9.5f, c), () -> settings(p));
            x += s;
        } else {
            String[] hints = {"To the left edge", "To the middle", "To the right edge", "To the upper edge", "To the middle", "To the lower edge", "Same space between them", "Same space between them"};
            for (int i = 0; i < 8; i++, x += s) {
                int kind = i;
                button(x, y, s, true, false, hints[i] + (i == 4 || i == 7 ? ", up and down" : ""), (cx, cy, c) -> sign(kind, cx, cy, c), () -> align(kind));
            }
        }
        boolean locked = chosen.stream().allMatch(this::locked);
        button(x, y, s, true, locked, locked ? "Unlock" : "Lock it in its place", (cx, cy, c) -> (locked ? Icon.LOCK : Icon.UNLOCK).draw(cx, cy, 9.5f, c), () -> List.copyOf(chosen).forEach(o -> lock(o, !locked)));
        x += s;
        if (one) {
            button(x, y, s, true, solo == p, "Hide the others while you edit", (cx, cy, c) -> Icon.EYE.draw(cx, cy, 9.5f, c), () -> solo(solo == p ? null : p));
            x += s;
        }
        button(x, y, s, true, false, "Take it off the screen (Del)", (cx, cy, c) -> Icon.CLOSE.draw(cx, cy, 9, c), this::remove);
    }

    /** A round button. lit = its setting is on. */
    static void button(float x, float y, float size, boolean enabled, boolean lit, String hint, Sign sign, Runnable action) {
        float a = Anim.on(Anim.id("hudButton" + hint), enabled && Ui.over(x, y, x + size, y + size));
        if (a > 0.01f) Gfx.circle(x + size / 2, y + size / 2, size / 2, Gfx.alpha(0x26FFFFFF, a));
        sign.draw(x + size / 2, y + size / 2, enabled ? Gfx.lerpColor(lit ? Gfx.ACCENT : Gfx.MUTED, lit ? Gfx.ACCENT : Gfx.TEXT, a) : Gfx.alpha(Gfx.DIM, 0.45f));
        Ui.tip(x, y, x + size, y + size, hint);
        if (enabled) Ui.hit(x, y, x + size, y + size, action);
    }

    /** Picture for a button that aligns: a line with two bars at it, or three bars with the same space. The last four stand on their side. */
    private static void sign(int kind, float cx, float cy, int color) {
        boolean turned = kind >= 3 && kind < 6 || kind == 7;
        cx = Gfx.snap(cx);
        cy = Gfx.snap(cy);
        if (kind >= 6) {
            bar(cx, cy, turned, -4, -4, -2.5f, 4, color);
            bar(cx, cy, turned, -0.75f, -2.5f, 0.75f, 2.5f, color);
            bar(cx, cy, turned, 2.5f, -4, 4, 4, color);
            return;
        }
        float line = new float[]{-4, -0.5f, 3}[kind % 3], from = new float[]{-2.5f, -3.5f, -3.5f}[kind % 3], shorter = new float[]{-2.5f, -2, -1.5f}[kind % 3];
        bar(cx, cy, turned, line, -4.5f, line + 1, 4.5f, color);
        bar(cx, cy, turned, from, -3, from + (kind % 3 == 1 ? 7 : 6), -1, color);
        bar(cx, cy, turned, shorter, 1, shorter + 4, 3, color);
    }

    private static void bar(float cx, float cy, boolean turned, float x1, float y1, float x2, float y2, int color) {
        if (turned) Gfx.fill(cx + y1, cy + x1, cx + y2, cy + x2, color);
        else Gfx.fill(cx + x1, cy + y1, cx + x2, cy + y2, color);
    }

    // ---------- parts ----------

    /** Shows the settings of a part. */
    void settings(HudPart p) {
        choose(p);
        panel.open(p);
    }

    private void choose(HudPart p) {
        chosen.clear();
        chosen.add(p);
    }

    /** Puts a part on the screen or takes it away. A new one gets a place where nothing else is. */
    void show(HudPart p, boolean on) {
        p.set(on);
        if (!on) {
            chosen.remove(p);
            if (solo == p) solo = null;
            return;
        }
        choose(p);
        if (p.moved()) return;
        float[] at = p.place(width, height, true);
        // lines fill up a column at the left edge
        if (p instanceof LinePart) at[0] = at[1] = 5;
        for (int i = 0; i < 60; i++) {
            float[] other = null;
            for (HudPart o : Hud.PARTS) if (o != p && o.on() && other == null && Hud.meet(at, o.place(width, height, true))) other = o.place(width, height, true);
            if (other == null) break;
            at[1] = other[1] + other[3] + GAP;
            if (at[1] + at[3] < height * 0.7f || at[1] + at[3] < height - 30 && !(p instanceof LinePart)) continue;
            at[1] = 5;
            at[0] = Math.max(0, Math.min(width - at[2], at[0] < width / 2f ? other[0] + other[2] + GAP : other[0] - at[2] - GAP));
        }
        p.moveTo(at[0], at[1], width, height, true);
    }

    private void remove() {
        for (HudPart p : List.copyOf(chosen)) if (!locked(p)) show(p, false);
    }

    boolean locked(HudPart p) {
        return FroschConfig.get().hud.locked.contains(p.id);
    }

    void lock(HudPart p, boolean on) {
        List<String> locked = FroschConfig.get().hud.locked;
        locked.remove(p.id);
        if (on) locked.add(p.id);
    }

    HudPart solo() {
        return solo;
    }

    void solo(HudPart p) {
        solo = p;
    }

    /** Resizes a part. It stays at the edge or in the middle, wherever it is. */
    void resize(HudPart p, float size) {
        float[] at = p.place(width, height, true);
        p.resize(size);
        float[] now = p.place(width, height, true);
        float ax = HudPart.edge(at[0] + at[2] / 2, width), ay = HudPart.edge(at[1] + at[3] / 2, height);
        moveTo(p, at[0] + (at[2] - now[2]) * ax, at[1] + (at[3] - now[3]) * ay);
    }

    /** Moves a part to a place in GUI units, but never out of the screen. */
    private void moveTo(HudPart p, float x, float y) {
        float[] at = p.place(width, height, true);
        p.moveTo(Math.max(0, Math.min(width - at[2], x)), Math.max(0, Math.min(height - at[3], y)), width, height, true);
    }

    /** The box around some boxes, or null when there are none. */
    private static float[] around(Collection<float[]> boxes) {
        float[] out = null;
        for (float[] b : boxes) {
            if (b == null) continue;
            if (out == null) out = b.clone();
            out[0] = Math.min(out[0], b[0]);
            out[1] = Math.min(out[1], b[1]);
            out[2] = Math.max(out[2], b[2]);
            out[3] = Math.max(out[3], b[3]);
        }
        return out;
    }

    /** 0 to 2: left, middle, right; 3 to 5: top, middle, bottom; 6 and 7: the same space between all of them. */
    private void align(int kind) {
        List<HudPart> parts = new ArrayList<>(chosen);
        parts.removeIf(p -> !places.containsKey(p));
        float[] all = around(parts.stream().map(places::get).toList());
        if (all == null) return;
        int lo = kind < 3 || kind == 6 ? 0 : 1, hi = lo + 2;
        float used = 0, at = all[lo];
        for (HudPart p : parts) used += places.get(p)[hi] - places.get(p)[lo];
        float space = parts.size() < 2 ? 0 : (all[hi] - all[lo] - used) / (parts.size() - 1);
        if (kind >= 6) parts.sort(Comparator.comparingDouble(p -> places.get(p)[lo]));
        for (HudPart p : parts) {
            float[] b = places.get(p);
            float size = b[hi] - b[lo], to = kind >= 6 ? at : all[lo] + (all[hi] - all[lo] - size) * (kind % 3) / 2f;
            at += size + space;
            if (!locked(p)) moveTo(p, (lo == 0 ? to : b[0]) * k, (lo == 1 ? to : b[1]) * k);
        }
    }

    // ---------- moving with the mouse ----------

    private void begin(Collection<HudPart> parts) {
        starts.clear();
        for (HudPart p : parts) if (!locked(p) && places.containsKey(p)) starts.put(p, places.get(p).clone());
        fromX = atX = Ui.mouseX;
        fromY = atY = Ui.mouseY;
        moved = false;
    }

    private void press(HudPart p) {
        if (several) {
            if (!chosen.remove(p)) chosen.add(p);
            return;
        }
        if (!chosen.contains(p)) choose(p);
        // the settings follow what is picked
        if (panel.part() != null) panel.open(p);
        act = Act.MOVE;
        begin(chosen);
    }

    private void startBand() {
        act = Act.BAND;
        before.clear();
        if (several) before.addAll(chosen);
        begin(List.of());
    }

    /** The mouse went down on a part in the library. */
    void take(HudPart p) {
        act = Act.CARRY;
        carried = p;
        begin(List.of());
    }

    /** True while the panel covers what is moved, or the place it is moved to. */
    private boolean panelInTheWay() {
        if (act == Act.BAND) return false;
        float[] b = around(starts.keySet().stream().map(places::get).toList());
        boolean left = FroschConfig.get().hud.panelLeft;
        return b != null && (left ? b[0] < HudPanel.WIDTH + 14 : b[2] > vw - HudPanel.WIDTH - 14);
    }

    private void drag(float x, float y) {
        if (!moved && Math.hypot(x - fromX, y - fromY) < 3) return;
        moved = true;
        lineX = lineY = -1;
        switch (act) {
            case MOVE -> {
                float[] b = around(starts.values());
                if (b == null) return;
                float w = b[2] - b[0], h = b[3] - b[1], nx = stick(b[0] + x - fromX, w, b[1] + y - fromY, h, true), ny = stick(b[1] + y - fromY, h, nx, w, false);
                starts.forEach((p, s) -> moveTo(p, (s[0] + nx - b[0]) * k, (s[1] + ny - b[1]) * k));
            }
            case SIZE -> starts.forEach((p, s) -> size(p, s, x, y));
            case BAND -> {
                atX = x;
                atY = y;
                chosen.clear();
                chosen.addAll(before);
                float x1 = Math.min(fromX, x), y1 = Math.min(fromY, y), x2 = Math.max(fromX, x), y2 = Math.max(fromY, y);
                places.forEach((p, b) -> {
                    if (b[0] < x2 && b[2] > x1 && b[1] < y2 && b[3] > y1 && faint(p) == 1) chosen.add(p);
                });
            }
            case CARRY -> {
                float[] e = carried.extent(true);
                float w = e[0] * carried.size() / k, h = e[1] * carried.size() / k;
                atX = stick(x - w / 2, w, y - h / 2, h, true);
                atY = stick(y - h / 2, h, atX, w, false);
            }
            default -> {
            }
        }
    }

    /** The corner under the mouse moves, the one across stays where it is. */
    private void size(HudPart p, float[] s, float x, float y) {
        boolean left = corner % 2 == 0, top = corner < 2;
        float stayX = left ? s[2] : s[0], stayY = top ? s[3] : s[1], w = s[2] - s[0], h = s[3] - s[1];
        // how far the mouse is along the diagonal
        float f = ((x - stayX) * (left ? -w : w) + (y - stayY) * (top ? -h : h)) / (w * w + h * h);
        p.resize(Math.round(startSize * f * 20) / 20f);
        float[] now = p.place(width, height, true);
        moveTo(p, stayX * k - (left ? now[2] : 0), stayY * k - (top ? now[3] : 0));
    }

    /**
     * Sticks to the edges and the middle of the screen, to the edges and middles of other parts, and
     * right next to them. wide = sideways; the other two numbers are the place in the other direction.
     */
    private float stick(float v, float size, float other, float otherSize, boolean wide) {
        float screen = wide ? vw : vh;
        v = Math.max(0, Math.min(screen - size, v));
        HudSettings h = FroschConfig.get().hud;
        if (!free && h.grid) return Math.max(0, Math.min(screen - size, Math.round(v * k / GRID) * GRID / k));
        if (free || !h.snap) return v;
        best = SNAP / k;
        goal = v;
        mark = -1;
        int lo = wide ? 0 : 1, hi = lo + 2;
        for (Map.Entry<HudPart, float[]> e : places.entrySet()) {
            if (starts.containsKey(e.getKey()) || e.getKey() == carried || faint(e.getKey()) < 1) continue;
            float from = e.getValue()[lo], to = e.getValue()[hi], near = 12 / k;
            offer(v, from, from);
            offer(v, to - size, to);
            offer(v, (from + to - size) / 2, (from + to) / 2);
            if (e.getValue()[1 - lo] > other + otherSize + near || e.getValue()[3 - lo] < other - near) continue;
            offer(v, to + GAP / k, to);
            offer(v, from - GAP / k - size, from);
        }
        offer(v, 0, -1);
        offer(v, screen - size, -1);
        offer(v, MARGIN / k, -1);
        offer(v, screen - size - MARGIN / k, -1);
        offer(v, (screen - size) / 2, screen / 2);
        if (wide) lineX = mark;
        else lineY = mark;
        return goal;
    }

    private void offer(float v, float to, float line) {
        float d = Math.abs(v - to);
        if (d >= best) return;
        best = d;
        goal = to;
        mark = line;
    }

    // ---------- undo ----------

    /** Everything between the press and the release of a button, or one key, is one step. */
    private void startStep() {
        stepBefore = Layouts.snapshot();
        layoutBefore = FroschConfig.get().hud.layout;
    }

    /** Several steps of the same kind right after each other become one, e.g. turning the mouse wheel. */
    private void endStep(String kind) {
        if (stepBefore == null) return;
        if (!Layouts.snapshot().equals(stepBefore)) {
            if (kind == null || !kind.equals(lastKind) || Anim.millis() - lastStep > 900) undo.addLast(stepBefore);
            if (undo.size() > STEPS) undo.removeFirst();
            redo.clear();
            lastKind = kind;
            lastStep = Anim.millis();
            HudSettings h = FroschConfig.get().hud;
            if (h.layout.equals(layoutBefore)) h.layout = "";
            FroschConfig.save();
        }
        stepBefore = null;
    }

    boolean canUndo() {
        return !undo.isEmpty();
    }

    boolean canRedo() {
        return !redo.isEmpty();
    }

    void undo() {
        step(undo, redo);
    }

    void redo() {
        step(redo, undo);
    }

    private void step(Deque<String> from, Deque<String> to) {
        if (from.isEmpty()) return;
        to.addLast(Layouts.snapshot());
        Layouts.restore(from.removeLast());
        // this is not a step of its own
        stepBefore = lastKind = null;
    }

    // ---------- input ----------

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        startStep();
        several = event.hasShiftDown() || event.hasControlDown();
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) Ui.click((float) event.x() / k, (float) event.y() / k, false);
        else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) Ui.click((float) event.x() / k, (float) event.y() / k, true);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        float x = (float) event.x() / k, y = (float) event.y() / k;
        if (Ui.dragTo(x, y)) return true;
        free = event.hasAltDown();
        if (act != Act.NONE) drag(x, y);
        return act != Act.NONE;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        Ui.release();
        if (act == Act.CARRY && carried != null) {
            if (moved) {
                carried.set(true);
                moveTo(carried, atX * k, atY * k);
                choose(carried);
            } else show(carried, !carried.on());
        } else if (act == Act.BAND && !moved && !several) {
            chosen.clear();
            panel.back();
        }
        letGo();
        endStep(null);
        return true;
    }

    private void letGo() {
        act = Act.NONE;
        carried = null;
        moved = false;
        starts.clear();
        lineX = lineY = -1;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        float x = (float) mx / k, y = (float) my / k;
        if (panel.covers(x, y)) return Ui.wheel(x, y, sy);
        if (act != Act.NONE) return false;
        HudPart under = null;
        for (HudPart p : Hud.order()) {
            float[] b = places.get(p);
            if (b != null && x >= b[0] - 2 && x < b[2] + 2 && y >= b[1] - 2 && y < b[3] + 2 && faint(p) == 1) under = p;
        }
        if (under == null) return false;
        startStep();
        for (HudPart p : chosen.contains(under) ? List.copyOf(chosen) : List.of(under)) if (!locked(p)) resize(p, Math.round((p.size() + (sy > 0 ? 0.05f : -0.05f)) * 20) / 20f);
        endStep("wheel");
        return true;
    }

    /** While a text field is in use, the game and other mods must not take the keys for themselves. */
    @Override
    public GuiEventListener getFocused() {
        return Typing.focus(super.getFocused());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            if (Ui.popupOpen()) Ui.closePopup();
            else if (Ui.focus() != null) Ui.focus(null);
            else if (act != Act.NONE) letGo();
            else if (panel.back()) return true;
            else if (!chosen.isEmpty()) chosen.clear();
            else onClose();
            return true;
        }
        if (Ui.popupKey(event)) return true;
        TextField focus = Ui.focus();
        if (focus != null) return focus.key(event);
        if (event.hasControlDownWithQuirk()) return shortcut(event);
        int key = event.key(), far = event.hasShiftDown() || FroschConfig.get().hud.grid ? GRID : 1;
        switch (key) {
            case InputConstants.KEY_LEFT -> nudge(-far, 0);
            case InputConstants.KEY_RIGHT -> nudge(far, 0);
            case InputConstants.KEY_UP -> nudge(0, -far);
            case InputConstants.KEY_DOWN -> nudge(0, far);
            case InputConstants.KEY_DELETE, InputConstants.KEY_BACKSPACE -> {
                startStep();
                remove();
                endStep(null);
            }
            case InputConstants.KEY_TAB -> panel.hide();
            default -> {
                if (!event.isConfirmation()) return false;
                onClose();
            }
        }
        return true;
    }

    private boolean shortcut(KeyEvent event) {
        // the letter on the key, because Z and Y are swapped on some keyboards
        switch (InputConstants.getKey(event).getDisplayName().getString()) {
            case "Z" -> {
                if (event.hasShiftDown()) redo();
                else undo();
            }
            case "Y" -> redo();
            case "A" -> places.keySet().stream().filter(p -> faint(p) == 1).forEach(chosen::add);
            default -> {
                return false;
            }
        }
        return true;
    }

    private void nudge(int dx, int dy) {
        startStep();
        for (HudPart p : chosen) {
            if (locked(p)) continue;
            float[] at = p.place(width, height, true);
            moveTo(p, at[0] + dx, at[1] + dy);
        }
        endStep("nudge");
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        TextField focus = Ui.focus();
        if (focus != null) return focus.typed(event.codepoint());
        if (!Character.isLetterOrDigit(event.codepoint()) || Ui.popupOpen()) return false;
        panel.search(event.codepoint());
        return true;
    }
}
