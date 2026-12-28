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
    private void extractCamera(DeltaTracker delta, float world) {
    }

    @Shadow
    public abstract void update(DeltaTracker delta);

    @Shadow
    public abstract void renderLevel();

    /** The front camera: the same steps the game does right after this for the normal picture. */
    @Inject(method = "extract", at = @At("HEAD"))
    private void frosch$front(DeltaTracker delta, boolean world, CallbackInfo ci) {
        if (!world || minecraft.level == null || minecraft.player == null || !minecraft.isGameLoadFinished()) return;
        boolean drawn = Cam.before(() -> {
            float part = delta.getGameTimeDeltaPartialTick(false);
            update(delta);
            extractWindow();
            minecraft.options.extractRenderState(gameRenderState.optionsRenderState);
            lightmapRenderStateExtractor.extract(gameRenderState.lightmapRenderState, 1);
            extractCamera(delta, part);
            // the game goes on looking for the visible parts of the world from the eyes of the player
            gameRenderState.levelRenderState.cameraRenderState.isFrustumCaptured = true;
            minecraft.levelExtractor.extract(delta, mainCamera, part);
            globalSettingsUniform.update(gameRenderState.windowRenderState.width, gameRenderState.windowRenderState.height, gameRenderState.optionsRenderState.glintStrength, minecraft.level.getGameTime(), part,
                gameRenderState.optionsRenderState.menuBackgroundBlurriness, gameRenderState.levelRenderState.cameraRenderState.pos, gameRenderState.optionsRenderState.textureFiltering == TextureFilteringMethod.RGSS);
            lightmap.render(gameRenderState.lightmapRenderState);
            renderLevel();
        });
        if (drawn) update(delta);
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void frosch$camera(CallbackInfo ci) {
        Cam.frame();
    }
}
