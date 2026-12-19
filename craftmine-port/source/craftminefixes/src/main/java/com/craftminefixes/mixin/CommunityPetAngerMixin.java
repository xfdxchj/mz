package com.craftminefixes.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.pets.PetBee;
import net.minecraft.world.entity.pets.PetWolf;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Prevents pets from treating all players as hostile during the Universal Anger effect.
 *
 * Adapted from zly2006/25w14craftmine-Bug-Fixes (LGPL-3.0-or-later).
 */
@Mixin(value = {PetWolf.class, PetBee.class})
public abstract class CommunityPetAngerMixin implements NeutralMob {
    @Override
    public boolean isAngryAtAllPlayers(ServerLevel level) {
        return false;
    }
}
