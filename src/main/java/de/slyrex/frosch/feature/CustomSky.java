package de.slyrex.frosch.feature;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import de.slyrex.frosch.FroschClient;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Custom skies in the OptiFine format (optifine/sky/world0/skyN.properties), without OptiFine:
 * every layer is a sky box from a 3x2 picture that fades in and out over the day, turns with
 * the sun and is mixed in with one of the OptiFine blend modes. Read from the active resource
 * packs, so the crew sky packs (through the Frosch Mix) and the player's own sky packs both work.
 */
public final class CustomSky implements ResourceManagerReloadListener {
    private static final String DIR = "optifine/sky/world0/";
    private static final Pattern SKY_FILE = Pattern.compile("sky(\\d+)\\.properties");
    private static final String[] BLENDS = {"alpha", "add", "subtract", "multiply", "dodge", "burn", "screen", "overlay", "replace"};
    /** Made on first use, not while the mod starts. */
    private static final class Pipes {
        static final RenderPipeline[] ALL = {
                pipeline("alpha", BlendFunction.TRANSLUCENT),
                pipeline("add", new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE)),
                pipeline("subtract", new BlendFunction(BlendFactor.ONE_MINUS_DST_COLOR, BlendFactor.ZERO)),
                pipeline("multiply", new BlendFunction(BlendFactor.DST_COLOR, BlendFactor.ONE_MINUS_SRC_ALPHA)),
                pipeline("dodge", new BlendFunction(BlendFactor.ONE, BlendFactor.ONE)),
                pipeline("burn", new BlendFunction(BlendFactor.ZERO, BlendFactor.ONE_MINUS_SRC_COLOR)),
                pipeline("screen", new BlendFunction(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_COLOR)),
                pipeline("overlay", new BlendFunction(BlendFactor.DST_COLOR, BlendFactor.SRC_COLOR)),
        };
    }

    /** One sky box layer. Times are in ticks of the day (0 = 6:00). */
    private record Layer(SkyTexture tex, int blend, boolean fades, int startIn, int endIn, int startOut, int endOut,
                         boolean rotate, float speed, Vector3f axis, boolean clear, boolean rain, boolean thunder) {
        float brightness(int time, float rainLevel, float thunderLevel) {
            float w = 0;
            if (clear) w += 1 - rainLevel;
            if (rain) w += rainLevel - thunderLevel;
            if (thunder) w += thunderLevel;
            w = Math.max(0, Math.min(1, w));
            return w * (fades ? fade(time) : 1);
        }

        private float fade(int t) {
            if (between(t, startIn, endIn)) return ticks(t - startIn) / (float) Math.max(1, ticks(endIn - startIn));
            if (between(t, endIn, startOut)) return 1;
            if (between(t, startOut, endOut)) return 1 - ticks(t - startOut) / (float) Math.max(1, ticks(endOut - startOut));
            return 0;
        }

        private static boolean between(int t, int from, int to) {
            return from <= to ? t >= from && t <= to : t >= from || t <= to;
        }
    }

    private static List<Layer> layers = List.of();
    private static final List<SkyTexture> loaded = new ArrayList<>();
    /** Size of one side of the picture in pixels -> the box for it. */
    private static final Map<Integer, GpuBuffer> BOXES = new HashMap<>();

    public static void register() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(FroschClient.id("custom_sky"), new CustomSky());
    }

    // ---------- loading ----------

    @Override
    public void onResourceManagerReload(ResourceManager rm) {
        layers = List.of();
        for (SkyTexture t : loaded) t.close();
        loaded.clear();
        Map<Identifier, Resource> found = rm.listResources(DIR.substring(0, DIR.length() - 1), id -> SKY_FILE.matcher(fileName(id)).matches());
        List<Identifier> files = new ArrayList<>(found.keySet());
        files.removeIf(id -> !id.getNamespace().equals("minecraft") || !id.getPath().equals(DIR + fileName(id)));
        files.sort(Comparator.comparingInt(CustomSky::number));
        Map<String, SkyTexture> textures = new HashMap<>();
        List<Layer> result = new ArrayList<>();
        for (Identifier id : files) {
            try {
                Properties p = new Properties();
                try (InputStream in = found.get(id).open()) {
                    p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                }
                String src = source(p.getProperty("source"), number(id));
                if (!textures.containsKey(src)) textures.put(src, texture(rm, src));
                SkyTexture tex = textures.get(src);
                if (tex == null) continue;
                result.add(layer(p, tex));
            } catch (Exception e) {
                FroschClient.LOG.warn("Could not read the sky {}: {}", id, e.toString());
            }
        }
        layers = List.copyOf(result);
        if (!result.isEmpty()) FroschClient.LOG.info("Custom sky: {} layers, {} images", result.size(), loaded.size());
    }

    private static String fileName(Identifier id) {
        String p = id.getPath();
        return p.substring(p.lastIndexOf('/') + 1);
    }

    private static int number(Identifier id) {
        Matcher m = SKY_FILE.matcher(fileName(id));
        return m.matches() ? Integer.parseInt(m.group(1)) : Integer.MAX_VALUE;
    }

    /**
     * OptiFine paths: "./x" next to the file, "~/x" under optifine/, else from assets/minecraft/. A picture
     * in another folder of assets/ ("skybox:day.png") becomes "../skybox/day.png".
     */
    static String source(String s, int n) {
        if (s == null || s.isBlank()) return DIR + "sky" + n + ".png";
        s = s.trim().replace('\\', '/');
        if (s.startsWith("minecraft:")) s = s.substring(10);
        int colon = s.indexOf(':');
        if (colon > 0) s = "../" + s.substring(0, colon) + "/" + s.substring(colon + 1);
        if (s.startsWith("assets/minecraft/")) s = s.substring(17);
        if (s.startsWith("./")) s = DIR + s.substring(2);
        else if (s.startsWith("~/")) s = "optifine/" + s.substring(2);
        else if (s.startsWith("/")) s = s.substring(1);
        else if (!s.contains("/")) s = DIR + s; // a bare name: next to the file
        if (!s.endsWith(".png")) s += ".png";
        return s;
    }

    private static SkyTexture texture(ResourceManager rm, String path) {
        int slash = path.indexOf('/', 3);
        Identifier id = path.startsWith("../") ? Identifier.tryBuild(path.substring(3, slash), path.substring(slash + 1)) : Identifier.tryBuild("minecraft", path);
        if (id == null) return null;
        Resource r = rm.getResource(id).orElse(null);
        if (r == null) {
            FroschClient.LOG.warn("Sky image missing: {}", path);
            return null;
        }
        try (InputStream in = r.open()) {
            byte[] data = in.readAllBytes();
            NativeImage img = isPng(data) ? NativeImage.read(data) : decode(data);
            if (img == null) return null;
            SkyTexture t = new SkyTexture(img, 0);
            loaded.add(t);
            return t;
        } catch (Exception e) {
            FroschClient.LOG.warn("Could not read the sky image {}: {}", path, e.toString());
            return null;
        }
    }

    private static boolean isPng(byte[] d) {
        return d.length > 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G';
    }

    /** The crew skies are stored as JPEG to keep the mod small; the game only reads PNG. */
    private static NativeImage decode(byte[] data) throws java.io.IOException {
        BufferedImage b = ImageIO.read(new ByteArrayInputStream(data));
        if (b == null) return null;
        int w = b.getWidth(), h = b.getHeight();
        int[] px = b.getRGB(0, 0, w, h, null, 0, w);
        NativeImage img = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) img.setPixel(x, y, px[y * w + x]);
        }
        return img;
    }

    /** The lower half of a sky picture (the views to the sides, one band), w pixels wide: for the mixer. */
    public static NativeImage panorama(byte[] data, int w) throws java.io.IOException {
        BufferedImage b = ImageIO.read(new ByteArrayInputStream(data));
        if (b == null) return null;
        int h = Math.max(1, w * (b.getHeight() / 2) / b.getWidth());
        BufferedImage s = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = s.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(b, 0, 0, w, h, 0, b.getHeight() / 2, b.getWidth(), b.getHeight(), null);
        g.dispose();
        NativeImage img = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) img.setPixel(x, y, s.getRGB(x, y) | 0xFF000000);
        }
        return img;
    }

    private static Layer layer(Properties p, SkyTexture tex) {
        int blend = List.of(BLENDS).indexOf(p.getProperty("blend", "add").trim().toLowerCase(Locale.ROOT));
        if (blend < 0 || blend == 8) blend = 0; // replace: a soft alpha fade looks better than a hard switch
        Integer startIn = time(p.getProperty("startFadeIn")), endIn = time(p.getProperty("endFadeIn"));
        Integer startOut = time(p.getProperty("startFadeOut")), endOut = time(p.getProperty("endFadeOut"));
        boolean fades = startIn != null && endIn != null && (startOut != null || endOut != null);
        int si = 0, ei = 0, so = 0, eo = 0;
        if (fades) {
            si = startIn;
            ei = endIn;
            int len = ticks(ei - si);
            so = startOut != null ? startOut : ticks(endOut - len);
            eo = endOut != null ? endOut : ticks(so + len);
        }
        String weather = p.getProperty("weather", "clear").toLowerCase(Locale.ROOT);
        Vector3f axis = axis(p.getProperty("axis"));
        float speed = 1;
        try {
            speed = Float.parseFloat(p.getProperty("speed", "1").trim());
        } catch (NumberFormatException ignored) {
            // keep 1
        }
        return new Layer(tex, blend, fades, si, ei, so, eo, !"false".equalsIgnoreCase(p.getProperty("rotate", "true").trim()),
                speed, axis, weather.contains("clear"), weather.contains("rain"), weather.contains("thunder"));
    }

    /** "hh:mm" to ticks of the day, like OptiFine: 6:00 is tick 0. */
    private static Integer time(String s) {
        if (s == null) return null;
        String[] hm = s.trim().split(":");
        try {
            int h = Integer.parseInt(hm[0].trim()), m = hm.length > 1 ? Integer.parseInt(hm[1].trim()) : 0;
            return ticks(h * 1000 + m * 1000 / 60 - 6000);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static int ticks(int t) {
        return Math.floorMod(t, 24000);
    }

    /** OptiFine's axis "x y z" in sky box space; the default 0 0 1 turns with the sun. */
    private static Vector3f axis(String s) {
        Vector3f def = new Vector3f(1, 0, 0);
        if (s == null) return def;
        String[] v = s.trim().split("\\s+");
        if (v.length != 3) return def;
        try {
            float x = Float.parseFloat(v[0]), y = Float.parseFloat(v[1]), z = Float.parseFloat(v[2]);
            if (x * x + y * y + z * z < 1e-5f) return def;
            return new Vector3f(z, y, -x).normalize();
        } catch (NumberFormatException e) {
            return def;
        }
    }

    // ---------- drawing ----------

    private static RenderPipeline pipeline(String name, BlendFunction blend) {
        return RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
                .withLocation(FroschClient.id("pipeline/sky_" + name))
                .withVertexShader("core/position_tex_color")
                .withFragmentShader("core/position_tex_color")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withColorTargetState(new ColorTargetState(blend))
                .withCull(false)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .build());
    }

    /** Draws the layers; called before the sun, moon and stars. */
    public static void render(float sunAngle) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float rain = level.getRainLevel(pt), thunder = level.getThunderLevel(pt);
        long dayTime = level.getOverworldClockTime();
        int time = (int) Math.floorMod(dayTime, 24000L);
        float painted = PaintedSky.strength(time, rain);
        long day = Math.floorDiv(dayTime + 18000L, 24000L);
        for (Layer l : painted > 0.99f ? List.<Layer>of() : layers) {
            float b = l.brightness(time, rain, thunder);
            if (b < 1e-4f) continue;
            Matrix4f turned = new Matrix4f();
            if (l.rotate()) {
                // a speed like 0.5 also moves the start a bit further every day, as in OptiFine
                double dayStart = l.speed() != Math.round(l.speed()) ? (day * (l.speed() % 1.0)) % 1.0 : 0;
                turned.rotate((float) (dayStart * Math.PI * 2 + sunAngle * l.speed()), l.axis());
            }
            draw(l.tex(), l.blend(), b, turned);
        }
        if (painted > 0.004f) PaintedSky.draw();
    }

    /** Draws one box around the player; b is how strong it is. */
    static void draw(SkyTexture tex, int blend, float b, Matrix4f turned) {
        GpuBuffer box = BOXES.computeIfAbsent(tex.side, CustomSky::buildBox);
        RenderSystem.AutoStorageIndexBuffer seq = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        GpuBuffer indices = seq.getBuffer(36);
        GpuTextureView color = Minecraft.getInstance().gameRenderer.mainRenderTarget().getColorTextureView();
        GpuTextureView depth = Minecraft.getInstance().gameRenderer.mainRenderTarget().getDepthTextureView();
        Matrix4f mv = RenderSystem.getModelViewMatrixCopy().rotateY((float) Math.toRadians(-90)).mul(turned);
        Vector4f mod = switch (blend) {
            case 0, 1 -> new Vector4f(1, 1, 1, b);
            case 3 -> new Vector4f(b, b, b, b);
            default -> new Vector4f(b, b, b, 1);
        };
        GpuBufferSlice transform = RenderSystem.getDynamicUniforms().writeTransform(mv, mod, new Vector3f(), new Matrix4f());
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "Frosch sky", color, Optional.empty(), depth, OptionalDouble.empty())) {
            pass.setPipeline(Pipes.ALL[blend]);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transform);
            pass.bindTexture("Sampler0", tex.getTextureView(), tex.getSampler());
            pass.setVertexBuffer(0, box.slice());
            pass.setIndexBuffer(indices, seq.type());
            pass.drawIndexed(36, 1, 0, 0, 0);
        }
    }

    /** How the parts of the picture are turned: each one lies flat under the player before that. */
    static Matrix4f[] sides() {
        float q = (float) (Math.PI / 2);
        Matrix4f m = new Matrix4f().rotationX(q).rotateZ(-q);
        return new Matrix4f[]{new Matrix4f(m).rotateX(-q), new Matrix4f(m).rotateX(q), new Matrix4f(m).rotateZ(2 * q), new Matrix4f(m).rotateZ(3 * q), new Matrix4f(m), new Matrix4f(m).rotateZ(q)};
    }

    /** The six sides of OptiFine's sky box, each a third by a half of the picture. */
    private static GpuBuffer buildBox(int size) {
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(24 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
            BufferBuilder b = new BufferBuilder(bytes, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            Matrix4f[] sides = sides();
            for (int i = 0; i < 6; i++) side(b, sides[i], i, size == 0 ? 0 : 0.5f / size);
            try (MeshData mesh = b.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "Frosch sky box", 40, mesh.vertexBuffer());
            }
        }
    }

    /** in is how far the picture starts inside of its part: painted skies stay away from the other parts, so that no line shows at the edges. */
    private static void side(BufferBuilder b, Matrix4f m, int side, float in) {
        float u1 = (side % 3 + in) / 3, v1 = (side / 3 + in) / 2, u2 = (side % 3 + 1 - in) / 3, v2 = (side / 3 + 1 - in) / 2;
        b.addVertex(m, -100, -100, -100).setUv(u1, v1).setColor(-1);
        b.addVertex(m, -100, -100, 100).setUv(u1, v2).setColor(-1);
        b.addVertex(m, 100, -100, 100).setUv(u2, v2).setColor(-1);
        b.addVertex(m, 100, -100, -100).setUv(u2, v1).setColor(-1);
    }

    /** A sky picture on the graphics card only: smooth and clamped, without a copy in memory. */
    static final class SkyTexture extends AbstractTexture {
        /** Size of one side in pixels when all pixels at its edge fit to the next side; 0 for the pictures of packs. */
        final int side;

        SkyTexture(NativeImage img, int side) {
            this.side = side;
            try (img) {
                GpuDevice device = RenderSystem.getDevice();
                texture = device.createTexture(() -> "frosch-sky", 5, GpuFormat.RGBA8_UNORM, img.getWidth(), img.getHeight(), 1, 1);
                textureView = device.createTextureView(texture);
                sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
                device.createCommandEncoder().writeToTexture(texture, img);
            }
        }
    }
}
