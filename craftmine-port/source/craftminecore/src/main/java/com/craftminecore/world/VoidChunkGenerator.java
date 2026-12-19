package com.craftminecore.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

public class VoidChunkGenerator extends ChunkGenerator {
    public static final MapCodec<VoidChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biome),
                    NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(g -> g.genSettings))
            .apply(instance, instance.stable(VoidChunkGenerator::new)));

    private final BiomeSource biome;
    private final Holder<NoiseGeneratorSettings> genSettings;

    public VoidChunkGenerator(BiomeSource source, Holder<NoiseGeneratorSettings> settings) {
        super(source);
        this.biome = source;
        this.genSettings = settings;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager,
            StructureManager structureManager, ChunkAccess chunk) {
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structureManager, RandomState randomState,
            ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public int getGenDepth() {
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return -63;
    }

    @Override
    public int getMinY() {
        return -64;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState,
            StructureManager structureManager, ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        for (int wx = -2; wx <= 2; wx++) {
            for (int wz = -2; wz <= 2; wz++) {
                if ((wx >> 4) == cp.x && (wz >> 4) == cp.z) {
                    chunk.setBlockState(new BlockPos(wx, 64, wz), Blocks.COBBLESTONE.defaultBlockState());
                }
            }
        }
        WgHeightmaps.reprime(chunk);
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, net.minecraft.world.level.LevelHeightAccessor level,
            RandomState randomState) {
        return 65;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, net.minecraft.world.level.LevelHeightAccessor level,
            RandomState randomState) {
        BlockState[] states = new BlockState[this.getGenDepth()];
        Arrays.fill(states, Blocks.AIR.defaultBlockState());
        if (x >= -2 && x <= 2 && z >= -2 && z <= 2) {
            states[64 - this.getMinY()] = Blocks.COBBLESTONE.defaultBlockState();
        }
        return new NoiseColumn(this.getMinY(), states);
    }

    @Override
    public void addDebugScreenInfo(java.util.List<String> info, RandomState randomState, BlockPos pos) {
    }
}
