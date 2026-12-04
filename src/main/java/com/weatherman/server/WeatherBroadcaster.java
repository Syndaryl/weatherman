package com.weatherman.server;

import com.weatherman.network.WeatherSyncPayload;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Once a second, works out how long until each level's weather visibly changes and
 * sends it to the players in that level.
 *
 * <h2>How vanilla weather timers work</h2>
 * Three countdowns (in ticks) live in the level's {@code WeatherData}:
 * <ul>
 *   <li><b>clearWeatherTime</b> – set by {@code /weather clear}. While it is above 0 the weather is
 *       forced clear and the other two timers are held. When it runs out, rain starts next tick.</li>
 *   <li><b>rainTime</b> – when it hits 0, "raining" flips (and a new random duration is rolled).</li>
 *   <li><b>thunderTime</b> – when it hits 0, "thundering" flips. Thunder is only <i>visible</i>
 *       while it is also raining.</li>
 * </ul>
 * Those freshly-rolled random durations are unknowable ahead of time, so we can only count down
 * to the <i>next</i> change, not predict the one after.
 */
public final class WeatherBroadcaster {
    private static final int INTERVAL_TICKS = 20;

    /** Last seen (clear, rain, thunder) timers per level, used to detect a frozen weather cycle. */
    private static final Map<ResourceKey<Level>, long[]> LAST_TIMERS = new HashMap<>();

    private WeatherBroadcaster() {}

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % INTERVAL_TICKS != 0) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            if (level.players().isEmpty()) {
                continue;
            }
            PacketDistributor.sendToPlayersInDimension(level, compute(level));
        }
    }

    private static WeatherSyncPayload compute(ServerLevel level) {
        var weather = level.getWeatherData();
        int clear = weather.getClearWeatherTime();
        int rain = weather.getRainTime();
        int thunder = weather.getThunderTime();
        boolean raining = weather.isRaining();

        long[] now = {clear, rain, thunder};
        long[] before = LAST_TIMERS.put(level.dimension(), now);
        // If none of the timers moved in the last second, the cycle is frozen.
        boolean paused = before != null && before[0] == clear && before[1] == rain && before[2] == thunder;

        int ticks;
        if (clear > 0) {
            ticks = clear + 1;                       // forced-clear ends, rain begins the tick after
        } else if (rain <= 0) {
            ticks = -1;                              // a new duration is being rolled this tick
        } else if (raining && thunder > 0 && thunder < rain) {
            ticks = thunder;                         // thunder starts/stops before the rain ends
        } else {
            ticks = rain;                            // rain starts or stops
        }
        return new WeatherSyncPayload(ticks, paused);
    }
}
