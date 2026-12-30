package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.phone.PhoneScreen;
import de.slyrex.frosch.feature.ResourcePacks;
import de.slyrex.frosch.feature.TextureMixer;
import de.slyrex.frosch.ui.pages.HomePage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.List;

/**
 * The Frosch menu (Right Shift): a window over the game with a pond at the bottom, or another navigation if the
 * design wants that. Each lily pad is a tab; a tab shows cards, and a card opens into its page.
 */
public class FroschScreen extends Screen {
    /** "3.1" for the jar 3.1.0+mc1.21.11. */
    public static final String VERSION = FabricLoader.getInstance().getModContainer(FroschClient.MOD_ID).orElseThrow()
            .getMetadata().getVersion().getFriendlyString().replaceAll("(\\.0)?\\+.*", "");
    private static final int RADIUS = 14, STRIP = 30;
    /** How one page follows another, see ThemeSettings.change. */
    private static final int SLIDE = 0, FADE = 1, GROW = 2, AT_ONCE = 3;

    /** Remembered while the game runs. */
    private static Tab tab = Tab.HOME;
    private static Module module;

    /** A page and where it belongs. */
    private record Shown(Page page, Tab tab, Module module, Scroll scroll) {
    }

    private final Screen parent;
    private final Pond pond = new Pond();
    private final Bar bar = new Bar();
    /** The open page, and the one before it, which is still there for a moment while it fades away. */
    private Shown now, before;
    /** The menu itself has a mistake, not one of its pages: it closes with the next tick. */
    private boolean broken;
    /** The column with the other pages of the tab: which tab, and which page is marked. */
    private Tab stripTab;
    private int stripAt;

    /** Menu scale and the size of the screen in menu units. */
    private float menuScale = 1;
    private int vw, vh;
    private int left, top, right, bottom, surface, header;
    /** Left edge of the pages (behind the bar, if there is one), and their lowest y. */
    private int inner, floor;

    /** The menu that was closed last, and when. */
    private static FroschScreen closing;
    private static long closedAt;

    private final long openedAt = Anim.now();
    /** How much of the menu is there: it grows to 1 when it opens. */
    private float open;
    /** When the page changed, from which side it comes in, and the card it grows out of. */
    private long changedAt = openedAt;
    private int side;
    private float[] card;

    public FroschScreen() {
        this(null);
    }

    public FroschScreen(Screen parent) {
        super(Component.literal("Frosch Mod"));
        this.parent = parent;
        Ui.reset();
        PixelType.check();
    }

    /** Opens the menu on a page. */
    public static FroschScreen at(Module m, Screen parent) {
        tab = m.tab;
        module = m;
        return new FroschScreen(parent);
    }

    // ---------- navigation ----------

    private void show(int side, float[] card) {
        Page page;
        try {
            page = module != null ? module.create() : tab == Tab.HOME ? new HomePage() : new CategoryPage(tab);
        } catch (RuntimeException | LinkageError e) {
            // one page that is broken must not end the game
            FroschClient.LOG.error("The page {} does not open", module == null ? tab : module, e);
            module = null;
            page = new CategoryPage(tab);
        }
        page.attach(this);
        before = now;
        now = new Shown(page, tab, module, new Scroll());
        Ui.closePopup();
        Ui.focus(null);
        this.side = side;
        this.card = card;
        changedAt = Anim.now();
        if (module != null) module.seen();
    }

    public void open(Tab t) {
        if (t == tab && module == null) return;
        int from = tab.ordinal();
        tab = t;
        module = null;
        show(Integer.compare(t.ordinal(), from), null);
    }

    public void open(Module m) {
        if (phone(m)) return;
        int from = tab.ordinal();
        boolean same = tab == m.tab;
        tab = m.tab;
        module = m;
        show(same ? 1 : Integer.compare(m.tab.ordinal(), from), null);
    }

    /** The phone is no page. True if it was opened. */
    public static boolean phone(Module m) {
        if (m != Module.PHONE) return false;
        m.seen();
        PhoneScreen.open();
        return true;
    }

    /** Opens a page that grows out of a card. */
    void openFrom(Module m, float x1, float y1, float x2, float y2) {
        if (phone(m)) return;
        tab = m.tab;
        module = m;
        show(0, new float[]{x1, y1, x2, y2});
    }

