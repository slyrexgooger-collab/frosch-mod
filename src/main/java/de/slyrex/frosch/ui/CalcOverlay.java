package de.slyrex.frosch.ui;

import de.slyrex.frosch.Calc;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.AhPrices;
import de.slyrex.frosch.mixin.ContainerScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * The calculator next to an inventory. Folded it is a small tab on the edge; it can be unfolded and
 * dragged anywhere. It is only drawn on top and never touches an item.
 */
public final class CalcOverlay extends Overlay {
    private static final int KEY_H = 17, HEAD = 20, FOOT = 12;
    private static boolean history;

    /** What the overlay covers right now: the panel (or nothing while it is folded) and the tab. */
    private float[] panel = new float[4], tab = new float[4];

    private CalcOverlay(AbstractContainerScreen<?> screen) {
        super(screen);
    }

    public static boolean wanted(AbstractContainerScreen<?> screen) {
        FroschConfig c = FroschConfig.get();
        return c.calcInventory && (c.calcChests || own(screen));
    }

    public static void attach(AbstractContainerScreen<?> screen) {
        Overlay.attach(new CalcOverlay(screen));
    }

    private static boolean own(net.minecraft.client.gui.screens.Screen screen) {
        return screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen;
    }

    private static boolean in(float[] box, float x, float y) {
        return x >= box[0] && x < box[2] && y >= box[1] && y < box[3];
    }

    @Override
    protected boolean covers(float x, float y) {
        return in(panel, x, y) || in(tab, x, y);
    }

    @Override
    protected void draw() {
        FroschConfig c = FroschConfig.get();
        ContainerScreenAccessor box = (ContainerScreenAccessor) screen;
        float left = box.frosch$left() / scale, top = box.frosch$top() / scale, right = left + box.frosch$width() / scale, bottom = top + box.frosch$height() / scale;
        var player = Minecraft.getInstance().player;
        // Minecraft shows the effects on the right and the recipe book on the left
        boolean effects = screen.showsActiveEffects() && player != null && !player.getActiveEffects().isEmpty();
        boolean book = box.frosch$left() > (screen.width - box.frosch$width()) / 2 + 8;
        boolean onLeft = effects && !book && left > 30;
        float open = Anim.spring(Anim.id("calcOpen"), c.calcOpen ? 1 : 0, 250, 21);

        float ty = bottom - 38, grow = 3 * Anim.on(Anim.id("calcTab"), in(tab, Ui.mouseX, Ui.mouseY));
        tab(onLeft ? left - 20 - grow : right - 3, ty, onLeft ? left + 3 : right + 20 + grow, onLeft, 1 - Anim.clamp(open * 1.6f));

        if (open < 0.02f && !c.calcOpen) {
            panel = new float[4];
            return;
        }
        float room = onLeft ? left - 10 : vw - right - 10;
        int w = Math.round(Math.max(122, Math.min(150, room))), h = HEAD + Calculator.height(KEY_H) + FOOT + 6;
        float x = onLeft ? left - 6 - w : right + 6, y = top;
        if (c.calcX >= 0) {
            x = c.calcX * (vw - w);
            y = c.calcY * (vh - h);
        }
        int px = Math.round(Math.max(3, Math.min(vw - w - 3, x))), py = Math.round(Math.max(3, Math.min(vh - h - 3, y)));
        panel = c.calcOpen ? new float[]{px, py, px + w, py + h} : new float[4];
        // it glides back to the inventory, but follows the mouse at once
        long at = Anim.id("calcAt");
        if (held) {
            Anim.set(at, px);
            Anim.set(at + 1, py);
        }

        float old = Gfx.fade(Anim.clamp(open * 1.8f));
        boolean only = Ui.onlyPicture(!c.calcOpen);
        Gfx.push();
        Gfx.move(Anim.to(at, px, 18) - px, Anim.to(at + 1, py, 18) - py);
        Gfx.zoom(0.25f + 0.75f * open, 0.4f + 0.6f * open, onLeft ? px + w : px, Math.max(py, Math.min(py + h, ty + 13)));
        panel(px, py, w, h, open);
        Gfx.pop();
        Ui.onlyPicture(only);
        Gfx.unfade(old);
    }

