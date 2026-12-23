package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Timer;
import de.slyrex.frosch.FroschConfig.Todo;
import de.slyrex.frosch.feature.Timers;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

/** Tasks to tick off, and timers that ring. */
public class TodosPage extends Page {
    private static final int[] MINUTES = {1, 5, 10, 15, 30, 60};
    private final TextField task = new TextField("New task", 120).enter(this::add);
    private final TextField timer = new TextField("Name, e.g. Furnace", 24);

    private void add() {
        if (task.isEmpty()) return;
        FroschConfig.get().todos.add(new Todo(task.trimmed()));
        FroschConfig.save();
        task.clear();
        Ui.focus(task);
    }

    @Override
    public int render(int y) {
        int half = half();
        return Math.max(tasks(x1, y, half), timers(x1 + half + 8, y, half));
    }

    // ---------- tasks ----------

    private int tasks(int x, int y, int w) {
        List<Todo> todos = FroschConfig.get().todos;
        long done = todos.stream().filter(t -> t.done).count();
        if (done > 0) y = Ui.section(x, y, w, "To-dos", "Clear done", () -> {
            todos.removeIf(t -> t.done);
            FroschConfig.save();
        });
        else y = Ui.section(x, y, w, "To-dos");
        y = Ui.toggle(x, y, w, "Show while you play", FroschConfig.get().hudTodos, v -> FroschConfig.get().hudTodos = v);
        task.draw(x, y, w - 24);
        Ui.primary(x + w - 18, y, 18, 18, Icon.PLUS, "", this::add);
        y += 24;
        if (todos.isEmpty()) return Ui.empty(x, y, w, Icon.CHECK, "Nothing to do");
        Ui.progress(x + 1, y, w - 52, Anim.to("todoProgress", done / (float) todos.size(), 10));
        Gfx.smallRight(done + " of " + todos.size(), x + w - 1, y - 2, Gfx.MUTED);
        y += 9;
        for (int i = 0; i < todos.size(); i++) {
            Todo t = todos.get(i);
            List<String> lines = Gfx.lines(t.text, w - 46, Gfx.BODY);
            int h = 9 + lines.size() * 11, n = i;
            if (Ui.visible(y, y + h)) {
                long id = Anim.id("todo" + t.text, i);
                Ui.surface(id, x, y, x + w, y + h, 6, false);
                float a = Anim.to(id + 2, t.done ? 1 : 0, 14), pop = Anim.spring(id + 3, t.done ? 1 : 0, 480, 14);
                Gfx.outline(x + 7, y + 4, x + 19, y + 16, 4, 1, Gfx.lerpColor(0x60FFFFFF, Gfx.ACCENT, a));
                if (a > 0.01f) {
                    Gfx.push();
                    Gfx.zoom(Math.max(0.05f, pop), x + 13, y + 10);
                    Gfx.round(x + 7, y + 4, x + 19, y + 16, 4, Gfx.ACCENT);
                    Icon.CHECK.draw(x + 13, y + 10, 9, Gfx.ON_ACCENT);
                    Gfx.pop();
                }
                for (int l = 0; l < lines.size(); l++) {
                    float ly = y + 6 + l * 11;
                    Gfx.text(lines.get(l), x + 26, ly, Gfx.lerpColor(Gfx.TEXT, Gfx.DIM, a));
                    // the line runs through the text
                    if (a > 0.01f) Gfx.fill(x + 26, ly + 4, x + 26 + Gfx.width(lines.get(l)) * a, ly + 4.7f, Gfx.DIM);
                }
                Ui.hit(x, y, x + w, y + h, () -> {
                    t.done = !t.done;
                    FroschConfig.save();
                    if (t.done && todos.stream().allMatch(o -> o.done)) Ui.sound(SoundEvents.FROG_AMBIENT, 1.2f, 0.5f);
                });
                Ui.remove(x + w - 11, y + 10, () -> {
                    if (n < todos.size()) todos.remove(n);
                    FroschConfig.save();
                });
            }
            y += h + 4;
        }
        return y;
    }

    // ---------- timers ----------