    /** One level up. False when the menu is already at the top. */
    private boolean back() {
        if (module == null) return false;
        module = null;
        show(0, null);
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        if (broken) onClose();
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        super.removed();
        Ui.reset();
        closing = this;
        closedAt = Anim.now();
        FroschConfig.save();
        // never lose a choice: apply pack switches and texture changes when the menu closes
        ResourcePacks.applyPending();
        TextureMixer.applyIfPending();
    }

    /** No part of the menu gets the focus by itself, so the menu key can close the menu again. */
    @Override
    protected void setInitialFocus() {
    }

    // ---------- layout ----------

    @Override
    protected void init() {
        minecraft.textInputManager().startTextInput(this);
        layout();
        if (now == null) show(0, null);
    }

    /** Places the window. This happens in every frame, because the design can change its size and where the tabs are. */
    private void layout() {
        Theme t = Gfx.theme();
        boolean tabs = t.navigation == Theme.TABS, side = t.navigation == Theme.SIDE;
        menuScale = Gfx.menuScale();
        vw = (int) Math.ceil(width / menuScale);
        vh = (int) Math.ceil(height / menuScale);
        int above = tabs ? Bar.TAB + 6 : 0;
        int w = Math.round(Anim.to("windowWidth", Math.min(Theme.WIDTH[t.window], vw - 16), 14)), h = Math.round(Anim.to("windowHeight", Math.min(Theme.HEIGHT[t.window], vh - 14 - above), 14));
        left = (vw - w) / 2;
        top = (vh - h + above) / 2;
        right = left + w;
        bottom = top + h;
        header = h >= 300 ? 42 : 34;
        surface = bottom - (h >= 300 ? 34 : 29);
        inner = left + (side ? (w >= 560 ? Bar.WIDE : Bar.NARROW) + 4 : 0);
        floor = t.navigation == Theme.POND ? surface - 22 : bottom - 10;
        pond.layout(left + 0.5f, right - 0.5f, surface, bottom - 0.5f, RADIUS * t.round);
    }

    @Override
    protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {
        if (Gfx.theme().blur) super.extractBlurredBackground(graphics);
    }

    /** Minecraft's own dark layer; at 0 percent the game stays as bright as it is. */
    @Override
    protected void extractMenuBackground(GuiGraphicsExtractor graphics) {
        if (Gfx.theme().darkness > 0) super.extractMenuBackground(graphics);
    }

