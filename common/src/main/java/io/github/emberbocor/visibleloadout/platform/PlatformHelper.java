package io.github.emberbocor.visibleloadout.platform;

import io.github.emberbocor.visibleloadout.Snapshot;
import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface PlatformHelper {
    Path config();
    void send(ServerPlayer viewer, Snapshot state);

    default boolean mayDrop(ServerPlayer player, ItemStack stack) {
        return true;
    }

    default boolean hasCustomEntity(ItemStack stack) {
        return false;
    }
}
