package de.ringsmp.frosch.mixin;

import de.ringsmp.frosch.feature.Looks;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TotemParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TotemParticle.class)
public class TotemParticleMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void frosch$totemColor(CallbackInfo ci) {
        float[] c = Looks.totemColor();
        if (c != null) ((SingleQuadParticle) (Object) this).setColor(c[0], c[1], c[2]);
    }
}
