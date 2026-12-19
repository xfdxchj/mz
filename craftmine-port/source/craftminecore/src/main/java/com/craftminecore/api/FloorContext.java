package com.craftminecore.api;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.mines.WorldEffect;

/**
 * 楼层钩子收到的上下文。
 *
 * @param level        当前楼层所在的服务端世界
 * @param player       触发钩子的玩家；结构钩子首次进入时为 null
 * @param floorId      楼层 id（与注册时传入的 ResourceLocation 相同）
 * @param enteredCount 本局进入世界次数（= 怪物最大等级）
 * @param effects      本层激活的世界效果列表
 */
public record FloorContext(
        ServerLevel level,
        ServerPlayer player,
        ResourceLocation floorId,
        int enteredCount,
        List<WorldEffect> effects) {
}
