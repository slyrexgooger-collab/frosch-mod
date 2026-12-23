package de.slyrex.frosch.art;

/**
 * Skies that are painted by the mod: a color for every direction, so the same painter makes the
 * sky box of the world and the pictures of the menu. Every sky has a back that covers everything
 * and something in front of it that moves on its own: light, clouds or bright stars.
 */
public final class SkyArt {
    /** Gives the color 0xAARRGGBB of a direction; y points up, the length is 1. */
    public interface Painter {
        int at(float x, float y, float z);
    }

    /** haze is the color where the sky meets the ground, look how many degrees above it the best part is. The front either shines or covers. */
    public record Sky(String name, int haze, int look, Painter back, Painter front, boolean shines) {
    }

    public static final Sky[] ALL = {
            new Sky("Galaxy", 0x141433, 24, SkyArt::galaxy, (x, y, z) -> stars(x, y, z, 26, 0.10f, 0xFFF4E6, 1.5f), true),
            new Sky("Aurora", 0x0F2E3C, 22, SkyArt::night, SkyArt::aurora, true),
            new Sky("Nebula", 0x2A1238, 24, SkyArt::nebula, (x, y, z) -> stars(x, y, z, 24, 0.10f, 0xFFE2F4, 1.6f), true),
            new Sky("Frog moon", 0x14403C, 40, SkyArt::moon, SkyArt::veil, false),
            new Sky("Planets", 0x1B2550, 33, SkyArt::planets, (x, y, z) -> stars(x, y, z, 22, 0.08f, 0xE6F2FF, 1.4f), true),
            new Sky("Dream clouds", 0xFFC9DE, 20, SkyArt::dream, SkyArt::fluff, false),
            new Sky("Synthwave", 0xFF5FA8, 19, SkyArt::synth, (x, y, z) -> stars(x, y, z, 24, y > 0.3f ? 0.08f : 0, 0xFFD6FF, 1.4f), true),
            new Sky("Inferno", 0xE0531A, 19, SkyArt::inferno, SkyArt::embers, true),
    };

    private SkyArt() {
    }

    // ---------- the skies ----------

    private static int galaxy(float x, float y, float z) {
        // the band of the milky way lies across the whole sky
        float d = 0.80f * x - 0.46f * y - 0.12f * z, along = 0.38f * x + 0.80f * y - 0.46f * z;
        float cloud = fbm(x * 3.1f + 7, y * 3.1f, z * 3.1f, 5), fine = fbm(x * 8 + 3, y * 8, z * 8 + 5, 4);
        float w = d + 0.26f * (cloud - 0.5f), band = bell(w / 0.40f), core = bell(w / 0.17f) * (0.60f + 0.40f * bell((along - 0.5f) / 0.6f));
        float dust = smooth(0.52f, 0.66f, fbm(x * 4 + 20, y * 4 + 4, z * 4, 5)) * bell((w + 0.03f) / 0.12f);
        int c = mix(0x04050F, 0x0B1030, 0.5f + 0.5f * y);
        c = add(c, 0x3A4FD0, 0.85f * band * (0.25f + cloud));
        c = add(c, 0xA04FE0, 0.80f * band * smooth(0.42f, 0.72f, fine));
        c = add(c, 0xFF7FC0, 0.50f * bell(w / 0.24f) * smooth(0.50f, 0.78f, cloud));
        c = add(c, 0xFFD3B0, 0.72f * core * (0.3f + 1.0f * fine));
        c = mix(c, 0x120A20, 0.62f * dust);
        c = add(c, stars(x, y, z, 46, 0.30f + 0.45f * band, 0xDCE6FF, 1.15f), 1);
        c = add(c, stars(x, y, z, 80, 0.30f * band, 0xFFE9D8, 0.8f), 0.7f);
        return ground(c, 0x141433, y, 9);
    }

