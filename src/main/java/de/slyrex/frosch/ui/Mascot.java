package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Secrets;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.stream.IntStream;

/** The small animal that sits on the open tab and jumps when another one is picked. */
public final class Mascot {
    /** Designs save the place in this list, so new ones come last. */
    public static final String[] NAMES = {"My buddy", "Orange frog", "White frog", "Blue frog", "Pink frog", "Golden frog", "Slime", "Axolotl", "Duck", "Fox", "Penguin", "None", "Green frog", "Coin", "Banana", "Red frog that smokes", "Blue sheep"};
    public static final int BUDDY = 0, NONE = 11, GREEN = 12, COIN = 13, BANANA = 14, SMOKER = 15, SHEEP = 16;
    private static final int FROGS = 6, BLACK = 0xFF16201B, WHITE = 0xFFFFFFFF;

    /** 12 pixels wide. G, D, L and X are the main, dark, light and extra color, E is an eye; the frogs have W and B for the two halves of an eye. */
    private static final String[] SLIME = {
            ".GGGGGGGGGG.",
            ".GLLGGGGGGG.",
            ".GLXXXXXXGG.",
            ".GGXXXXXXGG.",
            ".GGXEXXEXGG.",
            ".GGXEXXEXGG.",
            ".GGXXXXXXGG.",
            ".GGXXXDXXGG.",
            ".GGXXXXXXGG.",
            ".DDDDDDDDDD.",
    }, AXOLOTL = {
            "D.DD....DD.D",
            ".DGGGGGGGGD.",
            "DDGGGGGGGGDD",
            ".GGEGGGGEGG.",
            "DDGGGGGGGGDD",
            ".GGXGDDGXGG.",
            "..GGGGGGGG..",
            "..LGGGGGGL..",
            ".LL.LLLL.LL.",
    }, DUCK = {
            "....GGGG....",
            "...GGGGGG...",
            "...GGGGEGXX.",
            "...GGGGGGXXX",
            "....GGGGG...",
            "G..GGGGGGG..",
            "GGGGDDDGGGG.",
            ".GGGGDDDGGG.",
            ".GGGGGGGGGG.",
            "..LLLLLLLL..",
    }, FOX = {
            "G........G..",
            "GG......GG..",
            "GGGGGGGGGG..",
            "GGGGGGGGGG..",
            "GEGGGGGGEG..",
            "LLGGGGGGLL..",
            "LLLLXXLLLL.L",
            ".LLLLLLLL.GL",
            "..GGGGGG.GGG",
            "..D.GG.D.GG.",
    }, PENGUIN = {
            "...GGGGGG...",
            "..GGGGGGGG..",
            "..GLLGGLLG..",
            "..GLELLELG..",
            "..GLLXXLLG..",
            ".GGLLLLLLGG.",
            ".GGLLLLLLGG.",
            "..GLLLLLLG..",
            "..GGLLLLGG..",
            "...XX..XX...",
    };

    /** Pictures, colors and the sounds for a jump and a click. */
    private record Animal(String[] sits, String[] jumps, int main, int dark, int light, int extra, SoundEvent jump, SoundEvent voice) {
    }

    /** The first one is there as long as the player has no buddy. */
    private static final Animal[] ANIMALS = {
            frog(0xFF3DDC84, 0xFF1E8C4E, 0xFFB8F5C8), frog(0xFFD9824A, 0xFF9E5428, 0xFFF8DDB0), frog(0xFFE4DFD2, 0xFFA99C86, 0xFFFFFCF2),
            frog(0xFF5596F5, 0xFF2C5CB0, 0xFFCBE0FF), frog(0xFFF58AB8, 0xFFBE4F86, 0xFFFFDCEB), frog(0xFFF5C542, 0xFFB57F12, 0xFFFFF1BD),
            still(SLIME, 0xFF7BD66B, 0xFF459639, 0xFFD2FAC7, 0xFF57B84A, SoundEvents.SLIME_JUMP_SMALL, SoundEvents.SLIME_SQUISH_SMALL),
            still(AXOLOTL, 0xFFF9B9D4, 0xFFC9528F, 0xFFE893B9, 0xFFF286B2, SoundEvents.AXOLOTL_SPLASH, SoundEvents.AXOLOTL_IDLE_AIR),
            still(DUCK, 0xFFFFD84A, 0xFFDDA62B, 0xFFFFEFA8, 0xFFFF9330, SoundEvents.CHICKEN_EGG, SoundEvents.CHICKEN_EGG),
            still(FOX, 0xFFE8823A, 0xFF5A3422, 0xFFFFF4E6, 0xFF2B1A12, SoundEvents.FOX_SNIFF, SoundEvents.FOX_AMBIENT),
            still(PENGUIN, 0xFF3A4A60, 0xFF1E2733, 0xFFF4F7FA, 0xFFFF9A3C, SoundEvents.CHICKEN_EGG, SoundEvents.CHICKEN_EGG)};

