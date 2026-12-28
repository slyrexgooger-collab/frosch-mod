package de.slyrex.frosch.phone;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.Calc;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.input.KeyEvent;

import java.math.BigDecimal;
import java.math.MathContext;

/** The calculator, with keys for the mouse and for the keyboard. */
final class CalculatorApp extends App {
    private static final String[] KEYS = {"C", "( )", "%", "÷", "7", "8", "9", "×", "4", "5", "6", "−", "1", "2", "3", "+", "k", "0", ".", "="};
    private String text = "", last = "";
    private boolean done;

    @Override
    boolean dark() {
        return true;
    }

    @Override
    boolean key(KeyEvent e) {
        switch (e.key()) {
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> press("=");
            case InputConstants.KEY_BACKSPACE -> press("<");
            case InputConstants.KEY_DELETE -> press("C");
            default -> {
                if (!e.isPaste()) return false;
                for (char c : mc().keyboardHandler.getClipboard().toCharArray()) if (text.length() < 60) letter(c);
            }
        }
        return true;
    }

    @Override
    boolean letter(int cp) {
        String s = switch (cp) {
            case '*' -> "×";
            case '/', ':' -> "÷";
            case '-' -> "−";
            case ',' -> ".";
            default -> new String(Character.toChars(cp));
        };
        if ("0123456789+−×÷%().kmbKMB".contains(s)) add(s.toLowerCase(java.util.Locale.ROOT));
        else if (s.equals("=")) press("=");
        return true;
    }

    private void add(String s) {
        // a digit after a result starts again, a sign goes on with it
        if (done && (Character.isDigit(s.charAt(0)) || s.equals("("))) text = "";
        done = false;
        if (text.length() < 60) text += s;
    }

    private void press(String k) {
        switch (k) {
            case "C" -> {
                text = last = "";
                done = false;
            }
            case "<" -> {
                if (!text.isEmpty()) text = text.substring(0, text.length() - 1);
                done = false;
            }
            case "( )" -> add(open() > 0 && !text.isEmpty() && "+−×÷(".indexOf(text.charAt(text.length() - 1)) < 0 ? ")" : "(");
            case "=" -> {
                Double v = Calc.live(text);
                if (v == null) return;
                last = text;
                text = number(v);
                done = true;
            }
            default -> add(k);
        }
    }

    private int open() {
        int n = 0;
        for (char c : text.toCharArray()) n += c == '(' ? 1 : c == ')' ? -1 : 0;
        return n;
    }

    private static String number(double v) {
        return new BigDecimal(v).round(new MathContext(12)).stripTrailingZeros().toPlainString().replace('-', '−');
    }

    @Override
    void draw() {
        Gfx.round(x1, y1 - PhoneScreen.BAR, x2, y2 + PhoneScreen.FOOT, 14, 0xFF000000);
        float gap = 5, cell = (w() - 2 * 9 - 3 * gap) / 4, y = y2 - 8 - 5 * cell - 4 * gap, right = x2 - 12;
        String show = text.isEmpty() ? "0" : text;
        float size = Math.min(30, 30 * (w() - 26) / Math.max(1, Gfx.measure(false, 30, show)));
        if (size < 11) {
            // the end of a long line is what counts
            size = 11;
            while (Gfx.measure(false, size, show) > w() - 26) show = show.substring(1);
        }
        Kit.right(false, size, show, right, y - 16 - size, 0xFFFFFFFF);
        Double live = done || text.isEmpty() ? null : Calc.live(text);
        String above = done ? last + " =" : live != null && !number(live).equals(text) ? "= " + number(live) : "";
        Kit.right(false, 8, Gfx.clip(above, w() - 26, false, 8), right, y - 62, 0xFF98989F);
        if (!text.isEmpty()) Kit.icon(Icon.BACKSPACE, x1 + 17, y - 58, 12, 0xFF98989F, () -> press("<"));
        for (int i = 0; i < KEYS.length; i++) {
            String k = KEYS[i];
            float cx = x1 + 9 + cell / 2 + i % 4 * (cell + gap), cy = y + cell / 2 + i / 4 * (cell + gap), r = cell / 2;
            boolean side = i % 4 == 3, up = i < 3, over = Ui.over(cx - r, cy - r, cx + r, cy + r), down = Ui.pressed(cx - r, cy - r, cx + r, cy + r);
            int c = side ? 0xFFFF9F0A : up ? 0xFFA5A5A5 : 0xFF333336;
            float a = Anim.to(Anim.id("calcKey", i), down ? 0.5f : over ? 0.16f : 0, 22);
            Gfx.circle(cx, cy, r, Gfx.lerpColor(c, 0xFFFFFFFF, a));
            Gfx.centered(false, k.length() > 1 ? 11 : 15, k, cx, cy - (k.length() > 1 ? 6.2f : 8.4f), up ? 0xFF000000 : 0xFFFFFFFF);
            Ui.hit(cx - r, cy - r, cx + r, cy + r, () -> press(k));
        }
        Ui.tip(x1 + 9, y + 4 * (cell + gap), x1 + 9 + cell, y2, "k = thousand, so 5k is 5000");
    }
}
