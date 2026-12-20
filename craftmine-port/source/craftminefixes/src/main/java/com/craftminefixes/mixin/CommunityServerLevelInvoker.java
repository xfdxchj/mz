package com.craftminefixes.mixin;

import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Accesses the private completed-mine transition used by the original community patch. */
@Mixin(ServerLevel.class)
public interface CommunityServerLevelInvoker {
    @Invoker("handleCompletedMine")
    void craftminefixes$invokeHandleCompletedMine();
}
