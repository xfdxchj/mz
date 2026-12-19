package com.craftminecore.mixin;

import com.craftminecore.ModWorldEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NaturalSpawner.class)
public class NaturalSpawnerSwarmMixin {
    @Unique
    private static final ThreadLocal<Boolean> craftminecore$inSwarm = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Inject(method = "spawnCategoryForChunk", at = @At("RETURN"))
    private static void craftminecore$doubleAttempts(MobCategory category, ServerLevel level, LevelChunk chunk,
            NaturalSpawner.SpawnPredicate predicate, NaturalSpawner.AfterSpawnCallback callback, CallbackInfo ci) {
        if (!level.isActive(ModWorldEffects.MONSTER_SWARM_EFFECT) || Boolean.TRUE.equals(craftminecore$inSwarm.get())) {
            return;
        }
        craftminecore$inSwarm.set(Boolean.TRUE);
        try {
            NaturalSpawner.spawnCategoryForChunk(category, level, chunk, predicate, callback);
        } finally {
            craftminecore$inSwarm.set(Boolean.FALSE);
        }
    }
}
