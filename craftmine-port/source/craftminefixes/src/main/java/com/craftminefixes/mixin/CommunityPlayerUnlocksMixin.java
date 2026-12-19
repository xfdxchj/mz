package com.craftminefixes.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerUnlocks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Restores the Dragon Fire unlock condition for the Sorcerer Supreme unlock. */
@Mixin(PlayerUnlocks.class)
public abstract class CommunityPlayerUnlocksMixin {
    @Inject(method = "method_69247", at = @At("HEAD"), cancellable = true)
    private static void craftminefixes$dragonFire(ServerLevel level, ServerPlayer player, DamageSource source,
            Float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!player.isUnlocked(PlayerUnlocks.SORCERER_SUPREME)) {
            cir.setReturnValue(false);
        } else {
            cir.setReturnValue(source.getDirectEntity() instanceof AreaEffectCloud
                    && source.getEntity() instanceof EnderDragon);
        }
    }
}
