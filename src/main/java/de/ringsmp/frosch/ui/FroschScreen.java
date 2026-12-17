package de.ringsmp.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.ringsmp.frosch.FroschClient;
import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.Giveaway;
import de.ringsmp.frosch.feature.ChatFeatures;
import de.ringsmp.frosch.feature.ResourcePacks;
import de.ringsmp.frosch.feature.TextureMixer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The Frosch menu (Right Shift): glass window with a sidebar and one page at a time. */
public class FroschScreen extends Screen {
    public static final String VERSION = "2.2";

    /** Remembered while the game runs. */
    private static Module current = Module.HOME;
    private static String searchText = "";
    private static int sideScroll;
    private static Supplier<PlayerSkin> skinLookup;

    private final Screen parent;
    private Page page;
    private final List<EditBox> boxes = new ArrayList<>();
    private EditBox search;

    private int left, top, winW, winH, sbW;
    private int cx1, cx2, cy1, cy2;
    private int navTop, navBottom, sideMax;
    private int contentScroll, contentMax;
    private boolean firstFrame = true;
    private boolean revealSelected = true, snapSelection = true;
    /** Menu scale and the size of the screen in menu units. */
    private float uiScale = 1f;
    private int vw, vh;

    public FroschScreen() {
        this(null);
    }

    public FroschScreen(Screen parent) {
        super(Component.literal("Frosch Mod"));
        this.parent = parent;
    }

    /** Opens the menu on a page. */
    public static FroschScreen at(Module m, Screen parent) {
        current = m;
        return new FroschScreen(parent);
    }

    // =====================================================================
    // Setup
    // =====================================================================

    /**
     * With a big GUI scale (e.g. "Auto" on 1080p) the menu would be cramped. Then it is drawn one
     * whole scale step smaller, so it stays sharp and has room for two columns.
     */
    private void computeScale() {
        uiScale = 1f;
        if (minecraft == null) return;
        int gs = Math.max(1, minecraft.getWindow().getGuiScale());
        int pw = minecraft.getWindow().getWidth(), ph = minecraft.getWindow().getHeight();
        int e = gs;
        while (e > 2 && (pw / e < 560 || ph / e < 330)) e--;
        uiScale = e / (float) gs;
        vw = (int) Math.ceil(width / uiScale);
        vh = (int) Math.ceil(height / uiScale);
    }

    @Override
    protected void init() {
        vw = width;
        vh = height;
        computeScale();
        winW = Math.min(820, vw - 24);
        winH = Math.min(470, vh - 24);
        left = (vw - winW) / 2;
        top = (vh - winH) / 2;
        sbW = winW >= 700 ? 142 : 122;
        cx1 = left + sbW + 16;
        cx2 = left + winW - 16;
        cy1 = top + 52;
        cy2 = top + winH - 12;
        navTop = top + 66;
        navBottom = top + winH - 44;
        boxes.clear();
        search = box("Search …", 40, s -> searchText = s);
        search.setValue(searchText);
        if (page == null) {
            page = current.create();
            page.attach(this);
            markSeen(current);
        }
        page.area(cx1, cx2, cy1, cy2);
        page.init();
    }

    /** Creates a borderless text box; pages place it with {@link Ui#field}. */
    public EditBox box(String hint, int maxLen, Consumer<String> responder) {
        EditBox b = new EditBox(font, 0, -100, 100, 10, Component.literal(hint));
        b.setMaxLength(maxLen);
        b.setBordered(false);
        b.setTextColor(Gfx.TEXT);
        b.setHint(Gfx.t(hint).withColor(Gfx.DIM));
        b.setResponder(responder);
        b.setVisible(false);
        addWidget(b);
        boxes.add(b);
        return b;
    }

    public void open(Module m) {
        if (page != null) page.close();
        current = m;
        page = m.create();
        page.attach(this);
        contentScroll = 0;
        revealSelected = true;
        markSeen(m);
        Gfx.setAnim("page", 0f);
        rebuildWidgets();
    }

