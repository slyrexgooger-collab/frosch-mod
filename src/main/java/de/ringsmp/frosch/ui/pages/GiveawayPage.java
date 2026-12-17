package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.Giveaway;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** The daily giveaway for Frosch Mod players. */
public class GiveawayPage extends Page {
    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        Gfx.bold(g, c.giveawayPrize + " for 1 player every day · draw daily at " + Giveaway.timeLabel(), x1, y, Gfx.ACCENT);
        y += 16;
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        List<LocalDate> days = Giveaway.days();
        int cols = w() >= 480 ? 6 : 4, gap = 6;
        int tw = (w() - gap * (cols - 1)) / cols, th = 46;
        for (int i = 0; i < days.size(); i++) {
            LocalDate d = days.get(i);
            int tx = x1 + (i % cols) * (tw + gap);
            int ty = y + (i / cols) * (th + gap);
            boolean isToday = d.equals(today);
            boolean drawn = !now.isBefore(Giveaway.drawTime(d));
            Gfx.round(g, tx, ty, tx + tw, ty + th, 7, isToday ? Gfx.alpha(Gfx.ACCENT, 0.38f) : drawn ? 0x28000000 : Gfx.CARD);
            Gfx.outline(g, tx, ty, tx + tw, ty + th, 7, isToday ? Gfx.ACCENT : Gfx.STROKE_SOFT);
            String date = "Dec " + d.getDayOfMonth();
            int pw = Gfx.smallBoldWidth("TODAY") + 8;
            boolean roomForPill = 7 + Gfx.bigWidth(date, 1.2f) + 6 + pw + 6 <= tw;
            if (isToday && !roomForPill) {
                Gfx.big(g, "Today", tx + 7, ty + 6, 1.2f, Gfx.TEXT);
            } else {
                Gfx.big(g, date, tx + 7, ty + 6, 1.2f, drawn && !isToday ? Gfx.DIM : Gfx.TEXT);
            }
            if (isToday && roomForPill) {
                Gfx.pill(g, tx + tw - 6 - pw, ty + 6, tx + tw - 6, ty + 16, Gfx.ACCENT);
                Gfx.smallBold(g, "TODAY", tx + tw - 2 - pw, ty + 8, Gfx.ON_ACCENT);
            }
            String status;
            int color;
            String winner = Giveaway.winner(d);
            if (winner != null) {
                status = "★ " + winner;
                color = Gfx.GOLD;
            } else if (isToday && !drawn) {
                status = Giveaway.countdown(now, Giveaway.drawTime(d));
                color = Gfx.TEXT;
            } else if (drawn) {
                status = "drawn";
                color = Gfx.DIM;
            } else {
                status = c.giveawayPrize;
                color = Gfx.ACCENT;
            }
            Gfx.text(g, Gfx.clip(status, tw - 12), tx + 7, ty + th - 13, color);
        }
        y += ((days.size() + cols - 1) / cols) * (th + gap) + 4;

        String status = Giveaway.joinStatus(mc());
        boolean in = status.startsWith("You are in");
        int count = Giveaway.entryCount(today);
        Gfx.round(g, x1, y, x2, y + 22, 7, in ? Gfx.alpha(Gfx.ACCENT, 0.25f) : Gfx.CARD);
        Gfx.outline(g, x1, y, x2, y + 22, 7, in ? Gfx.ACCENT : Gfx.STROKE_SOFT);
        String cnt = count >= 0 ? count + (count == 1 ? " player" : " players") + " in today's draw" : "";
        Gfx.bold(g, Gfx.clip(status, w() - 20 - Gfx.width(cnt)), x1 + 8, y + 7, in ? Gfx.ACCENT : Gfx.TEXT);
        if (!cnt.isEmpty()) Gfx.text(g, cnt, x2 - 8 - Gfx.width(cnt), y + 7, Gfx.MUTED);
        y += 28;
        y = Gfx.wrap(g, c.giveawayInfo, x1, y, w(), Gfx.MUTED) + 4;
        return Ui.toggle(g, x1, y, Math.min(w(), 300), "Enter automatically (sends your name)", c.giveawayAutoJoin,
                v -> c.giveawayAutoJoin = v);
    }
}
