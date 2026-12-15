package io.github.emberbocor.visibleloadout;

import io.github.emberbocor.visibleloadout.platform.Services;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/** Reconcile a single server-side toss before publishing the new loadout. */
public final class EquipmentDrop {
    private static final ThreadLocal<EquipmentDrop> ACTIVE = new ThreadLocal<>();
    private final ItemStack original;
    private final ItemStack offered;
    private final Set<ItemStack> transfers = Collections.newSetFromMap(new IdentityHashMap<>());
    private boolean spawned;
    private boolean replacing;

    private EquipmentDrop(ItemStack original) {
        this.original = original;
        offered = original.copy();
        transfers.add(offered);
    }

    // A cancelled toss may redirect a copy or spawn an unrelated identical item.
    // Follow only descendants of the offered stack during this synchronous toss.
    public static void copied(ItemStack source, ItemStack copy) {
        EquipmentDrop active = ACTIVE.get();
        if (active != null && !copy.isEmpty() && active.transfers.contains(source)) {
            active.transfers.add(copy);
        }
    }

    public static void spawned(ItemEntity entity) {
        EquipmentDrop active = ACTIVE.get();
        if (active != null && active.transfers.contains(entity.getItem())) {
            active.spawned = true;
        }
    }

    // Run only the current toss's custom spawn before the loader queues it at HIGH.
    // A discarded original alone cannot prove that the replacement joined the level.
    public static boolean replace(ItemEntity item, Function<ItemStack, Entity> factory) {
        EquipmentDrop active = ACTIVE.get();
        if (active == null || item.getClass() != ItemEntity.class
                || !active.transfers.contains(item.getItem())
                || !Services.PLATFORM.hasCustomEntity(item.getItem())) return false;
        if (active.replacing) return true;
        active.replacing = true;
        try {
            Entity replacement = factory.apply(item.getItem());
            if (replacement == null) return false;
            item.discard();
            if (item.level().addFreshEntity(replacement)) active.spawned = true;
            return true;
        } finally {
            active.replacing = false;
        }
    }

    static void toss(ServerPlayer player, int index) {
        if (ACTIVE.get() != null) return;
        EquipmentDrop drop = new EquipmentDrop(Loadout.of(player).get(index));
        ACTIVE.set(drop);
        try {
            drop.run(player, index);
        } finally {
            ACTIVE.remove();
        }
    }

    private void run(ServerPlayer player, int index) {
        Loadout data = Loadout.of(player);
        List<ItemStack> inventory = player.isCreative()
                ? player.getInventory().getNonEquipmentItems().stream().map(ItemStack::copy).toList() : List.of();
        int before = holdings(player, index);
        boolean allowed = Services.PLATFORM.mayDrop(player, offered);

        // The item veto runs before removal. A hook can also take ownership itself.
        if (data.get(index) == original) {
            if (spawned || holdings(player, index) > before) {
                data.set(index, ItemStack.EMPTY);
            } else if (allowed && !offered.isEmpty()) {
                // Detach while listeners run so reentrant actions cannot take it again.
                data.set(index, ItemStack.EMPTY);
                ItemEntity entity = player.drop(offered, true, Prediction.SERVER_ONLY);
                if (spawned || entity != null && entity.level().getEntity(entity.getId()) == entity) {
                    syncCreativeChanges(player, inventory);
                    Transactions.finish(player, index);
                    return;
                }
                // A cancelled toss can still have inserted a copy, merged a stack,
                // moved it to the cursor, or spawned another entity.
                if (!spawned && data.get(index).isEmpty() && holdings(player, index) <= before) {
                    data.set(index, original);
                }
            }
        }

        // Even a veto can have changed the inventory. The request finally block
        // sends the authoritative owner snapshot after the inventory packets.
        syncCreativeChanges(player, inventory);
        Transactions.syncInventory(player);
        data.syncViewers(player);
    }

    private static void syncCreativeChanges(ServerPlayer player, List<ItemStack> before) {
        for (int i = 9; i < before.size(); i++) {
            if (!ItemStack.matches(before.get(i), player.getInventory().getItem(i))) {
                Transactions.syncCreativeSlot(player, i);
            }
        }
        if (!before.isEmpty()) {
            Transactions.syncCreativeSlot(player, 40);
            // Creative ignores ClientboundSetCursorItemPacket.
            if (!player.inventoryMenu.getCarried().isEmpty()) player.inventoryMenu.sendAllDataToRemote();
        }
    }

    private int holdings(ServerPlayer player, int excluded) {
        int count = count(player.getInventory()) + count(player.getEnderChestInventory());
        count += matches(player.inventoryMenu.getCarried());
        // Exclude the derived crafting output and avoid counting wrapped slots twice.
        for (int i = 1; i <= 4; i++) count += matches(player.inventoryMenu.getSlot(i).getItem());
        Loadout data = Loadout.of(player);
        for (int i = 0; i < Loadout.SIZE; i++) {
            if (i != excluded) count += matches(data.get(i));
        }
        return count;
    }

    private int count(Container container) {
        int total = 0;
        for (int i = 0; i < container.getContainerSize(); i++) total += matches(container.getItem(i));
        return total;
    }

    private int matches(ItemStack stack) {
        return stack == offered || ItemStack.isSameItemSameComponents(stack, original) ? stack.getCount() : 0;
    }
}
