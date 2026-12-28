package de.slyrex.frosch.ui;

/** A list that scrolls smoothly inside a box, with a bar that can be dragged. */
public final class Scroll {
    private static int counter;
    private final long id = Anim.id("scroll", ++counter);
    private float target, max, x1, y1, x2, y2, outer;
    private boolean sticky, jump;

    /** A chat: when it grows while its end is shown, the end stays there. */
    public Scroll sticky() {
        sticky = true;
        return this;
    }

    /** Shows the end at once, as soon as it is known how long the list is. */
    public void jump() {
        jump = true;
    }

    /** Starts the list and returns the y where its content begins. */
    public int begin(float x1, float y1, float x2, float y2) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        Ui.area(x1, y1, x2, y2, this);
        Ui.clip(x1, y1, x2, y2);
        // the content is laid out in whole units; the rest is moved by single pixels, so it glides
        float at = y1 - Anim.to(id, target, 18);
        int start = Math.round(at);
        outer = Ui.listTop(start);
        Gfx.push();
        Gfx.move(0, Gfx.snap(at) - start);
        return start;
    }

    /** Ends the list; end is the y below its last entry. */
    public void end(int start, int end) {
        Gfx.pop();
        Ui.listTop(outer);
        Ui.unclip();
        float before = max;
        max = Math.max(0, end - start - (y2 - y1));
        if (target > max || jump || sticky && target >= before - 1) target = max;
        if (jump) Anim.set(id, max);
        jump = false;
        if (max <= 0) return;
        float track = y2 - y1 - 4, bar = Math.max(16, track * track / (track + max));
        float at = y1 + 2 + (track - bar) * Math.min(1, (y1 - start) / max);
        boolean hover = Ui.over(x2 - 4, y1, x2 + 6, y2);
        float a = Anim.on(id + 1, hover);
        Gfx.pill(x2 + 1 - a, at, x2 + 3 + a, at + bar, Gfx.lerpColor(0x38FFFFFF, Gfx.ACCENT, a * 0.7f));
        float grab = Ui.mouseY >= at && Ui.mouseY < at + bar ? Ui.mouseY - at : bar / 2;
        Ui.hitDrag(x2 - 2, y1, x2 + 6, y2, (mx, my) -> target = Anim.clamp((my - grab - y1 - 2) / (track - bar)) * max);
    }

    boolean by(float amount) {
        float next = Math.max(0, Math.min(max, target + amount));
        if (next == target) return false;
        target = next;
        return true;
    }

    public void to(float y) {
        target = Math.max(0, y);
    }

    /** Scrolls just far enough that a line (y inside the list) can be seen. */
    public void show(float top, float bottom) {
        if (top < target) target = Math.max(0, top);
        else if (bottom > target + y2 - y1) target = bottom - (y2 - y1);
    }

    /** Jumps to the start without an animation. */
    public void top() {
        target = 0;
        Anim.set(id, 0);
    }

    public void bottom() {
        target = max;
    }
}
