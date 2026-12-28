package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PhoneSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The sound of a call: 16,000 values a second, 4 bits each, in pieces of 80 milliseconds. The microphone
 * is only open while the player is in a call and not muted, or tries it out in the settings; then it is really closed.
 */
final class Voice {
    static final int RATE = 16_000, PIECE = 1280;
    /** Everything works on 20 milliseconds at a time. */
    private static final int STEP = 320;
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);
    private static final String NONE = "No microphone works. Look at Privacy > Microphone in Windows.", SILENT = "No sound comes from your microphone. Pick another one in the settings.";

    /** Where the voices of the others go. Tests listen here, so that nothing comes out of the real speaker. */
    interface Out extends AutoCloseable {
        void write(byte[] b);

        @Override
        void close();
    }

    interface OutOpener {
        Out open() throws LineUnavailableException;
    }

    static OutOpener speaker = Voice::openSpeaker;

    private static volatile Session session;
    /** How loud the player speaks right now, 0 to 1. */
    static volatile float level;
    /** How loud the speaker was in the last moments, in decibels. */
    private static volatile float played = -90;
    /** True while the own voice is being sent. */
    static volatile boolean speaks;
    /** Why there is no sound, "" when everything works. */
    static volatile String problem = "";

    private Voice() {
    }

    static void start() {
        // a call is more important than trying out the microphone
        if (session == null || session instanceof Trial) start(new Session());
    }

    private static void start(Session s) {
        problem = "";
        session = s;
        Thread out = new Thread(s::play, "Frosch-Voice-Out"), in = new Thread(s::record, "Frosch-Voice-In");
        out.setDaemon(true);
        in.setDaemon(true);
        out.start();
        in.start();
    }

    static void stop() {
        session = null;
        level = 0;
        played = -90;
        speaks = false;
    }

    /** Opens the devices again, because the player picked others. */
    static void restart() {
        Session s = session;
        if (s == null) return;
        stop();
        if (!(s instanceof Trial)) start();
    }

    // ---------- trying it out ----------

    /** Records for some seconds and plays it back, so that the player hears what the others would hear. */
    static void tryOut() {
        if (session != null) return;
        verdict = "";
        start(new Trial());
    }

    /** The player left the settings: the microphone must not stay open. */
    static void endTrial() {
        if (session instanceof Trial) stop();
    }

    /** 0 = nothing is tried out, 1 = the player has to say something, 2 = they hear it. */
    static int trial() {
        return session instanceof Trial t ? t.wanted() ? 1 : 2 : 0;
    }

    /** Seconds until the recording is over. */
    static int trialLeft() {
        return session instanceof Trial t ? (t.tape.length - t.recorded + RATE - 1) / RATE : 0;
    }

    /** What came out of the last try, "" = there was none. */
    static volatile String verdict = "";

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
        return Math.max(0, Math.min(1, (Speech.db(power) + 55) / 45));
    }

    // ---------- devices ----------

    private static volatile List<String> microphones = List.of(), speakers = List.of();
    private static long asked;

    /** Names of all microphones, or of all speakers. The computer needs a moment for the answer, so it is asked in the background. */
    static List<String> devices(boolean microphone) {
        long now = System.nanoTime();
        if (asked == 0 || now - asked > 5_000_000_000L) {
            asked = now;
            Util.ioPool().execute(() -> {
                try {
                    microphones = Mic.names().stream().map(Mic::bare).toList();
                    List<String> out = new ArrayList<>();
                    for (Mixer.Info i : AudioSystem.getMixerInfo()) if (AudioSystem.getMixer(i).isLineSupported(SPEAKER)) out.add(i.getName());
                    speakers = out;
                } catch (RuntimeException | LinkageError e) {
                    FroschClient.LOG.warn("Frog-Phone: devices {}", e.toString());
                }
            });
        }
        return microphone ? microphones : speakers;
    }

    private static final DataLine.Info SPEAKER = new DataLine.Info(SourceDataLine.class, FORMAT);

    private static Out openSpeaker() throws LineUnavailableException {
        String name = FroschConfig.get().phone.speaker;
        // the one the player picked for the phone, then the one of the game, then the one of the computer
        if (name.isEmpty()) name = Mic.bare(Minecraft.getInstance().options.soundDevice().get());
        SourceDataLine found = null;
        try {
            for (Mixer.Info i : AudioSystem.getMixerInfo())
                if (i.getName().equals(name) && AudioSystem.getMixer(i).isLineSupported(SPEAKER)) found = (SourceDataLine) AudioSystem.getMixer(i).getLine(SPEAKER);
            if (found == null) found = (SourceDataLine) AudioSystem.getLine(SPEAKER);
        } catch (IllegalArgumentException e) {
            throw new LineUnavailableException(e.getMessage());
        }
        SourceDataLine line = found;
        line.open(FORMAT, STEP * 2 * 4);
        line.start();
        return new Out() {
            @Override
            public void write(byte[] b) {
                line.write(b, 0, b.length);
            }

            @Override
            public void close() {
                line.close();
            }
        };
    }

    // ---------- the two threads of a call ----------

    private static class Session {
        /** Silence for this long means that this way to the microphone does not work. */
        private static final long PATIENCE = 2_500_000_000L;
        private final short[] now = new short[PIECE];
        private final Adpcm.State state = new Adpcm.State();
        private byte[] before;

        final boolean live() {
            return session == this;
        }

        /** Whether the microphone is needed right now. */
        boolean wanted() {
            return Calls.talks() && (!FroschConfig.get().phone.pushToTalk || Calls.keyHeld);
        }

        /** 80 milliseconds of the player. */
        void said(short[] v, boolean voice) {
            byte[] piece = Adpcm.encode(v, state);
            if (voice) {
                // the piece before, so that the start of the word is not missing
                if (!speaks && before != null) Line.media(before);
                Line.media(piece);
            }
            before = piece;
        }

        /** Adds what has to be heard. False when there is nothing more to come. */
        boolean mix(float[] out) {
            for (Calls.Member m : Calls.members()) m.ear.mix(out);
            return true;
        }

        final void record() {
            Mic.Source mic = null;
            Mic.Slower slower = null;
            Speech speech = new Speech();
            short[] raw = new short[9600];
            float[] fine = new float[9600], step = new float[STEP];
            int way = 0, tries = 0, filled = 0, steps = 0;
            boolean voice = false, proven = false;
            long quiet = 0;
            try {
                while (live()) {
                    if (!wanted()) {
                        // muted: the microphone is closed, not only ignored
                        if (mic != null) mic.close();
                        mic = null;
                        before = null;
                        level = 0;
                        speaks = false;
                        Thread.sleep(30);
                        continue;
                    }
                    PhoneSettings s = FroschConfig.get().phone;
                    if (mic == null) {
                        List<Mic.Way> all = Mic.ways.apply(s.microphone);
                        for (int i = 0; i < all.size() && mic == null; i++) {
                            Mic.Way w = all.get((way + i) % all.size());
                            try {
                                mic = w.opener().open();
                                way = (way + i) % all.size();
                                FroschClient.LOG.info("Frog-Phone: microphone open ({}, {} Hz, {} channels)", w.name(), mic.rate(), mic.channels());
                            } catch (InterruptedException e) {
                                throw e;
                            } catch (Exception | LinkageError e) {
                                FroschClient.LOG.warn("Frog-Phone: microphone ({}) {}", w.name(), e.toString());
                            }
                        }
                        if (mic == null) {
                            if (live()) problem = NONE;
                            for (int i = 0; i < 100 && live(); i++) Thread.sleep(30);
                            continue;
                        }
                        if (problem.equals(NONE)) problem = "";
                        slower = new Mic.Slower(mic.rate(), mic.channels());
                        quiet = System.nanoTime();
                    }
                    int n = mic.read(raw);
                    if (n < 0) {
                        FroschClient.LOG.warn("Frog-Phone: the microphone is gone");
                        mic.close();
                        mic = null;
                        Thread.sleep(200);
                        continue;
                    }
                    boolean sound = false;
                    for (int i = 0; i < n && !sound; i++) sound = raw[i] != 0;
                    if (sound) {
                        proven = true;
                        if (problem.equals(SILENT)) problem = "";
                    } else if (!proven && System.nanoTime() - quiet > (tries < 2 ? PATIENCE : 12 * PATIENCE)) {
                        // a real microphone always has a little noise: this is a dead one, so it takes the next way
                        if (++tries > 1 && live()) problem = SILENT;
                        mic.close();
                        mic = null;
                        way++;
                        continue;
                    }
                    int got = slower.turn(raw, n, fine);
                    for (int i = 0; i < got && live(); i++) {
                        step[filled++] = fine[i];
                        if (filled < STEP) continue;
                        filled = 0;
                        voice |= speech.hear(step, s.pushToTalk ? 0 : s.gate, Math.max(0, Math.min(300, s.microphoneLevel)) / 100f, played);
                        float sum = 0;
                        for (int j = 0; j < STEP; j++) {
                            now[steps * STEP + j] = (short) Math.round(step[j] * 32767);
                            sum += step[j] * step[j];
                        }
                        level = loud(sum / STEP) * (voice ? 1 : 0.35f);
                        if (++steps < PIECE / STEP) continue;
                        said(now, voice);
                        speaks = voice;
                        voice = false;
                        steps = 0;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                FroschClient.LOG.error("Frog-Phone: microphone", e);
                if (live()) problem = NONE;
            } finally {
                if (mic != null) mic.close();
                if (live()) speaks = false;
            }
        }

        final void play() {
            while (live()) {
                try (Out line = speaker.open()) {
                    float[] mix = new float[STEP];
                    byte[] raw = new byte[STEP * 2];
                    while (live()) {
                        Arrays.fill(mix, 0);
                        if (!mix(mix)) {
                            // the last moments are still on their way to the speaker
                            for (int i = 0; i < 8; i++) line.write(new byte[STEP * 2]);
                            if (live()) stop();
                            return;
                        }
                        float volume = Math.max(0, Math.min(200, FroschConfig.get().phone.callVolume)) / 100f, sum = 0;
                        for (int i = 0; i < STEP; i++) {
                            // several loud voices together must not crack
                            float v = Speech.soft(mix[i] * volume);
                            sum += v * v;
                            int x = Math.round(v * 32767);
                            raw[2 * i] = (byte) x;
                            raw[2 * i + 1] = (byte) (x >> 8);
                        }
                        if (live()) played = Math.max(Speech.db(sum / STEP), played - 2.5f);
                        line.write(raw);
                    }
                } catch (LineUnavailableException | RuntimeException e) {
                    FroschClient.LOG.warn("Frog-Phone: speaker {}", e.toString());
                    if (live()) problem = "No speaker works.";
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException stopped) {
                        return;
                    }
                }
            }
        }
    }

    /** Not a call: the player says something and hears it afterwards. Nothing of it leaves the computer. */
    private static final class Trial extends Session {
        private final short[] tape = new short[RATE * 4];
        private final long began = System.nanoTime();
        private volatile int recorded;
        private int at;
        private boolean heard;

        @Override
        boolean wanted() {
            return recorded < tape.length && System.nanoTime() - began < 12_000_000_000L && !problem.equals(NONE);
        }

        @Override
        void said(short[] v, boolean voice) {
            heard |= voice;
            if (voice) System.arraycopy(v, 0, tape, recorded, Math.min(v.length, tape.length - recorded));
            recorded += v.length;
        }

        @Override
        boolean mix(float[] out) {
            if (wanted()) return true;
            if (verdict.isEmpty()) verdict = heard ? "Your microphone works." : problem.isEmpty() ? "It heard nothing. Speak louder, turn it up in Windows or pick another microphone." : problem;
            for (int i = 0; i < out.length && at < tape.length; i++) out[i] = tape[at++] / 32768f;
            return heard && at < tape.length;
        }
    }
}
