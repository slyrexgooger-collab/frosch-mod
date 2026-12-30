package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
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
import java.util.Set;

/**
 * The calculator as a drawer of the inventory: a small tab pulls it out from behind the edge. It is
 * as high as the inventory, only drawn on top and never touches an item.
 */
public final class CalcOverlay extends Overlay {
    private static final int W = 116, H = 166, KEY_H = 15, TAB_W = 17, TAB_H = 26;
    private static final Set<Integer> PAD = Set.of(InputConstants.KEY_NUMPAD0, InputConstants.KEY_NUMPAD1, InputConstants.KEY_NUMPAD2, InputConstants.KEY_NUMPAD3, InputConstants.KEY_NUMPAD4,
            InputConstants.KEY_NUMPAD5, InputConstants.KEY_NUMPAD6, InputConstants.KEY_NUMPAD7, InputConstants.KEY_NUMPAD8, InputConstants.KEY_NUMPAD9, InputConstants.KEY_NUMPADCOMMA);
    private static boolean history;

    /** What the overlay covers right now: the visible part of the drawer and the tab. */
    private float[] panel = new float[4], tab = new float[4];
    /** The key that is about to be typed is on the number pad, which never moves items. */
    private boolean pad;
    /** The slots, and true after a click next to them and the calculator: the search of another mod or the recipe book is there, and what is typed belongs to it. */
    private float[] slots = new float[4];
    private boolean elsewhere;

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
        slots = new float[]{left, top, right, bottom};
        if (screen.getFocused() instanceof SearchField) elsewhere = false;
        var player = Minecraft.getInstance().player;
        // Minecraft shows the effects on the right and the recipe book on the left
        boolean effects = screen.showsActiveEffects() && player != null && !player.getActiveEffects().isEmpty();
        boolean book = box.frosch$left() > (screen.width - box.frosch$width()) / 2 + 8;
        boolean onLeft = !book && (effects || vw - right < W + TAB_W) && left >= W + TAB_W;

