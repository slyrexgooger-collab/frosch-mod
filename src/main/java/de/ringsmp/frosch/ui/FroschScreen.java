package de.ringsmp.frosch.ui;

import de.ringsmp.frosch.Calc;
import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.Giveaway;
import de.ringsmp.frosch.feature.ChatFeatures;
import de.ringsmp.frosch.feature.ColorCodes;
import de.ringsmp.frosch.feature.Crosshair;
import de.ringsmp.frosch.feature.Emotes;
import de.ringsmp.frosch.feature.Kits;
import de.ringsmp.frosch.feature.Looks;
import de.ringsmp.frosch.feature.MapArt;
import de.ringsmp.frosch.feature.Money;
import de.ringsmp.frosch.feature.PackBrowser;
import de.ringsmp.frosch.feature.Sounds;
import de.ringsmp.frosch.feature.TextureMixer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** The Frosch menu in glass style (Right Shift). */
public class FroschScreen extends Screen {

    // =====================================================================
    // Modules & categories
    // =====================================================================

    private enum Cat {
        CHAT("Chat", Items.WRITABLE_BOOK),
        PVP("PvP & Looks", Items.END_CRYSTAL),
        EXTRAS("Extras", Items.CLOCK);

        final String title;
        final Item icon;

        Cat(String title, Item icon) {
            this.title = title;
            this.icon = icon;
        }
    }

    private enum Module {
        GIVEAWAY("Giveaway", "10m daily · Frosch Mod players only", null, Items.GOLD_INGOT),
        CHAT("Chat", "Second window, ad filter, mentions", Cat.CHAT, Items.PAPER),
        MESSAGES("Messages", "Private messages as their own chat", Cat.CHAT, Items.WRITABLE_BOOK),
        COLORS("Color codes", "Gradients for names and chat", Cat.CHAT, Items.NAME_TAG),
        EMOTES("Emotes", "Type :heart: and get ❤", Cat.CHAT, Items.POPPY),
        TPA("TPA guard", "Warns about requests from strangers", Cat.CHAT, Items.ENDER_PEARL),
        TEXTURES("Textures", "Mixer and online pack browser", Cat.PVP, Items.END_CRYSTAL),
        LOOKS("Hit color & sky", "Hit color, totem colors, sky color", Cat.PVP, Items.TOTEM_OF_UNDYING),
        CROSSHAIR("Crosshair", "Shape, color and size", Cat.PVP, Items.SPYGLASS),
        PARTICLES("Particles & effects", "Particles, fire, totem animation", Cat.PVP, Items.BLAZE_POWDER),
        SOUNDS("Sound muffler", "Make loud sounds quieter", Cat.PVP, Items.NOTE_BLOCK),
        KITS("Fight kits", "See what is missing from your kit", Cat.PVP, Items.CHEST),
        HUD("HUD & warnings", "Info panel, armor, totem counter", Cat.EXTRAS, Items.CLOCK),
        MONEY("Money tracker", "Earned and spent from chat", Cat.EXTRAS, Items.EMERALD),
        MAPART("Map art", "Image to block list for map art", Cat.EXTRAS, Items.FILLED_MAP),
        CALC("Calculator", "Calculate with k, m and b", Cat.EXTRAS, Items.GOLD_NUGGET),
        TODOS("To-dos", "Your tasks with check marks", Cat.EXTRAS, Items.BOOK),
        RULES("Rules", "The RingSmp server rules", Cat.EXTRAS, Items.OAK_SIGN);

        final String title;
        final String sub;
        final Cat cat;
        final Item icon;

        Module(String title, String sub, Cat cat, Item icon) {
            this.title = title;
            this.sub = sub;
            this.cat = cat;
            this.icon = icon;
        }

        Boolean enabled() {
            FroschConfig c = FroschConfig.get();
            return switch (this) {
                case CROSSHAIR -> c.crosshairCustom;
                case TPA -> c.tpaGuard;
                case HUD -> c.hudEnabled;
                case TEXTURES -> !c.textureMix.isEmpty();
                case CHAT -> c.secondChat || c.adBlock || c.mentions;
                case LOOKS -> c.hitColorEnabled || c.totemColors > 0 || c.skyEnabled;
                case MONEY -> c.moneyTracker;
                case EMOTES -> c.emotes;
                case KITS -> c.kits.containsKey(c.activeKit);
                default -> null;
            };
        }
    }

    private static final String[] RULES = {
            "No hacks or cheat clients", "No movement mods", "No inventory mods",
            "No health displays", "No radar", "No freecam", "No auto placing",
            "No harmful macros or scripts", "No bug abuse", "No dupe methods",
            "No real money trading", "No rewards for invites", "No cross server trading",
            "No searching or using the seed",
    };
    private static final String[] WORD_LISTS = {"Ad filter", "Mentions", "Frosch Chat"};

    // state kept while the game runs
    private static Module page = null;
    private static String calcText = "";
    private static final List<String> calcHistory = new ArrayList<>();
    private static int chatList = 0;
    private static String selectedConv = null;
    private static String colorText = "Frosch";
    private static String searchText = "";
    private static int texCat = 0;
    private static int styleFilter = 0;
    private static boolean texScanned = false;
    private static boolean texOnline = false;
    private static String onlineQuery = "";
    private static boolean onlineSearched = false;
    private static int mapBlock = 0;
    private static boolean mapDither = true;
    private static String mapFile = "";

    private record Hit(int x1, int y1, int x2, int y2, Runnable action) {
        boolean contains(double x, double y) {
            return x >= x1 && x < x2 && y >= y1 && y < y2;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    private final List<EditBox> boxes = new ArrayList<>();
    private int left, top, winW, winH;
    private int cx1, cy1, cx2, cy2;
    private int clipY1 = -1, clipY2 = -1;
    private int contentScroll, contentMax;
    private int listScroll, listMax, gridScroll, gridMax;
    private double clickX;
    private boolean firstFrame = true;

    private EditBox input, input2, hexFrom, hexTo, search;
    private String calcResult = "";
    private boolean calcError;

    public FroschScreen() {
        super(Component.literal("Frosch Mod"));
    }

    // =====================================================================
    // Setup
    // =====================================================================

    @Override
    protected void init() {
        winW = Math.min(780, width - 16);
        winH = Math.min(440, height - 16);
        left = (width - winW) / 2;
        top = (height - winH) / 2;
        cx1 = left + 12;
        cx2 = left + winW - 12;
        cy1 = top + 36;
        cy2 = top + winH - 26;
        boxes.clear();
        input = input2 = hexFrom = hexTo = search = null;
        contentScroll = 0;
        listScroll = 0;
        gridScroll = 0;

        FroschConfig c = FroschConfig.get();
        if (page == null) {
            search = box("Search …", 40, s -> {
                searchText = s;
                contentScroll = 0;
            });
            search.setValue(searchText);
            setInitialFocus(search);
            return;
        }
        switch (page) {
            case CALC -> {
                input = box("e.g. 10m / 64 or 3.5k*12", 120, this::updateCalc);
                input.setValue(calcText);
                updateCalc(calcText);
            }
            case TODOS -> input = box("New task …", 120, s -> { });
            case CHAT -> input = box("Add a word …", 60, s -> { });
            case TPA -> input = box("Player name …", 16, s -> { });
            case MESSAGES -> input = box("Write a reply, Enter = send", 200, s -> { });
            case KITS -> input = box("Kit name, e.g. Crystal", 24, s -> { });
            case EMOTES -> {
                input = box("name", 20, s -> { });
                input2 = box("symbol or text", 40, s -> { });
            }
            case COLORS -> {
                input = box("Text …", 100, s -> colorText = s);
                input.setValue(colorText);
                hexFrom = box("RRGGBB", 7, s -> {
                    c.colorFrom = s;
                    FroschConfig.save();
                });
                hexFrom.setValue(c.colorFrom);
                hexTo = box("RRGGBB", 7, s -> {
                    c.colorTo = s;
                    FroschConfig.save();
                });
                hexTo.setValue(c.colorTo);
            }
            case TEXTURES -> {
                if (!texScanned && !TextureMixer.scanning()) {
                    texScanned = true;
                    TextureMixer.scanAsync();
                }
                input = box("Search packs on Modrinth …", 60, s -> onlineQuery = s);
                input.setValue(onlineQuery);
            }
            default -> {
            }
        }
        if (input != null && page != Module.TEXTURES) setInitialFocus(input);
    }

    private EditBox box(String hint, int maxLen, Consumer<String> responder) {
        EditBox b = new EditBox(font, 0, -100, 100, 10, Component.literal(hint));
        b.setMaxLength(maxLen);
        b.setBordered(false);
        b.setTextColor(Gfx.TEXT);
        b.setHint(Component.literal(hint).withColor(Gfx.DIM));
        b.setResponder(responder);
        b.visible = false;
        addWidget(b);
        boxes.add(b);
        return b;
    }

    private void field(GuiGraphics g, EditBox b, int x, int y, int w) {
        if (b == null) return;
        boolean visible = clipY1 < 0 || (y >= clipY1 && y + 18 <= clipY2);
        b.visible = visible;
        b.setX(x + 7);
        b.setY(y + 5);
        b.setWidth(w - 14);
        b.setHeight(10);
        if (!visible) return;
        Gfx.round(g, x, y, x + w, y + 18, 6, 0x60000000);
        Gfx.outline(g, x, y, x + w, y + 18, 6, b.isFocused() ? Gfx.alpha(Gfx.ACCENT, 0.8f) : Gfx.STROKE);
    }

    private void open(Module m) {
        page = m;
        rebuildWidgets();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        // never lose a choice: apply texture changes when the menu closes
        TextureMixer.applyIfPending();
    }

    // =====================================================================
    // Rendering
    // =====================================================================

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        Gfx.beginFrame();
        hits.clear();
        clipY1 = clipY2 = -1;
        for (EditBox b : boxes) if (b != search) b.visible = false;
        if (firstFrame) {
            Gfx.anim("open", 0f);
            firstFrame = false;
        }
        float open = Gfx.anim("open", 1f);
        g.fill(0, 0, width, height, Gfx.alpha(0x50000000, open));
        g.pose().pushMatrix();
        g.pose().translate(0, (1 - open) * 10);

        Gfx.glass(g, left, top, left + winW, top + winH, 10, Gfx.GLASS, Gfx.STROKE);
        renderTopBar(g, mx, my);
        renderBottomBar(g, mx, my);

        if (page == Module.TEXTURES) {
            renderTextures(g, mx, my, delta);
        } else {
            g.enableScissor(cx1 - 2, cy1, cx2 + 2, cy2);
            clipY1 = cy1;
            clipY2 = cy2;
            int y0 = cy1 + 2 - contentScroll;
            int end = page == null ? renderStart(g, y0, mx, my) : renderModule(g, y0, mx, my);
            contentMax = Math.max(0, end - y0 + 6 - (cy2 - cy1));
            renderBoxes(g, mx, my, delta);
            g.disableScissor();
            clipY1 = clipY2 = -1;
            scrollbar(g, cx2 + 4, cy1, cy2, contentScroll, contentMax);
        }
        g.pose().popMatrix();
    }

    private void renderBoxes(GuiGraphics g, int mx, int my, float delta) {
        for (EditBox b : boxes) if (b.visible && b != search) b.render(g, mx, my, delta);
    }

    private void scrollbar(GuiGraphics g, int x, int y1, int y2, int scroll, int max) {
        if (max <= 0) return;
        int track = y2 - y1;
        int bar = Math.max(18, track * track / (track + max));
        int by = y1 + (track - bar) * scroll / max;
        Gfx.pill(g, x, by, x + 3, by + bar, 0x70FFFFFF);
    }

    // ---------- top and bottom bar ----------

