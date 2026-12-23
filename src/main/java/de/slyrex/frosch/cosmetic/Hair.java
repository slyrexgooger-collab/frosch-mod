package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;

import java.util.Map;
import java.util.WeakHashMap;

/** Finds out how much space a hat needs. Hair, hoods and caps are the second layer of the skin, half a pixel around the head. */
final class Hair {
    private static final Map<AbstractTexture, Boolean> KNOWN = new WeakHashMap<>();

    private Hair() {
    }

    /** How far the head reaches out of the bare one, in pixels. */
    static float of(AvatarRenderState s) {
        if (!s.headEquipment.isEmpty() || !s.headItem.isEmpty() || s.wornHeadType != null) return 1;
        AbstractTexture skin = Minecraft.getInstance().getTextureManager().getTexture(s.skin.body().texturePath());
        return s.showHat && KNOWN.computeIfAbsent(skin, Hair::drawn) ? 0.5f : 0;
    }

    /** Looks at the parts of the second layer that a hat touches: the top, and the upper rows of the four sides. */
    private static boolean drawn(AbstractTexture skin) {
        // the skins that come with the game have nothing there
        if (!(skin instanceof DynamicTexture picture) || picture.getPixels() == null) return !(skin instanceof SimpleTexture);
        NativeImage img = picture.getPixels();
        int k = Math.max(1, img.getWidth() / 64);
        for (int y = 0; y < 11 * k; y++) {
            for (int x = (y < 8 * k ? 40 : 32) * k; x < (y < 8 * k ? 48 : 64) * k; x++) if (img.getPixel(x, y) >>> 24 > 25) return true;
        }
        return false;
    }
}
