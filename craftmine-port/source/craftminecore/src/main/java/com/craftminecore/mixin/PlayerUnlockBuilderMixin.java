package com.craftminecore.mixin;

import net.minecraft.server.players.PlayerUnlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerUnlock.Builder.class)
public abstract class PlayerUnlockBuilderMixin {
    // 给所有未指定 exclusiveKey 的解锁补上自身 key，使其可在技能树中手动启用/停用。
    @Inject(method = "build", at = @At("RETURN"), cancellable = true)
    private void craftminecore$defaultExclusive(CallbackInfoReturnable<PlayerUnlock> cir) {
        PlayerUnlock unlock = cir.getReturnValue();
        if (unlock != null && unlock.exclusiveKey().isEmpty()) {
            cir.setReturnValue(new PlayerUnlock(
                    unlock.key(), unlock.parent(), unlock.disables(), unlock.display(),
                    unlock.activation(), unlock.onMineEnter(), unlock.madeVisibleBy(),
                    unlock.defaultVisibility(), unlock.experienceFactorForItemTag(),
                    unlock.experienceFactorForItem(), unlock.unlockPrice(), unlock.key()));
        }
    }
}
