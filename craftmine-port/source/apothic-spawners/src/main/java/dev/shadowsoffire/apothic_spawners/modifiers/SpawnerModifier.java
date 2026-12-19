package dev.shadowsoffire.apothic_spawners.modifiers;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.shadowsoffire.apothic_spawners.ASObjects;
import dev.shadowsoffire.apothic_spawners.block.ApothSpawnerTile;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Parent class for all spawner modifiers.
 *
 * @author Shadows
 */
public class SpawnerModifier implements Recipe<RecipeInput> {

    public static final MapCodec<SpawnerModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
        .group(
            Ingredient.CODEC.fieldOf("mainhand").forGetter(SpawnerModifier::getMainhandInput),
            Ingredient.CODEC.optionalFieldOf("offhand").forGetter(m -> java.util.Optional.ofNullable(m.offHand)),
            Codec.BOOL.optionalFieldOf("consumes_offhand", false).forGetter(SpawnerModifier::consumesOffhand),
            StatModifier.CODEC.listOf().fieldOf("stat_changes").forGetter(SpawnerModifier::getStatModifiers))
        .apply(inst, (main, off, consumes, stats) -> new SpawnerModifier(main, off.orElse(null), consumes, stats)));

    public static final Serializer SERIALIZER = new Serializer();

    protected final Ingredient mainHand, offHand;
    protected final boolean consumesOffhand;
    protected final List<StatModifier<?>> statChanges;

    public SpawnerModifier(Ingredient mainHand, Ingredient offHand, boolean consumesOffhand, List<StatModifier<?>> stats) {
        this.mainHand = mainHand;
        this.offHand = offHand;
        this.consumesOffhand = consumesOffhand;
        this.statChanges = ImmutableList.copyOf(stats);
    }

    /**
     * Tests if this modifier matches the held items.
     *
     * @return If this modifier matches the given items.
     */
    public boolean matches(ApothSpawnerTile tile, ItemStack mainhand, ItemStack offhand) {
        if (this.mainHand.test(mainhand)) {
            if (this.offHand == null) return true;
            return this.offHand.test(offhand);
        }
        return false;
    }

    /**
     * Applies this modifier.
     *
     * @return If any part of the modification was successful, and items should be consumed.
     */
    public boolean apply(ApothSpawnerTile tile) {
        boolean success = false;
        for (StatModifier<?> m : this.statChanges) {
            if (m.apply(tile)) {
                success = true;
                tile.setChanged();
            }
        }
        return success;
    }

    public boolean consumesOffhand() {
        return this.consumesOffhand;
    }

    public Ingredient getMainhandInput() {
        return this.mainHand;
    }

    public Ingredient getOffhandInput() {
        return this.offHand;
    }

    public List<StatModifier<?>> getStatModifiers() {
        return this.statChanges;
    }

    @Override
    @Deprecated
    public boolean matches(RecipeInput pContainer, Level pLevel) {
        return false;
    }

    @Override
    @Deprecated
    public ItemStack assemble(RecipeInput pContainer, HolderLookup.Provider regs) {
        return ItemStack.EMPTY;
    }

    @Override
    public net.minecraft.world.item.crafting.PlacementInfo placementInfo() {
        return net.minecraft.world.item.crafting.PlacementInfo.create(this.mainHand);
    }

    @Override
    public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() {
        return net.minecraft.world.item.crafting.RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public RecipeSerializer<SpawnerModifier> getSerializer() {
        return SpawnerModifier.SERIALIZER;
    }

    @Override
    public RecipeType<SpawnerModifier> getType() {
        return ASObjects.SPAWNER_MODIFIER.get();
    }

    @Nullable
    public static SpawnerModifier findMatch(ApothSpawnerTile tile, ItemStack mainhand, ItemStack offhand) {
        if (!(tile.getLevel() instanceof net.minecraft.server.level.ServerLevel server)) return null;
        return server.theGame().getRecipeManager().getRecipes()
            .stream()
            .map(RecipeHolder::value)
            .filter(SpawnerModifier.class::isInstance)
            .map(SpawnerModifier.class::cast)
            .sorted((r1, r2) -> r1.offHand == null ? r2.offHand == null ? 0 : 1 : -1)
            .filter(r -> r.matches(tile, mainhand, offhand))
            .findFirst()
            .orElse(null);
    }

    public static class Serializer implements RecipeSerializer<SpawnerModifier> {

        StreamCodec<RegistryFriendlyByteBuf, SpawnerModifier> streamCodec = StreamCodec.of(Serializer::write, Serializer::read);

        @Override
        public MapCodec<SpawnerModifier> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SpawnerModifier> streamCodec() {
            return this.streamCodec;
        }

        @SuppressWarnings({ "rawtypes", "unchecked" })
        public static SpawnerModifier read(RegistryFriendlyByteBuf buf) {
            Ingredient mainhand = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            Ingredient offhand = buf.readBoolean() ? Ingredient.CONTENTS_STREAM_CODEC.decode(buf) : null;
            boolean consumesOffhand = buf.readBoolean();
            List<StatModifier<?>> statChanges = new ArrayList<>();
            int size = buf.readByte();
            for (int i = 0; i < size; i++) {
                statChanges.add(StatModifier.read(buf));
            }
            return new SpawnerModifier(mainhand, offhand, consumesOffhand, statChanges);
        }

        public static void write(RegistryFriendlyByteBuf buf, SpawnerModifier recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.mainHand);
            buf.writeBoolean(recipe.offHand != null);
            if (recipe.offHand != null) Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.offHand);
            buf.writeBoolean(recipe.consumesOffhand);
            buf.writeByte(recipe.statChanges.size());
            recipe.statChanges.forEach(m -> m.write(buf));
        }

    }
}
