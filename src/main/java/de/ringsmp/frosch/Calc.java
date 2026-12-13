package de.ringsmp.frosch;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Kleiner Rechner mit + - * / ^ ( ) und den Kürzeln k, m, b (Tausend, Million, Milliarde). */
public final class Calc {
    private final String s;
    private int pos;

    private Calc(String s) {
        this.s = s.toLowerCase(Locale.ROOT).replace(" ", "").replace(',', '.');
    }

    public static double eval(String input) {
        Calc c = new Calc(input);
        double v = c.expr();
        if (c.pos < c.s.length()) throw new IllegalArgumentException("Unerwartet: " + c.s.charAt(c.pos));
        return v;
    }

    private double expr() {
        double v = term();
        while (pos < s.length()) {
            char ch = s.charAt(pos);
            if (ch == '+') { pos++; v += term(); }
            else if (ch == '-') { pos++; v -= term(); }
            else break;
        }
        return v;
    }

    private double term() {
        double v = power();
        while (pos < s.length()) {
            char ch = s.charAt(pos);
            if (ch == '*' || ch == 'x') { pos++; v *= power(); }
            else if (ch == '/' || ch == ':') {
                pos++;
                double d = power();
                if (d == 0) throw new ArithmeticException("Division durch 0");
                v /= d;
            } else break;
        }
        return v;
    }

    private double power() {
        double v = unary();
        if (pos < s.length() && s.charAt(pos) == '^') {
            pos++;
            v = Math.pow(v, power());
        }
        return v;
    }

    private double unary() {
        if (pos < s.length() && s.charAt(pos) == '-') { pos++; return -unary(); }
        if (pos < s.length() && s.charAt(pos) == '+') { pos++; return unary(); }
        return atom();
    }

    private double atom() {
        if (pos < s.length() && s.charAt(pos) == '(') {
            pos++;
            double v = expr();
            if (pos >= s.length() || s.charAt(pos) != ')') throw new IllegalArgumentException("Fehlende )");
            pos++;
            return suffix(v);
        }
        int start = pos;
        while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) pos++;
        if (start == pos) throw new IllegalArgumentException("Zahl erwartet");
        return suffix(Double.parseDouble(s.substring(start, pos)));
    }

    private double suffix(double v) {
        if (pos < s.length()) {
            char ch = s.charAt(pos);
            if (ch == 'k') { pos++; return v * 1e3; }
            if (ch == 'm') { pos++; return v * 1e6; }
            if (ch == 'b') { pos++; return v * 1e9; }
            if (ch == 't') { pos++; return v * 1e12; }
        }
        return v;
    }

    /** 12.345.678,9 */
    public static String formatLong(double v) {
        DecimalFormat f = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.GERMANY));
        return f.format(v);
    }

    /** 12,35m */
    public static String formatShort(double v) {
        double a = Math.abs(v);
        String[] units = {"", "k", "m", "b", "t"};
        int i = 0;
        while (a >= 1000 && i < units.length - 1) { a /= 1000; i++; }
        BigDecimal bd = BigDecimal.valueOf(a).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        return (v < 0 ? "-" : "") + bd.toPlainString().replace('.', ',') + units[i];
    }
}
