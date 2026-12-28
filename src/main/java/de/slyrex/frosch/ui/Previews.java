package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.phone.PhoneCard;
import de.slyrex.frosch.cosmetic.Emote;
import de.slyrex.frosch.cosmetic.Tag;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.feature.Crosshair;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.feature.TextureMixer;
import de.slyrex.frosch.feature.TextureMixer.Category;
import de.slyrex.frosch.feature.TextureMixer.Style;
import de.slyrex.frosch.hud.HitMark;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.hud.HudPart;
import de.slyrex.frosch.ui.pages.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Random;

/** Small moving pictures on the cards of the overview: every page shows what it does. */
public final class Previews {
    private static final BuddyView BUILT = new BuddyView();
    private static final float R = 7;
    private static final String[] DANCE = {"groove", "ribbit", "cheer"};
    private static final EmoteView[] DANCERS = {new EmoteView(), new EmoteView(), new EmoteView()};
    private static final int RED = 0xFFFF6B6B;
    private static final ItemStack[] PACKS = stacks(Items.GRASS_BLOCK, Items.DIAMOND_SWORD, Items.END_CRYSTAL, Items.GOLDEN_APPLE, Items.BOOKSHELF),
            KIT = stacks(Items.NETHERITE_SWORD, Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.GOLDEN_APPLE, Items.ENDER_PEARL),
            BOX = stacks(Items.DIAMOND, Items.TOTEM_OF_UNDYING, Items.OBSIDIAN, Items.EXPERIENCE_BOTTLE, Items.END_CRYSTAL, Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.NETHERITE_INGOT);
    private static final String[] EMOJIS = {"😀", "❤", "🔥", "🐸", "👍", "⭐", "😎"};
    private static final int[] EMOJI_COLORS = {0xFFFFD45E, 0xFFFF6B81, 0xFFFF9A3D, 0xFF4ADE80, 0xFFFFD45E, 0xFFFFE17A, 0xFFFFD45E};

    private Previews() {
    }

    private static final Model3D CROWN = model(Slot.HAT, "gold"), DRAGON = model(Slot.BUDDY, "dragon"), FROG = model(Slot.BUDDY, "frog");

    private static Model3D model(Slot slot, String id) {
        return new Model3D(Wardrobe.get(slot, id));
    }

    private static void cosmetics(float cx, float cy, float h, float lift) {
        DRAGON.draw(cx - h * 0.72f, cy - 1, h * 0.74f, lift);
        FROG.draw(cx + h * 0.72f, cy + 2, h * 0.7f, lift);
        CROWN.draw(cx, cy, h * 1.02f, lift);
    }

    private static ItemStack[] stacks(Item... items) {
        ItemStack[] out = new ItemStack[items.length];
        for (int i = 0; i < items.length; i++) out[i] = new ItemStack(items[i]);
        return out;
    }

