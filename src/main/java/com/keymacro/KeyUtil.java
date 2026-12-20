package com.keymacro;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

/** Tasten als int: >= 0 Tastatur (GLFW), <= -100 Maus (-100 - Knopf), -1 = keine. */
public final class KeyUtil {
    public static final int NONE = -1;
    public static final int NOTHING_PRESSED = Integer.MIN_VALUE;

    private static final int[][] VALID_KEYS = {
        {32, 32}, {39, 39}, {44, 57}, {59, 59}, {61, 61}, {65, 93}, {96, 96}, {161, 162},
        {257, 269}, {280, 284}, {290, 314}, {320, 336}, {340, 348}
    };

    private KeyUtil() {}

    public static boolean isMouse(int c) {
        return c <= -100;
    }

    public static boolean isDown(int c) {
        if (c == NONE) return false;
        long w = GLFW.glfwGetCurrentContext();
        if (w == 0L) return false;
        if (isMouse(c)) return GLFW.glfwGetMouseButton(w, -100 - c) == GLFW.GLFW_PRESS;
        return GLFW.glfwGetKey(w, c) == GLFW.GLFW_PRESS;
    }

    public static String name(int c) {
        if (c == NONE) return "---";
        InputConstants.Key k = isMouse(c)
            ? InputConstants.Type.MOUSE.getOrCreate(-100 - c)
            : InputConstants.Type.KEYSYM.getOrCreate(c);
        return k.getDisplayName().getString();
    }

    public static int fromKey(InputConstants.Key k) {
        return k.getType() == InputConstants.Type.MOUSE ? -100 - k.getValue() : k.getValue();
    }

    public static boolean anyDown() {
        return poll(true) != NOTHING_PRESSED;
    }

    /** Erste gedrückte Taste/Maustaste. ENTF/Backspace liefern NONE (= Belegung löschen). ESC wird ignoriert. */
    public static int pollPressed() {
        return poll(false);
    }

    private static int poll(boolean raw) {
        long w = GLFW.glfwGetCurrentContext();
        if (w == 0L) return NOTHING_PRESSED;
        for (int b = 0; b <= 7; b++) {
            if (GLFW.glfwGetMouseButton(w, b) == GLFW.GLFW_PRESS) return -100 - b;
        }
        for (int[] r : VALID_KEYS) {
            for (int k = r[0]; k <= r[1]; k++) {
                if (GLFW.glfwGetKey(w, k) == GLFW.GLFW_PRESS) {
                    if (!raw && (k == GLFW.GLFW_KEY_DELETE || k == GLFW.GLFW_KEY_BACKSPACE)) return NONE;
                    return k;
                }
            }
        }
        if (raw && GLFW.glfwGetKey(w, GLFW.GLFW_KEY_ESCAPE) == GLFW.GLFW_PRESS) return GLFW.GLFW_KEY_ESCAPE;
        return NOTHING_PRESSED;
    }
}