    /** The folded calculator. */
    private void tab(float x1, float y, float x2, boolean onLeft, float show) {
        if (show < 0.02f) {
            tab = new float[4];
            return;
        }
        tab = new float[]{x1, y, x2, y + 26};
        float a = Anim.on(Anim.id("calcTab"), in(tab, Ui.mouseX, Ui.mouseY)), old = Gfx.fade(show);
        Gfx.shadow(x1, y + 1, x2, y + 27, 7, 5 + 3 * a, Gfx.alpha(Gfx.lerpColor(0xFF000000, Gfx.ACCENT, a), 0.45f));
        Gfx.round(x1, y, x2, y + 26, 7, Gfx.PANEL);
        Gfx.outline(x1, y, x2, y + 26, 7, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, a));
        Icon.CALC.draw(onLeft ? x1 + 10 : x2 - 10, y + 13, 13, Gfx.lerpColor(Gfx.TEXT, Gfx.ACCENT, a));
        Ui.tip(x1, y, x2, y + 26, "Calculator");
        Ui.hit(x1, y, x2, y + 26, () -> open(true));
        Gfx.unfade(old);
    }

    private static void open(boolean on) {
        FroschConfig.get().calcOpen = on;
        FroschConfig.save();
        if (on) Ui.focus(Calculator.INPUT);
    }

    private void panel(int x, int y, int w, int h, float open) {
        FroschConfig c = FroschConfig.get();
        Ui.panel(x, y, x + w, y + h, 10);
        float grabX = Ui.mouseX - x, grabY = Ui.mouseY - y;
        Ui.hitDrag(x, y, x + w, y + HEAD, (mx, my) -> {
            if (Math.abs(mx - grabX - x) + Math.abs(my - grabY - y) < 2 && c.calcX < 0) return;
            c.calcX = Anim.clamp((mx - grabX) / (vw - w));
            c.calcY = Anim.clamp((my - grabY) / (vh - h));
        });
        Icon.CALC.draw(x + 13, y + 11, 10, Gfx.ACCENT);
        Gfx.bold("Calculator", x + 23, y + 7, Gfx.TEXT);
        int bx = x + w - 19;
        Ui.iconButton(bx, y + 3, 16, Icon.CLOSE, "Fold", () -> open(false));
        Ui.iconButton(bx -= 16, y + 3, 16, history ? Icon.CALC : Icon.CLOCK, history ? "Back to the keys" : "Last calculations", () -> history = !history);
        if (c.calcX >= 0) Ui.iconButton(bx - 16, y + 3, 16, Icon.UNDO, "Back next to the inventory", () -> c.calcX = c.calcY = -1);

        int in = x + 6, iw = w - 12, at = Calculator.display(in, y + HEAD, iw);
        float turn = Anim.fresh("calcView", history, 0.4f), gone = 1 - turn * 3;
        if (gone > 0) {
            // what was there before fades away
            boolean only = Ui.onlyPicture(true);
            float old = Gfx.fade(gone);
            if (history) keys(in, at, iw, 1);
            else Calculator.history(in, at, iw, (h - (at - y) - 8) / 25);
            Gfx.unfade(old);
            Ui.onlyPicture(only);
        }
        if (!history) {
            keys(in, at, iw, Math.min(turn, c.calcOpen ? open : 1));
            return;
        }
        float old = Gfx.fade(Anim.out(turn));
        Gfx.push();
        Gfx.move(0, 8 * (1 - Anim.out(turn)));
        Calculator.history(in, at, iw, (h - (at - y) - 8) / 25);
        Gfx.pop();
        Gfx.unfade(old);
    }

    private void keys(int in, int at, int iw, float show) {
        at = Calculator.keys(in, at, iw, KEY_H, show);
        float old = Gfx.fade(Anim.out(show));
        boolean chest = !own(screen);
        at = Calculator.functions(in, at + 1, iw, chest ? "Chest" : "Inv", chest ? "What this chest is worth" : "What your inventory is worth", () -> {
            double sum = value(chest);
            if (sum > 0) Calculator.add(sum);
            else Ui.note("No prices yet");
        });
        Slot slot = in(panel, Ui.mouseX, Ui.mouseY) ? null : slot();
        String hint = "Hover an item and press +";
        int color = Gfx.DIM;
        if (slot != null && slot.hasItem()) {
            Double each = AhPrices.price(slot.getItem());
            int n = slot.getItem().getCount();
            hint = each == null ? "No price known, open /ah" : "+ adds " + Calc.formatShort(each * n) + (n > 1 ? "  (" + n + " × " + Calc.formatShort(each) + ")" : "");
            if (each != null) color = Gfx.GOLD;
        }
        Gfx.smallCentered(Gfx.clipSmall(hint, iw), in + iw / 2f, at + 1, color);
        Gfx.unfade(old);
    }

    private Slot slot() {
        var widget = ((ContainerScreenAccessor) screen).frosch$hovered();
        return widget == null ? null : widget.slot();
    }

    /** Known prices of everything in the chest, or in the own inventory. */
    private double value(boolean chest) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Slot s : ((AbstractContainerScreen<?>) screen).getMenu().slots) if (s.container instanceof Inventory != chest) stacks.add(s.getItem());
        return AhPrices.value(stacks);
    }

    /** While the mouse is on the calculator or its field is active, keys must not move items. */
    @Override
    protected boolean key(KeyEvent event) {
        if (!FroschConfig.get().calcOpen || Minecraft.getInstance().options.keyInventory.matches(event)) return false;
        return Ui.focus() != null || in(panel, Ui.mouseX, Ui.mouseY);
    }

    @Override
    protected boolean wantsTyping() {
        return Ui.focus() != null || FroschConfig.get().calcOpen;
    }

    /** "+" over an item means its price, also while the text field is active. */
    @Override
    protected boolean typed(int c) {
        if (!FroschConfig.get().calcOpen) return false;
        boolean onPanel = in(panel, Ui.mouseX, Ui.mouseY);
        // not while a name is typed in an anvil or in the creative search
        if (c == '+' && !onPanel && !(screen.getFocused() instanceof EditBox) && (addHovered() || Calculator.INPUT.isEmpty())) return true;
        if (!onPanel || Ui.focus() != null || !Calculator.allowed(c)) return false;
        Ui.focus(Calculator.INPUT);
        return Calculator.INPUT.typed(c);
    }

    /** Adds the price of the item under the mouse. */
    private boolean addHovered() {
        Slot slot = slot();
        Double each = slot == null || !slot.hasItem() ? null : AhPrices.price(slot.getItem());
        if (each == null) return false;
        Calculator.add(each * slot.getItem().getCount());
        Ui.note("+" + Calc.formatShort(each * slot.getItem().getCount()));
        return true;
    }
}
