package de.slyrex.frosch.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.slyrex.frosch.FroschConfig;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;

import java.util.IdentityHashMap;
import java.util.Map;

/** Own size and position per item: on the ground and in your hand. Only changes how it looks for you. */
public final class ItemLooks {
    /** Added to ItemStackRenderState by a mixin. */
    public interface Holder {
        void frosch$setItem(Item item);
    }

    private record Drop(Item item, boolean falls) {
    }

    private static final RenderStateDataKey<Drop> DROP = RenderStateDataKey.create(() -> "froschmod dropped item");
    private static Map<Item, FroschConfig.ItemLook> byItem;

    private ItemLooks() {
    }

    /** Call after a setting changed. */
    public static void changed() {
        byItem = null;
    }

    public static FroschConfig.ItemLook get(Item item) {
        Map<Item, FroschConfig.ItemLook> m = byItem;
        if (m == null) {
            m = new IdentityHashMap<>();
            for (var e : FroschConfig.get().itemLooks.entrySet()) {
                Identifier id = Identifier.tryParse(e.getKey());
                if (id != null && e.getValue() != null && !e.getValue().isDefault()) {
                    Item i = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
                    if (i != null) m.put(i, e.getValue());
                }
            }
            byItem = m;
        }
        return m.get(item);
    }

    /** Pushes the pose and moves it; returns false (nothing pushed) if this item and view have no own look. */
    public static boolean apply(Item item, ItemDisplayContext ctx, PoseStack pose) {
        if (item == null) return false;
        FroschConfig.ItemLook l = get(item);
        if (l == null) return false;
        if (ctx == ItemDisplayContext.GROUND) {
            if (l.ground == 100) return false;
            pose.pushPose();
            float s = l.ground / 100f;
            pose.scale(s, s, s);
            return true;
        }
        if (ctx != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND && ctx != ItemDisplayContext.FIRST_PERSON_LEFT_HAND) return false;
        if (l.hand == 100 && l.handX == 0 && l.handY == 0 && l.handZ == 0 && l.tiltX == 0 && l.tiltY == 0 && l.tiltZ == 0) return false;
        // the left hand is a mirror of the right one
        int side = ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -1 : 1;
        pose.pushPose();
        pose.translate(side * l.handX / 100f, l.handY / 100f, l.handZ / 100f);
        pose.mulPose(Axis.XP.rotationDegrees(l.tiltX));
        pose.mulPose(Axis.YP.rotationDegrees(side * l.tiltY));
        pose.mulPose(Axis.ZP.rotationDegrees(side * l.tiltZ));
        float s = l.hand / 100f;
        pose.scale(s, s, s);
        return true;
    }

    // ---------- lying on the ground ----------

    /** Remembers which item it is and if it is falling right now. */
    public static void remember(ItemEntity item, ItemEntityRenderState state) {
        state.setData(DROP, new Drop(item.getItem().getItem(), !item.onGround() && !item.isInWater()));
    }

    /** Puts a dropped item flat on the ground, without floating and turning. While it falls it tumbles. */
    public static void lay(PoseStack pose, ItemEntityRenderState s, AABB box) {
        Drop d = s.getData(DROP);
        // back to the place of the item: Minecraft has already lifted and turned it
        pose.popPose();
        pose.pushPose();
        FroschConfig.ItemLook look = d == null ? null : get(d.item);
        float size = look == null ? 1 : look.ground / 100f, thick = (float) box.getZsize();
        // blocks stand on the ground, everything flat lies on its back
        boolean thin = thick <= 0.0625f, flat = thin || thick < 0.4f * box.getYsize();
        double low = flat ? box.minZ : box.minY, high = flat ? box.maxZ : box.maxY;
        pose.mulPose(Axis.YP.rotation(s.bobOffset * 7));
        // Minecraft puts a stack of thin items around the middle
        pose.translate(0, 0.006 - low * size + (thin ? 0.75 * thick * (s.count - 1) : 0), 0);
        if (d != null && d.falls) tumble(pose, s, (float) (low + high) / 2 * size);
        if (!flat) return;
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.translate(0, -(box.minY + box.maxY) / 2 * size, 0);
    }

    /** Turns around a point this far above the ground. */
    private static void tumble(PoseStack pose, ItemEntityRenderState s, float middle) {
        pose.translate(0, middle + 0.12f, 0);
        pose.mulPose(Axis.XP.rotationDegrees(s.ageInTicks * 23));
        pose.mulPose(Axis.ZP.rotationDegrees(s.ageInTicks * 9 + s.bobOffset * 50));
        pose.translate(0, -middle, 0);
    }
}
