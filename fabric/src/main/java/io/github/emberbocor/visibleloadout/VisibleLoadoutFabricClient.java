package io.github.emberbocor.visibleloadout;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import io.github.emberbocor.visibleloadout.mixin.ConnectionAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.network.chat.Component;

public final class VisibleLoadoutFabricClient implements ClientModInitializer {
    private volatile ClientConfigurationPacketListenerImpl confirmed;

    @Override
    public void onInitializeClient() {
        var category = KeyMapping.Category.register(VisibleLoadout.id("equipment"));
        ClientGear.init(category, KeyMappingHelper::registerKeyMapping, ClientPlayNetworking::send);
        ClientConfigurationConnectionEvents.INIT.register((handler, client) ->
                ClientConfigurationNetworking.registerReceiver(VisibleLoadoutFabric.Hello.TYPE,
                        (hello, context) -> confirmed = handler));
        ClientConfigurationConnectionEvents.COMPLETE.register((handler, client) -> {
            if (confirmed != handler) {
                ((ConnectionAccessor) handler).visibleloadout$connection()
                        .disconnect(Component.literal("Visible Loadout is required on the server."));
            }
            confirmed = null;
        });
        ClientPlayNetworking.registerGlobalReceiver(Snapshot.TYPE, (state, context) -> ClientGear.receive(state));
    }
}
