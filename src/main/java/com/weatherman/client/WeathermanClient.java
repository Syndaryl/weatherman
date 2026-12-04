package com.weatherman.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.weatherman.Weatherman;
import com.weatherman.network.WeatherSyncPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client-only entry point: config, HUD layer, key bindings, and the sync packet handler. */
@Mod(value = Weatherman.MODID, dist = Dist.CLIENT)
public final class WeathermanClient {
    public static final KeyMapping.Category KEY_CATEGORY = new KeyMapping.Category(Weatherman.id("main"));

    /** Unbound by default to avoid clashing with other mods; set them in Controls. */
    public static final KeyMapping TOGGLE_KEY = new KeyMapping(
            "key.weatherman.toggle", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), KEY_CATEGORY);
    public static final KeyMapping POSITION_KEY = new KeyMapping(
            "key.weatherman.position", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), KEY_CATEGORY);

    public WeathermanClient(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        // The "Config" button in the Mods list opens the drag-to-dock screen.
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new HudPositionScreen(parent));

        modEventBus.addListener(WeathermanClient::registerLayers);
        modEventBus.addListener(WeathermanClient::registerKeys);
        modEventBus.addListener(WeathermanClient::registerPayloadHandlers);
        NeoForge.EVENT_BUS.addListener(WeathermanClient::onClientTick);
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        // Below chat so chat messages draw on top of the widget.
        event.registerBelow(VanillaGuiLayers.CHAT, Weatherman.id("weather_widget"), WeatherHud::renderLayer);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(KEY_CATEGORY);
        event.register(TOGGLE_KEY);
        event.register(POSITION_KEY);
    }

    private static void registerPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(WeatherSyncPayload.TYPE, (payload, context) -> WeatherTracker.accept(payload));
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (TOGGLE_KEY.consumeClick()) {
            ClientConfig.VISIBLE.set(!ClientConfig.VISIBLE.get());
            ClientConfig.save();
        }
        while (POSITION_KEY.consumeClick()) {
            if (mc.player != null) {
                mc.setScreen(new HudPositionScreen(null));
            }
        }
    }
}
