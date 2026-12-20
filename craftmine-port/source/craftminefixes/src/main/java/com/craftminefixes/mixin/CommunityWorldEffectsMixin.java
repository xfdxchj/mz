package com.craftminefixes.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.mines.WorldEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Corrects the rabbit spawn effect and the Wither Skeleton spawn-egg icon. */
@Mixin(WorldEffects.class)
public abstract class CommunityWorldEffectsMixin {
    @Redirect(
        method = "method_69980",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/EntityType;PARROT:Lnet/minecraft/world/entity/EntityType;")
    )
    private static EntityType<?> craftminefixes$rabbitInsteadOfParrot() {
        return EntityType.RABBIT;
    }

    @Redirect(
        method = "<clinit>",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/Items;ZOMBIFIED_PIGLIN_SPAWN_EGG:Lnet/minecraft/world/item/Item;", ordinal = 1)
    )
    private static Item craftminefixes$witherSkeletonIcon() {
        return Items.WITHER_SKELETON_SPAWN_EGG;
    }
}
