package io.github.emberbocor.visibleloadout;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class VisibleLoadoutFabric implements ModInitializer {
    static final ResourceLocation HELLO = VisibleLoadout.id("hello_v1");

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> Admin.register(dispatcher));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> VisibleLoadout.loadConfig());
        ServerLoginConnectionEvents.QUERY_START.register((handler, server, sender, sync) ->
                sender.sendPacket(HELLO, PacketByteBufs.create()));
        ServerLoginNetworking.registerGlobalReceiver(HELLO, (server, handler, understood, buf, sync, sender) -> {
            if (!understood) handler.disconnect(Component.literal("Visible Loadout is required on the client."));
        });
        ServerPlayNetworking.registerGlobalReceiver(Request.ID, (server, player, handler, buf, sender) -> {
            Request request = Request.read(buf);
            server.execute(() -> Transactions.handle(player, request));
        });
    }
}
