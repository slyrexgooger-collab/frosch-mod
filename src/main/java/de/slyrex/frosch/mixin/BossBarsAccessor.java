package de.slyrex.frosch.mixin;

import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.UUID;

/** Boss bars on the screen, so the compass can move below them. */
@Mixin(BossHealthOverlay.class)
public interface BossBarsAccessor {
    @Accessor("events")
    Map<UUID, LerpingBossEvent> frosch$bars();
}
