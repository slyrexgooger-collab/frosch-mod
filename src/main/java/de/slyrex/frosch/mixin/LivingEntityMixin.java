package de.slyrex.frosch.mixin;

import de.slyrex.frosch.cosmetic.KillShow;
import de.slyrex.frosch.feature.Hits;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells the kill effects and the hit marker who was hit and who died. The server sends both to everybody nearby. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "handleDamageEvent", at = @At("HEAD"))
    private void frosch$hit(DamageSource source, CallbackInfo ci) {
        KillShow.hit((LivingEntity) (Object) this, source);
        Hits.hurt((LivingEntity) (Object) this, source);
    }

    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void frosch$died(byte event, CallbackInfo ci) {
        if (event == 3) KillShow.died((LivingEntity) (Object) this);
    }
}
