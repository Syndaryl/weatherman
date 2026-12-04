# Weatherman

A NeoForge mod for Minecraft **26.1.2** that adds a small HUD widget showing the current weather and a
real-time countdown to the next weather change.

| Weather | Normal biome | Cold biome | Dry biome (desert, savanna, badlands) |
|---|---|---|---|
| Clear | ![](src/main/resources/assets/weatherman/textures/gui/weather/clear.png) Clear | ![](src/main/resources/assets/weatherman/textures/gui/weather/clear.png) Clear | ![](src/main/resources/assets/weatherman/textures/gui/weather/clear.png) Clear |
| Precipitation | ![](src/main/resources/assets/weatherman/textures/gui/weather/rain.png) Raining | ![](src/main/resources/assets/weatherman/textures/gui/weather/snow.png) Snowing | ![](src/main/resources/assets/weatherman/textures/gui/weather/blowing_sand.png) Blowing Sand |
| Storm | ![](src/main/resources/assets/weatherman/textures/gui/weather/storm.png) Thunderstorm | ![](src/main/resources/assets/weatherman/textures/gui/weather/storm.png) Thundersnow | ![](src/main/resources/assets/weatherman/textures/gui/weather/sandstorm.png) Sandstorm |

"Dry" means the biome under the player has no precipitation. Snow is decided by the biome's
temperature at the player's height, so high mountains in a rainy biome show snow, as in vanilla.
Both come from the biome's own data, so biomes added by datapacks and mods work too.

## Dimensions without weather

In a dimension that can't have weather, the widget shows ![](src/main/resources/assets/weatherman/textures/gui/weather/clear.png) **No Weather** with
*Skies never change here* in place of the countdown. These are the dimensions where vanilla never
rains: those without sky light, those with a ceiling (the Nether), and the End. The check
reads the dimension type, so datapack and modded dimensions follow their own settings: one with sky
light and no ceiling shows the same weather and countdown as the Overworld, since weather is shared
across the whole world.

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

## Generative AI Disclaimer
This mod was coded with the assistance of Claude Code. The mod concept and project design is human-generated. I used Claude Code to implement the project, I tested and verified it.
I will not be throwing this mod out onto the side of the information superhighway and driving off. If maintenance is necessary, I will perform it (as and when I have time, this is not my full-time job).

### WHY did you use AI?
I am not a "vibe" coder. I am a professional software developer with over 30 years of experience, including Java development. As a professional, I need to know how to use the tools my employers expect me to use, and beyond the casual level.
This is a small project, creating a small simple mod, letting me get familiar with the tools.

### A comment on the flood of AI-coded mods
We have always been wading through low-effort mods adding the eleventy-billionth set of of emerald tools weapons and armor, a new ore, a crafting recipe to turn sticks into diamonds, and a new chicken that's the same as the old chicken but the animations are broken. These are made by people trying to teach themselves to mod without clear ideas of a mod to make. They're not really invested in the project, either, as it's just an experiment to learn. They never get updated or any bug fixes, and arguably shouldn't have been put up, but there's no rules against uploading dumb mods.
We're going to keep getting these forever, because if you don't know to do, you copy someone else. That's part of the learning process.

What the big change is that it's not just copy-cats any more. The people with actual original ideas are actually getting a chance to make their mod, even when they're scared of coding or find it incredibly boring. They are making mods that actually compile, and actually Do The Thing in game (to some extent).
Just like the eleventy-billion emerald tool mods, these people are still *new* to modding. They might be doing it for the giggles, just toss their mod up onto Modrinth and never think of it again. This is frustrating if it has a bug or breaks, but at least the idea is now out there, and if the idea is any good, someone else is going to get mad at it being broken and fix or port it. But they might be doing it because they *really* want the thing, and actually take it seriously. This is where new good mods come from. They don't come from nowhere.

People can write dumb mods and bad code regardless of the tools you give them. People have bad or cliche ideas, or get bad or cliche ideas from ChatGPT and then actually implement them instead of saying "no, that's stupid". That's a people problem and we're never going to be able to fix it.