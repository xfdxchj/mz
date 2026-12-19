package com.craftminefixes.mixin;

import com.craftminefixes.DebugLog;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TheGame;
import net.minecraft.server.level.progress.ChunkProgressListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TheGame.class)
public abstract class TheGameDebugMixin {
    @Inject(method = "prepareLevels", at = @At("HEAD"))
    private void craftminefixes$logPrepareHead(MinecraftServer server, ChunkProgressListener listener, CallbackInfo ci) {
        DebugLog.log("TheGame.prepareLevels HEAD");
    }

    @Inject(method = "prepareLevels", at = @At("RETURN"))
    private void craftminefixes$logPrepareReturn(MinecraftServer server, ChunkProgressListener listener, CallbackInfo ci) {
        DebugLog.log("TheGame.prepareLevels RETURN: start-region world generation done");
    }
}