    // ---------- drawing ----------

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        Typing.listen(this, true);
        open = Anim.out(FroschConfig.get().uiAnimations ? (Anim.now() - openedAt) / 3e8f * Anim.speed() : 1);
        draw(graphics, open);
    }

    /** HUD hook: the menu that was just closed fades away while the game already goes on. */
    static void fadeOut(GuiGraphicsExtractor graphics) {
        if (closing == null) return;
        float t = FroschConfig.get().uiAnimations ? (Anim.now() - closedAt) / 1.6e8f * Anim.speed() : 1;
        if (t < 1) {
            boolean only = Ui.onlyPicture(true);
            closing.draw(graphics, closing.open * (1 - Anim.out(t)));
            Ui.onlyPicture(only);
        } else closing = null;
    }

    private void draw(GuiGraphicsExtractor graphics, float open) {
        if (broken) return;
        try {
            paint(graphics, open);
        } catch (RuntimeException | LinkageError e) {
            // a mistake must not end the game: the page is closed
            FroschClient.LOG.error("The page {} has a mistake", module == null ? tab : module, e);
            Ui.onlyPicture(false);
            broken = module == null;
            module = null;
            if (broken) tab = Tab.HOME;
            else show(0, null);
            before = null;
            Toasts.show("This page was closed", "It has a mistake. Everything else goes on.", null);
        }
    }

    private void paint(GuiGraphicsExtractor graphics, float open) {
        Designs.check();
        layout();
        Theme t = Gfx.theme();
        graphics.pose().pushMatrix();
        graphics.pose().scale(menuScale, menuScale);
        Gfx.begin(graphics, menuScale);
        Ui.begin(Ui.mouseX(menuScale), Ui.mouseY(menuScale), vw, vh);
        float dark = t.darkness / 50f;
        Gfx.fill(0, 0, vw, vh, Gfx.alpha(0xFF000000, Math.min(1, 0.28f * dark) * open), Gfx.alpha(0xFF000000, Math.min(1, 0.56f * dark) * open));
        // what is behind a solid window does not have to be drawn
        float[] hole = t.opacity > 88 ? new float[]{left, top, right, bottom} : null;
        Backdrop.draw(t.backdrop, Math.round(t.amount * 0.52f), 0, 0, vw, vh, 1, open, hole);

        float old = Gfx.fade(open);
        Gfx.push();
        if (open < 1) {
            Gfx.move(0, (1 - open) * 14);
            Gfx.zoom(0.95f + 0.05f * open, vw / 2f, vh / 2f);
        }
        Gfx.shadow(left, top + 5, right, bottom + 5, RADIUS, 26, 0x80000000);
        Gfx.window(left, top, right, bottom, RADIUS);
        if (t.navigation == Theme.POND) Gfx.glow((left + right) / 2f, surface, (right - left) * 0.42f, 60, Gfx.alpha(Gfx.ACCENT, 0.07f));
        drawContent();
        drawHeader();
        if (t.navigation == Theme.POND) pond.draw(tab, this::open);
        else if (t.navigation == Theme.SIDE) bar.side(left + 6, top + 6, inner, bottom - 6, tab, this::open);
        Gfx.outline(left, top, right, bottom, RADIUS, Gfx.STROKE);
        if (t.navigation == Theme.TABS) bar.tabs(left, right, top, tab, this::open);
        Gfx.pop();
        Gfx.unfade(old);
        SecretLook.party(0, 0, vw, vh);

        Ui.end();
        Gfx.end();
        graphics.pose().popMatrix();
    }

    /** How far the change to a new page is, 0 to 1. */
    private float pageTime(float millis) {
        if (!FroschConfig.get().uiAnimations || Gfx.theme().change == AT_ONCE) return 1;
        return Anim.clamp((Anim.now() - changedAt) / 1e6f * Anim.speed() / millis);
    }

    private void drawHeader() {
        int y = top + (header - 20) / 2 + 1, end = right - 12;
        Ui.iconButton(end - 18, y + 1, 18, Icon.CLOSE, "Close", this::onClose);
        end -= 26;
        boolean wide = right - inner >= 480;
        int sw = wide ? 92 : 18;
        if (wide) {
            float a = Anim.on(Anim.id("searchBar"), Ui.over(end - sw, y + 1, end, y + 19));
            Gfx.pill(end - sw, y + 1, end, y + 19, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
            Icon.SEARCH.draw(end - sw + 11, y + 10, 9, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
            Gfx.text("Search", end - sw + 20, y + 6, Gfx.MUTED);
            Gfx.smallRight("Ctrl F", end - 9, y + 7, Gfx.DIM);
            Ui.hit(end - sw, y + 1, end, y + 19, () -> search(""));
        } else Ui.iconButton(end - 18, y + 1, 18, Icon.SEARCH, "Search (Ctrl+F)", () -> search(""));
        end -= sw + 4;
        Ui.iconButton(end - 18, y + 1, 18, Icon.PHONE, "Frog-Phone", () -> phone(Module.PHONE));
        end -= 24;

        boolean main = module != null && module.main != null;
        float old = Gfx.fade(Anim.to("headerSwitch", main ? 1 : 0, 16));
        if (main) {
            FroschConfig c = FroschConfig.get();
            boolean on = module.main.get(c);
            Module m = module;
            Ui.switchAt(Anim.id("mainSwitch" + m.name()), end - 24, y + 4, on);
            Gfx.smallRight(on ? "On" : "Off", end - 29, y + 7, on ? Gfx.ACCENT : Gfx.MUTED);
            Ui.hit(end - 46, y, end, y + 20, () -> m.main.set(c, !on));
            end -= 54;
        }
        Gfx.unfade(old);

        float back = Anim.to("headerBack", module != null ? 1 : 0, 18);
        if (back > 0.02f) {
            Gfx.fade(back);
            boolean only = Ui.onlyPicture(module == null);
            Ui.iconButton(inner + 8, y + 1, 18, Icon.BACK, "Back (Esc)", this::back);
            Ui.onlyPicture(only);
            Gfx.unfade(old);
        }
        float t = pageTime(240), in = Anim.out(t);
        if (before != null) {
            Gfx.fade(1 - t * 2.5f);
            title(before, y, end, 0);
            Gfx.unfade(old);
        }
        Gfx.fade(in);
        title(now, y, end, Gfx.theme().change == SLIDE ? (1 - in) * 10 * (side == 0 ? -1 : side) : 0);
        Gfx.unfade(old);
    }

    /** Name of a page at the top left. */
    private void title(Shown p, int y, int end, float slide) {
        float x = inner + 16 + slide;
        if (p.module != null) {
            Gfx.item(p.module.stack(), inner + 31, y + 2, 16);
            x += 37;
            Gfx.text(true, 11, p.module.title, x, y - 0.5f, Gfx.TEXT);
            Gfx.small(Gfx.clipSmall(p.module.sub, end - x - 6), x, y + 13.5f, Gfx.MUTED);
        } else if (p.tab == Tab.HOME) {
            x = inner + 16;
            Pal.draw(x - 2, y, 2);
            Gfx.text(true, 13, "Frosch", x + 28, y + 3, Gfx.TEXT);
            float vx = x + 32 + Gfx.measure(true, 13, "Frosch"), w = Gfx.measure(true, Gfx.SMALL, VERSION) + 10;
            Gfx.pill(vx, y + 5, vx + w, y + 16, Gfx.ACCENT_BG);
            Gfx.centered(true, Gfx.SMALL, VERSION, vx + w / 2, y + 7.5f, Gfx.ACCENT);
        } else {
            Gfx.text(true, 13, p.tab.title, x, y - 2.5f, Gfx.TEXT);
            Gfx.small(Gfx.clipSmall(p.tab.sub, end - x - 6), x, y + 14, Gfx.MUTED);
        }
    }

    /** True if the other pages of the tab are shown next to a page. */
    private boolean strip(Shown p) {
        return p.module != null && right - inner >= 420 && Module.of(p.tab).size() > 1;
    }

    private void drawContent() {
        int cx1 = pageLeft(now), cx2 = right - 16, cy1 = top + header + 2, cy2 = floor, change = Gfx.theme().change;
        float mx = (cx1 + cx2) / 2f, my = (cy1 + cy2) / 2f;
        boolean strip = strip(now);
        if (strip) {
            stripTab = tab;
            stripAt = Module.of(tab).indexOf(module);
        }
        float stripIn = Anim.to("strip", strip ? 1 : 0, 18), old = Gfx.fade(stripIn);
        boolean only = Ui.onlyPicture(!strip);
        if (stripTab != null && stripIn > 0.02f) siblings(inner + 8, cy1, cy2);
        Ui.onlyPicture(only);
        Gfx.unfade(old);

        float t = pageTime(card != null ? 340 : 240), in = Anim.out(t);
        if (t >= 0.4f) before = null;
        if (before != null) {
            Gfx.fade(1 - t * 2.5f);
            only = Ui.onlyPicture(true);
            Gfx.push();
            if (change == SLIDE) Gfx.move(-24 * in * side, 0);
            else if (change == GROW) Gfx.zoom(1 + 0.08f * in, mx, my);
            drawPage(before);
            Gfx.pop();
            Ui.onlyPicture(only);
            Gfx.unfade(old);
        }
        Gfx.fade(card != null ? (t - 0.25f) / 0.6f : in);
        Gfx.push();
        if (card != null && change != FADE && t < 1) {
            // the card grows into the page
            float k = Anim.inOut(t), show = Gfx.fade(1);
            Gfx.unfade(old);
            Gfx.round(Anim.lerp(card[0], cx1 - 6, k), Anim.lerp(card[1], cy1 - 4, k), Anim.lerp(card[2], cx2 + 6, k), Anim.lerp(card[3], cy2 + 4, k), 10,
                    Gfx.alpha(Gfx.CARD_HOVER, 1 - k * k));
            Gfx.unfade(show);
        } else if (t < 1) {
            if (change == GROW) Gfx.zoom(0.9f + 0.1f * in, mx, my);
            else if (change == SLIDE && side != 0) Gfx.move((1 - in) * 24 * side, 0);
            else if (change == SLIDE) Gfx.zoom(1.03f - 0.03f * in, mx, my);
        }
        drawPage(now);
        Gfx.pop();
        Gfx.unfade(old);
    }

    private int pageLeft(Shown p) {
        return inner + (strip(p) ? STRIP + 14 : 16);
    }

    private void drawPage(Shown p) {
        int x1 = pageLeft(p), x2 = right - 16, y1 = top + header + 2, y2 = floor;
        p.page.area(x1, x2, y1, y2);
        Finder.page(p.module);
        if (p.page.fixedLayout()) {
            p.page.render(y1);
        } else {
            int start = p.scroll.begin(x1 - 6, y1 - 4, x2 + 6, y2 + 2) + 4, end = p.page.render(start);
            Ui.found(p.scroll);
            p.scroll.end(start - 4, end + 6);
        }
        Finder.page(null);
    }

    /** Icons of the other pages in this tab. */
    private void siblings(int x, int y1, int y2) {
        List<Module> mods = Module.of(stripTab);
        float step = Math.min(26, (y2 - y1) / (float) mods.size()), size = Math.min(24, step - 1);
        float at = y1 + step * Anim.to("strip" + stripTab.name(), stripAt, 16);
        Gfx.round(x, y1 - 2, x + STRIP - 4, y1 + mods.size() * step + 1, 8, Gfx.CARD);
        Gfx.round(x + 1, at, x + STRIP - 5, at + size, 7, Gfx.ACCENT_BG);
        Gfx.pill(x - 1, at + size / 2 - 5, x + 1, at + size / 2 + 5, Gfx.ACCENT);
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            float y = y1 + i * step, cx = x + STRIP / 2f - 2;
            boolean hover = Ui.over(x, y, x + STRIP - 4, y + step);
            float grow = Anim.spring(Anim.id("sibling" + m.name()), hover ? 1.2f : 1, 420, 17), is = Math.min(14, size - 4) * grow;
            Gfx.item(m.stack(), cx - is / 2, y + size / 2 - is / 2, is);
            if (hover) Ui.tooltip(m.title);
            Ui.hit(x, y, x + STRIP - 4, y + step, () -> {
                if (m != module) {
                    int from = mods.indexOf(module);
                    open(m);
                    side = i(from, mods.indexOf(m));
                }
            });
        }
    }

    private static int i(int from, int to) {
        return to > from ? 1 : -1;
    }

    private void search(String start) {
        Ui.popup(new SearchPopup(this, start), (vw - 236) / 2f, top + 34);
    }

    // ---------- input ----------

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        float x = (float) (event.x() / menuScale), y = (float) (event.y() / menuScale);
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) Ui.click(x, y, false);
        else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) Ui.click(x, y, true);
        else if (event.button() == InputConstants.MOUSE_BUTTON_LEFT + 3) back();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return Ui.dragTo((float) (event.x() / menuScale), (float) (event.y() / menuScale));
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        Ui.release();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        return Ui.wheel(mx / menuScale, my / menuScale, sy);
    }

    /** While a text field is in use, the game and other mods must not take the keys for themselves. */
    @Override
    public GuiEventListener getFocused() {
        return Typing.focus(super.getFocused());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (event.isEscape()) {
            if (Ui.popupOpen()) Ui.closePopup();
            else if (!back()) onClose();
            return true;
        }
        if (Ui.popupKey(event)) return true;
        TextField focus = Ui.focus();
        if (focus != null && focus.key(event)) return true;
        if (event.hasControlDownWithQuirk() && key == InputConstants.KEY_F) {
            search("");
            return true;
        }
        if (key == InputConstants.KEY_TAB) {
            Ui.nextField(event.hasShiftDown());
            return true;
        }
        if (event.isConfirmation()) return now.page.enter();
        if (focus == null && FroschClient.openKey() != null && FroschClient.openKey().matches(event)) {
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public void onFilesDrop(List<Path> files) {
        if (now == null || !now.page.files(files)) super.onFilesDrop(files);
    }

    /** Letters go to the text field. Without one, typing starts the search. */
    @Override
    public boolean charTyped(CharacterEvent event) {
        TextField focus = Ui.focus();
        if (focus != null) return focus.typed(event.codepoint());
        if (!Character.isLetterOrDigit(event.codepoint()) || Ui.popupOpen()) return false;
        search(Character.toString(event.codepoint()));
        return true;
    }
}