    private static int night(float x, float y, float z) {
        int c = mix(0x0A1D33, 0x050914, smooth(0, 0.8f, y));
        c = add(c, 0x1B6A5E, 0.35f * (1 - smooth(0, 0.45f, y)));
        c = add(c, stars(x, y, z, 44, 0.24f, 0xE2F0FF, 1), 1);
        return ground(c, 0x0F2E3C, y, 9);
    }

    private static int aurora(float x, float y, float z) {
        if (y < 0.03f) return 0;
        // seen from below: curtains hang over a plane high above the ground
        float px = x / (y + 0.16f), pz = z / (y + 0.16f), r = 0, g = 0, b = 0;
        for (int i = 0; i < 3; i++) {
            float f = 0.55f + 0.22f * i, ox = px * f + i * 13, oz = pz * f + i * 7;
            float bend = 2.4f * fbm(ox * 0.45f, 3 + i, oz * 0.45f, 3);
            // distance to the curtain, sharp at its lower edge and long above it
            float v = (ox * (i == 1 ? 0.35f : 0.8f) + oz * (i == 1 ? -0.9f : 0.5f) + bend) * 0.55f;
            v -= (float) Math.floor(v);
            float edge = v < 0.08f ? v / 0.08f : (float) Math.exp(-(v - 0.08f) * 5.2f);
            float rays = 0.45f + 0.75f * fbm(ox * 6 + bend * 2, i * 5, oz * 6, 2), a = edge * rays * (0.95f - 0.2f * i);
            r += a * (0.16f + 0.85f * smooth(0.12f, 0.55f, v));
            g += a * (1.0f - 0.80f * smooth(0.10f, 0.55f, v));
            b += a * (0.50f + 0.45f * smooth(0.05f, 0.45f, v));
        }
        float fade = smooth(0.03f, 0.22f, y) * (1 - 0.55f * smooth(0.55f, 1, y));
        return light(r * fade, g * fade, b * fade);
    }

    private static int nebula(float x, float y, float z) {
        float wx = fbm(x * 2 + 1, y * 2, z * 2, 4), wy = fbm(x * 2, y * 2 + 9, z * 2, 4);
        float n = fbm(x * 2.2f + 2.2f * wx, y * 2.2f + 2.2f * wy, z * 2.2f + 4, 5), m = fbm(x * 3 - 1.8f * wy, y * 3 + 30, z * 3 + 1.8f * wx, 5);
        int c = mix(0x080416, 0x120A2A, 0.5f + 0.5f * y);
        c = add(c, 0x6A1FA8, 0.95f * smooth(0.42f, 0.78f, n));
        c = add(c, 0xFF4FA0, 0.85f * smooth(0.52f, 0.80f, m) * smooth(0.36f, 0.65f, n));
        c = add(c, 0x1FB4D8, 0.62f * smooth(0.55f, 0.82f, wx) * smooth(0.40f, 0.70f, m));
        c = add(c, 0xFFE0C0, 0.70f * smooth(0.66f, 0.86f, n * 0.55f + m * 0.5f));
        c = mix(c, 0x05030C, 0.55f * smooth(0.52f, 0.74f, fbm(x * 4.5f + 11, y * 4.5f, z * 4.5f, 4)) * (1 - smooth(0.55f, 0.8f, n)));
        c = add(c, stars(x, y, z, 44, 0.26f, 0xFFE6FA, 1), 1);
        return ground(c, 0x2A1238, y, 9);
    }

