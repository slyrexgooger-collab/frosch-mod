package de.slyrex.frosch.mixin;

import de.slyrex.frosch.phone.Cam;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.GlobalSettingsUniform;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.GameRenderState;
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
    private GameRenderState gameRenderState;
    @Shadow
    @Final
    private GlobalSettingsUniform globalSettingsUniform;
    @Shadow
    @Final
    private Lightmap lightmap;
    @Shadow
    @Final
    private LightmapRenderStateExtractor lightmapRenderStateExtractor;

    @Shadow
    private void extractWindow() {
    }

    @Shadow
    private void extractOptions() {
    }

    @Shadow
    private void extractCamera(DeltaTracker delta, float world, float entity) {
    }

    @Shadow
    public abstract void renderLevel(DeltaTracker delta);

    /** The front camera: the same steps the game does right after this for the normal picture. */
    @Inject(method = "update", at = @At("HEAD"))
    private void frosch$front(DeltaTracker delta, boolean world, CallbackInfo ci) {
        if (!world || minecraft.level == null || minecraft.player == null || !minecraft.isGameLoadFinished()) return;
        Cam.before(() -> {
            float part = delta.getGameTimeDeltaPartialTick(false);
            mainCamera.update(delta);
            minecraft.levelRenderer.update(mainCamera);
            extractWindow();
            extractOptions();
            lightmapRenderStateExtractor.extract(gameRenderState.lightmapRenderState, 1);
            extractCamera(delta, part, mainCamera.getCameraEntityPartialTicks(delta));
            minecraft.levelRenderer.extractLevel(delta, mainCamera, part);
            globalSettingsUniform.update(gameRenderState.windowRenderState.width, gameRenderState.windowRenderState.height, gameRenderState.optionsRenderState.glintStrength, minecraft.level.getGameTime(), delta,
                gameRenderState.optionsRenderState.menuBackgroundBlurriness, gameRenderState.levelRenderState.cameraRenderState.pos, gameRenderState.optionsRenderState.textureFiltering == TextureFilteringMethod.RGSS);
            lightmap.render(gameRenderState.lightmapRenderState);
            renderLevel(delta);
        });
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void frosch$camera(CallbackInfo ci) {
        Cam.frame();
    }
}
