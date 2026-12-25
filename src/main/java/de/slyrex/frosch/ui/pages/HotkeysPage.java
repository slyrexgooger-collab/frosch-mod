package de.slyrex.frosch.ui.pages;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ProfileSettings;
import de.slyrex.frosch.config.ProfileSettings.Key;
import de.slyrex.frosch.feature.Hotkeys;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HotkeyWheel;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import de.slyrex.frosch.ui.pages.Actions.Action;
import de.slyrex.frosch.ui.pages.Actions.Group;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ObjIntConsumer;

/** Own keys for switches, looks, outfits and pages, and the wheel. On the left are the keys, on the right is what they can do. */
public class HotkeysPage extends Page {
    private static final String[] TABS = {"Keys", "Wheel"};
    private static final int LINE = 28, PICK = 20;
    private static int tab;

    private final Scroll list = new Scroll(), picks = new Scroll();
    private final TextField search = new TextField("Search in this list", 30).icon(Icon.SEARCH);
    /** What Minecraft does with a key, so that nobody has to look it up in every frame. */
    private final Map<String, String> clashes = new HashMap<>();
    private Group group;
    private List<Action> actions;
    /** The key that is changed on the right, and the place of the wheel. */
    private Key chosen;
    private int slice;

    public HotkeysPage() {
        if (!settings().keys.isEmpty()) chosen = settings().keys.get(0);
        open(Group.SWITCHES);
    }

    private static ProfileSettings settings() {
        return FroschConfig.get().profiles;
    }

    private void open(Group g) {
        group = g;
        actions = Actions.of(g);
        search.clear();
        picks.top();
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        int wanted = Ui.wantedPart();
        if (wanted >= 0 && wanted < TABS.length) tab = wanted;
        Ui.part(tab);
        int left = Math.max(160, w() * 47 / 100), below = Ui.tabs("hotkeyTabs", x1, y, left, TABS, tab, i -> tab = i);
        if (tab == 0) keys(below, left);
        else wheel(below, left);
        picker(x1 + left + 12, y, x2 - x1 - left - 12);
        return bottom;
    }

    // ---------- keys ----------

    private void keys(int y, int w) {
        List<Key> all = settings().keys;
        if (all.size() < Hotkeys.MOST) Ui.primary(x1, y, w, 20, Icon.PLUS, "Add a key", () -> ask(new Key(), x1 + 10, y + 24));
        else Gfx.smallCentered("There is no room for more keys", x1 + w / 2f, y + 7, Gfx.MUTED);
        int start = list.begin(x1 - 1, y + 25, x1 + w + 4, bottom), at = start + 1;
        if (all.isEmpty()) at = Ui.empty(x1, at, w, Icon.KEYBOARD, "A key can do everything that is on the right");
        for (int i = 0; i < all.size(); i++, at += LINE + 4) if (Ui.visible(at, at + LINE)) line(all.get(i), at, w);
        at = Ui.toggle(x1, at + 4, w, "Say what a key did", "A small line above your hotbar", settings().sayKeys, v -> settings().sayKeys = v);
        list.end(start, at);
    }

    private void line(Key k, int y, int w) {
        Action a = Actions.get(k.action);
        int caps = Math.min(96, w * 36 / 100);
        float x = x1 + caps + 12, room = x1 + w - 24 - x;
        Ui.surface(Anim.id("hotkey", System.identityHashCode(k)), x1, y, x1 + w, y + LINE, 7, k == chosen);
        Ui.hit(x1, y, x1 + w, y + LINE, () -> choose(k));
        cap(k, x1 + 6, y + 5, caps, 17);
        String clash = clashes.computeIfAbsent(k.key, Hotkeys::clash);
        if (!clash.isEmpty()) {
            room -= 14;
            Icon.WARNING.draw(x1 + w - 30, y + LINE / 2f, 10, Gfx.GOLD);
            Ui.tip(x1 + w - 37, y, x1 + w - 23, y + LINE, "Minecraft uses this key too: " + clash);
        }
        if (a == null) Gfx.text(Gfx.clip(k.action.isEmpty() ? "Pick what it does" : "This is gone", room), x, y + 10, Gfx.GOLD);
        else {
            Gfx.item(a.icon(), x, y + 7, 14);
            Gfx.text(Gfx.clip(a.title(), room - 19), x + 19, y + 6, k == chosen ? Gfx.ACCENT : Gfx.TEXT);
            Gfx.small(a.on() == null ? a.group().title : a.isOn() ? "Is on" : "Is off", x + 19, y + 17, Gfx.MUTED);
        }
        Ui.deleteButton(x1 + w - 21, y + 5, k, "Delete", () -> {
            settings().keys.remove(k);
            if (chosen == k) chosen = null;
            Hotkeys.changed();
        });
    }

