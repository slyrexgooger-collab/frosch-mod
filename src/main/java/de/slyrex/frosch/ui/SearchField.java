package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.Calc;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.SearchSettings;
import de.slyrex.frosch.feature.ItemSearch;
import de.slyrex.frosch.mixin.ContainerScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * The search field at a chest or the inventory. The typing is done by Minecraft's own text box, so that the game and the
 * calculator know that the keys belong to it; the look comes from the menu. It never touches an item.
 */
public final class SearchField extends EditBox {
    /** Height, width while nobody uses it, biggest width, and height of a saved search. */
    private static final int H = 16, IDLE = 92, WIDE = 176, CHIP = 14;

    private record Chip(String text, float x1, float y, float x2) {
        boolean has(double px, double py) {
            return px >= x1 && px < x2 && py >= y && py < y + CHIP;
        }
    }

    private final AbstractContainerScreen<?> screen;
    private final boolean wanted;
    /** The box of the field, and where the number of found items, the star and the x start in it. */
    private float left, top, right, number, star, clear;
    private List<Chip> chips = List.of();
    /** The mouse button went down on the field, or right in its text. */
    private boolean pressed, selecting;
    /** Ctrl + F was pressed on a screen that does not show the field by itself. */
    private boolean called;
    private int favorite = -1;
    /** The last click on an item, to notice a double click. */
    private Slot clicked;
    private String clickedName = "";
    private long clickedAt;

    public SearchField(AbstractContainerScreen<?> screen) {
        super(Minecraft.getInstance().font, 0, 0, WIDE, 10, Component.literal("Search"));
        this.screen = screen;
        wanted = ItemSearch.wanted(screen);
        setBordered(false);
        setMaxLength(60);
        setTextColor(0xFF000000 | Gfx.TEXT);
        setTextShadow(false);
        setValue(ItemSearch.text());
        setResponder(ItemSearch::search);
        ScreenMouseEvents.allowMouseClick(screen).register((s, e) -> !click(e));
        ScreenMouseEvents.allowMouseRelease(screen).register((s, e) -> !release());
        ScreenMouseEvents.allowMouseDrag(screen).register((s, e, dx, dy) -> !drag(e, dx, dy));
        ScreenKeyboardEvents.allowKeyPress(screen).register((s, e) -> !key(e));
    }

    private boolean over(double x, double y) {
        return x >= left && x < right && y >= top && y < top + H;
    }

    @Override
    public boolean isMouseOver(double x, double y) {
        return over(x, y);
    }

