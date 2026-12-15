package io.github.emberbocor.visibleloadout;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gameevent.GameEvent;

public final class FloatingTotem {
    private FloatingTotem() {}

    public static boolean protect(ServerPlayer player, DamageSource source) {
        if (!VisibleLoadout.enableFloatingTotem || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        Loadout data = Loadout.of(player);
        int slot = Gear.FLOATING.ordinal();
        ItemStack stack = data.get(slot);
        if (!stack.is(Items.TOTEM_OF_UNDYING) || !Gear.FLOATING.accepts(stack)) return false;

        var protection = stack.get(DataComponents.DEATH_PROTECTION);
        if (protection == null) return false;
        data.set(slot, ItemStack.EMPTY);
        player.awardStat(Stats.ITEM_USED.get(Items.TOTEM_OF_UNDYING), 1);
        CriteriaTriggers.USED_TOTEM.trigger(player, stack);
        stack.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
        player.setHealth(1.0F);
        protection.applyEffects(stack, player);
        player.level().broadcastEntityEvent(player, (byte) 35);
        data.sync(player);
        return true;
    }
}
