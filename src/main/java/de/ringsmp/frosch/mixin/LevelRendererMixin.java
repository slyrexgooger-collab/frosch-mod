package de.ringsmp.frosch.mixin;

import de.ringsmp.frosch.feature.Outline;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Block outline: color and thickness. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true)
    private int frosch$outlineColor(int color) {
        return Outline.color(color);
    }

    @ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true)
    private float frosch$outlineWidth(float width) {
        return Outline.width(width);
    }
}
