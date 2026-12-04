package com.weatherman.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

/** Draws the weather widget. Used both as the HUD layer and by the positioning screen. */
public final class WeatherHud {
    public static final int ICON = 16;
    private static final int PAD = 3;
    private static final int GAP = 4;
    private static final int LINE = 10;
    private static final int TEXT_WHITE = 0xFFFFFFFF;
    private static final int TEXT_GREY = 0xFFB8C4D0;
    private static final int PANEL = 0x90000000;
    private static final int PANEL_EDGE = 0x60FFFFFF;

    private WeatherHud() {}

    /** HUD layer entry point (registered in {@link WeathermanClient}). */
    public static void renderLayer(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || HudPositionScreen.isOpen()) {
            return;
        }
        if (!ClientConfig.VISIBLE.get()) {
            return;
        }
        Lines lines = currentLines();
        int w = width(mc.font, lines), h = height();
        HudAnchor anchor = ClientConfig.ANCHOR.get();
        int x = anchor.x(g.guiWidth(), w, ClientConfig.OFFSET_X.get());
        int y = anchor.y(g.guiHeight(), h, ClientConfig.OFFSET_Y.get());
        draw(g, mc.font, lines, x, y, ClientConfig.BACKGROUND.get(), false);
    }

    public record Lines(WeatherKind kind, Component title, Component subtitle) {}

    public static Lines currentLines() {
        WeatherKind kind = WeatherTracker.currentKind();
        Component sub;
        if (kind == WeatherKind.NONE) {
            sub = Component.translatable("weatherman.countdown.none");
        } else {
            WeatherTracker.Countdown c = WeatherTracker.countdown();
            sub = switch (c.status()) {
                case UNKNOWN -> Component.translatable("weatherman.countdown.unknown");
                case PAUSED -> Component.translatable("weatherman.countdown.paused");
                case OK -> Component.translatable("weatherman.countdown.time",
                        WeatherTracker.formatSeconds(WeatherTracker.ticksToSeconds(c.ticks())));
            };
        }
        return new Lines(kind, kind.label(), sub);
    }

    public static int width(Font font, Lines lines) {
        int text = Math.max(font.width(lines.title()), font.width(lines.subtitle()));
        return PAD + ICON + GAP + text + PAD;
    }

    public static int height() {
        return PAD + Math.max(ICON, LINE * 2) + PAD;
    }

    public static void draw(GuiGraphicsExtractor g, Font font, Lines lines, int x, int y,
                            boolean background, boolean highlight) {
        int w = width(font, lines), h = height();
        if (background || highlight) {
            g.fill(x, y, x + w, y + h, PANEL);
        }
        if (highlight) {
            int c = PANEL_EDGE;
            g.fill(x, y, x + w, y + 1, c);
            g.fill(x, y + h - 1, x + w, y + h, c);
            g.fill(x, y, x + 1, y + h, c);
            g.fill(x + w - 1, y, x + w, y + h, c);
        }
        int iconY = y + (h - ICON) / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, lines.kind().icon(), x + PAD, iconY, 0.0F, 0.0F, ICON, ICON, ICON, ICON);
        int tx = x + PAD + ICON + GAP;
        int ty = y + (h - LINE * 2) / 2 + 1;
        g.text(font, lines.title(), tx, ty, TEXT_WHITE, true);
        g.text(font, lines.subtitle(), tx, ty + LINE, TEXT_GREY, true);
    }
}
