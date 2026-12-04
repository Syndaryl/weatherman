package com.weatherman.network;

import com.weatherman.Weatherman;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server → client: how long until the weather next visibly changes.
 *
 * @param ticksUntilChange game ticks until the next change, or -1 if unknown
 * @param paused           true when the weather timers are frozen (e.g. the weather-cycle game rule is off)
 */
public record WeatherSyncPayload(int ticksUntilChange, boolean paused) implements CustomPacketPayload {
    public static final Type<WeatherSyncPayload> TYPE = new Type<>(Weatherman.id("weather_sync"));

    public static final StreamCodec<ByteBuf, WeatherSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WeatherSyncPayload::ticksUntilChange,
            ByteBufCodecs.BOOL, WeatherSyncPayload::paused,
            WeatherSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
