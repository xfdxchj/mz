package dev.shadowsoffire.apothic_attributes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.shadowsoffire.apothic_attributes.api.ALObjects.Attributes;
import net.minecraft.world.entity.LivingEntity;

/**
 * Restores Apothic Attributes' Elytra Flight attribute integration on 1.21.5+,
 * where the old IItemExtension Elytra hooks no longer exist.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityElytraMixin {

    @Inject(method = "canGlide", at = @At("RETURN"), cancellable = true, remap = false)
    private void apothic_allowAttributeFlight(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.getAttributeValue(Attributes.ELYTRA_FLIGHT) > 0) {
            cir.setReturnValue(true);
        }
    }
}
