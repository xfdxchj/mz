package com.craftminecore.world;

import com.craftminecore.mixin.ChunkAccessHeightmapsAccessor;
import java.util.Map;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

public final class WgHeightmaps {
    private WgHeightmaps() {
    }

    public static void reprime(ChunkAccess chunk) {
        Map<Heightmap.Types, Heightmap> maps =
                ((ChunkAccessHeightmapsAccessor) (Object) chunk).craftminecore$heightmaps();
        maps.remove(Heightmap.Types.WORLD_SURFACE_WG);
        maps.remove(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap.primeHeightmaps(chunk, java.util.EnumSet.of(
                Heightmap.Types.WORLD_SURFACE_WG, Heightmap.Types.OCEAN_FLOOR_WG));
    }
}
