package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PhoneSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Line.Info;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.TargetDataLine;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * The sound of a call: 16,000 values a second, 4 bits each, in pieces of 80 milliseconds. The microphone
 * is only open while the player is in a call and not muted; then it is really closed.
 */
final class Voice {
    static final int RATE = 16_000, PIECE = 1280;
    /** The speaker gets 20 milliseconds at a time. */
    private static final int STEP = 320;
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);

    /** Something that gives sound. Tests bring their own, so that they never open a real microphone. */
    interface Source {
        /** Fills the whole array and waits until there is enough. False when it is over. */
        boolean read(byte[] b);

        void close();
    }

    interface Opener {
        Source open() throws LineUnavailableException;
    }

    /** Where the own voice comes from. */
    static Opener microphone = Voice::openMicrophone;

    private static volatile Session session;
    /** How loud the player speaks right now, 0 to 1, and how loud the others are together. */
    static volatile float level, heard;
    /** True while the own voice is being sent. */
    static volatile boolean speaks;
    /** Why there is no sound, "" when everything works. */
    static volatile String problem = "";

    private Voice() {
    }

    static void start() {
        if (session != null) return;
        problem = "";
        Session s = session = new Session();
        Thread out = new Thread(() -> s.play(), "Frosch-Voice-Out"), in = new Thread(() -> s.record(), "Frosch-Voice-In");
        out.setDaemon(true);
        in.setDaemon(true);
        out.start();
        in.start();
    }

    static void stop() {
        session = null;
        level = heard = 0;
        speaks = false;
    }

    /** Opens the devices again, because the player picked others. */
    static void restart() {
        if (session == null) return;
        stop();
        start();
    }

    // ---------- somebody else ----------

    /** The voice of another person: collects the pieces and hides small gaps between them. */
    static final class Ear {
        private final ArrayDeque<short[]> queue = new ArrayDeque<>();
        private short[] now;
        private int at;
        private boolean plays;
        private long came;
        volatile float level;
        volatile float loudness = 1;

        /** A new piece. The first four bytes are the state of the decoder. */
        synchronized void hear(byte[] b, int from) {
            if (b.length - from < 5) return;
            queue.add(Adpcm.decode(b, from));
            came = System.nanoTime();
            // more than half a second behind: catches up
            while (queue.size() > 6) queue.poll();
        }

        /** Adds the next values to the mix. */
        private synchronized void mix(float[] out) {
            if (!plays) {
                // waits for a second piece, but not for long
                if (queue.isEmpty() || queue.size() < 2 && System.nanoTime() - came < 120_000_000L) {
                    level *= 0.7f;
                    return;
                }
                plays = true;
            }
            float sum = 0;
            for (int i = 0; i < out.length; i++) {
                if (now == null || at >= now.length) {
                    now = queue.poll();
                    at = 0;
                    if (now == null) {
                        plays = false;
                        break;
                    }
                }
                float v = now[at++] / 32768f;
                sum += v * v;
                out[i] += v * loudness;
            }
            level += (loud(sum / out.length) - level) * 0.5f;
        }
    }

    /** How loud something feels, 0 to 1, from the average of its squares. */
    private static float loud(float power) {
        double db = 10 * Math.log10(power + 1e-9);
        return (float) Math.max(0, Math.min(1, (db + 55) / 45));
    }

    // ---------- devices ----------

    /** Names of all microphones, or of all speakers. */
    static List<String> devices(boolean microphones) {
        List<String> out = new ArrayList<>();
        Info what = info(microphones);
        for (Mixer.Info i : AudioSystem.getMixerInfo()) {
            try {
                if (AudioSystem.getMixer(i).isLineSupported(what)) out.add(i.getName());
            } catch (RuntimeException e) {
                // a device that does not answer
            }
        }
        return out;
    }

    private static Info info(boolean microphone) {
        return new DataLine.Info(microphone ? TargetDataLine.class : SourceDataLine.class, FORMAT);
    }

    private static javax.sound.sampled.Line find(boolean microphone, String name) throws LineUnavailableException {
        Info what = info(microphone);
        try {
            if (!name.isEmpty()) for (Mixer.Info i : AudioSystem.getMixerInfo()) {
                if (i.getName().equals(name) && AudioSystem.getMixer(i).isLineSupported(what)) return AudioSystem.getMixer(i).getLine(what);
            }
            return AudioSystem.getLine(what);
        } catch (IllegalArgumentException e) {
            throw new LineUnavailableException(e.getMessage());
        }
    }

    private static Source openMicrophone() throws LineUnavailableException {
        TargetDataLine line = (TargetDataLine) find(true, FroschConfig.get().phone.microphone);
        line.open(FORMAT, PIECE * 2 * 4);
        line.start();
        return new Source() {
            @Override
            public boolean read(byte[] b) {
                for (int n = 0; n < b.length; ) {
                    int got = line.read(b, n, b.length - n);
                    if (got <= 0) return false;
                    n += got;
                }
                return true;
            }

            @Override
            public void close() {
                line.stop();
                line.close();
            }
        };
    }

    // ---------- the two threads of a call ----------

    private static final class Session {
        private boolean live() {
            return session == this;
        }

        void record() {
            Source mic = null;
            byte[] raw = new byte[PIECE * 2];
            byte[] before = null;
            Adpcm.State state = new Adpcm.State();
            long open = 0;
            try {
                while (live()) {
                    PhoneSettings s = FroschConfig.get().phone;
                    boolean wanted = Calls.talks() && (!s.pushToTalk || Calls.keyHeld);
                    if (!wanted) {
                        // muted: the microphone is closed, not only ignored
                        if (mic != null) mic.close();
                        mic = null;
                        before = null;
                        level = 0;
                        speaks = false;
                        Thread.sleep(30);
                        continue;
                    }
                    if (mic == null) mic = microphone.open();
                    if (!mic.read(raw)) {
                        mic.close();
                        mic = null;
                        Thread.sleep(200);
                        continue;
                    }
                    short[] v = new short[PIECE];
                    float gain = Math.max(0, Math.min(300, s.microphoneLevel)) / 100f, sum = 0;
                    for (int i = 0; i < PIECE; i++) {
                        float x = (short) (raw[2 * i] & 255 | raw[2 * i + 1] << 8) * gain;
                        v[i] = (short) Math.max(-32768, Math.min(32767, x));
                        sum += v[i] / 32768f * (v[i] / 32768f);
                    }
                    float l = loud(sum / PIECE);
                    level = l;
                    // while the others talk, their voice must not come back through the microphone
                    float least = s.pushToTalk ? 0 : s.gate / 100f * 0.8f + 0.22f * heard;
                    long now = System.nanoTime();
                    if (l >= least) open = now + 500_000_000L;
                    byte[] piece = Adpcm.encode(v, state);
                    if (now < open) {
                        // the piece before, so that the start of the word is not missing
                        if (!speaks && before != null) Line.media(before);
                        speaks = true;
                        Line.media(piece);
                    } else speaks = false;
                    before = piece;
                }
            } catch (LineUnavailableException | RuntimeException e) {
                FroschClient.LOG.warn("Frog-Phone: microphone {}", e.toString());
                if (live()) problem = "No microphone found";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                if (mic != null) mic.close();
                if (live()) speaks = false;
            }
        }

        void play() {
            try (SourceDataLine line = (SourceDataLine) find(false, FroschConfig.get().phone.speaker)) {
                line.open(FORMAT, STEP * 2 * 4);
                line.start();
                float[] mix = new float[STEP];
                byte[] raw = new byte[STEP * 2];
                while (live()) {
                    java.util.Arrays.fill(mix, 0);
                    for (Calls.Member m : Calls.members()) m.ear.mix(mix);
                    float volume = volume(), sum = 0;
                    for (int i = 0; i < STEP; i++) {
                        float v = mix[i];
                        sum += v * v;
                        // several loud voices together must not crack
                        v *= volume;
                        v = v > 0.8f ? 0.8f + 0.2f * (float) Math.tanh((v - 0.8f) * 5) : v < -0.8f ? -0.8f + 0.2f * (float) Math.tanh((v + 0.8f) * 5) : v;
                        int x = Math.round(v * 32767);
                        raw[2 * i] = (byte) x;
                        raw[2 * i + 1] = (byte) (x >> 8);
                    }
                    heard += (loud(sum / STEP) - heard) * 0.3f;
                    line.write(raw, 0, raw.length);
                }
            } catch (LineUnavailableException | RuntimeException e) {
                FroschClient.LOG.warn("Frog-Phone: speaker {}", e.toString());
                if (live()) problem = "No speaker found";
            }
        }

        /** The volume of the game counts too, and the one for voices. */
        private static float volume() {
            var o = Minecraft.getInstance().options;
            return o.getSoundSourceVolume(SoundSource.MASTER) * o.getSoundSourceVolume(SoundSource.VOICE) * Math.max(0, Math.min(200, FroschConfig.get().phone.callVolume)) / 100f;
        }
    }
}
