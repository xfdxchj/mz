package com.craftminefixes.mixin;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerHibernateConfigPacketListenerImpl;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.registration.ChannelAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Fix for NeoForge #2166 (registry sync fails when entering a new mine).
 *
 * The listener's own getConnectionType() is hardcoded to NEOFORGE, so read the real type
 * from the connection's attributes and put it back into the cookie when unfreezing.
 */
@Mixin(ServerHibernateConfigPacketListenerImpl.class)
public abstract class ServerHibernateConfigPacketListenerImplMixin {
    @Redirect(
        method = "unfreeze",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerHibernateConfigPacketListenerImpl;createCookie(Lnet/minecraft/server/level/ClientInformation;)Lnet/minecraft/server/network/CommonListenerCookie;"
        )
    )
    private CommonListenerCookie craftminefixes$preserveConnectionType(ServerHibernateConfigPacketListenerImpl receiver, ClientInformation clientInformation) {
        ServerLessCommonPacketListenerImplAccessor self = (ServerLessCommonPacketListenerImplAccessor) (Object) receiver;
        ConnectionType type = ChannelAttributes.getConnectionType(self.craftminefixes$getConnection());
        if (type != null && type.isNeoForge()) {
            return self.craftminefixes$createCookie(clientInformation, ConnectionType.NEOFORGE);
        }
        return self.craftminefixes$createCookie(clientInformation);
    }
}
