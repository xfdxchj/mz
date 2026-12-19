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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Temporary debug mixin for the destroyPos mismatch. Logs the server-side variables used by
 * handleBlockBreakAction before and after the call so we can see which branch rejected a START.
 */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeDebugMixin {
    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    @Shadow
    private boolean isDestroyingBlock;

    @Shadow
    private BlockPos destroyPos;

    @Inject(
        method = "handleBlockBreakAction(Lnet/minecraft/core/BlockPos;Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket$Action;Lnet/minecraft/core/Direction;II)V",
        at = @At("HEAD")
    )
    private void craftminefixes$logBreakActionHead(
        BlockPos pos,
        ServerboundPlayerActionPacket.Action action,
        Direction direction,
        int maxY,
        int sequence,
        CallbackInfo ci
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
            + ", state=" + state
            + ", playerPos=" + this.player.position() + ", eye=" + eye + ", eyeDistSqToBlock=" + distSq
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
        BlockPos pos,
        ServerboundPlayerActionPacket.Action action,
        Direction direction,
        int maxY,
        int sequence,
        CallbackInfo ci
    ) {
        DebugLog.log("[break-debug] S.handleBlockBreakAction RETURN: action=" + action + ", pos=" + pos
            + ", destroyPos=" + this.destroyPos + ", isDestroyingBlock=" + this.isDestroyingBlock
            + ", stateAfter=" + this.level.getBlockState(pos));
    }
}
