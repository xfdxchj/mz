package com.craftminecore.mixin;

import com.craftminecore.ModWorldEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.mines.MineSpawnStrategy;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MineSpawnStrategy.class)
public class MineSpawnStrategyMixin {
    @Inject(method = "getSpawnPosition", at = @At("RETURN"), cancellable = true)
    private void craftminecore$mineshaftSpawn(ServerLevel level, CallbackInfoReturnable<Vec3> cir) {
        if (level.isActive(ModWorldEffects.ENDLESS_MINESHAFT_EFFECT)) {
            cir.setReturnValue(new Vec3(2.5, 8.0, 2.5));
        }
    }
}
