package com.craftminefixes.mixin;

import com.craftminefixes.CommunityItemStackIterator;
import java.util.Iterator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Includes stacks nested in bundles/container items when mine inventory cleanup runs. */
@Mixin(ServerLevel.class)
public abstract class CommunityServerLevelMineCleanupMixin {
    @Redirect(
        method = "cleanInventoryAndReward",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;iterator()Ljava/util/Iterator;")
    )
    private Iterator<ItemStack> craftminefixes$includeNestedStacks(Inventory inventory) {
        return new CommunityItemStackIterator(inventory.iterator());
    }

    @Redirect(
        method = "respawnPlayersIntoHub",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;isMineWon()Z", ordinal = 1)
    )
    private boolean craftminefixes$allowLostMineCleanup(ServerLevel level) {
        return level.isMineCompleted();
    }
}
