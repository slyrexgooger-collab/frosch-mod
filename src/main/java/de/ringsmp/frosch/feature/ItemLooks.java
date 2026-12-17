package de.ringsmp.frosch.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.ringsmp.frosch.FroschConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.IdentityHashMap;
import java.util.Map;

/** Own size and position per item: on the ground and in your hand. Only changes how it looks for you. */
public final class ItemLooks {
    /** Added to ItemStackRenderState by a mixin. */
    public interface Holder {
        void frosch$setItem(Item item);
    }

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
}
