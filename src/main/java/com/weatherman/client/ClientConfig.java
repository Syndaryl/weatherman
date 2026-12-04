package com.weatherman.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Client-side settings, saved to config/weatherman-client.toml. */
public final class ClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue VISIBLE = BUILDER
            .comment("Show the weather widget on the HUD.")
            .define("visible", true);

    public static final ModConfigSpec.EnumValue<HudAnchor> ANCHOR = BUILDER
            .comment("Screen position the widget is docked to.")
            .defineEnum("anchor", HudAnchor.TOP_LEFT);

    public static final ModConfigSpec.IntValue OFFSET_X = BUILDER
            .comment("Horizontal distance (GUI pixels) inward from the docked edge.")
            .defineInRange("offsetX", 0, -4000, 4000);

    public static final ModConfigSpec.IntValue OFFSET_Y = BUILDER
            .comment("Vertical distance (GUI pixels) inward from the docked edge.")
            .defineInRange("offsetY", 0, -4000, 4000);

    public static final ModConfigSpec.BooleanValue BACKGROUND = BUILDER
            .comment("Draw a translucent dark panel behind the widget.")
            .define("background", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private ClientConfig() {}

    public static void save() {
        SPEC.save();
    }
}