    /** Draws the picture of a page into a box. lift goes to 1 while the mouse is on the card. */
    public static void draw(Module m, float x1, float y1, float x2, float y2, float lift) {
        // everything goes faster under the mouse; without animations it stands still at a good moment
        float t = FroschConfig.get().uiAnimations ? Anim.seconds("preview" + m.name(), 1 + 0.5f * lift) : 2.7f;
        float w = x2 - x1, h = y2 - y1, cx = (x1 + x2) / 2, cy = (y1 + y2) / 2;
        boolean scene = m == Module.CROSSHAIR || m == Module.COMPASS || m == Module.HUD || m == Module.ZOOM || m == Module.OUTLINE || m == Module.HITS;
        if (!scene && m != Module.LOOKS) Gfx.round(x1, y1, x2, y2, R, R, 0x40000000, Gfx.alpha(Gfx.ACCENT, 0.05f + 0.06f * lift));
        Gfx.clip(x1, y1, x2, y2);
        Gfx.push();
        // things come a little closer and look away from the mouse
        if (!scene && m != Module.LOOKS) {
            Gfx.zoom(1 + 0.05f * lift, cx, cy);
            Gfx.move(lift * 4 * away("previewX" + m.name(), Ui.mouseX, x1, x2), lift * 3 * away("previewY" + m.name(), Ui.mouseY, y1, y2));
        }
        switch (m) {
            case SCREEN -> ScreenPage.card(x1, y1, x2, y2, t, lift);
            case SEARCH -> SearchPage.card(x1, y1, x2, y2, t, lift);
            case GALLERY -> GalleryPage.card(x1, y1, x2, y2, t, lift);
            case BUILDER -> BuilderPage.card(x1, y1, x2, y2, t, lift);
            case BUDDY -> BuddyPage.card(x1, y1, x2, y2, t, lift);
            case TASKS -> TasksPage.card(x1, y1, x2, y2, t, lift);
            case STATS -> StatsPage.card(x1, y1, x2, y2, t, lift);
            case GAMES -> GamesPage.card(x1, y1, x2, y2, t, lift);
            case DESIGN -> DesignPage.card(x1, y1, x2, y2, t, lift);
            case PROFILES -> ProfilesPage.card(x1, y1, x2, y2, t, lift);
            case HOTKEYS -> HotkeysPage.card(x1, y1, x2, y2, t, lift);
            case PERFORMANCE -> PerformancePage.card(x1, y1, x2, y2, t, lift);
            case GENERAL -> SettingsPage.card(x1, y1, x2, y2, t, lift);
            case NEWS -> NewsPage.card(x1, y1, x2, y2, t, lift);
            case PHONE -> PhoneCard.draw("", x1, y1, x2, y2, t, lift);
            case PACKS -> packs(cx, cy, h, lift, t);
            case MIXER -> crystals(cx, cy, w, h, t);
            case COSMETICS -> cosmetics(cx, cy, h, lift);
            case CAPE -> capes(cx, y1, w, h, lift, t);
            case NAMETAGS -> names(cx, cy, w, h, t);
            case MOVES -> moves(x1, y1, x2, y2, t);
            case LOOKS -> sky(x1, y1, x2, y2, t);
            case ITEM_MODEL -> size(cx, cy, h, t);
            case PARTICLES -> fire(cx, y2, w, h, t);
            case CROSSHAIR -> {
                Scene.draw(x1, y1, x2, y2, R, 1, true);
                // under the mouse it goes through all shapes, each one with a little pop
                boolean all = lift > 0.5f;
                float beat = t * 1.2f;
                Gfx.zoom((1.6f + 0.3f * lift) * (all ? 1.25f - 0.25f * Anim.out(beat % 1 * 3) : 1), cx, cy);
                Crosshair.draw(cx, cy, all ? (int) beat % Crosshair.PAINTED : FroschConfig.get().crosshairStyle, 1.5f + 1.5f * (float) Math.sin(t * 3));
            }
            case COMPASS -> {
                Scene.draw(x1, y1, x2, y2, R, 1, false);
                show(Hud.COMPASS, cx, cy, w * 0.92f, h * 0.7f, 1.3f);
            }
            case HUD -> {
                Scene.draw(x1, y1, x2, y2, R, 1, true);
                show(Hud.INFO, x1 + w * 0.3f, cy, w * 0.55f, h * 0.84f, 1.2f);
            }
            case HITS -> {
                Scene.draw(x1, y1, x2, y2, R, 1, true);
                hits(cx, cy, t * 1.5f);
            }
            case KEYSTROKES -> keys(cx, cy, h, t);
            case KITS -> kit(cx, cy, w, h, t);
            case OUTLINE -> {
                Scene.draw(x1, y1, x2, y2, R, 1, true);
                OutlinePage.cube(cx, cy, h * (0.8f + 0.08f * lift));
            }
            case ZOOM -> {
                float k = 0.5f - 0.5f * (float) Math.cos(t * 1.1f);
                Scene.draw(x1, y1, x2, y2, R, 1 + 2.6f * k * k, false);
            }
            case SOUNDS -> bars(cx, cy, w, h, t);
            case MESSAGES -> bubbles(x1, y1, w, h, t);
            case EMOTES -> {
                for (int i = 0; i < EMOJIS.length; i++) {
                    float a = i - (EMOJIS.length - 1) / 2f;
                    Gfx.emoji(EMOJIS[i], cx + a * Math.min(24, w / 8), cy + (float) Math.sin(t * 2.4f + i * 0.9f) * h * 0.1f, 16, EMOJI_COLORS[i]);
                }
            }
            case SCAM -> votes(cx, cy, w, h, t);
            case COLORS -> {
                String s = "Frosch";
                float size = Math.min(26, h * 0.42f), x = cx - Gfx.measure(true, size, s) / 2;
                Gfx.glide(true);
                for (int i = 0; i < s.length(); i++) {
                    String k = s.substring(i, i + 1);
                    Gfx.text(true, size, k, x, cy - size / 2 + 1.6f * (float) Math.sin(t * 3 - i * 0.7f), 0xFF000000 | Gfx.hsv(t * 0.09f + i * 0.07f, 0.55f, 1));
                    x += Gfx.measure(true, size, k);
                }
                Gfx.glide(false);
            }
            case CHAT -> chat(x1, y1, w, h, t);
            case CALC -> calculator(cx, cy, w, h, t);
            case PLACES -> places(x1, y1, w, h, t);
            case TODOS -> todos(x1, cx, cy, w, h, t);
            case TOOLTIPS -> shulker(cx, cy, h, t);
            case MAPART -> pixels(cx, cy, h, t);
        }
        Gfx.pop();
        Gfx.unclip();
    }

