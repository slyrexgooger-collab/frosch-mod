package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.util.StringUtil;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

/**
 * One line of text to type into. The page keeps the object, so the text stays when the window changes.
 * Works like a text field on the desktop: click and drag to select, double click for a word, triple
 * click for everything, Ctrl+A/C/X/V/Z, Ctrl+arrows, Home and End.
 */
public final class TextField {
    public static final int HEIGHT = 18;

    private final String hint;
    private final int maxLength;
    private final Consumer<String> onChange;
    private Runnable onEnter;
    private IntPredicate allowed = c -> true;
    private IntConsumer beforeTyping = c -> {
    };
    private Icon icon;
    private boolean bare;
    private float size = Gfx.BODY;

    private String value = "";
    private int cursor, mark;
    private float shift, x, y, w;
    private long blink, lastClick;
    private int clicks;
    private final Deque<String> undo = new ArrayDeque<>();

    public TextField(String hint, int maxLength, Consumer<String> onChange) {
        this.hint = hint;
        this.maxLength = maxLength;
        this.onChange = onChange;
    }

    public TextField(String hint, int maxLength) {
        this(hint, maxLength, s -> {
        });
    }

    /** What Enter does while the field has the focus. */
    public TextField enter(Runnable action) {
        onEnter = action;
        return this;
    }

    /** Only lets some characters in. */
    public TextField only(IntPredicate allowed) {
        this.allowed = allowed;
        return this;
    }

    /** Runs right before a typed character is added. */
    public TextField typing(IntConsumer action) {
        beforeTyping = action;
        return this;
    }

    public TextField icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public boolean hasIcon() {
        return icon != null;
    }

    /** Draws only the text; the box around it belongs to somebody else. */
    public TextField bare() {
        bare = true;
        size = 7;
        return this;
    }

    public String get() {
        return value;
    }

    public String trimmed() {
        return value.trim();
    }

    public boolean isEmpty() {
        return value.isBlank();
    }

    /** Changes the text without telling the page. */
    public TextField set(String text) {
        value = text == null ? "" : text.length() > maxLength ? text.substring(0, maxLength) : text;
        cursor = mark = value.length();
        undo.clear();
        return this;
    }

    public void clear() {
        set("");
        onChange.accept("");
    }

    public boolean focusedNow() {
        return Ui.focus() == this;
    }

    void focused() {
        blink = Anim.millis();
    }

    public void selectAll() {
        mark = 0;
        cursor = value.length();
    }

    boolean contains(float px, float py) {
        return px >= x && px < x + w && py >= y && py < y + HEIGHT;
    }

    // ---------- drawing ----------

    public void draw(float x, float y, float w) {
        this.x = x;
        this.y = y;
        this.w = w;
        // also while it is scrolled out of view, so that it keeps the focus
        if (!Ui.onlyPicture()) Ui.FIELDS.add(this);
        if (!Ui.visible(y, y + HEIGHT)) return;
        boolean on = focusedNow(), hover = Ui.over(x, y, x + w, y + HEIGHT);
        long id = System.identityHashCode(this);
        float a = Anim.to(id, on ? 1 : 0, 16), h = Anim.on(id + 1, hover);
        if (!bare) {
            if (a > 0.01f) Gfx.shadow(x, y, x + w, y + HEIGHT, 6, 5, Gfx.alpha(Gfx.ACCENT, 0.28f * a));
            Gfx.round(x, y, x + w, y + HEIGHT, 6, Gfx.lerpColor(Gfx.WELL, Gfx.theme().field, a));
            Gfx.outline(x, y, x + w, y + HEIGHT, 6, Gfx.lerpColor(Gfx.border(h), Gfx.ACCENT, a));
        }
        if (icon != null) icon.draw(x + 11, y + 9, 9, on ? Gfx.ACCENT : Gfx.DIM);

        float tx = textX(), room = room(), ty = y + 5 + (Gfx.BODY - size) / 2;
        float cx = Gfx.measure(false, size, value.substring(0, cursor)), all = Gfx.measure(false, size, value);
        // keep the cursor in sight
        if (cx - shift > room - 1) shift = cx - room + 1;
        if (cx - shift < 0) shift = cx;
        shift = Math.max(0, Math.min(shift, Math.max(0, all - room + 1)));

        if (value.isEmpty()) Gfx.text(false, size, Gfx.clip(hint, room, false, size), tx, ty, Gfx.DIM);
        boolean cut = all > room;
        if (cut) Ui.clip(tx - 1, y + 1, tx + room + 1, y + HEIGHT - 1);
        if (on && cursor != mark) {
            float from = Gfx.measure(false, size, value.substring(0, Math.min(cursor, mark)));
            float to = Gfx.measure(false, size, value.substring(0, Math.max(cursor, mark)));
            Gfx.round(tx + from - shift - 0.5f, y + 3, tx + to - shift + 0.5f, y + HEIGHT - 3, 2, Gfx.alpha(Gfx.ACCENT, 0.35f));
        }
        Gfx.text(false, size, value, tx - shift, ty, Gfx.TEXT);
        if (on) {
            float px = tx + Anim.to(id + 2, cx, 40) - shift;
            float t = (Anim.millis() - blink) % 1000 / 1000f;
            float show = t < 0.5f ? 1 : t < 0.6f ? 1 - (t - 0.5f) * 10 : t > 0.9f ? (t - 0.9f) * 10 : 0;
            Gfx.fill(px, y + 4, px + 1, y + HEIGHT - 4, Gfx.alpha(Gfx.ACCENT, show));
        }
        if (cut) Ui.unclip();

        if (hover) Ui.useTextCursor();
        Ui.hitSilent(x, y, x + w, y + HEIGHT, this::pressed);
        if (!value.isEmpty() && w > 60) Ui.remove(x + w - 9, y + 9, () -> {
            remember();
            value = "";
            cursor = mark = 0;
            Ui.focus(this);
            onChange.accept("");
        });
    }

