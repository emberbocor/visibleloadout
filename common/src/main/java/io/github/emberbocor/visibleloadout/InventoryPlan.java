package io.github.emberbocor.visibleloadout;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Stage inserts into the 36 storage slots without invoking Creative's overflow behavior. */
final class InventoryPlan {
    private final Inventory inventory;
    private final List<ItemStack> planned;

    InventoryPlan(Inventory inventory) {
        this.inventory = inventory;
        planned = inventory.getNonEquipmentItems().stream().map(ItemStack::copy)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
    }

    boolean insert(ItemStack item, int excluded) {
        if (item.isEmpty()) return true;
        int remaining = item.getCount();
        for (int i = 0; i < planned.size(); i++) {
            ItemStack existing = planned.get(i);
            if (i == excluded || !ItemStack.isSameItemSameComponents(item, existing)) continue;
            int available = Math.min(inventory.getMaxStackSize(), existing.getMaxStackSize()) - existing.getCount();
            if (available <= 0) continue;
            int amount = Math.min(available, remaining);
            existing.grow(amount);
            remaining -= amount;
            if (remaining == 0) return true;
        }
        for (int i = 0; i < planned.size(); i++) {
            if (i == excluded || !planned.get(i).isEmpty()) continue;
            int amount = Math.min(remaining, Math.min(item.getMaxStackSize(), inventory.getMaxStackSize()));
            planned.set(i, item.copyWithCount(amount));
            remaining -= amount;
            if (remaining == 0) return true;
        }
        return false;
    }

    void commit(ServerPlayer player) {
        for (int i = 0; i < planned.size(); i++) {
            if (!ItemStack.matches(inventory.getItem(i), planned.get(i))) {
                inventory.setItem(i, planned.get(i));
                Transactions.syncCreativeSlot(player, i);
            }
        }
        inventory.setChanged();
    }
}
