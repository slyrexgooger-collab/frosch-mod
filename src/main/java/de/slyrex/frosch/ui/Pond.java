package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.ChatFeatures;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * The navigation of the menu: a pond with one lily pad per tab. The frog sits on the open tab and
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

    // the frog
    private int seat = -1;
    private boolean jumping;
    private float frogX, frogY, startX, startY;
    private long jumpStart;
    /** Seconds the frog ducks before it leaves the ground, and seconds in the air. */
    private float duck, jumpTime;
    private long lastCroak;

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
        if (!FroschConfig.get().uiAnimations) {
            Arrays.fill(height, 0);
            Arrays.fill(before, 0);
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
        for (int i = 0; i < 9 && FroschConfig.get().uiAnimations; i++) {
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

    // ---------- pads and frog ----------

    private float padX(int i) {
        int n = Tab.values().length;
        float step = Math.min(100, (x2 - x1 - 24) / n);
        return (x1 + x2) / 2 + (i - (n - 1) / 2f) * step;
    }

    void draw(Tab active, Consumer<Tab> open) {
        move();
        moveFrog(active.ordinal());
        drawWater();
        Tab[] tabs = Tab.values();
        float step = padX(1) - padX(0), rx = Math.min(25, step * 0.36f);
        int over = -1;
        Gfx.glide(true);
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            float x = padX(i);
            boolean on = i == seat && !jumping, hover = Ui.over(x - step / 2, surface - 24, x + step / 2, bottom);
            if (hover) over = i;
            float h = Anim.on(Anim.id("pad", i), hover && !on), dip = Anim.spring(Anim.id("dip", i), on ? 1.6f : hover ? 0.7f : 0, 240, 11);
            float y = water(x) + dip + 0.5f;
            pad(x, y, rx, h);
            float show = Anim.spring(Anim.id("padIcon", i), i == active.ordinal() ? 0 : 1, 320, 20);
            if (show > 0.05f) {
                float bob = (float) Math.sin(Anim.time() * 1.8f + i) * 0.7f;
                tab.icon.draw(x, y - 11 + bob - 2.5f * h, 13 * show, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, h));
            }
            if (tab == Tab.CHAT && ChatFeatures.totalUnread() > 0) {
                String n = String.valueOf(ChatFeatures.totalUnread());
                float w = Math.max(10, Gfx.measure(true, Gfx.SMALL, n) + 6);
                Gfx.pill(x + 9, y - 22, x + 9 + w, y - 12, Gfx.ACCENT);
                Gfx.centered(true, Gfx.SMALL, n, x + 9 + w / 2, y - 20, Gfx.ON_ACCENT);
            }
            float a = Anim.to(Anim.id("padText", i), i == active.ordinal() ? 1 : 0, 14), ty = Math.min(bottom - 11, surface + 13);
            Gfx.centered(false, 7, tab.title, x, ty, Gfx.alpha(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, h), 1 - a));
            Gfx.centered(true, 7, tab.title, x, ty, Gfx.alpha(Gfx.TEXT, a));
            int pick = i;
            Ui.hitSilent(x - step / 2, surface - 14, x + step / 2, bottom, () -> {
                poke(Ui.mouseX, 2.5f);
                if (pick == active.ordinal() && !jumping) croak();
                open.accept(tabs[pick]);
            });
            if (hover) Gfx.hand();
        }
        if (over != hovered) {
            hovered = over;
            if (over >= 0) poke(padX(over), 0.9f);
        }
        for (float[] d : drops) Gfx.circle(d[0], d[1], d[4], Gfx.alpha(Gfx.mix(Gfx.ACCENT, 0xFFFFFF, 0.5f) | 0xFF000000, 0.85f));
        drawFrog();
        Gfx.glide(false);
    }

    private void pad(float x, float y, float rx, float hover) {
        int top = 0xFF000000 | Gfx.mix(0x3FA85F, Gfx.ACCENT, 0.25f), low = 0xFF000000 | Gfx.mix(0x1F6B3C, Gfx.ACCENT, 0.10f);
        top = Gfx.lerpColor(top, 0xFFFFFFFF, 0.14f * hover);
        float ry = rx * 0.24f;
        Gfx.ellipse(x, y + 2.6f, rx * 1.05f, ry * 1.1f, 0x50000000);
        Gfx.ellipse(x, y + 1.3f, rx, ry, 0xFF123F25);
        Gfx.ellipse(x, y, rx, ry, top, low);
        // the cut every lily pad has
        int gap = Gfx.lerpColor(Gfx.WATER, Gfx.ACCENT, 0.16f);
        Gfx.triangle(x + rx * 0.12f, y - ry * 0.1f, x + rx * 1.02f, y - ry * 0.62f, x + rx * 1.06f, y + ry * 0.12f, gap);
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(100 + i * 52);
            Gfx.line(x, y, x + rx * 0.8f * (float) Math.cos(a), y + ry * 0.8f * (float) Math.sin(a), 0.5f, 0x40D8FFE4);
        }
    }

    private void moveFrog(int active) {
        long now = Anim.now();
        if (seat < 0) {
            // the menu opens: the frog falls into the picture
            seat = active;
            startX = padX(active) - 26;
            startY = surface - 74;
            start(now, 0, 0.38f);
        } else if (seat != active) {
            startX = frogX;
            startY = frogY;
            seat = active;
            // it can only push off from the ground, in the air it just changes its direction
            if (!jumping) poke(startX, 2.5f);
            start(now, jumping ? 0 : 0.06f, 0.35f + 0.05f * Math.min(4, Math.abs(startX - padX(active)) / 100));
            Ui.sound(SoundEvents.FROG_LONG_JUMP, 1.35f, 0.22f);
        }
        float tx = padX(seat), ty = water(tx) + 1;
        float u = Math.max(0, ((now - jumpStart) / 1e9f - duck) / jumpTime);
        if (jumping && (u >= 1 || !FroschConfig.get().uiAnimations)) {
            jumping = false;
            splash(tx, 5);
            Anim.kick(Anim.id("frogSquash"), -13);
            Ui.sound(SoundEvents.FROG_STEP, 1.1f, 0.35f);
        }
        if (!jumping) {
            frogX = tx;
            frogY = ty;
            return;
        }
        float arc = Math.min(44, 16 + Math.abs(tx - startX) * 0.16f);
        frogX = startX + (tx - startX) * u;
        frogY = startY + (ty - startY) * u - arc * 4 * u * (1 - u);
    }

    private void start(long now, float duck, float seconds) {
        jumping = true;
        jumpStart = now;
        this.duck = duck;
        jumpTime = seconds;
    }

    private void drawFrog() {
        boolean air = jumping && (Anim.now() - jumpStart) / 1e9f >= duck;
        // one spring for everything: small before the jump, long in the air, flat when it lands
        float high = Anim.spring(Anim.id("frogSquash"), air ? 1.1f : jumping ? 0.7f : 1, jumping ? 900 : 380, jumping ? 40 : 13);
        float croak = Math.max(0, (float) Math.sin((Anim.millis() - lastCroak) / 90.0)) * Anim.clamp(1 - (Anim.millis() - lastCroak) / 900f);
        // in the air it looks where it goes
        Frog.draw(frogX, frogY, 2, 2 - high, high, air, (jumping ? padX(seat) : Ui.mouseX) < frogX ? -1 : 1, croak);
    }

    private void croak() {
        lastCroak = Anim.millis();
        Anim.kick(Anim.id("frogSquash"), -7);
        Ui.sound(SoundEvents.FROG_AMBIENT, 1.1f, 0.5f);
    }
}
