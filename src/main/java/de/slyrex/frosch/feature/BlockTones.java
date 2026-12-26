package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.NativeImage;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * The average color of every full block, read from the textures of the player's resource packs. Colors are compared in
 * Oklab: brightness and two color axes, made so that the same distance looks equally different to the eye.
 */
public final class BlockTones {
    /** Groups of blocks the player can switch on and off. OTHER are blocks nobody puts into a wall for their color. */
    public enum Kind {
        WOOD("Wood"), STONE("Stone"), COLORED("Colored"), NATURE("Nature"), METAL("Metal"), OTHER("");

        public final String title;

        Kind(String title) {
            this.title = title;
        }

        public int bit() {
            return 1 << ordinal();
        }
    }

    /** The side of a block is read as a picture of this size. */
    public static final int SIZE = 16;
    /** A restless texture counts as if its color was a bit further away, and a wrong hue is seen earlier than a wrong brightness. */
    private static final float CALM = 0.35f, HUE = 4;
    private static final String[] ODD = {"infested", "glazed", "_ore", "grass_block", "podzol", "mycelium", "nylium", "table", "piston", "observer", "tnt", "note_block", "target",
            "pumpkin", "lantern", "lodestone", "bedrock", "reinforced", "respawn_anchor", "lamp", "honeycomb", "dried_kelp", "hay_block", "sponge", "melon", "coral", "froglight", "debris"};
    private static final String[] METALS = {"copper", "iron_block", "gold_block", "diamond_block", "emerald_block", "lapis_block", "redstone_block", "netherite_block", "coal_block", "raw_", "amethyst"};
    private static final String[] COLORS = {"wool", "concrete", "terracotta"};
    private static final String[] WOODS = {"planks", "_log", "_wood", "crimson_stem", "warped_stem", "hyphae", "bamboo", "bookshelf"};
    private static final String[] STONES = {"stone", "brick", "andesite", "diorite", "granite", "tuff", "deepslate", "basalt", "quartz", "prismarine", "calcite", "purpur", "obsidian", "netherrack"};

    /** A block with the picture of its side and its average color. */
    public static final class Tone {
        public final String id, name;
        public final ItemStack stack;
        public final Kind kind;
        /** The side of the block, SIZE x SIZE colors. */
        public final int[] pixels = new int[SIZE * SIZE];
        /** Average color, and the place in {@link #all()}. */
        public int rgb, place;
        private final Identifier texture;
        private float light, a, b, rough;
        /** Another block has the same texture, like copper with and without wax. */
        private boolean twin;

        private Tone(Block block, Identifier texture) {
            id = BuiltInRegistries.BLOCK.getKey(block).toString();
            stack = Icons.of(block);
            name = stack.getHoverName().getString();
            kind = kind(id);
            this.texture = texture;
        }

        /** Reads the picture. Big textures are read in steps, so that every pack takes the same time. */
        private boolean read(ResourceManager files) {
            try (InputStream in = files.open(texture); NativeImage img = NativeImage.read(in)) {
                int size = img.getWidth();
                double red = 0, green = 0, blue = 0, sum = 0, squares = 0;
                for (int i = 0; i < pixels.length; i++) {
                    int c = pixels[i] = 0xFF000000 | img.getPixel(i % SIZE * size / SIZE, Math.min(img.getHeight() - 1, i / SIZE * size / SIZE));
                    double r = linear(c >> 16), g = linear(c >> 8), l = linear(c);
                    red += r;
                    green += g;
                    blue += l;
                    double bright = Math.cbrt(0.21 * r + 0.72 * g + 0.07 * l);
                    sum += bright;
                    squares += bright * bright;
                }
                int n = pixels.length;
                float[] lab = BlockTones.lab(red / n, green / n, blue / n);
                light = lab[0];
                a = lab[1];
                b = lab[2];
                rough = (float) Math.sqrt(Math.max(0, squares / n - sum / n * (sum / n)));
                rgb = rgb(light, a, b);
                return true;
            } catch (IOException | RuntimeException e) {
                return false;
            }
        }

        public float[] lab() {
            return new float[]{light, a, b};
        }

        /** How different the color looks: 0 is the same, 0.05 close, and from 0.15 on it is another color. */
        public float distance(float[] lab) {
            float dl = light - lab[0], da = a - lab[1], db = b - lab[2];
            return (float) Math.sqrt(dl * dl + HUE * (da * da + db * db));
        }

        /** Like the distance, but calm textures are better than restless ones. */
        public float fit(float[] lab) {
            return distance(lab) + CALM * rough;
        }
    }

    private static List<Tone> all = List.of();
    private static Map<String, Tone> byId = Map.of();
    /** The sprite of stone: Minecraft makes a new one when the resource packs change. */
    private static Object stamp;
    private static boolean ready;

    private BlockTones() {
    }

