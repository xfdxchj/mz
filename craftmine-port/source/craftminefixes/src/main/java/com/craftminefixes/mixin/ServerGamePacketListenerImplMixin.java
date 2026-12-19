package com.craftminefixes.mixin;

import java.util.Map;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundConfigurationAcknowledgedPacket;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.network.ServerLessCommonPacketListenerImpl;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.payload.MinecraftRegisterPayload;
import net.neoforged.neoforge.network.payload.MinecraftUnregisterPayload;
import net.neoforged.neoforge.network.payload.ModdedNetworkQueryPayload;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fix for NeoForge #2166 (registry sync fails when entering a new mine).
 *
 * When a player is moved back into the configuration phase, the cookie lost the NEOFORGE
 * connection type and no network negotiation was started for the hibernating listener.
 * Keep the connection type and send the initial negotiation payloads.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Redirect(
        method = "handleConfigurationAcknowledged",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;createCookie(Lnet/minecraft/server/level/ClientInformation;)Lnet/minecraft/server/network/CommonListenerCookie;"
        )
    )
    private CommonListenerCookie craftminefixes$preserveConnectionType(ServerGamePacketListenerImpl receiver, ClientInformation clientInformation) {
        ServerLessCommonPacketListenerImplAccessor self = (ServerLessCommonPacketListenerImplAccessor) (Object) receiver;
        if (((ServerCommonPacketListenerImpl) (Object) receiver).getConnectionType().isNeoForge()) {
            return self.craftminefixes$createCookie(clientInformation, ConnectionType.NEOFORGE);
        }
        return self.craftminefixes$createCookie(clientInformation);
    }

    @Inject(method = "handleConfigurationAcknowledged", at = @At("TAIL"))
    private void craftminefixes$sendNetworkNegotiationPayloads(ServerboundConfigurationAcknowledgedPacket packet, CallbackInfo ci) {
        if (((ServerCommonPacketListenerImpl) (Object) this).getConnectionType().isNeoForge()) {
            ServerLessCommonPacketListenerImpl self = (ServerLessCommonPacketListenerImpl) (Object) this;
            self.send(new ClientboundCustomPayloadPacket(new MinecraftUnregisterPayload(NetworkRegistry.getInitialServerUnregisterChannels())));
            self.send(new ClientboundCustomPayloadPacket(new MinecraftRegisterPayload(NetworkRegistry.getInitialListeningChannels(PacketFlow.SERVERBOUND))));
            self.send(new ClientboundCustomPayloadPacket(new ModdedNetworkQueryPayload(Map.of())));
        }
    }
}
