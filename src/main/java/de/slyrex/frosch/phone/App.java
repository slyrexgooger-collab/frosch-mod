package de.slyrex.frosch.phone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

/** One app. It stays alive while the game runs, so the player finds it the way they left it. */
abstract class App {
    /** The room for it: below the bar with the clock and above the line at the bottom. The app may paint the ground behind these two too. */
    protected float x1, y1, x2, y2;

    abstract void draw();

    /** One level up. False when the app is already at its start. */
    boolean back() {
        return false;
    }

    /** True if the phone should lie on its side. */
    boolean wide() {
        return false;
    }

    /** True if the app has a dark ground, also in the light design: then the clock is white. */
    boolean dark() {
        return !Style.light;
    }

    /** True if the glass is see-through, so that the game can be seen in it. */
    boolean clear() {
        return false;
    }

    boolean key(KeyEvent e) {
        return false;
    }

    /** A letter that no text field wanted. */
    boolean letter(int codepoint) {
        return false;
    }

    /** True while every key belongs to the app, for example in a game. */
    boolean wantsKeys() {
        return false;
    }

    /** It comes to the front, or leaves it. */
    void opened() {
    }

    void closed() {
    }

    protected final float w() {
        return x2 - x1;
    }

    protected final float cx() {
        return (x1 + x2) / 2;
    }

    protected static Minecraft mc() {
        return Minecraft.getInstance();
    }
}
