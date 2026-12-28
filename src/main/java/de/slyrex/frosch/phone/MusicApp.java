package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.JukeboxSong;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Plays the music discs of the game. Only the player hears them. */
final class MusicApp extends App {
    private record Song(String title, String by, SoundEvent sound, float seconds) {
    }

    private static final class Player extends AbstractTickableSoundInstance {
        Player(SoundEvent sound) {
            super(sound, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
            relative = true;
            attenuation = Attenuation.NONE;
            volume = Phone.settings().music / 100f;
        }

        @Override
        public void tick() {
            // while somebody calls, the music is silent
            float to = Calls.active() || Calls.ring != null ? 0 : Phone.settings().music / 100f;
            volume += (to - volume) * 0.3f;
            if (player != this) stop();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }

    private static Player player;
    private static Song song;
    private static long began;
    private static boolean shuffle, repeat;
    private static List<Song> songs = List.of();

    private final Scroll list = new Scroll();

    /** The title of the song that plays, or null. */
    static String playing() {
        return player == null || song == null ? null : song.title;
    }

    private static List<Song> songs() {
        var level = Minecraft.getInstance().level;
        if (level == null) return songs;
        if (!songs.isEmpty()) return songs;
        List<Song> out = new ArrayList<>();
        for (JukeboxSong s : level.registryAccess().lookupOrThrow(Registries.JUKEBOX_SONG)) {
            String[] d = s.description().getString().split(" - ", 2);
            out.add(new Song(d.length > 1 ? d[1] : d[0], d.length > 1 ? d[0] : "Minecraft", s.soundEvent().value(), s.lengthInSeconds()));
        }
        out.sort(Comparator.comparing(Song::title, String.CASE_INSENSITIVE_ORDER));
        return songs = out;
    }

    private static void play(Song s) {
        halt();
        song = s;
        began = System.currentTimeMillis();
        player = new Player(s.sound);
        Minecraft mc = Minecraft.getInstance();
        mc.getMusicManager().stopPlaying();
        mc.getSoundManager().play(player);
    }

    static void halt() {
        if (player == null) return;
        Minecraft.getInstance().getSoundManager().stop(player);
        player = null;
    }

    private static void next(int by) {
        List<Song> all = songs();
        if (all.isEmpty()) return;
        play(all.get(shuffle ? ThreadLocalRandom.current().nextInt(all.size()) : Math.floorMod(all.indexOf(song) + by, all.size())));
    }

    /** Called once a second. */
    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (player == null || song == null) return;
        long at = System.currentTimeMillis() - began;
        if (mc.level == null) halt();
        else if (at > song.seconds * 1000 + 1500) {
            if (repeat) play(song);
            else next(1);
        } else if (at > 3000 && !mc.getSoundManager().isActive(player)) player = null;
        else mc.getMusicManager().stopPlaying();
    }

    @Override
    void draw() {
        List<Song> all = songs();
        float low = song == null ? y2 : y2 - 92;
        int start = list.begin(x1, y1, x2, low);
        float y = Kit.title("Music", start + 3);
        if (all.isEmpty()) y = Kit.empty(Icon.MUSIC, "No music", "Join a world to hear its music discs.", y + 14);
        else {
            Kit.Group g = new Kit.Group("songs", y);
            for (Song s : all) g.own(25, () -> play(s), b -> {
                boolean on = s == song && player != null;
                disc(s, b[0] + 15, b[1] + 12.5f, 9, on ? Anim.time() * 2.4f : 0);
                Kit.bold(Gfx.clip(s.title, b[2] - b[0] - 64, true, Kit.TEXT), b[0] + 29, b[1] + 4.5f, on ? Style.PINK : Style.TEXT);
                Kit.sub(Gfx.clip(s.by, b[2] - b[0] - 64, false, Kit.SUB), b[0] + 29, b[1] + 14, Style.MUTED);
                if (on) for (int i = 0; i < 4; i++) {
                    float h = 2 + 5 * Math.abs((float) Math.sin(Anim.time() * (5 + i) + i));
                    Gfx.round(b[2] - 20 + i * 3.4f, b[1] + 16 - h, b[2] - 18 + i * 3.4f, b[1] + 16, 0.8f, Style.PINK);
                }
                else Kit.right(false, Kit.SUB, Time.length((long) s.seconds), b[2] - 8, b[1] + 9, Style.MUTED);
            });
            y = g.end();
        }
        list.end(start, (int) y);
        if (song != null) now(low);
    }

