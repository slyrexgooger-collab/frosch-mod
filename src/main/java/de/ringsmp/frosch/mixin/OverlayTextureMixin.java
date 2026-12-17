package de.ringsmp.frosch.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import de.ringsmp.frosch.feature.Looks;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.4 writes the overlay once and drops the pixels: swap in a texture the hit color can rewrite. */
@Mixin(OverlayTexture.class)
public class OverlayTextureMixin {
    @Shadow
    @Final
    @Mutable
    private GpuTextureView textureView;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void frosch$hitColor(CallbackInfo ci) {
        GpuDevice device = RenderSystem.getDevice();
        GpuTexture texture = device.createTexture(() -> "Frosch Entity Color Overlay", 5, GpuFormat.RGBA8_UNORM, 16, 16, 1, 1);
        textureView.close();
        textureView = device.createTextureView(texture);
        Looks.overlay = texture;
        Looks.applyHitColor();
    }
}
