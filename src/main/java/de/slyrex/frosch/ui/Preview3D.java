package de.slyrex.frosch.ui;

import de.slyrex.frosch.feature.TextureMixer;
import de.slyrex.frosch.feature.TextureMixer.Category;
import de.slyrex.frosch.feature.TextureMixer.Preview;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Mixer previews the way things look in the game: a floating, turning end crystal, blocks as
 * cubes, mobs as heads, armor on a stand, chest, bed, shield and elytra as models and items as thin
 * turning sprites, all with the textures of the style. Seen without perspective, every face of a box is a
 * parallelogram, so it can be drawn like a normal, slanted menu picture.
 */
public final class Preview3D {
    private record Face(float z, Identifier tex, float[] tl, float[] tr, float[] bl, float u, float v, int w, int h, int texW, int texH,
                        int color, boolean twoSided) {
    }

    /** Things shown as a block with the same picture on every side. */
    private static final Set<String> CUBES = Set.of("obsidian", "glowstone", "deepslate", "stone", "ores", "bricks", "mineral", "copper", "planks", "dirt", "sand",
            "ice", "glass", "nether", "end_blocks", "sculk", "coral", "wool", "lava", "water");
    /** Things that are flat in the game too: they turn like an item. */
    private static final Set<String> CROSSES = Set.of("fire", "lights", "flowers", "crops", "cobweb", "rails", "portal");

    private final List<Face> faces = new ArrayList<>();
    private final float[] view;
    /** 0 while one of the pictures is not there yet, then it fades in. */
    private float seen = 1;
    private int tint = -1;

    private Preview3D(float yaw, float pitch) {
        view = mul(rotX(pitch), rotY(yaw));
    }

