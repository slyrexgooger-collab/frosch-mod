package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

/** Values that move smoothly, no matter how many frames per second the game runs at. */
public final class Anim {
    private static final class Value {
        float value, speed;
        long time;
        Object what;
    }

    private static final Long2ObjectOpenHashMap<Value> VALUES = new Long2ObjectOpenHashMap<>();
    private static final long START = now();
    private static long lastClean;

    private Anim() {
    }

    /** The clock of everything that moves, in nanoseconds. */
    public static long now() {
        return System.nanoTime();
    }

    public static long millis() {
        return now() / 1_000_000;
    }

    /** Name of an animated value; the number tells list entries apart. */
    public static long id(String name, int n) {
        long h = 0xcbf29ce484222325L ^ n * 0x9E3779B97F4A7C15L;
        for (int i = 0; i < name.length(); i++) h = (h ^ name.charAt(i)) * 0x100000001b3L;
        return h;
    }

    public static long id(String name) {
        return id(name, 0);
    }

    private static Value get(long id, float start) {
        Value v = VALUES.get(id);
        long now = Anim.now();
        if (v == null) VALUES.put(id, v = new Value());
        // something that was not on the screen for a moment does not play its old animation to the end
        else if (now - v.time < 250_000_000) return v;
        v.value = start;
        v.speed = 0;
        v.time = now;
        return v;
    }

    /** Moves towards the target: fast at first, then slower. A new value starts at the target. */
    public static float to(long id, float target, float speed) {
        Value v = get(id, target);
        float dt = step(v);
        if (off()) v.value = target;
        else v.value += (target - v.value) * (1 - (float) Math.exp(-speed * dt));
        if (Math.abs(target - v.value) < 0.001f + Math.abs(target) * 1e-5f) v.value = target;
        return v.value;
    }

    public static float to(String name, float target, float speed) {
        return to(id(name), target, speed);
    }

    /**
     * Like {@link #to} for a place in a list that starts again after its end: goes the short way
     * around, so it can also be a little below 0. n is the length of the list.
     */
    public static float around(long id, int target, int n, float speed) {
        Value v = get(id, target);
        float half = n / 2f, way = target - v.value + half;
        v.value = target - (way - n * (float) Math.floor(way / n) - half);
        return to(id, target, speed);
    }

    /** Seconds that go by faster or slower. A new speed never makes the picture jump. */
    public static float seconds(String name, float speed) {
        Value v = VALUES.computeIfAbsent(id(name), k -> new Value());
        v.value += Math.min(0.1f, (now() - v.time) / 1e9f) * speed;
        v.time = now();
        return v.value;
    }

    /** Goes from 0 to 1 again when something else is shown than before, for example another list. */
    public static float fresh(String name, Object what, float seconds) {
        Value v = get(id(name), 1);
        if (v.what != null && !v.what.equals(what)) v.value = 0;
        v.what = what;
        v.value = off() ? 1 : Math.min(1, v.value + step(v) / seconds);
        return v.value;
    }

    /** 0 to 1 while something is on or under the mouse. */
    public static float on(long id, boolean on) {
        return to(id, on ? 1 : 0, 18);
    }

    /** Swings past the target a little, like something on a spring. */
    public static float spring(long id, float target, float stiffness, float damping) {
        Value v = get(id, target);
        float dt = step(v);
        if (off()) {
            v.value = target;
            v.speed = 0;
            return target;
        }
        // small steps keep the spring stable when the game stutters
        int n = Math.max(1, (int) Math.ceil(dt / 0.008f));
        float h = dt / n;
        for (int i = 0; i < n; i++) {
            v.speed += ((target - v.value) * stiffness - v.speed * damping) * h;
            v.value += v.speed * h;
        }
        if (Math.abs(target - v.value) < 0.001f && Math.abs(v.speed) < 0.01f) {
            v.value = target;
            v.speed = 0;
        }
        return v.value;
    }

    public static float spring(String name, float target) {
        return spring(id(name), target, 260, 20);
    }

    /** Jumps to a value, e.g. 0 to play an entrance again. */
    public static void set(long id, float value) {
        Value v = get(id, value);
        v.value = value;
        v.speed = 0;
        v.time = now();
    }

    public static void set(String name, float value) {
        set(id(name), value);
    }

    /** Gives a spring a push. */
    public static void kick(long id, float speed) {
        Value v = VALUES.get(id);
        if (v != null) v.speed += speed;
    }

    private static float step(Value v) {
        long now = Anim.now();
        float dt = Math.min(0.1f, (now - v.time) / 1e9f) * speed();
        v.time = now;
        return dt;
    }

    /** How fast the player wants everything to move, 1 = normal. */
    static float speed() {
        return Gfx.theme().speed;
    }

    private static boolean off() {
        return !FroschConfig.get().uiAnimations;
    }

    /** Seconds since the start, for things that move all the time. Stands still when animations are off. */
    public static float time() {
        return off() ? 0 : (float) ((now() - START) / 1e9 % 3600);
    }

    /** Forgets values nobody asked for in the last 20 seconds. */
    static void clean() {
        long now = Anim.now();
        if (now - lastClean < 5e9) return;
        lastClean = now;
        VALUES.values().removeIf(v -> now - v.time > 20e9);
    }

    // ---------- curves (0 to 1) ----------

    /** A wave that runs through a list: entry i comes in a little later than the one before. */
    public static float wave(float t, int i) {
        return t >= 1 ? 1 : out(t * 2.2f - i * 0.1f);
    }

    public static float clamp(float t) {
        return Math.max(0, Math.min(1, t));
    }

    public static float out(float t) {
        float u = 1 - clamp(t);
        return 1 - u * u * u;
    }

    public static float inOut(float t) {
        t = clamp(t);
        return t < 0.5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2;
    }

    /** Goes a little too far and comes back. */
    public static float back(float t) {
        t = clamp(t) - 1;
        return 1 + 2.7f * t * t * t + 1.7f * t * t;
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
