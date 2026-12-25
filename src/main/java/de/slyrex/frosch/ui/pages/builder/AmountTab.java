package de.slyrex.frosch.ui.pages.builder;

import de.slyrex.frosch.Calc;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BuilderSettings;
import de.slyrex.frosch.feature.Shopping;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

/** Turns items into stacks, boxes and chests, and counts the blocks of a floor, walls or a room. */
final class AmountTab extends Part {
    private static final int BOX = 27, CHEST = 54;
    private static final long MOST = 1_000_000_000L;
    private static final int[] STACKS = {64, 16, 1};
    private static final String[] SIZES = {"64", "16", "1"}, FORMS = {"Floor", "Walls", "Room", "Solid"};
    private static final String[] ABOUT = {"Length times width", "Four walls, open at the top and the bottom", "Four walls with floor and roof", "Everything filled"};

    private final TextField field = new TextField("5000, 12*64 or 3 sb 5 s", 48, this::type).icon(Icon.CALC);
    private final ItemStack stacks = Icons.of(Items.BRICKS), box = Icons.of(Items.SHULKER_BOX), chest = Icons.of(Items.CHEST);

    AmountTab() {
        field.set(settings().amount);
    }

    private void type(String text) {
        settings().amount = text;
        FroschConfig.save();
    }

    private void set(long n) {
        field.set(String.valueOf(Math.min(MOST, n)));
        type(field.get());
    }

