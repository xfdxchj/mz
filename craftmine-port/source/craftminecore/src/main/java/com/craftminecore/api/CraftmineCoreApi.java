package com.craftminecore.api;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * 给其他 mod（或以后自己加楼层）用的楼层注册接口。
 *
 * <pre>{@code
 * CraftmineCoreApi.floor(ResourceLocation.fromNamespaceAndPath("mymod", "my_floor"))
 *         .required(SURFACE_WORLD)
 *         .oneOf(PLAINS, DESERT)
 *         .randomEffects(1)
 *         .unlockedBy(UnlockCondition.unlocked(witherBoss))
 *         .structure(ctx -> { ... })
 *         .boss(ctx -> { ... })
 *         .register();
 * }</pre>
 *
 * 注意：floor(...) 的调用需要在 mod 初始化阶段（RegisterEvent 触发之前）完成。
 */
public final class CraftmineCoreApi {
    private CraftmineCoreApi() {
    }

    private static final Map<ResourceLocation, FloorBuilder> PENDING = new LinkedHashMap<>();
    private static final Map<ResourceLocation, FloorBuilder> REGISTERED = new LinkedHashMap<>();

    public static FloorBuilder floor(ResourceLocation id) {
        if (PENDING.containsKey(id) || REGISTERED.containsKey(id)) {
            throw new IllegalArgumentException("Floor id already created: " + id);
        }
        FloorBuilder builder = new FloorBuilder(id);
        PENDING.put(id, builder);
        return builder;
    }

    static void register(FloorBuilder builder) {
        if (!PENDING.containsKey(builder.id())) {
            throw new IllegalStateException("Floor " + builder.id() + " was not created with CraftmineCoreApi.floor()");
        }
        REGISTERED.put(builder.id(), builder);
    }

    static FloorBuilder get(ResourceLocation id) {
        FloorBuilder builder = REGISTERED.get(id);
        return builder != null ? builder : PENDING.get(id);
    }

    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.SPECIAL_MINE)) {
            return;
        }
        for (FloorBuilder builder : REGISTERED.values()) {
            builder.registerMine(event);
        }
    }
}
