package de.slyrex.frosch.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.TagSettings;
import de.slyrex.frosch.feature.Performance;
import de.slyrex.frosch.phone.Tags;
import de.slyrex.frosch.ui.Anim;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Puts signs, colors and titles on the names above the players. The game decides who has a name and from
 * how far away it can be seen; only the own name is added, and only in the view from outside.
 */
public final class TagShow {
    /** Blocks for one dot of the letters. */
    private static final float DOT = 0.025f;
    /** The middle of the letters is this many dots below the top of the line. */
    private static final float MIDDLE = 3.5f;
    /** Size of the title above the name. */
    private static final float SMALL = 0.75f;
    private static final RenderStateDataKey<Name> NAME = RenderStateDataKey.create(() -> "froschmod name");
    private static final Map<UUID, Name> NAMES = new HashMap<>();
    private static final Name MENU = new Name();
    private static long cleaned;

    /** The name of one player, ready to be drawn. It is only made again when something has changed. */
    private static final class Name {
        final Brush sign = new Brush();
        Tag look;
        /** What the game would write, and what is written instead of it; both null for the own name without a look. */
        Component plain, text;
        FormattedCharSequence title;
        int titleColor;
        float titleWidth;
        boolean own, signed;
        long made, used;

        /** False if this name cannot have a look. */
        boolean make(Tag look, Component plain, String name, long wait) {
            long now = Anim.now();
            boolean same = look.equals(this.look) && plain.equals(this.plain);
            if (same && (!look.moves() || now - made < wait)) return text != null;
            Font font = Minecraft.getInstance().font;
            // not Anim.time(): that one stands still when the animations of the menu are off
            float t = Math.floorMod(now, 3_600_000_000_000L) / 1e9f;
            made = now;
            this.look = look;
            this.plain = plain;
            text = look.write(plain, name, t);
            if (text == null) return false;
            TagArt.paint(sign.clear(), look, font.width(text), t);
            if (same) return true;
            String above = TagArt.title(look.title());
            title = above.isEmpty() ? null : Component.literal(above).getVisualOrderText();
            titleWidth = title == null ? 0 : font.width(title);
            // dark letters are made for a bright sign, but the title stands in front of the sky
            int c = look.first(), bright = Math.max(c >> 16 & 255, Math.max(c >> 8 & 255, c & 255));
            titleColor = 0xFF000000 | Curves.mix(c, 0xFFFFFF, bright < 150 ? 0.85f : 0.45f);
            return true;
        }
    }

    private TagShow() {
    }

    private static TagSettings settings() {
        return FroschConfig.get().tag;
    }

