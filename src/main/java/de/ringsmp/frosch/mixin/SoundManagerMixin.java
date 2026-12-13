package de.ringsmp.frosch.mixin;

import de.ringsmp.frosch.feature.Sounds;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Sound-Dämpfer: macht laute Geräusche leiser. */
@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {
    @ModifyVariable(method = "play", at = @At("HEAD"), argsOnly = true)
    private SoundInstance frosch$play(SoundInstance sound) {
        return Sounds.wrap(sound);
    }

    @ModifyVariable(method = "playDelayed", at = @At("HEAD"), argsOnly = true)
    private SoundInstance frosch$playDelayed(SoundInstance sound) {
        return Sounds.wrap(sound);
    }
}
