package io.github.emberbocor.visibleloadout.client;

import io.github.emberbocor.visibleloadout.VisibleLoadout;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = VisibleLoadout.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {
    public NeoForgeClient(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent event) ->
                ClientGear.init(event::register, request -> PacketDistributor.sendToServer(request)));
    }
}
