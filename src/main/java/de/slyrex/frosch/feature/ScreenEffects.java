package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ScreenSettings;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.ScreenArt;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * Effects over the whole game picture, below the HUD: tint, film look, frame, petals, snow and rain.
 * Nothing here can make a dark place brighter: a tint only takes some light away, like a colored glass.
 */
public final class ScreenEffects {
    public static final String[] TINTS = {"None", "Warm", "Cold", "Rose", "Forest", "Sepia", "Own color"};
    public static final String[] FRAMES = {"None", "Pixel", "Rounded"}, FALLING = {"None", "Petals", "Snow"};
    public static final int OWN = TINTS.length - 1, SNOW = 2;
    /** The strongest tint and the highest film bar in percent. */
    public static final int MAX_TINT = 18, MAX_BARS = 20;
    private static final int[] COLORS = {0, 0xFFA030, 0x3098FF, 0xFF4090, 0x48D850, 0xFFC860};

    /** A ready look. It leaves the things alone that react to the game. */
    public record Preset(String name, ScreenSettings look) {
        public boolean on(ScreenSettings s) {
            return s.tint == look.tint && (s.tint == 0 || s.tintStrength == look.tintStrength) && s.vignette == look.vignette && s.grain == look.grain && s.bars == look.bars
                    && s.frame == look.frame && (s.frame == 0 || s.frameColor == look.frameColor) && s.falling == look.falling && (s.falling == 0 || s.amount == look.amount);
        }

        public void putOn(ScreenSettings s) {
            s.tint = look.tint;
            s.tintStrength = look.tintStrength;
            s.vignette = look.vignette;
            s.grain = look.grain;
            s.bars = look.bars;
            s.frame = look.frame;
            s.frameColor = look.frameColor;
            s.falling = look.falling;
            s.amount = look.amount;
        }
    }

    public static final List<Preset> PRESETS = List.of(
            new Preset("None", new ScreenSettings()),
            preset("Cinema", 1, 7, 45, 25, 10, 0, 0, 0),
            preset("Dream", 3, 9, 30, 0, 0, 2, 0xF6DCE8, 0),
            preset("Winter", 2, 15, 30, 0, 0, 0, 0, SNOW),
            preset("Cherry", 3, 7, 20, 0, 0, 1, 0xF2A9C4, 1),
            preset("Old film", 5, 18, 60, 60, 0, 2, 0x15120E, 0));

    /** How wet the glass is and how much danger the player is in, both from 0 to 1. */
    private static float wet, danger;
    private static boolean broken;

    private ScreenEffects() {
    }

    private static Preset preset(String name, int tint, int strength, int vignette, int grain, int bars, int frame, int frameColor, int falling) {
        ScreenSettings s = new ScreenSettings();
        s.tint = tint;
        s.tintStrength = strength;
        s.vignette = vignette;
        s.grain = grain;
        s.bars = bars;
        s.frame = frame;
        s.frameColor = frameColor;
        s.falling = falling;
        return new Preset(name, s);
    }

    /** Called once when the game starts. */
    public static void init() {
        HudElementRegistry.addFirst(FroschClient.id("screen"), ScreenEffects::render);
    }

    /** Called every tick, also in the main menu (then mc.player is null). */
    public static void tick(Minecraft mc) {
        ScreenSettings s = FroschConfig.get().screen;
        if (mc.player == null || mc.level == null) {
            wet = danger = 0;
            return;
        }
        // the glass gets wet in two seconds and dries in five
        if (s.rain && mc.level.isRainingAt(mc.player.blockPosition().above())) wet = Math.min(1, wet + 0.025f);
        else wet = Math.max(0, wet - 0.01f);
        float health = mc.player.getHealth(), goal = s.lowHealth && health > 0 && health <= 6 ? 1.1f - health / 10 : 0;
        danger += Math.max(-0.06f, Math.min(0.06f, goal - danger));
    }

    private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        ScreenSettings s = FroschConfig.get().screen;
        boolean always = s.tint > 0 || s.vignette > 0 || s.grain > 0 || s.bars > 0 || s.frame > 0 || s.falling > 0;
        if (!always && wet == 0 && danger == 0 || broken) return;
        try {
            Gfx.begin(g);
            ScreenArt.draw(s, 0, 0, g.guiWidth(), g.guiHeight(), wet, danger);
            Gfx.end();
        } catch (RuntimeException e) {
            broken = true;
            FroschClient.LOG.error("The screen effects are off until the next start", e);
        }
    }

    /**
     * How much of red, green and blue the tint takes away, as a color. The color it shows best stays
     * as it is, the weakest one loses the whole strength.
     */
    public static int takes(ScreenSettings s) {
        if (s.tint <= 0 || s.tint > OWN) return 0;
        int c = s.tint == OWN ? s.tintColor : COLORS[s.tint], r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        // gray is no tint
        if (max - min < 8) return 0;
        float k = 2.55f * Math.max(0, Math.min(MAX_TINT, s.tintStrength)) / (max - min);
        return Math.round((max - r) * k) << 16 | Math.round((max - g) * k) << 8 | Math.round((max - b) * k);
    }

    /** Puts a picture on the graphics card that stays smooth when it is drawn bigger. */
    public static Identifier smooth(String name, NativeImage picture) {
        Identifier id = FroschClient.id("screen/" + name);
        Minecraft.getInstance().getTextureManager().register(id, new CustomSky.SkyTexture(picture, 0));
        return id;
    }
}
