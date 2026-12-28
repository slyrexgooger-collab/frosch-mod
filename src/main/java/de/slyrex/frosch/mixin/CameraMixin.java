package de.slyrex.frosch.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.slyrex.frosch.feature.Zoom;
import de.slyrex.frosch.phone.Cam;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Zoom. The hand has its own angle (calculateHudFov) and keeps its size. The front camera of the phone does not zoom. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
    private float frosch$zoom(float fov) {
        return Cam.drawsFront() ? fov : Zoom.fov(fov);
    }
}
