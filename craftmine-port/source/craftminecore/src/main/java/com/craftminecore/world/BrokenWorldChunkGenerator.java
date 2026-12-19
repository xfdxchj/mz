package com.craftminecore.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

public class BrokenWorldChunkGenerator extends ChunkGenerator {
    public static final MapCodec<BrokenWorldChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biome),
                    NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(g -> g.genSettings))
            .apply(instance, instance.stable(BrokenWorldChunkGenerator::new)));

    private final BiomeSource biome;
    private final Holder<NoiseGeneratorSettings> genSettings;

    public BrokenWorldChunkGenerator(BiomeSource source, Holder<NoiseGeneratorSettings> settings) {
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
        int minX = cp.getMinBlockX();
        int minZ = cp.getMinBlockZ();
        int minY = chunk.getMinY();
        int maxY = chunk.getMaxY();
        Heightmap ocean = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = minX + x;
                int wz = minZ + z;
                int top = topAt(wx, wz);
                for (int y = minY; y <= maxY && y <= top + 12; y++) {
                    BlockState state = stateAt(wx, y, wz, top);
                    if (state.isAir()) {
                        continue;
                    }
                    pos.set(wx, y, wz);
                    chunk.setBlockState(pos, state);
                    ocean.update(x, y, z, state);
                    surface.update(x, y, z, state);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    private static int topAt(int x, int z) {
        return 48 + (Math.floorMod(Palettes.hash(x, 1234, z), 64) - 32);
    }

    private static BlockState stateAt(int x, int y, int z, int top) {
        if (y <= top) {
            if (Math.floorMod(Palettes.hash(x, y, z), 100) < 12) {
                return Blocks.AIR.defaultBlockState();
            }
            return baseStone(x, y, z);
        }
        if (y <= top + 12) {
            if (Math.floorMod(Palettes.hash(x, y, z), 100) < 22) {
                return baseStone(x, y, z);
            }
            return Blocks.AIR.defaultBlockState();
        }
        return Blocks.AIR.defaultBlockState();
    }

    private static BlockState baseStone(int x, int y, int z) {
        if (y < 0) {
            return Blocks.DEEPSLATE.defaultBlockState();
        }
        int r = Math.floorMod(Palettes.hash(x, y, z), 100);
        if (r < 70) {
            return Blocks.STONE.defaultBlockState();
        }
        if (r < 82) {
            return Blocks.COBBLESTONE.defaultBlockState();
        }
        if (r < 88) {
            return Blocks.DIRT.defaultBlockState();
        }
        if (r < 94) {
            return Blocks.GRAVEL.defaultBlockState();
        }
        return Blocks.ANDESITE.defaultBlockState();
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type,
            net.minecraft.world.level.LevelHeightAccessor level, RandomState randomState) {
        int top = topAt(x, z);
        for (int y = top + 12; y >= this.getMinY(); y--) {
            if (!stateAt(x, y, z, top).isAir()) {
                return y + 1;
            }
        }
        return this.getMinY();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, net.minecraft.world.level.LevelHeightAccessor level,
            RandomState randomState) {
        int minY = this.getMinY();
        int top = topAt(x, z);
        BlockState[] states = new BlockState[this.getGenDepth()];
        for (int i = 0; i < states.length; i++) {
            int y = minY + i;
            states[i] = (y <= top + 12) ? stateAt(x, y, z, top) : Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(java.util.List<String> info, RandomState randomState, BlockPos pos) {
    }
}
