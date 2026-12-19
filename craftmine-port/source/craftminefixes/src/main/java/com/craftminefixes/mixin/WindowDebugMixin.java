package com.craftminefixes.mixin;

import com.craftminefixes.DebugLog;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class WindowDebugMixin {
    @Inject(method = "onFocus(JZ)V", at = @At("HEAD"))
    private void craftminefixes$logWindowFocus(long handle, boolean focused, CallbackInfo ci) {
        DebugLog.logStack("Window.onFocus(handle=" + handle + ", focused=" + focused + ")");
    }
}
