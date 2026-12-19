package com.craftminefixes.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MineCraftingMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents throwing items out of the special mine-crafting menu. The vanilla THROW
 * click path can leave the menu in an invalid state and stall the game.
 *
 * Adapted from zly2006/25w14craftmine-Bug-Fixes (LGPL-3.0-or-later).
 */
@Mixin(MineCraftingMenu.class)
public abstract class CommunityMineCraftingMenuMixin {
    @Inject(method = "doClick", at = @At("HEAD"), cancellable = true)
    private void craftminefixes$blockThrow(int slot, int button, ClickType clickType, Player player, CallbackInfo ci) {
        if (clickType == ClickType.THROW) {
            ci.cancel();
        }
    }
}
