package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.VisibleLoadoutFabricClient;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientHandshakePacketListenerImpl.class)
public abstract class FabricLoginMixin implements VisibleLoadoutFabricClient.Login {
    @Shadow @Final private Connection connection;
    @Unique private boolean visibleloadout$confirmed;

    @Override
    public void visibleloadout$confirm() {
        visibleloadout$confirmed = true;
    }

    @Inject(method = "handleGameProfile", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$requireServer(CallbackInfo ci) {
        if (!visibleloadout$confirmed) {
            connection.disconnect(Component.literal("Visible Loadout is required on the server."));
            ci.cancel();
        }
    }
}