    /** Draws the 3D preview of a style; false when the category has none (the flat picture is used). */
    public static boolean draw(Category c, String style, float cx, float cy, float size) {
        float t = Anim.time();
        String p = c.preview();
        Preview3D s;
        float scale;
        switch (c.id()) {
            case "end_crystal" -> {
                Preview tex = TextureMixer.layer(c, style, "textures/entity/end_crystal/end_crystal.png");
                if (tex == null) return false;
                s = new Preview3D(0, 18);
                float bob = (float) Math.sin(t * 2.2) * 1.2f + 2.5f;
                float[] tilt = rotAxis(1, 0, 1, 60);
                // two glass shells and the core, each turning, like the crystal in the game
                s.box(tex, 64, 32, 32, 0, 8, 8, 8, mul(rotY(t * 120), mul(tilt, rotY(t * 60))), 0.62f, 0, bob, 0, false);
                s.box(tex, 64, 32, 0, 0, 8, 8, 8, mul(rotY(t * 90), tilt), 0.875f, 0, bob, 0, true);
                s.box(tex, 64, 32, 0, 0, 8, 8, 8, mul(rotY(-t * 70), tilt), 1.05f, 0, bob, 0, true);
                s.box(tex, 64, 32, 0, 16, 12, 4, 12, rotY(45), 1f, 0, -10, 0, false);
                scale = size / 25f;
            }
            case "respawn_anchor", "tnt" -> {
                String b = c.id().equals("tnt") ? "textures/block/tnt_" : "textures/block/respawn_anchor_";
                Preview top = TextureMixer.layer(c, style, b + "top.png");
                Preview side = TextureMixer.layer(c, style, b + (c.id().equals("tnt") ? "side.png" : "side4.png"));
                Preview bottom = TextureMixer.layer(c, style, b + "bottom.png");
                if (top == null || side == null || bottom == null) return false;
                s = new Preview3D(45 + t * 25, 28);
                s.cube(top, side, bottom);
                scale = size / 27f;
            }
            case "shield" -> {
                Preview tex = TextureMixer.layer(c, style, p);
                if (tex == null) return false;
                s = new Preview3D(180 + (float) Math.sin(t * 1.1) * 35, 8);
                s.box(tex, 64, 64, 0, 0, 12, 22, 1, ident(), 1, 0, 0, 0, false);
                s.box(tex, 64, 64, 26, 0, 2, 6, 6, ident(), 1, 0, 0, 3.5f, false);
                scale = size / 25f;
            }
            case "elytra" -> {
                Preview tex = TextureMixer.layer(c, style, p);
                if (tex == null) return false;
                // seen from behind, like on a flying player: the wing pictures are on the back of the model
                s = new Preview3D((float) Math.sin(t * 0.9) * 30, 12);
                float flap = 18 + (float) Math.sin(t * 3) * 6;
                s.box(tex, 64, 32, 22, 0, 10, 20, 2, mul(rotZ(-flap), rotY(-12)), 1, -5.5f, 0, 0, true);
                s.box(tex, 64, 32, 22, 0, 10, 20, 2, mul(scaleX(-1), mul(rotZ(-flap), rotY(-12))), 1, 5.5f, 0, 0, true);
                scale = size / 27f;
            }
            case "armor_worn" -> {
                Preview tex = TextureMixer.layer(c, style, p);
                Preview legs = TextureMixer.layer(c, style, p.replace("/humanoid/", "/humanoid_leggings/"));
                if (tex == null || legs == null) return false;
                s = new Preview3D(180 + (float) Math.sin(t * 0.8) * 40, 10);
                float[] o = ident();
                s.box(tex, 64, 32, 0, 0, 8, 8, 8, o, 1.25f, 0, 12, 0, true);
                s.box(tex, 64, 32, 16, 16, 8, 12, 4, o, 1.17f, 0, 2, 0, true);
                s.box(tex, 64, 32, 40, 16, 4, 12, 4, o, 1.17f, -6.5f, 2, 0, true);
                s.box(tex, 64, 32, 40, 16, 4, 12, 4, mul(scaleX(-1), o), 1.17f, 6.5f, 2, 0, true);
                s.box(legs, 64, 32, 0, 16, 4, 12, 4, o, 1.08f, -2, -10, 0, true);
                s.box(legs, 64, 32, 0, 16, 4, 12, 4, mul(scaleX(-1), o), 1.08f, 2, -10, 0, true);
                s.box(tex, 64, 32, 0, 16, 4, 12, 4, o, 1.17f, -2, -10, 0, true);
                s.box(tex, 64, 32, 0, 16, 4, 12, 4, mul(scaleX(-1), o), 1.17f, 2, -10, 0, true);
                scale = size / 35f;
            }
            case "logs", "work" -> {
                boolean logs = c.id().equals("logs");
                Preview top = TextureMixer.layer(c, style, logs ? "textures/block/oak_log_top.png" : "textures/block/crafting_table_top.png");
                Preview side = TextureMixer.layer(c, style, p), bottom = logs ? top : TextureMixer.layer(c, style, "textures/block/oak_planks.png");
                if (top == null || side == null || bottom == null) return false;
                s = new Preview3D(45 + t * 25, 28);
                s.cube(top, side, bottom);
                scale = size / 27f;
            }
            case "chests" -> {
                Preview tex = TextureMixer.layer(c, style, p);
                if (tex == null) return false;
                s = new Preview3D((float) Math.sin(t * 0.8) * 42, 22);
                // the pictures of chests stand on their head
                float[] flip = {1, 0, 0, 0, -1, 0, 0, 0, 1};
                s.box(tex, 64, 64, 0, 19, 14, 10, 14, flip, 1, 0, -2, 0, true);
                s.box(tex, 64, 64, 0, 0, 14, 5, 14, flip, 1.01f, 0, 4.5f, 0, true);
                s.box(tex, 64, 64, 0, 0, 2, 4, 1, flip, 1, 0, 2, 7.5f, true);
                scale = size / 23f;
            }
            default -> {
                Preview tex = c.crop() != null || CUBES.contains(c.id()) || CROSSES.contains(c.id()) || p.startsWith("textures/item/") || p.startsWith("textures/entity/bed/")
                        ? TextureMixer.layer(c, style, p) : null;
                if (tex == null) return false;
                if (c.crop() != null) {
                    s = new Preview3D(180 + (float) Math.sin(t * 0.9 + c.id().length()) * 34, 12);
                    scale = size / s.head(tex, c.id(), c.crop());
                } else if (CUBES.contains(c.id())) {
                    s = new Preview3D(45 + t * 25, 28);
                    // water gets its color from the game
                    if (c.id().equals("water")) s.tint = 0xFF3F76E4;
                    s.cube(tex, tex, tex);
                    scale = size / 27f;
                } else if (p.startsWith("textures/entity/bed/")) {
                    s = new Preview3D(150 + (float) Math.sin(t * 0.8) * 40, 32);
                    s.box(tex, 64, 64, 0, 0, 16, 16, 6, rotX(90), 1, 0, 0, 8, false);
                    s.box(tex, 64, 64, 0, 22, 16, 16, 6, rotX(90), 1, 0, 0, -8, false);
                    scale = size / 32f;
                } else {
                    // the item's own picture, turning a little and bobbing like an item on the ground
                    s = new Preview3D((float) Math.sin(t * 1.3) * 32, 0);
                    s.sprite(tex, (float) Math.sin(t * 2.2) * 0.8f);
                    scale = size / 17f;
                }
            }
        }
        s.render(cx, cy, scale);
        return true;
    }

