package io.github.emberbocor.visibleloadout;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class Transactions {
    private Transactions() {}

    private static void reject(ServerPlayer player, String reason) {
        player.displayClientMessage(Component.translatable("visibleloadout." + reason), true);
        if (!player.isCreative()) player.inventoryMenu.sendAllDataToRemote();
    }

    public static void handle(ServerPlayer player, Request request) {
        try {
            apply(player, request);
        } finally {
            // Slot and cursor updates precede the response on the same connection.
            Loadout.of(player).reply(player);
        }
    }

    private static void apply(ServerPlayer player, Request request) {
        int index = request.slot();
        if (index < 0 || index >= Loadout.SIZE || player.isSpectator() || !player.isAlive()
                || player.containerMenu != player.inventoryMenu) return;

        Loadout data = Loadout.of(player);
        if (data.locked(index)) {
            reject(player, "locked");
            return;
        }
        Gear gear = Gear.values()[index];
        Inventory inventory = player.getInventory();
        ItemStack old = data.get(index);
        int source = request.source();
        ItemStack cursor = player.inventoryMenu.getCarried();
        int slot;
        switch (request.action()) {
            case RETURN -> {
                if (source != -1 || old.isEmpty()) return;
                InventoryPlan plan = new InventoryPlan(inventory);
                if (!plan.insert(old, -1)) {
                    reject(player, "full");
                    return;
                }
                plan.commit(player);
                data.set(index, ItemStack.EMPTY);
                finish(player, index);
                return;
            }
            case THROW -> {
                if (source != -1 || !cursor.isEmpty() || old.isEmpty()) return;
                EquipmentDrop.toss(player, index);
                return;
            }
            case CURSOR -> {
                if (player.isCreative() || source != -1) return;
                slot = -1;
            }
            case CREATIVE -> {
                if (!player.isCreative() || !cursor.isEmpty() || source < 9 || source > 45) return;
                slot = source == 45 ? 40 : source >= 36 ? source - 36 : source;
            }
            case HAND -> {
                if (!cursor.isEmpty() || (source != 0 && source != 1)) return;
                slot = source == 0 ? inventory.getSelectedSlot() : 40;
            }
            case HOTBAR -> {
                if (!cursor.isEmpty() || (source != 40 && !Inventory.isHotbarSlot(source))) return;
                slot = source;
            }
            default -> { return; }
        }

        ItemStack incoming = slot == -1 ? cursor : inventory.getItem(slot);
        if (incoming.isEmpty() && old.isEmpty()) return;
        if (!incoming.isEmpty() && !gear.accepts(incoming)) {
            reject(player, "invalid");
            return;
        }
        if (gear.shieldConflict(data, incoming)) {
            reject(player, "shield");
            return;
        }

        ItemStack result = old;
        if (incoming.getCount() > 1) {
            InventoryPlan plan = new InventoryPlan(inventory);
            if (!plan.insert(old, slot)) {
                reject(player, "full");
                return;
            }
            plan.commit(player);
            result = incoming.copyWithCount(incoming.getCount() - 1);
        }
        data.set(index, incoming.copyWithCount(1));
        if (slot == -1) player.inventoryMenu.setCarried(result);
        else {
            inventory.setItem(slot, result);
            syncCreativeSlot(player, slot);
        }
        finish(player, index);
    }

    static void syncInventory(ServerPlayer player) {
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu != player.inventoryMenu) player.containerMenu.broadcastChanges();
    }

    static void syncCreativeSlot(ServerPlayer player, int slot) {
        // Address storage directly across Creative tab changes without replacing the cursor.
        if (player.isCreative() && slot >= 9) {
            player.connection.send(new ClientboundSetPlayerInventoryPacket(slot, player.getInventory().getItem(slot)));
        }
    }

    static void finish(ServerPlayer player, int index) {
        syncInventory(player);
        Loadout.of(player).syncViewers(player);
        var sound = index < 2 ? SoundEvents.ARMOR_EQUIP_IRON
                : index < 4 ? SoundEvents.ARMOR_EQUIP_LEATHER : SoundEvents.ARMOR_EQUIP_GENERIC;
        player.level().playSound(null, player.blockPosition(), sound.value(), player.getSoundSource(), 0.7F, 1.0F);
    }
}
