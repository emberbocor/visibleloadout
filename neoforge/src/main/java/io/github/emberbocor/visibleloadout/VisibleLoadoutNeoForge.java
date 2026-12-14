package io.github.emberbocor.visibleloadout;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(VisibleLoadout.MODID)
public final class VisibleLoadoutNeoForge {
    public VisibleLoadoutNeoForge(IEventBus bus) {
        bus.addListener(VisibleLoadoutNeoForge::payloads);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (EntityJoinLevelEvent event) -> {
            if (event.getEntity() instanceof ItemEntity item && EquipmentDrop.replace(item,
                    stack -> stack.getItem().createEntity(event.getLevel(), item, stack))) {
                event.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> Admin.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> VisibleLoadout.loadConfig());
    }

    private static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(Snapshot.TYPE, Snapshot.CODEC, (state, context) -> ClientGear.receive(state))
                .playToServer(Request.TYPE, Request.CODEC, (request, context) -> {
                    if (context.player() instanceof ServerPlayer player) Transactions.handle(player, request);
                });
    }
}
