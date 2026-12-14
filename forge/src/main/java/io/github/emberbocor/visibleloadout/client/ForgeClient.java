package io.github.emberbocor.visibleloadout.client;

import io.github.emberbocor.visibleloadout.VisibleLoadout;
import io.github.emberbocor.visibleloadout.VisibleLoadoutForge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = VisibleLoadout.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeClient {
    private ForgeClient() {}

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        ClientGear.init(event::register, request -> VisibleLoadoutForge.CHANNEL.send(request, PacketDistributor.SERVER.noArg()));
    }
}
