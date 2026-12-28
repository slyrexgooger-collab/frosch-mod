package de.slyrex.frosch.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import de.slyrex.frosch.phone.Cam;
import net.minecraft.client.SectionUpdateTracker;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The front camera of the phone is a few blocks away. The list of changed parts of the world stays the one around the player. */
@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @WrapWithCondition(method = "extract", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/SectionUpdateTracker;repositionCamera(Lnet/minecraft/core/SectionPos;)V"), require = 0)
    private boolean frosch$frontParts(SectionUpdateTracker tracker, SectionPos camera) {
        return !Cam.drawsFront();
    }
}
