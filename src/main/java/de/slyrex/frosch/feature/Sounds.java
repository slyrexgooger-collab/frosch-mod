package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.LinkedHashMap;
import java.util.Map;

/** Makes groups of loud sounds quieter. */
public final class Sounds {
    /** Group -> name in the menu. */
    public static final Map<String, String> GROUPS = new LinkedHashMap<>();

    static {
        GROUPS.put("explosion", "Explosions");
        GROUPS.put("totem", "Totem");
        GROUPS.put("anvil", "Anvil");
        GROUPS.put("villager", "Villagers");
        GROUPS.put("boss", "Wither and dragon");
        GROUPS.put("firework", "Fireworks");
        GROUPS.put("rain", "Rain and thunder");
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
        if (p.startsWith("weather.") || p.contains("lightning_bolt")) return "rain";
        return null;
    }

    public static int volume(String group) {
        Integer v = FroschConfig.get().soundVolumes.get(group);
        return v == null ? 100 : Math.max(0, Math.min(100, v));
    }

    /** Plays one sound of a group, as loud as it is set right now. */
    public static void play(String group) {
        SoundEvent sound = switch (group) {
            case "explosion" -> SoundEvents.GENERIC_EXPLODE.value();
            case "totem" -> SoundEvents.TOTEM_USE;
            case "anvil" -> SoundEvents.ANVIL_LAND;
            case "villager" -> SoundEvents.VILLAGER_AMBIENT;
            case "boss" -> SoundEvents.WITHER_SPAWN;
            case "firework" -> SoundEvents.FIREWORK_ROCKET_BLAST;
            default -> SoundEvents.LIGHTNING_BOLT_THUNDER;
        };
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), 1, 0.6f));
    }

    public static SoundInstance wrap(SoundInstance sound) {
        if (sound == null || sound instanceof Scaled || sound instanceof TickableSoundInstance) return sound;
        String g = group(sound.getIdentifier());
        if (g == null) return sound;
        int v = volume(g);
        if (v >= 100) return sound;
        return new Scaled(sound, v / 100f);
    }

    /** Passes everything on to the real sound, just quieter. */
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
