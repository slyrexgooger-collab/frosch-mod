package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;

/** Partikel ein- oder ausblenden. Nur Optik. */
public final class Visuals {
    private Visuals() {
    }

    public static boolean hideParticle(ParticleType<?> type) {
        FroschConfig c = FroschConfig.get();
        if (!c.particlesTotem && type == ParticleTypes.TOTEM_OF_UNDYING) return true;
        if (!c.particlesFirework && (type == ParticleTypes.FIREWORK || type == ParticleTypes.FLASH)) return true;
        if (!c.particlesExplosion && (type == ParticleTypes.EXPLOSION || type == ParticleTypes.EXPLOSION_EMITTER)) return true;
        if (!c.particlesPotion && (type == ParticleTypes.ENTITY_EFFECT || type == ParticleTypes.EFFECT
                || type == ParticleTypes.INSTANT_EFFECT || type == ParticleTypes.WITCH)) return true;
        if (!c.particlesGust && (type == ParticleTypes.GUST || type == ParticleTypes.SMALL_GUST
                || type == ParticleTypes.GUST_EMITTER_LARGE || type == ParticleTypes.GUST_EMITTER_SMALL)) return true;
        if (!c.particlesBlock && (type == ParticleTypes.BLOCK || type == ParticleTypes.BLOCK_CRUMBLE)) return true;
        return false;
    }

    public static boolean hideParticleInstance(Particle particle) {
        return !FroschConfig.get().particlesBlock && particle instanceof TerrainParticle;
    }
}
