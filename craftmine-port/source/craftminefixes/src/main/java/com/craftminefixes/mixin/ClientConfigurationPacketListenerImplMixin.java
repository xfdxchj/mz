package com.craftminefixes.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fix for NeoForge #2166 (registry sync fails when entering a new mine).
 *
 * This listener shadows the connection type with its own field and never initializes it from
 * the cookie, so after a configuration-phase transition it stays OTHER and the connection's
 * payload setup is wiped as if this were a vanilla connection.
 */
@Mixin(ClientConfigurationPacketListenerImpl.class)
public abstract class ClientConfigurationPacketListenerImplMixin {
    @Shadow
    private ConnectionType connectionType;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void craftminefixes$restoreConnectionType(Minecraft minecraft, Connection connection, CommonListenerCookie cookie, CallbackInfo ci) {
        this.connectionType = cookie.connectionType();
    }
}
