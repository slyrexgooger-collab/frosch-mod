package de.slyrex.frosch;

import com.mojang.blaze3d.platform.InputConstants;
import de.slyrex.frosch.cosmetic.EmotePlay;
import de.slyrex.frosch.cosmetic.KillShow;
import de.slyrex.frosch.cosmetic.TrailShow;
import de.slyrex.frosch.cosmetic.Outfits;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.feature.AhPrices;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.feature.ChatFeatures;
import de.slyrex.frosch.feature.Crosshair;
import de.slyrex.frosch.feature.CustomSky;
import de.slyrex.frosch.feature.Emotes;
import de.slyrex.frosch.feature.Gallery;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.feature.Hotkeys;
import de.slyrex.frosch.feature.ItemInfo;
import de.slyrex.frosch.feature.ItemSearch;
import de.slyrex.frosch.feature.Looks;
import de.slyrex.frosch.feature.MyLooks;
import de.slyrex.frosch.feature.Performance;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.feature.PrivateChats;
import de.slyrex.frosch.feature.Profiles;
import de.slyrex.frosch.feature.ScreenEffects;
import de.slyrex.frosch.feature.Secrets;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.feature.Stats;
import de.slyrex.frosch.feature.Tasks;
import de.slyrex.frosch.feature.TextureMixer;
import de.slyrex.frosch.feature.Timers;
import de.slyrex.frosch.feature.Warnings;
import de.slyrex.frosch.feature.Watcher;
import de.slyrex.frosch.feature.Zoom;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.phone.Phone;
import de.slyrex.frosch.phone.PhoneHud;
import de.slyrex.frosch.ui.CalcOverlay;
import de.slyrex.frosch.ui.ChatOverlay;
import de.slyrex.frosch.ui.ContentsTooltip;
import de.slyrex.frosch.ui.EmoteWheel;
import de.slyrex.frosch.ui.FroschButton;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Overlay;
import de.slyrex.frosch.ui.Toasts;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

public final class FroschClient implements ClientModInitializer {
    public static final String MOD_ID = "froschmod";
    public static final Logger LOG = LoggerFactory.getLogger("Frosch Mod");

    private static KeyMapping openKey;
    private static int ticks;
    /** Features that run on their own. One that fails is left out until the next start, so it cannot stop the game. */
    private static final List<Consumer<Minecraft>> FEATURES = new ArrayList<>(List.of(Watcher::tick, BuddyCare::tick, Stats::tick, Tasks::tick, Profiles::tick, Hotkeys::tick,
            Gallery::tick, ScreenEffects::tick, Performance::tick, Phone::tick));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    /** The key that opens the menu (Right Shift by default). */
    public static KeyMapping openKey() {
        return openKey;
    }

    @Override
    public void onInitializeClient() {
        FroschConfig.load();
        Wardrobe.found = name -> Secrets.has(Secrets.Secret.valueOf(name));
        MyLooks.addReady();
        PrivateChats.load();
        Gfx.applyTheme();
        CustomSky.register();

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.froschmod.open", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));
        Zoom.key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.froschmod.zoom", InputConstants.Type.KEYBOARD, InputConstants.KEY_C, category));

        HudElementRegistry.addLast(id("hud"), Hud::render);
        HudElementRegistry.addLast(id("phone"), PhoneHud::renderHud);
        HudElementRegistry.addLast(id("toasts"), Toasts::renderHud);
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, Crosshair::replace);