    private void renderTopBar(GuiGraphics g, int mx, int my) {
        int y = top + 9;
        FroschTheme.frog(g, left + 12, top + 8, 2);
        Gfx.bold(g, "Frosch Mod", left + 42, y + 2, Gfx.TEXT);
        int x = left + 42 + Gfx.widthBold("Frosch Mod") + 8;
        String ver = "1.6.0";
        Gfx.pill(g, x, y, x + Gfx.width(ver) + 12, y + 13, Gfx.ACCENT);
        Gfx.text(g, ver, x + 6, y + 3, 0xFF06210F);
        x += Gfx.width(ver) + 18;
        String server = serverName();
        int sw = Gfx.width(server) + 20;
        Gfx.pill(g, x, y, x + sw, y + 13, 0x40FFFFFF);
        Gfx.circle(g, x + 7, y + 6, 2, Gfx.ACCENT);
        Gfx.text(g, server, x + 13, y + 3, Gfx.TEXT);
        x += sw + 10;

        if (page != null) {
            hoverText(g, "Home", x, y + 3, mx, my, () -> open(null));
            x += Gfx.width("Home") + 4;
            Gfx.text(g, "›", x, y + 3, Gfx.DIM);
            x += 8;
            if (page.cat != null) {
                Gfx.text(g, page.cat.title, x, y + 3, Gfx.MUTED);
                x += Gfx.width(page.cat.title) + 4;
                Gfx.text(g, "›", x, y + 3, Gfx.DIM);
                x += 8;
            }
            Gfx.bold(g, page.title, x, y + 3, Gfx.TEXT);
        }

        int rx = left + winW - 12;
        circleButton(g, rx - 15, y - 1, 15, "×", mx, my, this::onClose);
        rx -= 22;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next = Giveaway.nextDraw(now);
        String gw = next == null ? "Giveaway over" : "10m · " + Giveaway.countdown(now, next);
        int gww = Gfx.width(gw) + 16;
        boolean gHover = in(mx, my, rx - gww, y, rx, y + 15);
        Gfx.pill(g, rx - gww, y, rx, y + 15, gHover ? Gfx.alpha(Gfx.ACCENT, 0.9f) : Gfx.ACCENT_BG);
        Gfx.text(g, gw, rx - gww + 8, y + 4, gHover ? 0xFF06210F : Gfx.ACCENT);
        addHit(rx - gww, y, rx, y + 15, () -> open(Module.GIVEAWAY));
        rx -= gww + 8;

        if (search != null) {
            int w = Math.min(170, rx - x - 10);
            if (w > 60) {
                int sx = rx - w;
                Gfx.round(g, sx, y - 1, rx, y + 16, 8, 0x50000000);
                Gfx.outline(g, sx, y - 1, rx, y + 16, 8, search.isFocused() ? Gfx.alpha(Gfx.ACCENT, 0.7f) : Gfx.STROKE);
                Gfx.text(g, "⌕", sx + 6, y + 3, Gfx.DIM);
                search.visible = true;
                search.setX(sx + 16);
                search.setY(y + 3);
                search.setWidth(w - 22);
                search.render(g, mx, my, 0);
            } else {
                search.visible = false;
            }
        }
        g.fill(left + 10, top + 30, left + winW - 10, top + 31, Gfx.STROKE_SOFT);
    }

    private String serverName() {
        if (minecraft == null) return "Menu";
        if (minecraft.isSingleplayer()) return "Singleplayer";
        if (minecraft.getCurrentServer() != null) return minecraft.getCurrentServer().name;
        return "Menu";
    }

    private void renderBottomBar(GuiGraphics g, int mx, int my) {
        int y = top + winH - 20;
        g.fill(left + 10, y - 4, left + winW - 10, y - 3, Gfx.STROKE_SOFT);
        int x = left + 12;
        x = chipButton(g, x, y, "⌨ Keys", mx, my, () -> {
            if (minecraft != null) minecraft.setScreen(new KeyBindsScreen(this, minecraft.options));
        });
        x = chipButton(g, x, y, "▣ HUD", mx, my, () -> open(Module.HUD));
        x = chipButton(g, x, y, "§ Rules", mx, my, () -> open(Module.RULES));
        chipButton(g, x, y, "★ Giveaway", mx, my, () -> open(Module.GIVEAWAY));
        String author = "Slyrex";
        int rw = Gfx.width("made by ") + Gfx.widthBold(author);
        Gfx.text(g, "made by ", left + winW - 14 - rw, y + 3, Gfx.DIM);
        Gfx.bold(g, author, left + winW - 14 - Gfx.widthBold(author), y + 3, Gfx.ACCENT);
    }

    // =====================================================================
    // Home page
    // =====================================================================

    private int renderStart(GuiGraphics g, int y, int mx, int my) {
        String q = searchText.trim().toLowerCase(Locale.ROOT);
        int cols = 3, gap = 8;
        if (!q.isEmpty()) {
            List<Module> found = new ArrayList<>();
            for (Module m : Module.values()) {
                if ((m.title + " " + m.sub).toLowerCase(Locale.ROOT).contains(q)) found.add(m);
            }
            Gfx.bold(g, found.size() + " results for \"" + searchText.trim() + "\"", cx1, y + 2, Gfx.MUTED);
            y += 16;
            int tw = (cx2 - cx1 - gap * (cols - 1)) / cols;
            for (int i = 0; i < found.size(); i++) {
                tile(g, found.get(i), cx1 + (i % cols) * (tw + gap), y + (i / cols) * 34, tw, mx, my);
            }
            return y + ((found.size() + cols - 1) / cols) * 34;
        }

        y = giveawayBanner(g, y, mx, my) + 8;
        int cw = (cx2 - cx1 - gap * (cols - 1)) / cols;
        int maxBottom = y;
        Cat[] cats = Cat.values();
        for (int i = 0; i < cats.length; i++) {
            Cat cat = cats[i];
            int x = cx1 + i * (cw + gap);
            List<Module> mods = new ArrayList<>();
            for (Module m : Module.values()) if (m.cat == cat) mods.add(m);
            int h = 26 + mods.size() * 32 + 4;
            Gfx.glass(g, x, y, x + cw, y + h, 8, Gfx.CARD, Gfx.STROKE_SOFT);
            g.renderItem(new ItemStack(cat.icon), x + 7, y + 5);
            Gfx.bold(g, cat.title, x + 28, y + 9, Gfx.TEXT);
            int ty = y + 26;
            for (Module m : mods) {
                tile(g, m, x + 5, ty, cw - 10, mx, my);
                ty += 32;
            }
            maxBottom = Math.max(maxBottom, y + h);
        }
        return maxBottom;
    }

    private int giveawayBanner(GuiGraphics g, int y, int mx, int my) {
        int h = 50;
        boolean hover = in(mx, my, cx1, y, cx2, y + h) && inClip(my);
        float a = Gfx.anim("banner", hover ? 1f : 0f);
        Gfx.round(g, cx1, y, cx2, y + h, 9, Gfx.lerpColor(0x3A1E5A36, 0x5A2A7A4A, a));
        Gfx.outline(g, cx1, y, cx2, y + h, 9, Gfx.alpha(Gfx.ACCENT, 0.45f + 0.3f * a));
        FroschTheme.frog(g, cx1 + 12, y + 10, 3);
        Gfx.big(g, "10m Giveaway", cx1 + 56, y + 10, 1.3f, Gfx.TEXT);
        Gfx.text(g, "Frosch Mod players only · 1 winner daily · Dec 14 to 24 · draw at " + Giveaway.timeLabel(), cx1 + 56, y + 30, Gfx.MUTED);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next = Giveaway.nextDraw(now);
        String cd = next == null ? "over" : Giveaway.countdown(now, next);
        int cdw = Math.round(Gfx.widthBold(cd) * 1.5f);
        int rx = cx2 - 14;
        Gfx.big(g, cd, rx - cdw, y + 11, 1.5f, Gfx.ACCENT);
        String lbl = next == null ? "Thanks for joining!" : "until the next draw";
        Gfx.small(g, lbl, rx - Gfx.smallWidth(lbl), y + 31, Gfx.MUTED);
        addHit(cx1, y, cx2, y + h, () -> open(Module.GIVEAWAY));
        return y + h;
    }

    private void tile(GuiGraphics g, Module m, int x, int y, int w, int mx, int my) {
        boolean hover = in(mx, my, x, y, x + w, y + 28) && inClip(my);
        float a = Gfx.anim("tile:" + m.name(), hover ? 1f : 0f);
        Gfx.round(g, x, y, x + w, y + 28, 6, Gfx.lerpColor(0x22FFFFFF, Gfx.CARD_HOVER, a));
        Gfx.outline(g, x, y, x + w, y + 28, 6, Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.alpha(Gfx.ACCENT, 0.6f), a));
        Gfx.round(g, x + 4, y + 4, x + 24, y + 24, 5, 0x40000000);
        g.renderItem(new ItemStack(m.icon), x + 6, y + 6);
        Gfx.bold(g, Gfx.clip(m.title, w - 50), x + 30, y + 5, Gfx.TEXT);
        Gfx.small(g, Gfx.clip(m.sub, Math.round((w - 44) / 0.78f)), x + 30, y + 17, Gfx.MUTED);
        Boolean on = m.enabled();
        if (on != null) Gfx.circle(g, x + w - 9, y + 14, 3, on ? Gfx.ACCENT : 0x50FFFFFF);
        addHit(x, y, x + w, y + 28, () -> open(m));
    }

    // =====================================================================
    // Module pages
    // =====================================================================

    private int renderModule(GuiGraphics g, int y, int mx, int my) {
        g.pose().pushMatrix();
        g.pose().translate(cx1, y);
        g.pose().scale(1.5f, 1.5f);
        g.renderItem(new ItemStack(page.icon), 0, 0);
        g.pose().popMatrix();
        Gfx.big(g, page.title, cx1 + 32, y + 2, 1.35f, Gfx.TEXT);
        Gfx.text(g, page.sub, cx1 + 32, y + 16, Gfx.MUTED);
        y += 32;
        return switch (page) {
            case GIVEAWAY -> renderGiveaway(g, y, mx, my);
            case CHAT -> renderChat(g, y, mx, my);
            case MESSAGES -> renderMessages(g, y, mx, my);
            case COLORS -> renderColors(g, y, mx, my);
            case EMOTES -> renderEmotes(g, y, mx, my);
            case TPA -> renderTpa(g, y, mx, my);
            case LOOKS -> renderLooks(g, y, mx, my);
            case CROSSHAIR -> renderCrosshair(g, y, mx, my);
            case PARTICLES -> renderParticles(g, y, mx, my);
            case SOUNDS -> renderSounds(g, y, mx, my);
            case KITS -> renderKits(g, y, mx, my);
            case HUD -> renderHud(g, y, mx, my);
            case MONEY -> renderMoney(g, y, mx, my);
            case MAPART -> renderMapArt(g, y, mx, my);
            case CALC -> renderCalc(g, y);
            case TODOS -> renderTodos(g, y, mx, my);
            case RULES -> renderRules(g, y);
            default -> y;
        };
    }

    private int cw() {
        return cx2 - cx1;
    }

    // ---------- Giveaway ----------

