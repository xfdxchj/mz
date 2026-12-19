package com.craftminecore.mixin;

import com.craftminecore.api.FloorHooks;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MineData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    private static final int CRAFTMINECORE_MAX_RUN_XP = 20000;

    @Shadow
    @Final
    protected MineData mineData;

    @Unique
    private boolean craftminecore$firstMineEntry;

    // 每局结算时发给玩家的经验封顶 20000。
    @ModifyArg(method = "cleanInventoryAndReward",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;giveExperiencePoints(I)V"),
            index = 0)
    private int craftminecore$capPlayerXp(int amount) {
        return Math.min(amount, CRAFTMINECORE_MAX_RUN_XP);
    }

    // 每局结算时进入矿机奖励池（之后由矿机分发的经验球）也封顶 20000。
    @ModifyArg(method = "cleanInventoryAndReward",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/MineData;addExperienceToDrop(I)V"),
            index = 0)
    private int craftminecore$capMineXpDrop(int amount) {
        return Math.min(amount, CRAFTMINECORE_MAX_RUN_XP);
    }

    // 首次进入特殊楼层（非重访且尚未放置起始结构）时触发楼层结构钩子。
    @Inject(method = "teleportAllPlayersToMine", at = @At("HEAD"))
    private void craftminecore$captureFirstMineEntry(boolean revisit, Optional<UUID> onlyPlayer, CallbackInfo ci) {
        this.craftminecore$firstMineEntry =
                !revisit && !this.mineData.hasPlacedStartStructures() && this.mineData.isMine();
    }

    @Inject(method = "teleportAllPlayersToMine", at = @At("RETURN"))
    private void craftminecore$afterMineEntry(boolean revisit, Optional<UUID> onlyPlayer, CallbackInfo ci) {
        if (this.craftminecore$firstMineEntry) {
            this.craftminecore$firstMineEntry = false;
            FloorHooks.onFirstMineEnter((ServerLevel) (Object) this);
        }
    }
}
