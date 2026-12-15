package io.github.emberbocor.visibleloadout;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import io.github.emberbocor.visibleloadout.platform.Services;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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

    private static final int MASTER_VERSION = 3955;
    private record Unresolved(Dynamic<?> raw, int version) {}
    private final Unresolved[] unresolved = new Unresolved[SIZE];

    public boolean locked(int index) {
        return unresolved[index] != null;
    }

    public void read(Player player, ValueInput root) {
        ValueInput data = root.childOrEmpty(VisibleLoadout.MODID);
        int current = SharedConstants.getCurrentVersion().dataVersion().version();
        Unresolved leftShield = null;
        for (Gear gear : Gear.values()) {
            int index = gear.ordinal();
            unresolved[index] = null;
            set(index, ItemStack.EMPTY);
            var raw = data.read(gear.key, Codec.PASSTHROUGH).orElse(null);
            if (raw == null) continue;
            int version = data.getIntOr(gear.key + "_version", MASTER_VERSION);
            try {
                if (version > current) throw new IllegalArgumentException("Newer data version " + version);
                // The vanilla player schema does not visit our five stack fields.
                var nbt = raw.convert(NbtOps.INSTANCE);
                var upgraded = version == current ? nbt : DataFixers.getDataFixer().update(
                        References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, nbt.getValue().copy()), version, current);
                var stack = ItemStack.CODEC.parse(upgraded.convert(raw.getOps())).getOrThrow();
                if (stack.getCount() != 1) throw new IllegalArgumentException("Expected one equipment item");
                // Back Left loads first. A previously usable shield takes priority over a retry.
                if (gear == Gear.BACK_LEFT && Gear.isShield(stack)) {
                    leftShield = new Unresolved(raw, version);
                } else if (gear == Gear.BACK_RIGHT && leftShield != null && Gear.isShield(stack)) {
                    boolean retryLeft = data.getBooleanOr(Gear.BACK_LEFT.key + "_unresolved", false);
                    boolean retryRight = data.getBooleanOr(gear.key + "_unresolved", false);
                    if (!retryLeft || retryRight) {
                        unresolved[index] = new Unresolved(raw, version);
                        continue;
                    }
                    unresolved[Gear.BACK_LEFT.ordinal()] = leftShield;
                    set(Gear.BACK_LEFT.ordinal(), ItemStack.EMPTY);
                }
                set(index, stack);
            } catch (RuntimeException failure) {
                unresolved[index] = new Unresolved(raw, version);
                VisibleLoadout.LOGGER.warn("Retaining unresolved {} for player {} at data version {}",
                        gear.key, player.getUUID(), version, failure);
            }
        }
    }

    public void save(ValueOutput root) {
        ValueOutput data = root.child(VisibleLoadout.MODID);
        int current = SharedConstants.getCurrentVersion().dataVersion().version();
        for (Gear gear : Gear.values()) {
            int index = gear.ordinal();
            Unresolved failed = unresolved[index];
            if (failed != null) {
                data.store(gear.key, Codec.PASSTHROUGH, failed.raw());
                data.putInt(gear.key + "_version", failed.version());
                if (gear == Gear.BACK_LEFT || gear == Gear.BACK_RIGHT) {
                    data.putBoolean(gear.key + "_unresolved", true);
                }
            } else if (!get(index).isEmpty()) {
                data.store(gear.key, ItemStack.CODEC, get(index));
                data.putInt(gear.key + "_version", current);
            }
        }
    }

    public void moveFrom(Loadout previous) {
        for (int i = 0; i < SIZE; i++) {
            set(i, previous.get(i));
            unresolved[i] = previous.unresolved[i];
            previous.unresolved[i] = null;
        }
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
