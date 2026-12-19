package com.craftminefixes.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Port of zly2006's Craftmine Fixes: clear the One HP modifier when
 * a player is returned to the hub.
 */
@Mixin(ServerLevel.class)
public abstract class CommunityOneHpRespawnMixin {
    @Inject(method = "respawnPlayerIntoHub", at = @At("HEAD"))
    private void craftminefixes$clearOneHpModifier(
            ServerPlayer player, Consumer<ServerPlayer> consumer, CallbackInfo ci
    ) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.removeModifier(ResourceLocation.withDefaultNamespace("one_hp"));
        }
    }
}
