package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ClosetSettings;
import de.slyrex.frosch.cosmetic.KillShow;
import de.slyrex.frosch.cosmetic.KillSounds;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Model3D;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;

/** The figure on its pond at the left side of the wardrobe. It tries on whatever is under the mouse. */
final class ClosetStage {
    /** What the figure has on for a moment, and the two lines above it. thing is null for a whole outfit. */
    private record Try(Outfit outfit, Thing thing, int style, String title, String hint) {
    }

    private static final int STAND = 0, WALK = 1, SNEAK = 2;
    private static final String[] POSES = {"Stand still", "Walk", "Sneak"};
    /** How far the wheel can move the camera, and how big the figure is at both ends. */
    private static final int WAY = 320;
    private static final float NEAR = 3.2f, FAR = 0.5f;
    private static final long BOUNCE = Anim.id("closetBounce");
    private static final float PUFF = 0.5f;

    private static int pose;
    /** Where a cloud comes up because something was put on; null for the whole body. */
    private static Slot puffed;
    private static int puffColor;
    private static long puffedAt;

    private final Scroll camera = new Scroll();
    private final ClosetDoll doll = new ClosetDoll();
    private Try trying;
    private long triedAt;
    /** The place the camera looks at. */
    private Slot seen;
    private boolean looked;
    /** The finisher that plays on the stage. */
    private Thing playing;
    private int playingStyle;
    private long started;
    private float heard;
    private boolean loud;
    private Model3D alone;

    /** Something was put on or taken off: the figure hops a little in a small cloud. */
    static void puff(Slot slot, int color) {
        puffed = slot;
        puffColor = color;
        puffedAt = Anim.now();
        Anim.kick(BOUNCE, 1);
    }

    // ---------- trying on ----------

    /** Called while the mouse is on a thing; the figure keeps it on for a moment while the mouse goes to the next one. */
    void tryOn(Thing thing, int style) {
        Outfit worn = Outfit.mine();
        Slot slot = thing.slot();
        boolean kill = slot == Slot.KILL, same = worn.thing(slot) == thing && worn.style(slot) == style;
        String kind = Closet.styleName(thing, style), hint = same ? kill ? "You use this one" : "You wear this" : kill ? "Click to use it" : "Click to wear it";
        tryOn(new Try(worn.with(slot, thing.id(), style), thing, style, thing.title(), kind.isEmpty() ? hint : kind + ". " + hint));
    }

    /** The same for a whole outfit, or for another size or place. */
    void tryOn(Outfit outfit, String title, String hint) {
        tryOn(new Try(outfit, null, 0, title, hint));
    }

    private void tryOn(Try what) {
        trying = what;
        triedAt = Anim.now();
    }

    // ---------- the camera ----------

    /** Turns to the side where things of this kind are and comes closer to small ones. */
    private void look(Slot slot) {
        seen = slot;
        looked = true;
        Portrait.face(slot == Slot.WINGS ? 22 : slot == Slot.TRAIL ? 236 : 202);
        float zoom = slot == null ? 1 : switch (slot) {
            case HAT -> 1.75f;
            case FACE -> 2.2f;
            case WINGS -> 1.15f;
            case BUDDY -> 1.3f;
            case TRAIL -> 0.68f;
            case KILL -> FAR;
            default -> 1;
        };
        camera.to(WAY * (float) (Math.log(zoom / NEAR) / Math.log(FAR / NEAR)));
    }

    /** What is in the middle of the picture up close: the part of the height above the feet. */
    private static float middle(Slot slot) {
        return slot == null ? 0.6f : switch (slot) {
            case HAT, FACE -> 0.84f;
            case BUDDY -> 0.74f;
            case TRAIL -> 0.2f;
            default -> 0.55f;
        };
    }

    /** The wheel scrolls a list nobody can see, and how far it is scrolled is how far away the camera is. */
    private float zoom(int x, int y, int w, int b) {
        float old = Gfx.fade(0);
        int start = camera.begin(x, y, x + w - 8, b);
        camera.end(start, start + b - y + WAY);
        Gfx.unfade(old);
        return Anim.to("closetZoom", NEAR * (float) Math.pow(FAR / NEAR, (y - start) / (float) WAY), 16);
    }

    // ---------- drawing ----------

