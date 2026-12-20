package com.keymacro.mixin;

import com.keymacro.MacroEngine;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sperrt die Originalfunktion einer Auslöser-Taste (z. B. Q = Item droppen). */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {

    @Inject(method = "click", at = @At("HEAD"), cancellable = true, require = 0)
    private static void keymacro$click(InputConstants.Key key, CallbackInfo ci) {
        if (MacroEngine.shouldBlock(key)) ci.cancel();
    }

    @Inject(method = "set", at = @At("HEAD"), cancellable = true, require = 0)
    private static void keymacro$set(InputConstants.Key key, boolean pressed, CallbackInfo ci) {
        if (pressed && MacroEngine.shouldBlock(key)) ci.cancel();
    }
}
