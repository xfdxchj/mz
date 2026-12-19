package com.craftminecore.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

public class TransformChunkGenerator extends NoiseBasedChunkGenerator {
    public enum Kind {
        ORE, RANDOM
    }

    public static final MapCodec<TransformChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biome),
                    NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(g -> g.genSettings),
                    Codec.STRING.fieldOf("kind").forGetter(g -> g.kind.name()))
            .apply(instance, instance.stable(
                    (source, settings, kind) -> new TransformChunkGenerator(source, settings, Kind.valueOf(kind)))));

    private final BiomeSource biome;
    private final Holder<NoiseGeneratorSettings> genSettings;
    private final Kind kind;

    public TransformChunkGenerator(BiomeSource source, Holder<NoiseGeneratorSettings> settings, Kind kind) {
        super(source, settings);
        this.biome = source;
        this.genSettings = settings;
        this.kind = kind;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState,
            StructureManager structureManager, ChunkAccess chunk) {
        return super.fillFromNoise(blender, randomState, structureManager, chunk).thenApply(c -> {
            this.craftminecore$transform(c);
            return c;
        });
    }

    private void craftminecore$transform(ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        int minY = chunk.getMinY();
        int maxY = chunk.getMaxY();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = cp.getMinBlockX() + x;
                int wz = cp.getMinBlockZ() + z;
                for (int y = minY; y <= maxY; y++) {
                    pos.set(wx, y, wz);
                    BlockState old = chunk.getBlockState(pos);
                    if (old.isAir()) {
                        continue;
                    }
                    BlockState ns = this.kind == Kind.ORE
                            ? oreState(old, wx, y, wz)
                            : randomState(old, wx, y, wz);
                    if (ns != old) {
                        chunk.setBlockState(pos, ns);
                    }
                }
            }
        }
        WgHeightmaps.reprime(chunk);
    }

    private static BlockState oreState(BlockState old, int x, int y, int z) {
        if (!old.getFluidState().isEmpty()) {
            return old;
        }
        Block[] table = (y < 0 || old.is(Blocks.DEEPSLATE)) ? Palettes.DEEPSLATE_ORES : Palettes.STONE_ORES;
        return table[Math.floorMod(Palettes.hash(x, y, z), table.length)].defaultBlockState();
    }

    private static BlockState randomState(BlockState old, int x, int y, int z) {
        Block[] table = Palettes.RANDOM_BLOCKS;
        return table[Math.floorMod(Palettes.hash(x, y, z), table.length)].defaultBlockState();
    }
}
