package de.slyrex.frosch.ui;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.ArrayDeque;
import java.util.Arrays;

/** Many quads (shapes, letters, icons) handed to Minecraft as one menu element. */
record Batch(Store store, int count, TextureSetup textureSetup, ScreenRectangle scissorArea, ScreenRectangle bounds)
        implements GuiElementRenderState {
    /** Room for corners: x, y, u, v and a color each. It is used again as soon as the game has read it, otherwise a full page leaves 200 MB of garbage every second. */
    static final class Store {
        private static final ArrayDeque<Store> FREE = new ArrayDeque<>();
        float[] at = new float[1 << 10];
        int[] color = new int[1 << 8];
        private boolean free;

        static Store take() {
            Store s = FREE.poll();
            if (s == null) return new Store();
            s.free = false;
            return s;
        }

        void grow() {
            at = Arrays.copyOf(at, at.length * 2);
            color = Arrays.copyOf(color, color.length * 2);
        }

        private void giveBack() {
            if (free || FREE.size() > 200) return;
            free = true;
            FREE.push(this);
        }
    }

    @Override
    public RenderPipeline pipeline() {
        return RenderPipelines.GUI_TEXTURED;
    }

    @Override
    public void buildVertices(VertexConsumer out) {
        float[] at = store.at;
        int[] color = store.color;
        for (int i = 0, k = 0; i < count; i++, k += 4) out.addVertex(at[k], at[k + 1], 0).setUv(at[k + 2], at[k + 3]).setColor(color[i]);
        store.giveBack();
    }
}