    private static int moon(float x, float y, float z) {
        int c = mix(0x17504A, 0x07131F, smooth(0, 0.75f, y));
        c = add(c, stars(x, y, z, 44, 0.22f, 0xEAFFF4, 1), 1);
        // straight ahead and a bit up: the moon is a frog
        float[] at = disc(x, y, z, 0, 0.62f, -0.78f);
        float px = at[0] / 0.25f, py = at[1] / 0.25f;
        if (at[2] > 0) {
            float far = (float) Math.sqrt(px * px + py * py);
            c = add(c, 0x8CF7C8, 0.60f * (float) Math.exp(-Math.max(0, far - 0.9f) * 1.5f));
            float eye = Math.min(length(px - 0.52f, py - 0.86f), length(px + 0.52f, py - 0.86f)), head = length(px, py * 1.12f);
            float in = Math.max(cover(0.42f - eye, 0.02f), cover(1 - head, 0.02f));
            if (in > 0) {
                float spots = fbm(px * 2.2f + 5, py * 2.2f, 3, 4), shade = 0.86f + 0.14f * py - 0.10f * smooth(0.50f, 0.66f, spots);
                int m = scale(0xF2FBE8, shade);
                for (int s = -1; s <= 1; s += 2) {
                    float ex = px - s * 0.52f, ey = py - 0.88f;
                    m = mix(m, 0xFFFFFF, cover(0.30f - length(ex, ey), 0.02f));
                    m = mix(m, 0x16302C, cover(0.21f - length(ex, ey + 0.02f), 0.02f));
                    m = mix(m, 0xFFFFFF, cover(0.075f - length(ex + 0.07f, ey - 0.07f), 0.02f));
                    m = mix(m, 0xFFB3C4, 0.75f * cover(0.15f - length((px - s * 0.62f) * 0.8f, py + 0.02f), 0.05f));
                    m = mix(m, 0x6D9C8A, cover(0.030f - length(px - s * 0.12f, py - 0.30f), 0.015f));
                }
                // a wide smile
                float smile = Math.abs(length(px, py - 0.50f) - 0.62f);
                if (py < 0.12f) m = mix(m, 0x2F6B58, cover(0.030f - smile, 0.018f) * smooth(0.12f, 0.08f, py));
                c = mix(c, m, in);
            }
        }
        return ground(c, 0x14403C, y, 8);
    }

    private static int veil(float x, float y, float z) {
        float n = fbm(x * 2.6f, y * 9, z * 2.6f, 5), a = smooth(0.50f, 0.78f, n) * smooth(0.02f, 0.18f, y) * (1 - smooth(0.55f, 0.95f, y));
        return Math.round(130 * a) << 24 | 0x2C6E68;
    }

    private static int planets(float x, float y, float z) {
        int c = mix(0x141B45, 0x05060F, smooth(0, 0.8f, y));
        float n = fbm(x * 2.4f + 4, y * 2.4f, z * 2.4f, 5);
        c = add(c, 0x2A4BB8, 0.55f * smooth(0.45f, 0.8f, n));
        c = add(c, 0x7A2FA8, 0.40f * smooth(0.50f, 0.8f, fbm(x * 2 - 8, y * 2, z * 2, 5)));
        c = add(c, stars(x, y, z, 44, 0.26f, 0xE6F0FF, 1), 1);
        c = planet(c, x, y, z, 0.10f, 0.52f, -0.85f, 0.23f, new int[]{0xE8B878, 0xC98A52, 0xF2D3A0, 0xB4703F}, 0.40f);
        c = planet(c, x, y, z, -0.86f, 0.40f, -0.32f, 0.10f, new int[]{0x58C4C0, 0x2E8FA8, 0x9CE8DC, 0x2A7492}, 0);
        c = planet(c, x, y, z, 0.80f, 0.62f, 0.22f, 0.065f, new int[]{0xC86A8A, 0x9A4070, 0xE8A0B4, 0x803060}, 0);
        c = planet(c, x, y, z, -0.30f, 0.38f, 0.88f, 0.15f, new int[]{0x7F8FE0, 0x5A66C0, 0xA8B6F4, 0x4A54A8}, 0.32f);
        return ground(c, 0x1B2550, y, 8);
    }