    /** Re-creates the current page (after a theme change). */
    public void reload() {
        open(current);
    }

    private static void markSeen(Module m) {
        FroschConfig c = FroschConfig.get();
        if (m.isNew && !c.seenPages.contains(m.name())) {
            c.seenPages.add(m.name());
            FroschConfig.save();
        }
    }

    public Module current() {
        return current;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        super.removed();
        if (page != null) page.close();
        // never lose a choice: apply pack switches and texture changes when the menu closes
        ResourcePacks.applyPending();
        TextureMixer.applyIfPending();
    }

    // =====================================================================
    // Rendering
    // =====================================================================

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int mx = g.mouseX(), my = g.mouseY();
        float delta = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Ui.begin((int) (mx / uiScale), (int) (my / uiScale));
        for (EditBox b : boxes) if (b != search) b.setVisible(false);
        if (firstFrame) {
            Gfx.setAnim("open", 0f);
            Gfx.setAnim("page", 0f);
            firstFrame = false;
        }
        float open = Gfx.easeOut(Gfx.anim("open", 1f, 7f));
        g.pose().pushMatrix();
        g.pose().scale(uiScale, uiScale);
        g.fill(0, 0, vw, vh, Gfx.alpha(0x58000000, open));
        bubbles(g, open);

        g.pose().pushMatrix();
        g.pose().translate(0, (1 - open) * 12);
        Gfx.shadow(g, left, top, left + winW, top + winH, 12, open);
        Gfx.glass(g, left, top, left + winW, top + winH, 12, Gfx.GLASS, Gfx.STROKE);
        renderSidebar(g, delta);
        renderHeader(g);
        renderContent(g, delta);
        g.pose().popMatrix();

