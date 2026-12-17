package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

import java.util.List;

/** A simple to-do list. */
public class TodosPage extends Page {
    private EditBox input;

    @Override
    public void init() {
        input = box("New task …", 120, v -> { });
    }

    @Override
    public boolean enter() {
        if (input == null || !input.isFocused()) return false;
        add();
        return true;
    }

    private void add() {
        String t = input.getValue().trim();
        if (t.isEmpty()) return;
        FroschConfig.get().todos.add(new FroschConfig.Todo(t));
        FroschConfig.save();
        input.setValue("");
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        Ui.field(g, input, x1, y, w() - 96);
        Ui.primary(g, x2 - 90, y, 90, 18, "Add", this::add);
        y += 26;
        List<FroschConfig.Todo> todos = FroschConfig.get().todos;
        if (todos.isEmpty()) {
            Gfx.text(g, "No tasks yet. Ribbit!", x1 + 2, y + 4, Gfx.DIM);
            return y + 16;
        }
        int done = 0;
        for (FroschConfig.Todo t : todos) if (t.done) done++;
        Gfx.small(g, done + " of " + todos.size() + " done", x1 + 2, y, Gfx.MUTED);
        Ui.progress(g, x1 + 70, y + 1, Math.min(160, w() - 80), done / (double) todos.size());
        y += 12;
        for (int i = 0; i < todos.size(); i++) {
            FroschConfig.Todo todo = todos.get(i);
            Ui.row(g, x1, y, w());
            Gfx.round(g, x1 + 7, y + 4, x1 + 19, y + 16, 4, todo.done ? Gfx.ACCENT : 0x40FFFFFF);
            if (todo.done) Gfx.text(g, "✓", x1 + 10, y + 6, Gfx.ON_ACCENT);
            String text = Gfx.clip(todo.text, w() - 50);
            Gfx.text(g, text, x1 + 26, y + 6, todo.done ? Gfx.DIM : Gfx.TEXT);
            if (todo.done) g.fill(x1 + 26, y + 10, x1 + 26 + Gfx.width(text), y + 11, Gfx.DIM);
            final int index = i;
            Ui.removeX(g, x2 - 14, y + 6, () -> {
                if (index < todos.size()) todos.remove(index);
                FroschConfig.save();
            });
            Ui.hit(x1, y, x2 - 18, y + 20, () -> {
                todo.done = !todo.done;
                FroschConfig.save();
            });
            y += 23;
        }
        return y;
    }
}