    /** Where the mouse is, seen from the middle: -0.5 to 0.5 and the other way around. It follows slowly and stays inside of the box. */
    private static float away(String id, float mouse, float from, float to) {
        return Anim.to(id, 0.5f - Anim.clamp((mouse - from) / (to - from)), 14);
    }

    /** 0 to 1 with a little swing, starting at a moment of a loop. */
    private static float pop(float t, float loop, float at) {
        float now = t % loop, out = Anim.clamp((loop - 0.25f - now) / 0.25f);
        return Math.max(0, Anim.back((now - at) / 0.35f)) * out;
    }

    /** Hit after hit: the fourth one is critical and the last one is the kill. */
    private static void hits(float cx, float cy, float beat) {
        int n = (int) beat % 6, kind = n == 5 ? Hits.KILL : n == 3 ? Hits.CRIT : Hits.HIT;
        Gfx.zoom(1.9f, cx, cy);
        Gfx.fill(cx - 3.5f, cy - 0.4f, cx + 3.5f, cy + 0.4f, 0xE0FFFFFF);
        Gfx.fill(cx - 0.4f, cy - 3.5f, cx + 0.4f, cy + 3.5f, 0xE0FFFFFF);
        HitMark.draw(cx, cy, kind, beat % 1 / 1.5f);
        float pop = Anim.back(Math.min(1, beat % 1 * 4));
        Gfx.zoom(0.7f + 0.3f * pop, cx + 17, cy);
        Gfx.text(true, 11, n + 2 + "×", cx + 14.5f, cy - 6, 0x90000000);
        Gfx.text(true, 11, n + 2 + "×", cx + 14, cy - 6.5f, kind == Hits.KILL ? Gfx.RED : kind == Hits.CRIT ? Gfx.GOLD : 0xFFFFFFFF);
    }

    private static void show(HudPart part, float cx, float cy, float maxW, float maxH, float max) {
        float w = part.width(true), h = part.height(true), k = Math.min(max, Math.min(maxW / w, maxH / h));
        part.showAt(cx - w * k / 2, cy - h * k / 2, k, true);
    }

    private static void item(ItemStack stack, float cx, float cy, float size) {
        if (size > 0.5f) Gfx.item(stack, cx - size / 2, cy - size / 2, size);
    }

    // ---------- looks ----------

    private static void packs(float cx, float cy, float h, float lift, float t) {
        float s = h * 0.56f, pivot = cy + h * 1.5f;
        // a fan of cards, the one in the middle on top
        for (int i : new int[]{0, 4, 1, 3, 2}) {
            Gfx.push();
            Gfx.turn((i - 2) * (12 + 4 * lift) + (float) Math.sin(t * 1.2f + i) * 0.8f, cx, pivot);
            Gfx.shadow(cx - s / 2, cy - s / 2 + 2, cx + s / 2, cy + s / 2, 6, 5, 0x70000000);
            Gfx.round(cx - s / 2, cy - s / 2, cx + s / 2, cy + s / 2, 6, 6, 0xFF2C3A35, 0xFF1B2622);
            Gfx.outline(cx - s / 2, cy - s / 2, cx + s / 2, cy + s / 2, 6, Gfx.STROKE);
            item(PACKS[i], cx, cy, s * 0.7f);
            Gfx.pop();
        }
    }

    /** Crystals in different styles move past one after the other. */
    private static void crystals(float cx, float cy, float w, float h, float t) {
        Category cat = TextureMixer.CATEGORIES.getFirst();
        for (Category c : TextureMixer.CATEGORIES) if (c.id().equals("end_crystal")) cat = c;
        List<Style> all = TextureMixer.styles(cat);
        int n = Math.min(8, all.size()), at = (int) (t / 1.6f);
        float move = Anim.inOut(Math.max(0, t / 1.6f % 1 * 2 - 1)), gap = w * 0.27f;
        for (int j = -2; j <= 3; j++) {
            float d = j - move, k = 1 - 0.38f * Math.min(1, Math.abs(d)), x = cx + d * gap;
            if (Math.abs(d) * gap > w / 2 + h * 0.4f) continue;
            Gfx.push();
            Gfx.move(x, cy);
            Preview3D.draw(cat, all.get(Math.floorMod(at + j, n)).id(), 0, 0, h * 0.86f * k);
            Gfx.pop();
        }
    }

