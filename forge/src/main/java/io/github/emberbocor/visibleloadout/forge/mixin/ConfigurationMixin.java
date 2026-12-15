package io.github.emberbocor.visibleloadout.forge.mixin;

import io.github.emberbocor.visibleloadout.VisibleLoadoutForge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConfigurationPacketListenerImpl.class)
public abstract class ConfigurationMixin extends ClientCommonPacketListenerImpl {
    private ConfigurationMixin(Minecraft client, Connection connection, CommonListenerCookie cookie) {
        super(client, connection, cookie);
    }

    // Direct connect can skip the server list compatibility check. Forge has exchanged channels by now.
    @Inject(method = "handleConfigurationFinished", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientConfigurationPacketListenerImpl;runWithResources(Ljava/util/function/Function;)Ljava/lang/Object;"),
            cancellable = true)
    private void visibleloadout$requireServer(CallbackInfo ci) {
        if (!connection.isMemoryConnection() && !VisibleLoadoutForge.CHANNEL.isRemotePresent(connection)) {
            connection.disconnect(Component.literal("Visible Loadout is required on the server."));
            ci.cancel();
        }
    }
}
