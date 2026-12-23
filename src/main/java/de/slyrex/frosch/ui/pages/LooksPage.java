package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Looks;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Random;

/** Hit color, totem pop colors and sky color. */
public class LooksPage extends Page {
    private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png");
    private final ItemStack totem = Icons.of(Items.TOTEM_OF_UNDYING);

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int half = half(), rx = x1 + half + 8;

        int yl = Ui.section(x1, y, half, "Hit color");
        yl = Ui.toggle(x1, yl, half, "Own hit color", "Mobs and players light up in this color instead of red", c.hitColorEnabled, v -> {
            c.hitColorEnabled = v;
            Looks.applyHitColor();
        });
        yl = Ui.color(x1, yl, half, "Color", c.hitColor, Looks.COLORS, v -> {
            c.hitColor = v;
            Looks.applyHitColor();
        });
        yl = Ui.slider(x1, yl, half, "Strength", Math.round(c.hitColorAlpha / 2.55f), 10, 100, 5, " %", v -> {
            c.hitColorAlpha = Math.round(v * 2.55f);
            Looks.applyHitColor();
        });
        hit(yl, half);
        yl += 52;

        int yr = Ui.section(rx, y, half, "Totem pop");
        yr = Ui.choice(rx, yr, half, "Colors", Looks.TOTEM_STYLES, c.totemColors, v -> c.totemColors = v);
        pop(rx, yr, half);
        yr += 60;

        yr = Ui.section(rx, yr, half, "Sky");
        yr = Ui.toggle(rx, yr, half, "Own sky color", c.skyEnabled, v -> c.skyEnabled = v);
        yr = Ui.choice(rx, yr, half, "Style", Looks.SKY_PRESETS, c.skyPreset, v -> {
            c.skyPreset = v;
            c.skyEnabled = true;
        });
        if (Math.floorMod(c.skyPreset, Looks.SKY_PRESETS.length) == 0) {
            yr = Ui.color(rx, yr, half, "Color", c.skyColor, Looks.COLORS, v -> c.skyColor = v);
            yr = Ui.slider(rx, yr, half, "Strength", c.skyStrength, 5, 100, 5, " %", v -> c.skyStrength = v);
        }
        yr = Ui.section(rx, yr + 2, half, "Sun, moon, clouds", "Texture mixer", () -> s.open(Module.MIXER));
        return Math.max(yl, yr);
    }

    /** A face that gets hit once a second. */
    private void hit(int y, int w) {
        FroschConfig c = FroschConfig.get();
        Ui.card(x1, y, x1 + w, y + 46);
        float t = Anim.millis() % 1100 / 1100f, knock = c.uiAnimations ? Math.max(0, 1 - t * 3.2f) : 0;
        float x = x1 + 13 + 4 * (float) Math.sin(knock * Math.PI);
        Gfx.image(ZOMBIE, x, y + 9, 28, 28, 8, 8, 8, 8, 64, 64, 0xFFFFFFFF);
        int tint = c.hitColorEnabled ? Math.min(255, c.hitColorAlpha) << 24 | c.hitColor : 0xB2FF0000;
        Gfx.fill(x, y + 9, x + 28, y + 37, Gfx.alpha(tint, c.uiAnimations ? 0.55f * Anim.clamp((0.5f - t) * 9) : 0.55f));
        Gfx.wrapSmall("This is how something you hit lights up", x1 + 54, y + 15, w - 62, Gfx.MUTED);
    }

    /** Sparks that fly out of a totem in the chosen colors. */
    private void pop(int x, int y, int w) {
        Ui.card(x, y, x + w, y + 54);
        boolean still = !FroschConfig.get().uiAnimations;
        float cx = x + w / 2f, cy = y + 27, t = still ? 0.4f : Anim.millis() % 1600 / 1600f;
        Ui.clip(x + 1, y + 1, x + w - 1, y + 53);
        Random rnd = new Random(still ? 1 : Anim.millis() / 1600);
        int style = Math.floorMod(FroschConfig.get().totemColors, Looks.TOTEM_STYLES.length);
        for (int i = 0; i < 46; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            float far = (20 + rnd.nextFloat() * w * 0.42f) * (1 - (1 - t) * (1 - t)), size = 1 + rnd.nextFloat() * 1.6f;
            int rgb = style == 0 ? rnd.nextBoolean() ? 0xF5E663 : 0x8BE04B : Looks.totemColor(rnd);
            float px = cx + far * (float) Math.cos(a), py = cy + far * 0.45f * (float) Math.sin(a) + 16 * t * t;
            Gfx.fill(px - size, py - size, px + size, py + size, Gfx.alpha(0xFF000000 | rgb, 1 - t * t));
        }
        Ui.unclip();
        float size = 26 + 6 * Anim.clamp(Math.min(t * 16, 1.25f - t * 4));
        Gfx.item(totem, cx - size / 2, cy - size / 2, size);
    }
}
