package io.github.emberbocor.visibleloadout;

import io.github.emberbocor.visibleloadout.platform.Services;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

        data.set(slot, ItemStack.EMPTY);
        player.awardStat(Stats.ITEM_USED.get(Items.TOTEM_OF_UNDYING), 1);
        CriteriaTriggers.USED_TOTEM.trigger(player, stack);
        player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
        player.setHealth(1.0F);
        Services.PLATFORM.cure(player);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        player.level().broadcastEntityEvent(player, (byte) 35);
        data.sync(player);
        return true;
    }
}