        float open = Anim.to(Anim.id("calcOpen"), c.calcOpen ? 1 : 0, 22);
        int y = Math.round(Math.max(3, Math.min(vh - H - 3, bottom - top < H ? (top + bottom - H) / 2 : top)));
        float edge = onLeft ? left : right, out = W * open, x = onLeft ? edge - out : edge + out - W;
        panel = out < 1 ? new float[4] : onLeft ? new float[]{x, y, edge, y + H} : new float[]{edge, y, x + W, y + H};
        if (out >= 1) {
            // the edge of the inventory hides the part that is not out yet
            Ui.clip(onLeft ? 0 : edge, 0, onLeft ? edge : vw, vh);
            Gfx.shadow(onLeft ? x : edge - 12, y + 2, onLeft ? edge + 12 : x + W, y + H + 2, 8, 6, 0x66000000);
            Gfx.round(onLeft ? x : edge - 12, y, onLeft ? edge + 12 : x + W, y + H, 8, Gfx.PANEL);
            Gfx.outline(onLeft ? x : edge - 12, y, onLeft ? edge + 12 : x + W, y + H, 8, Gfx.STROKE);
            boolean only = Ui.onlyPicture(!c.calcOpen);
            Gfx.push();
            int px = Math.round(x);
            Gfx.move(x - px, 0);
            content(px + 6, y + 6, W - 12);
            Gfx.pop();
            Ui.onlyPicture(only);
            Ui.unclip();
        }
        tab(onLeft ? x : x + W, y + Math.min(H, bottom - top) - TAB_H - 10, onLeft, c.calcOpen);
    }

    /** The handle of the drawer: a click pulls it out or pushes it back. */
    private void tab(float edge, float y, boolean onLeft, boolean on) {
        long id = Anim.id("calcTab");
        float grow = 3 * Anim.to(id + 1, in(tab, Ui.mouseX, Ui.mouseY) ? 1 : 0, 18), x1 = onLeft ? edge - TAB_W - grow : edge, x2 = onLeft ? edge : edge + TAB_W + grow;
        tab = new float[]{x1, y, x2, y + TAB_H};
        float a = Anim.on(id, in(tab, Ui.mouseX, Ui.mouseY)), turn = Anim.to(id + 2, on ? 1 : 0, 14);
        // the round corners on the side of the inventory stay hidden
        Ui.clip(onLeft ? x1 - 8 : edge, y - 8, onLeft ? edge : x2 + 8, y + TAB_H + 9);
        float from = onLeft ? x1 : x1 - 8, to = onLeft ? x2 + 8 : x2;
        Gfx.shadow(from, y + 1, to, y + TAB_H + 1, 7, 5, Gfx.alpha(0xFF000000, 0.4f));
        Gfx.round(from, y, to, y + TAB_H, 7, Gfx.PANEL);
        Gfx.outline(from, y, to, y + TAB_H, 7, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, a));
        Ui.unclip();
        float cx = (x1 + x2) / 2, cy = y + TAB_H / 2f;
        int color = Gfx.lerpColor(Gfx.TEXT, Gfx.ACCENT, a);
        if (turn < 0.99f) Icon.CALC.draw(cx, cy, 12 * (1 - turn * 0.4f), Gfx.alpha(color, 1 - turn));
        if (turn > 0.01f) (onLeft ? Icon.NEXT : Icon.BACK).draw(cx, cy, 9, Gfx.alpha(color, turn));
        Ui.tip(x1, y, x2, y + TAB_H, on ? "Close the calculator" : "Calculator");
        Ui.hit(x1, y, x2, y + TAB_H, () -> {
            FroschConfig.get().calcOpen = !on;
            FroschConfig.save();
            Ui.focus(on ? null : Calculator.INPUT);
        });
    }

    private void content(int x, int y, int w) {
        int at = Calculator.smallDisplay(x, y, w, history ? Icon.CALC : Icon.CLOCK, history ? "Back to the keys" : "Last calculations", () -> history = !history);
        if (history) {
            Calculator.history(x, at, w, (H - 6 - (at - y)) / 25);
            return;
        }
        at = Calculator.keys(x, at, w, KEY_H) + 2;
        boolean chest = !own(screen);
        at = Calculator.functions(x, at, w, chest ? "Chest" : "Inv", chest ? "What this chest is worth" : "What your inventory is worth", () -> {
            double sum = value(chest);
            if (sum > 0) Calculator.add(sum);
            else Ui.note("No prices yet");
        });
        Slot slot = covers(Ui.mouseX, Ui.mouseY) ? null : slot();
        String hint = "Hover an item, press +";
        int color = Gfx.DIM;
        if (slot != null && slot.hasItem()) {
            Double each = AhPrices.price(slot.getItem());
            int n = slot.getItem().getCount();
            hint = each == null ? "No price yet, open /ah" : "+ adds " + Calc.formatShort(each * n) + (n > 1 ? " (" + n + " × " + Calc.formatShort(each) + ")" : "");
            if (each != null) color = Gfx.GOLD;
        }
        Gfx.smallCentered(Gfx.clipSmall(hint, w), x + w / 2f, at - 1, color);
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

    @Override
    protected void down(float x, float y) {
        super.down(x, y);
        elsewhere = !covers(x, y) && !in(slots, x, y);
    }

    /** Some screens and mods do not tell the game that their text box has the focus. */
    private boolean textBox() {
        if (screen.getFocused() instanceof EditBox) return true;
        for (var child : screen.children()) if (child instanceof EditBox b && b.canConsumeInput()) return true;
        return false;
    }

    /** Every key also stays with the game: E closes the inventory, 1 to 9 move the item under the mouse. */
    @Override
    protected boolean key(KeyEvent event) {
        pad = PAD.contains(event.key());
        return false;
    }

    @Override
    protected boolean wantsTyping() {
        return Ui.focus() != null || FroschConfig.get().calcOpen;
    }

    /** Typed digits go to the calculator unless they belong to a slot under the mouse or to a text box. */
    @Override
    protected boolean typed(int c) {
        if (!FroschConfig.get().calcOpen) return false;
        boolean onPanel = in(panel, Ui.mouseX, Ui.mouseY), box = !onPanel && (elsewhere || textBox());
        Slot slot = onPanel ? null : slot();
        // nobody begins a calculation with a letter, so somebody types a word somewhere else
        if (!onPanel && slot == null && Ui.focus() == null && (!Calculator.allowed(c) || Character.isLetter(c) && Calculator.INPUT.isEmpty())) elsewhere = box = true;
        if (c == '+' && !box && slot != null && (add(slot) || Calculator.INPUT.isEmpty())) return true;
        if (box || slot != null && !pad || !Calculator.allowed(c)) {
            Ui.focus(null);
            return false;
        }
        Ui.focus(Calculator.INPUT);
        return Calculator.INPUT.typed(c);
    }

    /** Adds the price of an item. */
    private static boolean add(Slot slot) {
        Double each = slot.hasItem() ? AhPrices.price(slot.getItem()) : null;
        if (each == null) return false;
        Calculator.add(each * slot.getItem().getCount());
        Ui.note("+" + Calc.formatShort(each * slot.getItem().getCount()));
        return true;
    }
}
