package com.craftminefixes.mixin;

import com.craftminefixes.data.BiomeTagsProvider;
import com.llamalad7.mixinextras.sugar.Local;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TheGame;
import net.minecraft.server.level.DimensionGenerator;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.level.mines.WorldGenBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Generates the missing biome tags for each generated mine dimension.
 * Adapted from zly2006/25w14craftmine-Bug-Fixes (LGPL-3.0-or-later).
 */
@Mixin(DimensionGenerator.class)
public abstract class CommunityDimensionGeneratorMixin {
    @Inject(method = "generateDimension", at = @At("TAIL"))
    private static void craftminefixes$generateMineBiomeTags(
            TheGame game,
            List<WorldEffect> effects,
            Optional<SpecialMine> specialMine,
            CallbackInfoReturnable<DimensionGenerator.GeneratedDimension> cir,
            @Local ResourceLocation dimensionId,
            @Local(ordinal = 0) Path dimensionPath,
            @Local WorldGenBuilder worldGenBuilder
    ) throws IOException {
        Path dataDirectory = dimensionPath.resolve("data");
        java.nio.file.Files.createDirectories(dataDirectory);
        List<WorldGenBuilder.ModifiedBiome> modifiedBiomes = worldGenBuilder.createModifiedBiomes(
                game.registryAccess().lookupOrThrow(Registries.BIOME), dimensionId.getPath()
        );
        BiomeTagsProvider provider = new BiomeTagsProvider(dimensionPath, modifiedBiomes);
        provider.prefix = dimensionId.getPath();
        provider.run(game);
    }
}
