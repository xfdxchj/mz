package com.craftminefixes.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port of zly2006's Craftmine Fixes: ensure a player who reconnects to a
 * completed mine is processed by the completed-mine transition.
 */
@Mixin(ServerPlayer.class)
public abstract class CommunityCompletedMineMixin {
    @Shadow public abstract ServerLevel serverLevel();
    @Shadow public abstract boolean isRevisiting();

    @Inject(method = "tick", at = @At("HEAD"))
    private void craftminefixes$processCompletedMine(CallbackInfo ci) {
        ServerLevel level = this.serverLevel();
        if (level.isMineCompleted() && !this.isRevisiting()) {
            level.handleCompletedMine();
        }
    }
}
