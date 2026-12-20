package com.keymacro.gui;

import net.minecraft.client.gui.GuiGraphics;

/** Farben im dunklen Lila/Cyan-Look. */
final class Ui {
    static final int PANEL = 0xF0120F1C;
    static final int ROW = 0xFF1C1830;
    static final int ACCENT = 0xFF8B5CF6;
    static final int ACCENT2 = 0xFF22D3EE;
    static final int TEXT = 0xFFFFFFFF;
    static final int DIM = 0xFFA09BB8;
    static final int GREEN = 0xFF4ADE80;
    static final int RED = 0xFFF87171;
    static final int YELLOW = 0xFFFACC15;

    private Ui() {}

    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF2A2440);
        g.fill(x, y, x + w, y + h, PANEL);
        g.fill(x, y, x + w, y + 2, ACCENT);
        g.fill(x, y + 2, x + w, y + 3, ACCENT2);
    }
}