    private int timers(int x, int y, int w) {
        List<Timer> timers = FroschConfig.get().timers;
        y = Ui.section(x, y, w, "Timers");
        y = Ui.toggle(x, y, w, "Show while you play", FroschConfig.get().hudTimers, v -> FroschConfig.get().hudTimers = v);
        timer.draw(x, y, w);
        y += 23;
        float bw = (w - 5 * 4) / 6f;
        for (int i = 0; i < MINUTES.length; i++) {
            int min = MINUTES[i];
            float bx = x + i * (bw + 4), a = Anim.on(Anim.id("minutes", min), Ui.over(bx, y, bx + bw, y + 18));
            Gfx.round(bx, y, bx + bw, y + 18, 6, Gfx.lerpColor(Gfx.CARD_HOVER, Gfx.ACCENT, a));
            Gfx.textCentered(min == 60 ? "1 h" : min + (w >= 240 ? " min" : ""), bx + bw / 2, y + 5, Gfx.lerpColor(Gfx.TEXT, Gfx.ON_ACCENT, a));
            Ui.tip(bx, y, bx + bw, y + 18, "Start a timer for " + (min == 60 ? "1 hour" : min + (min == 1 ? " minute" : " minutes")));
            Ui.hit(bx, y, bx + bw, y + 18, () -> {
                Timers.start(timer.isEmpty() ? (min == 60 ? "1 hour" : min + " min") : timer.trimmed(), min * 60);
                timer.clear();
            });
        }
        y += 24;
        if (timers.isEmpty()) return Ui.empty(x, y, w, Icon.CLOCK, "Pick a time to start a timer");
        for (Timer t : List.copyOf(timers)) {
            if (Ui.visible(y, y + 34)) timer(t, x, y, w);
            y += 38;
        }
        return y;
    }

    private static void timer(Timer t, int x, int y, int w) {
        boolean ringing = Timers.ringing(t), started = Timers.started(t), paused = t.left > 0;
        long left = Timers.left(t);
        float share = left / (t.seconds * 1000f), cx = x + 18, cy = y + 17;
        int color = ringing || share < 0.1f && started ? Gfx.RED : paused || !started ? Gfx.MUTED : Gfx.ACCENT;
        float shake = ringing ? 1.5f * (float) Math.sin(Anim.time() * 45) : 0;
        Gfx.push();
        Gfx.move(shake, 0);
        Gfx.round(x, y, x + w, y + 34, 8, ringing ? Gfx.alpha(Gfx.RED, 0.2f) : Gfx.CARD);
        Gfx.outline(x, y, x + w, y + 34, 8, ringing ? Gfx.RED : Gfx.STROKE_SOFT);
        Gfx.arc(cx, cy, 11, 2.6f, 0, 360, 0x20FFFFFF);
        if (started && share > 0) Gfx.arc(cx, cy, 11, 2.6f, 0, 360 * share, color);
        (ringing ? Icon.BELL : Icon.CLOCK).draw(cx, cy, 9, color);
        Gfx.text(true, 11, ringing ? "Time is up" : Timers.format(left), x + 36, y + 6, started ? Gfx.TEXT : Gfx.MUTED);
        Gfx.small(Gfx.clipSmall(t.name + (paused ? ", paused" : ""), w - 100), x + 36, y + 21, Gfx.MUTED);
        Gfx.pop();
        int bx = x + w - 60;
        if (started && !ringing) Ui.iconButton(bx, y + 8, 18, paused ? Icon.PLAY : Icon.PAUSE, paused ? "Go on" : "Pause", () -> Timers.pause(t));
        else Ui.iconButton(bx, y + 8, 18, Icon.PLAY, "Start again", () -> Timers.restart(t));
        Ui.iconButton(bx + 19, y + 8, 18, Icon.REFRESH, "From the beginning", () -> Timers.restart(t));
        Ui.iconButton(bx + 38, y + 8, 18, Icon.TRASH, "Delete", () -> {
            FroschConfig.get().timers.remove(t);
            FroschConfig.save();
        });
    }
}
