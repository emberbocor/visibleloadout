package io.github.emberbocor.visibleloadout;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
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

    public VisibleLoadoutForge() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (EntityJoinLevelEvent event) -> {
            if (event.getEntity() instanceof ItemEntity item && EquipmentDrop.replace(item,
                    stack -> stack.getItem().createEntity(event.getLevel(), item, stack))) {
                event.setCanceled(true);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> Admin.register(event.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> VisibleLoadout.loadConfig());
    }
}
