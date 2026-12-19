package com.craftminefixes.mixin;

import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Refreshes the displayed Artisan Crafting result after taking the current result. */
@Mixin(ResultSlot.class)
public abstract class CommunityResultSlotMixin extends Slot {
    @Shadow @Final private CraftingContainer craftSlots;

    protected CommunityResultSlotMixin(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Inject(method = "onTake", at = @At("TAIL"))
    private void craftminefixes$refreshCraftingResult(Player player, ItemStack stack, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        RecipeManager manager = serverPlayer.theGame().getRecipeManager();
        Optional<RecipeHolder<CraftingRecipe>> recipe = manager.getRecipeFor(
            RecipeType.CRAFTING, this.craftSlots.asCraftInput(), serverPlayer.serverLevel()
        );
        recipe.ifPresent(holder -> this.set(holder.value().assemble(
            this.craftSlots.asCraftInput(), serverPlayer.theGame().registryAccess()
        )));
    }
}
