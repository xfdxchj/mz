package com.craftminefixes.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Temporary debug mixin: logs every screen / overlay change and every pauseGame call with a
 * short stack trace so we can find out what is pausing the game during mine entry.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftDebugMixin {
    private static final Logger CRAFTMINEFIXES_DEBUG = LoggerFactory.getLogger("craftminefixes-debug");

    @Shadow
    public Screen screen;

    @Inject(method = "setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"))
    private void craftminefixes$logSetScreen(Screen screen, CallbackInfo ci) {
        craftminefixes$log("setScreen -> " + (screen == null ? "null" : screen.getClass().getName()));
    }

    @Inject(method = "setOverlay", at = @At("HEAD"))
    private void craftminefixes$logSetOverlay(Overlay overlay, CallbackInfo ci) {
        craftminefixes$log("setOverlay -> " + (overlay == null ? "null" : overlay.getClass().getName()));
    }

    @Inject(method = "pauseGame", at = @At("HEAD"))
    private void craftminefixes$logPauseGame(boolean showPauseMenu, CallbackInfo ci) {
        if (this.screen == null) {
            craftminefixes$log("pauseGame(" + showPauseMenu + ")");
        }
    }

    @Inject(method = "setWindowActive", at = @At("HEAD"))
    private void craftminefixes$logSetWindowActive(boolean active, CallbackInfo ci) {
        craftminefixes$log("setWindowActive(" + active + ")");
    }

    private static void craftminefixes$log(String message) {
        StackTraceElement[] trace = new Throwable().getStackTrace();
        StringBuilder sb = new StringBuilder();
        sb.append("[craftminefixes-debug] ").append(message);
        for (int i = 1; i < Math.min(trace.length, 12); i++) {
            sb.append(" |").append(trace[i].toString());
        }
        CRAFTMINEFIXES_DEBUG.info(sb.toString());
    }
}
