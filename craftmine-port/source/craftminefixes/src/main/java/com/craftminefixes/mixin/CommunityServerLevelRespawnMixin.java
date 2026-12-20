package com.craftminefixes.mixin;

import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Removes the temporary one-HP modifier when a player returns to the hub.
 *
 * Adapted from zly2006/25w14craftmine-Bug-Fixes (LGPL-3.0-or-later).
 */
@Mixin(ServerLevel.class)
public abstract class CommunityServerLevelRespawnMixin {
    @Inject(method = "respawnPlayerIntoHub", at = @At("HEAD"))
    private void craftminefixes$clearOneHpModifier(ServerPlayer player, Consumer<ServerPlayer> consumer, CallbackInfo ci) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.removeModifier(ResourceLocation.withDefaultNamespace("one_hp"));
        }
    }
}
