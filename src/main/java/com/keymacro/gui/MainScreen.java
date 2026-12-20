package com.keymacro.gui;

import com.keymacro.KeyUtil;
import com.keymacro.Macro;
import com.keymacro.MacroConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class MainScreen extends Screen {
    private static final int W = 360;
    private static final int ROWS = 5;
    private static final int ROW_H = 28;

    private final Screen parent;
    private int page = 0;
    private int listenFor = 0; // 1 = Master-Taste
    private boolean armed = false;
    private int panelX, panelY, panelH;

    public MainScreen(Screen parent) {
        super(Component.literal("Prxnc Mod"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        MacroConfig cfg = MacroConfig.get();
        List<Macro> macros = cfg.macros;
        int maxPage = Math.max(0, (macros.size() - 1) / ROWS);
        if (page > maxPage) page = maxPage;

        panelH = 36 + 24 + ROWS * ROW_H + 36;
        panelX = (this.width - W) / 2;
        panelY = Math.max(6, (this.height - panelH) / 2);

        int x = panelX + 10;
        int y = panelY + 30;

        // Kopfzeile: Alles an/aus, Master-Taste, Meldungen
        addRenderableWidget(Button.builder(
            Component.literal(cfg.globalEnabled ? "§aAlle: AN" : "§cAlle: AUS"), b -> {
                cfg.globalEnabled = !cfg.globalEnabled;
                MacroConfig.save();
                rebuildWidgets();
            }).bounds(x, y, 80, 20).build());

        String masterText = listenFor == 1 ? "§eTaste drücken..." : "Master-Taste: " + KeyUtil.name(cfg.masterKey);
        addRenderableWidget(Button.builder(Component.literal(masterText), b -> {
            listenFor = 1;
            armed = false;
            rebuildWidgets();
        }).bounds(x + 85, y, 150, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal("Meldungen: " + (cfg.showMessages ? "§aAN" : "§cAUS")), b -> {
                cfg.showMessages = !cfg.showMessages;
                MacroConfig.save();
                rebuildWidgets();
            }).bounds(x + 240, y, 100, 20).build());

        // Liste
        int listY = y + 28;
        for (int i = 0; i < ROWS; i++) {
            int idx = page * ROWS + i;
            if (idx >= macros.size()) break;
            Macro m = macros.get(idx);
            int ry = listY + i * ROW_H;
            addRenderableWidget(Button.builder(Component.literal(m.enabled ? "§aAN" : "§cAUS"), b -> {
                m.enabled = !m.enabled;
                MacroConfig.save();
                rebuildWidgets();
            }).bounds(panelX + W - 10 - 150, ry + 4, 38, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Bearbeiten"), b ->
                this.minecraft.setScreen(new EditScreen(this, m))
            ).bounds(panelX + W - 10 - 108, ry + 4, 76, 20).build());
            addRenderableWidget(Button.builder(Component.literal("§cX"), b -> {
                macros.remove(m);
                MacroConfig.save();
                rebuildWidgets();
            }).bounds(panelX + W - 10 - 28, ry + 4, 20, 20).build());
        }

        // Fusszeile
        int fy = panelY + panelH - 28;
        addRenderableWidget(Button.builder(Component.literal("+ Neues Makro"), b -> {
            Macro m = new Macro();
            macros.add(m);
            MacroConfig.save();
            this.minecraft.setScreen(new EditScreen(this, m));
        }).bounds(x, fy, 110, 20).build());

        Button prev = Button.builder(Component.literal("<"), b -> {
            page--;
            rebuildWidgets();
        }).bounds(x + 120, fy, 20, 20).build();
        prev.active = page > 0;
        addRenderableWidget(prev);

        Button next = Button.builder(Component.literal(">"), b -> {
            page++;
            rebuildWidgets();
        }).bounds(x + 190, fy, 20, 20).build();
        next.active = page < maxPage;
        addRenderableWidget(next);

        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
            .bounds(panelX + W - 10 - 90, fy, 90, 20).build());
    }

    @Override
    public void tick() {
        if (listenFor == 1) {
            if (!armed) {
                if (!KeyUtil.anyDown()) armed = true;
                return;
            }
            int c = KeyUtil.pollPressed();
            if (c != KeyUtil.NOTHING_PRESSED) {
                MacroConfig.get().masterKey = c;
                MacroConfig.save();
                listenFor = 0;
                rebuildWidgets();
            }
        }
    }

    @Override
    public void onClose() {
        if (listenFor != 0) { // ESC bricht nur das Belegen ab
            listenFor = 0;
            rebuildWidgets();
            return;
        }
        MacroConfig.save();
        this.minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Ui.panel(g, panelX, panelY, W, panelH);
        g.drawString(this.font, "Prxnc Mod", panelX + 10, panelY + 10, Ui.TEXT, true);
        g.drawString(this.font, "Tasten-Makros", panelX + 10 + this.font.width("Prxnc Mod ") + 2, panelY + 10, Ui.DIM, false);

        List<Macro> macros = MacroConfig.get().macros;
        int listY = panelY + 30 + 28;
        for (int i = 0; i < ROWS; i++) {
            int idx = page * ROWS + i;
            if (idx >= macros.size()) break;
            Macro m = macros.get(idx);
            int ry = listY + i * ROW_H;
            g.fill(panelX + 8, ry, panelX + W - 8, ry + ROW_H - 2, Ui.ROW);
            g.fill(panelX + 8, ry, panelX + 10, ry + ROW_H - 2, m.enabled ? Ui.GREEN : Ui.RED);
            g.drawString(this.font, trim(m.name, 150), panelX + 16, ry + 4, Ui.TEXT, false);
            String sum = KeyUtil.name(m.trigger) + " > " + m.action.label + "  |  "
                + (m.mode == com.keymacro.MacroMode.CLICK || m.mode == com.keymacro.MacroMode.HOLD_KEY
                    ? m.mode.label : m.delayMs + " ms");
            g.drawString(this.font, trim(sum, 170), panelX + 16, ry + 15, Ui.DIM, false);
        }
        if (macros.isEmpty()) {
            g.drawCenteredString(this.font, "Noch keine Makros. Klicke auf \"+ Neues Makro\".",
                this.width / 2, listY + 40, Ui.DIM);
        }
        int maxPage = Math.max(0, (macros.size() - 1) / ROWS);
        g.drawCenteredString(this.font, (page + 1) + " / " + (maxPage + 1),
            panelX + 10 + 165, panelY + panelH - 22, Ui.DIM);

        super.render(g, mouseX, mouseY, partialTick);
    }

    private String trim(String s, int maxPx) {
        if (this.font.width(s) <= maxPx) return s;
        while (s.length() > 1 && this.font.width(s + "...") > maxPx) s = s.substring(0, s.length() - 1);
        return s + "...";
    }
}
