package de.slyrex.frosch.feature;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ProfileSettings;
import de.slyrex.frosch.config.ProfileSettings.Key;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HotkeyWheel;
import de.slyrex.frosch.ui.pages.Actions;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Own keys that turn a switch, use a look or open a page, and a wheel for eight more. They only do things of this mod (see Actions),
 * and only while the player plays: never while typing or in a screen.
 */
public final class Hotkeys {
    public static final int MOST = 24, SLICES = 8;
    /** Keys that can be held together with another one. */
    public static final int CTRL = 1, SHIFT = 2, ALT = 4;
    private static final String[] HELD_KEYS = {"key.keyboard.left.control", "key.keyboard.right.control", "key.keyboard.left.shift", "key.keyboard.right.shift",
            "key.keyboard.left.alt", "key.keyboard.right.alt"};
    /** How long the line about a key stays, in seconds. */
    private static final float STAYS = 1.6f;

    /**
     * Minecraft tells these when their key goes down, so that not even a very short press is missed. They are not in its list of keys,
     * and therefore not in its options. The last one belongs to the wheel.
     */
    private static final KeyMapping[] KEYS = new KeyMapping[MOST + 1];
    private static final KeyMapping[] HELD = new KeyMapping[HELD_KEYS.length];
    private static final boolean[] DOWN = new boolean[MOST + 1];

    private static String said, state;
    private static ItemStack saidIcon;
    private static long saidAt;

    private Hotkeys() {
    }

    /** Called once when the game starts. */
    public static void init() {
        ProfileSettings s = settings();
        s.keys.removeIf(k -> k == null || k.key == null || k.action == null);
        if (s.wheel.key == null) s.wheel.key = "";
        s.slices.replaceAll(id -> id == null ? "" : id);
        for (int i = 0; i < KEYS.length; i++) KEYS[i] = hidden("own" + i);
        for (int i = 0; i < HELD.length; i++) {
            HELD[i] = hidden("held" + i);
            HELD[i].setKey(key(HELD_KEYS[i]));
        }
        changed();
        HudElementRegistry.addLast(FroschClient.id("hotkeys"), Hotkeys::draw);
    }

