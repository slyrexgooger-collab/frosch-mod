package de.slyrex.frosch.phone;

/** Packs sound into a quarter of its size (IMA ADPCM): every value is stored as 4 bits that say how far it is from the one before. */
final class Adpcm {
    private static final int[] STEPS = {7, 8, 9, 10, 11, 12, 13, 14, 16, 17, 19, 21, 23, 25, 28, 31, 34, 37, 41, 45, 50, 55, 60, 66, 73, 80, 88, 97, 107, 118, 130, 143, 157, 173, 190, 209, 230, 253, 279, 307, 337, 371,
            408, 449, 494, 544, 598, 658, 724, 796, 876, 963, 1060, 1166, 1282, 1411, 1552, 1707, 1878, 2066, 2272, 2499, 2749, 3024, 3327, 3660, 4026, 4428, 4871, 5358, 5894, 6484, 7132, 7845, 8630, 9493, 10442, 11487,
            12635, 13899, 15289, 16818, 18500, 20350, 22385, 24623, 27086, 29794, 32767};
    private static final int[] NEXT = {-1, -1, -1, -1, 2, 4, 6, 8};

    /** Where the coder is: the last value and the size of its steps. */
    static final class State {
        private int value, step;

        private int move(int code) {
            int size = STEPS[step], d = size >> 3;
            if ((code & 1) != 0) d += size >> 2;
            if ((code & 2) != 0) d += size >> 1;
            if ((code & 4) != 0) d += size;
            value = Math.max(-32768, Math.min(32767, (code & 8) != 0 ? value - d : value + d));
            step = Math.max(0, Math.min(STEPS.length - 1, step + NEXT[code & 7]));
            return value;
        }
    }

    private Adpcm() {
    }

    /** One piece for the server: what it is, the state before it, and two values in every byte. Every piece can be read alone. */
    static byte[] encode(short[] v, State s) {
        byte[] out = new byte[5 + v.length / 2];
        out[0] = Calls.SOUND;
        out[1] = (byte) s.value;
        out[2] = (byte) (s.value >> 8);
        out[3] = (byte) s.step;
        for (int i = 0; i < v.length; i++) {
            int diff = v[i] - s.value, code = 0, size = STEPS[s.step];
            if (diff < 0) {
                code = 8;
                diff = -diff;
            }
            if (diff >= size) {
                code |= 4;
                diff -= size;
            }
            if (diff >= size >> 1) {
                code |= 2;
                diff -= size >> 1;
            }
            if (diff >= size >> 2) code |= 1;
            s.move(code);
            out[5 + i / 2] |= (byte) (i % 2 == 0 ? code : code << 4);
        }
        return out;
    }

    /** from is the place of the first byte after the kind. */
    static short[] decode(byte[] b, int from) {
        State s = new State();
        s.value = (short) (b[from] & 255 | b[from + 1] << 8);
        s.step = Math.max(0, Math.min(STEPS.length - 1, b[from + 2]));
        int data = from + 4, n = Math.min(b.length - data, Voice.PIECE) * 2;
        short[] out = new short[n];
        for (int i = 0; i < n; i++) out[i] = (short) s.move(b[data + i / 2] >> (i % 2 == 0 ? 0 : 4) & 15);
        return out;
    }
}
