package de.slyrex.frosch.phone;

import de.slyrex.frosch.cosmetic.Emote;
import de.slyrex.frosch.cosmetic.EmoteLayer;
import de.slyrex.frosch.cosmetic.EmotePlay;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Outfits;
import de.slyrex.frosch.cosmetic.Rig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The front camera of a video call. It does not send pictures but how the player stands, looks and moves, and
 * what is around them: 14 bytes. The other computer draws the figure with its skin and cosmetics in front of that.
 */
public final class Selfie {
    private static final int SNEAKS = 1, WET = 2, RAIN = 4, INSIDE = 8;
    private static final int LENGTH = 14;

    /** The own picture. */
    static final Selfie MINE = new Selfie();
    private static long looked;

    private final Rig rig = new Rig();
    private volatile byte[] last;
    /** What is drawn moves softly to what came last. */
    private float turn, tilt, walk, swing, yaw;
    private boolean known;
    /** The emote: the number that came last, what is drawn, and since when. */
    private int number;
    private Emote emote;
    private long began;

    /** How the player is right now, or null without a world. */
    static byte[] write() {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        Level world = mc.level;
        if (p == null || world == null) return null;
        BlockPos feet = p.blockPosition(), below = feet.below();
        BlockState ground = world.getBlockState(below);
        int color = ground.isAir() ? 0x7A8A5A : ground.getMapColor(world, below).col;
        // plain grass is a very bright green on maps
        String dim = world.dimension().identifier().getPath();
        byte[] b = new byte[LENGTH];
        b[0] = Calls.POSE;
        b[1] = (byte) ((p.isCrouching() ? SNEAKS : 0) | (p.isInWater() ? WET : 0) | (world.isRainingAt(feet) ? RAIN : 0) | (world.canSeeSky(feet.above()) ? 0 : INSIDE));
        b[2] = (byte) Math.max(-60, Math.min(60, Math.round(Mth.wrapDegrees(p.getYHeadRot() - p.yBodyRot))));
        b[3] = (byte) Math.round(p.getXRot());
        b[4] = (byte) Math.min(100, Math.round(p.walkAnimation.speed() * 100));
        b[5] = (byte) Math.round(p.getSwingAnimation(1) * 100);
        b[6] = (byte) Math.round(Mth.wrapDegrees(p.getYRot()) / 360 * 256);
        b[7] = (byte) (dim.equals("the_nether") ? 1 : dim.equals("the_end") ? 2 : 0);
        b[8] = (byte) (Math.floorMod(world.getOverworldClockTime(), 24000L) / 100);
        b[9] = (byte) (color >> 16);
        b[10] = (byte) (color >> 8);
        b[11] = (byte) color;
        b[12] = (byte) world.getMaxLocalRawBrightness(feet);
        b[13] = (byte) Emote.number(EmotePlay.mine());
        return b;
    }

    /** Takes over what came from the server. from is the place of the kind. */
    void read(byte[] b, int from) {
        if (b.length - from < LENGTH) return;
        byte[] n = new byte[LENGTH];
        System.arraycopy(b, from, n, 0, LENGTH);
        last = n;
    }

    /** The own picture, the same way the others see it. */
    static void mine(float x1, float y1, float x2, float y2, float r) {
        long now = Anim.now();
        if (now - looked > 60_000_000) {
            looked = now;
            byte[] b = write();
            if (b != null) MINE.last = b;
        }
        MINE.draw(People.me(), x1, y1, x2, y2, r, Voice.speaks ? Voice.level : 0);
    }

    /** False until the first picture came. */
    boolean ready() {
        return last != null;
    }

    /** loud is how loud this person speaks: then the head moves a little. */
    void draw(String id, float x1, float y1, float x2, float y2, float r, float loud) {
        byte[] b = last;
        float w = x2 - x1, h = y2 - y1;
        if (b == null) {
            Gfx.round(x1, y1, x2, y2, r, r, 0xFF2B2F3A, 0xFF14161D);
            return;
        }
        float speed = 14;
        long me = System.identityHashCode(this);
        turn = Anim.to(me, b[2], speed);
        tilt = Anim.to(me + 1, b[3], speed);
        walk = Anim.to(me + 2, b[4] / 100f, 9);
        swing = Anim.to(me + 3, b[5] / 100f, 25);
        float to = (b[6] & 255) / 256f;
        yaw = known ? yaw + (to - yaw - Math.round(to - yaw)) * (1 - (float) Math.exp(-0.2f)) : to;
        known = true;
        if (number != (number = b[13] & 255) && number > 0) {
            emote = Emote.numbered(number);
            began = Anim.now();
        }
        float much = emote == null ? 0 : Anim.to(me + 4, number > 0 ? 1 : 0, 14);
        behind(b, x1, y1, x2, y2, r);

        Outfit outfit = id.equals(People.me()) ? Outfit.mine() : Outfits.of(People.uuid(id));
        boolean sneaks = (b[1] & SNEAKS) != 0;
        // the head is never wider than about two thirds of the picture
        float t = Anim.time(), nod = loud * 5 * (float) Math.sin(t * 13), high = Math.min(Math.max(h * 1.75f, w * 1.5f), w * 2.5f), up = 0.13f + 0.1f * Anim.clamp(h / w - 1.3f);
        Portrait.guest(People.skin(id), outfit, rig, s -> {
            s.bodyRot = 180 + 7 * (float) Math.sin(t * 0.7f);
            s.yRot = turn * 0.8f;
            s.xRot = tilt * 0.55f + nod;
            s.walkAnimationSpeed = Math.min(1, walk) * 0.7f;
            s.walkAnimationPos = Anim.seconds("selfie" + id, 4 + 9 * walk);
            s.swingAnimation = swing;
            s.isCrouching = sneaks;
            s.pose = sneaks ? Pose.CROUCHING : Pose.STANDING;
            rig.motion.speed = walk;
            if (much > 0.01f) EmoteLayer.dress(s, emote, (Anim.now() - began) / 1e9f, 0, 0, much);
        }, x1 + w / 2, y1 + h * up + high, high, 0.04f, new Portrait.Box(x1, y1, x2, y2));
        if ((b[1] & WET) != 0) Gfx.round(x1, y1, x2, y2, r, r, 0x402A6BD8, 0x552048A8);
    }

