package com.craftminefixes.mixin;

import com.craftminefixes.DebugLog;
import net.minecraft.core.BlockPos;
import net.minecraft.world.MineData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MineData.class)
public abstract class MineDataDebugMixin {
    @Inject(method = "countDown", at = @At("HEAD"))
    private void craftminefixes$logCountDown(CallbackInfoReturnable<Boolean> cir) {
        MineData self = (MineData) (Object) this;
        int cd = self.getLeaveCountdown();
        if (cd % 20 == 0 || cd <= 1) {
            DebugLog.log("MineData.countDown: leaveCountdown=" + cd + " (before decrement)");
        }
    }

    @Inject(method = "toggledMineTravellingBlock", at = @At("HEAD"))
    private void craftminefixes$logToggled(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MineData self = (MineData) (Object) this;
        DebugLog.log("MineData.toggledMineTravellingBlock: pos=" + pos + ", currentlyActivated=" + self.getTravellingBlockActivated());
    }

    @Inject(method = "resetCountdown", at = @At("HEAD"))
    private void craftminefixes$logResetCountdown(CallbackInfo ci) {
        DebugLog.log("MineData.resetCountdown: -> 200");
    }
}
