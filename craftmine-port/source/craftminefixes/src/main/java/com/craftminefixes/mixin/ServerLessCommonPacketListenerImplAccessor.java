package com.craftminefixes.mixin;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerLessCommonPacketListenerImpl;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Base-class accessor for the inherited connection field and protected createCookie overloads.
 * @Shadow cannot reference members declared in a superclass, so the fix mixins that target
 * subclasses reach these through this accessor mixin instead.
 */
@Mixin(ServerLessCommonPacketListenerImpl.class)
public interface ServerLessCommonPacketListenerImplAccessor {
    @Accessor("connection")
    Connection craftminefixes$getConnection();

    @Invoker("createCookie")
    CommonListenerCookie craftminefixes$createCookie(ClientInformation information);

    @Invoker("createCookie")
    CommonListenerCookie craftminefixes$createCookie(ClientInformation information, ConnectionType connectionType);
}