    private static Animal frog(int main, int dark, int light) {
        return new Animal(Frog.SITTING, Frog.JUMPING, main, dark, light, 0, SoundEvents.FROG_LONG_JUMP, SoundEvents.FROG_AMBIENT);
    }

    private static Animal still(String[] art, int main, int dark, int light, int extra, SoundEvent jump, SoundEvent voice) {
        return new Animal(art, art, main, dark, light, extra, jump, voice);
    }

    private int seat = -1;
    private boolean jumping;
    private float x, y, startX, startY, goalX;
    private long jumpStart;
    /** Seconds it ducks before it leaves the ground, and seconds in the air. */
    private float duck, jumpTime;
    private long greeted;

    /** True if the player wants no animal at all; then the open tab keeps its icon. */
    static boolean none() {
        return Gfx.theme().mascot == NONE;
    }

    /** What can be picked, in the order of the page: the secret ones only when they were found, nothing at the end. */
    public static int[] choices() {
        IntStream free = IntStream.of(BUDDY, GREEN, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10), secret = IntStream.of(Secrets.open(NAMES.length)).filter(i -> i >= COIN);
        return IntStream.concat(IntStream.concat(free, secret), IntStream.of(NONE)).toArray();
    }

    /** True while it sits on a tab. */
    boolean on(int tab) {
        return seat == tab && !jumping && !none();
    }

    /** Sits on a tab, or jumps there. leaves gets the place where it takes off, lands the one where it comes down. */
    void move(int tab, float tx, float ty, java.util.function.Consumer<Float> leaves, java.util.function.Consumer<Float> lands) {
        long now = Anim.now();
        goalX = tx;
        if (seat < 0) {
            // the menu opens: it falls into the picture
            seat = tab;
            startX = tx - 26;
            startY = ty - 74;
            start(now, 0, 0.38f);
        } else if (seat != tab) {
            startX = x;
            startY = y;
            seat = tab;
            // it can only push off from the ground, in the air it just changes its direction
            if (!jumping) leaves.accept(startX);
            float way = (float) Math.hypot(startX - tx, startY - ty);
            start(now, jumping ? 0 : 0.06f, 0.35f + 0.05f * Math.min(4, way / 100));
            if (!none()) Ui.sound(coin() ? SoundEvents.ARMOR_EQUIP_GOLD.value() : banana() ? SoundEvents.SLIME_JUMP_SMALL : animal().jump, 1.35f, 0.22f);
        }
        float u = Math.max(0, ((now - jumpStart) / 1e9f * Anim.speed() - duck) / jumpTime);
        if (jumping && (u >= 1 || !FroschConfig.get().uiAnimations)) {
            jumping = false;
            lands.accept(tx);
            Anim.kick(Anim.id("mascotSquash"), -13);
            if (!none()) Ui.sound(coin() ? SoundEvents.ARMOR_EQUIP_CHAIN.value() : SoundEvents.FROG_STEP, 1.1f, 0.35f);
        }
        if (!jumping) {
            x = tx;
            y = ty;
            return;
        }
        float arc = Math.min(44, 16 + Math.abs(tx - startX) * 0.16f);
        x = startX + (tx - startX) * u;
        y = startY + (ty - startY) * u - arc * 4 * u * (1 - u);
    }

    private void start(long now, float duck, float seconds) {
        jumping = true;
        jumpStart = now;
        this.duck = duck;
        jumpTime = seconds;
    }

