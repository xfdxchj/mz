package com.craftminecore.mixin;

import com.craftminecore.ModUnlocks;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerPlayerUnlocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerUnlocks.class)
public abstract class ServerPlayerUnlocksMixin {
    @Shadow
    private ServerPlayer player;

    @Shadow
    public abstract boolean isActiveExclusive(Holder<PlayerUnlock> holder);

    // 手动启停解锁时的属性/效果同步：启用时重新执行激活逻辑，停用时移除对应的属性修正与药水效果。
    @Inject(method = "reactivateUnlock", at = @At("TAIL"))
    private void craftminecore$onReactivate(Holder<PlayerUnlock> holder, CallbackInfo ci) {
        PlayerUnlock unlock = holder.value();
        if (unlock.exclusiveKey().isEmpty()) {
            return;
        }
        if (this.isActiveExclusive(holder)) {
            unlock.activation().accept(this.player);
            if (this.player.serverLevel().isMine()) {
                unlock.onMineEnter().accept(this.player);
            }
        } else {
            ResourceLocation id = ResourceLocation.withDefaultNamespace("unlock_" + unlock.key());
            AttributeMap map = this.player.getAttributes();
            for (AttributeInstance instance : ((AttributeMapAccessor) (Object) map).getCraftminecoreAttributes().values()) {
                instance.removeModifier(id);
            }
            ModUnlocks.onDeactivated(this.player, holder);
        }
    }
}
