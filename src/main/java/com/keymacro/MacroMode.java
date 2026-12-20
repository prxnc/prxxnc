package com.keymacro;

public enum MacroMode {
    HOLD("Halten = wiederholen"),
    TOGGLE("Umschalten An/Aus"),
    CLICK("Einmal pro Druck"),
    HOLD_KEY("Taste gedrückt halten");

    public final String label;

    MacroMode(String label) {
        this.label = label;
    }

    public MacroMode next() {
        MacroMode[] v = values();
        return v[(ordinal() + 1) % v.length];
    }
}