    // ---------- building ----------

    /** The head of a mob with its snout, nose or ears. r is where its face is on the skin. Returns how many model pixels should fit into the picture. */
    private float head(Preview tex, String mob, int[] r) {
        int w = r[2], h = r[3], d = mob.equals("piglin") ? 8 : mob.equals("wolf") ? 4 : w, tw = r[4], th = r[5];
        float[] o = ident();
        if (mob.equals("slime")) {
            box(tex, tw, th, 0, 16, 6, 6, 6, o, 1, 0, 0, 0, false);
            box(tex, tw, th, 32, 0, 2, 2, 2, o, 1, -2.25f, 1, -2.5f, false);
            box(tex, tw, th, 32, 4, 2, 2, 2, o, 1, 2.25f, 1, -2.5f, false);
            box(tex, tw, th, 32, 8, 1, 1, 1, o, 1, 0.5f, -1.5f, -3, false);
        }
        box(tex, tw, th, r[0] - d, r[1] - d, w, h, d, o, 1, 0, 0, 0, false);
        switch (mob) {
            case "villager", "golem" -> box(tex, tw, th, 24, 0, 2, 4, 2, o, 1, 0, -4, -5, false);
            case "pig" -> box(tex, tw, th, 16, 16, 4, 3, 1, o, 1, 0, -1.5f, -4.5f, false);
            case "piglin" -> box(tex, tw, th, 31, 1, 4, 4, 1, o, 1, 0, -2, -4.5f, false);
            case "wolf" -> {
                box(tex, tw, th, 16, 14, 2, 2, 1, o, 1, -2, 4, 0.5f, false);
                box(tex, tw, th, 16, 14, 2, 2, 1, o, 1, 2, 4, 0.5f, false);
                box(tex, tw, th, 0, 10, 3, 3, 4, o, 1, 0, -1.5f, -3, false);
            }
            case "wither" -> {
                box(tex, tw, th, 32, 0, 6, 6, 6, o, 1, -9, -3, -1, false);
                box(tex, tw, th, 32, 0, 6, 6, 6, o, 1, 9, -3, -1, false);
                return 22;
            }
            case "dragon" -> {
                box(tex, tw, th, 176, 44, 12, 5, 16, o, 1, 0, -1.5f, -14, false);
                box(tex, tw, th, 176, 65, 12, 4, 16, o, 1, 0, -6, -14, false);
                box(tex, tw, th, 0, 0, 2, 4, 6, o, 1, -4, 10, 1, false);
                box(tex, tw, th, 0, 0, 2, 4, 6, o, 1, 4, 10, 1, false);
                box(tex, tw, th, 112, 0, 2, 2, 4, o, 1, -4, 2, -18, false);
                box(tex, tw, th, 112, 0, 2, 2, 4, o, 1, 4, 2, -18, false);
                return 34;
            }
            default -> {
            }
        }
        return Math.max(w, h) * 1.45f;
    }

