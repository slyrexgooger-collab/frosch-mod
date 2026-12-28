package de.slyrex.frosch.phone;

import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALC11;
import org.lwjgl.openal.ALUtil;
import org.lwjgl.openal.EXTDisconnect;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** The ways to a microphone: first the sound library of the game, then the one of Java. Both give what the device can, {@link Slower} makes the rest. */
final class Mic {
    /** An open microphone. */
    interface Source {
        int rate();

        int channels();

        /** Waits a moment for new values. Returns how many came, 0 = none yet, -1 = the device is gone. */
        int read(short[] out) throws InterruptedException;

        void close();
    }

    interface Opener {
        Source open() throws Exception;
    }

    record Way(String name, Opener opener) {
    }

    /** All ways to the microphone with this name, "" = the one of the computer. Tests put in their own, so that they never open a real one. */
    static Function<String, List<Way>> ways = Mic::all;

    private Mic() {
    }

    private static List<Way> all(String wanted) {
        List<Way> out = new ArrayList<>();
        // never another microphone than the wanted one: somebody who turned it off at the headset must not be heard through the camera
        String name = names().stream().filter(n -> bare(n).equals(wanted)).findFirst().orElse(null);
        out.add(new Way("OpenAL, " + (name == null ? "standard" : wanted), () -> new Al(name)));
        out.add(new Way("Java, " + (wanted.isEmpty() ? "standard" : wanted), () -> java(wanted)));
        return out;
    }

    /** The microphones the sound library of the game knows. */
    static List<String> names() {
        List<String> all = ALUtil.getStringList(0, ALC11.ALC_CAPTURE_DEVICE_SPECIFIER);
        return all == null ? List.of() : all;
    }

    static String bare(String name) {
        return name.startsWith("OpenAL Soft on ") ? name.substring(15) : name;
    }

    private static final class Al implements Source {
        private static final int RATE = 48_000;
        private final long device;
        private final boolean tells;

        Al(String name) throws IOException {
            device = ALC11.alcCaptureOpenDevice(name, RATE, AL10.AL_FORMAT_MONO16, RATE / 2);
            if (device == 0) throw new IOException("OpenAL does not open it");
            tells = ALC10.alcIsExtensionPresent(device, "ALC_EXT_disconnect");
            ALC11.alcCaptureStart(device);
            int error = ALC10.alcGetError(device);
            if (error == ALC10.ALC_NO_ERROR) return;
            close();
            throw new IOException("OpenAL says " + error);
        }

        @Override
        public int rate() {
            return RATE;
        }

        @Override
        public int channels() {
            return 1;
        }

        @Override
        public int read(short[] out) throws InterruptedException {
            for (int i = 0; i < 40; i++) {
                int ready = ALC10.alcGetInteger(device, ALC11.ALC_CAPTURE_SAMPLES);
                if (ready >= RATE / 100) {
                    int n = Math.min(ready, out.length);
                    ALC11.alcCaptureSamples(device, out, n);
                    return n;
                }
                Thread.sleep(5);
            }
            return tells && ALC10.alcGetInteger(device, EXTDisconnect.ALC_CONNECTED) == 0 ? -1 : 0;
        }

        @Override
        public void close() {
            ALC11.alcCaptureStop(device);
            ALC11.alcCaptureCloseDevice(device);
        }
    }

    /** Not every device knows every format, so it tries the usual ones. */
    private static Source java(String wanted) throws Exception {
        Exception last = null;
        for (int channels = 1; channels <= 2; channels++) for (int rate : new int[]{48_000, 44_100, Voice.RATE}) {
            try {
                return new Java(wanted, new AudioFormat(rate, 16, channels, true, false));
            } catch (Exception e) {
                last = e;
            }
        }
        throw last;
    }

    private static final class Java implements Source {
        private final AudioFormat format;
        private final TargetDataLine line;
        private final byte[] raw;

        Java(String wanted, AudioFormat format) throws Exception {
            this.format = format;
            DataLine.Info what = new DataLine.Info(TargetDataLine.class, format);
            TargetDataLine found = null;
            for (Mixer.Info i : AudioSystem.getMixerInfo())
                if (i.getName().equals(wanted) && AudioSystem.getMixer(i).isLineSupported(what)) found = (TargetDataLine) AudioSystem.getMixer(i).getLine(what);
            line = found != null ? found : (TargetDataLine) AudioSystem.getLine(what);
            int second = Math.round(format.getSampleRate()) * format.getFrameSize();
            raw = new byte[second / 10 / format.getFrameSize() * format.getFrameSize()];
            line.open(format, second / 2);
            line.start();
        }

        @Override
        public int rate() {
            return Math.round(format.getSampleRate());
        }

        @Override
        public int channels() {
            return format.getChannels();
        }

        @Override
        public int read(short[] out) throws InterruptedException {
            for (int i = 0; i < 40; i++) {
                int ready = Math.min(line.available(), Math.min(raw.length, out.length * 2));
                if (ready >= raw.length / 10) {
                    int n = line.read(raw, 0, ready / format.getFrameSize() * format.getFrameSize()) / 2;
                    for (int j = 0; j < n; j++) out[j] = (short) (raw[2 * j] & 255 | raw[2 * j + 1] << 8);
                    return n;
                }
                Thread.sleep(5);
            }
            return line.isOpen() ? 0 : -1;
        }

        @Override
        public void close() {
            line.stop();
            line.close();
        }
    }

    /** Turns the sound of a device into one channel with {@link Voice#RATE} values a second. */
    static final class Slower {
        /** Steps between two values of the device. */
        private static final int PHASES = 64;
        private final int channels, half;
        private final double step;
        private final float[][] weights;
        private float[] past;
        private int filled;
        /** The next place that is read, in values of the device. */
        private double at;

        Slower(int rate, int channels) {
            this.channels = channels;
            step = rate / (double) Voice.RATE;
            double wide = Math.max(1, step), cut = 0.92 / wide;
            half = (int) Math.ceil(12 * wide);
            weights = new float[PHASES + 1][2 * half];
            for (int p = 0; p <= PHASES; p++) {
                double sum = 0;
                for (int i = 0; i < 2 * half; i++) {
                    double x = i - half + 1 - p / (double) PHASES, t = Math.PI * x * cut;
                    double w = (Math.abs(t) < 1e-9 ? 1 : Math.sin(t) / t) * (0.5 + 0.5 * Math.cos(Math.PI * Math.min(1, Math.abs(x) / half)));
                    weights[p][i] = (float) w;
                    sum += w;
                }
                for (int i = 0; i < 2 * half; i++) weights[p][i] /= (float) sum;
            }
            past = new float[rate];
            filled = half;
            at = half - 1;
        }

        /** Takes n values of the device. Returns how many came out of it. */
        int turn(short[] in, int n, float[] out) {
            for (int i = 0; i + channels <= n && filled < past.length; i += channels) {
                int sum = 0;
                for (int c = 0; c < channels; c++) sum += in[i + c];
                past[filled++] = sum / (32768f * channels);
            }
            int made = 0;
            while (at + half + 1 < filled && made < out.length) {
                int from = (int) at;
                float[] w = weights[(int) Math.round((at - from) * PHASES)];
                float sum = 0;
                for (int i = 0; i < 2 * half; i++) sum += past[from - half + 1 + i] * w[i];
                out[made++] = sum;
                at += step;
            }
            int old = Math.max(0, (int) at - half);
            System.arraycopy(past, old, past, 0, filled - old);
            filled -= old;
            at -= old;
            return made;
        }
    }
}
