package com.craftminefixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.world.entity.monster.warden.Warden;

/** Redirects the second mob-head timer write to the rocket timer. */
@Mixin(Warden.class)
public abstract class CommunityWardenMixin {
    @Shadow public int timeUntilRockets;

    @Redirect(
        method = "tick",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/monster/warden/Warden;timeUntilMobHead:I", ordinal = 1, opcode = org.objectweb.asm.Opcodes.PUTFIELD)
    )
    private void craftminefixes$setRocketTimer(Warden warden, int value) {
        this.timeUntilRockets = value;
    }
}
