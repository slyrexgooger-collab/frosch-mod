package de.slyrex.frosch.phone;

import java.util.Arrays;

/**
 * Finds out when somebody speaks, also with a quiet microphone, and makes everybody about equally loud.
 * Works in steps of 20 milliseconds. Loudness is in decibels: 0 is as loud as possible, -60 is very quiet.
 */
final class Speech {
    /** How loud a voice comes out, how loud the noise may get on the way, and how much louder or quieter it is made. */
    private static final float GOAL = -16, NOISE = -38, MOST = 36, LEAST = -10;
    /** Nothing below this is a voice. */
    private static final float SILENCE = -72;
    /** Steps in half a second, and for how many steps the voice goes on after the last sound. */
    private static final int HALF = 25, AFTER = 30;
    /** Takes out everything below 100 Hertz, twice: hum, wind and bumps against the table. */
    private static final double TURN = 2 * Math.PI * 100 / Voice.RATE, SOFT = Math.sin(TURN) / Math.sqrt(2);
    private static final float B = (float) ((1 + Math.cos(TURN)) / 2 / (1 + SOFT)), A1 = (float) (-2 * Math.cos(TURN) / (1 + SOFT)), A2 = (float) ((1 - SOFT) / (1 + SOFT));

    /** The quietest moment in each of the last eight half seconds. The quietest of them is the noise of the room. */
    private final float[] lows = new float[8];
    /** How loud the speaker was in each of the last 30 steps: its sound needs a while to come back. */
    private final float[] speaker = new float[30];
    /** How much of it comes back through the microphone after 0, 20, 40 ... milliseconds. With headphones this gets very small. */
    private final float[] echo = new float[26];
    private int step, left;
    private final float[] z = new float[4];
    private float power = 1e-9f;
    /** How loud the voice arrives, unknown at first, and how much louder it is made right now. */
    private float voice = Float.NaN, gain;

    Speech() {
        Arrays.fill(lows, -55);
        Arrays.fill(speaker, -90);
        Arrays.fill(echo, -25);
    }

    static float db(float power) {
        return (float) (10 * Math.log10(power + 1e-9));
    }

    /**
     * Turns one step, with values from -1 to 1, into what the others hear. True while somebody speaks.
     *
     * @param strict 0 = everything goes through, 100 = only what is much louder than the room
     * @param played how loud the speaker was in the last moments
     */
    boolean hear(float[] v, int strict, float volume, float played) {
        float sum = 0;
        for (int i = 0; i < v.length; i++) {
            float x = v[i];
            for (int j = 0; j < 4; j += 2) {
                float y = B * x + z[j];
                z[j] = -2 * B * x - A1 * y + z[j + 1];
                z[j + 1] = B * x - A2 * y;
                x = y;
            }
            v[i] = x;
            sum += x * x;
        }
        power += (sum / v.length - power) * 0.5f;
        float now = db(power);
        speaker[step % speaker.length] = played;
        int half = step / HALF % lows.length;
        lows[half] = step++ % HALF == 0 ? now : Math.min(lows[half], now);
        float noise = 0;
        for (float low : lows) noise = Math.min(noise, low);

        // the voices of the others must not come back, but the own one still goes through while they talk
        float back = -90;
        for (int way = 0; way < echo.length; way++) {
            float quiet = 0, loud = -90;
            for (int i = 1; i <= 5; i++) {
                float p = speaker[Math.floorMod(step - way - i, speaker.length)];
                quiet = Math.min(quiet, p);
                loud = Math.max(loud, p);
            }
            if (quiet > -45) {
                float seen = now - quiet;
                echo[way] = Math.max(-50, Math.min(-6, echo[way] + (seen < echo[way] ? (seen - echo[way]) * 0.2f : 0.1f)));
            }
            back = Math.max(back, loud + echo[way]);
        }
        float least = Math.max(Math.max(SILENCE, noise + 5 + strict * 0.15f), back + 6);
        if (now > least) {
            left = AFTER;
            voice = Float.isNaN(voice) ? now : voice + (now - voice) * (now > voice ? 0.2f : 0.012f);
        } else left--;

        float want = Float.isNaN(voice) ? gain : Math.max(LEAST, Math.min(GOAL - voice, Math.min(MOST, NOISE - noise)));
        // quieter at once, louder slowly
        gain += Math.max(-3, Math.min(0.5f, want - gain));
        float k = (float) Math.pow(10, gain / 20) * volume;
        for (int i = 0; i < v.length; i++) v[i] = soft(v[i] * k);
        return strict == 0 || left > 0;
    }

    /** Never louder than 1, without cracking. */
    static float soft(float v) {
        float a = Math.abs(v);
        return a <= 0.8f ? v : Math.copySign(0.8f + 0.2f * (float) Math.tanh((a - 0.8f) * 5), v);
    }
}