    /**
     * A box of w x h x d model pixels with Minecraft's texture layout at (u, v) on a texW x texH
     * texture, turned by m, grown by k and moved to (ox, oy, oz).
     */
    private void box(Preview tex, int texW, int texH, int u, int v, int w, int h, int d, float[] m, float k,
                     float ox, float oy, float oz, boolean twoSided) {
        seen = Math.min(seen, tex.seen());
        float x0 = -w / 2f, x1 = w / 2f, y0 = -h / 2f, y1 = h / 2f, z0 = -d / 2f, z1 = d / 2f;
        float[][] c = new float[8][];
        for (int i = 0; i < 8; i++) {
            float[] p = apply(m, ((i & 1) == 0 ? x0 : x1) * k, ((i & 2) == 0 ? y0 : y1) * k, ((i & 4) == 0 ? z0 : z1) * k);
            c[i] = new float[]{p[0] + ox, p[1] + oy, p[2] + oz};
        }
        // corner index: bit 0 = x1, bit 1 = y1, bit 2 = z1; each face: top left, top right, bottom left seen from outside
        face(tex, texW, texH, u + d + d + w, v + d, w, h, c[6], c[7], c[4], twoSided);         // south (+z)
        face(tex, texW, texH, u + d, v + d, w, h, c[3], c[2], c[1], twoSided);                 // north (-z)
        face(tex, texW, texH, u + d + w, v + d, d, h, c[7], c[3], c[5], twoSided);             // east (+x)
        face(tex, texW, texH, u, v + d, d, h, c[2], c[6], c[0], twoSided);                     // west (-x)
        face(tex, texW, texH, u + d, v, w, d, c[2], c[3], c[6], twoSided);                     // up
        face(tex, texW, texH, u + d + w, v, w, d, c[4], c[5], c[0], twoSided);                 // down
    }

    /** A full block: 16 pixels, one texture on top, one on the four sides, one below. */
    private void cube(Preview top, Preview side, Preview bottom) {
        float[][] c = new float[8][];
        seen = Math.min(top.seen(), Math.min(side.seen(), bottom.seen()));
        for (int i = 0; i < 8; i++) c[i] = new float[]{(i & 1) == 0 ? -8 : 8, (i & 2) == 0 ? -8 : 8, (i & 4) == 0 ? -8 : 8};
        blockFace(side, c[6], c[7], c[4]);
        blockFace(side, c[3], c[2], c[1]);
        blockFace(side, c[7], c[3], c[5]);
        blockFace(side, c[2], c[6], c[0]);
        blockFace(top, c[2], c[3], c[6]);
        blockFace(bottom, c[4], c[5], c[0]);
    }

    private void blockFace(Preview p, float[] tl, float[] tr, float[] bl) {
        // animated block textures: the current frame, in 16-pixel units
        float v = p.v() * 16f / p.w();
        add(p.id(), tl, tr, bl, 0, v, 16, 16, 16, Math.round(16f * p.texH() / p.w()), tint, false);
    }

    /** An item picture with a little thickness: darker copies behind it. */
    private void sprite(Preview p, float bob) {
        seen = p.seen();
        int fh = Math.round(16f * p.h() / p.w());
        float v = p.v() * 16f / p.w();
        int texH = Math.round(16f * p.texH() / p.w());
        for (int i = 0; i <= 4; i++) {
            float z = 0.5f - i * 0.25f;
            int shade = i == 0 ? 0xFFFFFFFF : i == 4 ? 0xFFB0B0B0 : 0xFF707070;
            add(p.id(), new float[]{-8, fh / 2f + bob, z}, new float[]{8, fh / 2f + bob, z}, new float[]{-8, -fh / 2f + bob, z},
                    0, v, 16, fh, 16, texH, shade, true);
        }
    }

    private void face(Preview tex, int texW, int texH, int u, int v, int w, int h, float[] tl, float[] tr, float[] bl, boolean twoSided) {
        if (w <= 0 || h <= 0) return;
        // animated entity textures (a few crew crystals): their current frame
        float fv = tex.texH() > tex.h() ? tex.v() * (float) texH / tex.h() : 0;
        int fullH = tex.texH() > tex.h() ? Math.round((float) texH * tex.texH() / tex.h()) : texH;
        add(tex.id(), tl, tr, bl, u, v + fv, w, h, texW, fullH, -1, twoSided);
    }