    // ---------- drawing ----------

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor g) {
        int mx = g.mouseX(), my = g.mouseY();
        // only one field has the cursor: this one, or the one of the calculator
        if (isFocused() && Ui.focus() != null) screen.setFocused(null);
        ItemSearch.frame();
        chips = List.of();
        SearchSettings c = FroschConfig.get().search;
        boolean typed = !getValue().isEmpty(), used = isFocused() || typed;
        if (!called && !(wanted && (used || !c.hidden))) {
            right = left;
            return;
        }
        place(c, used);
        Gfx.begin(g);
        long id = Anim.id("searchField");
        float on = Anim.to(id, isFocused() ? 1 : 0, 16), hover = Anim.on(id + 1, over(mx, my)), cy = top + H / 2f, end = right - 6;
        Gfx.shadow(left, top + 1, right, top + H + 1, 6, 5, Gfx.lerpColor(0x66000000, Gfx.alpha(Gfx.ACCENT, 0.35f), on));
        Gfx.round(left, top, right, top + H, 6, Gfx.PANEL);
        Gfx.outline(left, top, right, top + H, 6, Gfx.lerpColor(Gfx.border(hover), Gfx.ACCENT, on));
        Icon.SEARCH.draw(left + 10, cy, 8, isFocused() ? Gfx.ACCENT : Gfx.MUTED);
        if (!used) {
            Gfx.text("Search", left + 18, top + 4, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, hover));
            if (c.key && right - left > 80) Gfx.smallRight("Ctrl F", right - 7, top + 5, Gfx.DIM);
        } else if (typed) end = signs(mx, my, cy);
        if (isFocused() && !typed) chips = chips(mx, my);
        Gfx.end();
        if (used) {
            setX(Math.round(left) + 18);
            setY(Math.round(top) + 4);
            setWidth(Math.max(10, (int) end - getX()));
            setSuggestion(typed ? null : "name, @mod or #tag");
            super.extractWidgetRenderState(g);
        }
        hints(g, mx, my);
    }

    /** Above or below the slots, and as wide as them while it is used. */
    private void place(SearchSettings c, boolean used) {
        ContainerScreenAccessor box = (ContainerScreenAccessor) screen;
        int w = Math.min(WIDE, box.frosch$width()), y = box.frosch$top();
        float width = Anim.to("searchWide", used ? w : Math.min(w, IDLE), 20);
        left = box.frosch$left() + (box.frosch$width() - width) * Math.clamp(c.side, 0, 2) / 2;
        right = left + width;
        top = c.place == 1 ? Math.min(y + box.frosch$height() + 4, screen.height - H - 1) : Math.max(1, y - H - 4);
    }

    /** The number of found items, the star and the x at the right end. Returns where they start. */
    private float signs(int mx, int my, float cy) {
        boolean liked = ItemSearch.favorites().contains(getValue().trim()), here = over(mx, my);
        clear = right - 15;
        star = clear - 11;
        Icon.CLOSE.draw(clear + 5.5f, cy, 7, here && mx >= clear ? Gfx.TEXT : Gfx.MUTED);
        (liked ? Icon.STAR_ON : Icon.STAR).draw(star + 5, cy, 8, liked ? Gfx.GOLD : here && mx >= star && mx < clear ? Gfx.TEXT : Gfx.MUTED);
        String n = ItemSearch.items() == 0 ? "None" : Calc.formatLong(ItemSearch.items());
        number = star - 4 - Gfx.smallBoldWidth(n);
        Gfx.smallBold(n, number, top + 5, ItemSearch.items() == 0 ? Gfx.DIM : Gfx.ACCENT);
        return number - 4;
    }

    /** The saved searches in a row above the field (or below it), while nothing is typed and when there is room for them. */
    private List<Chip> chips(int mx, int my) {
        boolean below = FroschConfig.get().search.place == 1;
        float y = below ? top + H + 4 : top - CHIP - 4, all = -4;
        if (y < 1 || y + CHIP > screen.height) return List.of();
        List<String> show = new ArrayList<>();
        for (String f : ItemSearch.favorites()) {
            float w = Gfx.smallWidth(name(f)) + 16;
            if (all + w > screen.width - 12) break;
            all += w;
            show.add(f);
        }
        float x = Math.clamp((left + right - all) / 2, 4, Math.max(4, screen.width - all - 4));
        List<Chip> out = new ArrayList<>();
        for (String f : show) {
            Chip chip = new Chip(f, x, y, x + Gfx.smallWidth(name(f)) + 12);
            float h = Anim.on(Anim.id("searchChip" + f), chip.has(mx, my));
            Gfx.shadow(chip.x1, y + 1, chip.x2, y + CHIP + 1, 6, 4, 0x55000000);
            Gfx.round(chip.x1, y, chip.x2, y + CHIP, 6, Gfx.PANEL);
            Gfx.outline(chip.x1, y, chip.x2, y + CHIP, 6, Gfx.border(h));
            Gfx.small(name(f), chip.x1 + 6, y + 4, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, h));
            out.add(chip);
            x = chip.x2 + 4;
        }
        return out;
    }

    private static String name(String favorite) {
        return Gfx.clipSmall(favorite, 90);
    }

    private void hints(GuiGraphicsExtractor g, int mx, int my) {
        if (!over(mx, my) || pressed) return;
        Stream<String> lines;
        if (!getValue().isEmpty()) {
            if (mx < number) return;
            lines = Stream.of(mx >= clear ? "Clear" : mx >= star ? ItemSearch.favorites().contains(getValue().trim()) ? "Remove from the favorites" : "Save as a favorite" : ItemSearch.summary());
        } else if (isFocused()) return;
        else lines = Stream.of("Finds names, enchantments, lore and what is in boxes", "@mod   #tag   -without   \"exact name\"", "A comma means that one of them is enough");
        g.setComponentTooltipForNextFrame(Minecraft.getInstance().font, lines.<Component>map(Component::literal).toList(), mx, my);
    }

    // ---------- mouse: true when the click belongs to the field and Minecraft must not see it ----------

    private boolean click(MouseButtonEvent e) {
        for (Chip c : chips) {
            if (!c.has(e.x(), e.y())) continue;
            setValue(c.text);
            return pressed = true;
        }
        if (!over(e.x(), e.y())) {
            watch(e);
            if (isFocused()) leave();
            return false;
        }
        boolean typed = !getValue().isEmpty();
        if (typed && e.x() >= star && e.x() < clear) {
            ItemSearch.like(getValue());
            return pressed = true;
        }
        if (typed && (e.x() >= clear || e.button() == InputConstants.MOUSE_BUTTON_RIGHT)) setValue("");
        take();
        selecting = !getValue().isEmpty();
        if (selecting) onClick(e, false);
        return pressed = true;
    }

    /** Minecraft would drop the item on the cursor if it saw a release outside of the slots. */
    private boolean release() {
        boolean mine = pressed;
        pressed = selecting = false;
        return mine;
    }

    private boolean drag(MouseButtonEvent e, double dx, double dy) {
        if (selecting) onDrag(e, dx, dy);
        return pressed;
    }

    /** A double click on an item searches for it. Minecraft gets both clicks as always. */
    private void watch(MouseButtonEvent e) {
        int when = FroschConfig.get().search.doubleClick;
        if (when == 0 || e.button() != InputConstants.MOUSE_BUTTON_LEFT) return;
        Slot slot = hovered();
        long now = System.currentTimeMillis();
        if (slot != null && slot == clicked && now - clickedAt < 300 && !clickedName.isEmpty()) {
            setValue(clickedName);
            clickedName = "";
            return;
        }
        clicked = slot;
        clickedAt = now;
        boolean ready = when == 2 || isFocused() || ItemSearch.active();
        clickedName = ready && slot != null && slot.hasItem() && screen.getMenu().getCarried().isEmpty() ? ItemSearch.exact(slot.getItem()) : "";
    }

    private Slot hovered() {
        var widget = ((ContainerScreenAccessor) screen).frosch$hovered();
        return widget == null ? null : widget.slot();
    }

    // ---------- keyboard ----------

    private void take() {
        Ui.focus(null);
        screen.setFocused(this);
    }

    private void leave() {
        screen.setFocused(null);
        favorite = -1;
        if (getValue().isEmpty()) called = false;
    }

    /** While somebody types, every key belongs to the field: E must not close the chest. True when Minecraft must not see the key. */
    private boolean key(KeyEvent e) {
        if (e.key() == InputConstants.KEY_F && e.hasControlDownWithQuirk() && FroschConfig.get().search.key) {
            Slot slot = hovered();
            called = true;
            take();
            if (slot != null && slot.hasItem()) setValue(ItemSearch.exact(slot.getItem()));
            moveCursorToEnd(false);
            setHighlightPos(0);
            return true;
        }
        if (!isFocused()) return false;
        if (e.isEscape()) {
            boolean typed = !getValue().isEmpty();
            setValue("");
            leave();
            return typed;
        }
        switch (e.key()) {
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER, InputConstants.KEY_TAB -> leave();
            case InputConstants.KEY_UP -> step(-1);
            case InputConstants.KEY_DOWN -> step(1);
            default -> keyPressed(e);
        }
        return true;
    }

    /** The arrow keys go through the favorites. */
    private void step(int by) {
        List<String> all = ItemSearch.favorites();
        if (all.isEmpty()) return;
        favorite = favorite < 0 ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(favorite + by, all.size());
        setValue(all.get(favorite));
        moveCursorToEnd(false);
    }
}
