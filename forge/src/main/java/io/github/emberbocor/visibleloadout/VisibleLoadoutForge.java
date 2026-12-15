package io.github.emberbocor.visibleloadout;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import io.github.emberbocor.visibleloadout.client.ForgeClient;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;

@Mod(VisibleLoadout.MODID)
public final class VisibleLoadoutForge {
    public static final Channel<CustomPacketPayload> CHANNEL = ChannelBuilder.named(VisibleLoadout.id("main"))
            .networkProtocolVersion(1)
            .payloadChannel().play()
            .clientbound().addMain(Snapshot.TYPE, Snapshot.CODEC, (state, context) -> ClientGear.receive(state))
            .serverbound().addMain(Request.TYPE, Request.CODEC, (request, context) -> {
                var player = context.getSender();
                if (player != null) Transactions.handle(player, request);
            }).build();

    public VisibleLoadoutForge(FMLJavaModLoadingContext context) {
        if (FMLEnvironment.dist == Dist.CLIENT) ForgeClient.init();
        EntityJoinLevelEvent.BUS.addListener(Priority.HIGHEST, VisibleLoadoutForge::replaceDrop);
        RegisterCommandsEvent.BUS.addListener(event -> Admin.register(event.getDispatcher()));
        ServerAboutToStartEvent.BUS.addListener(event -> VisibleLoadout.loadConfig());
    }

    private static boolean replaceDrop(EntityJoinLevelEvent event) {
        return event.getEntity() instanceof ItemEntity item && EquipmentDrop.replace(item,
                stack -> stack.getItem().createEntity(event.getLevel(), item, stack));
    }
}
