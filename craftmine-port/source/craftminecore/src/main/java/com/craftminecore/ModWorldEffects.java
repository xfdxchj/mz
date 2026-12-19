package com.craftminecore;

import com.craftminecore.mixin.WorldEffectBuilderInvoker;
import com.craftminecore.world.BrokenWorldChunkGenerator;
import com.craftminecore.world.MineshaftChunkGenerator;
import com.craftminecore.world.ReversedChunkGenerator;
import com.craftminecore.world.TransformChunkGenerator;
import com.craftminecore.world.VoidChunkGenerator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.UnlockCondition;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.mines.MineSpawnStrategy;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.level.mines.WorldEffects;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class ModWorldEffects {
    public static WorldEffect ORE_CONTINENT_EFFECT;
    public static WorldEffect ENDLESS_OCEAN_EFFECT;
    public static WorldEffect ENDLESS_MINESHAFT_EFFECT;
    public static WorldEffect VOID_WORLD_EFFECT;
    public static WorldEffect BROKEN_CONTINENT_EFFECT;
    public static WorldEffect LAVA_WORLD_EFFECT;
    public static WorldEffect FROZEN_WORLD_EFFECT;
    public static WorldEffect MUSHROOM_WORLD_EFFECT;
    public static WorldEffect SUPERFLAT_EFFECT;
    public static WorldEffect REVERSED_WORLD_EFFECT;
    public static WorldEffect RANDOM_BLOCK_WORLD_EFFECT;
    public static WorldEffect BROKEN_WORLD_EFFECT;
    public static WorldEffect MONSTER_SWARM_EFFECT;
    public static WorldEffect ETERNAL_DAY_EFFECT;
    public static WorldEffect AURORA_SKY_EFFECT;
    public static WorldEffect SLIME_BLOCKS_EFFECT;

    private ModWorldEffects() {
    }

    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.WORLD_EFFECT)) {
            if (event.getRegistryKey().equals(Registries.CHUNK_GENERATOR)) {
                event.register(Registries.CHUNK_GENERATOR, id("transform"), () -> TransformChunkGenerator.CODEC);
                event.register(Registries.CHUNK_GENERATOR, id("void_world"), () -> VoidChunkGenerator.CODEC);
                event.register(Registries.CHUNK_GENERATOR, id("mineshaft"), () -> MineshaftChunkGenerator.CODEC);
                event.register(Registries.CHUNK_GENERATOR, id("broken_world"), () -> BrokenWorldChunkGenerator.CODEC);
                event.register(Registries.CHUNK_GENERATOR, id("reversed"), () -> ReversedChunkGenerator.CODEC);
            }
            return;
        }

        ORE_CONTINENT_EFFECT = add(event, "ore_continent", builder("ore_continent")
                .withItemModelOf(Items.DIAMOND_ORE)
                .modifyingWorldGen(wg -> wg.withCustomChunkGenerator(
                        (provider, source, settings) -> new TransformChunkGenerator(
                                source, settings, TransformChunkGenerator.Kind.ORE)))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.blockBreak(
                        (level, state) -> state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE))));

        ENDLESS_OCEAN_EFFECT = add(event, "endless_ocean", builder("endless_ocean")
                .withItemModelOf(Items.PRISMARINE_SHARD)
                .addBiomes(Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN,
                        Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN, Biomes.LUKEWARM_OCEAN,
                        Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN, Biomes.RIVER, Biomes.FROZEN_RIVER)
                .modifyingWorldGen(wg -> wg.changeNoiseGeneration(b -> b.seaLevel(100)))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.obtainedItem(
                        (level, player, stack) -> stack.is(Items.PRISMARINE_SHARD))));

        ENDLESS_MINESHAFT_EFFECT = add(event, "endless_mineshaft", builder("endless_mineshaft")
                .withItemModelOf(Items.RAIL)
                .modifyingWorldGen(wg -> wg
                        .withCustomChunkGenerator((provider, source, settings) -> new MineshaftChunkGenerator(source, settings))
                        .withSpawnStrategy(MineSpawnStrategy.CAVE))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.obtainedItem(
                        (level, player, stack) -> stack.is(Items.RAIL))));

        VOID_WORLD_EFFECT = add(event, "void_world", builder("void_world")
                .withItemModelOf(Items.GLASS)
                .modifyingWorldGen(wg -> wg.withCustomChunkGenerator(
                        (provider, source, settings) -> new VoidChunkGenerator(source, settings)))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.playerDied(
                        (level, player, source) -> source.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD))));

        BROKEN_CONTINENT_EFFECT = add(event, "broken_continent", builder("broken_continent")
                .withItemModelOf(Items.COBBLESTONE)
                .modifyingWorldGen(wg -> wg.setNoiseGenerationBase(NoiseGeneratorSettings.FLOATING_ISLANDS))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.mineCompletedWith(true, WorldEffects.FLOATING_ISLANDS_WORLD)));

        LAVA_WORLD_EFFECT = add(event, "lava_world", builder("lava_world")
                .withItemModelOf(Items.LAVA_BUCKET)
                .modifyingWorldGen(wg -> wg.changeNoiseGeneration(
                        b -> b.defaultFluid(Blocks.LAVA.defaultBlockState()).seaLevel(64)))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.obtainedItem(
                        (level, player, stack) -> stack.is(Items.LAVA_BUCKET))));

        FROZEN_WORLD_EFFECT = add(event, "frozen_world", builder("frozen_world")
                .withItemModelOf(Items.ICE)
                .addBiomes(Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.SNOWY_SLOPES, Biomes.SNOWY_BEACH,
                        Biomes.ICE_SPIKES, Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS, Biomes.GROVE,
                        Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN, Biomes.FROZEN_RIVER)
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.playerKilledEntity(net.minecraft.world.entity.EntityType.STRAY)));

        MUSHROOM_WORLD_EFFECT = add(event, "mushroom_world", builder("mushroom_world")
                .withItemModelOf(Items.RED_MUSHROOM)
                .addBiomes(Biomes.MUSHROOM_FIELDS)
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.blockBreak((level, state) ->
                        level.random.nextFloat() < 0.1F
                                && (state.is(Blocks.BROWN_MUSHROOM) || state.is(Blocks.RED_MUSHROOM)))));

        SUPERFLAT_EFFECT = add(event, "superflat", builder("superflat")
                .withItemModelOf(Items.GRASS_BLOCK)
                .modifyingWorldGen(wg -> wg.withCustomChunkGenerator(
                        (provider, source, settings) -> makeFlat(provider)))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.blockPlace((level, state) -> state.is(Blocks.GRASS_BLOCK))));

        REVERSED_WORLD_EFFECT = add(event, "reversed_world", builder("reversed_world")
                .withItemModelOf(Items.ENDER_PEARL)
                .modifyingWorldGen(wg -> wg.withCustomChunkGenerator(
                        (provider, source, settings) -> new ReversedChunkGenerator(source, settings)))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.usedItem(
                        (level, player, stack) -> stack.is(Items.ENDER_PEARL))));

        RANDOM_BLOCK_WORLD_EFFECT = add(event, "random_block_world", builder("random_block_world")
                .withItemModelOf(Items.DIAMOND_BLOCK)
                .modifyingWorldGen(wg -> wg.withCustomChunkGenerator(
                        (provider, source, settings) -> new TransformChunkGenerator(
                                source, settings, TransformChunkGenerator.Kind.RANDOM)))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.mineCompletedWith(true, ORE_CONTINENT_EFFECT)));

        BROKEN_WORLD_EFFECT = add(event, "broken_world", builder("broken_world")
                .withItemModelOf(Items.GRAVEL)
                .modifyingWorldGen(wg -> wg.withCustomChunkGenerator(
                        (provider, source, settings) -> new BrokenWorldChunkGenerator(source, settings)))
                .inSet(WorldEffects.WORLD_TYPE)
                .unlockedBy(UnlockCondition.mineCompletedWith(true, WorldEffects.FLOATING_ISLANDS_WORLD)));

        MONSTER_SWARM_EFFECT = add(event, "monster_swarm", builder("monster_swarm")
                .withItemModelOf(Items.ZOMBIE_HEAD)
                .withNameStyle(net.minecraft.network.chat.Style.EMPTY.withColor(0xAA0000))
                .xpModifier(2.0F)
                .unlockedBy(UnlockCondition.playerKilledEntity(net.minecraft.world.entity.EntityType.ZOMBIE)));

        ETERNAL_DAY_EFFECT = add(event, "eternal_day", builder("eternal_day")
                .withItemModelOf(Items.SUNFLOWER)
                .onMineEnter(level -> {
                    level.theGame().overworld().setDayTime(1000L);
                    level.theGame().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.theGame());
                })
                .onMineLeave(level -> level.theGame().getGameRules().getRule(GameRules.RULE_DAYLIGHT)
                        .set(true, level.theGame()))
                .incompatibleWith(WorldEffects.ETERNAL_NIGHT)
                .unlockedBy(UnlockCondition.mineCompletedWith(true, WorldEffects.ETERNAL_NIGHT)));

        AURORA_SKY_EFFECT = add(event, "aurora_sky", builder("aurora_sky")
                .withItemModelOf(Items.FIREWORK_ROCKET)
                .unlockedBy(UnlockCondition.usedItem(
                        (level, player, stack) -> stack.is(Items.FIREWORK_ROCKET))));

        SLIME_BLOCKS_EFFECT = add(event, "slime_blocks", builder("slime_blocks")
                .withItemModelOf(Items.SLIME_BALL)
                .unlockedBy(UnlockCondition.obtainedItem(
                        (level, player, stack) -> stack.is(Items.SLIME_BALL))));
    }

    private static FlatLevelSource makeFlat(HolderLookup.Provider provider) {
        HolderLookup.RegistryLookup<Biome> biomes = provider.lookupOrThrow(Registries.BIOME);
        FlatLevelGeneratorSettings settings = FlatLevelGeneratorSettings.getDefault(
                biomes,
                provider.lookupOrThrow(Registries.STRUCTURE_SET),
                provider.lookupOrThrow(Registries.PLACED_FEATURE));
        settings = settings.withBiomeAndLayers(List.of(
                new FlatLayerInfo(1, Blocks.BEDROCK),
                new FlatLayerInfo(2, Blocks.DIRT),
                new FlatLayerInfo(1, Blocks.GRASS_BLOCK)),
                Optional.empty(),
                biomes.getOrThrow(Biomes.PLAINS));
        return new FlatLevelSource(settings);
    }

    private static WorldEffect.Builder builder(String name) {
        return WorldEffect.builder(CraftmineCore.MODID + ":" + name);
    }

    private static WorldEffect add(RegisterEvent event, String name, WorldEffect.Builder builder) {
        WorldEffect effect = ((WorldEffectBuilderInvoker) (Object) builder).craftminecore$build();
        event.register(Registries.WORLD_EFFECT, id(name), () -> effect);
        return effect;
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(CraftmineCore.MODID, name);
    }
}
