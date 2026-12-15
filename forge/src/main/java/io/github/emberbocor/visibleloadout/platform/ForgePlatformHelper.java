package io.github.emberbocor.visibleloadout.platform;

import io.github.emberbocor.visibleloadout.Snapshot;
import io.github.emberbocor.visibleloadout.VisibleLoadoutForge;
import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;

public final class ForgePlatformHelper implements PlatformHelper {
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
        VisibleLoadoutForge.CHANNEL.send(state, PacketDistributor.PLAYER.with(viewer));
    }
}