    private static void capes(float cx, float top, float w, float h, float lift, float t) {
        int n = w > 150 ? 4 : 3;
        float gap = (w - 12) / n, pw = Math.min(h * 0.82f * Cape.W / Cape.H, gap - 6), ph = pw * Cape.H / Cape.W;
        gap = Math.min(gap, pw + 14);
        Gfx.pill(cx - gap * n / 2, top + 4, cx + gap * n / 2, top + 5.4f, 0x50FFFFFF);
        for (int i = 0; i < n; i++) {
            float x = cx + (i - (n - 1) / 2f) * gap, y = top + 5;
            Identifier tex = Cape.texture(Cape.NEW.get(i).id(), lift > 0.5f);
            float seen = Anim.to(Anim.id("capeCard", i), tex == null ? 0 : 1, 12);
            if (tex == null) continue;
            float old = Gfx.fade(seen);
            Gfx.push();
            Gfx.turn((3 + 3 * lift) * (float) Math.sin(t * 1.8f - i * 0.6f), x, y);
            Gfx.shadow(x - pw / 2, y + 1, x + pw / 2, y + ph, 1, 4, 0x70000000);
            Gfx.image(tex, x - pw / 2, y, pw, ph, 8, 8, Cape.W, Cape.H, 512, 256, 0xFFFFFFFF);
            Gfx.pop();
            Gfx.unfade(old);
        }
    }

    private static final String[][] NAMES = {{"Tadpole", "crystal.4.e3c8ff.c98bff.crystal..2"}, {"", "gold.0.4a2a00.4a2a00.crown..0"}, {"Lily", "hearts.0.ffffff.ffc2cd.heart..2"}};

    /** Three names with their signs, the own one in the middle. */
    /** One dances, one hops like a frog and one is happy about it. */
    private static void moves(float x1, float y1, float x2, float y2, float t) {
        float w = x2 - x1, h = y2 - y1;
        Portrait.Box box = new Portrait.Box(x1, y1, x2, y2);
        for (int i = 0; i < DANCE.length; i++)
            DANCERS[i].draw(Emote.get(DANCE[i]), t + i * 0.7f, true, x1 + w * (0.2f + 0.3f * i), y2 - h * 0.08f, h * 0.62f, w, 180 + 22 * (1 - i), 0.06f, box);
    }

    private static void names(float cx, float cy, float w, float h, float t) {
        for (int i = 0; i < NAMES.length; i++) {
            String name = NAMES[i][0].isEmpty() ? Minecraft.getInstance().getUser().getName() : NAMES[i][0];
            float x = cx + (i - 1) * w * 0.19f, y = cy + (i - 1) * h * 0.3f + 1.6f * (float) Math.sin(t * 1.3f + i * 2);
            TagView.draw(Tag.read(NAMES[i][1]), name, x, y, w * 0.6f, i == 1 ? 1.5f : 1.1f, t);
        }
    }

    private static void sky(float x1, float y1, float x2, float y2, float t) {
        float w = x2 - x1, h = y2 - y1, hue = 0.62f + t * 0.03f;
        Gfx.round(x1, y1, x2, y2, R, R, 0xFF000000 | Gfx.hsv(hue, 0.55f, 0.42f), 0xFF000000 | Gfx.hsv(hue + 0.17f, 0.5f, 0.95f));
        for (int i = 0; i < 5; i++) {
            float x = x1 - 30 + (i * 61 + t * (5 + i * 1.5f)) % (w + 60), y = y1 + h * (0.2f + 0.16f * i);
            Gfx.pill(x - 16, y, x + 16, y + 5, 0x38FFFFFF);
            Gfx.pill(x - 8, y - 4, x + 12, y + 3, 0x38FFFFFF);
        }
        float cx = (x1 + x2) / 2, cy = (y1 + y2) / 2;
        for (int i = 0; i < 16; i++) {
            float life = (t * 0.45f + i * 0.137f) % 1, dir = i * 2.39996f, far = h * (0.3f + 0.9f * life);
            float s = 3.2f * Math.min(1 - life, life * 8);
            float x = cx + (float) Math.cos(dir) * far * 1.4f, y = cy + (float) Math.sin(dir) * far * 0.6f + life * life * h * 0.35f;
            Gfx.fill(x - s / 2, y - s / 2, x + s / 2, y + s / 2, Gfx.alpha(0xFF000000 | Gfx.hsv(hue + 0.45f + i * 0.03f, 0.6f, 1), 1 - life * 0.6f));
        }
        item(Module.LOOKS.stack(), cx, cy + (float) Math.sin(t * 2) * 1.5f, h * 0.6f);
    }

