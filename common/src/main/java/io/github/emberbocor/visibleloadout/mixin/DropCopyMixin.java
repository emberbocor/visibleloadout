package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.EquipmentDrop;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class DropCopyMixin {
    @Inject(method = "copy", at = @At("RETURN"))
    private void visibleloadout$copy(CallbackInfoReturnable<ItemStack> cir) {
        EquipmentDrop.copied((ItemStack) (Object) this, cir.getReturnValue());
    }
}