    private void now(float y) {
        Gfx.fill(x1, y, x2, y2 + PhoneScreen.FOOT, Style.BAR);
        Gfx.fill(x1, y, x2, y + Gfx.pixel(), Style.LINE);
        boolean on = player != null;
        float at = on ? Math.min(song.seconds, (System.currentTimeMillis() - began) / 1000f) : 0;
        disc(song, x1 + 25, y + 24, 16, Anim.seconds("disc", on ? 2.4f : 0));
        Gfx.text(true, 8, Gfx.clip(song.title, w() - 58, true, 8), x1 + 48, y + 13, Style.TEXT);
        Kit.sub(Gfx.clip(song.by, w() - 58, false, Kit.SUB), x1 + 48, y + 25, Style.MUTED);
        float a = x1 + 12, b = x2 - 12, by = y + 46;
        Gfx.pill(a, by, b, by + 2, Style.light ? 0xFFD8D8DD : 0xFF3A3A3D);
        Gfx.pill(a, by, a + Math.max(2, (b - a) * at / song.seconds), by + 2, Style.PINK);
        Gfx.text(false, 5, Time.length((long) at), a, by + 4, Style.MUTED);
        Kit.right(false, 5, "-" + Time.length((long) (song.seconds - at)), b, by + 4, Style.MUTED);
        float cy = y + 66;
        Kit.icon(Icon.DICE, x1 + 18, cy, 9, shuffle ? Style.PINK : Style.FAINT, () -> shuffle = !shuffle);
        Kit.icon(Icon.BACK, cx() - 26, cy, 13, Style.TEXT, () -> next(-1));
        Kit.icon(on ? Icon.PAUSE : Icon.PLAY, cx(), cy, 17, Style.TEXT, () -> {
            if (on) halt();
            else play(song);
        });
        Kit.icon(Icon.NEXT, cx() + 26, cy, 13, Style.TEXT, () -> next(1));
        Kit.icon(Icon.REFRESH, x2 - 18, cy, 9, repeat ? Style.PINK : Style.FAINT, () -> repeat = !repeat);
        Icon.SPEAKER.draw(x1 + 17, y + 83, 9, Style.MUTED);
        Kit.slider(x1 + 28, x2 - 16, y + 83, Phone.settings().music / 100f, v -> Phone.settings().music = Math.round(v * 100));
    }

    /** A disc in the color of its song. */
    private static void disc(Song s, float cx, float cy, float r, float angle) {
        int c = 0xFF000000 | Gfx.hsv((s.title.hashCode() * 37 & 1023) / 1023f, 0.62f, 0.86f);
        Gfx.circle(cx, cy, r, 0xFF17181C);
        Gfx.arc(cx, cy, r * 0.86f, r * 0.05f, 0, 360, 0xFF2E3037);
        Gfx.arc(cx, cy, r * 0.68f, r * 0.05f, 0, 360, 0xFF2E3037);
        float a = (float) Math.toDegrees(angle);
        Gfx.arc(cx, cy, r * 0.92f, r * 0.36f, a, a + 40, 0x26FFFFFF);
        Gfx.arc(cx, cy, r * 0.92f, r * 0.36f, a + 180, a + 220, 0x26FFFFFF);
        Gfx.circle(cx, cy, r * 0.42f, c);
        Gfx.arc(cx, cy, r * 0.42f, r * 0.42f, a, a + 70, 0x30FFFFFF);
        Gfx.circle(cx, cy, r * 0.09f, 0xFF17181C);
    }
}
