package io.github.emberbocor.visibleloadout.client;

import io.github.emberbocor.visibleloadout.VisibleLoadout;
import io.github.emberbocor.visibleloadout.VisibleLoadoutForge;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.network.PacketDistributor;

public final class ForgeClient {
    private ForgeClient() {}

    public static void init() {
        RegisterKeyMappingsEvent.BUS.addListener(ForgeClient::keys);
    }

    public static void keys(RegisterKeyMappingsEvent event) {
        var category = KeyMapping.Category.register(VisibleLoadout.id("equipment"));
        ClientGear.init(category, event::register, request -> VisibleLoadoutForge.CHANNEL.send(request, PacketDistributor.SERVER.noArg()));
    }
}
