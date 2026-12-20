package com.craftminefixes.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps completed-mine cleanup running after reconnects, rather than leaving a player
 * stranded in a completed mine.
 *
 * Adapted from zly2006/25w14craftmine-Bug-Fixes (LGPL-3.0-or-later).
 */
@Mixin(ServerPlayer.class)
public abstract class CommunityServerPlayerTickMixin {
    @Shadow public abstract ServerLevel serverLevel();
    @Shadow public abstract boolean isRevisiting();

    @Inject(method = "tick", at = @At("HEAD"))
    private void craftminefixes$processCompletedMine(CallbackInfo ci) {
        ServerLevel level = this.serverLevel();
        if (level.isMineCompleted() && !this.isRevisiting()) {
            ((CommunityServerLevelInvoker) (Object) level).craftminefixes$invokeHandleCompletedMine();
        }
    }
}
