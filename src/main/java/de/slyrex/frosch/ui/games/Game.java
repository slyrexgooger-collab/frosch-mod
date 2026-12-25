package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.input.KeyEvent;

import java.util.List;
import java.util.Random;

/**
 * One round of a small game or an exercise. The window ({@link GameWindow}) shows it, keeps the time,
 * passes on the mouse and the keys and saves the result; the game only knows its own rules.
 */
abstract class Game {
    protected static final Random RANDOM = new Random();
    /** The size of a real pixel. A new round begins between two pictures, so it is remembered from the last one. */
    static float pixel;

    protected final Sparks sparks = new Sparks();
    /** The result so far. */
    protected int score;
    /** True when the round has ended. */
    protected boolean over;
    /** Seconds since the round began. It goes on when the round is over, for the last movements. */
    protected float time;
    /** Where the field is, how big it is, and how big a pixel of its pictures is. */
    protected float x, y, w, h, px = 1;
    /** How much the field shakes, in pixels of the game. */
    protected float shake;

    /** Sets the size of the field (w, h) and of a pixel (px) when there is at most this much room. */
    protected abstract void fit(float maxW, float maxH);

    protected abstract void start();

    protected abstract void update(float dt);

    protected abstract void draw();

    /** Goes on after the end, for what still has to happen then. */
    protected void after(float dt) {
    }

    /** One of the common keys was pressed. */
    protected void key(Key k) {
    }

    /** Any key was pressed, for exercises with the player's own keys. */
    protected void typed(KeyEvent e) {
    }

    protected void press(float mx, float my, boolean right) {
    }

    /** The mouse moves with the button held. Only called if {@link #drags} says so. */
    protected void drag(float mx, float my) {
    }

    protected boolean drags() {
        return false;
    }

    /** What stands on the card at the end. */
    protected abstract String end();

    /** More about the result: names and values, one after the other. */
    protected List<String> facts() {
        return List.of();
    }

    /** How many flies the round is worth. */
    protected int flies() {
        return 0;
    }

    /** Seconds the end of the round is watched before the card comes. */
    protected float rest() {
        return 0.8f;
    }

    /** Draws what the player has to see next to the field. Returns the y below it. */
    protected int side(int x, int y, int w) {
        return y;
    }

    /** Draws choices on the card before the start. Returns the y below them. */
    protected int options(int x, int y, int w) {
        return y;
    }

    /** How much room the choices need. */
    protected int optionsHeight() {
        return 0;
    }

    final void tick(float dt) {
        time += dt;
        shake = Math.max(0, shake - dt * (4 + shake * 6));
        sparks.update(dt);
        if (over) after(dt);
        else update(dt);
    }

    protected final void burst(float u, float v, int n, float speed, float seconds, int... colors) {
        sparks.burst(u, v, n, speed, seconds, colors);
    }

    // ---------- places ----------

    protected final float sx(float u) {
        return x + u * px;
    }

    protected final float sy(float v) {
        return y + v * px;
    }

    protected final float mouseU() {
        return (Ui.mouseX - x) / px;
    }

    protected final float mouseV() {
        return (Ui.mouseY - y) / px;
    }

    /** The biggest size that is not above this one and is made of whole real pixels, so that all pixels of a picture are equally big. */
    protected static float whole(float size) {
        float p = pixel > 0 ? pixel : Gfx.pixel();
        return Math.max(p, (float) Math.floor(size / p + 0.02f) * p);
    }

    /** The nearest one. */
    protected static float near(float size) {
        float p = pixel > 0 ? pixel : Gfx.pixel();
        return Math.max(p, Math.round(size / p) * p);
    }

    protected static float random(float from, float to) {
        return from + (to - from) * RANDOM.nextFloat();
    }

    protected static float approach(float from, float to, float speed, float dt) {
        return Anim.lerp(from, to, 1 - (float) Math.exp(-speed * dt));
    }

    /** 12345 becomes 12,345. */
    static String number(int n) {
        String s = Integer.toString(n);
        StringBuilder b = new StringBuilder(s);
        for (int i = s.length() - 3; i > (n < 0 ? 1 : 0); i -= 3) b.insert(i, ',');
        return b.toString();
    }
}
