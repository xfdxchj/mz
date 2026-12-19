package com.craftminefixes.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port of zly2006's Craftmine Fixes: delegate the shield's successful use
 * result to Item.use so the normal item-use path is preserved.
 */
@Mixin(ShieldItem.class)
public abstract class CommunityShieldItemMixin extends Item {
    protected CommunityShieldItemMixin(Properties properties) {
        super(properties);
    }

    @Inject(
            method = "use",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/InteractionResult;SUCCESS:Lnet/minecraft/world/InteractionResult$Success;"
            ),
            cancellable = true
    )
    private void craftminefixes$restoreNormalUseResult(
            Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        cir.setReturnValue(super.use(level, player, hand));
    }
}