    /** Reads all blocks in the background, when that was not done yet or when the resource packs changed. */
    public static void load() {
        Minecraft mc = Minecraft.getInstance();
        BlockStateModelSet models = mc.getModelManager().getBlockStateModelSet();
        Object now = models.getParticleMaterial(Blocks.STONE.defaultBlockState()).sprite();
        if (now == stamp) return;
        stamp = now;
        ready = false;
        List<Tone> found = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            BlockState state = block.defaultBlockState();
            if (!state.isSolidRender() || state.hasBlockEntity() || block.asItem() == Items.AIR) continue;
            found.add(new Tone(block, picture(models.get(state)).contents().name().withPath(p -> "textures/" + p + ".png")));
        }
        ResourceManager files = mc.getResourceManager();
        CompletableFuture.supplyAsync(() -> read(found, files)).thenAcceptAsync(read -> {
            if (now != stamp) return;
            all = read;
            byId = new HashMap<>();
            for (int i = 0; i < all.size(); i++) {
                all.get(i).place = i;
                byId.put(all.get(i).id, all.get(i));
            }
            ready = !all.isEmpty();
            FroschClient.LOG.info("Builder: {} blocks, {} of them read, {} with a picture of their own", found.size(), all.size(), all.stream().filter(t -> !t.twin).count());
        }, mc);
    }

    /** What a block looks like. That is the picture of its crumbs, but some packs hide the crumbs of all blocks: then it is the one on its side. */
    private static TextureAtlasSprite picture(BlockStateModel model) {
        TextureAtlasSprite crumbs = model.particleMaterial().sprite(), side = null;
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(0), parts);
        for (BlockStateModelPart part : parts) {
            for (Direction d : Direction.values()) {
                for (BakedQuad quad : part.getQuads(d)) {
                    if (quad.materialInfo().sprite() == crumbs) return crumbs;
                    if (side == null || d == Direction.NORTH) side = quad.materialInfo().sprite();
                }
            }
        }
        return side == null ? crumbs : side;
    }

    private static List<Tone> read(List<Tone> found, ResourceManager files) {
        Set<Integer> seen = new HashSet<>();
        List<Tone> out = new ArrayList<>();
        for (Tone t : found) {
            if (!t.read(files)) continue;
            t.twin = !seen.add(Arrays.hashCode(t.pixels));
            out.add(t);
        }
        return out;
    }

    public static boolean ready() {
        return ready;
    }

    /** All full blocks, in the order of the creative inventory. */
    public static List<Tone> all() {
        return all;
    }

    /** A block by its id; another one when it is not known, null when nothing is loaded yet. */
    public static Tone of(String id) {
        Tone t = byId.get(id);
        return t != null || all.isEmpty() ? t : all.getFirst();
    }

    private static Kind kind(String id) {
        // glass and tinted things never get here, they are not solid
        if (has(id, ODD)) return Kind.OTHER;
        if (has(id, METALS)) return Kind.METAL;
        if (has(id, COLORS)) return Kind.COLORED;
        if (has(id, WOODS)) return Kind.WOOD;
        return has(id, STONES) && !id.contains("glowstone") ? Kind.STONE : Kind.NATURE;
    }

    private static boolean has(String id, String[] parts) {
        for (String p : parts) if (id.contains(p)) return true;
        return false;
    }

    private static boolean allowed(Tone t, int kinds) {
        return !t.twin && t.kind != Kind.OTHER && (kinds & t.kind.bit()) != 0;
    }

    // ---------- finding blocks ----------

    /** The blocks that come closest to a color, the best one first. */
    public static List<Tone> near(float[] lab, int kinds, int max, Collection<Tone> without) {
        return all.stream().filter(t -> allowed(t, kinds) && !without.contains(t))
                .sorted(Comparator.comparingDouble(t -> t.fit(lab))).limit(max).toList();
    }

    /** Blocks that lead from one block to another in even steps. There are fewer when nothing fits between two steps. */
    public static List<Tone> gradient(Tone from, Tone to, int steps, int kinds, Set<String> without) {
        float[] a = from.lab(), b = to.lab();
        Set<Tone> used = new HashSet<>(List.of(from, to));
        List<Tone> between = new ArrayList<>();
        for (int i = 1; i < steps - 1; i++) {
            float t = i / (steps - 1f), least = 0.17f;
            float[] wish = {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
            Tone best = null;
            for (Tone c : all) {
                if (used.contains(c) || !allowed(c, kinds) || without.contains(c.id)) continue;
                float way = way(c, a, b), far = c.fit(wish);
                if (way < 0.03f || way > 0.97f || far >= least) continue;
                least = far;
                best = c;
            }
            if (best != null) {
                used.add(best);
                between.add(best);
            }
        }
        between.sort(Comparator.comparingDouble(c -> way(c, a, b)));
        between.addFirst(from);
        between.add(to);
        return between;
    }

    /** How far a block is on the way between two colors, from 0 to 1. */
    private static float way(Tone c, float[] a, float[] b) {
        float dl = b[0] - a[0], da = b[1] - a[1], db = b[2] - a[2], length = dl * dl + da * da + db * db;
        return length < 1e-6f ? 0 : ((c.light - a[0]) * dl + (c.a - a[1]) * da + (c.b - a[2]) * db) / length;
    }

    // ---------- colors ----------

    private static double linear(int c) {
        double v = (c & 255) / 255.0;
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    private static int byteOf(double v) {
        double s = v <= 0.0031308 ? v * 12.92 : 1.055 * Math.pow(v, 1 / 2.4) - 0.055;
        return (int) Math.round(255 * Math.clamp(s, 0.0, 1.0));
    }

    /** Oklab of a normal color. */
    public static float[] lab(int rgb) {
        return lab(linear(rgb >> 16), linear(rgb >> 8), linear(rgb));
    }

    private static float[] lab(double r, double g, double b) {
        double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
        double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
        double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
        return new float[]{(float) (0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s),
                (float) (1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s),
                (float) (0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s)};
    }

    /** The normal color of an Oklab color. */
    public static int rgb(float light, float a, float b) {
        double l = Math.pow(light + 0.3963377774 * a + 0.2158037573 * b, 3);
        double m = Math.pow(light - 0.1055613458 * a - 0.0638541728 * b, 3);
        double s = Math.pow(light - 0.0894841775 * a - 1.2914855480 * b, 3);
        return byteOf(4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s) << 16
                | byteOf(-1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s) << 8
                | byteOf(-0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s);
    }
}
