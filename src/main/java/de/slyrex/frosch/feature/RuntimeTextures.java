package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/** Textures made at runtime from an image (26.4 has no DynamicTexture). Render thread only. */
public final class RuntimeTextures {
    private record Entry(TextureResources gpu, NativeImage pixels) {
    }

    private static final Map<Identifier, Entry> ALL = new HashMap<>();

    private RuntimeTextures() {
    }

    /** Shows img under id and keeps it (the image now belongs to this class). */
    public static void register(Identifier id, String label, NativeImage img) {
        TextureResources gpu = TextureResources.from2dImage(() -> label, img);
        Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(gpu));
        close(ALL.put(id, new Entry(gpu, img)), img);
    }

    /** Shows img under id, smooth and clamped, without a copy in memory. */
    public static void smooth(Identifier id, String label, NativeImage img) {
        try (img) {
            TextureResources gpu = TextureResources.from2dImage(() -> label, img, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(gpu));
            close(ALL.put(id, new Entry(gpu, img)), img);
        }
    }

    /** The kept image, to change and then {@link #upload}; null if unknown. */
    public static NativeImage pixels(Identifier id) {
        Entry e = ALL.get(id);
        return e == null ? null : e.pixels;
    }

    public static void upload(Identifier id) {
        Entry e = ALL.get(id);
        if (e != null) e.pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), e.gpu.texture());
    }

    public static void release(Identifier id) {
        Minecraft.getInstance().getTextureManager().release(id);
        close(ALL.remove(id), null);
    }

    private static void close(Entry old, NativeImage keep) {
        if (old == null) return;
        old.gpu.close();
        if (old.pixels != keep) old.pixels.close();
    }
}