    /** slot is the open list, null for the other tabs. */
    void draw(int x, int y, int w, int bottom, Slot slot) {
        int b = bottom - 26;
        if (trying != null && Anim.now() - triedAt > 250_000_000) trying = null;
        Outfit worn = Outfit.mine();
        Thing show = trying != null ? trying.thing : slot == null ? null : worn.thing(slot);
        int style = trying != null ? trying.style : slot == null ? 0 : worn.style(slot);
        Slot where = show != null ? show.slot() : slot;
        if (!looked || where != seen) look(where);
        boolean kill = where == Slot.KILL;
        float zoom = zoom(x, y, w, b), close = Anim.clamp((zoom - 1) / 0.75f);
        float h = Math.min((b - y) * 0.56f, w * 0.66f) * zoom * (1 + Anim.spring(BOUNCE, 0, 420, 15));
        float floor = Anim.lerp(b - 30, (y + b) / 2f + h * Anim.to("closetMiddle", middle(where), 8), close);
        // the figure steps aside, so that its buddy is in the picture too
        int place = worn.fit().buddyPlace();
        float aside = where != Slot.BUDDY || place > 1 ? 0 : (place == 0 ? 0.19f : -0.19f) * (float) Math.cos(Math.toRadians(Portrait.angle()));
        float cx = x + w / 2f + h * Anim.to("closetAside", aside, 8);
        Portrait.Box box = new Portrait.Box(x, y, x + w, b);
        ClosetSettings c = FroschConfig.get().closet;
        Scene.draw(x, y, x + w, b, 10, 1 + 0.35f * close, c.day);
        Portrait.turnable(box);
        Ui.clip(x + 1, y + 1, x + w - 1, b - 1);
        Scene.pad(cx, floor, w * (kill ? 0.44f : 0.33f) * Math.max(1, zoom));
        float tilt = Anim.to("closetTilt", kill || where == Slot.AURA ? 0.3f : where == Slot.TRAIL ? 0.42f : 0.12f, 8);
        if (kill) effect(show, style, cx, floor, h, tilt, box);
        else {
            Portrait.run(pose == WALK ? 0.6f : where == Slot.TRAIL ? 1 : 0);
            Portrait.sneak(pose == SNEAK);
            if (!Ui.dragging()) Portrait.lookAt(Ui.mouseX - cx, Ui.mouseY - floor + h * 0.8f, where == Slot.HAT || where == Slot.FACE ? 9 : 22);
            Outfit on = trying != null ? trying.outfit : worn;
            // without a world there is no player
            if (!Portrait.draw(cx, floor + 1, h, tilt, on, box)) doll.draw(on, cx, floor + 1, h * 0.9f, Portrait.angle() - 180, true);
            puffs(cx, floor, h);
        }
        Ui.unclip();
        title(x, y, w, slot, show);
        Gfx.outline(x, y, x + w, b, 10, Gfx.STROKE);
        if (!kill) poses(x + 5, y + 44);
        buttons(x, bottom - 20, w, kill ? show : null, style);
    }

    private void title(int x, int y, int w, Slot slot, Thing show) {
        float cx = x + w / 2f;
        String title, hint;
        if (trying != null) {
            title = trying.title;
            hint = trying.hint;
        } else if (show != null) {
            title = show.title();
            String kind = Closet.styleName(show, Outfit.mine().style(slot));
            hint = kind.isEmpty() ? slot == Slot.KILL ? "You use this one" : "You wear this" : kind;
        } else {
            title = slot == null ? "Your look" : slot == Slot.KILL ? "No finisher yet" : "Try something on";
            hint = slot == null ? "In the game: press F5" : "Move the mouse over the pictures";
        }
        Gfx.round(x + 1, y + 1, x + w - 1, y + 40, 9, 0, 0xB0061210, 0x00061210);
        Gfx.boldCentered(Gfx.clipBold(title, w - 12), cx, y + 10, 0xFFFFFFFF);
        Gfx.smallCentered(Gfx.clipSmall(hint, w - 12), cx, y + 23, trying == null && show != null ? Gfx.ACCENT : 0xC0FFFFFF);
    }

    /** How the figure stands, from which side it is seen, and the time of the day. */
    private void poses(float x, float y) {
        for (int i = 0; i < 3; i++, y += 23) {
            int p = i;
            int color = picture(x, y, pose == i, POSES[i], () -> pose = p);
            if (i == STAND) ClosetFigures.stand(x + 10, y + 3, color);
            else if (i == WALK) ClosetFigures.walk(x + 10, y + 3, color);
            else ClosetFigures.sneak(x + 10, y + 3, color);
        }
        boolean behind = Math.cos(Math.toRadians(Portrait.angle())) > 0;
        Icon.REFRESH.draw(x + 10, y + 10, 11, picture(x, y, false, behind ? "Look from the front" : "Look from behind", () -> Portrait.face(behind ? 202 : 22)));
        y += 23;
        ClosetSettings c = FroschConfig.get().closet;
        (c.day ? Icon.MOON : Icon.SUN).draw(x + 10, y + 10, 11, picture(x, y, false, c.day ? "By night" : "By day", () -> {
            c.day = !c.day;
            FroschConfig.save();
        }));
    }

