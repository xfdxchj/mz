package com.craftminecore.api;

/**
 * Boss 钩子：玩家进入楼层时调用，可在此生成/战斗 Boss。
 */
@FunctionalInterface
public interface FloorBossHook {
    void spawnBoss(FloorContext context);
}