        for (Runnable init : List.<Runnable>of(BuddyCare::init, Stats::init, Tasks::init, Profiles::init, Hotkeys::init, Gallery::init, ScreenEffects::init, Performance::init, Phone::init, EmoteWheel::register)) {
            try {
                init.run();
            } catch (RuntimeException e) {
                LOG.error("A part of the mod could not start", e);
            }
        }

        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> onScreen(screen));
        ClientSendMessageEvents.MODIFY_CHAT.register(Emotes::apply);
        ClientSendMessageEvents.COMMAND.register(PrivateChats::command);
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || ChatFeatures.receive(message));
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, type, time) -> ChatFeatures.receive(message));
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> ItemInfo.tooltip(stack, lines));
        ClientTooltipComponentCallback.EVENT.register(data -> data instanceof ItemInfo.Contents box ? new ContentsTooltip(box) : null);
        AttackEntityCallback.EVENT.register(KillShow::attack);
        ClientTickEvents.END_CLIENT_TICK.register(FroschClient::tick);
        // first start: download the starter packs (once, from Modrinth)
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
            StarterPacks.autoInstall();
            TextureMixer.rebuildIfOutdated();
            // gets the font and the pages of the menu ready now, not when it is opened
            Gfx.measure(true, Gfx.BODY, "Frosch");
            Module.values();
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> PrivateChats.save(true));

        Thread t = new Thread(FroschClient::loadClasses, "Frosch-Classes");
        t.setDaemon(true);
        t.start();
        LOG.info("Frosch Mod loaded - ribbit!");
    }

    /** Reads the classes of the menu while the game starts, otherwise its first opening stutters. */
    private static void loadClasses() {
        for (Path root : FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow().getRootPaths()) {
            try (Stream<Path> files = Files.walk(root)) {
                for (Path p : (Iterable<Path>) files::iterator) {
                    String name = root.relativize(p).toString().replace('\\', '/');
                    if (!name.endsWith(".class") || name.contains("/mixin/")) continue;
                    // asking for the methods also lets Java check the code of the class
                    Class.forName(name.substring(0, name.length() - 6).replace('/', '.'), false, FroschClient.class.getClassLoader()).getDeclaredMethods();
                }
            } catch (IOException | UncheckedIOException | ReflectiveOperationException | LinkageError e) {
                LOG.debug("Menu classes: {}", e.toString());
            }
        }
    }

    /** Adds the Frosch parts to Minecraft's own screens. */
    private static void onScreen(Screen screen) {
        // in creative the inventory opens another screen while it is still being built
        if (Minecraft.getInstance().gui.screen() != screen) return;
        boolean menu = screen instanceof TitleScreen || screen instanceof PauseScreen pause && pause.showsPauseMenu();
        if (menu && FroschConfig.get().menuButton) Screens.getWidgets(screen).add(new FroschButton(6, 6, screen));
        if (screen instanceof AbstractContainerScreen<?> container) {
            if (CalcOverlay.wanted(container)) CalcOverlay.attach(container);
            ItemSearch.attach(container);
        }
        if (screen instanceof ChatScreen chat) ChatOverlay.attach(chat);
        ScreenEvents.afterExtract(screen).register((s, g, mx, my, delta) -> {
            // the calculator is drawn earlier, so that tooltips and the item on the cursor stay above it
            if (s instanceof ChatScreen) Overlay.render(s, g);
            PhoneHud.render(g);
            Toasts.render(g);
        });
    }

    private static void tick(Minecraft mc) {
        while (openKey.consumeClick()) {
            if (mc.gui.screen() == null) mc.gui.setScreen(new FroschScreen());
        }
        ticks++;
        Session.tick(mc);
        Places.tick(mc);
        Looks.tick();
        PrivateChats.tick();
        Cape.tick();
        KillShow.tick(mc);
        Hits.tick(mc);
        TrailShow.tick(mc);
        EmotePlay.tick(mc);
        EmoteWheel.tick(mc);
        if (ticks % 5 == 0) AhPrices.tick(mc);
        if (ticks % 10 == 0) {
            Warnings.tick(mc);
            Timers.tick(mc);
        }
        if (ticks % 20 == 0) Outfits.tick(mc);
        for (Iterator<Consumer<Minecraft>> i = FEATURES.iterator(); i.hasNext(); ) {
            try {
                i.next().accept(mc);
            } catch (RuntimeException e) {
                LOG.error("A part of the mod is off until the next start", e);
                i.remove();
            }
        }
    }

    /** Shows a Frosch message in the player's own chat. Nothing is sent. */
    public static void notify(String text, ChatFormatting color) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player == null) return;
            ChatFeatures.own(() -> mc.player.sendSystemMessage(Component.literal("[Frosch] ").withStyle(ChatFormatting.GREEN)
                    .append(Component.literal(text).withStyle(color))));
        });
    }
}