    /** A planet with stripes, a dark side and maybe a ring. */
    private static int planet(int c, float x, float y, float z, float dx, float dy, float dz, float size, int[] stripes, float ring) {
        float[] at = disc(x, y, z, dx, dy, dz);
        if (at[2] <= 0) return c;
        // tilted a bit
        float px = (at[0] * 0.93f + at[1] * 0.36f) / size, py = (at[1] * 0.93f - at[0] * 0.36f) / size, far = length(px, py);
        if (far > 3.2f) return c;
        c = add(c, stripes[0], 0.16f * (float) Math.exp(-Math.max(0, far - 1) * 2.6f));
        float rd = length(px, py / 0.26f), band = ring > 0 ? cover(rd - 1.35f, 0.03f) * cover(2.15f - rd, 0.03f) * (0.45f + 0.55f * noise(rd * 11, 1, 1)) * (1 - 0.8f * cover(0.03f - Math.abs(rd - 1.78f), 0.02f)) : 0;
        if (band > 0 && py > 0) c = mix(c, stripes[2], 0.8f * band);
        float in = cover(1 - far, 0.03f);
        if (in > 0) {
            float up = (float) Math.sqrt(Math.max(0, 1 - far * far)), v = py * 4.2f + 0.7f * fbm(px * 2, py * 7, up * 2, 4);
            int k = Math.floorMod((int) Math.floor(v), 4);
            int m = mix(stripes[k], stripes[(k + 1) % 4], smooth(0.3f, 0.7f, v - (float) Math.floor(v)));
            float sun = 0.55f * -px + 0.45f * py + 0.70f * up;
            m = scale(m, 0.10f + 0.95f * smooth(-0.15f, 0.85f, sun));
            c = mix(c, m, in);
        }
        if (band > 0 && py <= 0) c = mix(c, stripes[2], 0.85f * band);
        return c;
    }

    private static int dream(float x, float y, float z) {
        int c = y < 0.35f ? mix(0xFFC9DE, 0xD9B4F2, smooth(0, 0.35f, y)) : mix(0xD9B4F2, 0x8FB8F6, smooth(0.35f, 1, y));
        float px = x / (y + 0.30f), pz = z / (y + 0.30f), n = fbm(px * 1.3f, 5, pz * 1.3f, 5), lit = fbm(px * 1.3f + 0.10f, 5, pz * 1.3f - 0.10f, 5);
        float a = smooth(0.42f, 0.64f, n) * smooth(0.02f, 0.2f, y);
        c = mix(c, mix(0xF3A8CE, 0xFFF3EA, smooth(-0.05f, 0.09f, n - lit + 0.02f)), 0.9f * a);
        return ground(c, 0xFFC9DE, y, 7);
    }

    private static int fluff(float x, float y, float z) {
        if (y < 0.02f) return 0;
        float px = x / (y + 0.22f), pz = z / (y + 0.22f), n = fbm(px * 0.9f + 40, 9, pz * 0.9f, 5), lit = fbm(px * 0.9f + 40.09f, 9, pz * 0.9f - 0.09f, 5);
        float a = smooth(0.50f, 0.68f, n) * smooth(0.02f, 0.16f, y);
        return Math.round(235 * a) << 24 | mix(0xF0B4DC, 0xFFFAF4, smooth(-0.05f, 0.08f, n - lit + 0.02f));
    }

    private static int synth(float x, float y, float z) {
        int c = y < 0.28f ? mix(0xFF5FA8, 0x8A2FB8, smooth(0, 0.28f, y)) : mix(0x8A2FB8, 0x120A38, smooth(0.28f, 0.85f, y));
        c = add(c, stars(x, y, z, 42, y > 0.25f ? 0.26f : 0, 0xFFE0FF, 1), smooth(0.25f, 0.45f, y));
        float[] at = disc(x, y, z, 0, 0.27f, -0.96f);
        if (at[2] > 0) {
            float px = at[0] / 0.30f, py = at[1] / 0.30f, far = length(px, py);
            c = add(c, 0xFF4FA0, 0.60f * (float) Math.exp(-Math.max(0, far - 0.9f) * 2.2f));
            // stripes get wider towards the bottom
            float line = 1, v = (0.25f - py) * 5.2f;
            if (v > 0) {
                float f = v - (float) Math.floor(v), gap = 0.10f + 0.075f * (float) Math.floor(v);
                line = cover(f - gap, 0.05f) * cover(1 - f, 0.03f);
            }
            c = mix(c, mix(0xFF3D8A, 0xFFE25A, smooth(-0.9f, 0.9f, py)), cover(1 - far, 0.015f) * line);
        }
        return ground(c, 0xFF5FA8, y, 12);
    }

