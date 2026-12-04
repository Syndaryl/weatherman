# Weatherman – design notes (v1.0.0, NeoForge 26.1.2.130, MDG 2.0.148, Gradle 9.2.1, Java 25)

## 26.1 API facts this relies on
- `GuiGraphics` is already `GuiGraphicsExtractor` in 26.1 (`drawString`→`text`, `drawCenteredString`→`centeredText`). HUD layers: `RegisterGuiLayersEvent` + `GuiLayer.render(GuiGraphicsExtractor, DeltaTracker)`.
- Weather timers moved from `ServerLevelData` to the new `WeatherData` saved data (`ServerLevel#getWeatherData()`): `getClearWeatherTime/getRainTime/getThunderTime/isRaining/isThundering`.
- Client payload handlers go in `RegisterClientPayloadHandlersEvent`; common side only declares `playToClient(type, codec)`.

## How it works
- Server sends `WeatherSyncPayload(ticksUntilChange, paused)` to each level's players once a second. Payload is `optional()`, so the client still works on servers without the mod (countdown shows "?").
- Next visible change: clearTime>0 → clearTime+1; raining and 0<thunder<rain → thunder; else rain.
- Paused = none of the three timers moved since the last sample (covers the weather-cycle game rule without touching the 26.1 game-rule API).
- Client weather: rain level >0.2, thunder level >0.9, then the biome's `getPrecipitationAt(pos, seaLevel)` picks Rain/Snow/Sand. Dimensions where `Level#canHaveWeather()` is false (no sky light, has a ceiling, or the End) show "No Weather".
- Widget docks to 8 anchors (`HudAnchor`) with inward offsets; drag screen snaps within 12px.

## Unverified
Written without a compile (no network to NeoForge maven). Highest-risk vanilla calls: `Level#getRainLevel/getThunderLevel`, `Biome#getPrecipitationAt(BlockPos,int)`, `KeyMapping.Category` record constructor, `ModConfigSpec#save()`.
