package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Emote;
import de.slyrex.frosch.cosmetic.EmotePlay;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Locale;

/** Eight emotes around the mouse, as long as the key is held. Letting go plays the one the mouse points at; after a short press the wheel stays open for a click. */
public final class EmoteWheel extends OwnScreen {
    public static final int PLACES = 8;
    /** The screen is always this high in units of the wheel. */
    private static final float HIGH = 404, INNER = 58, MIDDLE = 52;
    public static final float OUTER = 148;
    /** Whoever lets go faster than this wants to click, in milliseconds. */
    private static final long TAP = 220;
    private static KeyMapping key;
    /** Until when no hint is shown, because the player has just joined somebody. */
    private static long quiet;
    private final long opened = Anim.millis();
    private final EmoteView[] views = views();
    private int lit = -1;
    private boolean stays;

    private EmoteWheel() {
        super("Frosch emotes");
    }

    public static EmoteView[] views() {
        EmoteView[] all = new EmoteView[PLACES];
        for (int i = 0; i < PLACES; i++) all[i] = new EmoteView();
        return all;
    }

    public static void register() {
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.froschmod.emotes", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, FroschClient.openKey().getCategory()));
    }

    public static void open() {
        Minecraft.getInstance().gui.setScreen(new EmoteWheel());
    }

