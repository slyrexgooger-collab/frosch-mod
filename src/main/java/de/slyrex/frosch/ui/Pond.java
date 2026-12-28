package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * The navigation of the menu: a pond with one lily pad per tab. The mascot sits on the open tab and
 * jumps when another one is picked. The water is a row of springs, so it really makes waves.
 */
final class Pond {
    private static final int N = 128;
    private static final float STEP = 1 / 120f;

    private final float[] height = new float[N], before = new float[N], speed = new float[N];
    private final List<float[]> drops = new ArrayList<>();
    private float x1, x2, surface, bottom, radius;
    private long last;
    private float lag, lastMouseX, lastMouseY;
    private int hovered = -1;
    private final Mascot mascot = new Mascot();

    void layout(float x1, float x2, float surface, float bottom, float radius) {
        this.x1 = x1;
        this.x2 = x2;
        this.surface = surface;
        this.bottom = bottom;
        this.radius = radius;
    }

    // ---------- water ----------

    private float index(float x) {
        return Math.max(0, Math.min(N - 1.001f, (x - x1) / (x2 - x1) * (N - 1)));
    }

    /** Pushes the water down at a place. */
    void poke(float x, float power) {
        float at = index(x);
        for (int i = Math.max(0, (int) at - 4); i < Math.min(N, at + 5); i++) {
            float d = (i - at) / 2.2f;
            speed[i] += power * (float) Math.exp(-d * d) * 30;
        }
    }

    /** Height of the surface at a place (y on the screen). */
    private float water(float x) {
        float at = index(x), t = Anim.time();
        int i = (int) at;
        // the water is worked out 120 times a second; between two of these moments it is somewhere in the middle
        float k = lag / STEP, a = before[i] + (height[i] - before[i]) * k, b = before[i + 1] + (height[i + 1] - before[i + 1]) * k;
        return surface + a + (b - a) * (at - i) + 0.9f * (float) Math.sin(x * 0.045f + t * 1.4f) + 0.6f * (float) Math.sin(x * 0.021f - t * 0.9f);
    }

    private void move() {
        long now = Anim.now();
        float dt = last == 0 ? 0 : Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        if (!FroschConfig.get().uiAnimations || !Gfx.theme().waves) {
            Arrays.fill(height, 0);
            Arrays.fill(before, 0);
            Arrays.fill(speed, 0);
            drops.clear();
            return;
        }
        for (lag += dt; lag >= STEP; lag -= STEP) {
            System.arraycopy(height, 0, before, 0, N);
            for (int i = 0; i < N; i++) {
                float l = height[Math.max(0, i - 1)], r = height[Math.min(N - 1, i + 1)];
                speed[i] = (speed[i] + ((l + r - 2 * height[i]) * 1900 - height[i] * 26) * STEP) * 0.985f;
            }
            for (int i = 0; i < N; i++) height[i] = Math.max(-11, Math.min(11, height[i] + speed[i] * STEP));
        }
        for (float[] d : drops) {
            d[3] += 300 * dt;
            d[0] += d[2] * dt;
            d[1] += d[3] * dt;
        }
        drops.removeIf(d -> {
            if (d[3] < 0 || d[1] < water(d[0])) return false;
            poke(d[0], 0.5f);
            return true;
        });
        // the mouse pulls the water along
        float mx = Ui.mouseX, my = Ui.mouseY, moved = Math.abs(mx - lastMouseX) + Math.abs(my - lastMouseY);
        if (moved > 0 && mx > x1 && mx < x2 && my > surface - 3 && my < bottom) poke(mx, Math.min(72 * dt, moved * 0.1f));
        lastMouseX = mx;
        lastMouseY = my;
    }

    void splash(float x, float power) {
        poke(x, power);
        for (int i = 0; i < 9 && FroschConfig.get().uiAnimations && Gfx.theme().waves; i++) {
            double r = Math.random();
            drops.add(new float[]{x + (i - 4) * 2.5f, surface - 2, (i - 4) * (7 + 8 * (float) r), -45 - 60 * (float) Math.random() * Math.min(1, power / 5), 0.8f + (float) r});
        }
    }

    private void drawWater() {
        int light = Gfx.lerpColor(Gfx.WATER, Gfx.ACCENT, 0.16f), deep = Gfx.DEEP;
        // a slower wave further back
        float t = Anim.time();
        int far = Gfx.alpha(Gfx.lerpColor(Gfx.WATER, Gfx.ACCENT, 0.05f), 0.65f);
        for (int i = 0; i < 40; i++) {
            float a = x1 + (x2 - x1) * i / 40f, b = x1 + (x2 - x1) * (i + 1) / 40f;
            float ya = surface - 3.5f + 1.5f * (float) Math.sin(a * 0.035f - t * 0.8f), yb = surface - 3.5f + 1.5f * (float) Math.sin(b * 0.035f - t * 0.8f);
            Gfx.strip(a, ya, b, yb, surface + 8, surface + 8, far, far);
        }
        int columns = 72;
        float from = x1, fromY = water(x1), fromB = bottomAt(x1);
        List<Float> xs = new ArrayList<>();
        for (int i = 1; i <= 8; i++) xs.add(x1 + radius * i / 8);
        for (int i = 1; i < columns; i++) xs.add(x1 + radius + (x2 - x1 - 2 * radius) * i / columns);
        for (int i = 0; i <= 8; i++) xs.add(x2 - radius + radius * i / 8);
        for (float x : xs) {
            float y = water(x), b = bottomAt(x);
            Gfx.strip(from, fromY, x, y, fromB, b, light, deep);
            Gfx.line(from, fromY, x, y, 1.3f, Gfx.alpha(Gfx.mix(Gfx.ACCENT, 0xFFFFFF, 0.45f) | 0xFF000000, 0.75f));
            from = x;
            fromY = y;
            fromB = b;
        }
        // moving light in the water
        for (int i = 0; i < 9; i++) {
            float room = Math.max(1, x2 - x1 - 60), at = (i * 97 + t * (4 + i % 3)) % room, y = surface + 9 + i * 53 % (bottom - surface - 14);
            // it starts again on the other side, so it is invisible at both ends
            float a = (0.5f + 0.5f * (float) Math.sin(t * 1.3f + i * 2.1f)) * Anim.clamp(Math.min(at, room - at) / 25);
            Gfx.ellipse(x1 + 20 + at, y, 7 + i % 4 * 4, 0.6f, Gfx.alpha(0x2EFFFFFF, a));
        }
    }

