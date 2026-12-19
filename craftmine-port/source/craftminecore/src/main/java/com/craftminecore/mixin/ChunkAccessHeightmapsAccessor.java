package com.craftminecore.mixin;

import java.util.Map;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkAccess.class)
public interface ChunkAccessHeightmapsAccessor {
    @Accessor("heightmaps")
    Map<Heightmap.Types, Heightmap> craftminecore$heightmaps();
}