    private int renderGiveaway(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        Gfx.bold(g, c.giveawayPrize + " for 1 player every day · draw daily at " + Giveaway.timeLabel(), cx1, y, Gfx.ACCENT);
        y += 16;
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        List<LocalDate> days = Giveaway.days();
        int cols = 6, gap = 6;
        int tw = (cw() - gap * (cols - 1)) / cols;
        int th = 46;
        for (int i = 0; i < days.size(); i++) {
            LocalDate d = days.get(i);
            int tx = cx1 + (i % cols) * (tw + gap);
            int ty = y + (i / cols) * (th + gap);
            boolean isToday = d.equals(today);
            boolean drawn = !now.isBefore(Giveaway.drawTime(d));
            Gfx.round(g, tx, ty, tx + tw, ty + th, 7, isToday ? 0x603DDC84 : drawn ? 0x28000000 : Gfx.CARD);
            Gfx.outline(g, tx, ty, tx + tw, ty + th, 7, isToday ? Gfx.ACCENT : Gfx.STROKE_SOFT);
            Gfx.big(g, "Dec " + d.getDayOfMonth(), tx + 7, ty + 6, 1.2f, drawn && !isToday ? Gfx.DIM : Gfx.TEXT);
            if (isToday) {
                Gfx.pill(g, tx + tw - 38, ty + 6, tx + tw - 6, ty + 16, Gfx.ACCENT);
                Gfx.small(g, "TODAY", tx + tw - 35, ty + 8, 0xFF06210F);
            }
            String status;
            int color;
            String winner = Giveaway.winner(d);
            if (winner != null) {
                status = "★ " + winner;
                color = Gfx.GOLD;
            } else if (isToday && !drawn) {
                status = Giveaway.countdown(now, Giveaway.drawTime(d));
                color = Gfx.TEXT;
            } else if (drawn) {
                status = "drawn";
                color = Gfx.DIM;
            } else {
                status = c.giveawayPrize;
                color = Gfx.ACCENT;
            }
            Gfx.text(g, Gfx.clip(status, tw - 12), tx + 7, ty + th - 13, color);
        }
        y += 2 * (th + gap) + 4;
        // Entry status
        if (minecraft != null) {
            String status = Giveaway.joinStatus(minecraft);
            boolean in = status.startsWith("You are in");
            int count = Giveaway.entryCount(today);
            Gfx.round(g, cx1, y, cx2, y + 22, 7, in ? 0x403DDC84 : Gfx.CARD);
            Gfx.outline(g, cx1, y, cx2, y + 22, 7, in ? Gfx.ACCENT : Gfx.STROKE_SOFT);
            Gfx.bold(g, status, cx1 + 8, y + 7, in ? Gfx.ACCENT : Gfx.TEXT);
            if (count >= 0) {
                String cnt = count + (count == 1 ? " player" : " players") + " in today's draw";
                Gfx.text(g, cnt, cx2 - 8 - font.width(cnt), y + 7, Gfx.MUTED);
            }
            y += 28;
        }
        y = Gfx.wrap(g, c.giveawayInfo, cx1, y, cw(), Gfx.MUTED) + 4;
        y = toggle(g, cx1, y, Math.min(cw(), 260), "Enter automatically (sends your name)", c.giveawayAutoJoin, v -> c.giveawayAutoJoin = v, mx, my);
        return y;
    }

    // ---------- Chat ----------

    private int renderChat(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        int half = (cw() - 8) / 2;
        int yl = section(g, cx1, y, half, "Main chat");
        yl = toggle(g, cx1, yl, half, "Timestamps", c.chatTimestamps, v -> c.chatTimestamps = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Ad filter", c.adBlock, v -> c.adBlock = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Highlight mentions", c.mentions, v -> c.mentions = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Sound on mention", c.mentionSound, v -> c.mentionSound = v, mx, my);
        int rx = cx1 + half + 8;
        int yr = section(g, rx, y, half, "Frosch Chat (2nd window)");
        yr = toggle(g, rx, yr, half, "Second chat window", c.secondChat, v -> c.secondChat = v, mx, my);
        yr = toggle(g, rx, yr, half, "PMs in second window", c.secondChatPms, v -> c.secondChatPms = v, mx, my);
        yr = toggle(g, rx, yr, half, "Hide PMs in main chat", c.secondChatHidePmsInMain, v -> c.secondChatHidePmsInMain = v, mx, my);
        y = Math.max(yl, yr) + 6;
        y = section(g, cx1, y, cw(), "Word lists");
        int x = cx1;
        for (int i = 0; i < WORD_LISTS.length; i++) {
            final int idx = i;
            x = chip(g, x, y, WORD_LISTS[i], chatList == i, mx, my, () -> chatList = idx);
        }
        y += 20;
        String hint = switch (chatList) {
            case 0 -> "Lines containing these words are hidden.";
            case 1 -> "Highlighted in addition to your name.";
            default -> "Lines containing these words go to the Frosch Chat.";
        };
        Gfx.text(g, hint, cx1, y, Gfx.DIM);
        y += 14;
        return wordList(g, y, mx, my, chatWords());
    }

    private List<String> chatWords() {
        FroschConfig c = FroschConfig.get();
        return switch (chatList) {
            case 0 -> c.adWords;
            case 1 -> c.mentionWords;
            default -> c.secondChatWords;
        };
    }

    private int wordList(GuiGraphics g, int y, int mx, int my, List<String> list) {
        field(g, input, cx1, y, cw() - 96);
        primaryButton(g, cx2 - 90, y, 90, 18, "Add", mx, my, () -> addWord(list));
        y += 24;
        if (list.isEmpty()) {
            Gfx.text(g, "Empty.", cx1 + 2, y + 2, Gfx.DIM);
            return y + 14;
        }
        int x = cx1;
        for (int i = 0; i < list.size(); i++) {
            String w = list.get(i);
            int cwid = Gfx.width(w) + 26;
            if (x + cwid > cx2) {
                x = cx1;
                y += 20;
            }
            Gfx.pill(g, x, y, x + cwid, y + 16, Gfx.CARD_HOVER);
            Gfx.text(g, w, x + 8, y + 4, Gfx.TEXT);
            final int idx = i;
            Gfx.text(g, "×", x + cwid - 12, y + 4, in(mx, my, x + cwid - 15, y, x + cwid, y + 16) ? Gfx.RED : Gfx.DIM);
            addHit(x + cwid - 15, y, x + cwid, y + 16, () -> {
                list.remove(idx);
                FroschConfig.save();
            });
            x += cwid + 5;
        }
        return y + 22;
    }

    private void addWord(List<String> list) {
        if (input == null) return;
        String t = input.getValue().trim();
        if (t.isEmpty()) return;
        for (String s : list) if (s.equalsIgnoreCase(t)) return;
        list.add(t);
        FroschConfig.save();
        input.setValue("");
    }

    // ---------- Messages ----------

    private int renderMessages(GuiGraphics g, int y, int mx, int my) {
        List<ChatFeatures.Conversation> convs = new ArrayList<>(ChatFeatures.CONVERSATIONS.values());
        java.util.Collections.reverse(convs);
        if (convs.isEmpty()) {
            return Gfx.wrap(g, "No private messages yet. As soon as someone messages you (or you message someone), "
                    + "the conversation shows up here. If your server's PMs are not detected, adjust pmPatternsIn and "
                    + "pmPatternsOut in config/froschmod.json.", cx1, y, cw(), Gfx.MUTED);
        }
        if (selectedConv == null || !ChatFeatures.CONVERSATIONS.containsKey(selectedConv)) {
            selectedConv = convs.get(0).name.toLowerCase(Locale.ROOT);
        }
        int bottom = cy2 - 4 + contentScroll;
        int listW = 120;
        Gfx.glass(g, cx1, y, cx1 + listW, bottom, 8, Gfx.CARD, Gfx.STROKE_SOFT);
        int ly = y + 5;
        for (ChatFeatures.Conversation conv : convs) {
            if (ly + 20 > bottom) break;
            String key = conv.name.toLowerCase(Locale.ROOT);
            boolean sel = key.equals(selectedConv);
            boolean hover = in(mx, my, cx1 + 4, ly, cx1 + listW - 4, ly + 20);
            if (sel || hover) Gfx.round(g, cx1 + 4, ly, cx1 + listW - 4, ly + 20, 5, sel ? Gfx.ACCENT_BG : Gfx.CARD_HOVER);
            Gfx.circle(g, cx1 + 13, ly + 10, 5, sel ? Gfx.ACCENT : 0x60FFFFFF);
            Gfx.text(g, conv.name.substring(0, 1).toUpperCase(Locale.ROOT), cx1 + 11, ly + 6, 0xFF06210F);
            Gfx.text(g, Gfx.clip(conv.name, listW - 46), cx1 + 23, ly + 6, Gfx.TEXT);
            if (conv.unread > 0 && !sel) {
                String n = String.valueOf(conv.unread);
                int nw = Gfx.width(n) + 8;
                Gfx.pill(g, cx1 + listW - 8 - nw, ly + 4, cx1 + listW - 8, ly + 16, Gfx.ACCENT);
                Gfx.text(g, n, cx1 + listW - 4 - nw, ly + 6, 0xFF06210F);
            }
            addHit(cx1 + 4, ly, cx1 + listW - 4, ly + 20, () -> selectedConv = key);
            ly += 22;
        }
        int rx = cx1 + listW + 8;
        Gfx.glass(g, rx, y, cx2, bottom - 24, 8, 0x30000000, Gfx.STROKE_SOFT);
        ChatFeatures.Conversation conv = ChatFeatures.CONVERSATIONS.get(selectedConv);
        if (conv != null) {
            conv.unread = 0;
            boolean hide = FroschConfig.get().streamerMode;
            int by = bottom - 30;
            int maxW = (cx2 - rx) * 2 / 3;
            for (int i = conv.messages.size() - 1; i >= 0 && by > y + 10; i--) {
                ChatFeatures.Msg m = conv.messages.get(i);
                List<String> lines = wrapLines(hide ? "[hidden]" : m.text(), maxW - 14);
                int bh = lines.size() * 10 + 8;
                int bw = 0;
                for (String l : lines) bw = Math.max(bw, Gfx.width(l));
                bw += 14;
                int bx = m.out() ? cx2 - 8 - bw : rx + 8;
                int top2 = by - bh;
                if (top2 < y + 4) break;
                Gfx.round(g, bx, top2, bx + bw, by, 7, m.out() ? 0x903DDC84 : 0x50FFFFFF);
                int ty = top2 + 5;
                for (String l : lines) {
                    Gfx.text(g, l, bx + 7, ty, m.out() ? 0xFF06210F : Gfx.TEXT);
                    ty += 10;
                }
                by = top2 - 4;
            }
        }
        field(g, input, rx, bottom - 18, cx2 - rx);
        return bottom;
    }

    private List<String> wrapLines(String text, int w) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = line.isEmpty() ? word : line + " " + word;
            if (Gfx.width(test) > w && !line.isEmpty()) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (!line.isEmpty()) out.add(line.toString());
        if (out.isEmpty()) out.add("");
        return out;
    }

    // ---------- Color codes ----------