        Ui.renderTooltip(g, vw);
        g.pose().popMatrix();
    }

    /** No text box gets the focus by itself, so the menu key can close the menu again. */
    @Override
    protected void setInitialFocus() {
    }

    /** Slowly rising bubbles behind the window. */
    private void bubbles(GuiGraphicsExtractor g, float open) {
        if (!FroschConfig.get().uiAnimations) return;
        long t = System.currentTimeMillis();
        Random r = new Random(7);
        for (int i = 0; i < 30; i++) {
            float speed = 5 + r.nextFloat() * 13;
            float x = r.nextFloat() * vw;
            float phase = r.nextFloat() * (vh + 40);
            int size = 1 + r.nextInt(3);
            float y = vh + 20 - ((phase + t / 1000f * speed) % (vh + 40));
            float sway = (float) Math.sin(t / 1500.0 + i * 1.7) * 7;
            int alpha = 0x14 + r.nextInt(0x30);
            Gfx.circle(g, Math.round(x + sway), Math.round(y), size, Gfx.alpha((alpha << 24) | (Gfx.ACCENT & 0xFFFFFF), open));
        }
    }

    // ---------- sidebar ----------

    private record NavItem(Module module, Module.Cat header, int y) {
    }

    private List<NavItem> layoutNav() {
        List<NavItem> out = new ArrayList<>();
        String q = searchText.trim().toLowerCase(Locale.ROOT);
        int y = 0;
        if (q.isEmpty() || Module.HOME.matches(q)) {
            out.add(new NavItem(Module.HOME, null, y));
            y += 17;
        }
        for (Module.Cat cat : Module.Cat.values()) {
            List<Module> mods = new ArrayList<>();
            for (Module m : Module.values()) if (m.cat == cat && (q.isEmpty() || m.matches(q))) mods.add(m);
            if (mods.isEmpty()) continue;
            y += 5;
            out.add(new NavItem(null, cat, y));
            y += 13;
            for (Module m : mods) {
                out.add(new NavItem(m, null, y));
                y += 17;
            }
        }
        return out;
    }

    private void renderSidebar(GuiGraphicsExtractor g, float delta) {
        int x1 = left, x2 = left + sbW;
        Gfx.round(g, x1 + 1, top + 1, x2, top + winH - 1, 11, Gfx.PANEL);
        g.fill(x2, top + 12, x2 + 1, top + winH - 12, Gfx.STROKE_SOFT);

        // logo
        FroschTheme.frogAnimated(g, x1 + 12, top + 12, 2);
        Gfx.big(g, "Frosch", x1 + 42, top + 11, 1.2f, Gfx.TEXT);
        int vx = x1 + 44 + Gfx.bigWidth("Frosch", 1.2f);
        Gfx.pill(g, vx, top + 12, vx + Gfx.smallBoldWidth(VERSION) + 9, top + 22, Gfx.ACCENT);
        Gfx.smallBold(g, VERSION, vx + 5, top + 14, Gfx.ON_ACCENT);
        Gfx.small(g, "made by ", x1 + 42, top + 25, Gfx.DIM);
        Gfx.smallBold(g, "Slyrex", x1 + 42 + Gfx.smallWidth("made by "), top + 25, Gfx.ACCENT);

        // search
        int sy = top + 41;
        Gfx.round(g, x1 + 10, sy, x2 - 10, sy + 17, 8, 0x40000000);
        Gfx.outline(g, x1 + 10, sy, x2 - 10, sy + 17, 8, search.isFocused() ? Gfx.alpha(Gfx.ACCENT, 0.8f) : Gfx.STROKE_SOFT);
        Gfx.text(g, "⌕", x1 + 16, sy + 5, Gfx.DIM);
        search.setVisible(true);
        search.setX(x1 + 27);
        search.setY(sy + 5);
        search.setWidth(sbW - 44);
        search.setHeight(10);
        search.extractRenderState(g);

        // navigation
        List<NavItem> items = layoutNav();
        int listH = items.isEmpty() ? 0 : items.get(items.size() - 1).y() + 20;
        sideMax = Math.max(0, listH - (navBottom - navTop));
        if (revealSelected) {
            // scroll the sidebar so the open page can be seen
            revealSelected = false;
            for (NavItem it : items) {
                if (it.module() != current) continue;
                int view = navBottom - navTop;
                if (it.y() - sideScroll < 4) sideScroll = it.y() - 22;
                else if (it.y() + 20 - sideScroll > view) sideScroll = it.y() + 24 - view;
                if (snapSelection) Gfx.setAnim("navSel", it.y());
            }
            snapSelection = false;
        }
        sideScroll = Math.max(0, Math.min(sideScroll, sideMax));
        Ui.clip(g, x1, navTop, x2, navBottom);
        int base = navTop + 2 - sideScroll;
        for (NavItem it : items) {
            if (it.module() == current) {
                float iy = Gfx.anim("navSel", it.y(), 16f);
                int y = Math.round(base + iy);
                Gfx.round(g, x1 + 8, y, x2 - 8, y + 16, 6, Gfx.alpha(Gfx.ACCENT, 0.2f));
                Gfx.pill(g, x1 + 8, y + 3, x1 + 10, y + 13, Gfx.ACCENT);
            }
        }
        if (items.isEmpty()) Gfx.small(g, "Nothing found", x1 + 14, navTop + 6, Gfx.DIM);
        for (NavItem it : items) {
            int y = base + it.y();
            if (y > navBottom || y + 16 < navTop) continue;
            if (it.header() != null) {
                Gfx.smallBold(g, it.header().title.toUpperCase(Locale.ROOT), x1 + 14, y + 2, Gfx.DIM);
                continue;
            }
            Module m = it.module();
            boolean sel = m == current;
            boolean hover = Ui.over(x1 + 8, y, x2 - 8, y + 16);
            float hv = Gfx.anim("nav:" + m.name(), hover && !sel ? 1f : 0f, 18f);
            if (hv > 0.01f) Gfx.round(g, x1 + 8, y, x2 - 8, y + 16, 6, Gfx.alpha(0x20FFFFFF, hv));
            Gfx.item(g, m.stack(), x1 + 14, y + 2, 12);
            int textMax = sbW - 48;
            int badgeW = 0;
            if (m == Module.MESSAGES && ChatFeatures.totalUnread() > 0) {
                String n = String.valueOf(ChatFeatures.totalUnread());
                badgeW = Gfx.smallBoldWidth(n) + 8;
                Gfx.pill(g, x2 - 12 - badgeW, y + 3, x2 - 12, y + 13, Gfx.ACCENT);
                Gfx.smallBold(g, n, x2 - 8 - badgeW, y + 5, Gfx.ON_ACCENT);
            } else if (m.isNew && !FroschConfig.get().seenPages.contains(m.name())) {
                badgeW = Gfx.smallBoldWidth("NEW") + 8;
                Gfx.pill(g, x2 - 12 - badgeW, y + 3, x2 - 12, y + 13, Gfx.GOLD);
                Gfx.smallBold(g, "NEW", x2 - 8 - badgeW, y + 5, 0xFF2A1C00);
            } else {
                Boolean on = m.enabled();
                if (on != null && on) {
                    Gfx.circle(g, x2 - 16, y + 8, 2, Gfx.ACCENT);
                    badgeW = 6; // keep long names clear of the dot
                }
            }
            String label = Gfx.clip(m.title, textMax - badgeW);
            Gfx.text(g, label, x1 + 31, y + 4, sel ? Gfx.TEXT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, hv));
            Ui.hit(x1 + 8, y, x2 - 8, y + 16, () -> {
                if (current != m) open(m);
            });
        }
        Ui.unclip(g);
        Ui.scrollbar(g, x2 - 5, navTop, navBottom, sideScroll, sideMax);

        // profile
        int py = top + winH - 36;
        g.fill(x1 + 10, py - 6, x2 - 10, py - 5, Gfx.STROKE_SOFT);
        PlayerSkin skin = skin();
        if (skin != null) {
            Gfx.round(g, x1 + 11, py + 1, x1 + 31, py + 21, 4, 0x40000000);
            PlayerFaceExtractor.extractRenderState(g, skin, x1 + 13, py + 3, 16);
        }
        String name = minecraft != null ? minecraft.getUser().getName() : "Player";
        Gfx.bold(g, Gfx.clip(name, sbW - 48), x1 + 37, py + 3, Gfx.TEXT);
        String server = serverName();
        Gfx.circle(g, x1 + 39, py + 16, 2, minecraft != null && minecraft.getConnection() != null ? Gfx.ACCENT : Gfx.DIM);
        Gfx.small(g, Gfx.clipSmall(server, sbW - 56), x1 + 44, py + 13, Gfx.MUTED);
    }

    private PlayerSkin skin() {
        if (minecraft == null) return null;
        if (minecraft.player != null) return minecraft.player.getSkin();
        try {
            if (skinLookup == null) skinLookup = minecraft.getSkinManager().createLookup(minecraft.getGameProfile(), false);
            return skinLookup.get();
        } catch (Exception e) {
            return null;
        }
    }

    private String serverName() {
        if (minecraft == null) return "Main menu";
        if (minecraft.hasSingleplayerServer()) return "Singleplayer";
        if (minecraft.getCurrentServer() != null) return minecraft.getCurrentServer().name;
        return "Main menu";
    }

    // ---------- header ----------

    private void renderHeader(GuiGraphicsExtractor g) {
        Module m = current;
        Gfx.big(g, m.title, cx1, top + 13, 1.4f, Gfx.TEXT);
        String sub = m == Module.HOME ? "Welcome back, " + (minecraft != null ? minecraft.getUser().getName() : "Frosch") + "!" : m.sub;
        Gfx.small(g, sub, cx1, top + 29, Gfx.MUTED);

        int rx = cx2;
        Ui.circleButton(g, rx - 16, top + 12, 16, "×", this::onClose);
        rx -= 24;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next = Giveaway.nextDraw(now);
        if (next != null && m != Module.GIVEAWAY && m != Module.HOME) {
            String gw = FroschConfig.get().giveawayPrize + " · " + Giveaway.countdown(now, next);
            int w = Gfx.width(gw) + 18;
            boolean hover = Ui.over(rx - w, top + 12, rx, top + 28);
            Gfx.pill(g, rx - w, top + 12, rx, top + 28, hover ? Gfx.alpha(Gfx.ACCENT, 0.9f) : Gfx.ACCENT_BG);
            Gfx.text(g, gw, rx - w + 9, top + 16, hover ? Gfx.ON_ACCENT : Gfx.ACCENT);
            Ui.hit(rx - w, top + 12, rx, top + 28, () -> open(Module.GIVEAWAY));
        }
        g.fill(cx1, top + 42, cx2, top + 43, Gfx.STROKE_SOFT);
    }

    // ---------- content ----------

    private void renderContent(GuiGraphicsExtractor g, float delta) {
        float pa = Gfx.easeOut(Gfx.anim("page", 1f, 9f));
        int slide = Math.round((1 - pa) * 10);
        page.area(cx1, cx2, cy1, cy2);
        g.pose().pushMatrix();
        g.pose().translate(slide, 0);
        if (page.fixedLayout()) {
            page.render(g, cy1);
            renderBoxes(g, delta);
        } else {
            Ui.clip(g, cx1 - 4, cy1 - 2, cx2 + 4, cy2);
            int y0 = cy1 - contentScroll;
            int end = page.render(g, y0);
            contentMax = Math.max(0, end - y0 + 8 - (cy2 - cy1));
            if (contentScroll > contentMax) contentScroll = contentMax;
            renderBoxes(g, delta);
            Ui.unclip(g);
            Ui.scrollbar(g, cx2 + 6, cy1, cy2, contentScroll, contentMax);
        }
        g.pose().popMatrix();
    }

    private void renderBoxes(GuiGraphicsExtractor g, float delta) {
        for (EditBox b : boxes) if (b.isVisible() && b != search) b.extractRenderState(g);
    }

    // =====================================================================
    // Input
    // =====================================================================

    /** Mouse event in menu units (the menu may be drawn smaller than the rest of the GUI). */
    private MouseButtonEvent scaled(MouseButtonEvent e) {
        return uiScale == 1f ? e : new MouseButtonEvent(e.x() / uiScale, e.y() / uiScale, e.buttonInfo());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        event = scaled(event);
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && Ui.click(event.x(), event.y())) {
            for (EditBox b : boxes) b.setFocused(false);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        event = scaled(event);
        if (Ui.dragTo(event.x())) return true;
        return super.mouseDragged(event, dx / uiScale, dy / uiScale);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        Ui.release();
        return super.mouseReleased(scaled(event));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        mx /= uiScale;
        my /= uiScale;
        int step = (int) Math.round(sy * 24);
        if (mx >= left && mx < left + sbW && my >= navTop && my < navBottom) {
            sideScroll = Math.max(0, Math.min(sideMax, sideScroll - step));
            return true;
        }
        if (page.fixedLayout()) {
            if (page.scrolled(mx, my, step)) return true;
        } else if (contentMax > 0) {
            contentScroll = Math.max(0, Math.min(contentMax, contentScroll - step));
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        boolean enter = key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER;
        if (enter && search.isFocused()) {
            String q = searchText.trim().toLowerCase(Locale.ROOT);
            if (!q.isEmpty()) {
                for (Module m : Module.values()) {
                    if (m.matches(q)) {
                        searchText = "";
                        open(m);
                        return true;
                    }
                }
            }
            return true;
        }
        if (enter && page.enter()) return true;
        boolean typing = false;
        for (EditBox b : boxes) typing |= b.isFocused();
        if (!typing && FroschClient.openKey() != null && FroschClient.openKey().matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}