    /** A small button on the picture. Returns the color for what is on it. */
    private static int picture(float x, float y, boolean on, String hint, Runnable action) {
        float a = Anim.on(Anim.id("closetPose" + hint.charAt(0), (int) y), Ui.over(x, y, x + 20, y + 20));
        Gfx.round(x, y, x + 20, y + 20, 6, Gfx.lerpColor(0x80061210, 0xC0143028, a));
        if (on) Gfx.outline(x, y, x + 20, y + 20, 6, Gfx.ACCENT);
        Ui.tip(x, y, x + 20, y + 20, hint);
        Ui.hit(x, y, x + 20, y + 20, action);
        return on ? Gfx.ACCENT : Gfx.lerpColor(0xB0FFFFFF, 0xFFFFFFFF, a);
    }

    private void buttons(int x, int y, int w, Thing effect, int style) {
        int undo = x + w - 20;
        boolean can = Closet.canUndo();
        float old = Gfx.fade(can ? 1 : 0.4f);
        Ui.button(undo, y, 20, 20, Icon.UNDO, "Undo", Closet::undo);
        Gfx.unfade(old);
        Ui.tip(undo, y, undo + 20, y + 20, can ? "Undo" : "Nothing to undo yet");
        if (effect != null && Minecraft.getInstance().player != null) {
            Ui.primary(x, y, w - 52, 20, Icon.PLAY, "Play it in the world", () -> {
                KillShow.preview(effect, style);
                Minecraft.getInstance().gui.setScreen(null);
            });
            Ui.button(undo - 26, y, 20, 20, Icon.DICE, "Random", Closet::random);
            Ui.tip(undo - 26, y, undo - 6, y + 20, "Random look");
            return;
        }
        int half = (w - 32) / 2;
        Ui.button(x, y, half, 20, Icon.DICE, "Random", Closet::random);
        Ui.button(x + half + 6, y, w - 32 - half, 20, "Take all off", Closet::takeAllOff);
    }

    /** Small square clouds, like the ones of the game, where something has just changed. */
    private static void puffs(float cx, float floor, float h) {
        float t = (Anim.now() - puffedAt) / 1e9f / PUFF;
        if (t < 0 || t >= 1 || !FroschConfig.get().uiAnimations) return;
        float side = (float) Math.cos(Math.toRadians(Portrait.angle())), x = cx, y, r;
        if (puffed == null) {
            y = floor - h * 0.45f;
            r = h * 0.42f;
        } else switch (puffed) {
            case HAT -> {
                y = floor - h * 0.92f;
                r = h * 0.2f;
            }
            case FACE -> {
                y = floor - h * 0.79f;
                r = h * 0.17f;
            }
            case WINGS -> {
                y = floor - h * 0.6f;
                r = h * 0.34f;
            }
            case BUDDY -> {
                x -= side * h * 0.43f;
                y = floor - h * 0.75f;
                r = h * 0.17f;
            }
            default -> {
                y = floor;
                r = h * 0.34f;
            }
        }
        float far = r * (0.45f + 0.75f * Anim.out(t));
        for (int i = 0; i < 14; i++) {
            // every second one is further inside and a little smaller
            double a = i * 0.45 + 0.35 * Math.sin(i * 7);
            float d = i % 2 == 0 ? far : far * 0.7f, s = r * (i % 2 == 0 ? 0.2f : 0.14f) * (1 - t);
            float px = x + d * (float) Math.cos(a), py = y + d * 0.8f * (float) Math.sin(a) - r * 0.3f * t;
            Gfx.fill(px - s, py - s, px + s, py + s, Gfx.alpha(i % 3 == 0 ? 0xFF000000 | puffColor : 0xFFFFFFFF, 0.85f * (1 - t * t)));
        }
    }

    // ---------- finishers ----------

    /** Plays the effect again and again; the sounds only once after a click. */
    private void effect(Thing show, int style, float cx, float floor, float h, float tilt, Portrait.Box box) {
        if (show != playing || style != playingStyle) play(show, style, false);
        if (show == null) return;
        float t = (Anim.now() - started) / 1e9f;
        if (loud && FroschConfig.get().killSound) KillSounds.between(show.id(), heard, t, c -> Ui.sound(c.sound(), c.pitch(), c.volume() * 0.6f));
        heard = t;
        if (t > show.size() + 0.6f) play(show, style, false);
        if (t < show.size() && !Portrait.act(show, style, t, cx, floor, h, tilt, box)) {
            if (alone == null) alone = new Model3D(show);
            alone.style(style).big(cx, (box.y1() + box.y2()) / 2, h * 2.6f, t);
        }
    }

    void play(Thing effect, int style, boolean sound) {
        if (effect != playing) alone = null;
        playing = effect;
        playingStyle = style;
        started = Anim.now();
        heard = -1;
        loud = sound;
    }
}