    /** Called for every player that will be drawn. */
    public static void dress(AbstractClientPlayer player, AvatarRenderState s, float partial) {
        TagSettings c = settings();
        if (c.none) s.nameTag = s.scoreText = null;
        if (c.none || s.isInvisible || s.isSpectator) return;
        boolean own = player == Minecraft.getInstance().player;
        if (own ? !c.own : s.nameTag == null) return;
        // the hat moves it up later
        if (own) s.nameTagAttachment = player.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, player.getYRot(partial));
        // who sneaks wants to hide
        Tag look = s.isDiscrete ? null : own ? c.on ? Tag.mine() : null : c.others ? Tags.of(player.getUUID()) : null;
        if (look == null && !own) return;
        long now = Anim.now();
        Name name = NAMES.computeIfAbsent(player.getUUID(), id -> new Name());
        name.used = now;
        name.own = own;
        Component plain = own ? player.getDisplayName() : s.nameTag;
        double far = Math.sqrt(s.distanceToCameraSq);
        if (look == null || !name.make(look, plain, player.getGameProfile().name(), own ? Performance.ownPause() : CosmeticLayer.pause(far, 0))) {
            if (!own) return;
            name.text = plain;
            name.look = null;
        }
        name.signed = name.look != null && far <= Performance.limits().distance();
        s.setData(NAME, name);
        if (now - cleaned > 10_000_000_000L) {
            cleaned = now;
            NAMES.values().removeIf(n -> now - n.used > 5_000_000_000L);
        }
    }

    /** How far the hat of the figure in the menu pushes the name up, in blocks. */
    public static float high(Outfit outfit) {
        return CosmeticLayer.overHat(outfit, 1);
    }

    /** How wide the sign above the figure in the menu is, in blocks. */
    public static float wide() {
        return MENU.look == null ? 0 : (Minecraft.getInstance().font.width(MENU.text) + 2 * TagArt.plate(MENU.look.plate()).side() + 8) * DOT;
    }

    /** The figure of the menu shows a look. */
    public static void dress(AvatarRenderState s, Tag look, Outfit outfit) {
        AbstractClientPlayer me = Minecraft.getInstance().player;
        if (me == null || !MENU.make(look, Component.literal(me.getGameProfile().name()), me.getGameProfile().name(), 0)) return;
        MENU.own = false;
        MENU.signed = true;
        s.nameTag = MENU.text;
        s.nameTagAttachment = new Vec3(0, 1.8f + high(outfit), 0);
        s.isDiscrete = false;
        s.setData(NAME, MENU);
    }

    /** Called right before the game draws a name. The pose is taken back afterwards. */
    public static void before(AvatarRenderState s, PoseStack pose, SubmitNodeCollector out, Quaternionf camera) {
        pose.pushPose();
        Name name = s.getData(NAME);
        if (name != null && name.own) {
            // not above the small figure in the inventory
            if (!Ink.inWorld() || Minecraft.getInstance().gui.hud.isHidden()) {
                s.nameTagAttachment = null;
                return;
            }
            s.nameTag = name.text;
        }
        Vec3 at = s.nameTagAttachment;
        if (s.nameTag == null || at == null) return;
        float size = Ink.inWorld() ? settings().size / 100f : 1;
        if (size != 1) {
            pose.translate(at.x, at.y + 0.5, at.z);
            pose.scale(size, size, size);
            pose.translate(-at.x, -at.y - 0.5, -at.z);
        }
        if (name == null || name.look == null) return;
        s.nameTag = name.text;
        if (name.signed) sign(name, s, pose, out, camera, at);
    }

    private static void sign(Name name, AvatarRenderState s, PoseStack pose, SubmitNodeCollector out, Quaternionf camera, Vec3 at) {
        long from = Performance.start();
        // at least as bright as the letters
        int light = Math.max(s.lightCoords >> 20 & 15, 2) << 20 | Math.max(s.lightCoords >> 4 & 15, 2) << 4;
        pose.pushPose();
        // the number of a server between the name and the head pushes the name up
        pose.translate(at.x, at.y + 0.5 + (s.scoreText == null ? 0 : 9 * 1.15f * DOT), at.z);
        Matrix3f up = new Matrix3f(pose.last().normal()).rotateX((float) Math.PI / -2);
        pose.mulPose(camera);
        // far away the layers need more room, or they flicker
        float deep = Math.max(1, (float) Math.sqrt(s.distanceToCameraSq) / 10);
        pose.scale(DOT, DOT, DOT * deep);
        pose.translate(0, -MIDDLE, 0);
        // lit from above, no matter from where somebody looks at it
        pose.last().normal().set(up);
        Ink.submit(pose, out, light, name.sign, name.own);
        if (name.title != null) {
            pose.translate(0, TagArt.plate(name.look.plate()).top() + 1.5f + 8 * SMALL, 0);
            pose.scale(SMALL, -SMALL, SMALL);
            out.submitText(pose, -name.titleWidth / 2, 0, name.title, false, Font.DisplayMode.NORMAL, light, name.titleColor, 0, 0xFF000000 | Curves.shade(name.titleColor, 0.2f));
        }
        pose.popPose();
        Performance.stop(name.own ? Performance.YOURS : Performance.OTHERS, from);
    }
}
