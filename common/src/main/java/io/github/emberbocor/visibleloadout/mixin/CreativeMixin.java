package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import io.github.emberbocor.visibleloadout.client.EquipmentPanel;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeMixin {
    // Creative edits local inventory and cursor state without calling super.slotClicked.
    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$creativeSlot(CallbackInfo ci) {
        if (ClientGear.pending()) ci.cancel();
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$release(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (((EquipmentPanel.Host) this).visibleloadout$panel().release(event.button())) cir.setReturnValue(true);
    }

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$inside(double x, double y, int left, int top, CallbackInfoReturnable<Boolean> cir) {
        if (((EquipmentPanel.Host) this).visibleloadout$panel().contains(x, y)) cir.setReturnValue(false);
    }
}
