package com.craftminefixes.mixin;

import com.craftminefixes.DebugLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.players.PlayerUnlocks;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Guards the 25w14craftmine block-break state machine against stale ABORT and air START packets. */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeDebugMixin {
    @Shadow protected ServerLevel level;
    @Shadow @Final protected ServerPlayer player;
    @Shadow private boolean isDestroyingBlock;
    @Shadow private BlockPos destroyPos;

    @Unique private boolean craftminefixes$restoreAfterAirStart;
    @Unique private boolean craftminefixes$previousIsDestroyingBlock;
    @Unique private BlockPos craftminefixes$previousDestroyPos;

    @Inject(
        method = "handleBlockBreakAction(Lnet/minecraft/core/BlockPos;Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket$Action;Lnet/minecraft/core/Direction;II)V",
        at = @At("HEAD")
    )
    private void craftminefixes$guardBreakState(
        BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction direction,
        int maxY, int sequence, CallbackInfo ci
    ) {
        this.craftminefixes$restoreAfterAirStart =
            action == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK
                && this.level.getBlockState(pos).isAir();
        if (this.craftminefixes$restoreAfterAirStart) {
            this.craftminefixes$previousIsDestroyingBlock = this.isDestroyingBlock;
            this.craftminefixes$previousDestroyPos = this.destroyPos;
            DebugLog.log("[break-fix] Air START at " + pos + "; preserving prior server destroy state");
        }

        if (action == ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK
            && this.isDestroyingBlock && !pos.equals(this.destroyPos)) {
            // A delayed ABORT for an older client target must not cancel the current server target.
            this.level.destroyBlockProgress(this.player.getId(), pos, -1);
            DebugLog.log("[break-fix] Ignored stale ABORT at " + pos
                + "; active target remains " + this.destroyPos);
            ci.cancel();
        }
    }

    @Inject(
        method = "handleBlockBreakAction(Lnet/minecraft/core/BlockPos;Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket$Action;Lnet/minecraft/core/Direction;II)V",
        at = @At("RETURN")
    )
    private void craftminefixes$restoreAirStartState(
        BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction direction,
        int maxY, int sequence, CallbackInfo ci
    ) {
        if (this.craftminefixes$restoreAfterAirStart) {
            this.isDestroyingBlock = this.craftminefixes$previousIsDestroyingBlock;
            this.destroyPos = this.craftminefixes$previousDestroyPos;
            this.craftminefixes$restoreAfterAirStart = false;
            DebugLog.log("[break-fix] Restored server destroy state after air START at " + pos);
        }
    }

    @Inject(
        method = "handleBlockBreakAction(Lnet/minecraft/core/BlockPos;Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket$Action;Lnet/minecraft/core/Direction;II)V",
        at = @At("HEAD")
    )
    private void craftminefixes$logBreakActionHead(
        BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction direction,
        int maxY, int sequence, CallbackInfo ci
    ) {
        BlockState state = this.level.getBlockState(pos);
        Vec3 eye = this.player.getEyePosition();
        double distSq = new AABB(pos).distanceToSqr(eye);
        boolean canInteract = this.player.canInteractWithBlock(pos, 1.0);
        boolean mayInteract = this.level.mayInteract(this.player, pos);
        boolean restricted = this.player.blockActionRestricted(this.level, pos, this.player.gameMode.getGameModeForPlayer());
        boolean fireCampfire = state.is(Blocks.FIRE)
            && this.player.isActive(PlayerUnlocks.YOU_ARE_THE_CAMPFIRE)
            && this.player.getMainHandItem().isEmpty();
        float progress = state.getDestroyProgress(this.player, this.level, pos);
        DebugLog.log("[break-debug] S.handleBlockBreakAction HEAD: action=" + action
            + ", pos=" + pos + ", dir=" + direction + ", maxY=" + maxY + ", seq=" + sequence
            + ", state=" + state + ", playerPos=" + this.player.position()
            + ", eye=" + eye + ", eyeDistSqToBlock=" + distSq
            + ", blockInteractionRange=" + this.player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE)
            + ", canInteract=" + canInteract + ", mayInteract=" + mayInteract + ", restricted=" + restricted
            + ", yTooHigh=" + (pos.getY() > maxY) + ", instabuild=" + this.player.getAbilities().instabuild
            + ", fireCampfire=" + fireCampfire + ", destroyProgress=" + progress
            + ", hand=" + this.player.getMainHandItem()
            + ", preDestroyPos=" + this.destroyPos + ", preIsDestroying=" + this.isDestroyingBlock
            + ", gameMode=" + this.player.gameMode.getGameModeForPlayer());
    }

    @Inject(
        method = "handleBlockBreakAction(Lnet/minecraft/core/BlockPos;Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket$Action;Lnet/minecraft/core/Direction;II)V",
        at = @At("RETURN")
    )
    private void craftminefixes$logBreakActionReturn(
        BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction direction,
        int maxY, int sequence, CallbackInfo ci
    ) {
        DebugLog.log("[break-debug] S.handleBlockBreakAction RETURN: action=" + action + ", pos=" + pos
            + ", destroyPos=" + this.destroyPos + ", isDestroyingBlock=" + this.isDestroyingBlock
            + ", stateAfter=" + this.level.getBlockState(pos));
    }
}
