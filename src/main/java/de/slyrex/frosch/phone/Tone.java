package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/** Every sound of the phone, played with the instruments of the game. Notes are "when:note", when in steps of 50 milliseconds, the note from 0 to 24 like on a note block. */
enum Tone {
    // ringtones
    POND("Pond", 44, SoundEvents.NOTE_BLOCK_XYLOPHONE, "0:7 3:12 6:16 9:19 12:16 15:12 20:9 23:12 26:16 29:21 32:19"),
    LILY("Lily", 40, SoundEvents.NOTE_BLOCK_HARP, "0:12 2:14 4:16 8:19 12:16 14:14 16:12 20:7 24:11 28:12"),
    BOUNCE("Bounce", 32, SoundEvents.NOTE_BLOCK_BIT, "0:12 2:12 4:19 6:12 8:17 10:12 12:16 14:12 16:12 18:12 20:19 22:12 24:21 26:19"),
    CHIMES("Chimes", 48, SoundEvents.NOTE_BLOCK_CHIME, "0:6 5:13 10:18 15:22 20:18 25:13 30:10 35:6"),
    BANJO("Banjo", 32, SoundEvents.NOTE_BLOCK_BANJO, "0:7 2:11 4:14 6:19 8:14 10:11 12:9 14:12 16:16 18:21 20:16 22:12"),
    BELLS("Bells", 40, SoundEvents.NOTE_BLOCK_BELL, "0:19 4:16 8:12 12:7 16:12 20:16 24:19 26:19 28:24"),
    FROGS("Frogs", 36, null, "0:10 5:14 8:10 16:12 21:8 24:12"),
    // tones for messages
    PLOP("Plop", 0, SoundEvents.NOTE_BLOCK_XYLOPHONE, "0:14 2:21"),
    DROP("Drop", 0, SoundEvents.NOTE_BLOCK_HARP, "0:19 2:12"),
    PING("Ping", 0, SoundEvents.NOTE_BLOCK_BELL, "0:18"),
    TRIPLE("Triple", 0, SoundEvents.NOTE_BLOCK_BIT, "0:12 2:16 4:19"),
    CROAK("Croak", 0, null, "0:12"),
    GLASS("Glass", 0, SoundEvents.NOTE_BLOCK_CHIME, "0:20 3:13"),
    // calls
    WAITING("", 60, SoundEvents.NOTE_BLOCK_FLUTE, "0:10 3:10 6:10"),
    CONNECTED("", 0, SoundEvents.NOTE_BLOCK_XYLOPHONE, "0:12 2:19"),
    JOINED("", 0, SoundEvents.NOTE_BLOCK_XYLOPHONE, "0:16 2:19"),
    LEFT("", 0, SoundEvents.NOTE_BLOCK_XYLOPHONE, "0:16 2:12"),
    HANG_UP("", 0, SoundEvents.NOTE_BLOCK_XYLOPHONE, "0:12 2:9 4:5"),
    SENT("", 0, SoundEvents.NOTE_BLOCK_HARP, "0:19"),
    ALARM("", 24, SoundEvents.NOTE_BLOCK_BIT, "0:18 2:18 4:18 6:18");

    static final Tone[] RINGTONES = {POND, LILY, BOUNCE, CHIMES, BANJO, BELLS, FROGS}, MESSAGES = {PLOP, DROP, PING, TRIPLE, CROAK, GLASS};

    /** What plays right now, and what comes after it over and over again. */
    private static Tone now, loop;
    private static long began;
    private static int next;

    final String title;
    /** Steps until it starts again; 0 = it plays only once. */
    private final int length;
    private final SoundEvent sound;
    private final int[] when, note;

    Tone(String title, int length, Holder<SoundEvent> sound, String notes) {
        this.title = title;
        this.length = length;
        this.sound = sound == null ? SoundEvents.FROG_AMBIENT : sound.value();
        String[] all = notes.split(" ");
        when = new int[all.length];
        note = new int[all.length];
        for (int i = 0; i < all.length; i++) {
            String[] n = all[i].split(":");
            when[i] = Integer.parseInt(n[0]);
            note[i] = Integer.parseInt(n[1]);
        }
    }

    static Tone ringtone() {
        return RINGTONES[Math.floorMod(FroschConfig.get().phone.ringtone, RINGTONES.length)];
    }

    static Tone message() {
        return MESSAGES[Math.floorMod(FroschConfig.get().phone.tone, MESSAGES.length)];
    }

    /** One sound of the game right now, for example the shutter of the camera. */
    static void click(SoundEvent sound, float pitch) {
        float loud = Math.max(0, Math.min(100, FroschConfig.get().phone.volume)) / 100f;
        if (loud > 0) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), pitch, loud));
    }

    /** Plays it once. */
    void play() {
        now = this;
        next = 0;
        began = System.nanoTime();
    }

    /** Plays it until something else is wanted; null = silence. */
    static void loop(Tone t) {
        if (loop == t) return;
        loop = t;
        if (t != null) t.play();
        else now = null;
    }

    /** Called in every frame, so that the notes come at the right time. */
    static void tick() {
        Tone t = now;
        if (t == null) return;
        long step = (System.nanoTime() - began) / 50_000_000L;
        // after a hang it does not play everything at once
        while (next < t.when.length && t.when[next] <= step) {
            float loud = Math.max(0, Math.min(100, FroschConfig.get().phone.volume)) / 100f;
            if (loud > 0 && step - t.when[next] < 6) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(t.sound), (float) Math.pow(2, (t.note[next] - 12) / 12.0), loud));
            next++;
        }
        if (next < t.when.length || step < t.length) return;
        if (loop != null) loop.play();
        else now = null;
    }
}
