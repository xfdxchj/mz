package com.craftminecore.api;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.UnlockCondition;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.WorldEffect;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * 楼层（SpecialMine）构建器。
 */
public final class FloorBuilder {
    private final ResourceLocation id;
    private final List<WorldEffect> requiredEffects = new ArrayList<>();
    private final List<List<WorldEffect>> oneOfGroups = new ArrayList<>();
    private int extraRandom = 0;
    private final List<UnlockCondition> unlockConditions = new ArrayList<>();
    private final List<ResourceLocation> unlockedAfterIds = new ArrayList<>();
    private FloorStructureHook structureHook;
    private FloorBossHook bossHook;
    private final List<ResourceLocation> bossCandidates = new ArrayList<>();
    private float bossChance = 0.01F;
    private SpecialMine built;

    FloorBuilder(ResourceLocation id) {
        this.id = id;
    }

    public ResourceLocation id() {
        return id;
    }

    /** 必需世界效果。 */
    public FloorBuilder required(WorldEffect... effects) {
        requiredEffects.addAll(List.of(effects));
        return this;
    }

    /** 随机多选一（可重复调用添加多组）。 */
    public FloorBuilder oneOf(WorldEffect... effects) {
        if (effects.length == 0) {
            throw new IllegalArgumentException("oneOf requires at least one effect");
        }
        oneOfGroups.add(List.of(effects));
        return this;
    }

    /** 额外随机效果数。 */
    public FloorBuilder randomEffects(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("randomEffects count must be >= 0");
        }
        this.extraRandom = count;
        return this;
    }

    /** 解锁条件。 */
    public FloorBuilder unlockedBy(UnlockCondition... conditions) {
        unlockConditions.addAll(List.of(conditions));
        return this;
    }

    /** 前置楼层（按注册 id）。 */
    public FloorBuilder unlockedAfter(ResourceLocation... ids) {
        for (ResourceLocation other : ids) {
            if (other.equals(id)) {
                throw new IllegalArgumentException("Floor " + id + " cannot be unlocked after itself");
            }
        }
        unlockedAfterIds.addAll(List.of(ids));
        return this;
    }

    /** 前置楼层（按构建器）。 */
    public FloorBuilder unlockedAfter(FloorBuilder... floors) {
        for (FloorBuilder other : floors) {
            if (other == this) {
                throw new IllegalArgumentException("Floor " + id + " cannot be unlocked after itself");
            }
            unlockedAfterIds.add(other.id());
        }
        return this;
    }

    /** 结构钩子：楼层维度首次加载时调用。 */
    public FloorBuilder structure(FloorStructureHook hook) {
        this.structureHook = hook;
        return this;
    }

    /** Boss 钩子：玩家进入楼层时调用。 */
    public FloorBuilder boss(FloorBossHook hook) {
        this.bossHook = hook;
        return this;
    }

    /** 本楼层自然刷怪时按 bossChance（默认 1%）各自独立概率尝试生成的候选 Boss（实体 id）。 */
    public FloorBuilder bosses(ResourceLocation... ids) {
        bossCandidates.addAll(List.of(ids));
        return this;
    }

    /** 同上，用实体类型指定候选 Boss。 */
    public FloorBuilder bosses(EntityType<?>... types) {
        for (EntityType<?> type : types) {
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (key != null) {
                bossCandidates.add(key);
            }
        }
        return this;
    }

    /** 每次自然刷怪时，每个候选 Boss 的独立生成概率（0~1），默认 0.01（1%）。 */
    public FloorBuilder bossChance(float chance) {
        if (chance < 0.0F || chance > 1.0F) {
            throw new IllegalArgumentException("bossChance must be in [0, 1]");
        }
        this.bossChance = chance;
        return this;
    }

    /** 完成注册（在 mod 初始化阶段调用）。 */
    public FloorBuilder register() {
        CraftmineCoreApi.register(this);
        return this;
    }

    SpecialMine build(Set<ResourceLocation> visiting) {
        if (built != null) {
            return built;
        }
        if (!visiting.add(id)) {
            throw new IllegalStateException("Cyclic unlockedAfter chain for floor " + id);
        }
        List<SpecialMine> after = new ArrayList<>();
        for (ResourceLocation afterId : unlockedAfterIds) {
            FloorBuilder other = CraftmineCoreApi.get(afterId);
            if (other == null) {
                throw new IllegalStateException("Floor " + id + " unlockedAfter unknown floor " + afterId);
            }
            after.add(other.build(visiting));
        }
        visiting.remove(id);
        if (unlockConditions.isEmpty() && after.isEmpty()) {
            throw new IllegalStateException("Floor " + id + " needs unlockedBy(...) or unlockedAfter(...)");
        }
        String key = id.toString();
        built = new SpecialMine(
                key,
                Component.translatable("mine." + key + ".name").withStyle(ChatFormatting.BLUE),
                Component.translatable("mine." + key + ".description"),
                List.copyOf(requiredEffects),
                List.copyOf(oneOfGroups),
                List.copyOf(unlockConditions),
                List.copyOf(after),
                extraRandom);
        return built;
    }

    void registerMine(RegisterEvent event) {
        SpecialMine mine = build(new HashSet<>());
        event.register(Registries.SPECIAL_MINE, id, () -> mine);
        FloorHooks.install(mine.key(), structureHook, bossHook, bossCandidates, bossChance);
    }
}