    private int renderColors(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        int x = cx1;
        Gfx.text(g, "Text", x, y + 5, Gfx.MUTED);
        field(g, input, x + 54, y, cw() - 54);
        y += 24;
        y = colorRow(g, y, mx, my, "Color 1", hexFrom, v -> {
            c.colorFrom = v;
            if (hexFrom != null) hexFrom.setValue(v);
        });
        y = colorRow(g, y, mx, my, "Color 2", hexTo, v -> {
            c.colorTo = v;
            if (hexTo != null) hexTo.setValue(v);
        });
        int half = (cw() - 8) / 2;
        cycle(g, x, y, half, "Format", ColorCodes.FORMATS[Math.floorMod(c.colorFormat, ColorCodes.FORMATS.length)],
                () -> c.colorFormat = (c.colorFormat + 1) % ColorCodes.FORMATS.length, mx, my);
        y = toggle(g, x + half + 8, y, half, "Bold", c.colorBold, v -> c.colorBold = v, mx, my);
        int from = ColorCodes.parse(c.colorFrom, 0x3DDC84);
        int to = ColorCodes.parse(c.colorTo, 0xB8F5C8);
        String result = ColorCodes.build(colorText, from, to, c.colorFormat, c.colorBold);
        Gfx.glass(g, x, y, cx2, y + 50, 8, 0x40000000, Gfx.STROKE_SOFT);
        g.pose().pushMatrix();
        g.pose().translate(x + 10, y + 8);
        g.pose().scale(1.6f, 1.6f);
        g.drawString(font, ColorCodes.preview(colorText.isEmpty() ? "…" : colorText, from, to, c.colorBold), 0, 0, 0xFFFFFFFF, true);
        g.pose().popMatrix();
        Gfx.text(g, Gfx.clip(result, cw() - 20), x + 10, y + 26, Gfx.TEXT);
        boolean tooLong = result.length() > 256;
        Gfx.small(g, result.length() + " characters" + (tooLong ? " · too long for chat!" : ""), x + 10, y + 38, tooLong ? Gfx.RED : Gfx.DIM);
        y += 56;
        int bw = (cw() - 12) / 3;
        primaryButton(g, x, y, bw, 18, "Copy", mx, my, () -> {
            if (minecraft != null) minecraft.keyboardHandler.setClipboard(result);
        });
        button(g, x + bw + 6, y, bw, 18, "Put in chat", mx, my, () -> {
            if (minecraft != null) minecraft.setScreen(new ChatScreen(result, false));
        });
        button(g, x + 2 * (bw + 6), y, bw, 18, "Save as template", mx, my, () -> {
            if (colorText.isBlank()) return;
            c.colorTemplates.add(new FroschConfig.ColorTemplate(colorText, c.colorFrom, c.colorTo, c.colorBold));
            FroschConfig.save();
        });
        y += 26;
        y = section(g, x, y, cw(), "Templates");
        if (c.colorTemplates.isEmpty()) {
            Gfx.text(g, "No templates yet.", x + 2, y, Gfx.DIM);
            return y + 12;
        }
        int tx = x;
        for (int i = 0; i < c.colorTemplates.size(); i++) {
            FroschConfig.ColorTemplate t = c.colorTemplates.get(i);
            int w = font.width(t.text) + 30;
            if (tx + w > cx2) {
                tx = x;
                y += 22;
            }
            Gfx.pill(g, tx, y, tx + w, y + 18, in(mx, my, tx, y, tx + w, y + 18) ? Gfx.CARD_HOVER : Gfx.CARD);
            g.drawString(font, ColorCodes.preview(t.text, ColorCodes.parse(t.from, 0x3DDC84), ColorCodes.parse(t.to, 0xB8F5C8), t.bold),
                    tx + 8, y + 5, 0xFFFFFFFF, true);
            final int idx = i;
            Gfx.text(g, "×", tx + w - 13, y + 5, in(mx, my, tx + w - 16, y, tx + w, y + 18) ? Gfx.RED : Gfx.DIM);
            addHitFront(tx + w - 16, y, tx + w, y + 18, () -> {
                c.colorTemplates.remove(idx);
                FroschConfig.save();
            });
            addHit(tx, y, tx + w - 16, y + 18, () -> {
                colorText = t.text;
                c.colorFrom = t.from;
                c.colorTo = t.to;
                c.colorBold = t.bold;
                FroschConfig.save();
                rebuildWidgets();
            });
            tx += w + 6;
        }
        return y + 24;
    }

    private int colorRow(GuiGraphics g, int y, int mx, int my, String label, EditBox hexBox, Consumer<String> set) {
        Gfx.text(g, label, cx1, y + 5, Gfx.MUTED);
        field(g, hexBox, cx1 + 54, y, 70);
        int sx = cx1 + 132;
        for (String hex : ColorCodes.PRESETS) {
            if (sx + 16 > cx2) break;
            int rgb = ColorCodes.parse(hex, 0);
            Gfx.round(g, sx, y + 1, sx + 16, y + 17, 5, 0xFF000000 | rgb);
            Gfx.outline(g, sx, y + 1, sx + 16, y + 17, 5, in(mx, my, sx, y + 1, sx + 16, y + 17) ? 0xFFFFFFFF : 0x40FFFFFF);
            addHit(sx, y + 1, sx + 16, y + 17, () -> {
                set.accept(hex);
                FroschConfig.save();
            });
            sx += 20;
        }
        return y + 24;
    }

    // ---------- Emotes ----------

    private int renderEmotes(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        y = toggle(g, cx1, y, cw(), "Replace :name: in my own messages", c.emotes, v -> c.emotes = v, mx, my);
        y = Gfx.wrap(g, "Write e.g. \"gg :heart:\" in chat - when you press Enter it is sent as \"gg ❤\". "
                + "Click an emote to copy it.", cx1, y + 2, cw(), Gfx.DIM) + 6;
        int cols = 5, gap = 6;
        int tw = (cw() - gap * (cols - 1)) / cols;
        int i = 0;
        for (Map.Entry<String, String> e : Emotes.all().entrySet()) {
            int tx = cx1 + (i % cols) * (tw + gap);
            int ty = y + (i / cols) * 34;
            boolean hover = in(mx, my, tx, ty, tx + tw, ty + 30) && inClip(my);
            Gfx.round(g, tx, ty, tx + tw, ty + 30, 6, hover ? Gfx.CARD_HOVER : Gfx.CARD);
            String sym = e.getValue();
            g.drawString(font, Gfx.clip(sym, tw - 10), tx + 6, ty + 5, 0xFFFFFFFF, true);
            Gfx.small(g, ":" + e.getKey() + ":", tx + 6, ty + 19, Gfx.MUTED);
            if (c.customEmotes.containsKey(e.getKey())) {
                Gfx.text(g, "×", tx + tw - 10, ty + 3, in(mx, my, tx + tw - 13, ty, tx + tw, ty + 12) ? Gfx.RED : Gfx.DIM);
                addHitFront(tx + tw - 13, ty, tx + tw, ty + 12, () -> {
                    c.customEmotes.remove(e.getKey());
                    FroschConfig.save();
                });
            }
            addHit(tx, ty, tx + tw, ty + 30, () -> {
                if (minecraft != null) minecraft.keyboardHandler.setClipboard(sym);
            });
            i++;
        }
        y += ((i + cols - 1) / cols) * 34 + 6;
        y = section(g, cx1, y, cw(), "Add your own");
        int fw = (cw() - 100) / 2;
        field(g, input, cx1, y, fw);
        field(g, input2, cx1 + fw + 5, y, fw);
        primaryButton(g, cx2 - 90, y, 90, 18, "Add", mx, my, this::addEmote);
        return y + 24;
    }

    private void addEmote() {
        if (input == null || input2 == null) return;
        String name = input.getValue().trim().replace(":", "").toLowerCase(Locale.ROOT);
        String val = input2.getValue();
        if (name.isEmpty() || val.isBlank()) return;
        FroschConfig.get().customEmotes.put(name, val);
        FroschConfig.save();
        input.setValue("");
        input2.setValue("");
    }

    // ---------- TPA ----------

    private int renderTpa(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        y = Gfx.wrap(g, "Shows a note in chat for teleport requests. You get a strong warning if someone wants YOU "
                + "to teleport to THEM. Nothing is ever accepted automatically.", cx1, y, cw(), Gfx.MUTED);
        y = toggle(g, cx1, y + 6, cw(), "TPA guard", c.tpaGuard, v -> c.tpaGuard = v, mx, my);
        y = section(g, cx1, y + 4, cw(), "Trusted players");
        return wordList(g, y, mx, my, c.trustedPlayers);
    }

    // ---------- Hit color, totem colors, sky ----------

    private int renderLooks(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        int half = (cw() - 8) / 2;
        int rx = cx1 + half + 8;

        int yl = section(g, cx1, y, half, "Hit color");
        yl = toggle(g, cx1, yl, half, "Custom hit color", c.hitColorEnabled, v -> {
            c.hitColorEnabled = v;
            Looks.applyHitColor();
        }, mx, my);
        yl = swatches(g, cx1, yl, half, c.hitColor, v -> {
            c.hitColor = v;
            Looks.applyHitColor();
        }, mx, my);
        yl = stepper(g, cx1, yl, half, "Strength", Math.round(c.hitColorAlpha / 25.5f), 1, 10, v -> {
            c.hitColorAlpha = Math.round(v * 25.5f);
            Looks.applyHitColor();
        }, mx, my);
        Gfx.round(g, cx1, yl, cx1 + half, yl + 36, 7, 0x30000000);
        g.renderItem(new ItemStack(Items.ZOMBIE_HEAD), cx1 + 10, yl + 10);
        int tint = c.hitColorEnabled ? (Math.min(255, c.hitColorAlpha) << 24) | c.hitColor : 0xB2FF0000;
        g.fill(cx1 + 10, yl + 10, cx1 + 26, yl + 26, Gfx.alpha(tint, 0.6f));
        Gfx.text(g, "This is how a hit looks", cx1 + 34, yl + 14, Gfx.MUTED);
        yl += 40;

        int yr = section(g, rx, y, half, "Totem pop colors");
        yr = cycle(g, rx, yr, half, "Colors", Looks.TOTEM_STYLES[Math.floorMod(c.totemColors, Looks.TOTEM_STYLES.length)],
                () -> c.totemColors = (c.totemColors + 1) % Looks.TOTEM_STYLES.length, mx, my);
        Gfx.round(g, rx, yr, rx + half, yr + 24, 6, 0x30000000);
        java.util.Random rnd = new java.util.Random(System.currentTimeMillis() / 400);
        for (int i = 0; i < 18; i++) {
            float[] col = Looks.totemColor();
            int rgb = col == null ? (rnd.nextBoolean() ? 0xF5E663 : 0x8BE04B)
                    : ((int) (col[0] * 255) << 16) | ((int) (col[1] * 255) << 8) | (int) (col[2] * 255);
            int px = rx + 8 + rnd.nextInt(Math.max(1, half - 16)), py = yr + 4 + rnd.nextInt(16);
            g.fill(px, py, px + 3, py + 3, 0xFF000000 | rgb);
        }
        yr += 28;

        yr = section(g, rx, yr, half, "Sky color");
        yr = toggle(g, rx, yr, half, "Custom sky", c.skyEnabled, v -> c.skyEnabled = v, mx, my);
        yr = cycle(g, rx, yr, half, "Sky style", Looks.SKY_PRESETS[Math.floorMod(c.skyPreset, Looks.SKY_PRESETS.length)],
                () -> c.skyPreset = (Math.floorMod(c.skyPreset, Looks.SKY_PRESETS.length) + 1) % Looks.SKY_PRESETS.length, mx, my);
        if (Math.floorMod(c.skyPreset, Looks.SKY_PRESETS.length) == 0) {
            yr = swatches(g, rx, yr, half, c.skyColor, v -> c.skyColor = v, mx, my);
            yr = slider(g, rx, yr, half, "Strength", c.skyStrength, v -> c.skyStrength = Math.max(5, v), mx, my);
        }
        yr = Gfx.wrap(g, "Suns, moon and clouds: Textures › Sky.", rx + 2, yr + 2, half - 4, Gfx.DIM);
        return Math.max(yl, yr);
    }

    private int swatches(GuiGraphics g, int x, int y, int w, int selected, IntConsumer set, int mx, int my) {
        row(g, x, y, w, mx, my);
        Gfx.text(g, "Color", x + 10, y + 6, Gfx.TEXT);
        int sx = x + w - Looks.COLORS.length * 15 - 6;
        for (int col : Looks.COLORS) {
            boolean sel = (col & 0xFFFFFF) == (selected & 0xFFFFFF);
            Gfx.circle(g, sx + 6, y + 10, 6, sel ? 0xFFFFFFFF : 0x30FFFFFF);
            Gfx.circle(g, sx + 6, y + 10, 4, 0xFF000000 | col);
            addHitFront(sx, y + 3, sx + 13, y + 17, () -> {
                set.accept(col);
                FroschConfig.save();
            });
            sx += 15;
        }
        return y + 23;
    }

    // ---------- Crosshair ----------

