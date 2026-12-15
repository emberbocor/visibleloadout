package io.github.emberbocor.visibleloadout.platform;

import io.github.emberbocor.visibleloadout.Snapshot;
import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;

public final class NeoForgePlatformHelper implements PlatformHelper {
    @Override
    public Path config() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void spawnDeathDrop(ServerPlayer player, ItemEntity drop) {
        var captured = player.captureDrops();
        if (captured != null) captured.add(drop);
        else PlatformHelper.super.spawnDeathDrop(player, drop);
    }

    @Override
    public boolean mayDrop(ServerPlayer player, ItemStack stack) {
        return player.captureDrops() == null && stack.onDroppedByPlayer(player);
    }

    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return stack.getItem().hasCustomEntity(stack);
    }

    @Override
    public void send(ServerPlayer viewer, Snapshot state) {
        PacketDistributor.sendToPlayer(viewer, state);
    }
}
