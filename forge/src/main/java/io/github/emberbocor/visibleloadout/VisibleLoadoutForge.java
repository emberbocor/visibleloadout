package io.github.emberbocor.visibleloadout;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod(VisibleLoadout.MODID)
public final class VisibleLoadoutForge {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            VisibleLoadout.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public VisibleLoadoutForge() {
        CHANNEL.messageBuilder(Snapshot.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(Snapshot::write).decoder(Snapshot::read)
                .consumerMainThread((state, context) -> ClientGear.receive(state)).add();
        CHANNEL.messageBuilder(Request.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(Request::write).decoder(Request::read)
                .consumerMainThread((request, context) -> {
                    var player = context.get().getSender();
                    if (player != null) Transactions.handle(player, request);
                }).add();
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
