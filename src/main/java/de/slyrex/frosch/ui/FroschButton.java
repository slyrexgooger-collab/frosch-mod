package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Small frog button in the title and pause screen that opens the Frosch menu. */
public class FroschButton extends AbstractWidget {
    private final Screen parent;

    public FroschButton(int x, int y, Screen parent) {
        super(x, y, 22, 22, Component.literal("Frosch Mod"));
        this.parent = parent;
        String key = FroschClient.openKey() == null ? "" : " (" + FroschClient.openKey().getTranslatedKeyMessage().getString() + ")";
        setTooltip(Tooltip.create(Component.literal("Frosch Mod" + key)));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        Gfx.begin(g);
        int x = getX(), y = getY();
        float a = Anim.on(Anim.id("froschButton"), isHoveredOrFocused()), hop = Anim.spring("froschButtonHop", isHoveredOrFocused() ? 1 : 0);
        Gfx.shadow(x, y + 1, x + width, y + height + 1, 8, 5 + 4 * a, Gfx.alpha(Gfx.lerpColor(0xFF000000, Gfx.ACCENT, a), 0.4f));
        Gfx.round(x, y, x + width, y + height, 8, Gfx.lerpColor(0xC8000000 | Gfx.WINDOW_BOTTOM & 0xFFFFFF, 0xF0000000 | Gfx.WINDOW_TOP & 0xFFFFFF, a));
        Gfx.outline(x, y, x + width, y + height, 8, Gfx.lerpColor(0x40FFFFFF, Gfx.ACCENT, a));
        Frog.draw(x + 5, y + 7 - 2.5f * hop, 1);
        Gfx.end();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        Minecraft.getInstance().gui.setScreen(new FroschScreen(parent));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}
