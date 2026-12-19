package com.craftminecore.mixin;

import com.craftminecore.ModWorldEffects;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class ClientLevelSkyColorMixin {
    @Shadow
    public abstract boolean isActive(WorldEffect effect);

    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void craftminecore$auroraSky(Vec3 cameraPos, float partialTick, CallbackInfoReturnable<Integer> cir) {
        if (!this.isActive(ModWorldEffects.AURORA_SKY_EFFECT)) {
            return;
        }
        float phase = (float) ((((Level) (Object) this).getDayTime() % 12000L) / 12000.0F);
        float wave = (float) Math.sin((cameraPos.x + cameraPos.z) * 0.18 + phase * Math.PI * 2.0);
        float hue = (phase + wave * 0.08F) % 1.0F;
        if (hue < 0.0F) {
            hue += 1.0F;
        }
        int aurora = Mth.hsvToRgb(hue, 0.55F, 1.0F);
        int base = cir.getReturnValue();
        int r = (int) (((base >> 16) & 0xFF) * 0.35F + ((aurora >> 16) & 0xFF) * 0.65F);
        int g = (int) (((base >> 8) & 0xFF) * 0.35F + ((aurora >> 8) & 0xFF) * 0.65F);
        int b = (int) ((base & 0xFF) * 0.35F + (aurora & 0xFF) * 0.65F);
        cir.setReturnValue((r << 16) | (g << 8) | b);
    }
}
