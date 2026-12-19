package com.craftminecore.mixin;

import com.craftminecore.ModWorldEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.mines.WorldEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Shadow
    public abstract boolean isActive(WorldEffect effect);

    @Inject(method = "getIsBouncy", at = @At("RETURN"), cancellable = true)
    private void craftminecore$bouncy(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && this.isActive(ModWorldEffects.SLIME_BLOCKS_EFFECT)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getSharedSpawnPos", at = @At("HEAD"), cancellable = true)
    private void craftminecore$voidSpawn(CallbackInfoReturnable<BlockPos> cir) {
        if (this.isActive(ModWorldEffects.VOID_WORLD_EFFECT)) {
            cir.setReturnValue(new BlockPos(0, 64, 0));
        }
    }
}