    private static void size(float cx, float cy, float h, float t) {
        float k = 0.5f + 0.5f * (float) Math.sin(t * 1.6f), s = h * (0.42f + 0.38f * k), r = s / 2 + 3, l = 5;
        item(Module.ITEM_MODEL.stack(), cx, cy, s);
        for (int i = 0; i < 4; i++) {
            float sx = i % 2 == 0 ? -1 : 1, sy = i < 2 ? -1 : 1, x = cx + sx * r, y = cy + sy * r;
            Gfx.line(x, y, x - sx * l, y, 1, Gfx.ACCENT);
            Gfx.line(x, y, x, y - sy * l, 1, Gfx.ACCENT);
        }
        Gfx.small(Math.round(60 + 90 * k) + " %", cx + h * 0.40f + 9, cy - 3, Gfx.MUTED);
    }

    private static void fire(float cx, float bottom, float w, float h, float t) {
        Random rnd = new Random(3);
        Gfx.glow(cx, bottom, w * 0.45f, h * 0.7f, 0x55FF7A2E);
        for (int i = 0; i < 54; i++) {
            float at = rnd.nextFloat(), speed = 0.35f + 0.4f * rnd.nextFloat(), life = (t * speed + at) % 1, side = rnd.nextFloat() - 0.5f;
            float s = (1 - life) * h * 0.13f + 0.6f, x = cx + side * w * 0.55f * (1 - 0.5f * life) + (float) Math.sin(t * 2 + i) * 3 * life;
            float y = bottom - life * h * (1.15f - Math.abs(side) * 1.4f);
            int color = life < 0.35f ? Gfx.lerpColor(0xFFFFF0A8, 0xFFFFB03B, life / 0.35f) : Gfx.lerpColor(0xFFFFB03B, 0xFFE0401F, (life - 0.35f) / 0.65f);
            Gfx.fill(x - s / 2, y - s / 2, x + s / 2, y + s / 2, Gfx.alpha(color, Math.min(1 - life * 0.7f, Math.min(life * 7, (1 - life) * 4))));
        }
    }

    // ---------- pvp ----------

    private static void keys(float cx, float cy, float h, float t) {
        float k = Math.min(22, (h - 12) / 2), step = k + 3;
        int beat = (int) (t * 2.6f);
        boolean[] down = {beat % 7 != 5, beat % 5 == 1, beat % 9 == 4, beat % 5 == 3, beat % 2 == 0, beat % 6 == 2};
        float x = cx - 3 * step + 1.5f, y = cy - step + 1.5f;
        key("W", x + step, y, k, k, down[0]);
        key("A", x, y + step, k, k, down[1]);
        key("S", x + step, y + step, k, k, down[2]);
        key("D", x + 2 * step, y + step, k, k, down[3]);
        key("LMB", x + 3 * step + 6, y, k * 1.5f, 2 * k + 3, down[4]);
        key("RMB", x + 3 * step + 9 + k * 1.5f, y, k * 1.5f, 2 * k + 3, down[5]);
    }

