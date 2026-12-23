package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Finds out how much space a hat needs. Hair, hoods and caps are the second layer of the skin, half a pixel around the head. */
public final class Hair {
    /** Every loaded skin, and whether something is drawn there. */
    private static final Map<Identifier, Boolean> KNOWN = new ConcurrentHashMap<>();

    private Hair() {
    }

    /** How far the head reaches out of the bare one, in pixels. */
    static float of(AvatarRenderState s) {
        if (!s.headEquipment.isEmpty() || !s.headItem.isEmpty() || s.wornHeadType != null) return 1;
        Identifier skin = s.skin.body().texturePath();
        // the skins that come with the game have nothing there
        return s.showHat && KNOWN.getOrDefault(skin, !skin.getPath().startsWith("textures/entity/player/")) ? 0.5f : 0;
    }

    /** Called with every skin and cape the game loads: since 26.4 it forgets the pixels right after that. */
    public static void look(Identifier id, NativeImage img) {
        if (img.getWidth() >= 64 && img.getHeight() >= 32) KNOWN.put(id, drawn(img));
    }

    /** Looks at the parts of the second layer that a hat touches: the top, and the upper rows of the four sides. */
    private static boolean drawn(NativeImage img) {
        int k = img.getWidth() / 64;
        for (int y = 0; y < 11 * k; y++) {
            for (int x = (y < 8 * k ? 40 : 32) * k; x < (y < 8 * k ? 48 : 64) * k; x++) if (img.getPixel(x, y) >>> 24 > 25) return true;
        }
        return false;
    }
}
