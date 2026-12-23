package de.slyrex.frosch.ui;

import de.slyrex.frosch.Calc;
import de.slyrex.frosch.FroschConfig;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

/** Calculator with keys to click. The menu page and the one next to the inventory share what was typed. */
public final class Calculator {
    public static final int COLUMNS = 5, GAP = 3;
    private static final String DEL = "del";
    private static final String[] KEYS = {
            "C", DEL, "(", ")", "÷",
            "7", "8", "9", "k", "×",
            "4", "5", "6", "m", "−",
            "1", "2", "3", "b", "+",
            "0", ".", "%", "^", "="};

    public static final TextField INPUT = new TextField("Click the keys or type", 120, s -> changed())
            .only(Calculator::allowed).typing(Calculator::typing).enter(Calculator::equals);

    /** Result of what is typed right now; null while there is nothing to calculate. */
    private static Double result;
    /** Result of the last finished calculation. */
    private static double answer;
    /** "=" was pressed: the next digit starts a new calculation, an operator goes on with the result. */
    private static boolean done;

    private Calculator() {
    }

    static boolean allowed(int c) {
        return "0123456789.,+-*/x:%^()kmbtKMBT ×÷−".indexOf(c) >= 0;
    }

    // ---------- calculating ----------

    private static void changed() {
        done = false;
        result = Calc.live(INPUT.get());
    }

    private static void typing(int c) {
        startNew(c);
        String key = switch (c) {
            case '*', 'x' -> "×";
            case '/', ':' -> "÷";
            case '-' -> "−";
            case ',' -> ".";
            default -> Character.toString(Character.toLowerCase(c));
        };
        flash(key);
    }

    private static void startNew(int c) {
        if (done && (Character.isDigit(c) || c == '.' || c == ',' || c == '(')) INPUT.set("");
        done = false;
    }

    public static void equals() {
        flash("=");
        if (result == null) {
            if (!INPUT.isEmpty()) Ui.sound(SoundEvents.FROG_HURT, 1.2f, 0.35f);
            return;
        }
        String text = INPUT.trimmed(), plain = Calc.formatPlain(result);
        answer = result;
        if (!text.equals(plain)) remember(text + "=" + plain);
        INPUT.set(plain);
        done = true;
    }

    private static void remember(String line) {
        List<String> h = FroschConfig.get().calcHistory;
        h.remove(line);
        h.add(0, line);
        while (h.size() > 30) h.remove(h.size() - 1);
        FroschConfig.save();
    }

    /** Puts a number behind what is there: added after a finished number, else just written. */
    static void add(double value) {
        if (done) done = false;
        INPUT.insert(endsWithNumber() ? "+" + Calc.formatPlain(value) : Calc.formatPlain(value));
    }

    private static boolean endsWithNumber() {
        String t = INPUT.trimmed();
        return !t.isEmpty() && "+-*/x:^(×÷−".indexOf(t.charAt(t.length() - 1)) < 0;
    }

    /** Multiplies or divides everything that was typed. */
    private static void whole(String op) {
        String t = INPUT.trimmed();
        if (t.isEmpty()) return;
        boolean sum = t.substring(1).matches(".*[+\\-−].*");
        INPUT.set("");
        INPUT.insert((sum ? "(" + t + ")" : t) + op);
    }

    private static void press(String key) {
        flash(key);
        switch (key) {
            case "C" -> INPUT.clear();
            case DEL -> INPUT.backspace();
            case "=" -> equals();
            default -> {
                startNew(key.charAt(0));
                INPUT.insert(key);
            }
        }
        Ui.focus(INPUT);
    }

    // ---------- drawing ----------

