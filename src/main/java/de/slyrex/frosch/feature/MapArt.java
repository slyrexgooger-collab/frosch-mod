package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.MapColor;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Map art planner: turns one of your images into a flat 128x128 map art plan and
 * shows how many blocks of each color you need. It does not place anything.
 */
public final class MapArt {
    public static final int SIZE = 128;
    public static final String[] BLOCKS = {"carpet", "wool", "concrete"};
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("froschmod").resolve("mapart");
    public static final Identifier PREVIEW = FroschClient.id("mapart/preview");

    public record Need(Item item, int count, int color) {
    }

    public static final List<Need> NEEDS = new ArrayList<>();
    /** Color of every place, row by row. */
    private static final int[] PLAN = new int[SIZE * SIZE];
    public static boolean hasPreview;
    public static String status = "";

    private MapArt() {
    }

    private static boolean fits(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        return n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg");
    }

    public static List<String> images() {
        List<String> out = new ArrayList<>();
        try {
            Files.createDirectories(DIR);
            try (Stream<Path> s = Files.list(DIR)) {
                s.map(p -> p.getFileName().toString()).filter(MapArt::fits).forEach(out::add);
            }
        } catch (Exception e) {
            status = "Could not open the map art folder";
        }
        out.sort(String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    public static void build(String file, int block, boolean dither) {
        try {
            BufferedImage src = ImageIO.read(DIR.resolve(file).toFile());
            if (src == null) {
                status = "Unsupported image";
                return;
            }
            BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(src, 0, 0, 128, 128, null);
            g.dispose();

            DyeColor[] dyes = DyeColor.values();
            int[] pal = new int[dyes.length];
            for (int i = 0; i < dyes.length; i++) pal[i] = dyes[i].getMapColor().calculateARGBColor(MapColor.Brightness.NORMAL) & 0xFFFFFF;
            float[][] err = new float[128 * 128][3];
            int[] counts = new int[dyes.length];
            NativeImage out = new NativeImage(128, 128, false);
            for (int y = 0; y < 128; y++) {
                for (int x = 0; x < 128; x++) {
                    int p = img.getRGB(x, y);
                    float[] e = err[y * 128 + x];
                    float r = clamp(((p >> 16) & 255) + e[0]), gg = clamp(((p >> 8) & 255) + e[1]), b = clamp((p & 255) + e[2]);
                    int best = 0;
                    double bestD = Double.MAX_VALUE;
                    for (int i = 0; i < pal.length; i++) {
                        double dr = r - ((pal[i] >> 16) & 255), dg = gg - ((pal[i] >> 8) & 255), db = b - (pal[i] & 255);
                        double d = dr * dr * 0.3 + dg * dg * 0.59 + db * db * 0.11;
                        if (d < bestD) {
                            bestD = d;
                            best = i;
                        }
                    }
                    counts[best]++;
                    int c = pal[best];
                    out.setPixel(x, y, 0xFF000000 | c);
                    PLAN[y * SIZE + x] = c;
                    if (dither) {
                        float er = r - ((c >> 16) & 255), eg = gg - ((c >> 8) & 255), eb = b - (c & 255);
                        spread(err, x + 1, y, er, eg, eb, 7 / 16f);
                        spread(err, x - 1, y + 1, er, eg, eb, 3 / 16f);
                        spread(err, x, y + 1, er, eg, eb, 5 / 16f);
                        spread(err, x + 1, y + 1, er, eg, eb, 1 / 16f);
                    }
                }
            }
            Minecraft.getInstance().getTextureManager().register(PREVIEW, new DynamicTexture(() -> "frosch-mapart", out));
            hasPreview = true;
            NEEDS.clear();
            String suffix = BLOCKS[Math.floorMod(block, BLOCKS.length)];
            for (int i = 0; i < dyes.length; i++) {
                if (counts[i] == 0) continue;
                Item item = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(dyes[i].getName() + "_" + suffix));
                NEEDS.add(new Need(item, counts[i], pal[i]));
            }
            NEEDS.sort((a, b2) -> Integer.compare(b2.count(), a.count()));
            status = "";
        } catch (Exception e) {
            status = "Error: " + e.getMessage();
        }
    }

    private static void spread(float[][] err, int x, int y, float r, float g, float b, float f) {
        if (x < 0 || x >= 128 || y >= 128) return;
        float[] e = err[y * 128 + x];
        e[0] += r * f;
        e[1] += g * f;
        e[2] += b * f;
    }

    private static float clamp(float v) {
        return Math.max(0, Math.min(255, v));
    }

    /** The block for one place of the plan; null outside of it. */
    public static Need at(int x, int y) {
        if (!hasPreview || x < 0 || y < 0 || x >= SIZE || y >= SIZE) return null;
        int color = PLAN[y * SIZE + x];
        for (Need n : NEEDS) if (n.color == color) return n;
        return null;
    }

    /** Copies a picture into the folder. Returns its file name, or null if it is not a picture. */
    public static String add(Path file) {
        String name = file.getFileName().toString();
        if (!fits(name)) return null;
        try {
            Files.createDirectories(DIR);
            Files.copy(file, DIR.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            return name;
        } catch (IOException e) {
            FroschClient.LOG.warn("Map art picture {}: {}", name, e.toString());
            return null;
        }
    }
}
