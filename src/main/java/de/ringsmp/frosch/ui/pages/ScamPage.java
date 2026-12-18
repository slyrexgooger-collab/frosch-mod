package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.feature.Reputation;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

import java.util.concurrent.CompletableFuture;

/** Look up a player and vote: up = trustworthy, down = scammer. */
public class ScamPage extends Page {
    private static String name = "";
    private static volatile Reputation.Result result;
    private static volatile String status;
    private static volatile boolean busy;
    private EditBox field;

    @Override
    public void init() {
        field = box("Minecraft name …", 16, v -> name = v.trim());
        field.setValue(name);
    }

    @Override
    public boolean enter() {
        if (field == null || !field.isFocused()) return false;
        lookup();
        return true;
    }

    private static void lookup() {
        if (!Reputation.validName(name)) {
            status = "Type a Minecraft name (3 to 16 letters, numbers or _).";
            return;
        }
        run(Reputation.lookup(name));
    }

    private static void run(CompletableFuture<Reputation.Result> job) {
        busy = true;
        status = null;
        job.whenComplete((r, e) -> {
            busy = false;
            if (e != null) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                status = cause instanceof IllegalStateException && cause.getMessage() != null
                        ? cause.getMessage() : "The Frosch server is not reachable.";
            } else {
                result = r;
            }
        });
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        y = Gfx.wrap(g, "Look up a player before you trade. Vote down if they scammed you, vote up if they traded fair. "
                + "One vote per Minecraft account, and you can change it any time.", x1, y, w(), Gfx.MUTED) + 4;
        Ui.field(g, field, x1, y, w() - 88);
        Ui.primary(g, x2 - 80, y, 80, 20, busy ? "…" : "Look up", () -> {
            if (!busy) lookup();
        });
        y += 28;
        if (status != null) y = Gfx.wrap(g, status, x1, y, w(), Gfx.RED) + 6;

        Reputation.Result r = result;
        if (r == null) return y;
        int h = 58;
        Ui.card(g, x1, y, x2, y + h);
        Gfx.big(g, r.name(), x1 + 10, y + 8, 1.4f, Gfx.TEXT);
        String verdict = r.down() > r.up() ? "Players warn about this player" : r.up() > r.down() ? "Players trust this player" : "No clear rating";
        Gfx.text(g, verdict, x1 + 10, y + 28, r.down() > r.up() ? Gfx.RED : r.up() > r.down() ? Gfx.ACCENT : Gfx.DIM);
        Gfx.text(g, "▲ " + r.up() + " fair    ▼ " + r.down() + " scammer", x1 + 10, y + 42, Gfx.MUTED);

        boolean self = r.name().equalsIgnoreCase(mc().getUser().getName());
        int bw = 96, bx = x2 - 10 - bw;
        if (self) {
            Gfx.text(g, "You can't vote for yourself.", x2 - 10 - Gfx.width("You can't vote for yourself."), y + 24, Gfx.DIM);
        } else {
            voteButton(g, bx, y + 8, bw, "▲ Fair (" + r.up() + ")", r, 1);
            voteButton(g, bx, y + 32, bw, "▼ Scammer (" + r.down() + ")", r, -1);
        }
        y += h + 6;
        if (!self) {
            y = Gfx.wrap(g, r.mine() == 0 ? "You have not voted for this player." : "Click your vote again to take it back.",
                    x1, y, w(), Gfx.DIM) + 2;
        }
        return Gfx.wrap(g, "Only vote from your own trades. Report scams to the RingSmp team too.", x1, y, w(), Gfx.DIM) + 4;
    }

    /** Own vote is drawn as the filled button; clicking it again removes the vote. */
    private void voteButton(GuiGraphicsExtractor g, int x, int y, int w, String label, Reputation.Result r, int v) {
        Runnable action = () -> {
            if (!busy) run(Reputation.vote(r.name(), r.mine() == v ? 0 : v));
        };
        if (r.mine() == v) Ui.primary(g, x, y, w, 20, label, action);
        else Ui.button(g, x, y, w, 20, label, action);
    }
}
