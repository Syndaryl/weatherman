package com.weatherman.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Drag the widget anywhere; on release it docks to the nearest of eight screen anchors.
 * If you drop it close to an anchor it snaps exactly onto it, otherwise it keeps the
 * offset you gave it (measured from that anchor). Also toggles visibility and background.
 */
public final class HudPositionScreen extends Screen {
    private static final int SNAP_DISTANCE = 12;
    private static boolean open;

    private final @Nullable Screen parent;

    private boolean dragging;
    private int dragX, dragY;       // widget top-left while dragging
    private int grabDX, grabDY;     // mouse offset inside the widget
    private Button visibleButton, backgroundButton;

    public HudPositionScreen(@Nullable Screen parent) {
        super(Component.translatable("weatherman.screen.title"));
        this.parent = parent;
    }

    public static boolean isOpen() {
        return open;
    }

    @Override
    protected void init() {
        open = true;
        int cx = this.width / 2, cy = this.height / 2;
        visibleButton = addRenderableWidget(Button.builder(visibleLabel(), b -> {
            ClientConfig.VISIBLE.set(!ClientConfig.VISIBLE.get());
            ClientConfig.save();
            b.setMessage(visibleLabel());
        }).bounds(cx - 155, cy - 10, 150, 20).build());
        backgroundButton = addRenderableWidget(Button.builder(backgroundLabel(), b -> {
            ClientConfig.BACKGROUND.set(!ClientConfig.BACKGROUND.get());
            ClientConfig.save();
            b.setMessage(backgroundLabel());
        }).bounds(cx + 5, cy - 10, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("weatherman.screen.reset"), b -> {
            ClientConfig.ANCHOR.set(HudAnchor.TOP_LEFT);
            ClientConfig.OFFSET_X.set(0);
            ClientConfig.OFFSET_Y.set(0);
            ClientConfig.save();
        }).bounds(cx - 155, cy + 14, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(cx + 5, cy + 14, 150, 20).build());
    }

    private static Component visibleLabel() {
        return Component.translatable("weatherman.screen.visible",
                ClientConfig.VISIBLE.get() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private static Component backgroundLabel() {
        return Component.translatable("weatherman.screen.background",
                ClientConfig.BACKGROUND.get() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    /** Where the widget currently sits (live drag position, or from config). */
    private int[] widgetRect() {
        WeatherHud.Lines lines = WeatherHud.currentLines();
        int w = WeatherHud.width(this.font, lines), h = WeatherHud.height();
        if (dragging) {
            return new int[] {dragX, dragY, w, h};
        }
        HudAnchor a = ClientConfig.ANCHOR.get();
        return new int[] {a.x(this.width, w, ClientConfig.OFFSET_X.get()), a.y(this.height, h, ClientConfig.OFFSET_Y.get()), w, h};
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 44, 0xFFFFFFFF);
        g.centeredText(this.font, Component.translatable("weatherman.screen.hint"), this.width / 2, this.height / 2 - 30, 0xFFB8C4D0);

        int[] r = widgetRect();
        if (dragging) {
            // Show the dock target while dragging.
            HudAnchor target = HudAnchor.nearest(this.width, this.height, r[2], r[3], r[0], r[1]);
            int tx = target.x(this.width, r[2], 0), ty = target.y(this.height, r[3], 0);
            int c = 0x5040A0FF;
            g.fill(tx, ty, tx + r[2], ty + r[3], c);
        }
        boolean hover = mouseX >= r[0] && mouseX < r[0] + r[2] && mouseY >= r[1] && mouseY < r[1] + r[3];
        WeatherHud.draw(g, this.font, WeatherHud.currentLines(), r[0], r[1],
                ClientConfig.BACKGROUND.get(), hover || dragging);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.button() == 0) {
            int[] r = widgetRect();
            int mx = (int) event.x(), my = (int) event.y();
            if (mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3]) {
                dragging = true;
                dragX = r[0];
                dragY = r[1];
                grabDX = mx - r[0];
                grabDY = my - r[1];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (dragging) {
            int[] r = widgetRect();
            dragX = clamp((int) event.x() - grabDX, 0, this.width - r[2]);
            dragY = clamp((int) event.y() - grabDY, 0, this.height - r[3]);
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging && event.button() == 0) {
            int[] r = widgetRect();
            dragging = false;
            HudAnchor anchor = HudAnchor.nearest(this.width, this.height, r[2], r[3], dragX, dragY);
            int ox = anchor.offsetX(this.width, r[2], dragX);
            int oy = anchor.offsetY(this.height, r[3], dragY);
            if (Math.abs(ox) <= SNAP_DISTANCE && Math.abs(oy) <= SNAP_DISTANCE) {
                ox = 0;
                oy = 0;
            }
            ClientConfig.ANCHOR.set(anchor);
            ClientConfig.OFFSET_X.set(ox);
            ClientConfig.OFFSET_Y.set(oy);
            ClientConfig.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, Math.max(lo, v)));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        open = false;
        super.removed();
    }

    @Override
    public void onClose() {
        open = false;
        Minecraft.getInstance().setScreen(parent);
    }
}