    /** What the key is called right now. */
    public static String keyName() {
        return key.isUnbound() ? "the emote key" : key.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);
    }

    /** Called every tick. */
    public static void tick(Minecraft mc) {
        EmotePlay.Offer o = mc.player == null || mc.gui.screen() != null ? null : EmotePlay.offer();
        while (key.consumeClick()) {
            if (mc.player == null || mc.gui.screen() != null) continue;
            if (o != null) {
                EmotePlay.join(o);
                quiet = Anim.millis() + 1500;
                mc.gui.hud.setOverlayMessage(Component.empty(), false);
            } else open();
        }
        if (o != null && mc.player.tickCount % 10 == 0 && Anim.millis() > quiet)
            mc.gui.hud.setOverlayMessage(Component.literal("Press " + keyName() + ": " + o.emote().title() + " with " + o.player().getName().getString()), false);
    }

    /** The emote in one of the places, or null. */
    public static Emote at(int place) {
        String[] all = FroschConfig.get().moves.wheel;
        Emote e = place < all.length ? Emote.get(all[place]) : null;
        return e == null || !e.open() ? null : e;
    }

    /** Plays an emote and says why, if that does not work. */
    public static void play(Emote e) {
        String problem = EmotePlay.play(e);
        if (problem != null) Toasts.show("No emote right now", problem, Icons.of(Items.ARMOR_STAND));
    }

    // ---------- the picture ----------

    @Override
    protected boolean ownColors() {
        return false;
    }

    @Override
    protected boolean light() {
        return false;
    }

    @Override
    protected int accent() {
        return Gfx.ACCENT;
    }

    @Override
    protected float unitNow() {
        return height / HIGH;
    }

    @Override
    protected void paint(GuiGraphicsExtractor graphics) {
        float cx = vw / 2f, cy = HIGH / 2, in = FroschConfig.get().uiAnimations ? Anim.out(Anim.clamp((Anim.millis() - opened) / 150f)) : 1;
        lit = under(Ui.mouseX - cx, Ui.mouseY - cy);
        Gfx.glow(cx, cy, 250, 220, Gfx.alpha(0xB0000000, in));
        Ui.hitSilent(cx - OUTER, cy - OUTER, cx + OUTER, cy + OUTER, this::take);
        float old = Gfx.fade(in);
        draw(views, "emoteWheel", cx, cy, lit, 0.7f + 0.3f * in);
        Emote e = lit < 0 ? null : at(lit);
        if (e == null) middle(cx, cy, lit < 0 ? "Emotes" : "Empty", lit < 0 ? "Point at one" : "Fill it in the menu");
        else if (e.two()) middle(cx, cy, e.title(), "For two: somebody", "near joins in");
        else middle(cx, cy, e.title(), e.endless() ? "Until you move" : stays ? "Click" : "Let go of " + keyName());
        below(cx, cy + OUTER + 6);
        Gfx.unfade(old);
    }

    /** The place this far away from the middle of the wheel, or -1. */
    public static int under(float dx, float dy) {
        float away = (float) Math.hypot(dx, dy);
        return away < 30 || away > OUTER + 40 ? -1 : Math.floorMod(Math.round((float) Math.toDegrees(Math.atan2(dx, -dy)) * PLACES / 360), PLACES);
    }

    /** All places around a point; the figure in the lit one moves. in is 1 when they are completely out. */
    public static void draw(EmoteView[] views, String id, float cx, float cy, int lit, float in) {
        for (int i = 0; i < PLACES; i++) place(views[i], id, i, cx, cy, i == lit, in);
    }

    private static void place(EmoteView view, String id, int i, float cx, float cy, boolean lit, float in) {
        Emote e = at(i);
        float on = Anim.to(Anim.id(id, i), lit ? 1 : 0, 18), r2 = (OUTER + 5 * on) * in, r1 = INNER * in, from = (i - 0.5f) * 360 / PLACES + 1.1f, to = (i + 0.5f) * 360 / PLACES - 1.1f;
        Gfx.arc(cx, cy, r2, r2 - r1, from, to, Gfx.alpha(Gfx.PANEL, 0.86f));
        if (on > 0.01f) Gfx.arc(cx, cy, r2, r2 - r1, from, to, Gfx.alpha(Gfx.ACCENT, 0.24f * on));
        Gfx.arc(cx, cy, r2, 0.8f + 1.4f * on, from, to, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, on));
        double a = Math.PI * 2 * i / PLACES;
        float mid = (r1 + r2) / 2, x = cx + mid * (float) Math.sin(a), y = cy - mid * (float) Math.cos(a);
        if (e == null) {
            Icon.PLUS.draw(x, y, 11, Gfx.DIM);
            return;
        }
        float t = lit ? Anim.seconds(id + "Time" + i, 1) : -1;
        if (!lit) Anim.set(id + "Time" + i, 0);
        view.draw(e, t, true, x, y + 23, 46 + 4 * on, 60, e.two() ? 100 : 196, 0.08f, new Portrait.Box(x - 42, y - 44, x + 42, y + 34));
        float size = Math.min(6.8f, 6.8f * 74 / Gfx.measure(true, 6.8f, e.title()));
        Gfx.centered(true, size, e.title(), x, y + 27, Gfx.lerpColor(Gfx.TEXT, Gfx.ACCENT, on));
    }

    /** The words in the middle of the wheel. */
    public static void middle(float cx, float cy, String title, String... more) {
        Gfx.circle(cx, cy, MIDDLE, Gfx.alpha(Gfx.PANEL, 0.92f));
        Gfx.arc(cx, cy, MIDDLE, 0.8f, 0, 360, Gfx.STROKE);
        List<String> words = Gfx.lines(title, 84, 11);
        float y = cy - (words.size() * 12 + 3 + more.length * 8) / 2f;
        for (String w : words) {
            Gfx.centered(true, 10.5f, w, cx, y, Gfx.TEXT);
            y += 12;
        }
        y += 3;
        for (String m : more) {
            Gfx.centered(false, 6.5f, m, cx, y, Gfx.MUTED);
            y += 8;
        }
    }

    /** Buttons below the wheel: dance with somebody near, and all emotes. */
    private void below(float cx, float y) {
        List<EmotePlay.Offer> near = EmotePlay.dancers();
        String all = "All emotes";
        int w1 = Gfx.width(all) + 34, w2 = 0;
        String join = "";
        if (!near.isEmpty()) {
            join = near.getFirst().emote().title() + " with " + Gfx.clip(near.getFirst().player().getName().getString(), 80);
            w2 = Gfx.width(join) + 24;
        }
        int x = Math.round(cx - (w1 + (w2 > 0 ? w2 + 6 : 0)) / 2f), top = Math.round(y);
        if (w2 > 0) {
            Emote e = near.getFirst().emote();
            Ui.primary(x, top, w2, 18, join, () -> {
                onClose();
                play(e);
            });
            x += w2 + 6;
        }
        Ui.button(x, top, w1, 18, Icon.GRID, all, () -> minecraft.gui.setScreen(FroschScreen.at(Module.MOVES, null)));
    }

    // ---------- the keys ----------

    private void take() {
        Emote e = lit < 0 ? null : at(lit);
        if (e == null && lit >= 0) {
            minecraft.gui.setScreen(FroschScreen.at(Module.MOVES, null));
            return;
        }
        onClose();
        if (e != null) play(e);
    }

    private void letGo() {
        if (stays) return;
        if (Anim.millis() - opened < TAP && lit < 0) stays = true;
        else take();
    }

    @Override
    protected boolean key(KeyEvent event) {
        int n = event.key() - InputConstants.KEY_1;
        if (n >= 0 && n < PLACES) {
            lit = n;
            take();
            return true;
        }
        if (!stays || !key.matches(event)) return false;
        onClose();
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (!key.matches(event)) return super.keyReleased(event);
        letGo();
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (key.matchesMouse(event)) letGo();
        return super.mouseReleased(event);
    }
}
