package de.slyrex.frosch.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.mojang.blaze3d.platform.FramerateLimitTracker.FramerateThrottleReason;
import de.slyrex.frosch.phone.Cam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Standing still and talking is not being away: in a call the game stays smooth. */
@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {
    @ModifyReturnValue(method = "getThrottleReason", at = @At("RETURN"))
    private FramerateThrottleReason frosch$call(FramerateThrottleReason why) {
        return (why == FramerateThrottleReason.SHORT_AFK || why == FramerateThrottleReason.LONG_AFK) && Cam.keepsAwake() ? FramerateThrottleReason.NONE : why;
    }
}