    /**
     * Works out what was typed. Short words behind a number are amounts too: "3s" are three stacks, "2sb" two shulker boxes
     * and "dc" double chests; after them a plus is not needed. -1 when it makes no sense.
     */
    static long count(String typed, int stack) {
        String t = typed.toLowerCase(Locale.ROOT).replace(" ", "");
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < t.length(); ) {
            boolean after = i > 0 && (Character.isDigit(t.charAt(i - 1)) || t.charAt(i - 1) == ')');
            int times = !after ? 0 : t.startsWith("dc", i) ? CHEST : t.startsWith("sb", i) ? BOX : t.charAt(i) == 's' ? 1 : 0;
            if (times == 0) {
                out.append(t.charAt(i++));
                continue;
            }
            out.append('*').append(times * stack);
            i += times == 1 ? 1 : 2;
            if (i < t.length() && Character.isDigit(t.charAt(i))) out.append('+');
        }
        Double v = Calc.live(out.toString());
        return v == null || v < 0 ? -1 : (long) Math.min(MOST, Math.ceil(v));
    }

    @Override
    public int draw(int x, int y, int w, int h) {
        int half = (w - 12) / 2;
        return Math.max(items(x, y, half), blocks(x + half + 12, y, w - half - 12));
    }

    // ---------- items ----------

    private int items(int x, int y, int w) {
        BuilderSettings c = settings();
        y = Ui.section(x, y, w, "How much is it");
        field.draw(x, y, w);
        y += 24;
        int size = STACKS[0], index = 0;
        for (int i = 0; i < STACKS.length; i++) if (STACKS[i] == c.stack) size = STACKS[index = i];
        long n = count(field.get(), size), now = Math.max(0, n);
        int at = Ui.chip(x, y, "+ stack", false, () -> set(now + c.stack));
        at = Ui.chip(at, y, "+ box", false, () -> set(now + (long) BOX * c.stack));
        Ui.chip(at, y, "+ chest", false, () -> set(now + (long) CHEST * c.stack));
        y = Ui.choice(x, y + 21, w, "Fits in a slot", SIZES, index, v -> c.stack = STACKS[v]) + 2;
        if (n < 0) return Ui.empty(x, y, w, Icon.CALC, "Type a number, a sum, or short words like 3 s, 2 sb, 1 dc");
        y = line(x, y, w, stacks, "Stacks", n / size, n % size, size);
        y = line(x, y, w, box, "Boxes or chests", n / (BOX * size), n % (BOX * size), size);
        y = line(x, y, w, chest, "Double chests", n / (CHEST * size), n % (CHEST * size), size);
        return n == 0 ? y : chest(x, y + 4, w, n, size);
    }

    private static int line(int x, int y, int w, ItemStack icon, String label, long full, long rest, int size) {
        Ui.card(x, y, x + w, y + 22);
        Gfx.item(icon, x + 5, y + 3, 16);
        Gfx.text(Gfx.clip(label, w * 0.4f), x + 27, y + 8, Gfx.MUTED);
        long some = rest / size, single = rest % size;
        String more = (some > 0 ? some + (some == 1 ? " stack" : " stacks") : "") + (some > 0 && single > 0 ? " and " : "") + (single > 0 ? single : "");
        String number = Calc.formatLong(full);
        more = more.isEmpty() ? "" : "+ " + more;
        Gfx.smallRight(more, x + w - 8, y + 9, Gfx.MUTED);
        Gfx.text(true, Gfx.BODY, number, x + w - (more.isEmpty() ? 8 : 86) - Gfx.widthBold(number), y + 8, Gfx.TEXT);
        return y + 25;
    }

    /** The last double chest: how full it gets. */
    private static int chest(int x, int y, int w, long n, int size) {
        long slots = (n + size - 1) / size, chests = (slots + CHEST - 1) / CHEST;
        int used = (int) (slots - (chests - 1) * CHEST), cell = Math.min(12, (w - 10) / 9);
        for (int i = 0; i < CHEST; i++) {
            float cx = x + i % 9 * cell, cy = y + i / 9 * cell;
            // the last slot is only as high as its stack
            float part = i < used - 1 || n % size == 0 ? 1 : n % size / (float) size;
            Gfx.fill(cx, cy, cx + cell - 1, cy + cell - 1, Gfx.WELL);
            if (i < used) Gfx.fill(cx, cy + (cell - 1) * (1 - part), cx + cell - 1, cy + cell - 1, Gfx.ACCENT);
        }
        int tx = x + 9 * cell + 10;
        Gfx.text(Gfx.clip(chests == 1 ? "One double chest" : "Chest " + Calc.formatLong(chests) + " of " + Calc.formatLong(chests), x + w - tx), tx, y + 2, Gfx.TEXT);
        Gfx.wrapSmall(used == CHEST ? "It is full." : CHEST - used + " slots stay free.", tx, y + 14, x + w - tx, Gfx.MUTED);
        return y + 6 * cell + 4;
    }

    // ---------- blocks ----------

    private int blocks(int x, int y, int w) {
        BuilderSettings c = settings();
        y = Ui.section(x, y, w, "Count a building");
        int form = Math.clamp(c.form, 0, FORMS.length - 1);
        y = Ui.choice(x, y, w, "", FORMS, form, v -> c.form = v);
        y = Ui.slider(x, y, w, "Length", c.length, 1, 128, 1, "", v -> c.length = v);
        y = Ui.slider(x, y, w, "Width", c.breadth, 1, 128, 1, "", v -> c.breadth = v);
        if (form > 0) y = Ui.slider(x, y, w, "Height", c.tall, 1, 128, 1, "", v -> c.tall = v);
        long n = blocks(form, Math.clamp(c.length, 1, 128), Math.clamp(c.breadth, 1, 128), Math.clamp(c.tall, 1, 128));
        Gfx.text(true, 12, Calc.formatLong(n) + " blocks", x + 1, y + 4, Gfx.TEXT);
        Gfx.small(Gfx.clipSmall(ABOUT[form], w), x + 1, y + 19, Gfx.MUTED);
        y = block(x, y + 32, w, "Built with", c.block, false, id -> c.block = id);
        int half = (w - 4) / 2;
        Ui.button(x, y, half, 20, Icon.CALC, "In stacks", () -> set(n));
        Ui.button(x + half + 4, y, w - half - 4, 20, Icon.PLUS, "Shopping list", () -> {
            Shopping.add(c.block, (int) n);
            Ui.note("Added");
        });
        return y + 24;
    }

    private static long blocks(int form, int a, int b, int h) {
        long all = (long) a * b * h, floor = (long) a * b, inside = Math.max(0, a - 2) * (long) Math.max(0, b - 2);
        return switch (form) {
            case 0 -> floor;
            case 1 -> (floor - inside) * h;
            case 2 -> all - inside * Math.max(0, h - 2);
            default -> all;
        };
    }
}