    private void choose(Key k) {
        chosen = k;
        Action a = Actions.get(k.action);
        if (a != null && a.group() != group) open(a.group());
    }

    /** A key like on a keyboard. A click asks for another one. */
    private void cap(Key k, float x, float y, float w, float h) {
        boolean over = Ui.over(x, y, x + w, y + h);
        float a = Anim.on(Anim.id("cap", System.identityHashCode(k)), over);
        cap(k.key.isEmpty() ? "Set a key" : Hotkeys.text(k), x, y, w, h, Gfx.lerpColor(Gfx.CARD_HOVER, Gfx.ACCENT_BG, a), k.key.isEmpty() ? Gfx.GOLD : Gfx.TEXT);
        Ui.hit(x, y, x + w, y + h, () -> ask(k, x, y + h + 4));
        if (over) Ui.tooltip("Click and press another key");
    }

    private static void cap(String text, float x, float y, float w, float h, int color, int ink) {
        Gfx.round(x, y + 2, x + w, y + h + 2, 4, Gfx.WELL);
        Gfx.round(x, y, x + w, y + h, 4, color);
        Gfx.outline(x, y, x + w, y + h, 4, Gfx.STROKE);
        Gfx.smallCentered(Gfx.clipSmall(text, w - 6), x + w / 2, y + h / 2 - 3.5f, ink);
    }

    /** Waits for a key and gives it to this one. A new one is put into the list. */
    private void ask(Key k, float x, float y) {
        Ui.focus(null);
        Ui.popup(new KeyPopup((key, held) -> {
            k.key = key;
            k.held = held;
            if (k != settings().wheel) {
                if (!settings().keys.contains(k)) settings().keys.add(k);
                chosen = k;
            }
            clashes.clear();
            Hotkeys.changed();
        }), x, y);
    }

    // ---------- the wheel ----------

    private void wheel(int y, int w) {
        Key k = settings().wheel;
        int cap = Math.min(96, w * 40 / 100);
        Ui.card(x1, y, x1 + w, y + LINE);
        Gfx.text(Gfx.clip("Key for the wheel", w - cap - 20), x1 + 9, y + 10, Gfx.TEXT);
        cap(k, x1 + w - cap - 6, y + 5, cap, 17);
        String clash = clashes.computeIfAbsent(k.key, Hotkeys::clash);
        String text = !clash.isEmpty() ? "Minecraft uses this key too: " + clash : k.key.isEmpty() ? "Give the wheel a key first." : "Hold the key, point with the mouse and let go.";
        Gfx.smallCentered(Gfx.clipSmall(text, w), x1 + w / 2f, y + LINE + 7, clash.isEmpty() && !k.key.isEmpty() ? Gfx.MUTED : Gfx.GOLD);
        y += LINE + 18;
        float high = bottom - y - 4, tile = Math.min(40, Math.min(w, high) / 5.2f), r = Math.min(Math.min(w, high) / 2 - tile * 0.58f, 100), cx = x1 + w / 2f, cy = y + high / 2;
        HotkeyWheel.draw("wheelPage", cx, cy, r, tile, slice, 1);
        for (int i = 0; i < Hotkeys.SLICES; i++) {
            float[] at = HotkeyWheel.at(i, cx, cy, r);
            int pick = i;
            Action a = Actions.get(HotkeyWheel.slice(i));
            if (a != null) Ui.tip(at[0] - tile / 2, at[1] - tile / 2, at[0] + tile / 2, at[1] + tile / 2, a.title());
            Ui.hit(at[0] - tile / 2, at[1] - tile / 2, at[0] + tile / 2, at[1] + tile / 2, () -> {
                slice = pick;
                if (a != null && a.group() != group) open(a.group());
            });
        }
        Action a = Actions.get(HotkeyWheel.slice(slice));
        Gfx.centered(true, Gfx.BODY, Gfx.clipBold(a == null ? "Empty" : a.title(), 2 * r - tile - 8), cx, cy - 7, a == null ? Gfx.MUTED : Gfx.TEXT);
        Gfx.smallCentered(a == null ? "Pick something" : a.group().title, cx, cy + 4, Gfx.MUTED);
    }