    /** The water follows the round corners of the window. */
    private float bottomAt(float x) {
        float d = Math.min(x - x1, x2 - x);
        if (d >= radius) return bottom;
        float k = radius - d;
        return bottom - radius + (float) Math.sqrt(Math.max(0, radius * radius - k * k));
    }

    // ---------- pads ----------

    private float padX(int i) {
        int n = Tab.values().length;
        float step = Math.min(100, (x2 - x1 - 24) / n);
        return (x1 + x2) / 2 + (i - (n - 1) / 2f) * step;
    }

    void draw(Tab active, Consumer<Tab> open) {
        move();
        float seat = padX(active.ordinal());
        mascot.move(active.ordinal(), seat, water(seat) + 1, x -> poke(x, 2.5f), x -> splash(x, 5));
        drawWater();
        Theme t = Gfx.theme();
        Tab[] tabs = Tab.values();
        float step = padX(1) - padX(0), rx = Math.min(25, step * 0.36f);
        int over = -1;
        Gfx.glide(true);
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            float x = padX(i);
            boolean on = mascot.on(i), hover = Ui.over(x - step / 2, surface - 24, x + step / 2, bottom);
            if (hover) over = i;
            float h = Anim.on(Anim.id("pad", i), hover && !on), dip = Anim.spring(Anim.id("dip", i), on ? 1.6f : hover ? 0.7f : 0, 240, 11);
            float y = water(x) + dip + 0.5f;
            pad(x, y, rx, h);
            float show = Anim.spring(Anim.id("padIcon", i), i == active.ordinal() && !Mascot.none() ? 0 : 1, 320, 20);
            if (show > 0.05f) {
                float bob = (float) Math.sin(Anim.time() * 1.8f + i) * 0.7f;
                tab.icon.draw(x, y - 11 + bob - 2.5f * h, 13 * show, i == active.ordinal() ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, h));
            }
            Bar.unread(tab, x + 9, y - 17);
            float a = Anim.to(Anim.id("padText", i), i == active.ordinal() ? 1 : 0, 14), ty = Math.min(bottom - 11, surface + 13);
            Gfx.centered(false, 7, tab.title, x, ty, Gfx.alpha(Gfx.lerpColor(t.waterMuted, t.waterText, h), 1 - a));
            Gfx.centered(true, 7, tab.title, x, ty, Gfx.alpha(t.waterText, a));
            int pick = i;
            Ui.hitSilent(x - step / 2, surface - 14, x + step / 2, bottom, () -> {
                poke(Ui.mouseX, 2.5f);
                if (pick == active.ordinal()) mascot.greet();
                if (Mascot.none()) Ui.sound();
                open.accept(tabs[pick]);
            });
            if (hover) Gfx.hand();
        }
        if (over != hovered) {
            hovered = over;
            if (over >= 0) poke(padX(over), 0.9f);
        }
        for (float[] d : drops) Gfx.circle(d[0], d[1], d[4], Gfx.alpha(Gfx.mix(Gfx.ACCENT, 0xFFFFFF, 0.5f) | 0xFF000000, 0.85f));
        mascot.draw(2);
        Gfx.glide(false);
    }

    private void pad(float x, float y, float rx, float hover) {
        Theme t = Gfx.theme();
        int top = Gfx.lerpColor(t.pad, 0xFFFFFFFF, 0.14f * hover);
        float ry = rx * 0.24f;
        Gfx.ellipse(x, y + 2.6f, rx * 1.05f, ry * 1.1f, 0x50000000);
        Gfx.ellipse(x, y + 1.3f, rx, ry, t.padSide);
        if (t.coins) {
            // a coin that lies on the gold
            Gfx.ellipse(x, y, rx, ry, 0xFFFFF23A, 0xFFE2A800);
            Gfx.ellipse(x, y + 0.2f, rx * 0.8f, ry * 0.78f, Gfx.lerpColor(0xFFD79A00, 0xFFFFFFFF, 0.14f * hover), 0xFFFFD021);
            Gfx.ellipse(x, y + 0.6f, rx * 0.76f, ry * 0.7f, Gfx.lerpColor(0xFFFFD021, 0xFFFFFFFF, 0.2f * hover), 0xFFF3B414);
            return;
        }
        Gfx.ellipse(x, y, rx, ry, top, t.padLow);
        // the cut every lily pad has
        int gap = Gfx.lerpColor(Gfx.WATER, Gfx.ACCENT, 0.16f);
        Gfx.triangle(x + rx * 0.12f, y - ry * 0.1f, x + rx * 1.02f, y - ry * 0.62f, x + rx * 1.06f, y + ry * 0.12f, gap);
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(100 + i * 52);
            Gfx.line(x, y, x + rx * 0.8f * (float) Math.cos(a), y + ry * 0.8f * (float) Math.sin(a), 0.5f, 0x40D8FFE4);
        }
    }

}
