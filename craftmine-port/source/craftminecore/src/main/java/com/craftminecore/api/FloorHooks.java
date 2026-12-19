package com.craftminecore.api;

import com.craftminecore.CraftmineCore;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.mines.SpecialMine;

/**
 * 楼层运行时钩子的分发器（由 mixin 调用）。
 */
public final class FloorHooks {
    private FloorHooks() {
    }

    private record Entry(FloorStructureHook structure, FloorBossHook boss,
                         List<ResourceLocation> bossCandidates, float bossChance) {
    }

    private static final Map<String, Entry> HOOKS = new ConcurrentHashMap<>();

    static void install(String mineKey, FloorStructureHook structure, FloorBossHook boss,
                        List<ResourceLocation> bossCandidates, float bossChance) {
        if (structure != null || boss != null || !bossCandidates.isEmpty()) {
            HOOKS.put(mineKey, new Entry(structure, boss, List.copyOf(bossCandidates), bossChance));
        }
    }

    /** 由 ServerLevel.teleportAllPlayersToMine 在首次进入楼层时调用。 */
    public static void onFirstMineEnter(ServerLevel level) {
        SpecialMine mine = level.specialMine().orElse(null);
        if (mine == null) {
            return;
        }
        Entry entry = HOOKS.get(mine.key());
        if (entry == null || entry.structure() == null) {
            return;
        }
        try {
            entry.structure().place(new FloorContext(
                    level,
                    null,
                    ResourceLocation.parse(mine.key()),
                    level.serverLevelData.getLevelCount(),
                    level.getActiveEffects()));
        } catch (RuntimeException e) {
            CraftmineCore.LOGGER.error("Floor structure hook failed for {}", mine.key(), e);
        }
    }

    /** 由 ServerPlayer.onMineEntered 调用。 */
    public static void onPlayerMineEnter(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        SpecialMine mine = level.specialMine().orElse(null);
        if (mine == null) {
            return;
        }
        Entry entry = HOOKS.get(mine.key());
        if (entry == null || entry.boss() == null) {
            return;
        }
        try {
            entry.boss().spawnBoss(new FloorContext(
                    level,
                    player,
                    ResourceLocation.parse(mine.key()),
                    level.serverLevelData.getLevelCount(),
                    level.getActiveEffects()));
        } catch (RuntimeException e) {
            CraftmineCore.LOGGER.error("Floor boss hook failed for {}", mine.key(), e);
        }
    }

    /**
     * 由 NaturalSpawner mixin 在自然刷出一只生物后调用。
     * 对该楼层的每个候选 Boss 按 bossChance 独立判定，成功则按自然生成方式生成。
     */
    public static void onNaturalSpawn(ServerLevel level, BlockPos pos) {
        SpecialMine mine = level.specialMine().orElse(null);
        if (mine == null) {
            return;
        }
        Entry entry = HOOKS.get(mine.key());
        if (entry == null || entry.bossCandidates().isEmpty()) {
            return;
        }
        for (ResourceLocation id : entry.bossCandidates()) {
            if (level.random.nextFloat() < entry.bossChance()) {
                trySpawnBoss(level, id, pos);
            }
        }
    }

    private static void trySpawnBoss(ServerLevel level, ResourceLocation id, BlockPos pos) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id)
                .map(Holder.Reference::value).orElse(null);
        if (type == null || type.getCategory() == MobCategory.MISC) {
            return;
        }
        if (!SpawnPlacements.isSpawnPositionOk(type, level, pos)
                || !SpawnPlacements.checkSpawnRules(type, level, EntitySpawnReason.NATURAL, pos, level.random)
                || !level.noCollision(type.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5))) {
            return;
        }
        try {
            type.spawn(level, pos, EntitySpawnReason.NATURAL);
        } catch (RuntimeException e) {
            CraftmineCore.LOGGER.error("Failed to spawn floor boss {} at {}", id, pos, e);
        }
    }
}