    // ---------- what a key can do ----------

    private void picker(int x, int y, int w) {
        boolean keys = tab == 0;
        y = Ui.section(x, y, w, keys ? "What the key does" : "What is on this place");
        if (keys && chosen == null) {
            Ui.empty(x, y, w, Icon.KEYBOARD, settings().keys.isEmpty() ? "Add a key first" : "Click a key on the left");
            return;
        }
        int cx = x;
        for (Group g : Group.values()) {
            if (cx > x && cx + Gfx.width(g.title) + 16 > x + w) {
                cx = x;
                y += 20;
            }
            cx = Ui.chip(cx, y, g.title, g == group, () -> open(g));
        }
        search.draw(x, y + 21, w);
        String now = keys ? chosen.action : HotkeyWheel.slice(slice), wish = search.trimmed().toLowerCase(Locale.ROOT);
        int start = picks.begin(x, y + 43, x + w, bottom), at = start;
        if (!keys && !now.isEmpty() && wish.isEmpty()) at = pick(null, x, at, w, false);
        int before = at;
        for (Action a : actions) {
            if ((a.title() + " " + a.about()).toLowerCase(Locale.ROOT).contains(wish)) at = pick(a, x, at, w, a.id().equals(now));
        }
        if (at == before) at = Ui.empty(x, at + 4, w, Icon.SEARCH, wish.isEmpty() ? "There is nothing here yet" : "Nothing with this name");
        picks.end(start, at);
    }

    /** One line of the list; null empties the place. */
    private int pick(Action a, int x, int y, int w, boolean on) {
        if (!Ui.visible(y, y + PICK)) return y + PICK;
        boolean over = Ui.over(x, y, x + w - 4, y + PICK);
        String title = a == null ? "Nothing" : a.title();
        if (over || on) Gfx.round(x, y + 1, x + w - 4, y + PICK - 1, 5, on ? Gfx.ACCENT_BG : Gfx.CARD_HOVER);
        if (a == null) Icon.CLOSE.draw(x + 12, y + 10, 9, Gfx.MUTED);
        else Gfx.item(a.icon(), x + 5, y + 3, 14);
        float room = w - 46, wide = Math.min(room, Gfx.width(title));
        Gfx.text(Gfx.clip(title, room), x + 25, y + 6, on ? Gfx.ACCENT : Gfx.TEXT);
        // the explanation takes what is left of the line
        if (a != null && room - wide > 40) Gfx.small(Gfx.clipSmall(a.about(), room - wide - 8), x + 33 + wide, y + 7, Gfx.DIM);
        if (on) Icon.CHECK.draw(x + w - 13, y + 10, 9, Gfx.ACCENT);
        String id = a == null ? "" : a.id();
        Ui.hit(x, y, x + w - 4, y + PICK, () -> {
            if (tab == 1) HotkeyWheel.put(slice, id);
            else if (chosen != null) {
                chosen.action = id;
                FroschConfig.save();
            }
        });
        return y + PICK;
    }

    // ---------- pressing a key ----------

