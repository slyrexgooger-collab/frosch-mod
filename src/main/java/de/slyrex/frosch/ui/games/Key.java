package de.slyrex.frosch.ui.games;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.ui.Anim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.input.KeyEvent;

import java.util.HashSet;
import java.util.Set;

/** The keys all games understand: the arrows and the player's own keys for walking. */
enum Key {
    LEFT, RIGHT, UP, DOWN, JUMP, FLAG, PAUSE;

    /** A key counts as held at least this long, so that a short tap moves something too. */
    private static final long TAP = 110_000_000;
    /** Keys that are down right now. While a key is held, the computer sends it again and again. */
    private static final Set<Integer> HELD = new HashSet<>();

    private int code;
    private long since;

    static Key of(KeyEvent e) {
        Options o = Minecraft.getInstance().options;
        int k = e.key();
        Key key = k == InputConstants.KEY_LEFT || o.keyLeft.matches(e) ? LEFT
                : k == InputConstants.KEY_RIGHT || o.keyRight.matches(e) ? RIGHT
                : k == InputConstants.KEY_UP || o.keyUp.matches(e) ? UP
                : k == InputConstants.KEY_DOWN || o.keyDown.matches(e) ? DOWN
                : k == InputConstants.KEY_SPACE || e.isConfirmation() || o.keyJump.matches(e) ? JUMP
                : k == InputConstants.KEY_F ? FLAG : k == InputConstants.KEY_P ? PAUSE : null;
        if (key != null) {
            key.code = k;
            key.since = Anim.now();
        }
        return key;
    }

    /** False when the key was already down and only repeats itself. */
    static boolean fresh(KeyEvent e) {
        return HELD.add(e.key());
    }

    /** Called once in every picture. */
    static void look() {
        if (!HELD.isEmpty()) HELD.removeIf(k -> !down(k));
    }

    static void forget() {
        for (Key k : values()) k.code = 0;
    }

    boolean held() {
        return code != 0 && (Anim.now() - since < TAP || down(code));
    }

    private static boolean down(int code) {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), code);
    }
}
