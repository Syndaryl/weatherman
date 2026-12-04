# Weatherman

A NeoForge mod for Minecraft **26.1.2** that adds a small HUD widget showing the current weather and a
real-time countdown to the next weather change.

| Weather | Normal biome | Cold biome | Dry biome (desert, savanna, badlands) |
|---|---|---|---|
| Clear | Clear ☀ | Clear ☀ | Clear ☀ |
| Precipitation | Raining 💧 | Snowing ❄ | Blowing Sand |
| Storm | Thunderstorm ⚡ | Thundersnow ⚡ | Sandstorm |

"Dry" means the biome under the player has no precipitation. Snow is decided by the biome's
temperature at the player's height, so high mountains in a rainy biome show snow, as in vanilla.

## Using it

- **Move it:** open *Mods → Weatherman → Config*, or bind **Move Weather Widget** in *Controls*.
  Drag the widget; when you let go it docks to the nearest of 8 edges/corners. Drop it near the
  anchor and it snaps exactly onto it; drop it elsewhere and it keeps that offset from the anchor.
- **Show/hide:** the *Visible* button on that screen, or bind **Show/Hide Weather Widget**.
- Settings are saved in `config/weatherman-client.toml`.

## The countdown

Only the server knows the weather timers, so the mod must also be installed **on the server** for
the countdown (singleplayer always works). On a server without it, the widget still shows the
weather but the countdown reads `?`. The widget shows *Weather cycle paused* when the timers are
frozen (for example, the weather-cycle game rule is off).

The countdown is to the next *visible* change: rain starting/stopping, or thunder starting/stopping
while it rains. Vanilla rolls each new duration at random when a change happens, so only the next
change can be known. Real-world time accounts for `/tick rate`.

## Building

Needs JDK 25 (Gradle downloads one if missing) and Gradle 9.2.1. The Gradle wrapper jar isn't
included; generate it once with `gradle wrapper`, or open the folder in IntelliJ IDEA, which
imports it directly.

```
gradlew build        # jar in build/libs/
gradlew runClient    # test client
```
