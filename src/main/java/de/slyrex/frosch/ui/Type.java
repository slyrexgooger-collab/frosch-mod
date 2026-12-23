package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschClient;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;

import java.io.InputStream;
import java.nio.ByteBuffer;

/** The menu font (Inter), drawn with the FreeType library that comes with Minecraft. */
final class Type {
    static final int REGULAR = 0, BOLD = 1;
    private static final String[] FILES = {"inter.ttf", "inter_bold.ttf"};
    /** Letters above this are drawn with Minecraft's own font. */
    private static final int LIMIT = 0x2800;

    /** Hints glyphs only up and down: what the macro FT_LOAD_TARGET_ makes of the light mode. */
    private static final int LIGHT = (FreeType.FT_RENDER_MODE_LIGHT & 15) << 16;
    private static final FT_Face[] FACES = new FT_Face[2];
    /** Width of each letter in em; 0 = not asked yet, NaN = not in the font. */
    private static final float[][] ADVANCE = new float[2][LIMIT];
    private static boolean started;

    private Type() {
    }

    private static void start() {
        started = true;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer p = stack.mallocPointer(1);
            check(FreeType.FT_Init_FreeType(p));
            long library = p.get(0);
            for (int i = 0; i < FILES.length; i++) {
                byte[] bytes;
                try (InputStream in = Type.class.getResourceAsStream("/assets/froschmod/font/" + FILES[i])) {
                    bytes = in.readAllBytes();
                }
                // FreeType keeps reading from this memory, so it lives as long as the game
                ByteBuffer memory = MemoryUtil.memAlloc(bytes.length).put(bytes).flip();
                check(FreeType.FT_New_Memory_Face(library, memory, 0, p));
                FACES[i] = FT_Face.create(p.get(0));
            }
        } catch (Exception | LinkageError e) {
            FACES[0] = FACES[1] = null;
            FroschClient.LOG.warn("Menu font not available, using Minecraft's font: {}", e.toString());
        }
    }

    private static void check(int error) {
        if (error != 0) throw new IllegalStateException("FreeType error " + error);
    }

    /** Width of a letter in em, or NaN when the font does not have it. */
    static float advance(int face, int cp) {
        if (cp >= LIMIT || cp < 32) return Float.NaN;
        float a = ADVANCE[face][cp];
        if (a != 0) return a;
        if (!started) start();
        a = Float.NaN;
        FT_Face f = FACES[face];
        if (f != null) {
            int index = FreeType.FT_Get_Char_Index(f, cp);
            if (index != 0 && FreeType.FT_Load_Glyph(f, index, FreeType.FT_LOAD_NO_SCALE) == 0) {
                a = Math.max(1e-6f, f.glyph().metrics().horiAdvance() / (float) f.units_per_EM());
            }
        }
        ADVANCE[face][cp] = a;
        return a;
    }

    /** The picture of a letter at a pixel size; sub = how many quarter pixels it is moved to the right. */
    static Atlas.Cell glyph(int face, int size, int sub, int cp) {
        long key = 1L << 40 | (long) face << 38 | (long) size << 26 | (long) sub << 24 | cp;
        Atlas.Cell cell = Atlas.get(key);
        if (cell != null) return cell;
        FT_Face f = FACES[face];
        if (f == null) return null;
        FreeType.FT_Set_Pixel_Sizes(f, size, size);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FT_Vector move = FT_Vector.malloc(stack);
            move.x(sub * 16L);
            move.y(0);
            FreeType.FT_Set_Transform(f, null, move);
        }
        if (FreeType.FT_Load_Glyph(f, FreeType.FT_Get_Char_Index(f, cp), FreeType.FT_LOAD_RENDER | LIGHT) != 0) return null;
        FT_GlyphSlot slot = f.glyph();
        FT_Bitmap bmp = slot.bitmap();
        int w = bmp.width(), h = bmp.rows(), pitch = bmp.pitch();
        ByteBuffer data = w * h == 0 ? null : bmp.buffer(pitch * h);
        return Atlas.add(key, data == null ? 0 : w, h, slot.bitmap_left(), slot.bitmap_top(),
                (x, y) -> data.get(y * pitch + x) & 255);
    }
}