    private static void key(String label, float x, float y, float w, float h, boolean down) {
        float a = Anim.to(Anim.id("previewKey" + label), down ? 1 : 0, down ? 40 : 12);
        Gfx.push();
        Gfx.zoom(1 - 0.08f * a, x + w / 2, y + h / 2);
        if (a > 0.02f) Gfx.shadow(x, y, x + w, y + h, 5, 6, Gfx.alpha(Gfx.ACCENT, 0.4f * a));
        Gfx.round(x, y, x + w, y + h, 5, Gfx.lerpColor(0x24FFFFFF, Gfx.ACCENT, a));
        Gfx.outline(x, y, x + w, y + h, 5, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, a));
        float size = label.length() > 1 ? 6.5f : 8;
        Gfx.centered(true, size, label, x + w / 2, y + (h - size) / 2, Gfx.lerpColor(Gfx.TEXT, Gfx.ON_ACCENT, a));
        Gfx.pop();
    }

    private static void slot(float cx, float cy, float s, int color) {
        Gfx.round(cx - s / 2, cy - s / 2, cx + s / 2, cy + s / 2, 4, color);
    }

    private static void kit(float cx, float cy, float w, float h, float t) {
        int n = KIT.length;
        float s = Math.min(h * 0.6f, (w - 20) / n - 4);
        for (int i = 0; i < n; i++) {
            float x = cx + (i - (n - 1) / 2f) * (s + 4), p = pop(t, 5, 0.3f + i * 0.35f);
            // one thing is missing at the end
            boolean missing = i == 3;
            slot(x, cy, s, 0x20FFFFFF);
            if (p > 0.02f && missing) Gfx.outline(x - s / 2, cy - s / 2, x + s / 2, cy + s / 2, 4, 1, Gfx.alpha(RED, Anim.clamp(p)));
            item(KIT[i], x, cy, s * 0.72f);
            if (missing) slot(x, cy, s, 0xA0101A17);
            if (p <= 0.02f) continue;
            Gfx.circle(x + s / 2 - 2, cy + s / 2 - 2, 5 * p, missing ? RED : Gfx.ACCENT);
            (missing ? Icon.CLOSE : Icon.CHECK).draw(x + s / 2 - 2, cy + s / 2 - 2, 7 * p, 0xFF08140D);
        }
    }

    private static void bars(float cx, float cy, float w, float h, float t) {
        int n = 21;
        float gap = Math.min(7, w * 0.8f / n);
        for (int i = 0; i < n; i++) {
            float d = Math.abs(i - (n - 1) / 2f) / n, v = Math.abs((float) (Math.sin(t * 3 + i * 0.8f) * Math.sin(t * 1.7f + i * 1.9f)));
            float len = h * (0.08f + 0.34f * v * (1.15f - 1.4f * d)), x = cx + (i - (n - 1) / 2f) * gap;
            Gfx.round(x - gap * 0.3f, cy - len, x + gap * 0.3f, cy + len, gap * 0.3f, gap * 0.3f, Gfx.lerpColor(Gfx.ACCENT, 0xFFFFFFFF, 0.35f), Gfx.alpha(Gfx.ACCENT, 0.55f));
        }
    }

    // ---------- chat ----------

    private static void line(float x, float y, float w, int color) {
        Gfx.pill(x, y, x + w, y + 3.4f, color);
    }

    private static void bubbles(float x1, float y1, float w, float h, float t) {
        float bh = Math.min(24, (h - 14) / 2), a = pop(t, 5, 0.2f), b = pop(t, 5, 1.1f), pad = Math.max(8, w * 0.09f), y2 = y1 + h / 2 + 3;
        float bw = w * 0.52f, x = x1 + pad, top = y1 + h / 2 - bh - 3;
        if (a > 0.02f) {
            Gfx.push();
            Gfx.zoom(a, x, top + bh);
            Gfx.round(x, top, x + bw, top + bh, 7, 0x2EFFFFFF);
            line(x + 7, top + bh * 0.3f - 1, bw * 0.7f, 0x90FFFFFF);
            line(x + 7, top + bh * 0.68f - 1.5f, bw * 0.45f, 0x60FFFFFF);
            Gfx.pop();
        }
        if (b <= 0.02f) return;
        float right = x1 + w - pad, left = right - bw * 0.72f;
        Gfx.push();
        Gfx.zoom(b, right, y2);
        Gfx.round(left, y2, right, y2 + bh, 7, Gfx.ACCENT);
        // somebody is typing
        for (int i = 0; i < 3; i++) Gfx.circle((left + right) / 2 + (i - 1) * 8, y2 + bh / 2 - 2 * Math.max(0, (float) Math.sin(t * 6 - i * 0.8f)), 2, Gfx.ON_ACCENT);
        Gfx.pop();
    }

    private static void votes(float cx, float cy, float w, float h, float t) {
        float good = 0.5f + 0.34f * (float) Math.sin(t * 0.9f), r = h * 0.3f;
        Gfx.arc(cx, cy, r, 4, 0, 360 * good, Gfx.ACCENT);
        Gfx.arc(cx, cy, r, 4, 360 * good, 360, RED);
        Icon.SHIELD.draw(cx, cy, r * 1.05f, Gfx.lerpColor(RED, Gfx.ACCENT, Anim.clamp((good - 0.5f) * 10 + 0.5f)));
        float side = Math.min(w * 0.28f, 44), up = Math.max(0, (float) Math.cos(t * 0.9f)), down = Math.max(0, -(float) Math.cos(t * 0.9f));
        Gfx.glide(true);
        Icon.THUMB_UP.draw(cx - side, cy - 3 * up, 15 + 4 * up, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, up));
        Icon.THUMB_DOWN.draw(cx + side, cy + 3 * down, 15 + 4 * down, Gfx.lerpColor(Gfx.DIM, RED, down));
        Gfx.glide(false);
    }

    private static void chat(float x1, float y1, float w, float h, float t) {
        float row = 9, roll = t * 5 % row;
        int first = (int) (t * 5 / row);
        for (int i = 0; i * row < h + row; i++) {
            Random rnd = new Random((first + i) * 77L);
            float y = y1 + 3 + i * row - roll, a = Anim.clamp((y - y1) / 10) * Anim.clamp((y1 + h - y) / 14), name = 16 + rnd.nextInt(14), len = w * (0.2f + 0.4f * rnd.nextFloat());
            boolean mark = Math.floorMod(first + i, 5) == 2;
            if (mark) Gfx.round(x1 + 8, y - 2.4f, x1 + w - 8, y + 5.8f, 3, Gfx.alpha(Gfx.ACCENT, 0.24f * a));
            line(x1 + 12, y, name, Gfx.alpha(mark ? Gfx.ACCENT : 0xFF000000 | Gfx.hsv(rnd.nextFloat(), 0.4f, 0.9f), 0.85f * a));
            line(x1 + 16 + name, y, len, Gfx.alpha(0x8CFFFFFF, a));
        }
    }

    // ---------- tools ----------

    private static void calculator(float cx, float cy, float w, float h, float t) {
        String sum = "1.5m × 64";
        float now = t % 5, half = Math.min(62, w * 0.38f), key = Math.min(13, (h - 34) / 2);
        int typed = Math.min(sum.length(), (int) (now * 5));
        boolean two = key >= 7;
        float top = two ? cy - (28 + 2 * key) / 2 : cy - 11;
        Gfx.round(cx - half, top, cx + half, top + 22, 5, Gfx.WELL);
        Gfx.outline(cx - half, top, cx + half, top + 22, 5, Gfx.STROKE_SOFT);
        // the end of the loop fades out
        Gfx.small(sum.substring(0, typed), cx - half + 7, top + 3, Gfx.alpha(Gfx.MUTED, Anim.clamp((4.95f - now) * 5)));
        if (typed < sum.length() && t % 0.6f < 0.4f) Gfx.fill(cx - half + 8 + Gfx.smallWidth(sum.substring(0, typed)), top + 3, cx - half + 8.8f + Gfx.smallWidth(sum.substring(0, typed)), top + 9, Gfx.ACCENT);
        float p = pop(t, 5, 2.1f);
        if (p > 0.02f) {
            Gfx.push();
            Gfx.zoom(p, cx + half - 7, top + 15);
            Gfx.bold("96m", cx + half - 7 - Gfx.widthBold("96m"), top + 11, Gfx.ACCENT);
            Gfx.pop();
        }
        if (!two) return;
        int cols = 7;
        float kw = (2 * half - 3 * (cols - 1)) / cols;
        for (int i = 0; i < cols * 2; i++) {
            float x = cx - half + i % cols * (kw + 3), y = top + 26 + i / cols * (key + 3);
            boolean down = now < 2 && (int) (now * 5) * 5 % (cols * 2) == i, equals = i == cols * 2 - 1;
            float a = Anim.to(Anim.id("previewCalc", i), down || equals && now > 1.9f && now < 2.2f ? 1 : 0, 16);
            Gfx.round(x, y + a, x + kw, y + key + a, 3, Gfx.lerpColor(equals ? Gfx.alpha(Gfx.ACCENT, 0.6f) : 0x26FFFFFF, Gfx.ACCENT, a));
        }
    }

    private static void places(float x1, float y1, float w, float h, float t) {
        int[] colors = {Gfx.ACCENT, 0xFF7FD0FF, Gfx.GOLD};
        float[][] at = {{0.2f, 0.66f}, {0.5f, 0.42f}, {0.8f, 0.7f}};
        for (int i = 0; i < 3; i++) Gfx.ellipseLine(x1 + w * 0.62f, y1 + h * 0.62f, w * (0.18f + 0.17f * i), h * (0.24f + 0.22f * i), 0.7f, 0x1AFFFFFF);
        // the way leads from place to place and starts again after a short break
        float walk = t * 0.7f % 2.8f;
        int way = Gfx.lerpColor(0x40FFFFFF, Gfx.ACCENT, Anim.clamp((2.7f - walk) * 3));
        for (int i = 0; i < 24; i++) {
            float f = i / 12f;
            int k = Math.min(1, (int) f);
            float x = x1 + w * (at[k][0] + (at[k + 1][0] - at[k][0]) * (f - k)), y = y1 + h * (at[k][1] + (at[k + 1][1] - at[k][1]) * (f - k));
            Gfx.circle(x, y, 1, f <= walk ? way : 0x40FFFFFF);
        }
        Gfx.glide(true);
        for (int i = 0; i < 3; i++) {
            float d = Math.abs(walk - i), near = Math.max(0, 1 - Math.min(d, 2.8f - d) * 3), x = x1 + w * at[i][0], y = y1 + h * at[i][1];
            Gfx.ellipse(x, y, 5, 1.8f, 0x60000000);
            Icon.PLACE.draw(x, y - 8 - 5 * near, 17 + 3 * near, colors[i]);
        }
        Gfx.glide(false);
    }

    private static void todos(float x1, float cx, float cy, float w, float h, float t) {
        float row = Math.min(16, h / 3.4f), x = x1 + w * 0.13f, r = Math.min(h * 0.32f, 24), rx = x1 + w * 0.77f;
        for (int i = 0; i < 3; i++) {
            float y = cy + (i - 1) * row, p = i == 2 ? 0 : pop(t, 6, 0.6f + i * 1.3f), len = w * (0.34f - 0.06f * i);
            Gfx.outline(x, y - 4, x + 8, y + 4, 2.5f, 0.9f, Gfx.lerpColor(0x70FFFFFF, Gfx.ACCENT, Anim.clamp(p)));
            if (p > 0.02f) Icon.CHECK.draw(x + 4, y, 8 * p, Gfx.ACCENT);
            line(x + 13, y - 1.7f, len, Gfx.lerpColor(0x90FFFFFF, 0x40FFFFFF, Anim.clamp(p)));
            if (p > 0.02f) Gfx.fill(x + 13, y - 0.4f, x + 13 + len * Anim.clamp(p), y + 0.4f, Gfx.ACCENT);
        }
        float at = t % 6 / 6, left = at < 0.93f ? 1 - at / 0.93f : Anim.inOut((at - 0.93f) / 0.07f);
        Gfx.arc(rx, cy, r, 3, 0, 360, 0x22FFFFFF);
        Gfx.arc(rx, cy, r, 3, 0, 360 * left, Gfx.ACCENT);
        String s = "0:" + String.format("%02d", (int) Math.ceil(left * 30));
        Gfx.boldCentered(s, rx, cy - 4, Gfx.TEXT);
    }

    private static void shulker(float cx, float cy, float h, float t) {
        float s = Math.min(24, (h - 12) / 2), x = cx - 2 * s, y = cy - s;
        Gfx.round(x - 4, y - 4, x + 4 * s + 4, y + 2 * s + 4, 6, 6, 0xFF6B4672, 0xFF4A2F52);
        for (int i = 0; i < 8; i++) {
            float px = x + (i % 4 + 0.5f) * s, py = y + (i / 4 + 0.5f) * s;
            slot(px, py, s - 2, 0x50000000);
            item(BOX[i], px, py, s * 0.72f * Math.min(1.2f, pop(t, 5, 0.15f + i * 0.14f)));
        }
    }

    /** The buddy, or the frog, builds itself out of single pieces. */
    private static void pixels(float cx, float cy, float h, float t) {
        float px = Math.min(6, h * 0.84f / 10), x = cx - 6 * px, y = cy - 5 * px, now = t % 6;
        if (Pal.buddy()) {
            BUILT.build(cx, cy + 5 * px, 9 * px / Math.max(8, BUILT.top()), now);
            return;
        }
        Random rnd = new Random(9);
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 12; c++) {
                float start = rnd.nextFloat() * 2.2f, dx = (rnd.nextFloat() - 0.5f) * 160, dy = -40 - rnd.nextFloat() * 40;
                int color = Frog.pixel(c, r);
                Gfx.fill(x + c * px, y + r * px, x + (c + 1) * px - 0.5f, y + (r + 1) * px - 0.5f, 0x0CFFFFFF);
                float a = Anim.out((now - start) / 0.7f) * Anim.clamp((5.8f - now) / 0.3f);
                if (color == 0 || a <= 0.01f) continue;
                float ox = dx * (1 - a), oy = dy * (1 - a);
                Gfx.fill(x + c * px + ox, y + r * px + oy, x + (c + 1) * px - 0.4f + ox, y + (r + 1) * px - 0.4f + oy, Gfx.alpha(color, a));
            }
        }
    }
}
