package com.craftminecore.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

public class ReversedChunkGenerator extends NoiseBasedChunkGenerator {
    public static final MapCodec<ReversedChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biome),
                    NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(g -> g.genSettings))
            .apply(instance, instance.stable(ReversedChunkGenerator::new)));

    private final BiomeSource biome;
    private final Holder<NoiseGeneratorSettings> genSettings;

    public ReversedChunkGenerator(BiomeSource source, Holder<NoiseGeneratorSettings> settings) {
        super(source, settings);
        this.biome = source;
        this.genSettings = settings;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState,
            StructureManager structureManager, ChunkAccess chunk) {
        return super.fillFromNoise(blender, randomState, structureManager, chunk).thenApply(c -> {
            this.craftminecore$invert(c);
            return c;
        });
    }

    private void craftminecore$invert(ChunkAccess chunk) {
        int minY = chunk.getMinY();
        int maxY = chunk.getMaxY();
        int sum = minY + maxY;
        Heightmap hm = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        ChunkPos cp = chunk.getPos();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState[] orig = new BlockState[maxY - minY + 1];
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int h = hm.getFirstAvailable(x, z) - 1;
                int newTop = sum - h;
                if (newTop < minY) {
                    newTop = minY;
                }
                if (newTop > maxY) {
                    newTop = maxY;
                }
                int shift = newTop - h;
                int wx = cp.getMinBlockX() + x;
                int wz = cp.getMinBlockZ() + z;
                for (int y = minY; y <= maxY; y++) {
                    pos.set(wx, y, wz);
                    orig[y - minY] = chunk.getBlockState(pos);
                }
                for (int y = minY; y <= maxY; y++) {
                    BlockState ns;
                    if (y <= newTop) {
                        int srcY = y - shift;
                        ns = srcY >= minY ? orig[srcY - minY] : Blocks.STONE.defaultBlockState();
                    } else {
                        ns = Blocks.AIR.defaultBlockState();
                    }
                    pos.set(wx, y, wz);
                    chunk.setBlockState(pos, ns);
                }
            }
        }
        WgHeightmaps.reprime(chunk);
    }
}