    private void add(Identifier tex, float[] tl, float[] tr, float[] bl, float u, float v, int w, int h, int texW, int texH, int color, boolean twoSided) {
        float[] a = apply(view, tl[0], tl[1], tl[2]), b = apply(view, tr[0], tr[1], tr[2]), c = apply(view, bl[0], bl[1], bl[2]);
        faces.add(new Face((b[2] + c[2]) / 2, tex, a, b, c, u, v, w, h, texW, texH, color, twoSided));
    }

    private void render(float cx, float cy, float scale) {
        if (seen <= 0) return;
        faces.sort(Comparator.comparingDouble(Face::z));
        float old = Gfx.fade(seen);
        Identifier tex = null;
        for (Face f : faces) {
            float ax = cx + f.tl[0] * scale, ay = cy - f.tl[1] * scale;
            float ex = (f.tr[0] - f.tl[0]) * scale, ey = -(f.tr[1] - f.tl[1]) * scale;
            float fx = (f.bl[0] - f.tl[0]) * scale, fy = -(f.bl[1] - f.tl[1]) * scale;
            float cross = ex * fy - ey * fx, u1 = f.u / f.texW, u2 = (f.u + f.w) / f.texW, v1 = f.v / f.texH, v2 = (f.v + f.h) / f.texH;
            if (Math.abs(cross) < 0.05f || cross < 0 && !f.twoSided) continue;
            // the menu skips faces seen from behind: start at the other corner and flip the picture instead
            if (cross < 0) {
                ax += ex;
                ay += ey;
                ex = -ex;
                ey = -ey;
                float u = u1;
                u1 = u2;
                u2 = u;
            }
            // all faces with the same texture are one element of the menu
            if (!f.tex.equals(tex)) Gfx.picture(tex = f.tex);
            Gfx.corner(ax, ay, u1, v1, f.color);
            Gfx.corner(ax + fx, ay + fy, u1, v2, f.color);
            Gfx.corner(ax + ex + fx, ay + ey + fy, u2, v2, f.color);
            Gfx.corner(ax + ex, ay + ey, u2, v1, f.color);
        }
        Gfx.picture(null);
        Gfx.unfade(old);
    }

    // ---------- 3x3 matrices (row major) ----------

    private static float[] ident() {
        return new float[]{1, 0, 0, 0, 1, 0, 0, 0, 1};
    }

    private static float[] scaleX(float s) {
        return new float[]{s, 0, 0, 0, 1, 0, 0, 0, 1};
    }

    private static float[] rotY(float deg) {
        float r = (float) Math.toRadians(deg), c = (float) Math.cos(r), s = (float) Math.sin(r);
        return new float[]{c, 0, s, 0, 1, 0, -s, 0, c};
    }

    private static float[] rotX(float deg) {
        float r = (float) Math.toRadians(deg), c = (float) Math.cos(r), s = (float) Math.sin(r);
        return new float[]{1, 0, 0, 0, c, -s, 0, s, c};
    }

    private static float[] rotZ(float deg) {
        float r = (float) Math.toRadians(deg), c = (float) Math.cos(r), s = (float) Math.sin(r);
        return new float[]{c, -s, 0, s, c, 0, 0, 0, 1};
    }

    /** Rotation around the axis (x, y, z). */
    private static float[] rotAxis(float x, float y, float z, float deg) {
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        x /= l;
        y /= l;
        z /= l;
        float r = (float) Math.toRadians(deg), c = (float) Math.cos(r), s = (float) Math.sin(r), k = 1 - c;
        return new float[]{
                c + x * x * k, x * y * k - z * s, x * z * k + y * s,
                y * x * k + z * s, c + y * y * k, y * z * k - x * s,
                z * x * k - y * s, z * y * k + x * s, c + z * z * k};
    }

    private static float[] mul(float[] a, float[] b) {
        float[] r = new float[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) r[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
        }
        return r;
    }

    private static float[] apply(float[] m, float x, float y, float z) {
        return new float[]{m[0] * x + m[1] * y + m[2] * z, m[3] * x + m[4] * y + m[5] * z, m[6] * x + m[7] * y + m[8] * z};
    }
}