    private int renderCrosshair(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        int pw = 130;
        Gfx.round(g, cx1, y, cx1 + pw, y + 120, 9, 0xFF5E7F69);
        Gfx.round(g, cx1, y + 70, cx1 + pw, y + 120, 9, 0xFF3F6B3A);
        g.fill(cx1, y + 70, cx1 + pw, y + 80, 0xFF3F6B3A);
        Gfx.outline(g, cx1, y, cx1 + pw, y + 120, 9, Gfx.STROKE);
        Gfx.small(g, "PREVIEW", cx1 + 8, y + 7, 0xC0FFFFFF);
        Crosshair.draw(g, cx1 + pw / 2, y + 60);
        int x = cx1 + pw + 10;
        int w = cx2 - x;
        int yy = toggle(g, x, y, w, "Use custom crosshair", c.crosshairCustom, v -> c.crosshairCustom = v, mx, my);
        yy = cycle(g, x, yy, w, "Shape", Crosshair.STYLES[Math.floorMod(c.crosshairStyle, Crosshair.STYLES.length)],
                () -> c.crosshairStyle = (c.crosshairStyle + 1) % Crosshair.STYLES.length, mx, my);
        row(g, x, yy, w, mx, my);
        Gfx.text(g, "Color", x + 10, yy + 6, Gfx.TEXT);
        int sx = x + w - Crosshair.COLORS.length * 17 - 6;
        for (int col : Crosshair.COLORS) {
            Gfx.circle(g, sx + 6, yy + 10, 7, col == c.crosshairColor ? 0xFFFFFFFF : 0x30FFFFFF);
            Gfx.circle(g, sx + 6, yy + 10, 5, col);
            addHitFront(sx, yy + 3, sx + 13, yy + 17, () -> {
                c.crosshairColor = col;
                FroschConfig.save();
            });
            sx += 17;
        }
        yy += 24;
        yy = stepper(g, x, yy, w, "Length", c.crosshairSize, 1, 15, v -> c.crosshairSize = v, mx, my);
        yy = stepper(g, x, yy, w, "Gap", c.crosshairGap, 0, 12, v -> c.crosshairGap = v, mx, my);
        yy = stepper(g, x, yy, w, "Thickness", c.crosshairThickness, 1, 5, v -> c.crosshairThickness = v, mx, my);
        yy = toggle(g, x, yy, w, "Black outline", c.crosshairOutline, v -> c.crosshairOutline = v, mx, my);
        return Math.max(y + 124, yy);
    }

    // ---------- Particles & effects ----------

