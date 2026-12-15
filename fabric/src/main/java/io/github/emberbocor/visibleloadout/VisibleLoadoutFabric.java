package io.github.emberbocor.visibleloadout;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class VisibleLoadoutFabric implements ModInitializer {
    public record Hello() implements CustomPacketPayload {
        public static final Type<Hello> TYPE = new Type<>(VisibleLoadout.id("hello_v1"));

        @Override
        public Type<Hello> type() {
            return TYPE;
        }
    }

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> Admin.register(dispatcher));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> VisibleLoadout.loadConfig());
        PayloadTypeRegistry.clientboundConfiguration().register(Hello.TYPE, StreamCodec.unit(new Hello()));
        ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
            if (ServerConfigurationNetworking.canSend(handler, Hello.TYPE)) {
                ServerConfigurationNetworking.send(handler, new Hello());
            } else {
                handler.disconnect(Component.literal("Visible Loadout is required on the client."));
            }
        });
        PayloadTypeRegistry.clientboundPlay().register(Snapshot.TYPE, Snapshot.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Request.TYPE, Request.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Request.TYPE, (request, context) ->
                Transactions.handle(context.player(), request));
    }
}
