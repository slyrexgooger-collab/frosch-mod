package de.ringsmp.frosch.mixin;

import de.ringsmp.frosch.feature.Visuals;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void frosch$create(ParticleOptions options, double x, double y, double z, double dx, double dy, double dz,
                               CallbackInfoReturnable<Particle> cir) {
        if (Visuals.hideParticle(options.getType())) cir.setReturnValue(null);
    }

    @Inject(method = "createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V",
            at = @At("HEAD"), cancellable = true)
    private void frosch$emitter(Entity entity, ParticleOptions options, int lifetime, CallbackInfo ci) {
        if (Visuals.hideParticle(options.getType())) ci.cancel();
    }

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void frosch$add(Particle particle, CallbackInfo ci) {
        if (Visuals.hideParticleInstance(particle)) ci.cancel();
    }
}