    /** Input and result. Returns the y below it. */
    public static int display(int x, int y, int w) {
        Gfx.round(x, y, x + w, y + 46, 8, Gfx.WELL);
        Gfx.outline(x, y, x + w, y + 46, 8, Gfx.STROKE_SOFT);
        INPUT.draw(x + 3, y + 3, w - 6);
        if (result == null) {
            Gfx.textRight(INPUT.isEmpty() ? "0" : "…", x + w - 9, y + 27, Gfx.DIM);
            return y + 50;
        }
        String big = Calc.formatLong(result);
        float size = 14;
        while (size > 8 && Gfx.measure(true, size, big) > w - 18) size -= 1;
        float a = Anim.on(Anim.id("calcResult"), Ui.over(x, y + 22, x + w, y + 46));
        float bw = Gfx.measure(true, size, big);
        Gfx.text(true, size, big, x + w - 9 - bw, y + 30 - size / 2, Gfx.lerpColor(Gfx.ACCENT, Gfx.TEXT, a * 0.6f));
        String small = Calc.formatShort(result), stacks = Calc.formatStacks(result);
        if (small.equals(big)) small = "";
        Gfx.smallRight(Gfx.clipSmall(small + (small.isEmpty() || stacks.isEmpty() ? "" : " · ") + stacks, w - 18), x + w - 9, y + 38, Gfx.MUTED);
        Icon.COPY.draw(x + 11, y + 33, 9, Gfx.alpha(Gfx.MUTED, a));
        Ui.tip(x, y + 22, x + w, y + 46, "Click to copy. Right click copies the short form.");
        Double r = result;
        Ui.hit(x, y + 22, x + w, y + 46, () -> Ui.copy(Calc.formatPlain(r)));
        Ui.hitRight(x, y + 22, x + w, y + 46, () -> Ui.copy(Calc.formatShort(r).replace(',', '.')));
        return y + 50;
    }

    /** The small display next to the inventory: input on top, result below. Returns the y below it. */
    static int smallDisplay(int x, int y, int w, Icon icon, String hint, Runnable action) {
        Gfx.round(x, y, x + w, y + 34, 7, Gfx.WELL);
        Gfx.outline(x, y, x + w, y + 34, 7, Gfx.STROKE_SOFT);
        INPUT.draw(x + 2, y + 2, w - 19);
        Ui.iconButton(x + w - 16, y + 3, 14, icon, hint, action);
        if (result == null) {
            Gfx.textRight(INPUT.isEmpty() ? "0" : "…", x + w - 6, y + 21, Gfx.DIM);
            return y + 38;
        }
        String big = Calc.formatLong(result), small = Calc.formatShort(result);
        float size = 12;
        while (size > 7 && Gfx.measure(true, size, big) > w - 12) size -= 0.5f;
        float a = Anim.on(Anim.id("calcResult"), Ui.over(x, y + 18, x + w, y + 34)), bw = Gfx.measure(true, size, big);
        Gfx.text(true, size, big, x + w - 6 - bw, y + 26 - size / 2, Gfx.lerpColor(Gfx.ACCENT, Gfx.TEXT, a * 0.6f));
        if (!small.equals(big) && Gfx.width(small) + bw < w - 18) Gfx.small(small, x + 6, y + 23, Gfx.MUTED);
        Ui.tip(x, y + 18, x + w, y + 34, "Click to copy. Right click copies the short form.");
        Double r = result;
        Ui.hit(x, y + 18, x + w, y + 34, () -> Ui.copy(Calc.formatPlain(r)));
        Ui.hitRight(x, y + 18, x + w, y + 34, () -> Ui.copy(Calc.formatShort(r).replace(',', '.')));
        return y + 38;
    }

    /** The keys. Returns the y below them. */
    public static int keys(int x, int y, int w, int keyH) {
        float kw = (w - GAP * (COLUMNS - 1)) / (float) COLUMNS;
        for (int i = 0; i < KEYS.length; i++) {
            int c = i % COLUMNS, r = i / COLUMNS;
            key(KEYS[i], x + c * (kw + GAP), y + r * (keyH + GAP), kw, keyH);
        }
        return y + 5 * (keyH + GAP);
    }

    private static void key(String label, float x, float y, float w, float h) {
        long id = Anim.id("calc" + label);
        boolean hover = Ui.over(x, y, x + w, y + h), down = Ui.pressed(x, y, x + w, y + h);
        float push = Anim.spring(id, down ? 1 : 0, 800, 24), flash = Anim.to(id + 1, down ? 1 : 0, down ? 40 : 7), a = Anim.on(id + 2, hover);
        int base, text;
        if (label.equals("=")) {
            base = Gfx.ACCENT;
            text = Gfx.ON_ACCENT;
        } else if ("÷×−+".contains(label)) {
            base = 0xFF000000 | Gfx.mix(Gfx.PANEL, Gfx.ACCENT, 0.24f);
            text = Gfx.ACCENT;
        } else if ("kmb".contains(label)) {
            base = 0xFF000000 | Gfx.mix(Gfx.PANEL, Gfx.GOLD, 0.16f);
            text = Gfx.GOLD;
        } else if (Character.isDigit(label.charAt(0)) || label.equals(".")) {
            base = 0xFF000000 | Gfx.mix(Gfx.PANEL, 0xFFFFFF, 0.13f);
            text = Gfx.TEXT;
        } else {
            base = 0xFF000000 | Gfx.mix(Gfx.PANEL, 0xFFFFFF, 0.05f);
            text = label.equals("C") ? Gfx.RED : Gfx.MUTED;
        }
        int top = 0xFF000000 | Gfx.mix(base, label.equals("=") ? 0xFFFFFF : Gfx.ACCENT, 0.12f * a + 0.55f * Anim.clamp(flash));
        // the key has an edge below it and sinks into it
        float sink = 1.6f * Math.max(-0.4f, Math.min(1.2f, push));
        Gfx.round(x, y + 1.5f, x + w, y + h, 5, 0xFF000000 | Gfx.mix(base, 0x000000, 0.45f));
        Gfx.round(x, y + sink, x + w, y + h - 1.6f + sink, 5, top);
        float cx = x + w / 2, cy = y + (h - 1.6f) / 2 + sink;
        if (label.equals(DEL)) Icon.BACKSPACE.draw(cx, cy, 11, Gfx.TEXT);
        else Gfx.centered(true, 9, label, cx, cy - 4.5f, text);
        Ui.hit(x, y, x + w, y + h, () -> press(label));
    }

