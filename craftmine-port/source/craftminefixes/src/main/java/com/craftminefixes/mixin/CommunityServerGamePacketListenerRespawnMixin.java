package com.craftminefixes.mixin;

import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Keeps void/out-of-range respawns inside the mine world's vertical bounds. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class CommunityServerGamePacketListenerRespawnMixin {
    @Shadow public ServerPlayer player;

    @Redirect(
        method = "handleClientCommand",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;respawn(Lnet/minecraft/server/level/ServerPlayer;ZLnet/minecraft/world/entity/Entity$RemovalReason;Ljava/util/Optional;)Lnet/minecraft/server/level/ServerPlayer;"),
        slice = @org.spongepowered.asm.mixin.injection.Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;isMine()Z"),
            to = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setGameMode(Lnet/minecraft/world/level/GameType;)Z")
        )
    )
    private ServerPlayer craftminefixes$clampRespawn(PlayerList list, ServerPlayer ignored, boolean alive,
            Entity.RemovalReason reason, Optional<TeleportTransition> transition) {
        Vec3 pos = this.player.position();
        double y = Math.max(this.player.serverLevel().getMinY() + 1.0,
                Math.min(pos.y(), this.player.serverLevel().getMaxY()));
        Vec3 safePos = new Vec3(pos.x(), y, pos.z());
        TeleportTransition safeTransition = new TeleportTransition(
            this.player.serverLevel(), safePos, Vec3.ZERO, this.player.getYRot(), this.player.getXRot(),
            TeleportTransition.DO_NOTHING
        );
        return list.respawn(this.player, alive, reason, Optional.of(safeTransition));
    }
}
