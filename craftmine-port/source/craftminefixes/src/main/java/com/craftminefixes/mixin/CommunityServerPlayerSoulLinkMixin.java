package com.craftminefixes.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Prevents Soul Link's magic-damage recursion from re-entering hurtServer indefinitely. */
@Mixin(ServerPlayer.class)
public abstract class CommunityServerPlayerSoulLinkMixin {
    @Redirect(
        method = "hurtServer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z")
    )
    private boolean craftminefixes$stopSoulLinkRecursion(ServerPlayer target, ServerLevel level,
            DamageSource source, float amount) {
        if (source.is(DamageTypes.MAGIC)) return false;
        return target.hurtServer(level, source, amount);
    }
}