    /** Lights up a key that was typed on the keyboard. */
    private static void flash(String label) {
        long id = Anim.id("calc" + label);
        Anim.set(id + 1, 1);
        Anim.kick(id, 22);
    }

    /** Row of small functions. The last ones are given by the caller, e.g. the value of the inventory. */
    public static int functions(int x, int y, int w, String extra, String hint, Runnable action) {
        String[] names = {"×64", "÷64", "×27", "Ans", extra};
        String[] hints = {"Price of one item to the price of a stack", "Price of a stack to the price of one item", "Stacks to a shulker box",
                "Puts in the last result", hint};
        int n = extra == null ? 4 : 5;
        float text = 0, bx = x;
        for (int i = 0; i < n; i++) text += Gfx.smallWidth(names[i]);
        float space = (w - GAP * (n - 1) - text) / n;
        for (int i = 0; i < n; i++, bx += Gfx.smallWidth(names[i - 1]) + space + GAP) {
            String name = names[i];
            float bw = Gfx.smallWidth(name) + space;
            long id = Anim.id("calcFn" + i);
            float a = Anim.on(id, Ui.over(bx, y, bx + bw, y + 14)), press = Anim.spring(id + 1, Ui.pressed(bx, y, bx + bw, y + 14) ? 1 : 0, 700, 26);
            Gfx.push();
            Gfx.zoom(1 - 0.07f * press, bx + bw / 2, y + 7);
            Gfx.pill(bx, y, bx + bw, y + 14, Gfx.lerpColor(Gfx.CARD_HOVER, Gfx.ACCENT_BG, a));
            Gfx.smallCentered(name, bx + bw / 2, y + 4, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
            Gfx.pop();
            Ui.tip(bx, y, bx + bw, y + 14, hints[i]);
            Ui.hit(bx, y, bx + bw, y + 14, i == 4 ? () -> {
                action.run();
                Ui.focus(INPUT);
            } : () -> {
                if (name.equals("Ans")) add(answer);
                else whole(name);
                Ui.focus(INPUT);
            });
        }
        return y + 18;
    }

    /** Finished calculations, newest first. A click takes the result over. Returns the y below the list. */
    public static int history(int x, int y, int w, int max) {
        List<String> h = FroschConfig.get().calcHistory;
        if (h.isEmpty()) return Ui.empty(x, y, w, Icon.CLOCK, "Nothing here yet");
        for (int i = 0; i < Math.min(max, h.size()); i++) {
            String line = h.get(i);
            int eq = line.lastIndexOf('=');
            if (eq < 0) continue;
            String number = line.substring(eq + 1), value;
            try {
                value = Calc.formatLong(Double.parseDouble(number));
            } catch (NumberFormatException e) {
                value = number;
            }
            if (Ui.visible(y, y + 22)) {
                Ui.surface(Anim.id("calcLine", i), x, y, x + w, y + 22, 6, false);
                Gfx.small(Gfx.clipSmall(line.substring(0, eq), w - 14), x + 7, y + 4, Gfx.MUTED);
                Gfx.bold(Gfx.clipBold(value, w - 14), x + 7, y + 11.5f, Gfx.TEXT);
                Ui.hit(x, y, x + w, y + 22, () -> {
                    done = false;
                    INPUT.insert(endsWithNumber() ? "+" + number : number);
                    Ui.focus(INPUT);
                });
                Ui.hitRight(x, y, x + w, y + 22, () -> Ui.copy(number));
            }
            y += 25;
        }
        return y;
    }
}