    private float textX() {
        return x + (icon != null ? 20 : bare ? 1 : 7);
    }

    private float room() {
        return x + w - textX() - (w > 60 ? 17 : 6);
    }

    // ---------- mouse ----------

    private void pressed() {
        long now = Anim.millis();
        clicks = now - lastClick < 350 && focusedNow() ? clicks % 3 + 1 : 1;
        lastClick = now;
        Ui.focus(this);
        blink = now;
        int at = indexAt(Ui.mouseX);
        if (clicks == 3) selectAll();
        else if (clicks == 2) {
            mark = word(at, -1);
            cursor = word(at, 1);
        } else {
            cursor = at;
            if (!shiftDown()) mark = at;
            Ui.follow((px, py) -> cursor = indexAt(px));
        }
    }

    private static boolean shiftDown() {
        var window = Minecraft.getInstance().getWindow();
        return InputConstants.isKeyDown(window, InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(window, InputConstants.KEY_RSHIFT);
    }

    private int indexAt(float px) {
        float at = px - textX() + shift, pos = 0;
        for (int i = 0; i < value.length(); ) {
            int next = i + Character.charCount(value.codePointAt(i));
            float cw = Gfx.measure(false, size, value.substring(i, next));
            if (pos + cw / 2 > at) return i;
            pos += cw;
            i = next;
        }
        return value.length();
    }

    /** Next word border in a direction. */
    private int word(int from, int dir) {
        int i = from;
        if (dir < 0) {
            while (i > 0 && value.charAt(i - 1) == ' ') i--;
            while (i > 0 && value.charAt(i - 1) != ' ') i--;
        } else {
            while (i < value.length() && value.charAt(i) != ' ') i++;
            while (i < value.length() && value.charAt(i) == ' ') i++;
        }
        return i;
    }

    // ---------- keyboard ----------

    boolean typed(int cp) {
        if (!StringUtil.isAllowedChatCharacter(cp)) return false;
        if (allowed.test(cp)) beforeTyping.accept(cp);
        insert(Character.toString(cp));
        return true;
    }

    /** Puts a text at the cursor, in place of the selected part. */
    public void insert(String text) {
        StringBuilder add = new StringBuilder();
        text.codePoints().filter(c -> StringUtil.isAllowedChatCharacter(c) && allowed.test(c)).forEach(add::appendCodePoint);
        int from = Math.min(cursor, mark), to = Math.max(cursor, mark), room = maxLength - value.length() + to - from;
        if (add.length() > room) add.setLength(Math.max(0, room));
        if (add.isEmpty() && from == to) return;
        remember();
        value = value.substring(0, from) + add + value.substring(to);
        cursor = mark = from + add.length();
        changed();
    }

    /** Deletes the selected part or the character before the cursor. */
    public void backspace() {
        if (cursor != mark) insert("");
        else if (cursor > 0) delete(value.offsetByCodePoints(cursor, -1), cursor);
    }

    private void delete(int from, int to) {
        if (from == to) return;
        remember();
        value = value.substring(0, from) + value.substring(to);
        cursor = mark = from;
        changed();
    }

    private void remember() {
        undo.push(value);
        if (undo.size() > 60) undo.removeLast();
    }

    private void changed() {
        blink = Anim.millis();
        onChange.accept(value);
    }

    private String selected() {
        return value.substring(Math.min(cursor, mark), Math.max(cursor, mark));
    }

    boolean key(KeyEvent e) {
        int key = e.key();
        boolean ctrl = e.hasControlDownWithQuirk(), shift = e.hasShiftDown();
        var clipboard = Minecraft.getInstance().keyboardHandler;
        blink = Anim.millis();
        if (e.isSelectAll()) selectAll();
        else if (e.isCopy()) {
            if (cursor != mark) clipboard.setClipboard(selected());
        } else if (e.isPaste()) insert(clipboard.getClipboard());
        else if (e.isCut()) {
            if (cursor != mark) {
                clipboard.setClipboard(selected());
                insert("");
            }
        } else if (ctrl && key == InputConstants.KEY_Z) {
            if (!undo.isEmpty()) {
                value = undo.pop();
                cursor = mark = value.length();
                changed();
            }
        } else if (key == InputConstants.KEY_BACKSPACE) {
            if (cursor != mark) insert("");
            else if (cursor > 0) delete(ctrl ? word(cursor, -1) : value.offsetByCodePoints(cursor, -1), cursor);
        } else if (key == InputConstants.KEY_DELETE) {
            if (cursor != mark) insert("");
            else if (cursor < value.length()) delete(cursor, ctrl ? word(cursor, 1) : value.offsetByCodePoints(cursor, 1));
        } else if (key == InputConstants.KEY_LEFT) {
            if (cursor != mark && !shift && !ctrl) go(Math.min(cursor, mark), false);
            else if (cursor > 0) go(ctrl ? word(cursor, -1) : value.offsetByCodePoints(cursor, -1), shift);
        } else if (key == InputConstants.KEY_RIGHT) {
            if (cursor != mark && !shift && !ctrl) go(Math.max(cursor, mark), false);
            else if (cursor < value.length()) go(ctrl ? word(cursor, 1) : value.offsetByCodePoints(cursor, 1), shift);
        } else if (key == InputConstants.KEY_HOME) go(0, shift);
        else if (key == InputConstants.KEY_END) go(value.length(), shift);
        else if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
            if (onEnter == null) return false;
            onEnter.run();
        } else return false;
        return true;
    }

    private void go(int to, boolean select) {
        cursor = to;
        if (!select) mark = to;
    }
}
