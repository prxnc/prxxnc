package com.keymacro;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;

/** Alles, was ein Makro auslösen kann (jeweils die normale Minecraft-Steuerung). */
public enum MacroAction {
    ATTACK("Linksklick"),
    USE("Rechtsklick"),
    PICK("Mittelklick (Block wählen)"),
    JUMP("Springen"),
    SNEAK("Schleichen"),
    SPRINT("Sprinten"),
    FORWARD("Vorwärts"),
    BACK("Rückwärts"),
    LEFT("Links gehen"),
    RIGHT("Rechts gehen"),
    DROP("Item fallen lassen"),
    SWAP("Offhand tauschen"),
    SLOT1("Hotbar 1"), SLOT2("Hotbar 2"), SLOT3("Hotbar 3"),
    SLOT4("Hotbar 4"), SLOT5("Hotbar 5"), SLOT6("Hotbar 6"),
    SLOT7("Hotbar 7"), SLOT8("Hotbar 8"), SLOT9("Hotbar 9");

    public final String label;

    MacroAction(String label) {
        this.label = label;
    }

    public KeyMapping resolve(Options o) {
        return switch (this) {
            case ATTACK -> o.keyAttack;
            case USE -> o.keyUse;
            case PICK -> o.keyPickItem;
            case JUMP -> o.keyJump;
            case SNEAK -> o.keyShift;
            case SPRINT -> o.keySprint;
            case FORWARD -> o.keyUp;
            case BACK -> o.keyDown;
            case LEFT -> o.keyLeft;
            case RIGHT -> o.keyRight;
            case DROP -> o.keyDrop;
            case SWAP -> o.keySwapOffhand;
            default -> o.keyHotbarSlots[ordinal() - SLOT1.ordinal()];
        };
    }

    public MacroAction next() {
        MacroAction[] v = values();
        return v[(ordinal() + 1) % v.length];
    }
}
