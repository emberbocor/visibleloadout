package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.Loadout;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin implements Loadout.Holder {
    @Unique private final Loadout visibleloadout$slots = new Loadout();

    @Override
    public Loadout visibleloadout$data() {
        return visibleloadout$slots;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void visibleloadout$read(CompoundTag tag, CallbackInfo ci) {
        visibleloadout$slots.read((Player) (Object) this, tag);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void visibleloadout$save(CompoundTag tag, CallbackInfo ci) {
        visibleloadout$slots.save((Player) (Object) this, tag);
    }

    @Inject(method = "dropEquipment", at = @At("TAIL"))
    private void visibleloadout$drop(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player)
                || player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        for (int i = 0; i < Loadout.SIZE; i++) {
            ItemStack stack = visibleloadout$slots.get(i);
            visibleloadout$slots.set(i, ItemStack.EMPTY);
            if (!stack.isEmpty() && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                player.drop(stack, true, false);
            }
        }
        visibleloadout$slots.sync(player);
    }
}
