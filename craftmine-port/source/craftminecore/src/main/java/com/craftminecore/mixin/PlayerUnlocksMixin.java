package com.craftminecore.mixin;

import net.minecraft.server.players.PlayerUnlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(PlayerUnlocks.class)
public abstract class PlayerUnlocksMixin {
    // 多段跳升级链原本是 10 级（jump_king + jump_king_2..10），改为 3 级。
    @ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 10, ordinal = 23))
    private static int craftminecore$reduceJumpUpgrades(int value) {
        return 3;
    }
}
