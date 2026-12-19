package com.craftminefixes.mixin;

import com.craftminefixes.DebugLog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Temporary debug mixin for the destroyPos mismatch: logs client-side block break attempts with
 * the variables used by sameDestroyTarget.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeDebugMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private BlockPos destroyBlockPos;

    @Shadow
    private ItemStack destroyingItem;

    @Shadow
    private float destroyProgress;

    @Shadow
    private boolean isDestroying;

    @Shadow
    private GameType localPlayerMode;

    private static long craftminefixes$lastContinueLog;

    @Inject(method = "startDestroyBlock", at = @At("HEAD"))
    private void craftminefixes$logStartHead(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        DebugLog.log("[break-debug] C.startDestroyBlock HEAD: " + this.craftminefixes$describe(pos, direction));
    }

    @Inject(method = "startDestroyBlock", at = @At("RETURN"))
    private void craftminefixes$logStartReturn(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        DebugLog.log("[break-debug] C.startDestroyBlock RETURN: result=" + cir.getReturnValue()
            + " " + this.craftminefixes$describe(pos, direction));
    }

    @Inject(method = "stopDestroyBlock", at = @At("HEAD"))
    private void craftminefixes$logStop(CallbackInfo ci) {
        DebugLog.log("[break-debug] C.stopDestroyBlock HEAD: isDestroying=" + this.isDestroying
            + ", destroyBlockPos=" + this.destroyBlockPos + ", destroyProgress=" + this.destroyProgress);
    }

    @Inject(method = "continueDestroyBlock", at = @At("HEAD"))
    private void craftminefixes$logContinue(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (this.minecraft.player == null || this.minecraft.level == null) {
            return;
        }
        ItemStack hand = this.minecraft.player.getMainHandItem();
        boolean same = pos.equals(this.destroyBlockPos) && !this.destroyingItem.shouldCauseBlockBreakReset(hand);
        long now = System.currentTimeMillis();
        if (!same && now - craftminefixes$lastContinueLog > 250L) {
            craftminefixes$lastContinueLog = now;
            DebugLog.log("[break-debug] C.continueDestroyBlock HEAD (new target): same=" + same
                + " " + this.craftminefixes$describe(pos, direction));
        }
    }

    private String craftminefixes$describe(BlockPos pos, Direction direction) {
        Minecraft mc = this.minecraft;
        if (mc.player == null || mc.level == null) {
            return "player=null level=null";
        }
        Player player = mc.player;
        BlockState state = mc.level.getBlockState(pos);
        Vec3 eye = player.getEyePosition();
        double distSq = new AABB(pos).distanceToSqr(eye);
        ItemStack hand = player.getMainHandItem();
        boolean same = pos.equals(this.destroyBlockPos) && !this.destroyingItem.shouldCauseBlockBreakReset(hand);
        return "pos=" + pos + ", dir=" + direction + ", state=" + state
            + ", playerPos=" + player.position() + ", eye=" + eye + ", eyeDistSqToBlock=" + distSq
            + ", hand=" + hand + ", sameDestroyTarget=" + same
            + ", destroyBlockPos=" + this.destroyBlockPos + ", isDestroying=" + this.isDestroying
            + ", destroyProgress=" + this.destroyProgress + ", localMode=" + this.localPlayerMode;
    }
}
