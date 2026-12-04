package com.weatherman.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

/**
 * The eight screen positions the widget can dock to. The widget's offset is measured
 * inward from its anchor, so it stays put relative to that edge/corner when the window
 * or GUI scale changes.
 */
public enum HudAnchor {
    TOP_LEFT(0, 0), TOP_CENTER(1, 0), TOP_RIGHT(2, 0),
    MIDDLE_LEFT(0, 1), MIDDLE_RIGHT(2, 1),
    BOTTOM_LEFT(0, 2), BOTTOM_CENTER(1, 2), BOTTOM_RIGHT(2, 2);

    /** Gap from the screen edge when the offset is 0. */
    public static final int MARGIN = 4;

    /** 0 = left/top, 1 = centre, 2 = right/bottom. */
    private final int col, row;

    HudAnchor(int col, int row) {
        this.col = col;
        this.row = row;
    }

    /** Top-left x of a widget of width {@code w} docked here with the given inward offset. */
    public int x(int screenW, int w, int offset) {
        return switch (col) {
            case 0 -> MARGIN + offset;
            case 1 -> (screenW - w) / 2 + offset;
            default -> screenW - w - MARGIN - offset;
        };
    }

    public int y(int screenH, int h, int offset) {
        return switch (row) {
            case 0 -> MARGIN + offset;
            case 1 -> (screenH - h) / 2 + offset;
            default -> screenH - h - bottomMargin() - offset;
        };
    }

    /**
     * Bottom-centre sits above the hotbar stack (hearts, armor, food, air, XP, newest chat line)
     * and the action-bar text, using vanilla's own rule for where that text goes.
     */
    private int bottomMargin() {
        if (this != BOTTOM_CENTER) {
            return MARGIN;
        }
        Gui gui = Minecraft.getInstance().gui;
        int actionBarY = Math.max(Math.max(gui.leftHeight, gui.rightHeight) + 9, 68);
        return actionBarY + 4 + MARGIN; // text is drawn 4px above that line
    }

    /** Inverse of {@link #x}: the offset that puts the widget's left edge at {@code px}. */
    public int offsetX(int screenW, int w, int px) {
        return switch (col) {
            case 0 -> px - MARGIN;
            case 1 -> px - (screenW - w) / 2;
            default -> screenW - w - MARGIN - px;
        };
    }

    public int offsetY(int screenH, int h, int py) {
        return switch (row) {
            case 0 -> py - MARGIN;
            case 1 -> py - (screenH - h) / 2;
            default -> screenH - h - bottomMargin() - py;
        };
    }

    /** The anchor whose zero-offset spot is closest to a widget placed at (px, py). */
    public static HudAnchor nearest(int screenW, int screenH, int w, int h, int px, int py) {
        HudAnchor best = TOP_LEFT;
        long bestDist = Long.MAX_VALUE;
        for (HudAnchor a : values()) {
            long dx = a.x(screenW, w, 0) - px;
            long dy = a.y(screenH, h, 0) - py;
            long d = dx * dx + dy * dy;
            if (d < bestDist) {
                bestDist = d;
                best = a;
            }
        }
        return best;
    }
}
