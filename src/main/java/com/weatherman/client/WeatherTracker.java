package com.weatherman.client;

import com.weatherman.network.WeatherSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.entity.player.Player;

/**
 * Client-side view of the weather: the current state (read from the client world and the
 * biome under the player) plus the countdown last received from the server.
 */
public final class WeatherTracker {
    /** If the game is running but no update arrived for this long, the server probably lacks the mod. */
    private static final long STALE_AFTER_TICKS = 60;

    private static ClientLevel syncedLevel;
    private static long syncedAtGameTime;
    private static int syncedTicks = -1;
    private static boolean syncedPaused;

    private WeatherTracker() {}

    /** Called on the main thread when a {@link WeatherSyncPayload} arrives. */
    public static void accept(WeatherSyncPayload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        syncedLevel = level;
        syncedAtGameTime = level.getGameTime();
        syncedTicks = payload.ticksUntilChange();
        syncedPaused = payload.paused();
    }

    /** What the sky is doing right now where the player stands. */
    public static WeatherKind currentKind() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        Player player = mc.player;
        if (level == null || player == null) {
            return WeatherKind.NONE;
        }
        if (!level.canHaveWeather()) { // dimension type: sky light, no ceiling, not the End
            return WeatherKind.NONE;
        }

        // Same thresholds vanilla uses for Level#isRaining / #isThundering.
        boolean raining = level.getRainLevel(1.0F) > 0.2F;
        boolean storming = raining && level.getThunderLevel(1.0F) > 0.9F;
        if (!raining) {
            return WeatherKind.CLEAR;
        }

        BlockPos pos = player.blockPosition();
        Biome.Precipitation precip = level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel());
        return switch (precip) {
            case SNOW -> storming ? WeatherKind.THUNDERSNOW : WeatherKind.SNOW;
            case NONE -> storming ? WeatherKind.SANDSTORM : WeatherKind.BLOWING_SAND;
            default -> storming ? WeatherKind.THUNDERSTORM : WeatherKind.RAIN;
        };
    }

    /** Result of {@link #countdown()}. */
    public enum Status { OK, PAUSED, UNKNOWN }

    public record Countdown(Status status, int ticks) {}

    public static Countdown countdown() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || level != syncedLevel || syncedTicks < 0) {
            return new Countdown(Status.UNKNOWN, 0);
        }
        long elapsed = level.getGameTime() - syncedAtGameTime;
        if (elapsed < 0 || elapsed > STALE_AFTER_TICKS) {
            return new Countdown(Status.UNKNOWN, 0);
        }
        if (syncedPaused) {
            return new Countdown(Status.PAUSED, syncedTicks);
        }
        return new Countdown(Status.OK, (int) Math.max(0, syncedTicks - elapsed));
    }

    /** Converts game ticks to real-world seconds, honouring /tick rate changes. */
    public static long ticksToSeconds(int ticks) {
        ClientLevel level = Minecraft.getInstance().level;
        float rate = level != null ? level.tickRateManager().tickrate() : 20.0F;
        if (rate <= 0) {
            rate = 20.0F;
        }
        return (long) Math.ceil(ticks / rate);
    }

    public static String formatSeconds(long total) {
        long h = total / 3600, m = (total / 60) % 60, s = total % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s);
    }
}
