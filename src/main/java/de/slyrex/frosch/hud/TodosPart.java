package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Todo;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.world.item.Items;

import java.util.List;

/** The tasks that are still open. */
final class TodosPart extends HudPart {
    private static final int ROW = 12, MAX = 6, TEXT = 130;
    private static final List<Todo> SAMPLE = List.of(new Todo("Buy totems"), new Todo("Repair the elytra"));
    private List<Todo> open = List.of();
    private long asked;

    TodosPart() {
        super("todos", "To-dos", "Your open tasks from Tools", Group.TOOLS, Items.WRITABLE_BOOK, 0, 0, 5, 3);
    }

    @Override
    public boolean on() {
        return FroschConfig.get().hudTodos;
    }

    @Override
    public void set(boolean on) {
        FroschConfig.get().hudTodos = on;
    }

    @Override
    protected HudPart above() {
        return Hud.TIMERS;
    }

    @Override
    protected boolean filled() {
        return !open(false).isEmpty();
    }

    private List<Todo> open(boolean sample) {
        long now = Anim.millis();
        if (now - asked >= 100 || now < asked) {
            asked = now;
            open = FroschConfig.get().todos.stream().filter(t -> !t.done).toList();
        }
        return open.isEmpty() && sample ? SAMPLE : open;
    }

    /** With one task too many the last line says how many more there are. */
    private static int rows(List<Todo> open) {
        return open.size() > MAX ? MAX - 1 : open.size();
    }

    @Override
    public int width(boolean sample) {
        List<Todo> open = open(sample);
        float w = 60;
        for (int i = 0; i < rows(open); i++) w = Math.max(w, Math.min(TEXT, measure(false, Gfx.SMALL, open.get(i).text)) + 25);
        return Math.round(w);
    }

    @Override
    public int height(boolean sample) {
        return 19 + Math.min(MAX, open(sample).size()) * ROW;
    }

    @Override
    protected void draw(boolean sample) {
        List<Todo> open = open(sample);
        int w = width(sample), y = 17, rows = rows(open);
        box(0, 0, w, height(sample));
        write(true, Gfx.SMALL, "To-dos", 7, 6, accent());
        right(false, Gfx.SMALL, String.valueOf(open.size()), w - 7, 6, quiet());
        for (Todo t : open.subList(0, rows)) {
            Gfx.outline(7, y, 14, y + 7, 2, 0.8f, 0x90FFFFFF);
            write(false, Gfx.SMALL, clip(false, Gfx.SMALL, t.text, TEXT), 18, y + 0.5f, plain());
            y += ROW;
        }
        if (open.size() > rows) write(false, Gfx.SMALL, open.size() - rows + " more", 18, y + 0.5f, quiet());
    }
}
