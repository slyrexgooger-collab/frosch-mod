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
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Hands painted models to the game. In the world it leaves out what nobody can see: half of all sides look away from the camera. */
public final class Ink {
    public static final Identifier SHEET = FroschClient.id("textures/cosmetic/sheet.png");
    private static final int FULL_LIGHT = 15728880;
    /** Boxes are shaded by the game. Everything see-through uses the material of the breeze, because the game does not shade that one: flat pictures would be dark from one side. */
    private static final RenderType BOXES = RenderTypes.entityCutout(SHEET), GLASS = RenderTypes.breezeWind(SHEET, 0, 0);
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
    /** Walking shakes the camera this far, in blocks. A side that is seen almost from its edge is therefore always drawn. */
    private static final float SHAKE = 0.15f;

    private Ink() {
    }

    static void submit(PoseStack pose, SubmitNodeCollector out, int light, Brush b) {
        Brush.Faces solid = b.faces[Brush.SOLID], glass = b.faces[Brush.GLASS], glow = b.faces[Brush.GLOW];
        if (solid.count > 0) out.submitCustomGeometry(pose, BOXES, (at, v) -> surfaces(at, v, solid, light, false));
        if (glass.count > 0) out.submitCustomGeometry(pose, GLASS, (at, v) -> surfaces(at, v, glass, light, true));
        if (glow.count > 0) out.submitCustomGeometry(pose, LIGHT, (at, v) -> light(at, v, glow));
    }

    /** Where the camera is, seen from the model. Null in the menu: the figure there is drawn without perspective. */
    private static Vector3f camera(Matrix4f m) {
        // not originAffine: that one forgets to divide by the size
        return RenderSystem.getProjectionType() == ProjectionType.PERSPECTIVE ? m.invertAffine(new Matrix4f()).getTranslation(new Vector3f()) : null;
    }

    /** How far the camera shakes, in the measure of the model. */
    private static float shake(Matrix4f m) {
        return SHAKE / (float) Math.sqrt(m.m00() * m.m00() + m.m01() * m.m01() + m.m02() * m.m02());
    }

    private static void surfaces(PoseStack.Pose at, VertexConsumer v, Brush.Faces f, int light, boolean shade) {
        Matrix4f m = at.pose();
        Vector3f p = new Vector3f(), n = new Vector3f(), camera = camera(m);
        float shake = shake(m);
        float[] a = f.at;
        for (int i = 0; i < f.count; i++) {
            float x = f.plane[i * 4], y = f.plane[i * 4 + 1], z = f.plane[i * 4 + 2];
            if (camera != null && f.closed[i] && x * camera.x + y * camera.y + z * camera.z < f.plane[i * 4 + 3] - shake) continue;
            boolean bright = f.bright[i], round = f.round[i] && !bright;
            // things that shine are lit from above, no matter how they are turned
            if (bright) at.transformNormal(0, 1, 0, n);
            else at.transformNormal(x, y, z, n);
            float l = !shade || bright ? 1 : shade(n);
            // counterclockwise: the game looks at the order of the corners to find out which side it has to light
            for (int k = i * 4 + 3; k >= i * 4; k--) {
                int o = k * 5;
                if (round) {
                    at.transformNormal(f.normal[k * 3], f.normal[k * 3 + 1], f.normal[k * 3 + 2], n);
                    if (shade) l = shade(n);
                }
                m.transformPosition(a[o], a[o + 1], a[o + 2], p);
                v.addVertex(p.x, p.y, p.z, l < 1 ? Curves.shade(f.color[k], l) : f.color[k], a[o + 3], a[o + 4], OverlayTexture.NO_OVERLAY, bright ? FULL_LIGHT : light, n.x, n.y, n.z);
            }
        }
    }

    /** How bright a see-through surface is, close to what the game does with solid ones. */
    private static float shade(Vector3f n) {
        return Math.min(1, 0.4f + 0.96f * Math.abs(n.y) + 0.6f * Math.abs(0.16f * n.x - 0.57f * n.z));
    }

    /** Light is made of triangles, and the game skips the ones seen from behind: each gets the order of corners the camera needs. */
    private static void light(PoseStack.Pose at, VertexConsumer v, Brush.Faces f) {
        Matrix4f m = at.pose();
        Vector3f[] p = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
        Vector3f camera = camera(m);
        float shake = shake(m);
        for (int i = 0; i < f.count; i++) {
            int first = i * 20, color = i * 4;
            for (int k = 0; k < 4; k++) m.transformPosition(f.at[first + k * 5], f.at[first + k * 5 + 1], f.at[first + k * 5 + 2], p[k]);
            for (int k = 1; k < 3; k++) {
                int side = camera == null ? 0 : side(f.at, first, first + k * 5, first + k * 5 + 5, camera, shake);
                if (side >= 0) triangle(v, p, f.color, color, k, k + 1);
                if (side <= 0) triangle(v, p, f.color, color, k + 1, k);
            }
        }
    }

    /** How the camera c sees three corners: 1 = they go around counterclockwise, -1 = clockwise, 0 = too close to call. */
    private static int side(float[] a, int p, int q, int r, Vector3f c, float shake) {
        float x = a[p], y = a[p + 1], z = a[p + 2];
        float ax = a[q] - x, ay = a[q + 1] - y, az = a[q + 2] - z, bx = a[r] - x, by = a[r + 1] - y, bz = a[r + 2] - z;
        float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
        float d = nx * (c.x - x) + ny * (c.y - y) + nz * (c.z - z);
        return d * d <= shake * shake * (nx * nx + ny * ny + nz * nz) ? 0 : d > 0 ? 1 : -1;
    }

    private static void triangle(VertexConsumer v, Vector3f[] p, int[] colors, int first, int b, int c) {
        v.addVertex(p[0].x, p[0].y, p[0].z).setColor(colors[first]);
        v.addVertex(p[b].x, p[b].y, p[b].z).setColor(colors[first + b]);
        v.addVertex(p[c].x, p[c].y, p[c].z).setColor(colors[first + c]);
    }
}
