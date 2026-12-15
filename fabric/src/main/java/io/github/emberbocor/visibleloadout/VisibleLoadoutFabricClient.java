package io.github.emberbocor.visibleloadout;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

public final class VisibleLoadoutFabricClient implements ClientModInitializer {
    public interface Login {
        void visibleloadout$confirm();
    }

    @Override
    public void onInitializeClient() {
        ClientGear.init(KeyBindingHelper::registerKeyBinding, request -> {
            var buf = PacketByteBufs.create();
            request.write(buf);
            ClientPlayNetworking.send(Request.ID, buf);
        });
        ClientLoginNetworking.registerGlobalReceiver(VisibleLoadoutFabric.HELLO, (client, handler, buf, listeners) -> {
            ((Login) handler).visibleloadout$confirm();
            return CompletableFuture.completedFuture(PacketByteBufs.create());
        });
        ClientPlayNetworking.registerGlobalReceiver(Snapshot.ID, (client, handler, buf, sender) -> {
            Snapshot state = Snapshot.read(buf);
            client.execute(() -> ClientGear.receive(state));
        });
    }
}