    private int renderParticles(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        int half = (cw() - 8) / 2;
        int yl = section(g, cx1, y, half, "Show particles");
        yl = toggle(g, cx1, yl, half, "Block particles", c.particlesBlock, v -> c.particlesBlock = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Totem particles", c.particlesTotem, v -> c.particlesTotem = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Fireworks", c.particlesFirework, v -> c.particlesFirework = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Explosions", c.particlesExplosion, v -> c.particlesExplosion = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Potion effects", c.particlesPotion, v -> c.particlesPotion = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Wind gusts", c.particlesGust, v -> c.particlesGust = v, mx, my);
        int rx = cx1 + half + 8;
        int yr = section(g, rx, y, half, "Effects");
        String[] fire = {"Normal", "Low", "Off"};
        yr = cycle(g, rx, yr, half, "Fire overlay", fire[Math.floorMod(c.fireOverlay, 3)], () -> c.fireOverlay = (c.fireOverlay + 1) % 3, mx, my);
        yr = toggle(g, rx, yr, half, "Totem animation", c.totemAnimation, v -> c.totemAnimation = v, mx, my);
        yr = toggle(g, rx, yr, half, "Durability in tooltip", c.itemInfo, v -> c.itemInfo = v, mx, my);
        yr = toggle(g, rx, yr, half, "Streamer mode", c.streamerMode, v -> c.streamerMode = v, mx, my);
        yr = Gfx.wrap(g, "Streamer mode hides coordinates in the HUD and the content of private messages.", rx + 2, yr + 2, half - 4, Gfx.DIM);
        return Math.max(yl, yr);
    }

    // ---------- Sounds ----------

    private int renderSounds(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        Gfx.text(g, "Turn loud sounds down. Click on the slider.", cx1, y, Gfx.MUTED);
        y += 14;
        for (var e : Sounds.GROUPS.entrySet()) {
            String key = e.getKey();
            y = slider(g, cx1, y, cw(), e.getValue(), Sounds.volume(key), v -> c.soundVolumes.put(key, v), mx, my);
        }
        button(g, cx1, y + 4, 120, 18, "All to 100 %", mx, my, () -> {
            c.soundVolumes.clear();
            FroschConfig.save();
        });
        return y + 26;
    }

    // ---------- Fight kits ----------

    private int renderKits(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        y = Gfx.wrap(g, "Put your full kit in your inventory, give it a name and save it. Later the kit shows exactly "
                + "what is missing (also in the HUD). It only reads your inventory - nothing is moved or bought.", cx1, y, cw(), Gfx.MUTED) + 4;
        field(g, input, cx1, y, cw() - 186);
        primaryButton(g, cx2 - 180, y, 180, 18, "Save inventory as kit", mx, my, () -> {
            if (input == null) return;
            String n = input.getValue().trim();
            if (n.isEmpty()) n = "Kit " + (c.kits.size() + 1);
            Kits.saveCurrent(n);
            input.setValue("");
        });
        y += 24;
        y = toggle(g, cx1, y, cw(), "Show kit status in HUD", c.kitHud, v -> c.kitHud = v, mx, my);
        if (c.kits.isEmpty()) {
            Gfx.text(g, "No kits yet.", cx1 + 2, y + 4, Gfx.DIM);
            return y + 16;
        }
        y = section(g, cx1, y + 2, cw(), "Your kits");
        int x = cx1;
        for (String name : new ArrayList<>(c.kits.keySet())) {
            String label = name + "  ·  " + Kits.total(c.kits.get(name)) + " items";
            int w = Gfx.width(label) + 30;
            if (x + w > cx2) {
                x = cx1;
                y += 20;
            }
            boolean active = name.equals(c.activeKit);
            Gfx.pill(g, x, y, x + w, y + 16, active ? Gfx.ACCENT : Gfx.CARD);
            Gfx.text(g, label, x + 8, y + 4, active ? 0xFF06210F : Gfx.TEXT);
            Gfx.text(g, "×", x + w - 12, y + 4, in(mx, my, x + w - 15, y, x + w, y + 16) ? Gfx.RED : active ? 0xFF06210F : Gfx.DIM);
            addHitFront(x + w - 15, y, x + w, y + 16, () -> {
                c.kits.remove(name);
                if (name.equals(c.activeKit)) c.activeKit = "";
                FroschConfig.save();
            });
            addHit(x, y, x + w - 15, y + 16, () -> {
                c.activeKit = name;
                FroschConfig.save();
            });
            x += w + 5;
        }
        y += 24;
        if (!c.kits.containsKey(c.activeKit)) return y;
        List<Kits.Missing> missing = Kits.missing();
        if (missing.isEmpty()) {
            Gfx.round(g, cx1, y, cx2, y + 24, 7, 0x403DDC84);
            Gfx.bold(g, "✔ Kit \"" + c.activeKit + "\" is complete!", cx1 + 10, y + 8, Gfx.ACCENT);
            return y + 28;
        }
        y = section(g, cx1, y, cw(), "Missing from \"" + c.activeKit + "\"");
        int cols = 4, gap = 6;
        int tw = (cw() - gap * (cols - 1)) / cols;
        for (int i = 0; i < missing.size(); i++) {
            Kits.Missing m = missing.get(i);
            int tx = cx1 + (i % cols) * (tw + gap);
            int ty = y + (i / cols) * 26;
            Gfx.round(g, tx, ty, tx + tw, ty + 22, 6, Gfx.CARD);
            g.renderItem(m.stack(), tx + 3, ty + 3);
            Gfx.text(g, Gfx.clip(m.stack().getHoverName().getString(), tw - 70), tx + 23, ty + 7, Gfx.TEXT);
            String n = m.have() + " / " + m.need();
            Gfx.bold(g, n, tx + tw - 6 - Gfx.widthBold(n), ty + 7, m.have() == 0 ? Gfx.RED : Gfx.GOLD);
        }
        return y + ((missing.size() + cols - 1) / cols) * 26;
    }

    // ---------- HUD & warnings ----------

    private int renderHud(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        int half = (cw() - 8) / 2;
        int yl = section(g, cx1, y, half, "HUD panel");
        yl = toggle(g, cx1, yl, half, "Show HUD", c.hudEnabled, v -> c.hudEnabled = v, mx, my);
        yl = toggle(g, cx1, yl, half, "FPS", c.hudFps, v -> c.hudFps = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Coordinates", c.hudCoords, v -> c.hudCoords = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Time", c.hudClock, v -> c.hudClock = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Totem counter", c.hudTotems, v -> c.hudTotems = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Armor", c.hudArmor, v -> c.hudArmor = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Giveaway countdown", c.hudGiveaway, v -> c.hudGiveaway = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Money this session", c.moneyHud, v -> c.moneyHud = v, mx, my);
        String[] corners = {"Top left", "Top right", "Bottom left", "Bottom right"};
        yl = cycle(g, cx1, yl, half, "Position", corners[Math.floorMod(c.hudCorner, 4)], () -> c.hudCorner = (Math.floorMod(c.hudCorner, 4) + 1) % 4, mx, my);
        int rx = cx1 + half + 8;
        int[] steps = {5, 10, 15, 20, 25, 30};
        int yr = section(g, rx, y, half, "Warnings (your own gear)");
        yr = toggle(g, rx, yr, half, "Armor almost broken", c.armorWarn, v -> c.armorWarn = v, mx, my);
        yr = cycle(g, rx, yr, half, "Warn armor at", c.armorWarnPercent + " %", () -> c.armorWarnPercent = nextStep(steps, c.armorWarnPercent), mx, my);
        yr = toggle(g, rx, yr, half, "Tool almost broken", c.toolWarn, v -> c.toolWarn = v, mx, my);
        yr = cycle(g, rx, yr, half, "Warn tool at", c.toolWarnPercent + " %", () -> c.toolWarnPercent = nextStep(steps, c.toolWarnPercent), mx, my);
        yr = toggle(g, rx, yr, half, "Warning sound", c.warnSound, v -> c.warnSound = v, mx, my);
        yr = toggle(g, rx, yr, half, "Giveaway reminder", c.giveawayChatReminder, v -> c.giveawayChatReminder = v, mx, my);
        return Math.max(yl, yr);
    }

    private static int nextStep(int[] steps, int value) {
        for (int s : steps) if (s > value) return s;
        return steps[0];
    }

    // ---------- Money tracker ----------

    private int renderMoney(GuiGraphics g, int y, int mx, int my) {
        FroschConfig c = FroschConfig.get();
        int gap = 8, w3 = (cw() - gap * 2) / 3;
        statCard(g, cx1, y, w3, "This session", Money.sessionIn, Money.sessionOut);
        statCard(g, cx1 + w3 + gap, y, w3, "Today", Money.today(true), Money.today(false));
        statCard(g, cx1 + 2 * (w3 + gap), y, w3, "This week", Money.week(true), Money.week(false));
        y += 58;
        y = section(g, cx1, y, cw(), "Last 7 days (net)");
        int chartH = 54;
        Gfx.round(g, cx1, y, cx2, y + chartH + 14, 7, 0x30000000);
        double max = 1;
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 7; i++) max = Math.max(max, Math.abs(Money.dayNet(today.minusDays(6 - i))));
        int bw = (cw() - 20) / 7;
        int base = y + 6 + chartH / 2;
        g.fill(cx1 + 6, base, cx2 - 6, base + 1, 0x30FFFFFF);
        for (int i = 0; i < 7; i++) {
            LocalDate d = today.minusDays(6 - i);
            double net = Money.dayNet(d);
            int h = (int) Math.round(Math.abs(net) / max * (chartH / 2 - 2));
            int bx = cx1 + 10 + i * bw;
            if (h > 0) {
                if (net >= 0) Gfx.round(g, bx + 4, base - h, bx + bw - 4, base, 3, Gfx.ACCENT);
                else Gfx.round(g, bx + 4, base + 1, bx + bw - 4, base + 1 + h, 3, Gfx.RED);
            }
            String lbl = d.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH);
            Gfx.small(g, lbl, bx + bw / 2 - Gfx.smallWidth(lbl) / 2, y + chartH + 5, d.equals(today) ? Gfx.ACCENT : Gfx.DIM);
        }
        y += chartH + 20;
        int half = (cw() - 8) / 2;
        int yl = toggle(g, cx1, y, half, "Track money from chat", c.moneyTracker, v -> c.moneyTracker = v, mx, my);
        yl = toggle(g, cx1, yl, half, "Show session in HUD", c.moneyHud, v -> c.moneyHud = v, mx, my);
        button(g, cx1, yl, half, 18, "Reset session", mx, my, Money::resetSession);
        yl += 22;
        int rx = cx1 + half + 8;
        int yr = section(g, rx, y, half, "Recent");
        if (Money.RECENT.isEmpty()) {
            yr = Gfx.wrap(g, "Nothing yet. Money messages like \"$5,000 has been added to your account\" are counted. "
                    + "You can add your server's messages in config/froschmod.json (moneyPatternsIn/Out).", rx + 2, yr, half - 4, Gfx.DIM);
        } else {
            for (int i = Money.RECENT.size() - 1; i >= 0 && i >= Money.RECENT.size() - 6; i--) {
                Money.Entry e = Money.RECENT.get(i);
                Gfx.bold(g, (e.in() ? "+ " : "− ") + Money.fmt(e.amount()), rx + 4, yr, e.in() ? Gfx.ACCENT : Gfx.RED);
                String ago = ((System.currentTimeMillis() - e.time()) / 60000) + " min ago";
                Gfx.small(g, ago, rx + half - 4 - Gfx.smallWidth(ago), yr + 1, Gfx.DIM);
                yr += 12;
            }
        }
        return Math.max(yl, yr);
    }

    private void statCard(GuiGraphics g, int x, int y, int w, String title, double in, double out) {
        Gfx.glass(g, x, y, x + w, y + 52, 8, Gfx.CARD, Gfx.STROKE_SOFT);
        Gfx.small(g, title.toUpperCase(Locale.ROOT), x + 8, y + 6, Gfx.MUTED);
        double net = in - out;
        Gfx.big(g, (net >= 0 ? "+" : "") + Money.fmt(net), x + 8, y + 17, 1.4f, net >= 0 ? Gfx.ACCENT : Gfx.RED);
        Gfx.small(g, "+" + Money.fmt(in) + "   −" + Money.fmt(out), x + 8, y + 38, Gfx.DIM);
    }

    // ---------- Map art ----------

    private int renderMapArt(GuiGraphics g, int y, int mx, int my) {
        y = Gfx.wrap(g, "Put a picture (PNG or JPG) into the map art folder, choose it and build a plan. You get a "
                + "128 × 128 preview and the exact number of blocks for a flat map art. You place the blocks yourself.",
                cx1, y, cw(), Gfx.MUTED) + 4;
        List<String> images = MapArt.images();
        button(g, cx1, y, 110, 18, "Open folder", mx, my, () -> Util.getPlatform().openPath(MapArt.DIR));
        int x = cx1 + 116;
        if (images.isEmpty()) Gfx.text(g, "No images in the folder yet.", x + 4, y + 5, Gfx.DIM);
        for (String img : images) {
            String l = Gfx.clip(img, 120);
            int w = Gfx.width(l) + 16;
            if (x + w > cx2) {
                x = cx1;
                y += 20;
            }
            x = chip(g, x, y + 1, l, img.equals(mapFile), mx, my, () -> mapFile = img);
        }
        y += 24;
        int half = (cw() - 8) / 2;
        cycle(g, cx1, y, half, "Blocks", MapArt.BLOCKS[Math.floorMod(mapBlock, MapArt.BLOCKS.length)],
                () -> mapBlock = (mapBlock + 1) % MapArt.BLOCKS.length, mx, my);
        y = toggle(g, cx1 + half + 8, y, half, "Dithering (smoother)", mapDither, v -> mapDither = v, mx, my);
        primaryButton(g, cx1, y, cw(), 20, mapFile.isEmpty() ? "Choose an image first" : "Build plan for " + mapFile, mx, my, () -> {
            if (!mapFile.isEmpty()) MapArt.build(mapFile, mapBlock, mapDither);
        });
        y += 26;
        if (!MapArt.status.isEmpty()) {
            Gfx.text(g, MapArt.status, cx1, y, Gfx.ACCENT);
            y += 14;
        }
        if (!MapArt.hasPreview) return y;
        int ps = 128;
        Gfx.round(g, cx1, y, cx1 + ps + 8, y + ps + 8, 6, 0x40000000);
        g.blit(RenderPipelines.GUI_TEXTURED, MapArt.PREVIEW, cx1 + 4, y + 4, 0, 0, ps, ps, 128, 128, 128, 128);
        int lx = cx1 + ps + 16;
        int colW = (cx2 - lx - 6) / 2;
        for (int i = 0; i < MapArt.NEEDS.size(); i++) {
            MapArt.Need n = MapArt.NEEDS.get(i);
            int tx = lx + (i % 2) * (colW + 6);
            int ty = y + (i / 2) * 22;
            ItemStack st = new ItemStack(n.item());
            Gfx.round(g, tx, ty, tx + colW, ty + 20, 5, Gfx.CARD);
            g.renderItem(st, tx + 2, ty + 2);
            Gfx.text(g, Gfx.clip(st.getHoverName().getString(), colW - 90), tx + 21, ty + 6, Gfx.TEXT);
            String cnt = n.count() + "  (" + (n.count() / 64) + "×64)";
            Gfx.small(g, cnt, tx + colW - 5 - Gfx.smallWidth(cnt), ty + 7, Gfx.MUTED);
        }
        return Math.max(y + ps + 12, y + ((MapArt.NEEDS.size() + 1) / 2) * 22);
    }

    // ---------- Calculator ----------

    private void updateCalc(String text) {
        calcText = text;
        if (text.isBlank()) {
            calcResult = "";
            calcError = false;
            return;
        }
        try {
            double v = Calc.eval(text);
            calcResult = Calc.formatLong(v) + "   (" + Calc.formatShort(v) + ")";
            calcError = false;
        } catch (Exception e) {
            calcResult = "Invalid input";
            calcError = true;
        }
    }

    private int renderCalc(GuiGraphics g, int y) {
        field(g, input, cx1, y, cw());
        y += 26;
        Gfx.glass(g, cx1, y, cx2, y + 34, 8, 0x40000000, Gfx.STROKE_SOFT);
        Gfx.big(g, calcResult.isEmpty() ? "= …" : "= " + calcResult, cx1 + 12, y + 11, 1.4f, calcError ? Gfx.RED : Gfx.ACCENT);
        y += 42;
        Gfx.text(g, "Shortcuts: k = thousand · m = million · b = billion · Enter saves", cx1, y, Gfx.DIM);
        y += 16;
        for (int i = calcHistory.size() - 1; i >= 0; i--) {
            Gfx.text(g, calcHistory.get(i), cx1 + 2, y, Gfx.MUTED);
            y += 12;
        }
        return y;
    }

    // ---------- To-dos ----------

    private void addTodo() {
        if (input == null) return;
        String t = input.getValue().trim();
        if (t.isEmpty()) return;
        FroschConfig.get().todos.add(new FroschConfig.Todo(t));
        FroschConfig.save();
        input.setValue("");
    }

    private int renderTodos(GuiGraphics g, int y, int mx, int my) {
        field(g, input, cx1, y, cw() - 96);
        primaryButton(g, cx2 - 90, y, 90, 18, "Add", mx, my, this::addTodo);
        y += 26;
        List<FroschConfig.Todo> todos = FroschConfig.get().todos;
        if (todos.isEmpty()) {
            Gfx.text(g, "No tasks yet. Ribbit!", cx1 + 2, y + 4, Gfx.DIM);
            return y + 16;
        }
        for (int i = 0; i < todos.size(); i++) {
            FroschConfig.Todo todo = todos.get(i);
            row(g, cx1, y, cw(), mx, my);
            Gfx.round(g, cx1 + 7, y + 4, cx1 + 19, y + 16, 4, todo.done ? Gfx.ACCENT : 0x40FFFFFF);
            if (todo.done) Gfx.text(g, "✓", cx1 + 10, y + 6, 0xFF06210F);
            String text = Gfx.clip(todo.text, cw() - 50);
            Gfx.text(g, text, cx1 + 26, y + 6, todo.done ? Gfx.DIM : Gfx.TEXT);
            if (todo.done) g.fill(cx1 + 26, y + 10, cx1 + 26 + Gfx.width(text), y + 11, Gfx.DIM);
            final int index = i;
            Gfx.text(g, "×", cx2 - 14, y + 6, in(mx, my, cx2 - 18, y, cx2, y + 20) ? Gfx.RED : Gfx.DIM);
            addHitFront(cx2 - 18, y, cx2, y + 20, () -> {
                todos.remove(index);
                FroschConfig.save();
            });
            addHit(cx1, y, cx2 - 18, y + 20, () -> {
                todo.done = !todo.done;
                FroschConfig.save();
            });
            y += 23;
        }
        return y;
    }

    // ---------- Rules ----------

    private int renderRules(GuiGraphics g, int y) {
        int half = (cw() - 8) / 2;
        for (int i = 0; i < RULES.length; i++) {
            int x = cx1 + (i < 7 ? 0 : half + 8);
            int yy = y + (i % 7) * 22;
            Gfx.round(g, x, yy, x + half, yy + 19, 6, Gfx.CARD);
            Gfx.circle(g, x + 10, yy + 9, 3, Gfx.ACCENT);
            Gfx.text(g, Gfx.clip(RULES[i], half - 26), x + 20, yy + 6, Gfx.TEXT);
        }
        y += 7 * 22 + 8;
        return Gfx.wrap(g, "The Frosch Mod has none of these features: no macros, no radar, no freecam, no inventory "
                + "or movement mods and no health display of other players. X-ray packs are blocked in the pack browser. "
                + "Messages and commands are only sent when you click or press Enter yourself.", cx1, y, cw(), Gfx.MUTED);
    }

    // =====================================================================
    // Textures page
    // =====================================================================

    private void renderTextures(GuiGraphics g, int mx, int my, float delta) {
        int tx = cx1;
        tx = chip(g, tx, cy1, "Mixer", !texOnline, mx, my, () -> {
            texOnline = false;
            gridScroll = 0;
        });
        chip(g, tx, cy1, "⇩ Browse packs online", texOnline, mx, my, () -> {
            texOnline = true;
            gridScroll = 0;
            if (!onlineSearched) {
                onlineSearched = true;
                PackBrowser.search(onlineQuery, true);
            }
        });
        String info = TextureMixer.packCount() + " packs installed";
        Gfx.small(g, info, cx2 - Gfx.smallWidth(info), cy1 + 5, Gfx.DIM);
        int top2 = cy1 + 22;
        if (texOnline) renderOnline(g, top2, mx, my, delta);
        else renderMixer(g, top2, mx, my);
    }

    private void renderMixer(GuiGraphics g, int y1, int mx, int my) {
        List<TextureMixer.Category> cats = TextureMixer.CATEGORIES;
        texCat = Math.max(0, Math.min(texCat, cats.size() - 1));
        TextureMixer.Category cat = cats.get(texCat);

        int lx1 = cx1, lx2 = cx1 + 150;
        Gfx.glass(g, lx1, y1, lx2, cy2, 8, Gfx.CARD, Gfx.STROKE_SOFT);
        g.enableScissor(lx1, y1 + 3, lx2, cy2 - 3);
        clipY1 = y1 + 3;
        clipY2 = cy2 - 3;
        int y = y1 + 6 - listScroll;
        String group = "";
        for (int i = 0; i < cats.size(); i++) {
            TextureMixer.Category c = cats.get(i);
            if (!c.group().equals(group)) {
                group = c.group();
                Gfx.small(g, group.toUpperCase(Locale.ROOT), lx1 + 8, y + 3, Gfx.ACCENT);
                y += 13;
            }
            boolean sel = i == texCat;
            boolean hover = in(mx, my, lx1 + 4, y, lx2 - 4, y + 20) && inClip(my);
            if (sel || hover) Gfx.round(g, lx1 + 4, y, lx2 - 4, y + 20, 5, sel ? Gfx.ACCENT_BG : Gfx.CARD_HOVER);
            if (sel) Gfx.outline(g, lx1 + 4, y, lx2 - 4, y + 20, 5, Gfx.alpha(Gfx.ACCENT, 0.6f));
            g.renderItem(c.stack(), lx1 + 7, y + 2);
            Gfx.text(g, Gfx.clip(c.name(), 70), lx1 + 27, y + 6, Gfx.TEXT);
            String s = TextureMixer.selected(c);
            String badge = s.equals("vanilla") ? "Vanilla" : s.equals("frog") || s.startsWith("sun:") ? "Frog" : s.startsWith("fx:") ? "Slyrex" : s.startsWith("tint:") || s.startsWith("grad:") ? "Color" : "Pack";
            int bw = Gfx.smallWidth(badge) + 8;
            Gfx.pill(g, lx2 - 8 - bw, y + 5, lx2 - 8, y + 15, s.equals("vanilla") ? 0x30FFFFFF : Gfx.ACCENT_BG);
            Gfx.small(g, badge, lx2 - 4 - bw, y + 7, s.equals("vanilla") ? Gfx.MUTED : Gfx.ACCENT);
            final int idx = i;
            addHit(lx1 + 4, y, lx2 - 4, y + 20, () -> {
                texCat = idx;
                gridScroll = 0;
            });
            y += 22;
        }
        listMax = Math.max(0, y + listScroll - y1 - (cy2 - y1) + 6);
        g.disableScissor();
        clipY1 = clipY2 = -1;
        scrollbar(g, lx2 - 5, y1 + 4, cy2 - 4, listScroll, listMax);

        int rx1 = cx2 - 150, rx2 = cx2;
        String sel = TextureMixer.selected(cat);
        Gfx.glass(g, rx1, y1, rx2, y1 + 90, 8, 0x50000000, Gfx.STROKE_SOFT);
        TextureMixer.Preview pv = TextureMixer.preview(cat, sel);
        if (pv != null) {
            g.blit(RenderPipelines.GUI_TEXTURED, pv.id(), (rx1 + rx2) / 2 - 32, y1 + 8, 0, 0, 64, 64, pv.w(), pv.h(), pv.w(), pv.h());
        } else {
            g.pose().pushMatrix();
            g.pose().translate((rx1 + rx2) / 2f - 24, y1 + 16);
            g.pose().scale(3f, 3f);
            g.renderItem(cat.stack(), 0, 0);
            g.pose().popMatrix();
        }
        Gfx.textCentered(g, Gfx.clip(styleName(cat, sel), rx2 - rx1 - 10), (rx1 + rx2) / 2, y1 + 76, Gfx.TEXT);
        int by = y1 + 96;
        String applyLabel = TextureMixer.building() ? "Applying …" : TextureMixer.pending() ? "Apply changes ⏎" : "Applied - rebuild";
        primaryButton(g, rx1, by, rx2 - rx1, 20, applyLabel, mx, my, TextureMixer::buildAsync);
        if (TextureMixer.pending() && !TextureMixer.building()) {
            Gfx.circle(g, rx2 - 6, by + 4, 3, Gfx.GOLD);
        }
        by += 24;
        int hw = (rx2 - rx1 - 4) / 2;
        button(g, rx1, by, hw, 18, "Reset all", mx, my, TextureMixer::resetAll);
        button(g, rx1 + hw + 4, by, hw, 18, "Folder", mx, my, () -> {
            if (minecraft != null) Util.getPlatform().openPath(minecraft.getResourcePackDirectory());
        });
        by += 22;
        button(g, rx1, by, hw, 18, "Rescan", mx, my, TextureMixer::scanAsync);
        button(g, rx1 + hw + 4, by, hw, 18, "Remove dupes", mx, my, TextureMixer::removeDuplicatePacksAsync);
        by += 24;
        g.enableScissor(rx1, by, rx2, cy2);
        by = Gfx.wrap(g, TextureMixer.status(), rx1 + 2, by, rx2 - rx1 - 4, Gfx.ACCENT);
        Gfx.wrap(g, "Pick a style for each item. Changes are applied when you press Apply or close the menu.",
                rx1 + 2, by + 4, rx2 - rx1 - 4, Gfx.DIM);
        g.disableScissor();

        int mx1 = lx2 + 10, mx2 = rx1 - 10;
        Gfx.big(g, cat.name(), mx1, y1 + 2, 1.35f, Gfx.TEXT);
        List<TextureMixer.Style> all = TextureMixer.styles(cat);
        List<TextureMixer.Style> styles = new ArrayList<>();
        for (TextureMixer.Style st : all) {
            boolean keep = switch (styleFilter) {
                case 1 -> st.badge().equals("Slyrex");
                case 2 -> st.badge().equals("Frosch");
                case 3 -> st.badge().equals("Your pack");
                default -> true;
            };
            if (keep || st.id().equals("vanilla")) styles.add(st);
        }
        String count = all.size() + " styles";
        Gfx.small(g, count, mx2 - Gfx.smallWidth(count), y1 + 6, Gfx.MUTED);
        int fx = mx1;
        String[] filters = {"All", "Slyrex", "Frosch", "Packs"};
        for (int i = 0; i < filters.length; i++) {
            final int idx = i;
            fx = chip(g, fx, y1 + 17, filters[i], styleFilter == i, mx, my, () -> {
                styleFilter = idx;
                gridScroll = 0;
            });
        }
        int gy1 = y1 + 38;
        g.enableScissor(mx1 - 2, gy1, mx2 + 2, cy2);
        clipY1 = gy1;
        clipY2 = cy2;
        int cols = Math.max(2, (mx2 - mx1 + 6) / 62);
        int tw = (mx2 - mx1 - 6 * (cols - 1)) / cols;
        int th = 70;
        int gy = gy1 + 2 - gridScroll;
        for (int i = 0; i < styles.size(); i++) {
            TextureMixer.Style st = styles.get(i);
            int tx = mx1 + (i % cols) * (tw + 6);
            int ty = gy + (i / cols) * (th + 6);
            if (ty > cy2 || ty + th < gy1) continue;
            boolean isSel = st.id().equals(sel);
            boolean hover = in(mx, my, tx, ty, tx + tw, ty + th) && inClip(my);
            float a = Gfx.anim("style:" + i, hover ? 1f : 0f);
            Gfx.round(g, tx, ty, tx + tw, ty + th, 7, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
            Gfx.outline(g, tx, ty, tx + tw, ty + th, 7, isSel ? Gfx.ACCENT : Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.STROKE, a));
            String badge = st.badge();
            int bw = Gfx.smallWidth(badge) + 8;
            Gfx.pill(g, tx + 4, ty + 4, tx + 4 + bw, ty + 13, badge.equals("Minecraft") ? 0x40FFFFFF : badge.equals("Frosch") ? Gfx.ACCENT_BG
                    : badge.equals("Slyrex") ? 0x50B57FFF : 0x40FFD166);
            Gfx.small(g, badge, tx + 8, ty + 6, badge.equals("Your pack") ? Gfx.GOLD : badge.equals("Frosch") ? Gfx.ACCENT
                    : badge.equals("Slyrex") ? 0xFFE4D1FF : Gfx.MUTED);
            TextureMixer.Preview p = TextureMixer.preview(cat, st.id());
            if (p != null) {
                g.blit(RenderPipelines.GUI_TEXTURED, p.id(), tx + tw / 2 - 16, ty + 16, 0, 0, 32, 32, p.w(), p.h(), p.w(), p.h());
            } else {
                g.renderItem(cat.stack(), tx + tw / 2 - 8, ty + 24);
            }
            Gfx.small(g, Gfx.clip(st.name(), Math.round((tw - 10) / 0.78f)), tx + 5, ty + th - 11, Gfx.TEXT);
            if (isSel) {
                Gfx.circle(g, tx + tw - 9, ty + 9, 5, Gfx.ACCENT);
                Gfx.small(g, "✓", tx + tw - 11, ty + 6, 0xFF06210F);
            }
            addHit(tx, ty, tx + tw, ty + th, () -> TextureMixer.select(cat, st.id()));
        }
        int rows = (styles.size() + cols - 1) / cols;
        gridMax = Math.max(0, rows * (th + 6) + 4 - (cy2 - gy1));
        g.disableScissor();
        clipY1 = clipY2 = -1;
        scrollbar(g, mx2 + 4, gy1, cy2, gridScroll, gridMax);
    }

    private void renderOnline(GuiGraphics g, int y1, int mx, int my, float delta) {
        field(g, input, cx1, y1, cw() - 196);
        if (input != null) input.render(g, mx, my, delta);
        primaryButton(g, cx2 - 190, y1, 90, 18, "Search", mx, my, () -> {
            gridScroll = 0;
            PackBrowser.search(onlineQuery, false);
        });
        button(g, cx2 - 96, y1, 96, 18, "Popular PvP", mx, my, () -> {
            onlineQuery = "";
            gridScroll = 0;
            if (input != null) input.setValue("");
            PackBrowser.search("", true);
        });
        int y = y1 + 22;
        Gfx.small(g, (PackBrowser.loading ? "Loading … " : "") + PackBrowser.status
                + " · from modrinth.com · saved to your resourcepacks folder", cx1 + 2, y + 1, Gfx.DIM);
        y += 12;
        int gy1 = y;
        g.enableScissor(cx1 - 2, gy1, cx2 + 2, cy2);
        clipY1 = gy1;
        clipY2 = cy2;
        int cols = 2, gap = 6, th = 46;
        int tw = (cw() - gap) / cols;
        List<PackBrowser.Hit> results = PackBrowser.RESULTS;
        int gy = gy1 + 2 - gridScroll;
        for (int i = 0; i < results.size(); i++) {
            PackBrowser.Hit h = results.get(i);
            int tx = cx1 + (i % cols) * (tw + gap);
            int ty = gy + (i / cols) * (th + gap);
            if (ty > cy2 || ty + th < gy1) continue;
            boolean hover = in(mx, my, tx, ty, tx + tw, ty + th) && inClip(my);
            Gfx.round(g, tx, ty, tx + tw, ty + th, 7, hover ? Gfx.CARD_HOVER : Gfx.CARD);
            Gfx.outline(g, tx, ty, tx + tw, ty + th, 7, Gfx.STROKE_SOFT);
            Gfx.round(g, tx + 5, ty + 5, tx + 41, ty + 41, 6, 0x40000000);
            if (h.icon != null) {
                g.blit(RenderPipelines.GUI_TEXTURED, h.icon, tx + 7, ty + 7, 0, 0, 32, 32, 32, 32, 32, 32);
            } else {
                g.renderItem(new ItemStack(Items.PAINTING), tx + 15, ty + 15);
            }
            int textW = tw - 48 - 78;
            Gfx.bold(g, Gfx.clip(h.title, textW), tx + 46, ty + 6, Gfx.TEXT);
            Gfx.small(g, Gfx.clip("by " + h.author + " · " + Money.fmt(h.downloads).replace("$", "") + " downloads",
                    Math.round(textW / 0.78f)), tx + 46, ty + 18, Gfx.MUTED);
            Gfx.small(g, Gfx.clip(h.description, Math.round(textW / 0.78f)), tx + 46, ty + 29, Gfx.DIM);
            String st = h.state;
            int bx = tx + tw - 76;
            if (st.isEmpty() || st.equals("Failed")) {
                primaryButton(g, bx, ty + 14, 70, 18, st.isEmpty() ? "Download" : "Retry", mx, my, () -> PackBrowser.download(h));
            } else {
                Gfx.small(g, st, bx + 35 - Gfx.smallWidth(st) / 2, ty + 19, st.startsWith("Installed") ? Gfx.ACCENT : Gfx.MUTED);
            }
        }
        int rows = (results.size() + cols - 1) / cols;
        gridMax = Math.max(0, rows * (th + gap) + 4 - (cy2 - gy1));
        g.disableScissor();
        clipY1 = clipY2 = -1;
        scrollbar(g, cx2 + 4, gy1, cy2, gridScroll, gridMax);
    }

    private String styleName(TextureMixer.Category cat, String id) {
        for (TextureMixer.Style s : TextureMixer.styles(cat)) if (s.id().equals(id)) return s.name();
        return "Vanilla";
    }

    // =====================================================================
    // Widgets
    // =====================================================================

    private int section(GuiGraphics g, int x, int y, int w, String title) {
        String t = title.toUpperCase(Locale.ROOT);
        Gfx.small(g, t, x + 2, y + 3, Gfx.ACCENT);
        g.fill(x + Gfx.smallWidth(t) + 8, y + 6, x + w, y + 7, Gfx.STROKE_SOFT);
        return y + 14;
    }

    private void row(GuiGraphics g, int x, int y, int w, int mx, int my) {
        boolean hover = in(mx, my, x, y, x + w, y + 20) && inClip(my);
        Gfx.round(g, x, y, x + w, y + 20, 6, hover ? Gfx.CARD_HOVER : Gfx.CARD);
        Gfx.outline(g, x, y, x + w, y + 20, 6, Gfx.STROKE_SOFT);
    }

    private int toggle(GuiGraphics g, int x, int y, int w, String label, boolean value, Consumer<Boolean> setter, int mx, int my) {
        row(g, x, y, w, mx, my);
        Gfx.text(g, Gfx.clip(label, w - 46), x + 10, y + 6, Gfx.TEXT);
        float a = Gfx.anim("tg:" + label + x, value ? 1f : 0f);
        int sx = x + w - 30;
        Gfx.pill(g, sx, y + 5, sx + 22, y + 15, Gfx.lerpColor(0x50FFFFFF, Gfx.ACCENT, a));
        Gfx.circle(g, Math.round(sx + 5 + 12 * a), y + 10, 4, 0xFFFFFFFF);
        addHit(x, y, x + w, y + 20, () -> {
            setter.accept(!value);
            FroschConfig.save();
        });
        return y + 23;
    }

    private int cycle(GuiGraphics g, int x, int y, int w, String label, String value, Runnable next, int mx, int my) {
        row(g, x, y, w, mx, my);
        Gfx.text(g, label, x + 10, y + 6, Gfx.TEXT);
        int bw = Math.max(64, Gfx.width(value) + 24);
        int bx = x + w - bw - 4;
        boolean hover = in(mx, my, bx, y + 3, bx + bw, y + 17);
        Gfx.pill(g, bx, y + 3, bx + bw, y + 17, hover ? Gfx.ACCENT_BG : 0x30FFFFFF);
        Gfx.text(g, value, bx + 8, y + 6, hover ? Gfx.ACCENT : Gfx.TEXT);
        Gfx.text(g, "›", bx + bw - 10, y + 6, Gfx.DIM);
        addHit(x, y, x + w, y + 20, () -> {
            next.run();
            FroschConfig.save();
        });
        return y + 23;
    }

    private int stepper(GuiGraphics g, int x, int y, int w, String label, int value, int min, int max, IntConsumer set, int mx, int my) {
        row(g, x, y, w, mx, my);
        Gfx.text(g, label, x + 10, y + 6, Gfx.TEXT);
        int bx = x + w - 70;
        circleButton(g, bx, y + 3, 14, "−", mx, my, () -> {
            set.accept(Math.max(min, value - 1));
            FroschConfig.save();
        });
        String v = String.valueOf(value);
        Gfx.bold(g, v, bx + 35 - Gfx.widthBold(v) / 2, y + 6, Gfx.ACCENT);
        circleButton(g, bx + 52, y + 3, 14, "+", mx, my, () -> {
            set.accept(Math.min(max, value + 1));
            FroschConfig.save();
        });
        return y + 23;
    }

    private int slider(GuiGraphics g, int x, int y, int w, String label, int value, IntConsumer set, int mx, int my) {
        row(g, x, y, w, mx, my);
        Gfx.text(g, label, x + 10, y + 6, Gfx.TEXT);
        int lw = Math.min(130, w / 3);
        int bx = x + lw;
        int bw = w - lw - 50;
        Gfx.pill(g, bx, y + 8, bx + bw, y + 12, 0x40FFFFFF);
        Gfx.pill(g, bx, y + 8, bx + Math.max(4, bw * value / 100), y + 12, Gfx.ACCENT);
        Gfx.circle(g, bx + bw * value / 100, y + 10, 5, 0xFFFFFFFF);
        String v = value + " %";
        Gfx.text(g, v, x + w - 10 - Gfx.width(v), y + 6, value < 100 ? Gfx.ACCENT : Gfx.MUTED);
        addHit(bx - 6, y, bx + bw + 6, y + 20, () -> {
            set.accept((int) Math.round(Math.max(0, Math.min(1, (clickX - bx) / bw)) * 20) * 5);
            FroschConfig.save();
        });
        return y + 23;
    }

    private int chip(GuiGraphics g, int x, int y, String label, boolean active, int mx, int my, Runnable action) {
        int w = Gfx.width(label) + 16;
        boolean hover = in(mx, my, x, y, x + w, y + 16);
        Gfx.pill(g, x, y, x + w, y + 16, active ? Gfx.ACCENT : hover ? Gfx.CARD_HOVER : Gfx.CARD);
        Gfx.text(g, label, x + 8, y + 4, active ? 0xFF06210F : Gfx.TEXT);
        addHit(x, y, x + w, y + 16, action);
        return x + w + 5;
    }

    private int chipButton(GuiGraphics g, int x, int y, String label, int mx, int my, Runnable action) {
        int w = Gfx.width(label) + 14;
        boolean hover = in(mx, my, x, y, x + w, y + 15);
        Gfx.round(g, x, y, x + w, y + 15, 5, hover ? Gfx.CARD_HOVER : 0x20FFFFFF);
        Gfx.outline(g, x, y, x + w, y + 15, 5, Gfx.STROKE_SOFT);
        Gfx.text(g, label, x + 7, y + 4, hover ? Gfx.TEXT : Gfx.MUTED);
        addHit(x, y, x + w, y + 15, action);
        return x + w + 5;
    }

    private void button(GuiGraphics g, int x, int y, int w, int h, String label, int mx, int my, Runnable action) {
        boolean hover = in(mx, my, x, y, x + w, y + h) && inClip(my);
        float a = Gfx.anim("btn:" + label + x + "," + y, hover ? 1f : 0f);
        Gfx.round(g, x, y, x + w, y + h, 6, Gfx.lerpColor(0x30FFFFFF, 0x50FFFFFF, a));
        Gfx.outline(g, x, y, x + w, y + h, 6, Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.STROKE, a));
        Gfx.textCentered(g, Gfx.clip(label, w - 6), x + w / 2, y + (h - 8) / 2 + 1, Gfx.TEXT);
        addHitFront(x, y, x + w, y + h, action);
    }

    private void primaryButton(GuiGraphics g, int x, int y, int w, int h, String label, int mx, int my, Runnable action) {
        boolean hover = in(mx, my, x, y, x + w, y + h) && inClip(my);
        float a = Gfx.anim("pbtn:" + label + x + "," + y, hover ? 1f : 0f);
        Gfx.round(g, x, y, x + w, y + h, 6, Gfx.lerpColor(0xE04ADE80, 0xFF6BF0A0, a));
        String l = Gfx.clip(label, w - 8);
        g.drawString(font, Gfx.b(l), x + w / 2 - Gfx.widthBold(l) / 2, y + (h - 8) / 2 + 1, 0xFF06210F, false);
        addHitFront(x, y, x + w, y + h, action);
    }

    private void circleButton(GuiGraphics g, int x, int y, int size, String label, int mx, int my, Runnable action) {
        boolean hover = in(mx, my, x, y, x + size, y + size);
        Gfx.circle(g, x + size / 2, y + size / 2, size / 2, hover ? Gfx.ACCENT_BG : 0x30FFFFFF);
        Gfx.textCentered(g, label, x + size / 2, y + size / 2 - 4, hover ? Gfx.ACCENT : Gfx.TEXT);
        addHitFront(x, y, x + size, y + size, action);
    }

    private void hoverText(GuiGraphics g, String s, int x, int y, int mx, int my, Runnable action) {
        boolean hover = in(mx, my, x - 2, y - 3, x + Gfx.width(s) + 2, y + 10);
        Gfx.text(g, s, x, y, hover ? Gfx.ACCENT : Gfx.MUTED);
        addHit(x - 2, y - 3, x + Gfx.width(s) + 2, y + 10, action);
    }

    private void addHit(int x1, int y1, int x2, int y2, Runnable action) {
        if (clipY1 >= 0) {
            y1 = Math.max(y1, clipY1);
            y2 = Math.min(y2, clipY2);
            if (y1 >= y2) return;
        }
        hits.add(new Hit(x1, y1, x2, y2, action));
    }

    private void addHitFront(int x1, int y1, int x2, int y2, Runnable action) {
        if (clipY1 >= 0) {
            y1 = Math.max(y1, clipY1);
            y2 = Math.min(y2, clipY2);
            if (y1 >= y2) return;
        }
        hits.add(0, new Hit(x1, y1, x2, y2, action));
    }

    private boolean inClip(int my) {
        return clipY1 < 0 || (my >= clipY1 && my < clipY2);
    }

    private static boolean in(double mx, double my, int x1, int y1, int x2, int y2) {
        return mx >= x1 && mx < x2 && my >= y1 && my < y2;
    }

    // =====================================================================
    // Input
    // =====================================================================

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            clickX = event.x();
            for (Hit h : List.copyOf(hits)) {
                if (h.contains(event.x(), event.y())) {
                    for (EditBox b : boxes) b.setFocused(false);
                    h.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int step = (int) (sy * 20);
        if (page == Module.TEXTURES) {
            if (!texOnline && mx < cx1 + 150) listScroll = Math.max(0, Math.min(listMax, listScroll - step));
            else gridScroll = Math.max(0, Math.min(gridMax, gridScroll - step));
            return true;
        }
        if (contentMax > 0) {
            contentScroll = Math.max(0, Math.min(contentMax, contentScroll - step));
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ESCAPE && page != null) {
            open(null);
            return true;
        }
        boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (enter && page == Module.TEXTURES) {
            if (texOnline) {
                gridScroll = 0;
                PackBrowser.search(onlineQuery, false);
            } else {
                TextureMixer.buildAsync();
            }
            return true;
        }
        if (enter && page != null && ((input != null && input.isFocused()) || (input2 != null && input2.isFocused()))) {
            switch (page) {
                case TODOS -> addTodo();
                case CHAT -> addWord(chatWords());
                case TPA -> addWord(FroschConfig.get().trustedPlayers);
                case EMOTES -> addEmote();
                case KITS -> {
                    String n = input.getValue().trim();
                    if (n.isEmpty()) n = "Kit " + (FroschConfig.get().kits.size() + 1);
                    Kits.saveCurrent(n);
                    input.setValue("");
                }
                case MESSAGES -> {
                    ChatFeatures.Conversation conv = selectedConv == null ? null : ChatFeatures.CONVERSATIONS.get(selectedConv);
                    if (conv != null && !input.getValue().isBlank()) {
                        ChatFeatures.sendPm(conv.name, input.getValue());
                        input.setValue("");
                    }
                }
                case CALC -> {
                    if (!calcError && !calcResult.isEmpty()) {
                        calcHistory.add(calcText + " = " + calcResult);
                        if (calcHistory.size() > 10) calcHistory.remove(0);
                    }
                }
                default -> {
                    return super.keyPressed(event);
                }
            }
            return true;
        }
        if (enter && page == null && !searchText.isBlank()) {
            String q = searchText.trim().toLowerCase(Locale.ROOT);
            for (Module m : Module.values()) {
                if ((m.title + " " + m.sub).toLowerCase(Locale.ROOT).contains(q)) {
                    open(m);
                    return true;
                }
            }
        }
        return super.keyPressed(event);
    }
}
