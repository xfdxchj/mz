package com.craftminecore.world;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class Palettes {
    private Palettes() {
    }

    public static final Block[] STONE_ORES = {
            Blocks.COAL_ORE, Blocks.COAL_ORE, Blocks.COAL_ORE,
            Blocks.COPPER_ORE, Blocks.COPPER_ORE,
            Blocks.IRON_ORE, Blocks.IRON_ORE, Blocks.IRON_ORE,
            Blocks.GOLD_ORE, Blocks.GOLD_ORE,
            Blocks.REDSTONE_ORE, Blocks.LAPIS_ORE, Blocks.DIAMOND_ORE, Blocks.EMERALD_ORE
    };

    public static final Block[] DEEPSLATE_ORES = {
            Blocks.DEEPSLATE_COAL_ORE, Blocks.DEEPSLATE_COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
            Blocks.DEEPSLATE_COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
            Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
            Blocks.DEEPSLATE_GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
            Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.DEEPSLATE_LAPIS_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
            Blocks.DEEPSLATE_EMERALD_ORE
    };

    public static final Block[] RANDOM_BLOCKS = {
            Blocks.STONE, Blocks.COBBLESTONE, Blocks.DEEPSLATE, Blocks.ANDESITE, Blocks.DIORITE,
            Blocks.GRANITE, Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.OAK_PLANKS, Blocks.OAK_LOG,
            Blocks.GLASS, Blocks.SAND, Blocks.GRAVEL, Blocks.BRICKS, Blocks.MOSSY_COBBLESTONE,
            Blocks.IRON_BLOCK, Blocks.GOLD_BLOCK, Blocks.DIAMOND_BLOCK, Blocks.OBSIDIAN,
            Blocks.NETHERRACK, Blocks.ICE, Blocks.AMETHYST_BLOCK, Blocks.COPPER_BLOCK, Blocks.WHITE_WOOL
    };

    public static int hash(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        return h ^ (h >>> 16);
    }
}