    void draw(float px) {
        if (none()) return;
        boolean air = jumping && (Anim.now() - jumpStart) / 1e9f * Anim.speed() >= duck;
        // one spring for everything: small before the jump, long in the air, flat when it lands
        float high = Anim.spring(Anim.id("mascotSquash"), air ? 1.1f : jumping ? 0.7f : 1, jumping ? 900 : 380, jumping ? 40 : 13);
        float croak = Math.max(0, (float) Math.sin((Anim.millis() - greeted) / 90.0)) * Anim.clamp(1 - (Anim.millis() - greeted) / 900f);
        // in the air it looks where it goes
        int look = (jumping ? goalX : Ui.mouseX) < x ? -1 : 1;
        Gfx.push();
        Gfx.zoom(2 - high, high, x, y);
        paint(Gfx.theme().mascot, x, y, px, air, look, croak);
        Gfx.pop();
        // the sheep says its word when its tab is clicked, and now and then without a reason
        if (Gfx.theme().mascot == SHEEP && !jumping) {
            float since = Math.min((Anim.millis() - greeted) / 1000f, (Anim.time() + 9) % 14);
            Critter.says(x, y - 13 * px, Math.min(since * 6, (2 - since) * 6));
        }
    }

    /** Says something, because its tab was clicked again. */
    void greet() {
        if (jumping || none()) return;
        greeted = Anim.millis();
        Anim.kick(Anim.id("mascotSquash"), -7);
        if (coin()) Ui.sound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.9f, 0.4f);
        else Ui.sound(banana() ? SoundEvents.SLIME_SQUISH_SMALL : Gfx.theme().mascot == SHEEP ? SoundEvents.SHEEP_AMBIENT : animal().voice, 1.1f, 0.5f);
    }

    private static boolean coin() {
        return Gfx.theme().mascot == COIN;
    }

    private static boolean banana() {
        return Gfx.theme().mascot == BANANA;
    }

    /** Pictures and sounds; the buddies share the ones of the green frog. */
    private static Animal animal() {
        return ANIMALS[Gfx.theme().mascot % GREEN];
    }

    /** One of the animals standing on a point, for small pictures. */
    public static void picture(int kind, float cx, float bottom, float px) {
        if (kind != NONE) paint(kind, cx, bottom, px, false, 1, 0);
    }

    private static void paint(int kind, float cx, float bottom, float px, boolean air, int look, float croak) {
        if (kind == COIN) {
            Coin.stand(cx, bottom, 6 * px);
            return;
        }
        if (kind == BANANA) {
            Banana.stand(cx, bottom, 6 * px);
            return;
        }
        if (kind >= SMOKER) {
            Critter.stand(kind == SHEEP, cx, bottom, 6 * px);
            return;
        }
        if (kind == BUDDY && Pal.buddy()) {
            Pal.stand(cx, bottom, 1.1f * px, -24 * look);
            return;
        }
        // the green frog is number 12, and also there for players without a buddy
        kind %= GREEN;
        Animal a = ANIMALS[kind];
        String[] art = air ? a.jumps : a.sits;
        float left = cx - 6 * px, top = bottom - art.length * px;
        boolean frog = kind < FROGS, blink = !air && Anim.millis() % 4200 < 140;
        if (frog && croak > 0.02f) Gfx.ellipse(cx, top + 8.2f * px, 3.6f * px * (0.6f + 0.6f * croak), 2.6f * px * croak, a.light);
        for (int r = 0; r < art.length; r++) {
            String row = art[r];
            for (int c = 0; c < row.length(); ) {
                char k = row.charAt(c);
                int end = c + 1;
                while (end < row.length() && row.charAt(end) == k) end++;
                int color = switch (k) {
                    case 'G' -> a.main;
                    case 'D' -> a.dark;
                    case 'L' -> a.light;
                    case 'X' -> a.extra;
                    // the pupils of a frog follow the mouse
                    case 'W' -> blink ? a.main : look > 0 ? WHITE : BLACK;
                    case 'B' -> blink ? a.main : look > 0 ? BLACK : WHITE;
                    case 'E' -> blink ? a.dark : BLACK;
                    default -> 0;
                };
                // the others turn their whole body
                boolean turn = !frog && look < 0;
                float x1 = left + (turn ? 12 - end : c) * px, x2 = left + (turn ? 12 - c : end) * px, y = top + r * px;
                if (color != 0) Gfx.fill(x1, y, x2, y + px, color);
                if (blink && (k == 'W' || k == 'B')) Gfx.fill(x1, y + px / 2, x2, y + px, a.dark);
                c = end;
            }
        }
    }
}
