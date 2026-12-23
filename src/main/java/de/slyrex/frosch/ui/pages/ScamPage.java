package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Reputation;
import de.slyrex.frosch.feature.Reputation.Result;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Heads;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.sounds.SoundEvents;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.IntPredicate;

/** Votes about a player, and warnings about strangers who want to teleport. */
public class ScamPage extends Page {
    private static final IntPredicate NAME = c -> c < 128 && (Character.isLetterOrDigit(c) || c == '_');
    /** The player on the card. */
    private static String shown = "";
    private static String error;
    private static boolean busy;
    private final TextField name = new TextField("Minecraft name", 16).icon(Icon.USER).only(NAME).enter(this::lookupTyped);
    private final TextField trusted = new TextField("Name of a friend", 16).icon(Icon.USER).only(NAME);

    /** Looks up a player and returns this page, for links on other pages. */
    static Module look(String player) {
        lookup(player);
        return Module.SCAM;
    }

    private void lookupTyped() {
        if (busy || name.isEmpty()) return;
        lookup(name.trimmed());
        name.clear();
    }

    private static void lookup(String player) {
        error = Reputation.validName(player) ? null : "A Minecraft name has 3 to 16 letters, numbers or _";
        if (error != null) return;
        shown = player;
        run(Reputation.lookup(player), () -> {
        });
    }

    private static void vote(String player, int vote, String reason) {
        run(Reputation.vote(player, vote, reason), () -> {
            if (vote == 0) return;
            Anim.kick(Anim.id(vote > 0 ? "voteUp" : "voteDown") + 2, 26);
            Ui.sound(vote > 0 ? SoundEvents.EXPERIENCE_ORB_PICKUP : SoundEvents.FROG_HURT, vote > 0 ? 1.2f : 0.7f, 0.4f);
        });
    }