    private static int inferno(float x, float y, float z) {
        float px = x / (y + 0.28f), pz = z / (y + 0.28f), warp = fbm(px * 0.8f, 2, pz * 0.8f, 4), n = fbm(px * 1.5f + 2 * warp, 7, pz * 1.5f - 2 * warp, 5);
        int c = y < 0.3f ? mix(0xE0531A, 0x7A1A12, smooth(0, 0.3f, y)) : mix(0x7A1A12, 0x1E0708, smooth(0.3f, 0.95f, y));
        // smoke in front of the glow, burning at its edges
        float a = smooth(0.40f, 0.66f, n), edge = bell((n - 0.44f) / 0.075f);
        c = mix(c, 0x160809, 0.82f * a * smooth(0, 0.12f, y));
        c = add(c, 0xFF7A1E, 0.85f * edge * smooth(0.02f, 0.2f, y) * (1 - 0.6f * smooth(0.5f, 1, y)));
        c = add(c, 0xFFC04A, 0.40f * bell((n - 0.43f) / 0.028f) * (1 - 0.6f * smooth(0.5f, 1, y)));
        return ground(c, 0xE0531A, y, 9);
    }

    private static int embers(float x, float y, float z) {
        int s = stars(x, y, z, 20, 0.16f, 0xFFB04A, 1.5f), low = stars(x, y, z, 34, y < 0.5f ? 0.22f : 0.05f, 0xFF7A2A, 1.2f);
        return add(s, low, 1) | 0xFF000000;
    }

    // ---------- tools ----------

    /** Below the horizon there is only haze. */
    private static int ground(int c, int haze, float y, float steep) {
        return 0xFF000000 | mix(c, haze, y <= 0 ? 1 : (float) Math.exp(-y * steep));
    }

