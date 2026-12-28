package de.slyrex.frosch.cosmetic;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.feature.Performance;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Arrays;

/** Hands painted models to the game. In the world it leaves out what nobody can see: half of all sides look away from the camera. */
public final class Ink {
    public static final Identifier SHEET = FroschClient.id("textures/cosmetic/sheet.png");
    private static final int FULL_LIGHT = 15728880;
    /** Like the light of the dragon, but without a depth: since 26.2 the game writes one, and then even the faint edge of a glow hides the clouds and everything see-through behind it. */
    private static final RenderType LIGHT = RenderType.create("frosch_light", RenderSetup.builder(stage -> stage != null
            ? RenderPipelines.additiveVisualEffect(new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.TRIANGLES, stage))
            : RenderPipelines.dynamicPipeline("light", "frosch_light", n -> RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(FroschClient.id("pipeline/light"))
            .withVertexShader("core/rendertype_lightning")
            .withFragmentShader("core/rendertype_lightning")
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withDepthStencilState(new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), false))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build())).createRenderSetup());
    /** For {@link Brush#SOLID}, {@link Brush#GLASS} and {@link Brush#GLOW}. Boxes are shaded by the game. Everything see-through uses the material of the breeze, because the game does not shade that one: flat pictures would be dark from one side. */
    private static final RenderType[] LAYERS = {RenderTypes.entityCutout(SHEET), RenderTypes.breezeWind(SHEET, 0, 0), LIGHT};
    /** Walking shakes the camera this far, in blocks. A side that is seen almost from its edge is therefore always drawn. */
    private static final float SHAKE = 0.15f;
    /** Numbers of a place: where x, y and z go and where 0 is, then where directions go. */
    private static final int PLACE = 12 + 9;

    /** Everything that is worn in one picture of the world. The game gets it in one go, a hundred small pieces would be more work for it. */
    private static final class Batch {
        float[] places = new float[64 * PLACE];
        Brush[] brushes = new Brush[64];
        int[] lights = new int[64];
        boolean[] own = new boolean[64];
        int count;

        void add(PoseStack.Pose at, int light, Brush b, boolean mine) {
            if (count == lights.length) {
                places = Arrays.copyOf(places, count * 2 * PLACE);
                brushes = Arrays.copyOf(brushes, count * 2);
                lights = Arrays.copyOf(lights, count * 2);
                own = Arrays.copyOf(own, count * 2);
            }
            keep(at, places, count * PLACE);
            brushes[count] = b;
            lights[count] = light;
            own[count++] = mine;
        }

        boolean has(int layer) {
            for (int i = 0; i < count; i++) if (brushes[i].faces[layer].count > 0) return true;
            return false;
        }

        void draw(int layer, VertexConsumer v) {
            long from = Performance.start();
            boolean mine = false;
            for (int i = 0; i < count; i++) {
                if (own[i] != mine) {
                    from = Performance.next(mine ? Performance.YOURS : Performance.OTHERS, from);
                    mine = own[i];
                }
                Ink.draw(layer, places, i * PLACE, v, brushes[i].faces[layer], lights[i]);
            }
            Performance.stop(mine ? Performance.YOURS : Performance.OTHERS, from);
        }

        void clear() {
            Arrays.fill(brushes, 0, count, null);
            count = 0;
        }
    }

    /** They take turns, because shaders may ask for a second picture before the first one is drawn. */
    private static final Batch[] BATCHES = {new Batch(), new Batch(), new Batch(), new Batch()};
    private static final float[] HERE = new float[PLACE], SPOTS = new float[4 * 3];
    private static int turn;
    /** Collects what belongs to the picture of the world that is being made, or null: in the menu everything is drawn on its own. */
    private static Batch open;

    private Ink() {
    }

    /** True while the players of the world are drawn, and not a figure in a menu. */
    static boolean inWorld() {
        return open != null;
    }

    /** Called before the players of the world are drawn. */
    public static void begin() {
        open = BATCHES[turn++ & BATCHES.length - 1];
        open.clear();
    }

    /** Called after them. */
    public static void end(PoseStack pose, SubmitNodeCollector out) {
        Batch all = open;
        open = null;
        if (all == null || all.count == 0) return;
        for (int i = 0; i < LAYERS.length; i++) {
            int layer = i;
            // the order is said, because the game mixes up the kinds: glass that comes first would hide what is behind it
            if (all.has(layer)) out.order(layer).submitCustomGeometry(pose, LAYERS[layer], (at, v) -> all.draw(layer, v));
        }
    }

    /** own: it belongs to the player, not to somebody else. */
    static void submit(PoseStack pose, SubmitNodeCollector out, int light, Brush b, boolean own) {
        if (open != null) {
            open.add(pose.last(), light, b, own);
            return;
        }
        for (int i = 0; i < LAYERS.length; i++) {
            int layer = i;
            Brush.Faces f = b.faces[layer];
            if (f.count > 0) out.order(layer).submitCustomGeometry(pose, LAYERS[layer], (at, v) -> {
                keep(at, HERE, 0);
                draw(layer, HERE, 0, v, f, light);
            });
        }
    }

    private static void keep(PoseStack.Pose at, float[] p, int o) {
        Matrix4f m = at.pose();
        Matrix3f n = at.normal();
        p[o] = m.m00();
        p[o + 1] = m.m01();
        p[o + 2] = m.m02();
        p[o + 3] = m.m10();
        p[o + 4] = m.m11();
        p[o + 5] = m.m12();
        p[o + 6] = m.m20();
        p[o + 7] = m.m21();
        p[o + 8] = m.m22();
        p[o + 9] = m.m30();
        p[o + 10] = m.m31();
        p[o + 11] = m.m32();
        p[o + 12] = n.m00();
        p[o + 13] = n.m01();
        p[o + 14] = n.m02();
        p[o + 15] = n.m10();
        p[o + 16] = n.m11();
        p[o + 17] = n.m12();
        p[o + 18] = n.m20();
        p[o + 19] = n.m21();
        p[o + 20] = n.m22();
    }

    /** Only the world has perspective. The figure in the menu is drawn without it, there every side is drawn. */
    private static boolean world() {
        return RenderSystem.getProjectionType() == ProjectionType.PERSPECTIVE;
    }

    private static void draw(int layer, float[] place, int o, VertexConsumer v, Brush.Faces f, int light) {
        if (layer == Brush.GLOW) light(place, o, v, f);
        else surfaces(place, o, v, f, light, layer == Brush.GLASS);
    }

    /** This runs for every side of everything in every picture, so it works with single numbers and makes no objects. */
    private static void surfaces(float[] p, int o, VertexConsumer v, Brush.Faces f, int light, boolean shade) {
        float xx = p[o], xy = p[o + 1], xz = p[o + 2], yx = p[o + 3], yy = p[o + 4], yz = p[o + 5], zx = p[o + 6], zy = p[o + 7], zz = p[o + 8];
        float ox = p[o + 9], oy = p[o + 10], oz = p[o + 11];
        float ax = p[o + 12], ay = p[o + 13], az = p[o + 14], bx = p[o + 15], by = p[o + 16], bz = p[o + 17], cx = p[o + 18], cy = p[o + 19], cz = p[o + 20];
        // the camera is at 0, 0, 0; this is where it is seen from the model, and how far it shakes there
        float size = xx * xx + xy * xy + xz * xz, eyeX = 0, eyeY = 0, eyeZ = 0, shake = Float.POSITIVE_INFINITY;
        if (world()) {
            eyeX = -(xx * ox + xy * oy + xz * oz) / size;
            eyeY = -(yx * ox + yy * oy + yz * oz) / size;
            eyeZ = -(zx * ox + zy * oy + zz * oz) / size;
            shake = SHAKE / (float) Math.sqrt(size);
        }
        float[] at = f.at, plane = f.plane, normal = f.normal;
        int[] color = f.color;
        for (int i = 0; i < f.count; i++) {
            int k = i * 4;
            float nx = plane[k], ny = plane[k + 1], nz = plane[k + 2];
            if (f.closed[i] && nx * eyeX + ny * eyeY + nz * eyeZ < plane[k + 3] - shake) continue;
            boolean bright = f.bright[i], round = f.round[i] && !bright;
            // things that shine are lit from above, no matter how they are turned
            float dx = bright ? bx : ax * nx + bx * ny + cx * nz, dy = bright ? by : ay * nx + by * ny + cy * nz, dz = bright ? bz : az * nx + bz * ny + cz * nz;
            float l = !shade || bright ? 1 : shade(dx, dy, dz);
            int lit = bright ? FULL_LIGHT : light;
            // counterclockwise: the game looks at the order of the corners to find out which side it has to light
            for (int q = k + 3; q >= k; q--) {
                if (round) {
                    int e = q * 3;
                    nx = normal[e];
                    ny = normal[e + 1];
                    nz = normal[e + 2];
                    dx = ax * nx + bx * ny + cx * nz;
                    dy = ay * nx + by * ny + cy * nz;
                    dz = az * nx + bz * ny + cz * nz;
                    if (shade) l = shade(dx, dy, dz);
                }
                int a = q * 5;
                float x = at[a], y = at[a + 1], z = at[a + 2];
                v.addVertex(ox + x * xx + y * yx + z * zx, oy + x * xy + y * yy + z * zy, oz + x * xz + y * yz + z * zz,
                        l < 1 ? Curves.shade(color[q], l) : color[q], at[a + 3], at[a + 4], OverlayTexture.NO_OVERLAY, lit, dx, dy, dz);
            }
        }
    }

    /** How bright a see-through surface is, close to what the game does with solid ones. */
    private static float shade(float x, float y, float z) {
        return Math.min(1, 0.4f + 0.96f * Math.abs(y) + 0.6f * Math.abs(0.16f * x - 0.57f * z));
    }

    /** Light is made of triangles, and the game skips the ones seen from behind: each gets the order of corners the camera needs. */
    private static void light(float[] p, int o, VertexConsumer v, Brush.Faces f) {
        boolean world = world();
        float[] at = f.at, s = SPOTS;
        for (int i = 0; i < f.count; i++) {
            for (int k = 0, a = i * 20; k < 12; k += 3, a += 5) {
                float x = at[a], y = at[a + 1], z = at[a + 2];
                s[k] = p[o + 9] + x * p[o] + y * p[o + 3] + z * p[o + 6];
                s[k + 1] = p[o + 10] + x * p[o + 1] + y * p[o + 4] + z * p[o + 7];
                s[k + 2] = p[o + 11] + x * p[o + 2] + y * p[o + 5] + z * p[o + 8];
            }
            for (int k = 1; k < 3; k++) {
                int side = world ? side(s, k * 3) : 0;
                if (side >= 0) triangle(v, s, f.color, i * 4, k, k + 1);
                if (side <= 0) triangle(v, s, f.color, i * 4, k + 1, k);
            }
        }
    }

    /** How the camera at 0, 0, 0 sees the first corner and two others: 1 = they go around counterclockwise, -1 = clockwise, 0 = too close to call. */
    private static int side(float[] s, int q) {
        float x = s[0], y = s[1], z = s[2];
        float ax = s[q] - x, ay = s[q + 1] - y, az = s[q + 2] - z, bx = s[q + 3] - x, by = s[q + 4] - y, bz = s[q + 5] - z;
        float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
        float d = -(nx * x + ny * y + nz * z);
        return d * d <= SHAKE * SHAKE * (nx * nx + ny * ny + nz * nz) ? 0 : d > 0 ? 1 : -1;
    }

    private static void triangle(VertexConsumer v, float[] s, int[] colors, int first, int b, int c) {
        v.addVertex(s[0], s[1], s[2]).setColor(colors[first]);
        v.addVertex(s[b * 3], s[b * 3 + 1], s[b * 3 + 2]).setColor(colors[first + b]);
        v.addVertex(s[c * 3], s[c * 3 + 1], s[c * 3 + 2]).setColor(colors[first + c]);
    }
}