    private static void run(CompletableFuture<Result> job, Runnable done) {
        busy = true;
        error = null;
        job.whenComplete((r, e) -> mc().execute(() -> {
            busy = false;
            if (e != null) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                error = cause instanceof IllegalStateException && cause.getMessage() != null ? cause.getMessage() : "The Frosch server cannot be reached.";
                return;
            }
            shown = r.name();
            List<String> last = FroschConfig.get().checkedPlayers;
            last.removeIf(n -> n.equalsIgnoreCase(r.name()));
            last.add(0, r.name());
            while (last.size() > 12) last.remove(last.size() - 1);
            FroschConfig.save();
            done.run();
        }));
    }

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int bw = 76;
        name.draw(x1, y, w() - bw - 6);
        if (busy) Ui.busyButton(x2 - bw, y, bw, 18, "Asking", -1);
        else Ui.primary(x2 - bw, y, bw, 18, Icon.SEARCH, "Look up", this::lookupTyped);
        y = names(y + 24);

        Result r = Reputation.known(shown);
        if (error != null) {
            Gfx.round(x1, y, x2, y + 20, 6, Gfx.alpha(Gfx.RED, 0.14f));
            Icon.WARNING.draw(x1 + 12, y + 9.5f, 10, Gfx.RED);
            Gfx.text(Gfx.clip(error, w() - 30), x1 + 22, y + 6, Gfx.TEXT);
            y += 24;
        }
        if (r != null) y = card(r, y);
        else if (error == null && !busy) y = Ui.empty(x1, y, w(), Icon.SHIELD, "Look up a player before you trade with them");

        int half = half(), rx = x1 + half + 8;
        y += 4;
        int yl = Ui.section(x1, y, half, "Warnings");
        yl = Ui.toggle(x1, yl, half, "Teleport requests", "Tells you when somebody you do not trust wants to teleport, and warns you when they want you to come to them", c.tpaGuard, v -> c.tpaGuard = v);
        yl = Ui.toggle(x1, yl, half, "Check strangers", "Asks the Frosch server for the votes about players who write you or want to teleport. Only their name is sent.", c.checkStrangers, v -> c.checkStrangers = v);
        int yr = Ui.section(rx, y, half, "Players you trust");
        return Math.max(yl, PageUtil.words(rx, yr, half, trusted, c.trustedPlayers, "No warnings about players on this list"));
    }

    // ---------- names to click ----------

    /** Players online that fit to the typed text, else the ones looked up last. */
    private int names(int y) {
        List<String> list = name.isEmpty() ? FroschConfig.get().checkedPlayers : Heads.matching(name.trimmed(), 12);
        if (list.isEmpty()) {
            if (name.isEmpty()) return y;
            Gfx.small("Nobody with this name is online, but you can still look them up", x1 + 2, y + 5, Gfx.DIM);
            return y + 22;
        }
        float x = x1;
        for (String n : List.copyOf(list)) {
            float cw = Gfx.width(n) + 27;
            if (x + cw > x2) break;
            boolean on = name.isEmpty() && n.equalsIgnoreCase(shown);
            float a = Anim.on(Anim.id("name" + n), Ui.over(x, y, x + cw, y + 16));
            Gfx.pill(x, y, x + cw, y + 16, on ? Gfx.ACCENT_BG : Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
            Heads.draw(n, x + 5, y + 3, 10);
            Gfx.text(n, x + 19, y + 4, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, Math.max(a, on ? 1 : 0)));
            Result r = Reputation.known(n);
            if (r != null && r.verdict() != 0) Gfx.circle(x + 15, y + 12.5f, 2.2f, color(r));
            Ui.hit(x, y, x + cw, y + 16, () -> {
                name.clear();
                if (!busy) lookup(n);
            });
            x += cw + 4;
        }
        return y + 22;
    }

    private static int color(Result r) {
        return r.verdict() == -2 ? Gfx.RED : r.verdict() == -1 ? Gfx.GOLD : r.verdict() == 1 ? Gfx.ACCENT : Gfx.MUTED;
    }

    // ---------- the card of a player ----------

    private int card(Result r, int y) {
        int h = 88, vw = w() >= 440 ? 62 : 52;
        Ui.card(x1, y, x2, y + h);
        int color = color(r);
        if (r.verdict() < 0) Gfx.round(x1, y, x2, y + h, 8, Gfx.alpha(color, 0.08f));

        // the ring around the head shows how many votes are good and bad
        float cx = x1 + 41, cy = y + h / 2f, ring = 29, good = Anim.to("scamRing", r.votes() == 0 ? 0 : r.up() / (float) r.votes(), 7) * 360;
        Gfx.arc(cx, cy, ring, 4, 0, 360, 0x1CFFFFFF);
        if (r.votes() > 0) {
            float gap = good > 8 && good < 352 ? 5 : 0;
            if (good < 356) Gfx.arc(cx, cy, ring, 4, good + gap, 360 - gap, Gfx.RED);
            if (good > 4) Gfx.arc(cx, cy, ring, 4, gap, good - gap, Gfx.ACCENT);
        }
        Heads.draw(r.name(), cx - 16, cy - 16, 32);

        boolean me = r.name().equalsIgnoreCase(mc().getUser().getName());
        int bx = me ? x2 - 8 : x2 - 2 * vw - 14;
        float tx = x1 + 84, room = bx - tx - 8;
        Gfx.text(true, 12, Gfx.clip(r.name(), room - 18, true, 12), tx, y + 11, Gfx.TEXT);
        if (!me) trust(r.name(), tx + Math.min(room - 18, Gfx.measure(true, 12, r.name())) + 4, y + 8);
        String verdict = switch (r.verdict()) {
            case -2 -> "Likely a scammer";
            case -1 -> "Be careful";
            case 1 -> "Trusted";
            default -> r.votes() == 0 ? "No votes yet" : "Not clear yet";
        };
        float pw = Gfx.smallBoldWidth(verdict) + 14;
        Gfx.pill(tx, y + 29, tx + pw, y + 42, Gfx.alpha(color, 0.2f));
        Gfx.smallBold(verdict, tx + 7, y + 32.5f, color);
        if (r.votes() > 0) Gfx.small(Gfx.clipSmall(r.votes() + (r.votes() == 1 ? " vote" : " votes"), room - pw - 6), tx + pw + 6, y + 32.5f, Gfx.MUTED);
        reasons(r, tx, y + 49, room);

        if (me) return y + h + 6;
        voteButton(r, 1, bx, y + 8, vw, h - 16);
        voteButton(r, -1, bx + vw + 6, y + 8, vw, h - 16);
        return Gfx.wrapSmall(r.mine() == 0 ? "Only vote from your own trades. Every Minecraft account has one vote, and you can change it later."
                : "Click your vote again to take it back.", x1 + 2, y + h + 5, w() - 4, Gfx.DIM) + 2;
    }

    /** What others gave as the reason, most frequent first. */
    private static void reasons(Result r, float x, int y, float room) {
        if (r.votes() == 0) {
            Gfx.small(Gfx.clipSmall("You can be the first to vote", room), x, y + 2, Gfx.DIM);
            return;
        }
        float cx = x;
        int row = 0;
        for (Map.Entry<String, Integer> e : r.reasons().entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).toList()) {
            boolean bad = Reputation.BAD.containsKey(e.getKey());
            String label = bad ? Reputation.BAD.get(e.getKey()) : Reputation.GOOD.get(e.getKey());
            if (label == null) continue;
            if (e.getValue() > 1) label += " × " + e.getValue();
            float cw = Gfx.smallWidth(label) + 10;
            if (cx + cw > x + room && cx > x) {
                if (++row > 1) return;
                cx = x;
            }
            Gfx.pill(cx, y + row * 14, cx + cw, y + 12 + row * 14, Gfx.alpha(bad ? Gfx.RED : Gfx.ACCENT, 0.13f));
            Gfx.small(label, cx + 5, y + 3 + row * 14, Gfx.TEXT);
            cx += cw + 3;
        }
        if (row == 0 && !r.lastBad().isEmpty()) Gfx.small(Gfx.clipSmall("Last warning on " + r.lastBad(), room), x, y + 17, Gfx.DIM);
    }

    /** Star that puts a player on the list of trusted players. */
    private static void trust(String player, float x, int y) {
        List<String> list = FroschConfig.get().trustedPlayers;
        boolean on = list.stream().anyMatch(player::equalsIgnoreCase);
        Ui.iconButton(x, y, 16, on ? Icon.STAR_ON : Icon.STAR, on ? Gfx.GOLD : Gfx.DIM, on ? "You trust this player" : "Trust this player: no more warnings", () -> {
            if (!list.removeIf(player::equalsIgnoreCase)) list.add(player);
            FroschConfig.save();
        });
    }

    private void voteButton(Result r, int vote, int x, int y, int w, int h) {
        boolean up = vote > 0, mine = r.mine() == vote;
        long id = Anim.id(up ? "voteUp" : "voteDown");
        int color = up ? Gfx.ACCENT : Gfx.RED;
        float a = Anim.on(id, Ui.over(x, y, x + w, y + h)), lit = Anim.to(id + 1, mine ? 1 : 0, 12), hop = Anim.spring(id + 2, a > 0.5f ? 1 : 0, 340, 12);
        float press = Anim.spring(id + 3, Ui.pressed(x, y, x + w, y + h) ? 1 : 0, 700, 26), cx = x + w / 2f, count = Anim.to(id + 4, up ? r.up() : r.down(), 9);
        Gfx.push();
        Gfx.zoom(1 - 0.05f * press, cx, y + h / 2f);
        if (lit > 0.01f) Gfx.shadow(x, y, x + w, y + h, 8, 8, Gfx.alpha(color, 0.35f * lit));
        Gfx.round(x, y, x + w, y + h, 8, Gfx.lerpColor(Gfx.lerpColor(Gfx.CARD, Gfx.alpha(color, 0.2f), a), color, lit));
        Gfx.outline(x, y, x + w, y + h, 8, Gfx.alpha(color, 0.3f + 0.6f * Math.max(a, lit)));
        int ink = Gfx.lerpColor(color, up ? Gfx.ON_ACCENT : 0xFF2A0508, lit);
        Gfx.push();
        Gfx.turn(-13 * hop * vote, cx, y + 20);
        (up ? Icon.THUMB_UP : Icon.THUMB_DOWN).draw(cx, y + 20 - 3 * hop * vote, 19, ink);
        Gfx.pop();
        Gfx.centered(true, 12, String.valueOf(Math.round(count)), cx, y + 36, Gfx.lerpColor(Gfx.TEXT, ink, lit));
        Gfx.smallCentered(up ? "Trust" : "Scammer", cx, y + h - 16, Gfx.lerpColor(Gfx.MUTED, ink, lit));
        Gfx.pop();
        Ui.tip(x, y, x + w, y + h, mine ? "Take your vote back" : up ? "You can trust this player" : "This player scammed you");
        Ui.hit(x, y, x + w, y + h, () -> {
            if (busy) return;
            if (mine) vote(r.name(), 0, "");
            else Ui.popup(new Reasons(r.name(), vote), x + w - Reasons.WIDTH, y + h + 4);
        });
    }

    /** Asks for the reason before the vote is sent. */
    private record Reasons(String player, int vote) implements Ui.Popup {
        static final int WIDTH = 138;

        private Map<String, String> list() {
            return vote > 0 ? Reputation.GOOD : Reputation.BAD;
        }

        @Override
        public int width() {
            return WIDTH;
        }

        @Override
        public int height() {
            return 24 + list().size() * 19;
        }

        @Override
        public void draw(int x, int y) {
            Gfx.smallBold(vote > 0 ? "Why do you trust them?" : "What happened?", x + 9, y + 8, Gfx.MUTED);
            y += 20;
            for (Map.Entry<String, String> e : list().entrySet()) {
                float a = Anim.on(Anim.id("reason" + e.getKey()), Ui.over(x + 4, y, x + WIDTH - 4, y + 18));
                int color = vote > 0 ? Gfx.ACCENT : Gfx.RED;
                Gfx.round(x + 4, y, x + WIDTH - 4, y + 18, 5, Gfx.alpha(color, 0.18f * a));
                Gfx.text(e.getValue(), x + 10 + 2 * a, y + 5, Gfx.lerpColor(Gfx.TEXT, color, a));
                Ui.hit(x + 4, y, x + WIDTH - 4, y + 18, () -> {
                    Ui.closePopup();
                    ScamPage.vote(player, vote, e.getKey());
                });
                y += 19;
            }
        }
    }
}
