package com.craftminecore.mixin;

import net.minecraft.world.level.mines.WorldEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WorldEffect.Builder.class)
public interface WorldEffectBuilderInvoker {
    @Invoker("build")
    WorldEffect craftminecore$build();
}
