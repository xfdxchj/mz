package com.craftminefixes.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.pets.PetBee;
import net.minecraft.world.entity.pets.PetWolf;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Port of zly2006's Craftmine Fixes: pets should not treat every player
 * as an enemy under the Universal Anger world effect.
 */
@Mixin(value = {PetWolf.class, PetBee.class})
public abstract class CommunityPetsMixin implements NeutralMob {
    @Override
    public boolean isAngryAtAllPlayers(ServerLevel serverLevel) {
        return false;
    }
}
