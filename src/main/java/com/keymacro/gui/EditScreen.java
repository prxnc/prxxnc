package com.keymacro.gui;

import com.keymacro.KeyUtil;
import com.keymacro.Macro;
import com.keymacro.MacroConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EditScreen extends Screen {
    private static final int COL_W = 160;
    private static final int GAP = 12;
    private static final int STRIDE = 32;

    private final Screen parent;
    private final Macro m;
    private int listen = 0; // 1 = Auslöser, 2 = An/Aus-Taste
    private boolean armed = false;
    private int panelX, panelY, panelW, panelH, colX1, colX2, rowY0;

    public EditScreen(Screen parent, Macro m) {
        super(Component.literal("Makro bearbeiten"));
        this.parent = parent;
        this.m = m;
    }

    @Override
    protected void init() {
        panelW = COL_W * 2 + GAP + 24;
        panelH = 34 + STRIDE * 5 + 20 + 34;
        panelX = (this.width - panelW) / 2;
        panelY = Math.max(4, (this.height - panelH) / 2);
        colX1 = panelX + 12;
        colX2 = colX1 + COL_W + GAP;
        rowY0 = panelY + 34;

        // ---------- Linke Spalte ----------
        EditBox name = new EditBox(this.font, colX1, rowY(0), COL_W, 20, Component.literal("Name"));
        name.setMaxLength(24);
        name.setValue(m.name);
        name.setResponder(s -> m.name = s.isBlank() ? "Makro" : s);
        addRenderableWidget(name);

        addRenderableWidget(Button.builder(Component.literal(listen == 1 ? "§eTaste drücken..." : KeyUtil.name(m.trigger)), b -> {
            listen = 1;
            armed = false;
            rebuildWidgets();
        }).bounds(colX1, rowY(1), COL_W, 20).build());

        addRenderableWidget(Button.builder(Component.literal(m.action.label), b -> {
            m.action = m.action.next();
            rebuildWidgets();
        }).bounds(colX1, rowY(2), COL_W, 20).build());

        addRenderableWidget(Button.builder(Component.literal(m.mode.label), b -> {
            m.mode = m.mode.next();
            rebuildWidgets();
        }).bounds(colX1, rowY(3), COL_W, 20).build());

        addRenderableWidget(Button.builder(Component.literal(listen == 2 ? "§eTaste drücken..." : KeyUtil.name(m.switchKey)), b -> {
            listen = 2;
            armed = false;
            rebuildWidgets();
        }).bounds(colX1, rowY(4), COL_W, 20).build());

        // ---------- Rechte Spalte ----------
        addNumber(colX2, rowY(0), m.delayMs, v -> m.delayMs = v);
        addNumber(colX2, rowY(1), m.jitterMs, v -> m.jitterMs = v);
        addNumber(colX2, rowY(2), m.holdMs, v -> m.holdMs = v);
        addNumber(colX2, rowY(3), m.maxRepeats, v -> m.maxRepeats = v);
        addNumber(colX2, rowY(4), m.maxSeconds, v -> m.maxSeconds = v);

        // ---------- Fusszeile ----------
        int fy = panelY + panelH - 28;
        addRenderableWidget(Button.builder(
            Component.literal("Original-Taste sperren: " + (m.blockOriginal ? "§aJA" : "§cNEIN")), b -> {
                m.blockOriginal = !m.blockOriginal;
                rebuildWidgets();
            }).bounds(colX1, fy, COL_W + 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
            .bounds(colX2 + COL_W - 90, fy, 90, 20).build());
    }

    private int rowY(int row) {
        return rowY0 + row * STRIDE + 10;
    }

    private void addNumber(int x, int y, int value, java.util.function.IntConsumer setter) {
        EditBox box = new EditBox(this.font, x, y, COL_W, 20, Component.literal(""));
        box.setMaxLength(6);
        box.setFilter(s -> s.matches("\\d*"));
        box.setValue(Integer.toString(value));
        box.setResponder(s -> {
            try {
                setter.accept(s.isEmpty() ? 0 : Integer.parseInt(s));
            } catch (NumberFormatException ignored) {
            }
        });
        addRenderableWidget(box);
    }

    @Override
    public void tick() {
        if (listen == 0) return;
        if (!armed) {
            if (!KeyUtil.anyDown()) armed = true;
            return;
        }
        int c = KeyUtil.pollPressed();
        if (c == KeyUtil.NOTHING_PRESSED) return;
        if (listen == 1) m.trigger = c;
        else m.switchKey = c;
        listen = 0;
        rebuildWidgets();
    }

    @Override
    public void onClose() {
        if (listen != 0) { // ESC bricht nur das Belegen ab
            listen = 0;
            rebuildWidgets();
            return;
        }
        MacroConfig.save();
        this.minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Ui.panel(g, panelX, panelY, panelW, panelH);
        g.drawString(this.font, "Makro bearbeiten", panelX + 12, panelY + 12, Ui.TEXT, true);
        g.drawString(this.font, "ENTF = Taste löschen, ESC = abbrechen", panelX + panelW - 12
            - this.font.width("ENTF = Taste löschen, ESC = abbrechen"), panelY + 12, Ui.DIM, false);

        label(g, colX1, 0, "Name");
        label(g, colX1, 1, "Auslöser-Taste");
        label(g, colX1, 2, "Aktion");
        label(g, colX1, 3, "Modus");
        label(g, colX1, 4, "Dieses Makro an/aus mit Taste");
        label(g, colX2, 0, "Verzögerung (ms)");
        label(g, colX2, 1, "Zufall +/- (ms)");
        label(g, colX2, 2, "Haltezeit pro Klick (ms)");
        label(g, colX2, 3, "Max. Wiederholungen (0 = ∞)");
        label(g, colX2, 4, "Max. Dauer in Sek. (0 = ∞)");

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void label(GuiGraphics g, int x, int row, String text) {
        g.drawString(this.font, text, x, rowY(row) - 10, Ui.DIM, false);
    }
}
