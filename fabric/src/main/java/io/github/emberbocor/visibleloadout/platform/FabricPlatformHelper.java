package io.github.emberbocor.visibleloadout.platform;

import io.github.emberbocor.visibleloadout.Snapshot;
import java.nio.file.Path;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

public final class FabricPlatformHelper implements PlatformHelper {
    @Override
    public Path config() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void send(ServerPlayer viewer, Snapshot state) {
        ServerPlayNetworking.send(viewer, state);
    }
}