    /** Small round stars; n is how many fit next to each other, share how many of the places have one. */
    private static int stars(float x, float y, float z, float n, float share, int color, float size) {
        // none in the haze at the horizon and below it
        float up = smooth(-0.01f, 0.13f, y);
        if (share <= 0 || up <= 0) return 0xFF000000;
        x *= n;
        y *= n;
        z *= n;
        int cx = floor(x), cy = floor(y), cz = floor(z);
        float sum = 0;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) for (int k = -1; k <= 1; k++) {
            int h = hash(cx + i, cy + j, cz + k);
            if ((h & 1023) / 1023f > share) continue;
            float sx = cx + i + (h >> 10 & 127) / 127f - x, sy = cy + j + (h >> 17 & 127) / 127f - y, sz = cz + k + (h >>> 24 & 127) / 127f - z;
            float d = sx * sx + sy * sy + sz * sz, bright = 0.30f + 0.70f * ((h >>> 5 & 63) / 63f), r = (0.07f + 0.12f * bright * bright) * size;
            if (d < r * r * 9) sum += bright * (float) Math.exp(-d / (r * r) * 1.6f);
        }
        return sum <= 0.004f ? 0xFF000000 : 0xFF000000 | scale(color, Math.min(1, sum * 1.7f) * up);
    }

    /** Where a direction hits a flat picture that hangs in the sky at d: to the right, up, and if it is in front at all. */
    private static float[] disc(float x, float y, float z, float dx, float dy, float dz) {
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), f = (x * dx + y * dy + z * dz) / len;
        if (f < 0.2f) return new float[]{0, 0, -1};
        // right = d x up
        float flat = (float) Math.sqrt(dx * dx + dz * dz), rx = -dz / flat, rz = dx / flat;
        float right = (x * rx + z * rz) / f, ux = -dx * dy / (flat * len), uy = flat / len, uz = -dz * dy / (flat * len);
        return new float[]{right, (x * ux + y * uy + z * uz) / f, f};
    }

    private static float length(float x, float y) {
        return (float) Math.sqrt(x * x + y * y);
    }

    /** 1 inside, 0 outside, soft at the edge. */
    private static float cover(float in, float soft) {
        return Math.max(0, Math.min(1, in / soft + 0.5f));
    }

    private static float bell(float v) {
        return (float) Math.exp(-v * v);
    }

    private static float smooth(float from, float to, float v) {
        float t = Math.max(0, Math.min(1, (v - from) / (to - from)));
        return t * t * (3 - 2 * t);
    }

    private static int light(float r, float g, float b) {
        return 0xFF000000 | Math.min(255, Math.round(r * 255)) << 16 | Math.min(255, Math.round(g * 255)) << 8 | Math.min(255, Math.round(b * 255));
    }

    static int mix(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int r = Math.round((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t), g = Math.round((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t);
        return r << 16 | g << 8 | Math.round((a & 255) * (1 - t) + (b & 255) * t);
    }

    private static int scale(int c, float f) {
        return mix(0, c, f);
    }

    /** Adds light without burning out the colors. */
    private static int add(int a, int b, float t) {
        if (t <= 0) return a;
        int r = a >> 16 & 255, g = a >> 8 & 255, l = a & 255;
        r += Math.round((255 - r) / 255f * (b >> 16 & 255) * t);
        g += Math.round((255 - g) / 255f * (b >> 8 & 255) * t);
        l += Math.round((255 - l) / 255f * (b & 255) * t);
        return Math.min(255, r) << 16 | Math.min(255, g) << 8 | Math.min(255, l);
    }

    private static int floor(float v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }

    private static int hash(int x, int y, int z) {
        int h = x * 0x27D4EB2D ^ y * 0x165667B1 ^ z * 0x9E3779B1;
        h = (h ^ h >>> 15) * 0x85EBCA77;
        h = (h ^ h >>> 13) * 0xC2B2AE3D;
        return h ^ h >>> 16;
    }

    /** Smooth random numbers from 0 to 1. */
    private static float noise(float x, float y, float z) {
        int ix = floor(x), iy = floor(y), iz = floor(z);
        float fx = x - ix, fy = y - iy, fz = z - iz;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        fz = fz * fz * (3 - 2 * fz);
        float a = line(ix, iy, iz, fx), b = line(ix, iy + 1, iz, fx), c = line(ix, iy, iz + 1, fx), d = line(ix, iy + 1, iz + 1, fx);
        a += (b - a) * fy;
        c += (d - c) * fy;
        return a + (c - a) * fz;
    }

    private static float line(int x, int y, int z, float f) {
        float a = (hash(x, y, z) & 0xFFFF) / 65535f, b = (hash(x + 1, y, z) & 0xFFFF) / 65535f;
        return a + (b - a) * f;
    }

    /** Clouds: noise in several sizes on top of each other. */
    private static float fbm(float x, float y, float z, int layers) {
        float sum = 0, a = 0.5f, all = 0;
        for (int i = 0; i < layers; i++) {
            sum += a * noise(x, y, z);
            all += a;
            a *= 0.5f;
            // turned a bit, so that the grid cannot be seen
            float nx = 1.62f * x + 1.17f * z + 17.3f, nz = -1.17f * x + 1.62f * z + 5.1f;
            x = nx;
            y = y * 2.02f + 9.7f;
            z = nz;
        }
        return sum / all;
    }
}
