package com.weatherman;

import com.weatherman.network.WeatherSyncPayload;
import com.weatherman.server.WeatherBroadcaster;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Common entry point (runs on both the client and a dedicated server).
 * <p>
 * The client can see whether it is raining, but only the server knows the weather
 * timers. So the server half of the mod periodically sends each player the number of
 * ticks until the next visible weather change. The payload is registered as optional,
 * so a client with the mod can still join a server without it (the countdown just shows "?").
 */
@Mod(Weatherman.MODID)
public final class Weatherman {
    public static final String MODID = "weatherman";

    public Weatherman(IEventBus modEventBus) {
        modEventBus.addListener(Weatherman::registerPayloads);
        NeoForge.EVENT_BUS.addListener(WeatherBroadcaster::onServerTick);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Client-side handler is attached in WeathermanClient (RegisterClientPayloadHandlersEvent).
        event.registrar("1")
                .optional()
                .playToClient(WeatherSyncPayload.TYPE, WeatherSyncPayload.STREAM_CODEC);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
