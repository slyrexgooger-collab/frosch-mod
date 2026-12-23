package de.slyrex.frosch.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.cosmetic.Hair;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.core.ClientAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

/** Looks at the hair of a skin before Minecraft forgets its pixels. */
@Mixin(SkinTextureDownloader.class)
abstract class SkinTextureDownloaderMixin {
    @Inject(method = "registerTextureInManager", at = @At("HEAD"))
    private void frosch$hair(ClientAsset.Texture skin, NativeImage pixels, CallbackInfoReturnable<CompletableFuture<ClientAsset.Texture>> cir) {
        Hair.look(skin.texturePath(), pixels);
    }
}
