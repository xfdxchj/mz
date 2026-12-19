package com.craftminefixes.mixin;

import com.craftminefixes.DebugLog;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelDebugMixin {
    @Inject(method = "leaveForMine(Lnet/minecraft/core/BlockPos;ZLjava/util/Optional;)V", at = @At("HEAD"))
    private void craftminefixes$logLeaveForMine(BlockPos pos, boolean revisit, Optional<UUID> only, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        DebugLog.log("ServerLevel.leaveForMine HEAD: dim=" + self.dimension().location() + ", pos=" + pos + ", revisit=" + revisit + ", only=" + only);
    }

    @Inject(method = "leaveForMine(Lnet/minecraft/core/BlockPos;ZLjava/util/Optional;)V", at = @At("RETURN"))
    private void craftminefixes$logLeaveForMineReturn(BlockPos pos, boolean revisit, Optional<UUID> only, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        DebugLog.log("ServerLevel.leaveForMine RETURN: dim=" + self.dimension().location());
    }

    @Inject(method = "teleportAllPlayersToMine(ZLjava/util/Optional;)V", at = @At("HEAD"))
    private void craftminefixes$logTeleportHead(boolean revisit, Optional<UUID> only, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        DebugLog.log("ServerLevel.teleportAllPlayersToMine HEAD: dim=" + self.dimension().location() + ", revisit=" + revisit + ", only=" + only);
    }

    @Inject(method = "teleportAllPlayersToMine(ZLjava/util/Optional;)V", at = @At("RETURN"))
    private void craftminefixes$logTeleportReturn(boolean revisit, Optional<UUID> only, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        DebugLog.log("ServerLevel.teleportAllPlayersToMine RETURN: dim=" + self.dimension().location());
    }
}
