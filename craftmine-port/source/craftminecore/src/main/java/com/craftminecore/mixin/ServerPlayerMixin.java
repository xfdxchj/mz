package com.craftminecore.mixin;

import com.craftminecore.api.FloorHooks;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "onMineEntered", at = @At("RETURN"))
    private void craftminecore$afterMineEntered(CallbackInfo ci) {
        FloorHooks.onPlayerMineEnter((ServerPlayer) (Object) this);
    }
}
