package de.ringsmp.frosch.ui;

import de.ringsmp.frosch.FroschClient;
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
        super(x, y, 20, 20, Component.literal("Frosch Mod"));
        this.parent = parent;
        String key = FroschClient.openKey() == null ? "" : " (" + FroschClient.openKey().getTranslatedKeyMessage().getString() + ")";
        setTooltip(Tooltip.create(Component.literal("Frosch Mod" + key)));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        float a = Gfx.anim("froschButton", isHovered() ? 1f : 0f, 16f);
        int x = getX(), y = getY();
        Gfx.round(g, x, y, x + width, y + height, 6, Gfx.lerpColor(0xB00A100D, 0xE0143220, a));
        Gfx.outline(g, x, y, x + width, y + height, 6, Gfx.lerpColor(0x40FFFFFF, Gfx.ACCENT, a));
        FroschTheme.frog(g, x + 4, y + 5, 1);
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
