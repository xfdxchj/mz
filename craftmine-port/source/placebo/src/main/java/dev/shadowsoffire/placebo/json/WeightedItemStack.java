package dev.shadowsoffire.placebo.json;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.shadowsoffire.placebo.systems.gear.GearSet;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/**
 * A Weighted ItemStack is a combination of an item stack with a weight and drop chance.
 * <p>
 * Primarily for use in {@link GearSet}.
 */
public class WeightedItemStack {

    public static final Codec<WeightedItemStack> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        OptionalStackCodec.INSTANCE.fieldOf("stack").forGetter(w -> w.stack),
        Codec.INT.fieldOf("weight").forGetter(WeightedItemStack::getWeight),
        Codec.FLOAT.optionalFieldOf("drop_chance", -1F).forGetter(w -> w.dropChance))
        .apply(inst, WeightedItemStack::new));

    public static final Codec<List<WeightedItemStack>> LIST_CODEC = CODEC.listOf();

    final ItemStack stack;
    final int weight;
    final float dropChance;

    public WeightedItemStack(ItemStack stack, int weight, float dropChance) {
        this.stack = stack;
        this.weight = weight;
        this.dropChance = dropChance;
    }

    /**
     * Gets the stored stack. Must not be modified.
     */
    public ItemStack getStack() {
        return this.stack;
    }

    public int getWeight() {
        return this.weight;
    }

    @Override
    public String toString() {
        return "Stack: " + this.stack.toString() + " @ Weight: " + this.getWeight();
    }

    public void apply(LivingEntity entity, EquipmentSlot slot) {
        entity.setItemSlot(slot, this.stack.copy());
        if (this.dropChance >= 0 && entity instanceof Mob mob) {
            mob.setDropChance(slot, this.dropChance);
        }
    }
}
