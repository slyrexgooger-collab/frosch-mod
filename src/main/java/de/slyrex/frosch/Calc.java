package de.slyrex.frosch;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Calculator: + - * / ^ % ( ) and the endings k, m, b, t for thousand, million, billion and trillion. */
public final class Calc {
    private final String s;
    private int at;
    /** The last part was a plain percentage: 500 - 5% takes 5 percent off 500. */
    private boolean percent;

    private Calc(String input) {
        s = input.toLowerCase(Locale.ROOT).replace(" ", "").replace('×', '*').replace('x', '*').replace('·', '*')
                .replace('÷', '/').replace(':', '/').replace('−', '-').replace('–', '-');
    }

    /** Works out a complete calculation. */
    public static double eval(String input) {
        Calc c = new Calc(input);
        double v = c.sum();
        if (c.at < c.s.length()) throw new IllegalArgumentException("Unexpected: " + c.s.charAt(c.at));
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new ArithmeticException("Not a number");
        return v;
    }

    /** Result while the player is still typing: an unfinished end like "5+(" is left out. Null if nothing works. */
    public static Double live(String input) {
        for (String t = input.strip(); !t.isEmpty(); t = t.substring(0, t.length() - 1)) {
            try {
                return eval(t);
            } catch (ArithmeticException e) {
                return null;
            } catch (RuntimeException e) {
                char last = t.charAt(t.length() - 1);
                if (Character.isDigit(last) || last == ')') return null;
            }
        }
        return null;
    }

    private char peek() {
        return at < s.length() ? s.charAt(at) : 0;
    }

    private double sum() {
        double v = product();
        percent = false;
        while (peek() == '+' || peek() == '-') {
            boolean plus = s.charAt(at++) == '+';
            double r = product();
            if (percent) r *= v;
            v = plus ? v + r : v - r;
            percent = false;
        }
        return v;
    }

    private double product() {
        double v = signed();
        while (true) {
            char op = peek();
            if (op == '*' || op == '/') at++;
            else if (op != '(') return v; // 2(3+4) is a multiplication too
            double r = signed();
            v = op == '/' ? v / r : v * r;
            percent = false;
        }
    }

    private double signed() {
        if (peek() == '-') {
            at++;
            return -signed();
        }
        if (peek() == '+') {
            at++;
            return signed();
        }
        double v = ending(value());
        if (peek() == '^') {
            at++;
            v = Math.pow(v, signed());
            percent = false;
        }
        return v;
    }

    private double value() {
        percent = false;
        if (peek() == '(') {
            at++;
            double v = sum();
            // a bracket at the very end may be left open
            if (peek() == ')') at++;
            else if (at < s.length()) throw new IllegalArgumentException("Missing )");
            return v;
        }
        int from = at;
        while (Character.isDigit(peek()) || peek() == '.' || peek() == ',') at++;
        if (from == at) throw new IllegalArgumentException("Number expected");
        return Double.parseDouble(plain(s.substring(from, at)));
    }

    /** "1.000.000" and "1,234.5" are read the way they were meant; a single point or comma is the decimal point. */
    private static String plain(String n) {
        int dot = n.lastIndexOf('.'), comma = n.lastIndexOf(',');
        if (dot >= 0 && comma >= 0) return dot > comma ? n.replace(",", "") : n.replace(".", "").replace(',', '.');
        String sep = dot >= 0 ? "." : ",";
        return n.indexOf(sep) != n.lastIndexOf(sep) ? n.replace(sep, "") : n.replace(',', '.');
    }

    private double ending(double v) {
        while (true) {
            switch (peek()) {
                case 'k' -> v *= 1e3;
                case 'm' -> v *= 1e6;
                case 'b' -> v *= 1e9;
                case 't' -> v *= 1e12;
                case '%' -> {
                    v /= 100;
                    percent = true;
                }
                default -> {
                    return v;
                }
            }
            at++;
        }
    }

    // ---------- showing numbers ----------

    /** 12.345.678,9 */
    public static String formatLong(double v) {
        return new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.GERMANY)).format(v);
    }

    /** 12,35m */
    public static String formatShort(double v) {
        double a = Math.abs(v);
        String[] units = {"", "k", "m", "b", "t"};
        int i = 0;
        while (a >= 999.995 && i < units.length - 1) {
            a /= 1000;
            i++;
        }
        BigDecimal bd = BigDecimal.valueOf(a).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        return (v < 0 ? "-" : "") + bd.toPlainString().replace('.', ',') + units[i];
    }

    /** Without thousands separators, so it can be used in a calculation or a command: 12345678.9 */
    public static String formatPlain(double v) {
        return BigDecimal.valueOf(v).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    /** A number of items as shulker boxes, stacks and single items: "2 shulkers, 5 stacks, 12". Empty if that makes no sense. */
    public static String formatStacks(double v) {
        if (v < 64 || v > 1e7 || v != Math.rint(v)) return "";
        long n = (long) v, shulkers = n / 1728, stacks = n % 1728 / 64, rest = n % 64;
        StringBuilder sb = new StringBuilder();
        if (shulkers > 0) sb.append(shulkers).append(shulkers == 1 ? " shulker" : " shulkers");
        if (stacks > 0) sb.append(sb.isEmpty() ? "" : ", ").append(stacks).append(stacks == 1 ? " stack" : " stacks");
        if (rest > 0) sb.append(sb.isEmpty() ? "" : ", ").append(rest);
        return sb.toString();
    }
}
