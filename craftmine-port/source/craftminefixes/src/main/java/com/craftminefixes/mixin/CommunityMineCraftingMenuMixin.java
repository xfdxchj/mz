package com.craftminefixes.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MineCraftingMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port of zly2006's Craftmine Fixes: dropping an item from the mine crafter
 * can leave the crafting menu in a permanently stuck state.
 */
@Mixin(MineCraftingMenu.class)
public abstract class CommunityMineCraftingMenuMixin {
    @Inject(method = "doClick", at = @At("HEAD"), cancellable = true)
    private void craftminefixes$preventMineCrafterDrop(
            int slotId, int button, ClickType clickType, Player player, CallbackInfo ci
    ) {
        if (clickType == ClickType.THROW) {
            ci.cancel();
        }
    }
}
