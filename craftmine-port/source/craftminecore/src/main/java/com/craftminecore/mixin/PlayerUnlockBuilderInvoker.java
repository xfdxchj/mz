package com.craftminecore.mixin;

import net.minecraft.server.players.PlayerUnlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PlayerUnlock.Builder.class)
public interface PlayerUnlockBuilderInvoker {
    @Invoker("build")
    PlayerUnlock callBuild();
}
