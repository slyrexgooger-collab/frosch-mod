package de.ringsmp.frosch;

import com.mojang.blaze3d.platform.InputConstants;
import de.ringsmp.frosch.feature.TextureMixer;
import de.ringsmp.frosch.feature.AhPrices;
import de.ringsmp.frosch.feature.Cape;
import de.ringsmp.frosch.feature.CustomSky;
import de.ringsmp.frosch.feature.Crosshair;
import de.ringsmp.frosch.feature.Emotes;
import de.ringsmp.frosch.feature.Keystrokes;
import de.ringsmp.frosch.feature.StarterPacks;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import de.ringsmp.frosch.feature.SecondChatHud;
import de.ringsmp.frosch.feature.Warnings;
import de.ringsmp.frosch.ui.FroschButton;
import de.ringsmp.frosch.ui.FroschHud;
import de.ringsmp.frosch.ui.FroschScreen;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Toasts;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public final class FroschClient implements ClientModInitializer {
    public static final String MOD_ID = "froschmod";
    public static final Logger LOG = LoggerFactory.getLogger("Frosch Mod");

    private static KeyMapping openKey;
    private static final Set<String> remindersSent = new HashSet<>();
    private static int tickCounter;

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
        Gfx.applyTheme();
        CustomSky.register();

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.froschmod.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        HudElementRegistry.addLast(id("hud"), FroschHud::render);
        HudElementRegistry.addLast(id("warnings"), Warnings::render);
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, id("second_chat"), SecondChatHud::render);
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, Crosshair::replace);
        HudElementRegistry.addLast(id("keystrokes"), Keystrokes::render);
        HudElementRegistry.addLast(id("toasts"), Toasts::renderHud);

        // Frosch button on the title and pause screen, notifications on top of every screen
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            boolean menu = screen instanceof TitleScreen || (screen instanceof PauseScreen pause && pause.showsPauseMenu());
            if (menu && FroschConfig.get().menuButton) Screens.getWidgets(screen).add(new FroschButton(6, 6, screen));
            ScreenEvents.afterExtract(screen).register((s, g, mx, my, delta) -> Toasts.render(g));
        });
        // first start: download the starter packs (once, from Modrinth)
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            StarterPacks.autoInstall();
            TextureMixer.rebuildIfOutdated();
        });

        ClientSendMessageEvents.MODIFY_CHAT.register(Emotes::apply);

        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            AhPrices.tooltip(stack, lines);
            if (!FroschConfig.get().itemInfo || !stack.isDamageableItem()) return;
            int max = stack.getMaxDamage();
            int left = max - stack.getDamageValue();
            int pct = Warnings.percent(stack);
            ChatFormatting color = pct > 50 ? ChatFormatting.GREEN : pct > 20 ? ChatFormatting.YELLOW : ChatFormatting.RED;
            lines.add(Component.literal("Durability: ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(left + " / " + max + " (" + pct + "%)").withStyle(color)));
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new FroschScreen());
            }
            tickCounter++;
            if (tickCounter % 2 == 0) Cape.tick();
            if (tickCounter % 5 == 0) AhPrices.tick(mc);
            if (tickCounter % 10 == 0) Warnings.tick(mc);
            if (tickCounter % 20 == 0) {
                checkReminders(mc);
                Giveaway.refreshWinners(false);
                Giveaway.tick(mc);
            }
        });

        Giveaway.refreshWinners(true);
        LOG.info("Frosch Mod loaded - ribbit!");
    }

    /** Chat-Hinweis 10 Minuten vor und zur Ziehung des Tages. Nur eine Anzeige, es wird nichts gesendet. */
    private static void checkReminders(Minecraft mc) {
        if (mc.player == null || !FroschConfig.get().giveawayChatReminder) return;
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        if (!Giveaway.isGiveawayDay(today)) return;
        LocalDateTime draw = Giveaway.drawTime(today);
        String prize = FroschConfig.get().giveawayPrize;

        LocalDateTime before = draw.minusMinutes(10);
        if (!now.isBefore(before) && now.isBefore(draw) && remindersSent.add(today + "-10")) {
            notify("Today's " + prize + " giveaway starts in 10 minutes (" + Giveaway.timeLabel() + ")!", ChatFormatting.WHITE);
        }
        if (!now.isBefore(draw) && now.isBefore(draw.plusMinutes(5)) && remindersSent.add(today + "-0")) {
            notify("The " + prize + " giveaway is being drawn now. Good luck!", ChatFormatting.WHITE);
        }
    }

    /** Zeigt eine Frosch-Nachricht im eigenen Chat (wird nicht gesendet). */
    public static void notify(String text, ChatFormatting color) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player == null) return;
            mc.player.sendSystemMessage(Component.literal("[Frosch] ").withStyle(ChatFormatting.GREEN)
                    .append(Component.literal(text).withStyle(color)));
        });
    }
}
