package com.keymacro;

import net.minecraft.client.KeyMapping;

/** Ein einzelnes Makro. Alles ausser "transient" wird in keymacro.json gespeichert. */
public class Macro {
    public String name = "Neues Makro";
    public boolean enabled = true;

    public int trigger = KeyUtil.NONE;      // Taste, die das Makro startet
    public int switchKey = KeyUtil.NONE;    // Taste, die dieses Makro an/aus schaltet
    public MacroAction action = MacroAction.ATTACK;
    public MacroMode mode = MacroMode.HOLD;

    public int delayMs = 100;       // Abstand zwischen zwei Auslösungen
    public int jitterMs = 0;        // zufällige Abweichung +/- in ms
    public int holdMs = 50;         // wie lange die Aktion pro Auslösung gedrückt bleibt
    public int maxRepeats = 0;      // 0 = unbegrenzt
    public int maxSeconds = 0;      // 0 = unbegrenzt
    public boolean blockOriginal = true; // Originalfunktion der Auslöser-Taste sperren

    // ---- Laufzeit (nicht gespeichert) ----
    public transient boolean wasDown, wasSwitch, running, heldByHoldMode;
    public transient long nextFire, startMs, releaseTick = -1;
    public transient int repeats;
    public transient KeyMapping heldMap;
}
