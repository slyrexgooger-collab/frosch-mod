package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.feature.Secrets;
import net.minecraft.sounds.SoundEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** A move that the player makes, alone or together with somebody else. What it looks like is written in {@link Moves} and {@link Pairs}. */
public final class Emote {
    /** Holds the body t seconds after the start. */
    interface Move {
        void move(Body b, float t);
    }

    /** Paints what belongs to a move, like a guitar or tears. */
    interface Show {
        void paint(Brush p, float t, Body b);
    }

    /** Where 0, 0, 0 of a painting is: between the feet, or where the right arm or the body begins and moves. */
    enum At {
        GROUND, ARM, CHEST
    }

    record Extra(At at, Show show) {
    }

    private record Cue(float at, SoundEvent sound, float volume, float pitch) {
    }

    private static final Map<String, Emote> ALL = new LinkedHashMap<>();

    static {
        Moves.list();
        Pairs.list();
    }

    private final String id, title;
    /** How long it takes, or one round of it. */
    private final float seconds;
    private final Move move;
    final List<Extra> extras = new ArrayList<>();
    private final List<Cue> cues = new ArrayList<>();
    private boolean loops;
    private float moment;
    /** For two: how far apart they stand, in pixels; 0 = for one. */
    float gap;
    private Secrets.Secret secret;

    private Emote(String id, String title, float seconds, Move move) {
        this.id = id;
        this.title = title;
        this.seconds = seconds;
        this.move = move;
        moment = seconds / 2;
    }

    // ---------- for the lists ----------

    static Emote add(String id, String title, float seconds, Move move) {
        Emote e = new Emote(id, title, seconds, move);
        ALL.put(id, e);
        return e;
    }

    /** Goes on until the player moves. */
    Emote loops() {
        loops = true;
        return this;
    }

    Emote pair(float gap) {
        this.gap = gap;
        return this;
    }

    Emote with(At at, Show show) {
        extras.add(new Extra(at, show));
        return this;
    }

    Emote sound(float at, SoundEvent sound, float volume, float pitch) {
        cues.add(new Cue(at, sound, volume, pitch));
        return this;
    }

    /** The best moment, for a picture that stands still. */
    Emote moment(float t) {
        moment = t;
        return this;
    }

    Emote secret(Secrets.Secret s) {
        secret = s;
        return this;
    }

    // ---------- for everybody ----------

    /** Null if this version does not know it. */
    public static Emote get(String id) {
        return ALL.get(id);
    }

    /** A number for video calls, 0 for nothing and for emotes for two. New ones are only added at the end of {@link Moves}, so that it stays the same. */
    public static int number(Emote e) {
        return e == null || e.two() ? 0 : new ArrayList<>(ALL.values()).indexOf(e) + 1;
    }

    public static Emote numbered(int number) {
        return ALL.values().stream().skip(Math.max(0, number - 1)).findFirst().filter(e -> number > 0 && !e.two()).orElse(null);
    }

    /** All that this player may use. */
    public static List<Emote> all(boolean two) {
        return ALL.values().stream().filter(e -> e.two() == two && e.open()).toList();
    }

    public boolean open() {
        return secret == null || Secrets.has(secret);
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public boolean two() {
        return gap > 0;
    }

    /** For two: how far apart they stand, in pixels, and how far they have walked around each other. */
    public float gap() {
        return gap;
    }

    public float orbit(float t) {
        Body b = new Body();
        hold(b, t);
        return b.orbit;
    }

    public boolean endless() {
        return loops;
    }

    public float seconds() {
        return seconds;
    }

    public float moment() {
        return moment;
    }

    void hold(Body b, float t) {
        move.move(b.rest(), t);
    }

    /** Plays what belongs between two moments. */
    public void sounds(float from, float to, Consumer<Heard> player) {
        for (Cue c : cues) {
            float at = loops && from > 0 ? c.at + seconds * (float) Math.floor((to - c.at) / seconds) : c.at;
            if (at >= from && at < to) player.accept(new Heard(c.sound, c.volume, c.pitch));
        }
    }

    public record Heard(SoundEvent sound, float volume, float pitch) {
    }
}
