package io.github.emberbocor.visibleloadout;

import io.github.emberbocor.visibleloadout.platform.Services;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class Loadout {
    public interface Saver {
        void visibleloadout$savePlayer(ServerPlayer player);
    }

    public interface Holder {
        Loadout visibleloadout$data();
    }

    public static final int SIZE = 5;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final Set<ServerPlayer> viewers = new HashSet<>();

    public static Loadout of(Player player) {
        return ((Holder) player).visibleloadout$data();
    }

    public ItemStack get(int index) {
        return items.get(index);
    }

    public void set(int index, ItemStack item) {
        items.set(index, item);
    }

    public void read(CompoundTag root) {
        CompoundTag tag = root.getCompound(VisibleLoadout.MODID);
        for (Gear gear : Gear.values()) {
            CompoundTag item = tag.getCompound(gear.key);
            set(gear.ordinal(), item.isEmpty() ? ItemStack.EMPTY : ItemStack.of(item));
        }
    }

    public void save(CompoundTag root) {
        CompoundTag tag = new CompoundTag();
        for (Gear gear : Gear.values()) {
            ItemStack stack = get(gear.ordinal());
            if (!stack.isEmpty()) tag.put(gear.key, stack.save(new CompoundTag()));
        }
        root.put(VisibleLoadout.MODID, tag);
    }

    public void moveFrom(Loadout previous) {
        for (int i = 0; i < SIZE; i++) set(i, previous.get(i));
        previous.items.clear();
    }

    private Snapshot snapshot(ServerPlayer owner) {
        return new Snapshot(owner.getId(), false, items.stream().map(ItemStack::copy).toList());
    }

    public void track(ServerPlayer owner, ServerPlayer viewer) {
        viewers.add(viewer);
        Services.PLATFORM.send(viewer, snapshot(owner));
    }

    public void untrack(ServerPlayer viewer) {
        viewers.remove(viewer);
    }

    public void sync(ServerPlayer owner) {
        Services.PLATFORM.send(owner, snapshot(owner));
        syncViewers(owner);
    }

    public void reply(ServerPlayer owner) {
        Services.PLATFORM.send(owner, new Snapshot(owner.getId(), true, snapshot(owner).items()));
    }

    public void syncViewers(ServerPlayer owner) {
        Snapshot state = snapshot(owner);
        viewers.removeIf(viewer -> viewer.isRemoved() || viewer.level() != owner.level());
        for (ServerPlayer viewer : viewers) Services.PLATFORM.send(viewer, state);
    }
}