    /** The world behind the player, made of blocks in the colors that are there. */
    private void behind(byte[] b, float x1, float y1, float x2, float y2, float r) {
        float w = x2 - x1, h = y2 - y1, day = (b[8] & 255) * 100, light = b[12] / 15f;
        boolean inside = (b[1] & INSIDE) != 0, rain = (b[1] & RAIN) != 0;
        int dim = b[7], ground = 0xFF000000 | (b[9] & 255) << 16 | (b[10] & 255) << 8 | b[11] & 255, top, low;
        // 1 at noon, 0 at night, and how red the sky is
        float sun = Anim.clamp((float) Math.cos((day - 6000) / 24000 * 2 * Math.PI) * 1.6f + 0.55f), red = Anim.clamp(1 - Math.abs(sun - 0.45f) * 2.6f);
        if (dim == 1) {
            top = 0xFF2A0808;
            low = 0xFF8F2C12;
        } else if (dim == 2) {
            top = 0xFF0B0714;
            low = 0xFF33214B;
        } else if (inside) {
            top = Gfx.lerpColor(0xFF0B0C10, 0xFF4A4238, light);
            low = Gfx.lerpColor(0xFF15161B, 0xFF7A6A52, light);
        } else {
            top = Gfx.lerpColor(0xFF070B1C, rain ? 0xFF6D7F94 : 0xFF4F97F5, sun);
            low = Gfx.lerpColor(Gfx.lerpColor(0xFF16213F, rain ? 0xFF9DABBA : 0xFFBFDcff, sun), 0xFFFF9B62, red * 0.75f);
        }
        Gfx.round(x1, y1, x2, y2, r, r, top, low);
        Ui.clip(x1, y1, x2, y2);
        float t = Anim.time(), block = Math.max(5, w / 11), span = w * 4;
        if (dim == 0 && !inside) {
            // sun and moon stand at a fixed side of the world
            float sx = x1 + wrap(0.25f - yaw) * span - span / 2 + w / 2, sy = y1 + h * 0.2f;
            if (sun > 0.3f) Gfx.glow(sx, sy, block * 3, block * 3, Gfx.alpha(0xFFFFE9A8, 0.5f * sun));
            Gfx.fill(sx - block * 0.8f, sy - block * 0.8f, sx + block * 0.8f, sy + block * 0.8f, sun > 0.3f ? 0xFFFFF3C8 : 0xFFE4E9F2);
            for (int i = 0; i < 6; i++) {
                float cx = x1 + wrap(i * 0.17f - yaw + t * 0.002f) * span - span / 2 + w / 2, cy = y1 + h * (0.12f + 0.09f * (i % 3));
                if (sun > 0.2f) Gfx.fill(cx, cy, cx + block * (3 + i % 3), cy + block * 0.8f, Gfx.alpha(0xFFFFFFFF, 0.55f * sun));
                else Gfx.fill(cx, cy, cx + 1, cy + 1, 0xC0FFFFFF);
            }
        }
        // two rows of hills; the ones in front move faster
        for (int row = 0; row < 2; row++) {
            float size = block * (1 + 0.5f * row), pan = -yaw * span * (0.7f + 0.5f * row), base = y1 + h * (0.66f + 0.14f * row);
            int color = Gfx.lerpColor(ground, inside && dim == 0 ? 0xFF26272C : low, 0.45f - 0.3f * row);
            if (dim == 0 && !inside) color = Gfx.lerpColor(0xFF0A0F1C, color, 0.25f + 0.75f * sun);
            int first = (int) Math.floor(-pan / size) - 1, count = (int) (w / size) + 3;
            for (int i = first; i < first + count; i++) {
                float x = x1 + pan + i * size, up = (1 + (Math.floorMod(i * 7919 + row * 31, 97) % 3)) * size * 0.8f;
                float top1 = base - up + (inside ? -size : 0);
                Gfx.fill(x, top1, x + size + 0.5f, y2, color, Gfx.lerpColor(color, 0xFF000000, 0.35f));
                Gfx.fill(x, top1, x + size + 0.5f, top1 + size * 0.28f, Gfx.lerpColor(color, 0xFFFFFFFF, 0.13f));
            }
        }
        if (rain && !inside) for (int i = 0; i < 26; i++) {
            float at = wrap(i * 0.137f + t * (1.3f + i % 5 * 0.1f)), x = x1 + w * wrap(i * 0.381f);
            Gfx.fill(x, y1 + at * h, x + 0.6f, y1 + at * h + 7, 0x7FA9C6EA);
        }
        Ui.unclip();
    }

    private static float wrap(float v) {
        return v - (float) Math.floor(v);
    }
}
