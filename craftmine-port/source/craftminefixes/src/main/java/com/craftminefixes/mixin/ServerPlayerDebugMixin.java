package com.craftminefixes.mixin;

import com.craftminefixes.DebugLog;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerDebugMixin {
    @Inject(method = "onMineEntered", at = @At("HEAD"))
    private void craftminefixes$logOnMineEntered(CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        DebugLog.log("ServerPlayer.onMineEntered: player=" + self.getScoreboardName() + ", dim=" + self.level().dimension().location() + ", pos=" + self.blockPosition());
    }
}
