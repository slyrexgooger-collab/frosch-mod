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
import net.minecraft.world.level.block.Block;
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
 * Map art planner: turns one of your images into a 128x128 map art plan and shows how many blocks of
 * each color you need. With several levels every color has three shades, because a map shows a block
 * brighter when it is higher than the one north of it, and darker when it is lower. It does not place anything.
 */
public final class MapArt {
    public static final int SIZE = 128;
    /** The 16 colors of one block, or many different blocks for more colors. */
    public static final String[] BLOCKS = {"carpet", "wool", "concrete", "many"};
    private static final int MANY = 3;
    /** Everything you can get without spending ingots or gems. */
    private static final String MORE = "grass_block sandstone mushroom_stem redstone_block packed_ice oak_leaves clay dirt cobblestone oak_planks diorite prismarine_bricks lapis_block "
            + "spruce_planks netherrack crimson_nylium crimson_planks crimson_hyphae warped_nylium warped_planks warped_hyphae warped_wart_block deepslate";
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("froschmod").resolve("mapart");
    public static final Identifier PREVIEW = FroschClient.id("mapart/preview");

    public record Need(Item item, int count) {
    }

    /** A block the plan can use, and what color it has on a map. */
    private record Paint(Item item, MapColor color) {
    }

    public static final List<Need> NEEDS = new ArrayList<>();
    /** Color and block of every place, row by row from north to south. */
    private static final int[] PLAN = new int[SIZE * SIZE];
    private static final Need[] BLOCK = new Need[SIZE * SIZE];
    /** Height of every block. Row 0 is an extra row north of the picture, which the first row is compared with. */
    private static final int[] HEIGHT = new int[SIZE * (SIZE + 1)];
    /** How many levels the plan has; 1 = flat. */
    public static int levels = 1;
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

    private static List<Paint> paints(int block) {
        List<Paint> out = new ArrayList<>();
        for (DyeColor d : DyeColor.values()) paint(out, d.getName() + "_" + (block == MANY ? "wool" : BLOCKS[block]));
        if (block != MANY) return out;
        for (DyeColor d : DyeColor.values()) paint(out, d.getName() + "_terracotta");
        for (String id : MORE.split(" ")) paint(out, id);
        return out;
    }

    private static void paint(List<Paint> out, String id) {
        Block b = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(id));
        MapColor c = b.defaultMapColor();
        for (Paint p : out) if (p.color == c) return;
        if (c != MapColor.NONE) out.add(new Paint(b.asItem(), c));
    }

    /** stairs: with several levels, so every color has three shades. */
    public static void build(String file, int block, boolean dither, boolean stairs) {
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

            List<Paint> paints = paints(Math.floorMod(block, BLOCKS.length));
            MapColor.Brightness[] shades = stairs ? new MapColor.Brightness[]{MapColor.Brightness.LOW, MapColor.Brightness.NORMAL, MapColor.Brightness.HIGH} : new MapColor.Brightness[]{MapColor.Brightness.NORMAL};
            int[] pal = new int[paints.size() * shades.length];
            for (int i = 0; i < pal.length; i++) pal[i] = paints.get(i / shades.length).color.calculateARGBColor(shades[i % shades.length]) & 0xFFFFFF;
            float[][] err = new float[128 * 128][3];
            int[] counts = new int[paints.size()], best = new int[SIZE * SIZE], step = new int[SIZE * SIZE];
            NativeImage out = new NativeImage(128, 128, false);
            for (int y = 0; y < 128; y++) {
                for (int x = 0; x < 128; x++) {
                    int p = img.getRGB(x, y);
                    float[] e = err[y * 128 + x];
                    float r = clamp(((p >> 16) & 255) + e[0]), gg = clamp(((p >> 8) & 255) + e[1]), b = clamp((p & 255) + e[2]);
                    int pick = 0;
                    double bestD = Double.MAX_VALUE;
                    for (int i = 0; i < pal.length; i++) {
                        double dr = r - ((pal[i] >> 16) & 255), dg = gg - ((pal[i] >> 8) & 255), db = b - (pal[i] & 255);
                        double d = dr * dr * 0.3 + dg * dg * 0.59 + db * db * 0.11;
                        if (d < bestD) {
                            bestD = d;
                            pick = i;
                        }
                    }
                    best[y * SIZE + x] = pick / shades.length;
                    step[y * SIZE + x] = pick % shades.length - shades.length / 2;
                    counts[pick / shades.length]++;
                    int c = pal[pick];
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
            Need[] needs = new Need[counts.length];
            NEEDS.clear();
            for (int i = 0; i < counts.length; i++) if (counts[i] > 0) NEEDS.add(needs[i] = new Need(paints.get(i).item, counts[i]));
            for (int i = 0; i < best.length; i++) BLOCK[i] = needs[best[i]];
            heights(step);
            NEEDS.sort((a, b2) -> Integer.compare(b2.count(), a.count()));
            Minecraft.getInstance().getTextureManager().register(PREVIEW, new DynamicTexture(() -> "frosch-mapart", out));
            hasPreview = true;
            status = "";
        } catch (Exception e) {
            status = "Error: " + e.getMessage();
        }
    }

    /**
     * The lowest heights that give every block its shade: as many steps up as lead to it, or as many
     * down as follow after it. step: 1 = higher than the block north of it, 0 = same height, -1 = lower.
     */
    static void heights(int[] step) {
        levels = 1;
        for (int x = 0; x < SIZE; x++) {
            int up = 0, down = 0;
            for (int y = SIZE; y >= 0; y--) {
                HEIGHT[y * SIZE + x] = down;
                if (y > 0) down = step[(y - 1) * SIZE + x] < 0 ? down + 1 : step[(y - 1) * SIZE + x] > 0 ? 0 : down;
            }
            for (int y = 0; y <= SIZE; y++) {
                if (y > 0) up = step[(y - 1) * SIZE + x] > 0 ? up + 1 : step[(y - 1) * SIZE + x] < 0 ? 0 : up;
                HEIGHT[y * SIZE + x] = Math.max(HEIGHT[y * SIZE + x], up);
                levels = Math.max(levels, HEIGHT[y * SIZE + x] + 1);
            }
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
        return BLOCK[y * SIZE + x];
    }

    /** Its color on the map. */
    public static int color(int x, int y) {
        return 0xFF000000 | PLAN[y * SIZE + x];
    }

    /** How high it is above the lowest block of its column. Row -1 is the extra row north of the picture. */
    public static int height(int x, int y) {
        return HEIGHT[(y + 1) * SIZE + x];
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
