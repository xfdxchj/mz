package com.craftminefixes.mixin;

import com.craftminefixes.DebugLog;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.TheGame;
import net.minecraft.server.level.DimensionGenerator;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.WorldEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DimensionGenerator.class)
public abstract class DimensionGeneratorDebugMixin {
    @Inject(method = "generateDimension", at = @At("HEAD"))
    private static void craftminefixes$logGenerateHead(TheGame game, List<WorldEffect> effects, Optional<SpecialMine> special, CallbackInfoReturnable<DimensionGenerator.GeneratedDimension> cir) {
        DebugLog.log("DimensionGenerator.generateDimension HEAD: effects=" + effects.size() + ", special=" + special.map(SpecialMine::key).orElse("none"));
    }

    @Inject(method = "generateDimension", at = @At("RETURN"))
    private static void craftminefixes$logGenerateReturn(TheGame game, List<WorldEffect> effects, Optional<SpecialMine> special, CallbackInfoReturnable<DimensionGenerator.GeneratedDimension> cir) {
        DebugLog.log("DimensionGenerator.generateDimension RETURN: world generation data written");
    }
}
