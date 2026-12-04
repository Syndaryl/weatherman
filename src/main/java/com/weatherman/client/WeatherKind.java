package com.weatherman.client;

import com.weatherman.Weatherman;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Every state the widget can show, with its label and icon. */
public enum WeatherKind {
    CLEAR("clear", "clear"),
    RAIN("rain", "rain"),
    SNOW("snow", "snow"),
    THUNDERSTORM("thunderstorm", "storm"),
    THUNDERSNOW("thundersnow", "storm"),
    BLOWING_SAND("blowing_sand", "blowing_sand"),
    SANDSTORM("sandstorm", "sandstorm"),
    /** Dimensions without weather (Nether, End). */
    NONE("none", "clear");

    private final String key;
    private final Identifier icon;

    WeatherKind(String key, String iconName) {
        this.key = key;
        this.icon = Weatherman.id("textures/gui/weather/" + iconName + ".png");
    }

    public Component label() {
        return Component.translatable("weatherman.weather." + key);
    }

    public Identifier icon() {
        return icon;
    }
}
