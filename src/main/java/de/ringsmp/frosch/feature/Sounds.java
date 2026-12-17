package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

import java.util.LinkedHashMap;
import java.util.Map;

/** Sound-Dämpfer: Lautstärke pro Geräusch-Gruppe. */
public final class Sounds {
    /** Gruppe -> Anzeigename */
    public static final Map<String, String> GROUPS = new LinkedHashMap<>();

    static {
        GROUPS.put("explosion", "Explosions");
        GROUPS.put("totem", "Totem");
        GROUPS.put("anvil", "Anvil");
        GROUPS.put("villager", "Villagers");
        GROUPS.put("boss", "Wither & dragon");
        GROUPS.put("firework", "Fireworks");
        GROUPS.put("rain", "Rain & thunder");
    }

    private Sounds() {
    }

    public static String group(Identifier id) {
        String p = id.getPath();
        if (p.contains("explode") || p.contains("explosion")) return "explosion";
        if (p.contains("totem")) return "totem";
        if (p.contains("anvil")) return "anvil";
        if (p.contains("villager") || p.contains("wandering_trader")) return "villager";
        if (p.contains("wither") || p.contains("ender_dragon")) return "boss";
        if (p.contains("firework")) return "firework";
        if (p.startsWith("weather.")) return "rain";
        return null;
    }

    public static int volume(String group) {
        Integer v = FroschConfig.get().soundVolumes.get(group);
        return v == null ? 100 : Math.max(0, Math.min(100, v));
    }

    public static SoundInstance wrap(SoundInstance sound) {
        if (sound == null || sound instanceof Scaled || sound instanceof TickableSoundInstance) return sound;
        String g = group(sound.getIdentifier());
        if (g == null) return sound;
        int v = volume(g);
        if (v >= 100) return sound;
        return new Scaled(sound, v / 100f);
    }

    /** Leitet alles an den Original-Sound weiter, nur leiser. */
    private record Scaled(SoundInstance delegate, float factor) implements SoundInstance {
        @Override public Identifier getIdentifier() { return delegate.getIdentifier(); }
        @Override public boolean resolveAndSelectSound(SoundManager manager) { return delegate.resolveAndSelectSound(manager); }
        @Override public WeighedSoundEvents getSoundEvent() { return delegate.getSoundEvent(); }
        @Override public Sound getSound() { return delegate.getSound(); }
        @Override public SoundSource getSource() { return delegate.getSource(); }
        @Override public boolean isLooping() { return delegate.isLooping(); }
        @Override public boolean isRelative() { return delegate.isRelative(); }
        @Override public int getDelay() { return delegate.getDelay(); }
        @Override public float getVolume() { return delegate.getVolume() * factor; }
        @Override public float getPitch() { return delegate.getPitch(); }
        @Override public double getX() { return delegate.getX(); }
        @Override public double getY() { return delegate.getY(); }
        @Override public double getZ() { return delegate.getZ(); }
        @Override public Attenuation getAttenuation() { return delegate.getAttenuation(); }
        @Override public boolean canStartSilent() { return delegate.canStartSilent(); }
        @Override public boolean canPlaySound() { return delegate.canPlaySound(); }
    }
}
