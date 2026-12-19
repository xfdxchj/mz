package com.craftminecore.api;

import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * 方便楼层配置 Boss 用的实体 id 常量。
 */
public final class Bosses {
    private Bosses() {
    }

    /** 原版凋零。 */
    public static final ResourceLocation WITHER = ResourceLocation.withDefaultNamespace("wither");

    /** 暮色森林主 Boss（未移植前自动跳过）。 */
    public static final ResourceLocation TWILIGHT_NAGA = ResourceLocation.fromNamespaceAndPath("twilightforest", "naga");
    public static final ResourceLocation TWILIGHT_LICH = ResourceLocation.fromNamespaceAndPath("twilightforest", "lich");
    public static final ResourceLocation TWILIGHT_MINOSHROOM = ResourceLocation.fromNamespaceAndPath("twilightforest", "minoshroom");
    public static final ResourceLocation TWILIGHT_HYDRA = ResourceLocation.fromNamespaceAndPath("twilightforest", "hydra");
    public static final ResourceLocation TWILIGHT_UR_GHAST = ResourceLocation.fromNamespaceAndPath("twilightforest", "ur_ghast");
    public static final ResourceLocation TWILIGHT_SNOW_QUEEN = ResourceLocation.fromNamespaceAndPath("twilightforest", "snow_queen");

    public static final List<ResourceLocation> TWILIGHT_FOREST_MAIN_BOSSES = List.of(
            TWILIGHT_NAGA, TWILIGHT_LICH, TWILIGHT_MINOSHROOM, TWILIGHT_HYDRA, TWILIGHT_UR_GHAST, TWILIGHT_SNOW_QUEEN);
}
