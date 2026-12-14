package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Money;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphics;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/** Money earned and spent, read from chat messages. */
public class MoneyPage extends Page {
    @Override
    public int render(GuiGraphics g, int y) {
        FroschConfig c = FroschConfig.get();
        int gap = 8, w3 = (w() - gap * 2) / 3;
        statCard(g, x1, y, w3, "This session", Money.sessionIn, Money.sessionOut);
        statCard(g, x1 + w3 + gap, y, w3, "Today", Money.today(true), Money.today(false));
        statCard(g, x1 + 2 * (w3 + gap), y, w3, "This week", Money.week(true), Money.week(false));
        y += 58;
        y = Ui.section(g, x1, y, w(), "Last 7 days (net)");
        int chartH = 54;
        Gfx.round(g, x1, y, x2, y + chartH + 14, 7, 0x30000000);
        double max = 1;
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 7; i++) max = Math.max(max, Math.abs(Money.dayNet(today.minusDays(6 - i))));
        int bw = (w() - 20) / 7;
        int base = y + 6 + chartH / 2;
        g.fill(x1 + 6, base, x2 - 6, base + 1, 0x30FFFFFF);
        for (int i = 0; i < 7; i++) {
            LocalDate d = today.minusDays(6 - i);
            double net = Money.dayNet(d);
            int h = (int) Math.round(Math.abs(net) / max * (chartH / 2 - 2));
            int bx = x1 + 10 + i * bw;
            if (h > 0) {
                if (net >= 0) Gfx.round(g, bx + 4, base - h, bx + bw - 4, base, 3, Gfx.ACCENT);
                else Gfx.round(g, bx + 4, base + 1, bx + bw - 4, base + 1 + h, 3, Gfx.RED);
            }
            String lbl = d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            Gfx.small(g, lbl, bx + bw / 2 - Gfx.smallWidth(lbl) / 2, y + chartH + 5, d.equals(today) ? Gfx.ACCENT : Gfx.DIM);
        }
        y += chartH + 20;
        int half = half();
        int yl = Ui.toggle(g, x1, y, half, "Track money from chat", c.moneyTracker, v -> c.moneyTracker = v);
        yl = Ui.toggle(g, x1, yl, half, "Show session in HUD", c.moneyHud, v -> c.moneyHud = v);
        Ui.button(g, x1, yl, half, 18, "Reset session", Money::resetSession);
        yl += 22;
        int rx = x1 + half + 8;
        int yr = Ui.section(g, rx, y, half, "Recent");
        if (Money.RECENT.isEmpty()) {
            yr = Gfx.wrap(g, "Nothing yet. Money messages like \"$5,000 has been added to your account\" are counted. "
                    + "You can add your server's messages in config/froschmod.json (moneyPatternsIn/Out).", rx + 2, yr, half - 4, Gfx.DIM);
        } else {
            for (int i = Money.RECENT.size() - 1; i >= 0 && i >= Money.RECENT.size() - 6; i--) {
                Money.Entry e = Money.RECENT.get(i);
                Gfx.bold(g, (e.in() ? "+ " : "− ") + Money.fmt(e.amount()), rx + 4, yr, e.in() ? Gfx.ACCENT : Gfx.RED);
                String ago = ((System.currentTimeMillis() - e.time()) / 60000) + " min ago";
                Gfx.small(g, ago, rx + half - 4 - Gfx.smallWidth(ago), yr + 1, Gfx.DIM);
                yr += 12;
            }
        }
        return Math.max(yl, yr);
    }

    private static void statCard(GuiGraphics g, int x, int y, int w, String title, double in, double out) {
        Gfx.glass(g, x, y, x + w, y + 52, 8, Gfx.CARD, Gfx.STROKE_SOFT);
        Gfx.smallBold(g, title.toUpperCase(Locale.ROOT), x + 8, y + 6, Gfx.MUTED);
        double net = in - out;
        Gfx.big(g, (net >= 0 ? "+" : "") + Money.fmt(net), x + 8, y + 17, 1.4f, net >= 0 ? Gfx.ACCENT : Gfx.RED);
        Gfx.small(g, "+" + Money.fmt(in) + "   −" + Money.fmt(out), x + 8, y + 38, Gfx.DIM);
    }
}
