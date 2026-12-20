package com.keymacro;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.concurrent.ThreadLocalRandom;

public final class MacroEngine {
    /** true, solange wir selbst Tasten simulieren (damit unser Mixin das nicht blockiert). */
    public static boolean injecting = false;
    private static long tickCounter = 0;

    private MacroEngine() {}

    public static void tick(Minecraft mc) {
        tickCounter++;
        MacroConfig cfg = MacroConfig.get();
        if (mc.player == null || mc.level == null) {
            for (Macro m : cfg.macros) stop(m);
            return;
        }

        boolean inGame = mc.screen == null;

        // Master-Taste: alle Makros an/aus
        boolean mDown = KeyUtil.isDown(cfg.masterKey);
        if (mDown && !cfg.masterWasDown && inGame) {
            cfg.globalEnabled = !cfg.globalEnabled;
            MacroConfig.save();
            msg(mc, cfg.globalEnabled ? "§aPrxnc Mod: Alle Makros AN" : "§cPrxnc Mod: Alle Makros AUS");
        }
        cfg.masterWasDown = mDown;

        long now = System.currentTimeMillis();
        for (Macro m : cfg.macros) {
            // Zeit für das Loslassen der simulierten Taste?
            if (m.heldMap != null && !m.heldByHoldMode && tickCounter >= m.releaseTick) {
                m.heldMap.setDown(false);
                m.heldMap = null;
            }

            boolean down = KeyUtil.isDown(m.trigger);
            boolean sw = KeyUtil.isDown(m.switchKey);
            boolean downEdge = down && !m.wasDown;
            boolean swEdge = sw && !m.wasSwitch;
            m.wasDown = down;
            m.wasSwitch = sw;

            if (!cfg.globalEnabled) {
                stop(m);
                continue;
            }
            if (!inGame) { // Menü/Chat offen: nichts auslösen, gehaltene Tasten loslassen
                release(m);
                continue;
            }

            if (swEdge) {
                m.enabled = !m.enabled;
                MacroConfig.save();
                msg(mc, (m.enabled ? "§a" : "§c") + m.name + (m.enabled ? ": AN" : ": AUS"));
                if (!m.enabled) stop(m);
            }
            if (!m.enabled || m.trigger == KeyUtil.NONE) continue;

            switch (m.mode) {
                case CLICK -> {
                    if (downEdge) fire(mc, m);
                }
                case HOLD -> {
                    if (downEdge) begin(m, now);
                    if (!down) m.running = false;
                }
                case TOGGLE -> {
                    if (downEdge) {
                        if (m.running) {
                            m.running = false;
                            msg(mc, "§c" + m.name + ": AUS");
                        } else {
                            begin(m, now);
                            msg(mc, "§a" + m.name + ": läuft");
                        }
                    }
                }
                case HOLD_KEY -> {
                    KeyMapping km = m.action.resolve(mc.options);
                    if (down) {
                        injecting = true;
                        try {
                            if (downEdge) KeyMapping.click(KeyBindingHelper.getBoundKeyOf(km));
                            km.setDown(true);
                        } finally {
                            injecting = false;
                        }
                        m.heldMap = km;
                        m.heldByHoldMode = true;
                    } else {
                        release(m);
                    }
                }
            }

            if (m.running) pump(mc, m, now);
        }
    }

    private static void begin(Macro m, long now) {
        m.running = true;
        m.repeats = 0;
        m.startMs = now;
        m.nextFire = now;
    }

    private static void pump(Minecraft mc, Macro m, long now) {
        if (now >= m.nextFire) {
            fire(mc, m);
            m.repeats++;
            int jitter = m.jitterMs > 0 ? ThreadLocalRandom.current().nextInt(-m.jitterMs, m.jitterMs + 1) : 0;
            m.nextFire = now + Math.max(0, m.delayMs + jitter);
        }
        boolean repLimit = m.maxRepeats > 0 && m.repeats >= m.maxRepeats;
        boolean timeLimit = m.maxSeconds > 0 && now - m.startMs >= m.maxSeconds * 1000L;
        if (repLimit || timeLimit) {
            m.running = false;
            if (m.mode == MacroMode.TOGGLE) msg(mc, "§e" + m.name + ": Limit erreicht, gestoppt");
        }
    }

    /** Simuliert die Aktion einmal. */
    private static void fire(Minecraft mc, Macro m) {
        KeyMapping km = m.action.resolve(mc.options);
        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(km);
        injecting = true;
        try {
            KeyMapping.click(key);
            km.setDown(true);
        } finally {
            injecting = false;
        }
        m.heldMap = km;
        m.heldByHoldMode = false;
        m.releaseTick = tickCounter + Math.max(1, (m.holdMs + 49) / 50);
    }

    private static void release(Macro m) {
        if (m.heldMap != null) {
            m.heldMap.setDown(false);
            m.heldMap = null;
        }
        m.heldByHoldMode = false;
    }

    private static void stop(Macro m) {
        m.running = false;
        release(m);
    }

    /** Wird vom Mixin gefragt: Soll das normale Drücken dieser Taste unterdrückt werden? */
    public static boolean shouldBlock(InputConstants.Key key) {
        if (injecting) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return false;
        MacroConfig cfg = MacroConfig.get();
        if (!cfg.globalEnabled) return false;
        int code = KeyUtil.fromKey(key);
        for (Macro m : cfg.macros) {
            if (m.enabled && m.blockOriginal && m.trigger != KeyUtil.NONE && m.trigger == code) return true;
        }
        return false;
    }

    public static void msg(Minecraft mc, String text) {
        if (MacroConfig.get().showMessages && mc.player != null) {
            mc.player.displayClientMessage(Component.literal(text), true);
        }
    }
}
