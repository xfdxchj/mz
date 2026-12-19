package com.craftminecore.api;

/**
 * 结构钩子：楼层维度首次加载（首次进入）时调用，可在此放置结构。
 */
@FunctionalInterface
public interface FloorStructureHook {
    void place(FloorContext context);
}
