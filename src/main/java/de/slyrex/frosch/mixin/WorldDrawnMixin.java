package de.slyrex.frosch.mixin;

import de.slyrex.frosch.phone.Cam;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.GlobalSettingsUniform;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The cameras of the Frog-Phone take their pictures here, before the HUD and the screens are drawn. */
@Mixin(GameRenderer.class)
public abstract class WorldDrawnMixin {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private Camera mainCamera;
    @Shadow
    @Final
    private GlobalSettingsUniform globalSettingsUniform;

    @Shadow
    public abstract void updateCamera(DeltaTracker delta);

    @Shadow
    public abstract void renderLevel(DeltaTracker delta);

    /** The front camera: the same steps the game does right after this for the normal picture. */
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;updateCamera(Lnet/minecraft/client/DeltaTracker;)V"), require = 0)
    private void frosch$front(DeltaTracker delta, boolean world, CallbackInfo ci) {
        if (!world || minecraft.level == null || minecraft.player == null || !minecraft.isGameLoadFinished()) return;
        Cam.before(() -> {
            updateCamera(delta);
            globalSettingsUniform.update(minecraft.getWindow().getWidth(), minecraft.getWindow().getHeight(), minecraft.options.glintStrength().get(), minecraft.level.getGameTime(), delta,
                minecraft.options.getMenuBackgroundBlurriness(), mainCamera, minecraft.options.textureFiltering().get() == TextureFilteringMethod.RGSS);
            renderLevel(delta);
        });
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void frosch$camera(CallbackInfo ci) {
        Cam.frame();
    }
}