    private static KeyMapping hidden(String name) {
        return new KeyMapping("key.froschmod." + name, InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), FroschClient.openKey().getCategory());
    }

    private static ProfileSettings settings() {
        return FroschConfig.get().profiles;
    }

    /** Minecraft's key with this name; nothing for "" and for names nobody knows. */
    public static InputConstants.Key key(String name) {
        try {
            return name.isEmpty() ? InputConstants.UNKNOWN : InputConstants.getKey(name);
        } catch (IllegalArgumentException e) {
            return InputConstants.UNKNOWN;
        }
    }

    // ---------- the keys of the player ----------

    /** Has to be called after every change of a key. */
    public static void changed() {
        ProfileSettings s = settings();
        for (int i = 0; i < MOST; i++) KEYS[i].setKey(i < s.keys.size() ? key(s.keys.get(i).key) : InputConstants.UNKNOWN);
        KEYS[MOST].setKey(key(s.wheel.key));
        KeyMapping.resetMapping();
        FroschConfig.save();
    }

    /** The key that does this, or null. */
    public static Key keyOf(String action) {
        for (Key k : settings().keys) if (k.action.equals(action)) return k;
        return null;
    }

    /** Gives an action a key, in place of the one it had. Without a name it loses its key. */
    public static void give(String action, String key, int held) {
        Key k = keyOf(action);
        if (key.isEmpty()) settings().keys.remove(k);
        else {
            if (k == null) {
                if (settings().keys.size() >= MOST) return;
                settings().keys.add(k = new Key());
            }
            k.action = action;
            k.key = key;
            k.held = held;
        }
        changed();
    }

    /** How a key is written: "Ctrl + G". */
    public static String text(Key k) {
        if (k.key.isEmpty()) return "No key";
        String name = k.key.startsWith("key.mouse.") ? "Mouse " + k.key.substring(10) : key(k.key).getDisplayName().getString();
        return ((k.held & CTRL) != 0 ? "Ctrl + " : "") + ((k.held & SHIFT) != 0 ? "Shift + " : "") + ((k.held & ALT) != 0 ? "Alt + " : "") + name;
    }

    /** CTRL, SHIFT or ALT for one of these keys, 0 for every other one. */
    public static int heldBit(String key) {
        for (int i = 0; i < HELD_KEYS.length; i++) if (HELD_KEYS[i].equals(key)) return 1 << i / 2;
        return 0;
    }

    /** What Minecraft or another mod does with this key, "" for nothing. Keys that only count together with F3 are no problem. */
    public static String clash(String key) {
        if (key.isEmpty()) return "";
        for (KeyMapping k : Minecraft.getInstance().options.keyMappings) {
            boolean withF3 = k.getName().startsWith("key.debug.") && !key.equals("key.keyboard.f3");
            if (!withF3 && !k.isUnbound() && k.saveString().equals(key)) return Component.translatable(k.getName()).getString();
        }
        return "";
    }

    // ---------- playing ----------

    /** Called every tick, also in the main menu (then mc.player is null). */
    public static void tick(Minecraft mc) {
        List<Key> keys = settings().keys;
        int held = 0;
        for (int i = 0; i < HELD.length; i++) if (HELD[i].isDown()) held |= 1 << i / 2;
        for (int i = 0; i <= MOST; i++) {
            boolean clicked = false;
            while (KEYS[i].consumeClick()) clicked = true;
            // a key that is held clicks again and again, but it only counts once
            boolean fresh = clicked && !DOWN[i];
            DOWN[i] = KEYS[i].isDown();
            if (!fresh || mc.player == null || mc.gui.screen() != null) continue;
            if (i == MOST) {
                if (wins(settings().wheel, held)) mc.gui.setScreen(new HotkeyWheel(key(settings().wheel.key)));
            } else if (i < keys.size() && wins(keys.get(i), held)) Actions.run(keys.get(i).action);
        }
    }

    /** "G" also works while sneaking or sprinting, but "Ctrl + G" goes first when there is one. */
    private static boolean wins(Key k, int held) {
        if ((k.held & held) != k.held) return false;
        for (Key o : settings().keys) if (stronger(o, k, held)) return false;
        return !stronger(settings().wheel, k, held);
    }

    private static boolean stronger(Key a, Key b, int held) {
        return a.key.equals(b.key) && (a.held & held) == a.held && Integer.bitCount(a.held) > Integer.bitCount(b.held);
    }

    // ---------- the line above the hotbar ----------

    /** Says what a key did: "Crosshair" and "on". */
    public static void say(String what, String how, ItemStack icon) {
        said = settings().sayKeys ? what : null;
        state = how;
        saidIcon = icon;
        saidAt = Anim.millis();
    }

    private static void draw(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (said == null) return;
        float age = (Anim.millis() - saidAt) / 1000f;
        Minecraft mc = Minecraft.getInstance();
        if (age > STAYS) said = null;
        if (said == null || mc.gui.screen() != null || mc.gui.hud.isHidden()) return;
        Gfx.begin(g);
        float in = Anim.out(Anim.clamp(age / 0.16f)), old = Gfx.fade(in * Anim.clamp((STAYS - age) / 0.25f));
        String what = Gfx.clip(said, 150);
        float w = 32 + Gfx.width(what) + (state.isEmpty() ? 0 : Gfx.width(state) + 6), x = Math.round((g.guiWidth() - w) / 2), y = g.guiHeight() - 82 + 4 * (1 - in);
        Gfx.shadow(x, y + 1, x + w, y + 19, 7, 8, 0x60000000);
        Gfx.glass(x, y, x + w, y + 18, 7, Gfx.alpha(Gfx.PANEL, 0.94f), Gfx.STROKE);
        Gfx.item(saidIcon, x + 7, y + 3, 12);
        Gfx.text(what, x + 24, y + 5, Gfx.TEXT);
        Gfx.textRight(state, x + w - 8, y + 5, state.equals("off") ? Gfx.MUTED : Gfx.ACCENT);
        Gfx.unfade(old);
        Gfx.end();
    }
}