    /** Waits until the player presses a key, alone or together with Ctrl, Shift or Alt. */
    static final class KeyPopup implements Ui.Popup {
        private static final int WIDE = 190;
        private final ObjIntConsumer<String> set;
        /** Ctrl, Shift or Alt that was pressed alone. It counts when it is let go. */
        private String alone;
        private boolean done;

        KeyPopup(ObjIntConsumer<String> set) {
            this.set = set;
        }

        @Override
        public int width() {
            return WIDE;
        }

        @Override
        public int height() {
            return 66;
        }

        @Override
        public void draw(int x, int y) {
            // not closed right when the key goes down, because its letter comes a moment later and would start the search
            if (done) Ui.closePopup();
            else if (alone != null && !InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), Hotkeys.key(alone).getValue())) take(alone, 0);
            float cx = x + WIDE / 2f;
            Gfx.boldCentered(alone == null ? "Press a key" : "And now the other key", cx, y + 9, Gfx.TEXT);
            Gfx.smallCentered("Also together with Ctrl, Shift or Alt", cx, y + 23, Gfx.MUTED);
            int left = Math.round(cx - (Gfx.width("Mouse 4") + Gfx.width("Mouse 5") + Gfx.width("No key") + 56) / 2f);
            left = Ui.chip(left, y + 40, "Mouse 4", false, () -> take("key.mouse.4", 0));
            left = Ui.chip(left, y + 40, "Mouse 5", false, () -> take("key.mouse.5", 0));
            Ui.chip(left, y + 40, "No key", false, () -> take("", 0));
        }

        @Override
        public boolean key(KeyEvent e) {
            String name = InputConstants.getKey(e).getName();
            int mods = e.modifiers();
            if (done) return true;
            if (Hotkeys.heldBit(name) != 0) alone = name;
            else take(name, ((mods & InputConstants.MOD_CONTROL) != 0 ? Hotkeys.CTRL : 0) | ((mods & InputConstants.MOD_SHIFT) != 0 ? Hotkeys.SHIFT : 0)
                    | ((mods & InputConstants.MOD_ALT) != 0 ? Hotkeys.ALT : 0));
            return true;
        }

        private void take(String key, int held) {
            done = true;
            set.accept(key, held);
        }
    }

    // ---------- card ----------

    /** The small moving picture on the card of this page: a key goes down, and something jumps out of it. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        Module[] out = {Module.CROSSHAIR, Module.COSMETICS, Module.HUD, Module.ZOOM};
        String[] letters = {"G", "V", "H", "R"};
        float beat = t * 0.55f, part = beat % 1, size = Math.min(x2 - x1, y2 - y1) * 0.46f, cx = (x1 + x2) / 2, floor = y2 - (y2 - y1) * 0.12f;
        int n = (int) beat % out.length;
        float down = part < 0.1f ? part / 0.1f : Math.max(0, 1 - (part - 0.1f) / 0.12f), jump = Anim.clamp((part - 0.08f) / 0.7f), high = 4 * jump * (1 - jump);
        ItemStack stack = out[n].stack();
        float item = size * 0.62f * Math.min(1, 3 * Math.min(jump, 1 - jump) + 0.2f);
        if (jump > 0 && jump < 1) Gfx.item(stack, cx - item / 2, floor - size * 0.8f - high * size * 0.62f - item / 2, item);
        float top = floor - size + size * 0.12f * down;
        Gfx.round(cx - size * 0.62f, floor - size * 0.8f, cx + size * 0.62f, floor + 2, 5, Gfx.WELL);
        Gfx.round(cx - size * 0.62f, top, cx + size * 0.62f, floor - size * 0.12f + size * 0.12f * down, 5, Gfx.lerpColor(Gfx.CARD_HOVER, Gfx.ACCENT, 0.3f * down));
        Gfx.outline(cx - size * 0.62f, top, cx + size * 0.62f, floor - size * 0.12f + size * 0.12f * down, 5, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, Math.max(down, 0.6f * lift)));
        Gfx.centered(true, size * 0.42f, letters[n], cx, top + size * 0.22f, Gfx.lerpColor(Gfx.TEXT, Gfx.ACCENT, down));
    }
}
